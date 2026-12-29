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
    /** Exercícios fora da interface por enquanto. O código da tela e as regras continuam no pacote. */
    static final boolean EXERCISES=false;
    final MainActivity host;
    final Control data;
    private final TextView time,points,breakdown,rule,hint,active,status,rate,streak,streakLabel,goalText,hello,spent,leftText,packText;
    private final ProgressBar goal,pack;
    private final Slides slides;
    private final View[] dots=new View[2];
    private final TextView[] groupText=new TextView[2];
    private final LinearLayout[] groupIcons=new LinearLayout[2];
    private final Button start;
    private final ProgressBar meter;
    private final LinearLayout launchers,intro,groups,ladderStrip,balance;
    private final LinearLayout[] groupCards=new LinearLayout[2];
    private final Eyes eyes;
    private boolean fetching,revealing;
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
        // Marca de três caracteres, como N12, precisa de letra menor para caber numa linha.
        TextView v=text(mark,mark.length()>2?size*2/5:size*5/9,INK,true);v.setSingleLine();v.setBackground(shape(color,size/3));v.setGravity(Gravity.CENTER);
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
        card.setOnClickListener(v->choose(earn));return groupCards[i]=card;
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
    void step(LinearLayout parent,String number,String title,String note){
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
        hello=add(body,text("",15,MUTED,false),0);

        // Cartão principal em páginas: a leitura de hoje é a padrão e o uso dos apps fica ao lado.
        LinearLayout card=balance=add(body,box(false),14);
        surface(card,INK,28);card.setPadding(0,dp(18),0,dp(18));
        LinearLayout bar=add(card,box(true),0);bar.setPadding(dp(20),0,dp(20),0);
        status=text("",12,LIME,true);status.setPadding(dp(10),dp(5),dp(10),dp(5));
        bar.addView(status,new LinearLayout.LayoutParams(-2,-2));
        fill(bar,new View(a),0);
        for(int i=0;i<dots.length;i++){
            LinearLayout.LayoutParams dot=new LinearLayout.LayoutParams(dp(7),dp(7));dot.leftMargin=dp(6);
            bar.addView(dots[i]=new View(a),dot);
        }
        slides=new Slides(a,n->{
            for(int i=0;i<dots.length;i++)if(dots[i]!=null)dots[i].setBackground(shape(i==n?LIME:0x55ffffff,4));
            tip(n);
        });
        card.addView(slides,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout reading=box(false);reading.setPadding(dp(20),dp(12),dp(18),0);
        LinearLayout top=add(reading,box(true),0);
        LinearLayout left=box(false);fill(top,left,0);
        add(left,text("Leitura de hoje",15,LILAC,true),0);
        time=add(left,text("",44,CREAM,true),3);time.setLetterSpacing(-.04f);time.setMaxLines(1);
        eyes=new Eyes(a);top.addView(eyes,dp(104),dp(90));
        pack=add(reading,gauge(LIME),8);
        LinearLayout foot=add(reading,box(true),8);
        packText=text("",14,CREAM,false);fill(foot,packText,0);
        points=text("",13,INK,true);points.setBackground(shape(LIME,12));points.setPadding(dp(10),dp(5),dp(10),dp(5));
        foot.addView(points);
        LinearLayout spending=box(false);spending.setPadding(dp(20),dp(12),dp(20),0);
        LinearLayout row=add(spending,box(true),0);row.setMinimumHeight(dp(90));
        LinearLayout used=box(false);fill(row,used,0);
        add(used,text("Uso de apps hoje",15,LILAC,true),0);
        spent=add(used,text("",44,CREAM,true),3);spent.setLetterSpacing(-.04f);spent.setMaxLines(1);
        LinearLayout rest=box(false);rest.setBackground(shape(0x1fffffff,16));rest.setPadding(dp(14),dp(10),dp(14),dp(11));
        add(rest,text("Saldo",12,LILAC,true),0);leftText=add(rest,text("",22,CREAM,true),2);
        row.addView(rest,new LinearLayout.LayoutParams(-2,-2));
        meter=add(spending,gauge(PEACH),8);
        breakdown=add(spending,text("",14,CREAM,false),8);
        slides.page(reading);slides.page(spending);
        reading.setOnClickListener(v->details());spending.setOnClickListener(v->details());
        hint=add(body,text("",14,MUTED,false),9);

        intro=add(body,box(false),12);intro.setBackground(shape(PAPER,22));intro.setPadding(dp(16),dp(16),dp(16),dp(18));
        art(intro,"pisco_read",Eyes.HAPPY,150);
        add(intro,text("Como funciona",18,INK,true),8);
        step(intro,"1","Leia no app que você já usa","Kindle, leitor de PDF ou outro app que você marcar.");
        step(intro,"2","Ganhe tempo","No começo, 10 min de leitura liberam "+Budget.RATIOS[0]/10+" min.");
        step(intro,"3","Gaste onde quiser","O saldo vale para os apps de distração que você escolher. O resto fica livre.");

        groups=add(body,box(true),12);groups.setBaselineAligned(false);
        LinearLayout.LayoutParams half=new LinearLayout.LayoutParams(0,-1,1);
        groups.addView(group(true),half);
        half=new LinearLayout.LayoutParams(0,-1,1);half.leftMargin=dp(10);
        groups.addView(group(false),half);

        // Jornada: nível, sequência de dias e meta de hoje em um cartão só.
        LinearLayout trail=ladderStrip=add(body,box(false),10);surface(trail,0xfff1e2ff,20);
        trail.setPadding(dp(14),dp(14),dp(14),dp(15));trail.setOnClickListener(v->{if(!reveal(true))journey();});
        LinearLayout head=add(trail,box(true),0);
        LinearLayout ladder=box(false);fill(head,ladder,0);
        rule=add(ladder,text("",16,INK,true),0);
        rate=add(ladder,text("",13,MUTED,false),3);
        LinearLayout run=box(false);run.setBackground(shape(PAPER,14));run.setPadding(dp(14),dp(8),dp(14),dp(9));
        streak=add(run,text("0",26,INK,true),0);streak.setGravity(Gravity.CENTER);
        streakLabel=add(run,text("",11,MUTED,true),1);streakLabel.setGravity(Gravity.CENTER);
        head.addView(run,new LinearLayout.LayoutParams(-2,-2));
        goalText=add(trail,text("",13,INK,true),13);
        goal=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);goal.setMax(1000);
        goal.setProgressTintList(android.content.res.ColorStateList.valueOf(PURPLE));
        goal.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0x33694096));
        add(trail,goal,5);

        start=add(body,action("",LIME,INK,v->{
            if(!data.hasApps())autoSetup();
            else if(data.enabled()){host.stopMonitoring();update();}
            else host.resume();
        }),16);
        start.setMinHeight(dp(56));start.setMinimumHeight(dp(56));start.setTextSize(17);
        active=add(body,text("",13,MUTED,false),8);active.setGravity(Gravity.CENTER);
        launchers=add(body,box(false),0);
        LinearLayout tools=add(body,box(true),16);
        if(EXERCISES)fill(tools,action("Exercícios",LILAC,INK,v->host.full("exercise")),0);
        fill(tools,action("Meu dia",PAPER,PURPLE,v->details()),EXERCISES?9:0);
        update();
    }
    /** Dica sob o cartão principal, conforme a página à mostra. */
    private void tip(int page){
        if(hint!=null)hint.setText(page==0?"Deslize o cartão para ver o uso dos apps. Toque para abrir o seu dia."
            :"Deslize de volta para ver a leitura. Toque para abrir o seu dia.");
    }
    private ProgressBar gauge(int color){
        ProgressBar bar=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(color));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff5f4b72));
        return bar;
    }
    /** Minutos inteiros, com horas a partir de 60. Para totais, sem segundos. */
    static String clock(long ms){
        long m=Math.max(0,ms)/Budget.MIN;
        return m<60?m+" min":m/60+" h"+(m%60>0?" "+m%60+" min":"");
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
    /**
     * Card de nível ainda virado. Abre a revelação do mais antigo e devolve se ela está na tela.
     * Sem pedido da pessoa, espera a tela inicial em foco e o passeio concluído.
     */
    private boolean reveal(boolean asked){
        if(revealing)return true;
        final int next=data.seenLevel+1,top=data.level();
        if(next>top)return false;
        if(!asked&&(!data.toured||!data.hasApps()||!isShown()||!host.hasWindowFocus()))return false;
        revealing=true;
        Reveal.show(this,next,next<top,this::journey,()->{revealing=false;data.sawLevel(next);update();});
        return true;
    }
    void refreshBalance(){
        data.today();
        reveal(false);
        boolean ready=Access.ready(host);
        synchronized(data){
            Budget b=data.b;
            if(lastBonus==b.bonus&&lastSpent==b.used()&&lastProgress==b.progress&&lastDay==b.day&&lastEnabled==b.enabled
                &&lastConnected==data.connected&&lastReady==ready&&lastWanted==data.wanted)return;
            lastBonus=b.bonus;lastSpent=b.used();lastDay=b.day;lastProgress=b.progress;lastEnabled=b.enabled;
            lastConnected=data.connected;lastReady=ready;lastWanted=data.wanted;
            long read=b.learned(),mins=(b.left()+59999L)/Budget.MIN,wait=b.untilPack(),gain=b.reward()/Budget.MIN;
            time.setTextSize(read>=60*Budget.MIN?34:44);time.setText(clock(read));
            spent.setTextSize(b.used()>=60*Budget.MIN?34:44);spent.setText(clock(b.used()));
            points.setText("Saldo "+mins+" min");leftText.setText(mins+" min");
            pack.setProgress((int)(1000*b.progress/Budget.PACK));
            packText.setText(b.progress==0?"10 min de leitura liberam "+gain+" min"
                :"Faltam "+(wait>=Budget.MIN?(wait+59999L)/Budget.MIN+" min":duration(wait))+" para liberar "+gain+" min");
            meter.setProgress((int)(1000*b.left()/Math.max(1,b.base+b.bonus)));
            breakdown.setText("Início "+duration(b.base)+"  •  Ganhos +"+b.bonus/Budget.MIN+" min");
            long total=b.journal.totalRead(read);int lvl=Levels.level(total);
            rule.setText("Nível "+lvl+"  •  "+Levels.NAMES[lvl-1]);
            boolean fresh=lvl>data.seenLevel;
            rate.setText(fresh?"Novo card na coleção. Toque para revelar."
                :lvl>=Levels.NAMES.length?"Coleção completa":"Faltam "+clock(Levels.missing(total)+Budget.MIN-1)+" de leitura para o nível "+(lvl+1));
            rate.setTextColor(fresh?PURPLE:MUTED);
            eyes.tint(data.tint);
            int days=b.journal.streak(b.day,read);
            streak.setText(String.valueOf(days));streakLabel.setText(days==1?"dia seguido":"dias seguidos");
            goalText.setText(read>=Journal.GOAL?"Meta de hoje batida  ✓":"Meta de hoje  •  "+read/Budget.MIN+" de "+Journal.GOAL/Budget.MIN+" min");
            goal.setProgress((int)Math.min(1000,1000*read/Journal.GOAL));
            tip(slides.page());
            boolean any=data.hasApps(),on=b.enabled,lost=any&&!on&&data.wanted&&!ready;
            status.setText(!any?"Primeiros passos":on?(data.connected?"●  Controle ativo":"Ativando…"):lost?"●  Falta um acesso":"●  Pausado");
            status.setTextColor(on||!any?LIME:lost?PEACH:LILAC);status.setBackground(shape(on||!any?0x2ed3ff32:0x26ffffff,11));
            eyes.mood(!any?Eyes.AWAKE:!on?Eyes.SLEEPY:b.bonus>0?Eyes.HAPPY:Eyes.AWAKE);
            start.setText(!any?"Encontrar meus apps":on?"Pausar controle":lost?"Concluir configuração":"Iniciar controle");
            surface(start,on?PAPER:LIME,18);
            active.setText(!any?"O Pisco sugere os apps e você confirma.":lost?"O Android desligou um acesso. Sem ele o tempo não é contado."
                :!on?"Controle pausado • O tempo não está sendo contado":data.connected?"Controle ativo • O saldo renova à meia-noite":"Ativando o controle…");
            intro.setVisibility(any?GONE:VISIBLE);groups.setVisibility(any?VISIBLE:GONE);
            // No primeiro uso o nível ainda não importa. A ação principal precisa caber na tela.
            ladderStrip.setVisibility(any?VISIBLE:GONE);
        }
        if(day!=null&&day.dlg.isShowing())fillDay();
    }
    void update(){
        lastDay=-1;refreshBalance();
        String who=data.profileName;
        hello.setText(who.isEmpty()?"":"Oi, "+who);hello.setVisibility(who.isEmpty()?GONE:VISIBLE);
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
    /** Passeio guiado: um foco por elemento visível da tela inicial. */
    Tour tour(Runnable done){
        Tour t=new Tour(this,done);
        boolean any=data.hasApps(),on=data.enabled();
        slides.go(0);
        t.add(balance,"Seu dia em um cartão","Mostra quanto você leu hoje e quanto falta para liberar mais saldo. Deslize para o lado para ver o uso dos apps de distração e o saldo que resta.",28);
        t.add(groupCards[0],"Onde você ganha","A cada 10 min de leitura nestes apps, entra um pacote de minutos no saldo. Toque no cartão para mudar a lista.",22);
        t.add(groupCards[1],"Onde você gasta","Estes apps dividem o mesmo saldo. Mensagens, mapas e o resto do celular ficam livres.",22);
        t.add(ladderStrip,"Sua jornada","O nível sobe com a leitura acumulada e libera cards e cores do Pisco. Aqui também ficam a sequência de dias e a meta de 10 min.",20);
        t.add(start,on?"Pause quando quiser":"Comece por aqui",on?"O controle está ativo. Este botão pausa a contagem, e ela volta com um toque."
            :any?"Toque neste botão para o Pisco começar a contar o tempo.":"Toque neste botão para o Pisco sugerir os seus apps.",18);
        return t;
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
    private LinearLayout card(LinearLayout parent,int color,int top){
        LinearLayout card=add(parent,box(false),top);card.setBackground(shape(color,22));
        card.setPadding(dp(16),dp(15),dp(16),dp(16));return card;
    }
    private void heading(LinearLayout rows,boolean earn,String title,String total){
        LinearLayout row=add(rows,box(true),22);
        row.addView(badge(earn?"+":"−",earn?LIME:PEACH,32),dp(32),dp(32));
        LinearLayout col=box(false);fill(row,col,12);
        add(col,text(title,19,INK,true),0);add(col,text(total,13,MUTED,false),3);
    }
    private void stat(LinearLayout row,String label,String value,int margin){
        LinearLayout cell=box(false);cell.setBackground(shape(0x1fffffff,14));cell.setPadding(dp(11),dp(9),dp(8),dp(10));
        add(cell,text(label,12,LILAC,true),0);add(cell,text(value,16,CREAM,true),3);
        fill(row,cell,margin);
    }
    /** Linha de uso com barra proporcional ao maior tempo do grupo. */
    private void usage(LinearLayout rows,String id,long ms,long max,int color){
        LinearLayout row=add(rows,box(true),8);row.setBackground(shape(PAPER,16));row.setPadding(dp(12),dp(10),dp(14),dp(11));
        ImageView icon=new ImageView(host);Icons.into(icon,id);row.addView(icon,dp(34),dp(34));
        LinearLayout col=box(false);fill(row,col,12);
        LinearLayout line=add(col,box(true),0);
        TextView name=text(data.name(id),15,INK,true);name.setMaxLines(1);name.setEllipsize(TextUtils.TruncateAt.END);
        fill(line,name,0);line.addView(text(duration(ms),15,INK,true));
        ProgressBar bar=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);
        bar.setProgress((int)Math.max(30,1000*ms/Math.max(1,max)));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(color));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffeadfcb));
        add(col,bar,5);
    }
    private void usages(LinearLayout rows,Map<String,Long> times,int color,String empty){
        if(times.isEmpty()){
            TextView none=add(rows,text(empty,14,MUTED,false),8);none.setBackground(shape(PAPER,16));
            none.setPadding(dp(14),dp(13),dp(14),dp(13));return;
        }
        List<Map.Entry<String,Long>> order=new ArrayList<>(times.entrySet());
        order.sort((x,y)->Long.compare(y.getValue(),x.getValue()));
        for(Map.Entry<String,Long> e:order)usage(rows,e.getKey(),e.getValue(),order.get(0).getValue(),color);
    }
    /** Leitura e distração lado a lado nos últimos 7 dias, na mesma escala. */
    private void versus(LinearLayout rows,Budget b){
        section(rows,"Leitura × distração");
        LinearLayout chart=card(rows,PAPER,10);
        long[] read=b.journal.week(b.day,b.learned()),used=b.journal.weekSpent(b.day,b.used());
        long max=Budget.MIN,sumRead=0,sumUsed=0;
        for(int i=0;i<7;i++){max=Math.max(max,Math.max(read[i],used[i]));sumRead+=read[i];sumUsed+=used[i];}
        LinearLayout cols=add(chart,box(true),0);cols.setGravity(Gravity.BOTTOM);
        String[] letters={"S","T","Q","Q","S","S","D"};
        for(int i=0;i<7;i++){
            LinearLayout day=box(false);day.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
            LinearLayout pair=box(true);pair.setGravity(Gravity.BOTTOM);
            long[] both={read[i],used[i]};
            for(int k=0;k<2;k++){
                View bar=new View(host);bar.setBackground(shape(k==0?0xff9fcc00:0xffff9a57,4));
                LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(11),dp((int)Math.max(both[k]>0?4:2,84*both[k]/max)));
                bp.leftMargin=k==0?0:dp(3);pair.addView(bar,bp);
            }
            day.addView(pair,new LinearLayout.LayoutParams(-2,-2));
            int weekday=java.time.LocalDate.ofEpochDay(b.day-6+i).getDayOfWeek().getValue();
            TextView letter=text(letters[weekday-1],12,i==6?INK:MUTED,i==6);letter.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(5);day.addView(letter,lp);
            cols.addView(day,new LinearLayout.LayoutParams(0,dp(112),1));
        }
        LinearLayout legend=add(chart,box(true),12);
        String[] names={"Leitura  "+clock(sumRead),"Distração  "+clock(sumUsed)};
        for(int k=0;k<2;k++){
            View dot=new View(host);dot.setBackground(shape(k==0?0xff9fcc00:0xffff9a57,5));
            LinearLayout.LayoutParams dp_=new LinearLayout.LayoutParams(dp(10),dp(10));dp_.leftMargin=k==0?0:dp(18);dp_.rightMargin=dp(7);
            legend.addView(dot,dp_);legend.addView(text(names[k],14,INK,true));
        }
        add(chart,text(sumRead+sumUsed<Budget.MIN?"Ainda não há tempo registrado nesta semana."
            :sumRead>=sumUsed?"Em 7 dias, a leitura ficou à frente da distração."
            :"Em 7 dias, a distração passou a leitura em "+clock(sumUsed-sumRead)+".",13,MUTED,false),8);
        add(chart,text("Leitura é o tempo que pontuou nos apps que rendem. Distração é o tempo nos apps que gastam saldo. Os dois só contam com o controle ativo.",13,MUTED,false),6);
    }
    private Page day;
    private void details(){
        if(day!=null)return;
        day=new Page(this,"Meu dia");
        day.dlg.setOnDismissListener(d->day=null);
        fillDay();day.dlg.show();
    }
    /** Refeito a cada mudança de saldo enquanto a página está aberta. */
    private void fillDay(){
        LinearLayout rows=day.rows;rows.removeAllViews();
        synchronized(data){
            Budget b=data.b;
            LinearLayout hero=add(rows,box(false),8);hero.setBackground(shape(INK,26));hero.setPadding(dp(20),dp(18),dp(20),dp(18));
            add(hero,text("Saldo agora",15,LILAC,true),0);
            TextView left=add(hero,text(duration(b.left()),40,CREAM,true),3);left.setLetterSpacing(-.04f);
            LinearLayout stats=add(hero,box(true),14);
            stat(stats,"Início",duration(b.base),0);
            stat(stats,"Ganhos","+"+b.bonus/Budget.MIN+" min",8);
            stat(stats,"Gastos",duration(b.used()),8);
            versus(rows,b);
            heading(rows,true,"Rendeu pontos",duration(b.learned())+" de uso  •  +"+b.appBonus/Budget.MIN+" pts");
            usages(rows,b.reading,0xff9fcc00,"Nenhum app que rende pontos foi usado hoje.");
            long idle=Budget.sum(b.waiting);
            if(idle>=Budget.MIN)add(rows,text("Mais "+duration(idle)+" nesses apps sem pontuar: tela parada, fora do livro ou com outro app na tela.",13,MUTED,false),8);
            if(b.bonus>b.appBonus){
                LinearLayout extra=add(rows,box(true),8);extra.setBackground(shape(PAPER,16));extra.setPadding(dp(14),dp(13),dp(14),dp(13));
                fill(extra,text(EXERCISES?"Exercícios e leitura no Pisco":"Leitura no Pisco",15,INK,true),0);
                extra.addView(text("+"+(b.bonus-b.appBonus)/Budget.MIN+" pts",15,INK,true));
            }
            heading(rows,false,"Gastou saldo",b.usage.isEmpty()?"Os apps marcados dividem o mesmo saldo.":duration(b.used())+" no total");
            usages(rows,b.usage,0xffff9a57,"Nenhum minuto gasto ainda.");
        }
        add(rows,text("O saldo e os pontos recomeçam à meia-noite. A leitura pontua com o app sozinho na tela e um toque nos últimos 2 min. O Pisco percebe que houve toque, sem saber onde, e não vê o conteúdo.",13,MUTED,false),18);
    }
    private void levels(){
        Page page=new Page(this,"Recompensa");
        final int[] pick={data.b.mode};
        final int now=data.b.level(),week=data.b.week();
        final boolean started=data.b.start>0;
        final Runnable[] render=new Runnable[1];
        render[0]=()->{
            LinearLayout rows=page.rows;rows.removeAllViews();
            add(rows,text("O saldo entra em pacotes: fechou 10 min de leitura, liberou. A recompensa diminui aos poucos para a leitura virar rotina.",15,MUTED,false),6);
            for(int i=0;i<=Budget.RATIOS.length;i++){
                final int mode=i;boolean on=pick[0]==i;
                LinearLayout row=add(rows,box(true),10);surface(row,on?0xfff1e2ff:PAPER,20);
                row.setPadding(dp(14),dp(13),dp(16),dp(13));row.setMinimumHeight(dp(64));
                row.addView(badge(i==0?"A":String.valueOf(i),on?LIME:0xfff0e2c6,36),dp(36),dp(36));
                LinearLayout col=box(false);fill(row,col,13);
                add(col,text(i==0?"Automático":"Fase "+i,17,INK,true),0);
                add(col,text(i==0?"Avança uma fase a cada 7 dias"+(started?"  •  semana "+week+", fase "+now:"")
                    :"10 min de leitura liberam "+Budget.RATIOS[i-1]/10+" min de uma vez",13,MUTED,false),3);
                row.addView(text(on?"●":"○",22,PURPLE,false));
                row.setOnClickListener(v->{pick[0]=mode;render[0].run();});
            }
            add(rows,text("O automático começa ao ativar o primeiro app que rende pontos e para na fase 4. Escolher uma fase fixa a recompensa e mantém o saldo já ganho. O nível do Pisco não muda a recompensa.",13,MUTED,false),16);
        };
        render[0].run();
        page.primary(this,"Salvar",v->{data.level(pick[0]);page.dlg.dismiss();update();});
        page.dlg.show();
    }
    private Switch toggle(LinearLayout parent,String title,String note,boolean on,int top){
        LinearLayout row=add(parent,box(true),top);row.setMinimumHeight(dp(52));
        LinearLayout col=box(false);fill(row,col,0);
        add(col,text(title,16,INK,true),0);add(col,text(note,13,MUTED,false),3);
        Switch sw=new Switch(host);sw.setChecked(on);sw.setContentDescription(title);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.leftMargin=dp(10);row.addView(sw,p);
        row.setOnClickListener(v->{if(sw.isEnabled())sw.toggle();});
        return sw;
    }
    EditText nameField(String value){
        EditText name=new EditText(host);name.setSingleLine(true);name.setHint("Seu nome");name.setText(value);
        name.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PERSON_NAME|InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});
        name.setTextSize(18);name.setTextColor(INK);name.setBackground(shape(0xfff7ecd7,14));
        name.setPadding(dp(14),dp(13),dp(14),dp(13));return name;
    }
    private void section(LinearLayout rows,String title){add(rows,text(title,19,INK,true),24);}
    /** Arte de um card. Se a imagem faltar no pacote, entram os olhos sobre um fundo liso. */
    View cardArt(int level,boolean open){
        int id=getResources().getIdentifier(Levels.card(level),"drawable",host.getPackageName());
        if(id==0){
            FrameLayout plain=new FrameLayout(host);plain.setBackground(shape(open?0xff3a2850:0xffeadfc9,16));
            Eyes face=new Eyes(host);face.mood(open?Eyes.HAPPY:Eyes.SLEEPY);if(!open)face.setAlpha(.3f);
            plain.addView(face,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));face.setPadding(dp(14),dp(14),dp(14),dp(14));
            return plain;
        }
        ImageView image=new ImageView(host);image.setImageResource(id);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(shape(0xff3a2850,16));image.setClipToOutline(true);
        if(!open){
            ColorMatrix gray=new ColorMatrix();gray.setSaturation(0);
            image.setColorFilter(new ColorMatrixColorFilter(gray));image.setImageAlpha(46);
            image.setBackground(shape(0xffeadfc9,16));
        }
        return image;
    }
    /** Nível do Pisco, cards colecionáveis e cores. total é a leitura acumulada, com o dia em curso. */
    private void collection(LinearLayout rows,long total,Page page){
        int lvl=Levels.level(total),top=Levels.NAMES.length;
        section(rows,"Nível do Pisco");
        LinearLayout now=card(rows,0xfff1e2ff,10);
        add(now,text("Nível "+lvl+"  •  "+Levels.NAMES[lvl-1],19,INK,true),0);
        ProgressBar way=new ProgressBar(host,null,android.R.attr.progressBarStyleHorizontal);way.setMax(1000);
        way.setProgress(Levels.progress(total));
        way.setProgressTintList(android.content.res.ColorStateList.valueOf(PURPLE));
        way.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0x33694096));
        add(now,way,8);
        add(now,text(lvl>=top?"Você chegou ao último nível e completou a coleção."
            :"Faltam "+clock(Levels.missing(total)+Budget.MIN-1)+" de leitura para o nível "+(lvl+1)+", "+Levels.NAMES[lvl]+". Cada nível libera um card.",13,MUTED,false),8);

        section(rows,"Coleção  •  "+lvl+" de "+top);
        LinearLayout line=null;
        for(int i=1;i<=top;i++){
            if(i%3==1){line=add(rows,box(true),10);line.setBaselineAligned(false);}
            final int n=i;boolean open=i<=lvl,fresh=open&&i>data.seenLevel;
            LinearLayout cell=box(false);
            FrameLayout frame=new FrameLayout(host){
                @Override protected void onMeasure(int w,int h){
                    super.onMeasure(w,MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(w)*3/2,MeasureSpec.EXACTLY));
                }
            };
            frame.addView(fresh?Reveal.back(this,new Eyes(host)):cardArt(i,open),new FrameLayout.LayoutParams(-1,-1));
            if(!fresh){
                GradientDrawable edge=shape(0,16);
                edge.setStroke(dp(open?2:1),open?Reveal.TONES[Levels.rarity(i)]:0x26291c38);frame.setForeground(edge);
            }
            if(!open||fresh){
                TextView lock=text(fresh?"Revelar":"Nível "+i,12,INK,true);lock.setBackground(shape(fresh?LIME:0xf2fffdf8,10));
                lock.setPadding(dp(9),dp(4),dp(9),dp(4));
                frame.addView(lock,new FrameLayout.LayoutParams(-2,-2,fresh?Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL:Gravity.CENTER));
                if(fresh)((FrameLayout.LayoutParams)lock.getLayoutParams()).bottomMargin=dp(10);
            }
            cell.addView(frame,new LinearLayout.LayoutParams(-1,-2));
            TextView name=add(cell,text(fresh?"Card novo":open?Levels.NAMES[i-1]:"Bloqueado",12,open?INK:MUTED,open),5);
            name.setGravity(Gravity.CENTER);name.setMaxLines(2);
            if(fresh){
                cell.setContentDescription("Card novo do nível "+i+". Toque para revelar.");
                cell.setOnClickListener(v->{page.dlg.dismiss();reveal(true);});
            }else if(open){
                cell.setContentDescription("Card "+Levels.NAMES[i-1]+", nível "+i);
                cell.setOnClickListener(v->showCard(n));
            }else cell.setContentDescription("Card bloqueado, nível "+i);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);if(i%3!=1)cp.leftMargin=dp(10);
            line.addView(cell,cp);
        }

        section(rows,"Cor do Pisco");
        LinearLayout colors=card(rows,PAPER,10);
        LinearLayout swatches=add(colors,box(true),0);
        for(int i=0;i<Levels.COLORS.length;i++){
            final int color=i;boolean open=Levels.unlocked(i,lvl),on=open&&data.skin==i;
            LinearLayout cell=box(false);cell.setGravity(Gravity.CENTER_HORIZONTAL);
            Eyes face=new Eyes(host);face.tint(Levels.COLORS[i]);face.mood(open?Eyes.AWAKE:Eyes.SLEEPY);if(!open)face.setAlpha(.35f);
            FrameLayout ring=new FrameLayout(host);ring.setBackground(shape(on?0xffe1c7ff:0x00000000,14));ring.setPadding(dp(5),dp(5),dp(5),dp(5));
            ring.addView(face,new FrameLayout.LayoutParams(dp(38),dp(34)));
            // O ponto mostra a outra metade da dupla, usada no app que gasta saldo.
            GradientDrawable dot=shape(Levels.SPENDING[i],7);dot.setStroke(dp(2),on?0xffe1c7ff:PAPER);
            View pair=new View(host);pair.setBackground(dot);if(!open)pair.setAlpha(.35f);
            ring.addView(pair,new FrameLayout.LayoutParams(dp(14),dp(14),Gravity.BOTTOM|Gravity.END));
            cell.addView(ring,new LinearLayout.LayoutParams(-2,-2));
            TextView label=add(cell,text(open?Levels.COLOR_NAMES[i]:"Nível "+Levels.COLOR_LEVELS[i],11,open?INK:MUTED,on),4);
            label.setGravity(Gravity.CENTER);
            cell.setContentDescription("Cor "+Levels.COLOR_NAMES[i]+(open?(on?", em uso":""):", libera no nível "+Levels.COLOR_LEVELS[i]));
            if(open)cell.setOnClickListener(v->{data.skin(color);page.dlg.dismiss();update();journey();});
            swatches.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
        }
        add(colors,text("Cada cor é uma dupla. A principal aparece na tela inicial e na lateral enquanto você ganha saldo. A do ponto entra na lateral quando o app aberto gasta saldo. Novas duplas chegam nos níveis 3, 5, 7, 9 e 12.",13,MUTED,false),10);
    }
    private void showCard(int level){
        Dialog dlg=new Dialog(host,android.R.style.Theme_Material_NoActionBar);
        LinearLayout body=box(false);body.setBackgroundColor(Reveal.NIGHT);body.setGravity(Gravity.CENTER);
        body.setPadding(dp(34),dp(34),dp(34),dp(34));
        FrameLayout frame=new FrameLayout(host){
            @Override protected void onMeasure(int w,int h){
                int width=Math.min(MeasureSpec.getSize(w),MeasureSpec.getSize(h)*2/3-dp(60));
                super.onMeasure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(width*3/2,MeasureSpec.EXACTLY));
            }
        };
        frame.addView(Reveal.face(this,level),new FrameLayout.LayoutParams(-1,-1));
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-2,-2);fp.gravity=Gravity.CENTER_HORIZONTAL;
        body.addView(frame,fp);
        TextView sub=add(body,text("Toque para fechar",13,LILAC,false),18);sub.setGravity(Gravity.CENTER);
        body.setOnClickListener(v->dlg.dismiss());
        dlg.setContentView(body);dlg.show();
    }
    private void journey(){
        Page page=new Page(this,"Jornada");
        page.dlg.setOnDismissListener(d->update());
        LinearLayout rows=page.rows;
        synchronized(data){
            Budget b=data.b;Journal j=b.journal;
            long read=b.learned();int run=j.streak(b.day,read),level=b.level();
            boolean met=read>=Journal.GOAL;
            LinearLayout hero=add(rows,box(false),8);hero.setBackground(shape(INK,26));hero.setPadding(dp(20),dp(16),dp(16),dp(18));
            LinearLayout top=add(hero,box(true),0);
            TextView big=text(String.valueOf(run),58,CREAM,true);big.setLetterSpacing(-.04f);top.addView(big);
            LinearLayout col=box(false);fill(top,col,14);
            add(col,text(run==1?"dia seguido":"dias seguidos",17,LILAC,true),0);
            add(col,text(met?"Meta de hoje batida.":run>0?"Leia "+duration(Journal.GOAL-read)+" hoje para manter.":"Leia 10 min hoje para começar.",13,CREAM,false),3);
            Eyes face=new Eyes(host);face.mood(met?Eyes.HAPPY:Eyes.AWAKE);face.tint(data.tint);top.addView(face,dp(76),dp(66));
            LinearLayout stats=add(hero,box(true),14);
            int best=j.best(b.day,read);
            stat(stats,"Melhor sequência",best+(best==1?" dia":" dias"),0);
            stat(stats,"Dias com meta",String.valueOf(j.goalDays(read)),8);
            stat(stats,"Total",duration(j.totalRead(read)/Budget.MIN*Budget.MIN),8);

            collection(rows,j.totalRead(read),page);

            section(rows,"Últimos 7 dias");
            LinearLayout chart=card(rows,PAPER,10);
            LinearLayout cols=add(chart,box(true),0);cols.setGravity(Gravity.BOTTOM);
            long[] week=j.week(b.day,read);
            String[] letters={"S","T","Q","Q","S","S","D"};
            for(int i=0;i<7;i++){
                LinearLayout day=box(false);day.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
                long min=week[i]/Budget.MIN;
                TextView amount=text(min>0?String.valueOf(min):"",11,MUTED,true);amount.setGravity(Gravity.CENTER);
                day.addView(amount,new LinearLayout.LayoutParams(-1,-2));
                View bar=new View(host);bar.setBackground(shape(week[i]>=Journal.GOAL?0xff9fcc00:i==6?PURPLE:0xffd9c2f2,6));
                int tall=(int)Math.max(4,76*Math.min(week[i],2*Journal.GOAL)/(2*Journal.GOAL));
                LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(22),dp(tall));bp.topMargin=dp(3);day.addView(bar,bp);
                int weekday=java.time.LocalDate.ofEpochDay(b.day-6+i).getDayOfWeek().getValue();
                TextView letter=text(letters[weekday-1],12,i==6?INK:MUTED,i==6);letter.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(5);day.addView(letter,lp);
                cols.addView(day,new LinearLayout.LayoutParams(0,dp(116),1));
            }
            add(chart,text("Minutos por dia nos apps que rendem pontos. A barra fica verde quando a meta de 10 min é batida.",13,MUTED,false),10);

            section(rows,"Fases de recompensa");
            LinearLayout plan=card(rows,PAPER,10);
            int next=b.mode==0&&b.start>0&&level<Budget.RATIOS.length?7-(int)((b.day-b.start)%7):-1;
            for(int i=1;i<=Budget.RATIOS.length;i++){
                LinearLayout row=add(plan,box(true),i==1?0:12);
                row.addView(badge(i<level?"✓":String.valueOf(i),i<=level?LIME:0xfff0e2c6,34),dp(34),dp(34));
                LinearLayout names=box(false);fill(row,names,12);
                add(names,text("Fase "+i,16,i<=level?INK:MUTED,true),0);
                add(names,text("10 min rendem "+Budget.RATIOS[i-1]/10+" min",13,MUTED,false),2);
                String state=i==level?"Agora":i==level+1&&next>0?"em "+next+(next==1?" dia":" dias"):"";
                if(!state.isEmpty())row.addView(text(state,13,PURPLE,true));
            }
            add(plan,text(b.mode!=0?"Fase fixada por você. O plano automático continua contando as semanas."
                :b.start>0?"O plano avança uma fase a cada 7 dias. Com o hábito formado, você precisa de menos recompensa."
                :"O plano começa quando você ativa o primeiro app que rende pontos.",13,MUTED,false),14);
            add(plan,action("Ajustar recompensa",LILAC,INK,v->{page.dlg.dismiss();levels();}),12);

            section(rows,"Conquistas");
            boolean[] earned=j.badges(b.day,read,b.bonus/Budget.MIN,Levels.level(j.totalRead(read)));
            LinearLayout line=null;
            for(int i=0;i<earned.length;i++){
                if(i%2==0){line=add(rows,box(true),10);line.setBaselineAligned(false);}
                LinearLayout cell=box(false);cell.setBackground(shape(earned[i]?PAPER:0xfffbf0da,18));
                cell.setPadding(dp(13),dp(13),dp(12),dp(14));
                TextView mark=badge(Journal.BADGES[i][0],earned[i]?LIME:0xfff0e2c6,40);
                if(!earned[i])mark.setTextColor(0xffa89a86);
                cell.addView(mark,dp(40),dp(40));
                add(cell,text(Journal.BADGES[i][1],15,earned[i]?INK:MUTED,true),9);
                add(cell,text(earned[i]?"Conquistado":Journal.BADGES[i][2],12,earned[i]?0xff4f6b00:MUTED,earned[i]),3);
                LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-1,1);if(i%2==1)cp.leftMargin=dp(10);
                line.addView(cell,cp);
            }
        }
        add(rows,text("A sequência conta os dias com pelo menos 10 min nos apps que rendem pontos. O histórico fica só neste aparelho.",13,MUTED,false),18);
        page.dlg.show();
    }
    private void options(){
        Page page=new Page(this,"Ajustes");
        LinearLayout me=card(page.rows,PAPER,8);
        add(me,text("Perfil",17,INK,true),0);
        EditText name=add(me,nameField(data.profileName),10);
        add(me,text("Aparece na saudação da tela inicial. Fica só neste aparelho.",13,MUTED,false),9);
        LinearLayout base=card(page.rows,PAPER,10);
        add(base,text("Minutos iniciais por dia",17,INK,true),0);
        add(base,text("Saldo que você recebe todo dia antes de ganhar pontos.",13,MUTED,false),3);
        LinearLayout stepper=add(base,box(true),12);
        EditText minutes=new EditText(host);
        minutes.setInputType(InputType.TYPE_CLASS_NUMBER);minutes.setSingleLine(true);minutes.setGravity(Gravity.CENTER);
        minutes.setTextSize(28);minutes.setTextColor(INK);minutes.setTypeface(Typeface.DEFAULT_BOLD);
        minutes.setBackground(shape(0xfff7ecd7,14));minutes.setPadding(dp(8),dp(8),dp(8),dp(8));
        minutes.setText(String.valueOf(data.b.base/Budget.MIN));minutes.setSelectAllOnFocus(true);
        minutes.setContentDescription("Minutos iniciais por dia");
        View.OnClickListener step=v->{
            int m;try{m=Integer.parseInt(minutes.getText().toString());}catch(Exception e){m=0;}
            int delta=(Integer)v.getTag();
            minutes.setText(String.valueOf(Math.max(0,Math.min(1440,m+delta))));minutes.setError(null);
        };
        Button less=action("−5",LILAC,INK,step),more=action("+5",LILAC,INK,step);
        less.setTag(-5);more.setTag(5);less.setTextSize(18);more.setTextSize(18);
        less.setContentDescription("Diminuir 5 minutos");more.setContentDescription("Aumentar 5 minutos");
        stepper.addView(less,dp(64),dp(56));fill(stepper,minutes,10);
        LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(dp(64),dp(56));right.leftMargin=dp(10);stepper.addView(more,right);
        add(base,text("Para mudar a recompensa, toque no nível na tela inicial.",13,MUTED,false),10);

        LinearLayout side=card(page.rows,PAPER,10);
        Switch pet=toggle(side,"Mostrar o Pisco na lateral","Os olhos ficam na borda enquanto você usa um app marcado. Toque neles para ver o saldo.",data.pet,0);
        Switch voice=toggle(side,"Falar o saldo ao tocar","Usa a voz do aparelho, sem internet.",data.voice,14);
        voice.setEnabled(data.pet);pet.setOnCheckedChangeListener((v,on)->voice.setEnabled(on));

        LinearLayout books=card(page.rows,PAPER,10);
        add(books,text("Leitor do Pisco",17,INK,true),0);
        add(books,text("Os apps escolhidos pontuam pelo tempo de uso. Os PDFs do leitor interno mantêm o desafio por capítulo.",13,MUTED,false),3);
        add(books,action("Meus PDFs no Pisco",LILAC,INK,v->{page.dlg.dismiss();host.full("library");}),12);

        LinearLayout help=card(page.rows,PAPER,10);
        add(help,text("Passeio pela tela inicial",17,INK,true),0);
        add(help,text("Mostra de novo o que é cada parte da tela.",13,MUTED,false),3);
        add(help,action("Ver o passeio",LILAC,INK,v->{page.dlg.dismiss();host.tour(true);}),12);

        page.primary(this,"Salvar",v->{
            int m;try{m=Integer.parseInt(minutes.getText().toString());}catch(Exception e){m=-1;}
            if(m<0||m>1440){minutes.setError("Escolha de 0 a 1440 minutos");return;}
            data.options(m,pet.isChecked(),voice.isChecked());
            data.profile(name.getText().toString());
            page.dlg.dismiss();update();
        });
        page.dlg.show();
    }
}
