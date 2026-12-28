package br.com.capi.tempo;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** Tela de pausa mostrada sobre um app de gasto quando o saldo acaba. */
final class PauseScreen extends ScrollView {
    interface Actions{void earn(String id);void pisco();void home();void stop();}
    private static final int INK=0xff241831,CREAM=0xfffff4df,LIME=0xffd3ff32,LILAC=0xffe1c7ff,PAPER=0xfffffdf8,PURPLE=0xff694096;
    private final float density;
    private LinearLayout stage,sheet;
    private int edge;
    private int dp(int v){return Math.round(v*density);}
    /** Céu noturno: degradê, um luar discreto e pontos fixos. */
    private static final class Night extends Drawable {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float d;
        Night(float density){d=density;}
        @Override public void draw(Canvas c){
            Rect b=getBounds();
            p.setShader(new LinearGradient(0,0,0,b.height(),0xff35254a,0xff170d39,Shader.TileMode.CLAMP));
            c.drawRect(b,p);p.setShader(null);
            p.setColor(0x14e1c7ff);c.drawCircle(b.width()*.86f,b.height()*.1f,150*d,p);
            // Posições fixas em fração da tela, para o desenho não mudar entre aberturas.
            // Ficam no alto e nas bordas, longe do texto.
            float[] stars={.12f,.07f,2.2f,.3f,.12f,1.5f,.52f,.05f,1.8f,.7f,.14f,1.4f,.92f,.2f,2f,.06f,.19f,1.6f,.44f,.16f,1.3f,.95f,.36f,1.7f,.04f,.37f,1.4f,.84f,.08f,1.5f};
            for(int i=0;i<stars.length;i+=3){
                p.setColor(i%2==0?0x99fff4df:0x99d3ff32);
                c.drawCircle(b.width()*stars[i],b.height()*stars[i+1],stars[i+2]*d,p);
            }
        }
        @Override public void setAlpha(int alpha){}
        @Override public void setColorFilter(ColorFilter filter){}
        @Override public int getOpacity(){return PixelFormat.OPAQUE;}
    }
    private TextView label(LinearLayout to,String text,int size,int color,boolean bold,int top){
        TextView v=new TextView(getContext());v.setText(text);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);
        v.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);to.addView(v,p);return v;
    }
    private GradientDrawable round(int color,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;
    }
    private void button(LinearLayout to,String text,int color,int height,int top,Runnable run){
        Button b=new Button(getContext());b.setAllCaps(false);b.setText(text);b.setTextSize(17);b.setTextColor(INK);
        b.setTypeface(Typeface.DEFAULT_BOLD);b.setStateListAnimator(null);b.setLetterSpacing(0);
        b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x26866a98),round(color,18),null));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(height));p.topMargin=dp(top);
        b.setOnClickListener(v->run.run());to.addView(b,p);
    }
    private void link(LinearLayout to,String text,Runnable run){
        TextView v=new TextView(getContext());v.setText(text);v.setTextSize(15);v.setTextColor(PURPLE);v.setGravity(Gravity.CENTER);
        v.setTypeface(Typeface.DEFAULT_BOLD);v.setMinHeight(dp(48));v.setOnClickListener(x->run.run());
        to.addView(v,new LinearLayout.LayoutParams(0,-2,1));
    }
    PauseScreen(Context c,Control control,String blocked,Actions on){
        super(c);density=getResources().getDisplayMetrics().density;
        setFillViewport(true);setBackground(new Night(density));
        int edge=Math.max(dp(20),(getResources().getDisplayMetrics().widthPixels-dp(440))/2);
        LinearLayout page=new LinearLayout(c);page.setOrientation(LinearLayout.VERTICAL);addView(page,new LayoutParams(-1,-1));

        LinearLayout stage=new LinearLayout(c);stage.setOrientation(LinearLayout.VERTICAL);stage.setGravity(Gravity.CENTER);
        stage.setPadding(edge,dp(40),edge,dp(28));page.addView(stage,new LinearLayout.LayoutParams(-1,0,1));
        this.stage=stage;this.edge=edge;
        View eyes=Art.sticker(c,"pisco_sleep",Eyes.SLEEPY);
        boolean drawn=eyes instanceof Eyes;
        LinearLayout.LayoutParams face=new LinearLayout.LayoutParams(dp(drawn?176:250),dp(drawn?150:230));face.gravity=Gravity.CENTER_HORIZONTAL;
        stage.addView(eyes,face);
        if(!drawn)Art.floatGently(eyes,dp(5));
        TextView brand=label(stage,"PISCO",13,LIME,true,22);brand.setLetterSpacing(.22f);
        label(stage,"Seu saldo acabou",31,CREAM,true,6).setLetterSpacing(-.02f);
        String pick=null;long wait,progress,gain;
        synchronized(control){
            for(String id:control.b.earning){
                if(c.getPackageManager().getLaunchIntentForPackage(id)!=null){pick=id;break;}
            }
            wait=control.b.untilPack();progress=control.b.progress;gain=control.b.reward()/Budget.MIN;
        }
        label(stage,control.name(blocked)+" volta quando você ganhar mais tempo.",16,LILAC,false,8);

        LinearLayout goal=new LinearLayout(c);goal.setOrientation(LinearLayout.VERTICAL);
        goal.setBackground(round(0x24ffffff,20));goal.setPadding(dp(18),dp(15),dp(18),dp(17));
        LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,-2);gp.topMargin=dp(26);stage.addView(goal,gp);
        String time=QuickPanel.duration((wait+999)/1000*1000L);
        label(goal,pick==null?(QuickPanel.EXERCISES?"Escolha um app que rende pontos ou faça um exercício para liberar mais tempo.":"Escolha um app que rende pontos para liberar mais tempo.")
            :"Faltam "+time+" de leitura em um app que rende pontos para liberar "+gain+" min.",15,CREAM,true,0);
        if(pick!=null){
            ProgressBar bar=new ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);
            bar.setProgress((int)(1000*progress/Budget.PACK));
            bar.setProgressTintList(android.content.res.ColorStateList.valueOf(LIME));
            bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff6b5880));
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.topMargin=dp(11);goal.addView(bar,bp);
        }

        LinearLayout sheet=new LinearLayout(c);sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable paper=new GradientDrawable();paper.setColor(CREAM);
        paper.setCornerRadii(new float[]{dp(30),dp(30),dp(30),dp(30),0,0,0,0});sheet.setBackground(paper);
        sheet.setPadding(edge,dp(22),edge,dp(14));page.addView(sheet,new LinearLayout.LayoutParams(-1,-2));
        this.sheet=sheet;
        // A janela cobre também as barras do sistema. O conteúdo recua para não ficar atrás delas.
        if(android.os.Build.VERSION.SDK_INT>=30)setOnApplyWindowInsetsListener((v,in)->{
            Insets bars=in.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
            this.stage.setPadding(this.edge+bars.left,dp(40)+bars.top,this.edge+bars.right,dp(28));
            this.sheet.setPadding(this.edge+bars.left,dp(22),this.edge+bars.right,dp(14)+bars.bottom);
            return in;
        });
        if(pick!=null){
            final String chosen=pick;
            button(sheet,"Abrir "+control.name(chosen),LIME,58,0,()->on.earn(chosen));
            button(sheet,"Ir para a tela inicial",LILAC,52,10,on::home);
        }else{
            button(sheet,"Abrir o Pisco",LIME,58,0,on::pisco);
            button(sheet,"Ir para a tela inicial",LILAC,52,10,on::home);
        }
        LinearLayout links=new LinearLayout(c);links.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(6);sheet.addView(links,lp);
        if(pick!=null)link(links,"Abrir o Pisco",on::pisco);
        link(links,"Pausar controle",on::stop);
    }
}
