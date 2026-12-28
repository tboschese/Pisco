package br.com.capi.tempo;

import android.app.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.text.Normalizer;
import java.util.*;

import static br.com.capi.tempo.QuickPanel.*;

final class AppPicker {
    private final QuickPanel q;
    private final MainActivity host;
    private final boolean earn;
    private final Set<String> picked=new LinkedHashSet<>(), opposite=new HashSet<>();
    private final Map<String,String> apps;
    private final ArrayList<String> order;
    private LinearLayout rows;
    private Button save;
    AppPicker(QuickPanel panel,boolean plus,Map<String,String> installed){
        q=panel;host=q.host;earn=plus;apps=installed;
        Budget b=q.data.b;
        picked.addAll(earn?b.earning:b.selected);picked.retainAll(apps.keySet());
        opposite.addAll(earn?b.selected:b.earning);
        order=new ArrayList<>(apps.keySet());
        order.sort((a,bid)->{
            int r=Integer.compare(rank(a),rank(bid));
            return r!=0?r:apps.get(a).compareToIgnoreCase(apps.get(bid));
        });
    }
    private int rank(String id){
        if(opposite.contains(id))return 4;
        if(q.data.kind(id)==(earn?Catalog.EARN:Catalog.SPEND))return 0;
        return picked.contains(id)?1:2;
    }
    private void count(){
        boolean next=!q.data.hasApps()&&earn&&!picked.isEmpty();
        String action=next?"Próximo":"Salvar";
        save.setText(action+(picked.isEmpty()?"":"  ·  "+picked.size()));
    }
    private static String key(String s){
        return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);
    }
    private void section(String s){
        q.add(rows,q.text(s,14,PURPLE,true),14);
    }
    private void render(String query){
        rows.removeAllViews();
        String term=key(query.trim());
        if(earn){
            HorizontalScrollView carousel=new HorizontalScrollView(host);
            LinearLayout links=q.box(true);
            for(Map.Entry<String,String> item:Readers.picks.entrySet()){
                String id=item.getKey();
                if(apps.containsKey(id)||!key(item.getValue()+" "+Readers.type(id)+" "+id).contains(term))continue;
                LinearLayout entry=q.box(false);
                entry.setPadding(q.dp(13),q.dp(9),q.dp(14),q.dp(9));
                q.surface(entry,0xffefe1ff,14);
                q.add(entry,q.text(item.getValue()+"  ↗",15,INK,true),0);
                q.add(entry,q.text(Readers.type(id),13,PURPLE,false),3);
                entry.setOnClickListener(v->q.store(id));
                LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(-2,-2);
                cell.rightMargin=q.dp(8);links.addView(entry,cell);
            }
            if(links.getChildCount()>0){
                section("Leitura e audiolivros na Play Store");
                carousel.addView(links);q.add(rows,carousel,7);
            }
        }
        int last=-1;
        for(String id:order){
            String name=apps.get(id);
            if(!key(name+" "+id+(Readers.picks.containsKey(id)?" "+Readers.type(id):"")).contains(term))continue;
            int now=rank(id);if(now==1)now=2;
            if(now!=last){
                section(now==0?(earn?"Sugestões de leitura":"Sugestões de distração"):now==4?(earn?"Já gastam saldo":"Já rendem pontos"):"No seu celular");
                last=now;
            }
            q.add(rows,q.appRow(id,name,now==0?q.data.why(id):null,picked.contains(id),now!=4,(v,on)->{
                if(on)picked.add(id);else picked.remove(id);count();
            }),6);
        }
        if(last==4)q.add(rows,q.text("Para mover um app, tire-o primeiro do outro grupo.",13,MUTED,false),6);
        if(rows.getChildCount()==0)q.add(rows,q.text("Nenhum app encontrado.",16,MUTED,false),18);
    }
    void show(){
        Dialog dlg=new Dialog(host,android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout body=q.box(false);body.setBackgroundColor(CREAM);
        int h=q.dp(18),t=q.dp(12);
        body.setPadding(h,t,h,t);
        if(android.os.Build.VERSION.SDK_INT>=30){
            body.setOnApplyWindowInsetsListener((v,in)->{
                android.graphics.Insets bars=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(h+bars.left,t+bars.top,h+bars.right,t+bars.bottom);return WindowInsets.CONSUMED;
            });
        }
        LinearLayout top=q.add(body,q.box(true),0);
        q.fill(top,q.text(earn?"Rendem pontos":"Gastam saldo",23,INK,true),0);
        top.addView(q.action("Fechar",CREAM,PURPLE,v->dlg.dismiss()));
        q.add(body,q.text(earn?"Marque os apps que vão render pontos. Vale o tempo com o app sozinho na tela e um toque a cada 2 min.":"Os apps marcados dividem o mesmo saldo diário. Quando ele acaba, o Pisco mostra uma pausa.",14,MUTED,false),7);
        EditText filter=q.add(body,new EditText(host),14);filter.setHint("Buscar app");filter.setSingleLine(true);
        filter.setTextSize(16);filter.setBackground(q.shape(PAPER,13));filter.setPadding(q.dp(14),q.dp(12),q.dp(12),q.dp(12));
        ScrollView sc=new ScrollView(host);body.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        rows=q.box(false);rows.setPadding(0,0,0,t);sc.addView(rows);
        save=q.add(body,q.action("Salvar",LIME,INK,v->{dlg.dismiss();q.commit(earn,picked);}),10);
        count();render("");
        filter.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int st,int before,int count){}
            public void afterTextChanged(Editable s){render(s.toString());sc.scrollTo(0,0);}
        });
        dlg.setContentView(body);
        dlg.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dlg.show();
    }
}
