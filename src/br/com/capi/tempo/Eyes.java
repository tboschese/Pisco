package br.com.capi.tempo;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;

/** Os olhos do Pisco em tamanho livre. Mesmas proporções do mascote lateral, com humor. */
final class Eyes extends View {
    static final int AWAKE=0,SLEEPY=1,HAPPY=2;
    private static final int INK=0xff170d39,LIME=0xffd3ff32;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final RectF shell=new RectF();
    private int mood=AWAKE,tint=LIME;
    /** Cor do corpo dos olhos, liberada pelos níveis. */
    void tint(int color){if(tint!=color){tint=color;invalidate();}}
    Eyes(Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    void mood(int next){if(mood!=next){mood=next;invalidate();}}
    private void lid(Canvas c,float x,float y,float bend){
        p.setColor(INK);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);p.setStrokeCap(Paint.Cap.ROUND);
        path.rewind();path.moveTo(x-8.9f,y);path.quadTo(x-.5f,y+bend,x+7.9f,y);c.drawPath(path,p);
        p.setStyle(Paint.Style.FILL);
    }
    private void eye(Canvas c,float x,float gx,float gy,float upper,float lower){
        p.setStyle(Paint.Style.FILL);
        p.setColor(INK);c.drawRoundRect(x-11,2,x+11,46,11,11,p);
        shell.set(x-9.6f,3.4f,x+9.6f,44.6f);
        p.setColor(tint);c.drawRoundRect(shell,9.6f,9.6f,p);
        p.setColor(Color.WHITE);c.drawOval(x-8.5f,11,x+7.5f,33,p);
        p.setColor(INK);c.drawOval(x-6+gx,13+gy,x+5+gx,31+gy,p);
        p.setColor(Color.WHITE);c.drawCircle(x-2.4f+gx,17.6f+gy,1.7f,p);
        c.save();
        path.rewind();path.addRoundRect(shell,9.6f,9.6f,Path.Direction.CW);c.clipPath(path);
        if(upper>.01f){
            float y=10.5f+23*upper;
            p.setColor(tint);c.drawRect(x-10,3,x+10,y,p);
            lid(c,x,y,2.6f*(1-upper));
        }
        if(lower>.01f){
            float y=33.5f-23*lower;
            p.setColor(tint);c.drawRect(x-10,y,x+10,45,p);
            lid(c,x,y,-3.2f);
        }
        c.restore();
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float scale=Math.min(getWidth()/56f,getHeight()/48f);
        c.translate((getWidth()-56*scale)/2,(getHeight()-48*scale)/2);c.scale(scale,scale);
        long now=SystemClock.uptimeMillis(),next;
        boolean animate=ValueAnimator.areAnimatorsEnabled();
        float upper=0,lower=0,gx=-2.3f,gy=0;
        if(mood==SLEEPY){
            // Pálpebras pesadas, respirando devagar.
            upper=.56f+(animate?.07f*(float)Math.sin(now/1300.0):0);
            gx=-.5f;gy=1.5f;next=70;
        }else{
            long phase=now%5200;
            if(animate&&phase>=5000)upper=1-Math.abs(1-(phase-5000)/100f);
            if(animate&&phase>=3000&&phase<3500)gx=1.6f;
            if(mood==HAPPY){lower=.36f;gx=-.5f;gy=-1f;}
            next=phase<3000?3000-phase:phase<3500?3500-phase:phase<5000?5000-phase:16;
        }
        eye(c,14,gx,gy,upper,lower);
        eye(c,42,gx,gy,upper,lower);
        // Só redesenha na próxima expressão e para sozinho quando sai da tela.
        if(animate&&isShown())postInvalidateDelayed(next);
    }
}
