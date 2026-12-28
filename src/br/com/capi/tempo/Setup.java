package br.com.capi.tempo;

import android.app.Dialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

import static br.com.capi.tempo.QuickPanel.*;

/** Configuração guiada dos acessos. Mostra o estado real de cada um e avança sozinha quando a pessoa volta. */
final class Setup {
    static final int NONE=0,USAGE=1,OVERLAY=2,NOTICE=3;
    private static final String POST="android.permission.POST_NOTIFICATIONS";
    private final QuickPanel q;
    private final MainActivity host;
    private final Dialog dlg;
    private final LinearLayout rows;
    private final Button go;
    private final TextView later;
    /** Acesso que a pessoa foi buscar no Android e ainda não voltou concedido. */
    private int pending=NONE;
    private boolean skipNotice;
    Setup(QuickPanel panel){
        q=panel;host=q.host;
        dlg=new Dialog(host,android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout body=q.box(false);body.setBackgroundColor(CREAM);
        int h=q.dp(18),t=q.dp(12);
        body.setPadding(h,t,h,t);
        if(Build.VERSION.SDK_INT>=30){
            body.setOnApplyWindowInsetsListener((v,in)->{
                android.graphics.Insets bars=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(h+bars.left,t+bars.top,h+bars.right,t+bars.bottom);return WindowInsets.CONSUMED;
            });
        }
        ScrollView scroll=new ScrollView(host);body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        rows=q.box(false);rows.setPadding(0,0,0,t);scroll.addView(rows);
        go=q.add(body,q.action("",LIME,INK,v->advance()),8);
        go.setMinHeight(q.dp(56));go.setMinimumHeight(q.dp(56));go.setTextSize(17);
        later=q.add(body,q.text("",15,PURPLE,true),0);
        later.setGravity(Gravity.CENTER);later.setPadding(0,q.dp(14),0,q.dp(10));
        dlg.setContentView(body);
        dlg.setOnDismissListener(d->host.setupClosed(this));
    }
    boolean showing(){return dlg.isShowing();}
    void show(){refresh();dlg.show();}
    void dismiss(){if(dlg.isShowing())dlg.dismiss();}
    private boolean usage(){return Access.usage(host);}
    private boolean overlay(){return Settings.canDrawOverlays(host);}
    private boolean notice(){
        return Build.VERSION.SDK_INT<33||host.checkSelfPermission(POST)==PackageManager.PERMISSION_GRANTED;
    }
    /** Primeiro passo que ainda falta. A notificação é opcional e pode ser pulada. */
    private int current(){
        return !usage()?USAGE:!overlay()?OVERLAY:!notice()&&!skipNotice?NOTICE:NONE;
    }
    private void card(int step,boolean done,boolean now,String title,String system,String why,String how){
        LinearLayout card=q.add(rows,q.box(true),10);card.setGravity(Gravity.TOP);
        card.setBackground(q.shape(now?PAPER:done?0xfff4f8dc:0xfffbf0da,20));card.setPadding(q.dp(14),q.dp(14),q.dp(14),q.dp(15));
        card.addView(q.badge(done?"✓":String.valueOf(step),done?LIME:now?LILAC:0xfff0e2c6,32),q.dp(32),q.dp(32));
        LinearLayout col=q.box(false);q.fill(card,col,12);
        q.add(col,q.text(title,17,now||done?INK:MUTED,true),0);
        q.add(col,q.text(done?"Ativado":system,13,done?0xff4f6b00:PURPLE,true),3);
        if(done)return;
        q.add(col,q.text(why,14,MUTED,false),7);
        if(!now)return;
        TextView guide=q.add(col,q.text(pending==step?"Ainda não está ativado. "+how:how,14,INK,pending==step),9);
        guide.setBackground(q.shape(pending==step?0xffffe3cc:0xfff1e2ff,12));guide.setPadding(q.dp(11),q.dp(9),q.dp(11),q.dp(9));
        if(step!=NOTICE&&(pending==step||locked()))unlock(col);
    }
    /** A partir do Android 15 a chave fica cinza em apps instalados por arquivo. No 13 e 14 a trava não cobre estes acessos. */
    private boolean locked(){return Build.VERSION.SDK_INT>=35&&Access.sideloaded(host);}
    /** Caminho para destravar a configuração restrita, que o Android não explica na própria tela. */
    private void unlock(LinearLayout col){
        LinearLayout help=q.add(col,q.box(false),9);
        help.setBackground(q.shape(0xfffff6e6,12));help.setPadding(q.dp(11),q.dp(10),q.dp(11),q.dp(11));
        q.add(help,q.text("A chave está cinza ou bloqueada?",14,INK,true),0);
        q.add(help,q.text("O Android trava este acesso em apps instalados por arquivo. Para liberar:\n"
            +"1. Toque na chave cinza e em OK no aviso.\n"
            +"2. Abra a página do app pelo botão abaixo.\n"
            +"3. Toque nos três pontos no canto de cima e em Permitir configurações restritas.\n"
            +"4. Volte aqui e abra o acesso de novo.",13,MUTED,false),5);
        q.add(help,q.action("Abrir página do app",LILAC,INK,v->host.appInfo()),9);
    }
    void refresh(){
        int now=current();
        if(pending!=NONE&&pending!=now)pending=NONE;
        rows.removeAllViews();
        LinearLayout top=q.add(rows,q.box(true),4);
        q.spacer(top);
        top.addView(q.action("Fechar",CREAM,PURPLE,v->dlg.dismiss()));
        q.art(rows,now==NONE?"pisco_party":"pisco_key",now==NONE?Eyes.HAPPY:Eyes.AWAKE,now==NONE?170:140);
        q.add(rows,q.text(now==NONE?"Tudo pronto":"Ligar o controle",28,INK,true),10);
        q.add(rows,q.text("O Pisco soma pontos ou desconta tempo conforme o app que você está usando. Os dados ficam neste aparelho.",15,MUTED,false),7);
        boolean u=usage(),o=overlay(),n=notice();
        String name=host.getApplicationInfo().loadLabel(host.getPackageManager()).toString();
        card(USAGE,u,now==USAGE,"Saber qual app está aberto","Acesso aos dados de uso",
            "Permite identificar o app em primeiro plano e por quanto tempo. O Pisco não lê o que você faz dentro dele.",
            "No Android, toque em "+name+" e ligue a chave de acesso ao uso. Depois volte.");
        card(OVERLAY,o,now==OVERLAY,"Mostrar a pausa","Aparecer sobre outros apps",
            "Permite mostrar a tela de pausa quando o saldo acaba e os olhos opcionais na lateral. Também avisa o Pisco de que houve um toque na tela, sem dizer onde, para a leitura parada não pontuar.",
            "No Android, toque em "+name+" e ligue a permissão. Depois volte.");
        if(Build.VERSION.SDK_INT>=33)card(NOTICE,n,now==NOTICE,"Ver o saldo na notificação","Notificações · opcional",
            "Mostra o saldo enquanto o controle está ativo e um botão para pausar.",
            "O Android vai perguntar se o "+name+" pode enviar notificações.");
        q.add(rows,q.text("Você pode pausar quando quiser na tela inicial. O tempo em um leitor conta mesmo se você deixar uma página aberta sem ler.",13,MUTED,false),14);
        go.setText(now==USAGE?"Abrir acesso ao uso":now==OVERLAY?"Abrir permissão de sobreposição":now==NOTICE?"Permitir notificações"
            :q.data.hasApps()?"Iniciar controle":"Escolher apps");
        later.setText(now==NOTICE?"Continuar sem notificação":"Agora não");
        later.setOnClickListener(v->{if(current()==NOTICE){skipNotice=true;refresh();}else dlg.dismiss();});
    }
    private void advance(){
        int now=current();
        if(now==USAGE){pending=USAGE;host.permission(Settings.ACTION_USAGE_ACCESS_SETTINGS,this::usage);}
        else if(now==OVERLAY){pending=OVERLAY;host.permission(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,this::overlay);}
        else if(now==NOTICE){pending=NOTICE;host.askNotifications();}
        else{
            dlg.dismiss();
            if(q.data.hasApps())host.startMonitoring();else q.autoSetup();
        }
    }
}
