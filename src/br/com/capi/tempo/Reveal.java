package br.com.capi.tempo;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import java.util.ArrayList;
import java.util.Random;

/** Subida de nível. O card chega virado, a pessoa toca e ele gira até mostrar a arte. */
final class Reveal {
    static final int NIGHT=0xff170d39;
    /** Cor de cada raridade: comum, raro, épico e lendário. */
    static final int[] TONES={0xffe1c7ff,0xff8fdcff,0xffff9ec0,0xffffd24a};
    private Reveal(){}

    /** Frente do card: arte, número, raridade e nome. */
    static FrameLayout face(QuickPanel q,int level){
        int kind=Levels.rarity(level),tone=TONES[kind];
        FrameLayout f=new FrameLayout(q.host);
        f.setBackground(q.shape(0xff3a2850,18));f.setClipToOutline(true);
        f.addView(q.cardArt(level,true),new FrameLayout.LayoutParams(-1,-1));
        View shade=new View(q.host);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,new int[]{0xf2170d39,0xb3170d39,0x00170d39}));
        f.addView(shade,new FrameLayout.LayoutParams(-1,q.dp(124),Gravity.BOTTOM));
        LinearLayout plate=q.box(false);plate.setPadding(q.dp(16),0,q.dp(16),q.dp(15));
        TextView line=q.text("Nº "+level+"  •  "+Levels.RARITIES[kind].toUpperCase(java.util.Locale.ROOT),11,tone,true);
        line.setLetterSpacing(.1f);plate.addView(line);
        q.add(plate,q.text(Levels.NAMES[level-1],21,QuickPanel.CREAM,true),3);
        f.addView(plate,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
        GradientDrawable edge=q.shape(0,18);edge.setStroke(q.dp(3),tone);f.setForeground(edge);
        f.setContentDescription("Card "+Levels.NAMES[level-1]+", número "+level+", "+Levels.RARITIES[kind]);
        return f;
    }

    /** Verso do card, igual para todos: os olhos do Pisco dormindo em um medalhão. */
    static FrameLayout back(QuickPanel q,Eyes eyes){
        final float d=q.getResources().getDisplayMetrics().density;
        FrameLayout b=new FrameLayout(q.host){
            final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas c){
                float w=getWidth(),h=getHeight(),step=w/9,dot=step*.11f;
                p.setStyle(Paint.Style.FILL);p.setColor(0x26e1c7ff);
                int row=0;
                for(float y=step/2;y<h;y+=step,row++)for(float x=row%2==0?step/2:step;x<w;x+=step){
                    c.save();c.rotate(45,x,y);c.drawRect(x-dot,y-dot,x+dot,y+dot,p);c.restore();
                }
                float in=w*.06f,round=w*.05f,r=w*.29f;
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,w*.008f));p.setColor(0x80e1c7ff);
                c.drawRoundRect(in,in,w-in,h-in,round,round,p);
                p.setStyle(Paint.Style.FILL);p.setColor(NIGHT);c.drawCircle(w/2,h/2,r,p);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,w*.012f));p.setColor(QuickPanel.LIME);
                c.drawCircle(w/2,h/2,r,p);
            }
            @Override protected void onLayout(boolean changed,int l,int t,int r,int btm){
                // Os olhos acompanham o tamanho do card, da miniatura à tela cheia.
                int w=r-l,h=btm-t,ew=(int)(w*.36f),eh=ew*48/56;
                getChildAt(0).measure(MeasureSpec.makeMeasureSpec(ew,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(eh,MeasureSpec.EXACTLY));
                getChildAt(0).layout((w-ew)/2,(h-eh)/2,(w+ew)/2,(h+eh)/2);
            }
        };
        b.setWillNotDraw(false);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff8253b8,0xff4a2a78});
        bg.setCornerRadius(18*d);b.setBackground(bg);b.setClipToOutline(true);
        eyes.mood(Eyes.SLEEPY);b.addView(eyes);
        GradientDrawable edge=q.shape(0,18);edge.setStroke(q.dp(3),0xffe1c7ff);b.setForeground(edge);
        return b;
    }

    /** Brilho atrás do card: halo, raios que giram e a chuva de confete da revelação. */
    private static final class Glow extends View {
        private static final int N=72;
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path=new Path();
        private final int[] at=new int[2],mine=new int[2];
        private final float[] ang=new float[N],speed=new float[N],size=new float[N],turn=new float[N];
        private final int[] color=new int[N];
        private final int tone;
        private final float d;
        private final long born=SystemClock.uptimeMillis();
        private Shader halo,beam;
        private float cx=-1,cy=-1;
        private long burst;
        View anchor;
        float rays,power=.28f;
        Glow(Context c,int tone){
            super(c);this.tone=tone;d=c.getResources().getDisplayMetrics().density;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        void burst(){
            Random r=new Random();
            int[] set={QuickPanel.LIME,QuickPanel.LILAC,QuickPanel.PEACH,0xffffffff,tone,0xffffd24a};
            for(int i=0;i<N;i++){
                ang[i]=(float)(r.nextFloat()*Math.PI*2);speed[i]=(150+r.nextFloat()*330)*d;
                size[i]=(3+r.nextFloat()*5)*d;turn[i]=r.nextFloat()*2.4f-1.2f;color[i]=set[r.nextInt(set.length)];
            }
            burst=SystemClock.uptimeMillis();
        }
        private void star(Canvas c,float x,float y,float r){
            path.rewind();
            for(int i=0;i<8;i++){
                double a=i*Math.PI/4;float k=i%2==0?r:r*.36f;
                float px=x+(float)Math.cos(a)*k,py=y+(float)Math.sin(a)*k;
                if(i==0)path.moveTo(px,py);else path.lineTo(px,py);
            }
            path.close();c.drawPath(path,p);
        }
        @Override protected void onDraw(Canvas c){
            if(anchor==null||anchor.getWidth()==0){postInvalidateOnAnimation();return;}
            anchor.getLocationInWindow(at);getLocationInWindow(mine);
            float x=at[0]-mine[0]+anchor.getWidth()/2f,y=at[1]-mine[1]+anchor.getHeight()/2f;
            float far=Math.max(getWidth(),getHeight());
            if(x!=cx||y!=cy||halo==null){
                cx=x;cy=y;
                halo=new RadialGradient(cx,cy,far*.62f,new int[]{tone&0xffffff|0xd0000000,tone&0xffffff|0x38000000,tone&0xffffff},
                    new float[]{0,.5f,1},Shader.TileMode.CLAMP);
                beam=new RadialGradient(cx,cy,far*.8f,new int[]{0x3dffffff,tone&0xffffff|0x1f000000,tone&0xffffff},
                    new float[]{0,.55f,1},Shader.TileMode.CLAMP);
            }
            long now=SystemClock.uptimeMillis();float t=(now-born)/1000f;
            p.setStyle(Paint.Style.FILL);
            p.setShader(halo);p.setAlpha((int)(255*Math.min(1,power*(.86f+.14f*(float)Math.sin(t*2.6f)))));
            c.drawCircle(cx,cy,far*.62f,p);
            if(rays>.01f){
                c.save();c.rotate(t*11%360,cx,cy);
                path.rewind();int n=12;float reach=far*1.2f;
                for(int i=0;i<n;i++){
                    double a=i*2*Math.PI/n,b=a+Math.PI/n*.82;
                    path.moveTo(cx,cy);path.lineTo(cx+(float)Math.cos(a)*reach,cy+(float)Math.sin(a)*reach);
                    path.lineTo(cx+(float)Math.cos(b)*reach,cy+(float)Math.sin(b)*reach);path.close();
                }
                p.setShader(beam);p.setAlpha((int)(255*rays));c.drawPath(path,p);
                c.restore();
            }
            p.setShader(null);
            if(burst>0){
                float s=(now-burst)/1000f;
                if(s<3f){
                    float out=1-(float)Math.exp(-3.4f*s),fade=s<1.5f?1:Math.max(0,1-(s-1.5f)/1.5f);
                    for(int i=0;i<N;i++){
                        float px=cx+(float)Math.cos(ang[i])*speed[i]*out,py=cy+(float)Math.sin(ang[i])*speed[i]*out+170*d*s*s;
                        p.setColor(color[i]);p.setAlpha((int)(255*fade));
                        c.save();c.rotate(turn[i]*s*360,px,py);
                        if(i%3==0)star(c,px,py,size[i]*1.5f);
                        else c.drawRoundRect(px-size[i],py-size[i]*.45f,px+size[i],py+size[i]*.45f,size[i]*.3f,size[i]*.3f,p);
                        c.restore();
                    }
                }else burst=0;
            }
            postInvalidateOnAnimation();
        }
    }

    /** Faixa de luz que atravessa a frente do card. */
    private static final class Shine extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float at=-1;
        Shine(Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        @Override protected void onDraw(Canvas c){
            if(at<0||at>1)return;
            float w=getWidth(),h=getHeight(),band=w*.5f,x=-band-w*.3f+at*(w*1.6f+band);
            c.save();c.rotate(18,w/2,h/2);
            p.setShader(new LinearGradient(x,0,x+band,0,new int[]{0x00ffffff,0x80ffffff,0x00ffffff},null,Shader.TileMode.CLAMP));
            c.drawRect(x,-h,x+band,h*2,p);c.restore();
        }
    }

    /**
     * Abre a revelação do card de um nível. more avisa que há outro card na fila.
     * done roda sempre ao fechar. gallery roda depois, quando a pessoa pede a coleção.
     */
    static void show(final QuickPanel q,final int level,boolean more,final Runnable gallery,final Runnable done){
        final Context c=q.host;
        final int tone=TONES[Levels.rarity(level)];
        final Dialog dlg=new Dialog(c,android.R.style.Theme_Material_NoActionBar);
        final ArrayList<ValueAnimator> running=new ArrayList<>();
        final boolean[] state=new boolean[3]; // 0 revelando, 1 frente à mostra, 2 pediu a coleção
        FrameLayout root=new FrameLayout(c);root.setBackgroundColor(NIGHT);root.setClipChildren(false);
        final Glow glow=new Glow(c,tone);root.addView(glow,new FrameLayout.LayoutParams(-1,-1));
        final LinearLayout col=q.box(false);col.setGravity(Gravity.CENTER);col.setClipChildren(false);col.setClipToPadding(false);
        final int side=q.dp(26);col.setPadding(side,side,side,side);
        if(android.os.Build.VERSION.SDK_INT>=30){
            col.setOnApplyWindowInsetsListener((v,in)->{
                android.graphics.Insets bars=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(side+bars.left,side+bars.top,side+bars.right,side+bars.bottom);return WindowInsets.CONSUMED;
            });
        }
        root.addView(col,new FrameLayout.LayoutParams(-1,-1));
        final View flash=new View(c);flash.setBackgroundColor(0xffffffff);flash.setAlpha(0);
        root.addView(flash,new FrameLayout.LayoutParams(-1,-1));

        final TextView tag=q.add(col,q.text("NÍVEL "+level,13,tone,true),0);tag.setLetterSpacing(.2f);tag.setGravity(Gravity.CENTER);
        final TextView title=q.add(col,q.text("Você subiu de nível",26,QuickPanel.CREAM,true),6);title.setGravity(Gravity.CENTER);

        final FrameLayout slot=new FrameLayout(c){
            @Override protected void onMeasure(int w,int h){
                android.util.DisplayMetrics m=getResources().getDisplayMetrics();
                int width=Math.max(q.dp(150),Math.min(MeasureSpec.getSize(w)*7/10,(m.heightPixels-q.dp(370))*2/3));
                super.onMeasure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(width*3/2,MeasureSpec.EXACTLY));
            }
        };
        slot.setClipChildren(false);glow.anchor=slot;
        final FrameLayout card=new FrameLayout(c);card.setClipChildren(false);
        card.setCameraDistance(9000*c.getResources().getDisplayMetrics().density);
        final Eyes eyes=new Eyes(c);
        final FrameLayout back=back(q,eyes),front=face(q,level);
        final Shine shine=new Shine(c);front.addView(shine,new FrameLayout.LayoutParams(-1,-1));
        front.setVisibility(View.INVISIBLE);
        card.addView(back,new FrameLayout.LayoutParams(-1,-1));card.addView(front,new FrameLayout.LayoutParams(-1,-1));
        slot.addView(card,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-2,-2);sp.topMargin=q.dp(34);sp.gravity=Gravity.CENTER_HORIZONTAL;
        col.addView(slot,sp);
        slot.setContentDescription("Card novo virado. Toque para revelar.");

        FrameLayout foot=new FrameLayout(c);
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=q.dp(24);col.addView(foot,fp);
        final TextView hint=q.text("Toque no card para revelar",15,QuickPanel.LILAC,true);hint.setGravity(Gravity.CENTER);
        foot.addView(hint,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
        final LinearLayout after=q.box(false);after.setVisibility(View.INVISIBLE);
        foot.addView(after,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
        TextView got=q.add(after,q.text(Levels.NAMES[level-1]+" entrou na coleção",17,QuickPanel.CREAM,true),0);got.setGravity(Gravity.CENTER);
        int fresh=-1;
        for(int i=1;i<Levels.COLOR_LEVELS.length;i++)if(Levels.COLOR_LEVELS[i]==level)fresh=i;
        if(fresh>0){
            LinearLayout prize=q.box(true);prize.setGravity(Gravity.CENTER);
            prize.setBackground(q.shape(0x33ffffff,14));prize.setPadding(q.dp(12),q.dp(7),q.dp(14),q.dp(7));
            Eyes sample=new Eyes(c);sample.tint(Levels.COLORS[fresh]);prize.addView(sample,q.dp(30),q.dp(26));
            TextView label=q.text("Nova cor liberada: "+Levels.COLOR_NAMES[fresh],14,QuickPanel.CREAM,true);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.leftMargin=q.dp(9);prize.addView(label,lp);
            LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-2,-2);pp.topMargin=q.dp(10);pp.gravity=Gravity.CENTER_HORIZONTAL;
            after.addView(prize,pp);
        }
        q.add(after,q.action(more?"Próximo card":"Continuar",QuickPanel.LIME,QuickPanel.INK,v->dlg.dismiss()),16);
        if(!more&&gallery!=null){
            TextView all=q.add(after,q.text("Ver coleção",15,QuickPanel.LILAC,true),4);all.setGravity(Gravity.CENTER);
            all.setPadding(0,q.dp(12),0,q.dp(12));all.setOnClickListener(v->{state[2]=true;dlg.dismiss();});
        }

        // Entrada: o card sobe com um quique e passa a flutuar à espera do toque.
        tag.setAlpha(0);title.setAlpha(0);hint.setAlpha(0);
        card.setAlpha(0);card.setScaleX(.5f);card.setScaleY(.5f);card.setTranslationY(q.dp(240));
        tag.animate().alpha(1).setDuration(300).setStartDelay(120);
        title.animate().alpha(1).setDuration(300).setStartDelay(200);
        card.animate().alpha(1).scaleX(1).scaleY(1).translationY(0).setDuration(640).setStartDelay(220)
            .setInterpolator(new OvershootInterpolator(1.25f));
        hint.animate().alpha(1).setDuration(300).setStartDelay(860);
        final ValueAnimator idle=ValueAnimator.ofFloat(0,(float)(Math.PI*2));
        idle.setDuration(2800);idle.setRepeatCount(ValueAnimator.INFINITE);idle.setInterpolator(new LinearInterpolator());idle.setStartDelay(900);
        idle.addUpdateListener(a->{
            float v=(float)a.getAnimatedValue();
            card.setTranslationY((float)Math.sin(v)*q.dp(7));
            if(!state[1])card.setRotation((float)Math.sin(v+1)*1.6f);
            if(!state[0]&&!state[1])hint.setAlpha(.62f+.38f*(float)Math.sin(v*3));
        });
        running.add(idle);idle.start();

        final Runnable settle=()->{
            state[1]=true;
            card.setRotationY(0);card.setRotation(0);
            card.animate().scaleX(1).scaleY(1).setStartDelay(0).setDuration(320).setInterpolator(new OvershootInterpolator(2f));
            after.setVisibility(View.VISIBLE);after.setAlpha(0);after.setTranslationY(q.dp(18));
            after.animate().alpha(1).translationY(0).setStartDelay(120).setDuration(340).setInterpolator(new DecelerateInterpolator());
            slot.setContentDescription(front.getContentDescription());
            slot.announceForAccessibility("Card revelado: "+Levels.NAMES[level-1]+", "+Levels.RARITIES[Levels.rarity(level)]);
            ValueAnimator sweep=ValueAnimator.ofFloat(0,3.4f);
            sweep.setDuration(3400);sweep.setRepeatCount(ValueAnimator.INFINITE);sweep.setInterpolator(new LinearInterpolator());
            sweep.addUpdateListener(a->{shine.at=(float)a.getAnimatedValue();shine.invalidate();});
            running.add(sweep);sweep.start();
            idle.start();
        };
        final Runnable spin=()->{
            ValueAnimator turn=ValueAnimator.ofFloat(0,540);
            turn.setDuration(1150);turn.setInterpolator(new DecelerateInterpolator(1.7f));
            final boolean[] once=new boolean[2];
            turn.addUpdateListener(a->{
                float v=(float)a.getAnimatedValue(),angle=v%360,f=a.getAnimatedFraction();
                boolean open=angle>90&&angle<=270;
                front.setVisibility(open?View.VISIBLE:View.INVISIBLE);back.setVisibility(open?View.INVISIBLE:View.VISIBLE);
                card.setRotationY(open?angle-180:angle);
                float lift=1.08f+.08f*(float)Math.sin(Math.PI*f)-.08f*f*f;card.setScaleX(lift);card.setScaleY(lift);
                glow.rays=Math.min(1,f*1.6f);glow.power=.8f+.2f*f;
                if(open&&!once[0]){
                    once[0]=true;flash.setAlpha(.7f);flash.animate().alpha(0).setDuration(520);
                    slot.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                }
                if(f>.5f&&!once[1]){once[1]=true;glow.burst();}
            });
            turn.addListener(new AnimatorListenerAdapter(){
                boolean stopped;
                @Override public void onAnimationCancel(Animator a){stopped=true;}
                @Override public void onAnimationEnd(Animator a){
                    if(stopped)return;
                    front.setVisibility(View.VISIBLE);back.setVisibility(View.INVISIBLE);
                    glow.rays=1;glow.power=1;settle.run();
                }
            });
            running.add(turn);turn.start();
        };
        slot.setOnClickListener(v->{
            if(state[0]||state[1])return;
            state[0]=true;idle.cancel();
            hint.animate().cancel();hint.animate().alpha(0).setStartDelay(0).setDuration(160);
            eyes.mood(Eyes.AWAKE);
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            final float from=card.getTranslationY();
            ValueAnimator charge=ValueAnimator.ofFloat(0,1);charge.setDuration(560);
            charge.addUpdateListener(a->{
                float f=(float)a.getAnimatedValue();
                card.setTranslationY(from*(1-f));
                card.setRotation((float)Math.sin(f*Math.PI*7)*5.5f*f);
                card.setScaleX(1+.08f*f);card.setScaleY(1+.08f*f);
                glow.power=.28f+.52f*f;
            });
            charge.addListener(new AnimatorListenerAdapter(){
                boolean stopped;
                @Override public void onAnimationCancel(Animator a){stopped=true;}
                @Override public void onAnimationEnd(Animator a){if(!stopped){card.setRotation(0);spin.run();}}
            });
            running.add(charge);charge.start();
        });
        dlg.setOnDismissListener(d->{
            for(ValueAnimator a:running)a.cancel();
            if(done!=null)done.run();
            if(state[2]&&gallery!=null)gallery.run();
        });
        dlg.setContentView(root);
        Window w=dlg.getWindow();
        if(w!=null){w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(NIGHT));w.setWindowAnimations(android.R.style.Animation_Dialog);}
        dlg.show();
    }
}
