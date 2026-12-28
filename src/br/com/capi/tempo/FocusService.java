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
    private Sidekick eyes;
    private WindowManager windows;
    private HandlerThread worker;
    private Handler query;
    private long previous,uptime;
    private boolean gaining;
    private int lastMinutes=-1;
    private static final long PERIOD=850;

    @Override public IBinder onBind(Intent intent){return null;}
    @Override public void onCreate(){
        super.onCreate();
        control=Control.get(this);
        stats=getSystemService(UsageStatsManager.class);
        power=getSystemService(PowerManager.class);
        keyguard=getSystemService(KeyguardManager.class);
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
            .setContentTitle(gaining?"Pisco · Ganhando pontos":"Pisco · Controle ativo")
            .setContentText(lastMinutes>0?"Saldo de "+lastMinutes+" min nos apps escolhidos.":"Saldo esgotado. Use um app que rende pontos.")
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
                worker=new HandlerThread("PiscoUsage");worker.start();
                query=new Handler(worker.getLooper());query.post(poll);
            }catch(RuntimeException e){finishSession(false);}
        }
        return START_NOT_STICKY;
    }
    private boolean unlocked(){return power.isInteractive()&&!keyguard.isKeyguardLocked();}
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
            // Só com o aparelho desbloqueado. Após um reset a janela é longa uma vez, para reencontrar o app que já estava aberto.
            if(awake){
                try{
                    UsageEvents list=stats.queryEvents(tracker.window(previous),now+1);
                    if(list==null)tracker.reset(now);
                    else{
                        UsageEvents.Event e=new UsageEvents.Event();
                        while(list.hasNextEvent()){
                            list.getNextEvent(e);
                            if(e.getTimeStamp()<=now)
                                tracker.consume(e.getTimeStamp(),e.getEventType(),e.getPackageName(),e.getClassName());
                        }
                    }
                }catch(RuntimeException ex){tracker.reset(now);}
            }
            previous=now;uptime=elapsed;
            if(!unlocked())tracker.reset(now);
            String current=tracker.current();
            if(running.get())control.account(tracker.finish(now),current);
            main.post(()->update(current));
            if(running.get())query.postDelayed(this,awake?PERIOD:1500);
        }
    };
    private void update(String id){
        if(!running.get())return;
        if(!control.enabled()||!Access.ready(this)){finishSession(false);return;}
        boolean visible=unlocked()&&!id.isEmpty()&&control.selected(id);
        boolean blocked=visible&&control.blocked(id);
        boolean earn=visible&&control.earns(id);
        if(visible&&!blocked&&control.pet)eyes.show();else eyes.hide();
        if(blocked)showPause(id);else hidePause();
        if(earn!=gaining||lastMinutes!=(control.left()+59999L)/60000L){
            gaining=earn;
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
        stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
    }
    @Override public void onDestroy(){
        if(running.get())finishSession(false);
        main.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
