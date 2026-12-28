package br.com.capi.tempo;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class QuickPanel extends ScrollView {
    static final int INK=0xff291c38,CREAM=0xfffff4df,LIME=0xffd3ff32,LILAC=0xffe1c7ff,
        PAPER=0xfffffdf8,MUTED=0xff685974,PURPLE=0xff694096,PEACH=0xffffd1ab;
    final MainActivity host;
    final Control data;
    private final TextView time,points,breakdown,rule,hint,active,status;
    private final TextView[] groupText=new TextView[2];
    private final LinearLayout[] groupIcons=new LinearLayout[2];
    private final View[] steps=new View[Budget.RATIOS.length];
    private final Button start;
    private final ProgressBar meter;
    private final LinearLayout launchers,intro,groups;
    private final Eyes eyes;
    private boolean fetching;
    private long lastBonus=-1, lastSpent=-1, lastProgress=-1,lastDay=-1;
    private boolean lastEnabled,lastConnected,lastReady,lastWanted;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    GradientDrawable shape(int bg,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(bg);g.setCornerRadius(dp(radius));return g;
    }
    void surface(View v,int color,int r){
        v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x26866a98),shape(color,r),null));
    }
    LinearLayout box(boolean row){
        LinearLayout l=new LinearLayout(host);
        l.setOrientation(row?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if(row)l.setGravity(Gravity.CENTER_VERTICAL);return l;
    }
    <T extends View> T add(LinearLayout l,T v,int top){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(top);l.addView(v,p);return v;
    }
    void fill(LinearLayout row,View child,int margin){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.leftMargin=dp(margin);row.addView(child,p);
    }
    /** Espaço elástico entre itens de uma linha. Altura zero para não esticar a linha. */
    void spacer(LinearLayout row){row.addView(new View(host),new LinearLayout.LayoutParams(0,0,1));}
    /** Ilustração centralizada com a altura dada. */
    View art(LinearLayout parent,String name,int fallbackMood,int height){
        View v=Art.sticker(host,name,fallbackMood);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(height));p.gravity=Gravity.CENTER_HORIZONTAL;
        parent.addView(v,p);return v;
    }
    TextView text(String s,int size,int color,boolean bold){
        TextView v=new TextView(host);v.setText(s);v.setTextColor(color);v.setTextSize(size);
        v.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));
        v.setIncludeFontPadding(false);return v;
    }
    Button action(String s,int bg,int fg,View.OnClickListener fn){
        Button b=new Button(host);b.setText(s);b.setTextColor(fg);b.setAllCaps(false);
        b.setTextSize(16);b.setTypeface(Typeface.DEFAULT_BOLD);b.setLetterSpacing(0);
        b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setPadding(dp(12),dp(10),dp(12),dp(10));
        surface(b,bg,16);b.setStateListAnimator(null);b.setOnClickListener(fn);return b;
    }
    /** Selo redondo com um sinal ou número. */
    TextView badge(String mark,int color,int size){
        TextView v=text(mark,size*5/9,INK,true);v.setBackground(shape(color,size/3));v.setGravity(Gravity.CENTER);
        v.setMinimumWidth(dp(size));v.setMinimumHeight(dp(size));return v;
    }
    /** Linha de app com ícone e caixa de seleção. A linha toda alterna a escolha. */
    LinearLayout appRow(String id,String title,String note,boolean on,boolean enabled,CompoundButton.OnCheckedChangeListener changed){
        LinearLayout row=box(true);surface(row,PAPER,16);row.setPadding(dp(12),dp(8),dp(6),dp(8));row.setMinimumHeight(dp(56));
        ImageView icon=new ImageView(host);Icons.into(icon,id);row.addView(icon,dp(38),dp(38));
        LinearLayout col=box(false);fill(row,col,12);
        add(col,text(title,16,enabled?INK:MUTED,true),0);
        if(note!=null&&!note.isEmpty())add(col,text(note,13,MUTED,false),2);
        CheckBox check=new CheckBox(host);check.setChecked(on);check.setEnabled(enabled);check.setContentDescription(title);
        check.setOnCheckedChangeListener(changed);row.addView(check);
        row.setEnabled(enabled);row.setOnClickListener(v->check.toggle());
        return row;
    }
    private LinearLayout group(boolean earn){
        int i=earn?0:1;
        LinearLayout card=box(false);surface(card,PAPER,22);card.setPadding(dp(14),dp(14),dp(14),dp(14));
        LinearLayout top=add(card,box(true),0);
        top.addView(badge(earn?"+":"−",earn?LIME:PEACH,34),dp(34),dp(34));
        spacer(top);
        top.addView(text("›",24,PURPLE,false));
        add(card,text(earn?"Rendem pontos":"Gastam saldo",17,INK,true),11);
        groupIcons[i]=add(card,box(true),9);groupIcons[i].setMinimumHeight(dp(30));
        groupText[i]=add(card,text("",13,MUTED,false),8);
        groupText[i].setMinLines(2);groupText[i].setMaxLines(2);groupText[i].setEllipsize(TextUtils.TruncateAt.END);
        card.setOnClickListener(v->choose(earn));return card;
    }
    private void icons(LinearLayout strip,Set<String> ids){
        strip.removeAllViews();
        int shown=0;
        for(String id:ids){
            if(shown==4)break;
            ImageView icon=new ImageView(host);Icons.into(icon,id);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(30),dp(30));p.rightMargin=dp(6);
            strip.addView(icon,p);shown++;
        }
        if(ids.size()>shown)strip.addView(text("+"+(ids.size()-shown),13,PURPLE,true));
        for(int i=shown;ids.isEmpty()&&i<3;i++){
            View empty=new View(host);empty.setBackground(shape(0xfff3e7cf,10));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(30),dp(30));p.rightMargin=dp(6);
            strip.addView(empty,p);
        }
    }
    private void step(LinearLayout parent,String number,String title,String note){
        LinearLayout row=add(parent,box(true),12);
        row.addView(badge(number,LILAC,30),dp(30),dp(30));
        LinearLayout col=box(false);fill(row,col,12);
        add(col,text(title,16,INK,true),0);add(col,text(note,13,MUTED,false),3);
    }
    QuickPanel(MainActivity a,Control c){
        super(a);host=a;data=c;setBackgroundColor(CREAM);setFillViewport(true);
        LinearLayout body=box(false);body.setPadding(dp(19),dp(14),dp(19),dp(24));addView(body);
        LinearLayout brand=add(body,box(true),0);
        TextView logo=text("Pisco",30,INK,true);logo.setLetterSpacing(-.05f);fill(brand,logo,2);
        brand.addView(action("Ajustes",PAPER,PURPLE,v->options()));

        LinearLayout card=add(body,box(false),14);
        surface(card,INK,28);card.setPadding(dp(20),dp(18),dp(18),dp(18));
        LinearLayout top=add(card,box(true),0);
        LinearLayout left=box(false);fill(top,left,0);
        status=text("",12,LIME,true);status.setPadding(dp(10),dp(5),dp(10),dp(5));
        left.addView(status,new LinearLayout.LayoutParams(-2,-2));
        add(left,text("Saldo de hoje",15,LILAC,true),13);
        time=add(left,text("",44,CREAM,true),3);time.setLetterSpacing(-.04f);time.setMaxLines(1);
        eyes=new Eyes(a);top.addView(eyes,dp(104),dp(90));
        meter=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);meter.setMax(1000);
        meter.setProgressTintList(android.content.res.ColorStateList.valueOf(LIME));
        meter.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff5f4b72));
        add(card,meter,8);
        LinearLayout foot=add(card,box(true),8);
        breakdown=text("",14,CREAM,false);fill(foot,breakdown,0);
        points=text("",13,INK,true);points.setBackground(shape(LIME,12));points.setPadding(dp(10),dp(5),dp(10),dp(5));
        foot.addView(points);
        card.setOnClickListener(v->details());
        hint=add(body,text("",14,MUTED,false),9);

        intro=add(body,box(false),12);intro.setBackground(shape(PAPER,22));intro.setPadding(dp(16),dp(16),dp(16),dp(18));
        art(intro,"pisco_read",Eyes.HAPPY,168);
        add(intro,text("Como funciona",18,INK,true),8);
        step(intro,"1","Leia no app que você já usa","Kindle, leitor de PDF ou outro app que você marcar.");
        step(intro,"2","Ganhe tempo","No começo, 10 min de leitura liberam 30 min.");
        step(intro,"3","Gaste onde quiser","O saldo vale para os apps de distração que você escolher. O resto fica livre.");

        groups=add(body,box(true),12);groups.setBaselineAligned(false);
        LinearLayout.LayoutParams half=new LinearLayout.LayoutParams(0,-1,1);
        groups.addView(group(true),half);
        half=new LinearLayout.LayoutParams(0,-1,1);half.leftMargin=dp(10);
        groups.addView(group(false),half);

        LinearLayout levels=add(body,box(true),10);surface(levels,0xfff1e2ff,18);
        levels.setPadding(dp(14),dp(13),dp(14),dp(13));levels.setOnClickListener(v->levels());
        LinearLayout ladder=box(false);fill(levels,ladder,0);
        rule=add(ladder,text("",15,INK,true),0);
        LinearLayout bars=add(ladder,box(true),8);
        for(int i=0;i<steps.length;i++){
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(28),dp(6));p.rightMargin=dp(5);
            bars.addView(steps[i]=new View(a),p);
        }
        levels.addView(text("›",24,PURPLE,false));

        start=add(body,action("",LIME,INK,v->{
            if(!data.hasApps())autoSetup();
            else if(data.enabled()){host.stopMonitoring();update();}
            else host.resume();
        }),16);
        start.setMinHeight(dp(56));start.setMinimumHeight(dp(56));start.setTextSize(17);
        active=add(body,text("",13,MUTED,false),8);active.setGravity(Gravity.CENTER);
        launchers=add(body,box(false),0);
        LinearLayout tools=add(body,box(true),16);
        fill(tools,action("Exercícios",LILAC,INK,v->host.full("exercise")),0);
        fill(tools,action("Meu dia",PAPER,PURPLE,v->details()),9);
        update();
    }
    static String duration(long ms){
        long s=(Math.max(0,ms)+999)/1000;
        return s==0?"0 min":s<60?s+" s":s/60+" min"+(s%60>0?" "+s%60+" s":"");
    }
    String summary(Set<String> ids,String fallback){
        if(ids.isEmpty())return fallback;
        List<String> chosen=new ArrayList<>();
        for(String id:ids)if(chosen.size()<2)chosen.add(data.name(id));
        return TextUtils.join(", ",chosen)+(ids.size()>2?" e mais "+(ids.size()-2):"");
    }
    void refreshBalance(){
        data.today();
        boolean ready=Access.ready(host);
        synchronized(data){
            Budget b=data.b;
            if(lastBonus==b.bonus&&lastSpent==b.used()&&lastProgress==b.progress&&lastDay==b.day&&lastEnabled==b.enabled
                &&lastConnected==data.connected&&lastReady==ready&&lastWanted==data.wanted)return;
            lastBonus=b.bonus;lastSpent=b.used();lastDay=b.day;lastProgress=b.progress;lastEnabled=b.enabled;
            lastConnected=data.connected;lastReady=ready;lastWanted=data.wanted;
            time.setTextSize(b.left()>=6000000L?32:b.left()%Budget.MIN!=0?36:44);time.setText(duration(b.left()));
            long n=b.bonus/Budget.MIN;
            points.setText("+"+n+(n==1?" ponto":" pontos"));
            meter.setProgress((int)(1000*b.left()/Math.max(1,b.base+b.bonus)));
            breakdown.setText("Início "+duration(b.base)+"  •  Uso "+duration(b.used()));
            rule.setText("Nível "+b.level()+"  •  10 min rendem "+b.rate()/10+" pontos");
            for(int i=0;i<steps.length;i++)steps[i].setBackground(shape(i<b.level()?PURPLE:0x33694096,3));
            hint.setText(b.progress==0?"1 ponto libera 1 minuto nos apps que gastam saldo.":"Mais "+duration(b.untilPoint())+" para ganhar 1 minuto.");
            boolean any=data.hasApps(),on=b.enabled,lost=any&&!on&&data.wanted&&!ready;
            status.setText(!any?"Primeiros passos":on?(data.connected?"●  Controle ativo":"Ativando…"):lost?"●  Falta um acesso":"●  Pausado");
            status.setTextColor(on||!any?LIME:lost?PEACH:LILAC);status.setBackground(shape(on||!any?0x2ed3ff32:0x26ffffff,11));
            eyes.mood(!any?Eyes.AWAKE:!on?Eyes.SLEEPY:b.bonus>0?Eyes.HAPPY:Eyes.AWAKE);
            start.setText(!any?"Encontrar meus apps":on?"Pausar controle":lost?"Concluir configuração":"Iniciar controle");
            surface(start,on?PAPER:LIME,18);
            active.setText(!any?"O Pisco sugere os apps e você confirma.":lost?"O Android desligou um acesso. Sem ele o tempo não é contado."
                :!on?"Controle pausado • O tempo não está sendo contado":data.connected?"Controle ativo • O saldo renova à meia-noite":"Ativando o controle…");
            intro.setVisibility(any?GONE:VISIBLE);groups.setVisibility(any?VISIBLE:GONE);
        }
    }
    void update(){
        lastDay=-1;refreshBalance();
        Set<String> earning,spending;
        synchronized(data){earning=new LinkedHashSet<>(data.b.earning);spending=new LinkedHashSet<>(data.b.selected);}
        icons(groupIcons[0],earning);icons(groupIcons[1],spending);
        groupText[0].setText(summary(earning,"Toque para escolher onde ganhar"));
        groupText[1].setText(summary(spending,"Toque para escolher o que limitar"));
        launchers.removeAllViews();
        if(!earning.isEmpty()){
            add(launchers,text("Ganhar agora",19,INK,true),22);
            for(String id:earning){
                LinearLayout row=add(launchers,box(true),8);surface(row,PAPER,16);
                row.setPadding(dp(12),dp(9),dp(14),dp(9));row.setMinimumHeight(dp(54));
                ImageView icon=new ImageView(host);Icons.into(icon,id);row.addView(icon,dp(34),dp(34));
                fill(row,text(data.name(id),16,INK,true),12);
                row.addView(text("Abrir  ↗",14,PURPLE,true));
                row.setOnClickListener(v->{
                    if(data.enabled())open(id);
                    else new AlertDialog.Builder(host).setTitle("Controle pausado")
                      .setMessage("Ative o controle para ganhar pontos ao usar "+data.name(id)+".")
                      .setPositiveButton("Ativar",(d,i)->host.resume()).setNegativeButton("Abrir sem pontuar",(d,i)->open(id)).show();
                });
            }
        }
    }
    /** Primeiro uso: lê os apps instalados e abre a seleção já sugerida. */
    void autoSetup(){
        if(fetching)return;
        fetching=true;start.setText("Procurando no aparelho…");
        new Thread(()->{
            Map<String,String> result;
            try{result=data.available();}catch(RuntimeException e){result=null;}
            final Map<String,String> all=result;
            host.runOnUiThread(()->{
                fetching=false;if(host.isFinishing()||host.isDestroyed())return;
                update();
                if(all==null){toast("Não consegui listar os apps. Tente de novo.");return;}
                new AutoSetup(this,all).show();
            });
        },"PiscoApps").start();
    }
    void assigned(Set<String> earn,Set<String> spend){
        try{
            data.assign(earn,spend);update();
            if(data.hasApps())host.consent();
        }catch(IllegalArgumentException ex){toast("A lista mudou. Escolha os apps de novo.");}
    }
    void open(String id){
        try{
            Intent in=host.getPackageManager().getLaunchIntentForPackage(id);
            if(in==null)throw new ActivityNotFoundException();
            host.startActivity(in);
        }catch(RuntimeException ex){toast("Este app não está disponível. Revise sua seleção.");}
    }
    void toast(String s){Toast.makeText(host,s,Toast.LENGTH_LONG).show();}
    void store(String id){
        if(!Readers.picks.containsKey(id))return;
        try{host.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://play.google.com/store/apps/details?id="+id)));}
        catch(RuntimeException ex){toast("Procure "+Readers.picks.get(id)+" na Play Store.");}
    }
    void choose(boolean earn){
        if(fetching)return;
        fetching=true;
        groupText[earn?0:1].setText("Buscando no aparelho…");
        new Thread(()->{
            Map<String,String> result;
            try{result=data.available();}catch(RuntimeException e){result=null;}
            final Map<String,String> all=result;
            host.runOnUiThread(()->{
                fetching=false;if(host.isFinishing()||host.isDestroyed())return;
                update();
                if(all==null){toast("Não consegui listar os apps. Tente de novo.");return;}
                new AppPicker(this,earn,all).show();
            });
        },"PiscoApps").start();
    }
    void commit(boolean earn,Set<String> ids){
        try{
            boolean first=!data.hasApps();
            data.choose(earn,ids);
            if(!data.hasApps())host.stopMonitoring();
            update();
            if(first&&earn&&!ids.isEmpty()&&data.b.selected.isEmpty())choose(false);
        }catch(IllegalArgumentException ex){toast("A lista mudou. Escolha os apps de novo.");}
    }
    private LinearLayout sheet(){
        LinearLayout wrap=box(false);wrap.setPadding(dp(22),dp(14),dp(22),dp(15));return wrap;
    }
    private ScrollView scroll(LinearLayout wrap){ScrollView sc=new ScrollView(host);sc.addView(wrap);return sc;}
    private void details(){
        LinearLayout wrap=sheet();
        synchronized(data){
            Budget b=data.b;
            add(wrap,text("Saldo inicial de "+duration(b.base),17,INK,true),0);
            add(wrap,text("Uso que rendeu pontos",16,PURPLE,true),18);
            add(wrap,text(duration(b.learned())+" em primeiro plano  •  +"+b.appBonus/Budget.MIN+" pts",15,INK,false),5);
            for(String id:b.reading.keySet())add(wrap,text(data.name(id)+"   •   "+duration(b.reading.get(id)),14,MUTED,false),6);
            if(b.bonus>b.appBonus)add(wrap,text("Outras atividades   +"+(b.bonus-b.appBonus)/Budget.MIN+" pts",15,INK,false),10);
            add(wrap,text("Saldo gasto",16,PURPLE,true),18);
            if(b.usage.isEmpty())add(wrap,text("Nenhum minuto gasto ainda.",15,INK,false),4);
            for(String id:b.usage.keySet())add(wrap,text(data.name(id)+"   −   "+duration(b.usage.get(id)),15,INK,false),6);
            add(wrap,text("Você ainda tem "+duration(b.left())+".",17,INK,true),20);
        }
        add(wrap,text("O saldo e os pontos recomeçam à meia-noite. A contagem considera o app aberto com a tela desbloqueada. O Pisco não verifica o conteúdo nem se você leu.",14,MUTED,false),12);
        new AlertDialog.Builder(host).setTitle("Meu dia").setView(scroll(wrap)).setPositiveButton("Fechar",null).show();
    }
    private CheckBox check(LinearLayout l,String title,boolean on){
        CheckBox v=add(l,new CheckBox(host),7);v.setText(title);v.setChecked(on);v.setTextColor(INK);
        v.setMinHeight(dp(42));return v;
    }
    private void levels(){
        LinearLayout wrap=sheet();
        add(wrap,text("Cada ponto libera um minuto. Escolha como os próximos minutos vão render.",15,INK,false),0);
        RadioGroup radios=add(wrap,new RadioGroup(host),8);radios.setOrientation(RadioGroup.VERTICAL);
        for(int i=0;i<=Budget.RATIOS.length;i++){
            RadioButton button=new RadioButton(host);button.setId(500+i);
            button.setText(i==0?"Automático por semana":"Nível "+i+"   •   10 min → "+Budget.RATIOS[i-1]/10+" pontos");
            button.setTextSize(15);button.setTextColor(INK);button.setMinHeight(dp(48));
            radios.addView(button,new RadioGroup.LayoutParams(-1,-2));
        }
        radios.check(500+data.b.mode);
        add(wrap,text("O automático começa ao ativar o primeiro app que rende pontos. O nível avança a cada 7 dias até o nível 4. Escolher um nível fixa a taxa e mantém o saldo já ganho.",14,MUTED,false),10);
        if(data.b.start>0)add(wrap,text("Semana "+data.b.week()+" do plano",14,PURPLE,true),8);
        new AlertDialog.Builder(host).setTitle("Níveis de recompensa").setView(scroll(wrap))
            .setPositiveButton("Salvar",(dlg,i)->{data.level(radios.getCheckedRadioButtonId()-500);update();})
            .setNegativeButton("Cancelar",null).show();
    }
    private void options(){
        LinearLayout wrap=sheet();
        add(wrap,text("Minutos iniciais por dia",16,INK,true),0);
        EditText minutes=add(wrap,new EditText(host),2);
        minutes.setInputType(InputType.TYPE_CLASS_NUMBER);minutes.setSingleLine(true);
        minutes.setText(String.valueOf(data.b.base/Budget.MIN));minutes.setSelectAllOnFocus(true);
        add(wrap,text("Para mudar a recompensa, toque no nível na tela inicial.",14,MUTED,false),6);
        CheckBox pet=check(wrap,"Mostrar o Pisco na lateral",data.pet);
        CheckBox voice=check(wrap,"Falar o saldo ao tocar",data.voice);
        voice.setEnabled(data.pet);pet.setOnCheckedChangeListener((v,on)->voice.setEnabled(on));
        Button library=add(wrap,action("Meus PDFs no Pisco",LILAC,INK,null),14);
        add(wrap,text("Os apps escolhidos pontuam pelo tempo de uso. Os PDFs do leitor interno mantêm o desafio por capítulo.",13,MUTED,false),9);
        AlertDialog dlg=new AlertDialog.Builder(host).setTitle("Ajustes").setView(scroll(wrap))
            .setPositiveButton("Salvar",null).setNegativeButton("Cancelar",null).create();
        dlg.show();
        library.setOnClickListener(v->{dlg.dismiss();host.full("library");});
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            int m;try{m=Integer.parseInt(minutes.getText().toString());}catch(Exception e){m=-1;}
            if(m<0||m>1440){minutes.setError("Escolha de 0 a 1440 minutos");return;}
            data.options(m,pet.isChecked(),voice.isChecked());
            dlg.dismiss();update();
        });
    }
}
