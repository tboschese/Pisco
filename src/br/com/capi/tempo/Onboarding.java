package br.com.capi.tempo;

import android.app.Dialog;
import android.os.Build;
import android.view.*;
import android.widget.*;

import static br.com.capi.tempo.QuickPanel.*;

/** Apresentação do primeiro uso em três passos: perfil, como funciona e ritmo. Termina na seleção de apps. */
final class Onboarding {
    private static final int LAST=2;
    private static final int[] BASES={10,15,20,30};
    private final QuickPanel q;
    private final MainActivity host;
    private final Dialog dlg;
    private final LinearLayout rows,dots;
    private final Button next;
    private final TextView back;
    private int step,base;
    private String name,account;
    private EditText field;
    Onboarding(QuickPanel panel){
        q=panel;host=q.host;
        name=q.data.profileName;account=q.data.profileAccount;
        base=(int)(q.data.b.base/Budget.MIN);
        dlg=new Dialog(host,android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout body=q.box(false);body.setBackgroundColor(CREAM);
        int h=q.dp(18),t=q.dp(12);
        body.setPadding(h,t,h,t);
        if(Build.VERSION.SDK_INT>=30){
            body.setOnApplyWindowInsetsListener((v,in)->{
                android.graphics.Insets bars=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(h+bars.left,t+bars.top,h+bars.right,t+bars.bottom);return WindowInsets.CONSUMED;
            });
        }
        LinearLayout top=q.add(body,q.box(true),0);
        back=q.text("‹  Voltar",15,PURPLE,true);back.setPadding(0,q.dp(13),q.dp(16),q.dp(13));
        back.setOnClickListener(v->{keep();step--;render();});top.addView(back);
        q.spacer(top);
        top.addView(q.action("Pular",CREAM,PURPLE,v->finish(false)));
        ScrollView scroll=new ScrollView(host);body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        rows=q.box(false);rows.setPadding(0,0,0,t);scroll.addView(rows);
        dots=q.add(body,q.box(true),4);dots.setGravity(Gravity.CENTER);
        next=q.add(body,q.action("",LIME,INK,v->{keep();if(step==LAST)finish(true);else{step++;render();}}),12);
        next.setMinHeight(q.dp(56));next.setMinimumHeight(q.dp(56));next.setTextSize(17);
        dlg.setContentView(body);
        dlg.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        // Voltar do sistema recua um passo. No primeiro, sai do app sem pular a apresentação.
        // Só vale o toque que começou aqui: a soltura de um Voltar iniciado em outra tela é ignorada.
        dlg.setOnKeyListener((d,code,event)->{
            if(code!=KeyEvent.KEYCODE_BACK)return false;
            if(event.getAction()==KeyEvent.ACTION_DOWN){if(event.getRepeatCount()==0)event.startTracking();return true;}
            if(event.getAction()!=KeyEvent.ACTION_UP||!event.isTracking()||event.isCanceled())return true;
            if(step==0)host.moveTaskToBack(true);else{keep();step--;render();}
            return true;
        });
    }
    void show(){render();dlg.show();}
    private void keep(){if(field!=null)name=field.getText().toString();}
    private LinearLayout card(int color){
        LinearLayout card=q.add(rows,q.box(false),14);card.setBackground(q.shape(color,22));
        card.setPadding(q.dp(16),q.dp(16),q.dp(16),q.dp(17));return card;
    }
    private void title(String title,String note){
        q.add(rows,q.text(title,29,INK,true),12).setLetterSpacing(-.02f);
        q.add(rows,q.text(note,16,MUTED,false),8);
    }
    private void render(){
        rows.removeAllViews();field=null;
        back.setVisibility(step==0?View.INVISIBLE:View.VISIBLE);
        dots.removeAllViews();
        for(int i=0;i<=LAST;i++){
            View dot=new View(host);dot.setBackground(q.shape(i==step?PURPLE:0x33694096,4));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(q.dp(i==step?22:8),q.dp(8));p.leftMargin=p.rightMargin=q.dp(3);
            dots.addView(dot,p);
        }
        next.setText(step==LAST?"Encontrar meus apps":"Continuar");
        if(step==0)welcome();else if(step==1)how();else rhythm();
    }
    private void welcome(){
        q.art(rows,"pisco_read",Eyes.HAPPY,176);
        title("Oi, eu sou o Pisco","Eu troco o seu tempo de leitura por tempo nos apps que mais distraem você.");
        LinearLayout me=card(PAPER);
        q.add(me,q.text("Como posso te chamar?",17,INK,true),0);
        field=q.add(me,q.nameField(name),10);
        q.add(me,q.action(account.isEmpty()?"Usar minha conta do Google":"Conta: "+account,LILAC,INK,v->host.pickAccount(email->{
            keep();account=email;if(name.trim().isEmpty())name=Control.nameFrom(email);render();
        })),10);
        q.add(me,q.text("Opcional. O Pisco guarda só o nome e o endereço da conta, neste aparelho. Não pede senha, não lê e-mails e não envia dados.",13,MUTED,false),10);
    }
    private void how(){
        title("Ler vira tempo livre","Você lê onde já lê hoje. O Pisco conta o tempo e libera saldo.");
        LinearLayout deal=card(INK);
        LinearLayout row=q.add(deal,q.box(true),0);
        LinearLayout give=q.box(false);q.fill(row,give,0);
        q.add(give,q.text("10 min",32,CREAM,true),0);q.add(give,q.text("lendo",15,LILAC,true),2);
        row.addView(q.text("→",30,LIME,true));
        LinearLayout get=q.box(false);q.fill(row,get,16);
        q.add(get,q.text("30 min",32,LIME,true),0);q.add(get,q.text("de saldo",15,LILAC,true),2);
        LinearLayout steps=card(PAPER);
        q.step(steps,"1","Leia no app que você já usa","Kindle, leitor de PDF ou outro app que você marcar.");
        q.step(steps,"2","Ganhe pontos","Cada ponto libera 1 minuto. No começo, 20 s de leitura já rendem 1 ponto.");
        q.step(steps,"3","Gaste onde quiser","O saldo vale para os apps de distração que você escolher. Mensagens, mapas e o resto ficam livres.");
        q.step(steps,"4","Acabou o saldo?","O Pisco cobre o app com uma pausa e leva você de volta à leitura.");
    }
    private void rhythm(){
        title("Seu ritmo","Escolha quanto tempo livre você recebe por dia, antes de ganhar pontos. Dá para mudar depois.");
        LinearLayout chips=q.add(rows,q.box(true),16);
        for(int minutes:BASES){
            boolean on=minutes==base;
            Button chip=q.action(minutes+" min",on?INK:PAPER,on?CREAM:INK,v->{base=minutes;render();});
            chip.setContentDescription(minutes+" minutos por dia"+(on?", selecionado":""));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,q.dp(54),1);
            if(chips.getChildCount()>0)p.leftMargin=q.dp(8);
            chips.addView(chip,p);
        }
        LinearLayout goal=card(PAPER);
        LinearLayout head=q.add(goal,q.box(true),0);
        head.addView(q.badge("✓",LIME,34),q.dp(34),q.dp(34));
        LinearLayout col=q.box(false);q.fill(head,col,12);
        q.add(col,q.text("Meta diária: 10 min de leitura",16,INK,true),0);
        q.add(col,q.text("Cada dia com a meta aumenta sua sequência e abre conquistas.",13,MUTED,false),3);
        LinearLayout plan=card(0xfff1e2ff);
        q.add(plan,q.text("Quatro níveis",16,INK,true),0);
        q.add(plan,q.text("A cada 7 dias a recompensa por 10 min diminui um pouco, para a leitura virar rotina sem depender do prêmio.",13,MUTED,false),4);
        LinearLayout ladder=q.add(plan,q.box(true),12);
        for(int i=0;i<Budget.RATIOS.length;i++){
            LinearLayout cell=q.box(false);cell.setBackground(q.shape(PAPER,14));cell.setPadding(q.dp(8),q.dp(9),q.dp(8),q.dp(10));
            q.add(cell,q.text(Budget.RATIOS[i]/10+" min",16,INK,true),0).setGravity(Gravity.CENTER);
            q.add(cell,q.text("Nível "+(i+1),11,MUTED,true),2).setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);if(i>0)p.leftMargin=q.dp(6);
            ladder.addView(cell,p);
        }
    }
    /** Guarda o perfil e marca a apresentação como vista. Ao concluir, segue para a seleção de apps. */
    private void finish(boolean done){
        keep();
        q.data.profile(name,account);
        if(done)q.data.options(base,q.data.pet,q.data.voice);
        q.data.finishOnboarding();
        dlg.dismiss();q.update();
        if(done)q.autoSetup();
    }
}
