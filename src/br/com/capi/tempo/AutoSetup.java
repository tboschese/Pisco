package br.com.capi.tempo;

import android.app.Dialog;
import android.view.*;
import android.widget.*;
import java.util.*;

import static br.com.capi.tempo.QuickPanel.*;

/** Primeira seleção: o Pisco propõe os dois grupos com o que achou instalado e a pessoa confirma. */
final class AutoSetup {
    private final QuickPanel q;
    private final MainActivity host;
    private final Map<String,String> apps;
    private final List<String> earnFound,spendFound;
    private final Set<String> earn=new LinkedHashSet<>(),spend=new LinkedHashSet<>();
    private Button save;
    AutoSetup(QuickPanel panel,Map<String,String> installed){
        q=panel;host=q.host;apps=installed;
        earnFound=q.data.suggested(true);spendFound=q.data.suggested(false);
        earn.addAll(earnFound);spend.addAll(spendFound);
    }
    private void count(){
        int total=earn.size()+spend.size();
        save.setEnabled(total>0);save.setAlpha(total>0?1f:.45f);
        save.setText(total==0?"Marque pelo menos um app":"Usar esta seleção  ·  "+total);
    }
    private void section(LinearLayout rows,boolean plus,List<String> found,Set<String> chosen){
        LinearLayout head=q.add(rows,q.box(true),22);
        head.addView(q.badge(plus?"+":"−",plus?LIME:PEACH,32),q.dp(32),q.dp(32));
        LinearLayout col=q.box(false);q.fill(head,col,12);
        q.add(col,q.text(plus?"Rendem pontos":"Gastam saldo",19,INK,true),0);
        q.add(col,q.text(plus?"Usar estes apps libera tempo.":"Dividem o mesmo saldo do dia.",13,MUTED,false),3);
        for(String id:found){
            q.add(rows,q.appRow(id,apps.get(id),q.data.why(id),true,true,(v,on)->{
                if(on)chosen.add(id);else chosen.remove(id);count();
            }),8);
        }
        if(!found.isEmpty())return;
        TextView empty=q.add(rows,q.text(plus?"Não achei um leitor instalado. Instale um pela loja ou marque outro app na tela inicial depois."
            :"Não achei redes sociais, vídeos ou jogos. Você pode marcar qualquer app na tela inicial depois.",14,MUTED,false),10);
        empty.setBackground(q.shape(PAPER,16));empty.setPadding(q.dp(14),q.dp(13),q.dp(14),q.dp(13));
        if(!plus)return;
        HorizontalScrollView stores=q.add(rows,new HorizontalScrollView(host),8);
        stores.setHorizontalScrollBarEnabled(false);
        LinearLayout links=q.box(true);stores.addView(links);
        for(Map.Entry<String,String> pick:Readers.picks.entrySet()){
            TextView link=q.text(pick.getValue()+"  ↗",15,INK,true);
            q.surface(link,0xffefe1ff,14);link.setPadding(q.dp(14),q.dp(12),q.dp(14),q.dp(12));
            link.setOnClickListener(v->q.store(pick.getKey()));
            LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(-2,-2);cell.rightMargin=q.dp(8);
            links.addView(link,cell);
        }
    }
    void show(){
        Dialog dlg=new Dialog(host,android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout body=q.box(false);body.setBackgroundColor(CREAM);
        int h=q.dp(18),t=q.dp(12);
        body.setPadding(h,t,h,t);
        if(android.os.Build.VERSION.SDK_INT>=30){
            body.setOnApplyWindowInsetsListener((v,in)->{
                android.graphics.Insets bars=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(h+bars.left,t+bars.top,h+bars.right,t+bars.bottom);return WindowInsets.CONSUMED;
            });
        }
        ScrollView scroll=new ScrollView(host);body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout rows=q.box(false);rows.setPadding(0,0,0,t);scroll.addView(rows);
        LinearLayout top=q.add(rows,q.box(true),4);
        Eyes eyes=new Eyes(host);eyes.mood(Eyes.HAPPY);top.addView(eyes,q.dp(64),q.dp(56));
        q.spacer(top);
        top.addView(q.action("Fechar",CREAM,PURPLE,v->dlg.dismiss()));
        boolean any=!earnFound.isEmpty()||!spendFound.isEmpty();
        q.add(rows,q.text(any?"Achei seus apps":"Vamos escolher seus apps",28,INK,true),14);
        q.add(rows,q.text(any?"Confira a sugestão e desmarque o que não fizer sentido. Mensagens, telefone, mapas e o restante ficam livres."
            :"O Pisco não reconheceu apps de leitura ou de distração neste aparelho. Escolha manualmente.",15,MUTED,false),7);
        section(rows,true,earnFound,earn);
        section(rows,false,spendFound,spend);
        save=q.add(body,q.action("",LIME,INK,v->{dlg.dismiss();q.assigned(earn,spend);}),8);
        save.setMinHeight(q.dp(56));save.setMinimumHeight(q.dp(56));save.setTextSize(17);
        q.add(body,q.action("Escolher manualmente",CREAM,PURPLE,v->{dlg.dismiss();q.choose(true);}),4);
        count();
        dlg.setContentView(body);dlg.show();
    }
}
