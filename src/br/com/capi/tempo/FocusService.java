package br.com.capi.tempo;

import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class FocusService extends Service {
    static final String END="br.com.capi.tempo.PAUSE", CHANNEL="pisco_active";
    private static final int ID=23;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final UsageTracker tracker=new UsageTracker();
    private final AtomicBoolean running=new AtomicBoolean(false);
    private Control control;
    private UsageStatsManager stats;
    private PowerManager power;
    private KeyguardManager keyguard;
    private android.media.AudioManager audio;
    /** Apps de escuta com reprodução em segundo plano, pelos eventos de uso. heardAt é o instante da última consulta que os atualizou. */
    private final Playback playback=new Playback();
    private long heardAt;
    /**
     * Reserva para o Android 9, que não registra esses eventos: front é o app sozinho na frente na última consulta
     * desbloqueada e listening o app de escuta que estava ali quando a tela apagou.
     */
    private String front="",listening="";
    /** App de escuta mostrado na notificação. */
    private String ear="";
    private long quiet;
    private static final long QUIET=30000,DARK_QUERY=10000;
    private Sidekick eyes;
    private WindowManager windows;
    private HandlerThread worker;
    private Handler query;
    private long previous,uptime;
    private boolean gaining,dark;
    private int lastMinutes=-1,held;
    private View watcher;
    private static final long PERIOD=850;

    @Override public IBinder onBind(Intent intent){return null;}
    @Override public void onCreate(){
        super.onCreate();
        control=Control.get(this);
        stats=getSystemService(UsageStatsManager.class);
        power=getSystemService(PowerManager.class);
        keyguard=getSystemService(KeyguardManager.class);
        audio=getSystemService(android.media.AudioManager.class);
        windows=getSystemService(WindowManager.class);
        eyes=new Sidekick(this,control);
        NotificationChannel channel=new NotificationChannel(CHANNEL,"Controle de tempo",NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Saldo compartilhado e opção de encerrar o controle.");
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
    private Notification status(){
        lastMinutes=(int)((control.left()+59999L)/60000L);
        PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,FocusService.class).setAction(END),PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this,CHANNEL)
            .setContentTitle(!ear.isEmpty()?"Pisco · Ganhando pontos":!gaining?"Pisco · Controle ativo":held==Budget.COUNTING?"Pisco · Ganhando pontos":"Pisco · Contagem em espera")
            .setContentText(!ear.isEmpty()?"Ouvindo "+control.name(ear)+". A escuta rende mesmo fora da tela."
                :gaining&&held==Budget.IDLE?"Sem toque há 2 min. Toque na tela para voltar a pontuar."
                :gaining&&held==Budget.MENU?"Abra um livro para voltar a pontuar."
                :gaining&&held==Budget.SHARED?"Com dois apps na tela, a leitura não pontua."
                :gaining&&held==Budget.SILENT?"Sem áudio tocando. Dê play para voltar a pontuar."
                :lastMinutes>0?"Saldo de "+lastMinutes+" min nos apps escolhidos.":"Saldo esgotado. Use um app que rende pontos.")
            .setSmallIcon(android.R.drawable.ic_media_pause)
            .setOnlyAlertOnce(true).setOngoing(true).setContentIntent(open)
            .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"Pausar",stop).build()).build();
    }
    @Override public int onStartCommand(Intent in,int flags,int id){
        if(in==null||END.equals(in.getAction())||!control.enabled()||!Access.ready(this)){
            finishSession(in!=null&&END.equals(in.getAction()));return START_NOT_STICKY;
        }
        if(!running.get()){
            try{
                startForeground(ID,status());
                control.connected=true;
                running.set(true);
                previous=System.currentTimeMillis();uptime=SystemClock.elapsedRealtime();tracker.reset(previous);
                control.attention.reset();dark=true;playback.reset();heardAt=0;watch();
                worker=new HandlerThread("PiscoUsage");worker.start();
                query=new Handler(worker.getLooper());query.post(poll);
            }catch(RuntimeException e){finishSession(false);}
        }
        return START_NOT_STICKY;
    }
    private boolean unlocked(){return power.isInteractive()&&!keyguard.isKeyguardLocked();}
    /**
     * Janela de 1 px que só recebe o aviso de que houve um toque fora dela. O Android não entrega a posição
     * dos toques em outros apps, e no Android 12 ou posterior ela chega zerada: é assim que se reconhece o toque alheio.
     */
    private void watch(){
        if(watcher!=null)return;
        View v=new View(this);
        v.setOnTouchListener((view,e)->{
            if(e.getActionMasked()==MotionEvent.ACTION_OUTSIDE)
                control.attention.touch(System.currentTimeMillis(),Build.VERSION.SDK_INT<31||(e.getX()==0&&e.getY()==0));
            return false;
        });
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(1,1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
            |WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.START;p.setTitle("Pisco · Presença");
        try{windows.addView(v,p);watcher=v;}catch(RuntimeException ignored){}
    }
    private final Runnable poll=new Runnable(){
        @Override public void run(){
            if(!running.get())return;
            if(!control.enabled()||!Access.ready(FocusService.this)){
                main.post(()->finishSession(false));return;
            }
            long now=System.currentTimeMillis(),elapsed=SystemClock.elapsedRealtime();
            boolean awake=unlocked();
            boolean gap=!UsageTracker.safeGap(now-previous,elapsed-uptime);
            if(!awake||gap)tracker.reset(now);
            if(awake&&dark)control.attention.wake(now);
            boolean sound=false;
            try{sound=audio.isMusicActive();}catch(RuntimeException ignored){}
            control.attention.sound(sound);
            // Relógio atrasado pela pessoa: a próxima consulta refaz o estado desde o começo.
            if(heardAt>now)heardAt=0;
            // Com a tela apagada só os eventos de reprodução interessam, e só enquanto há áudio.
            if(!awake&&sound&&now-heardAt>=DARK_QUERY)hear(heardAt>0?heardAt-UsageTracker.OVERLAP:now-UsageTracker.LOOKBACK,now);
            // Audiolivro com a tela apagada ou bloqueada: rende enquanto o app de escuta segue tocando.
            String who="";
            if(awake)listening="";
            else{
                if(!dark){listening=sound&&Readers.audio(front)&&control.earns(front)?front:"";quiet=0;}
                quiet=sound?0:quiet+Math.max(0,now-previous);
                if(gap||quiet>QUIET)listening="";
                String player=playback.app();
                who=control.earns(player)?player:listening;
                if(sound&&!gap&&!who.isEmpty())control.listen(who,now-previous);
            }
            dark=!awake;
            // Só com o aparelho desbloqueado. Após um reset a janela é longa uma vez, para reencontrar o app que já estava aberto.
            if(awake){
                try{
                    UsageEvents list=stats.queryEvents(tracker.window(previous),now+1);
                    if(list==null)tracker.reset(now);
                    else{
                        UsageEvents.Event e=new UsageEvents.Event();
                        while(list.hasNextEvent()){
                            list.getNextEvent(e);
                            if(e.getTimeStamp()<=now){
                                tracker.consume(e.getTimeStamp(),e.getEventType(),e.getPackageName(),e.getClassName());
                                playback.consume(e.getEventType(),e.getPackageName(),e.getClassName());
                            }
                        }
                        heardAt=now;
                    }
                }catch(RuntimeException ex){tracker.reset(now);heardAt=0;}
                who=playback.app();
            }
            previous=now;uptime=elapsed;
            if(!unlocked())tracker.reset(now);
            String current=tracker.current();
            if(awake)front=tracker.beside().isEmpty()?current:"";
            if(running.get())control.account(tracker.finish(now),current,tracker.activity(),tracker.beside(),who);
            main.post(()->update(current));
            if(running.get())query.postDelayed(this,awake?PERIOD:1500);
        }
    };
    /** Atualiza só a reprodução em segundo plano. As trocas de tela ficam para a consulta com o aparelho desbloqueado. */
    private void hear(long from,long now){
        try{
            UsageEvents list=stats.queryEvents(Math.max(0,from),now+1);
            if(list==null){heardAt=0;return;}
            UsageEvents.Event e=new UsageEvents.Event();
            while(list.hasNextEvent()){
                list.getNextEvent(e);
                if(e.getTimeStamp()<=now)playback.consume(e.getEventType(),e.getPackageName(),e.getClassName());
            }
            heardAt=now;
        }catch(RuntimeException ex){heardAt=0;}
    }
    private void update(String id){
        if(!running.get())return;
        if(!control.enabled()||!Access.ready(this)){finishSession(false);return;}
        boolean visible=unlocked()&&!id.isEmpty()&&control.selected(id);
        boolean blocked=visible&&control.blocked(id);
        boolean earn=visible&&control.earns(id);
        int why=earn?control.hold:Budget.COUNTING;
        String heard=control.heard;
        eyes.mode(!earn?Sidekick.SPEND:why==Budget.COUNTING||!heard.isEmpty()?Sidekick.EARN:Sidekick.WAIT);
        if(visible&&!blocked&&control.pet)eyes.show();else eyes.hide();
        if(blocked)showPause(id);else hidePause();
        if(earn!=gaining||why!=held||!heard.equals(ear)||lastMinutes!=(control.left()+59999L)/60000L){
            gaining=earn;held=why;ear=heard;
            try{getSystemService(NotificationManager.class).notify(ID,status());}catch(RuntimeException ignored){}
        }
    }
    private View pausePanel;
    private String pauseFor="";
    private void showPause(String id){
        if(pausePanel!=null&&id.equals(pauseFor))return;
        hidePause();
        PauseScreen screen=new PauseScreen(this,control,id,new PauseScreen.Actions(){
            @Override public void earn(String app){
                Intent launch=getPackageManager().getLaunchIntentForPackage(app);
                navigate(launch!=null?launch:new Intent(FocusService.this,MainActivity.class));
            }
            @Override public void pisco(){navigate(new Intent(FocusService.this,MainActivity.class).setAction("br.com.capi.tempo.LIMIT"));}
            @Override public void home(){navigate(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));}
            @Override public void stop(){finishSession(true);}
        });
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.OPAQUE);
        p.setTitle("Pisco · Saldo esgotado");
        if(Build.VERSION.SDK_INT>=30){
            p.setFitInsetsTypes(0);
            p.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
        try{windows.addView(screen,p);pausePanel=screen;pauseFor=id;}
        catch(RuntimeException ex){finishSession(false);}
    }
    private void navigate(Intent in){
        hidePause();
        try{startActivity(in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
        catch(RuntimeException e){Toast.makeText(this,"Abra o Pisco na tela inicial.",Toast.LENGTH_SHORT).show();}
    }
    private void hidePause(){
        if(pausePanel!=null)try{windows.removeViewImmediate(pausePanel);}catch(RuntimeException ignored){}
        pausePanel=null;pauseFor="";
    }
    /** byUser distingue a pausa pedida pela pessoa de uma parada por falha ou acesso perdido. */
    private void finishSession(boolean byUser){
        running.set(false);
        control.connected=false;
        if(byUser)control.want(false);
        control.enable(false);
        if(worker!=null){worker.quitSafely();worker=null;}
        eyes.release();hidePause();
        if(watcher!=null)try{windows.removeViewImmediate(watcher);}catch(RuntimeException ignored){}
        watcher=null;
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    @Override public void onDestroy(){
        if(running.get())finishSession(false);
        main.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
