package br.com.capi.tempo;
import android.content.*;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;

import android.widget.Toast;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.os.Handler;
import android.os.Looper;
import java.util.Locale;

final class Sidekick extends View {
    private final Control state;
    private final WindowManager wm;
    private final WindowManager.LayoutParams lp;
    private final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int size,slop;
    /** SPEND no app que gasta saldo, EARN no que está rendendo e WAIT no que rende mas está em espera. */
    static final int SPEND=0,EARN=1,WAIT=2;
    private final Path path=new Path();
    private final RectF shell=new RectF();
    private int mode=SPEND;
    private boolean shown,dragged,left;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private TextView bubble;
    private TextToSpeech engine;
    private boolean voiceReady,waiting;
    private final Runnable clear=this::closeBubble;
    private void closeBubble(){
        ui.removeCallbacks(clear);
        if(bubble!=null){try{wm.removeViewImmediate(bubble);}catch(RuntimeException ignored){}bubble=null;}
    }
    void release(){ hide(); if(engine!=null){engine.shutdown();engine=null;} }
    private void speak(){
        if(!shown||!state.voice)return;
        if(engine==null){
            waiting=true;
            try{engine=new TextToSpeech(getContext(),status->ui.post(()->{
                if(engine==null||status!=TextToSpeech.SUCCESS)return;
                try{
                    Voice found=null;
                    for(Voice v:engine.getVoices()){
                        if(!v.isNetworkConnectionRequired()&&"pt".equals(v.getLocale().getLanguage())){
                            found=v;if("BR".equals(v.getLocale().getCountry()))break;
                        }
                    }
                    voiceReady=found!=null && engine.setVoice(found)==TextToSpeech.SUCCESS;
                }catch(Exception ignored){}
                if(waiting&&shown&&bubble!=null&&voiceReady)speak();
            }));}catch(RuntimeException ignored){}
            return;
        }
        if(!voiceReady){waiting=true;return;}
        waiting=false;
        long n=(state.left()+999)/1000,m=n/60,r=n%60;
        String a=m==0?"":m==1?"um minuto":m+" minutos";
        String b=r==0?"":r==1?"um segundo":r+" segundos";
        String msg=n==0?"Seu tempo acabou.":"Você ainda tem "+a+(m>0&&r>0?" e ":"")+b+".";
        engine.speak(msg,TextToSpeech.QUEUE_FLUSH,null,"saldo");
    }
    private float anchorX,anchorY,startX,startY;
    private static final int INK=0xff170d39, LIME=0xffd3ff32;
    Sidekick(Context ctx,Control control){
        super(ctx);state=control;wm=ctx.getSystemService(WindowManager.class);
        size=(int)(49*getResources().getDisplayMetrics().density);
        slop=ViewConfiguration.get(ctx).getScaledTouchSlop();
        lp=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
           WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
           PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.LEFT|Gravity.TOP;lp.setTitle("Pisco lateral");
        left=state.prefs.getBoolean("left",false);setContentDescription("Pisco, gastando saldo. Toque para consultar o saldo. Arraste para mudar de lado.");
        setClickable(true);
    }
    void mode(int next){
        if(mode==next)return;
        mode=next;closeBubble();
        setContentDescription((next==EARN?"Pisco, ganhando saldo.":next==WAIT?"Pisco, com a contagem em espera.":"Pisco, gastando saldo.")
            +" Toque para consultar o saldo. Arraste para mudar de lado.");
        invalidate();
    }
    int width(){return Math.max(0,getResources().getDisplayMetrics().widthPixels-size);}
    int height(){return Math.max(0,getResources().getDisplayMetrics().heightPixels-size*2);}
    void show(){
        if(shown)return;
        lp.x=left?0:width();lp.y=Math.round(state.prefs.getFloat("y",.4f)*height());
        try{wm.addView(this,lp);shown=true;invalidate();}catch(RuntimeException ignored){shown=false;}
    }
    void hide(){if(!shown)return;shown=false;closeBubble();waiting=false;if(engine!=null)engine.stop();try{wm.removeViewImmediate(this);}catch(RuntimeException ignored){}}
    void move(){closeBubble();if(shown)try{wm.updateViewLayout(this,lp);invalidate();}catch(RuntimeException ignored){hide();}}
    @Override public boolean performClick(){
        super.performClick();closeBubble();
        long n=(state.left()+999)/1000;
        String text=String.format(Locale.getDefault(),"%d min %02d s",n/60,n%60);
        if(n%60==0)text=(n/60)+" min";else if(n<60)text=n+" s";
        if(mode!=SPEND){
            // No app que rende interessa também quanto falta para o pacote fechar.
            long[] pack=state.pack();long wait=(pack[0]+59999L)/60000L;
            text="Saldo "+text+"\nFaltam "+wait+" min para +"+pack[1]/60000L+" min";
        }
        TextView tv=bubble=new TextView(getContext());
        tv.setText(text);tv.setTextSize(16);tv.setTextColor(INK);
        tv.setTypeface(Typeface.DEFAULT_BOLD);tv.setPadding(size/4,size/7,size/4,size/7);
        GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(size*.35f);bg.setColor(0xfffffdf8);bg.setStroke(Math.max(1,size/40),INK);
        tv.setBackground(bg);
        WindowManager.LayoutParams b=new WindowManager.LayoutParams(-2,-2,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        b.gravity=Gravity.TOP|(left?Gravity.LEFT:Gravity.RIGHT);b.x=size;b.y=lp.y+size/7;
        b.setTitle("Pisco saldo");
        try{wm.addView(tv,b);ui.postDelayed(clear,3500);}
        catch(RuntimeException ex){bubble=null;Toast.makeText(getContext(),text,Toast.LENGTH_SHORT).show();}
        invalidate();speak();return true;
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        float x=e.getRawX(),y=e.getRawY();
        switch(e.getActionMasked()){
          case MotionEvent.ACTION_DOWN: startX=x;startY=y;anchorX=lp.x;anchorY=lp.y;dragged=false;return true;
          case MotionEvent.ACTION_MOVE:
            if(Math.hypot(x-startX,y-startY)>slop)dragged=true;
            if(dragged){
                lp.x=Math.max(0,Math.min(width(),Math.round(anchorX+x-startX)));
                lp.y=Math.max(0,Math.min(height(),Math.round(anchorY+y-startY)));
                left=lp.x<width()/2;move();
            }return true;
          case MotionEvent.ACTION_UP:
            if(!dragged)return performClick();
          case MotionEvent.ACTION_CANCEL:
            lp.x=left?0:width();move();state.prefs.edit().putBoolean("left",left).putFloat("y",(float)lp.y/Math.max(1,height())).apply();return true;
        }
        return true;
    }
    // Both pause bars remain visible on light and dark backgrounds.
    private void lid(Canvas c,float x,float y,float bend){
        brush.setColor(INK);brush.setStyle(Paint.Style.STROKE);brush.setStrokeWidth(1.5f);brush.setStrokeCap(Paint.Cap.ROUND);
        path.rewind();path.moveTo(x-8.9f,y);path.quadTo(x-.5f,y+bend,x+7.9f,y);c.drawPath(path,brush);
        brush.setStyle(Paint.Style.FILL);
    }
    /** upper e lower fecham as pálpebras de 0 a 1: a de baixo sobe no sorriso do ganho e a de cima pesa na espera. */
    private void eye(Canvas c,float x,float gaze,float openness,int tone,float upper,float lower){
        brush.setStyle(Paint.Style.FILL);
        brush.setColor(INK);
        c.drawRoundRect(x-11,2,x+11,46,11,11,brush);
        shell.set(x-9.6f,3.4f,x+9.6f,44.6f);
        brush.setColor(tone);
        c.drawRoundRect(shell,9.6f,9.6f,brush);
        c.save();
        c.scale(1,openness,x,22);
        brush.setColor(Color.WHITE);
        c.drawOval(x-8.5f,11,x+7.5f,33,brush);
        brush.setColor(INK);
        c.drawOval(x-6+gaze,13,x+5+gaze,31,brush);
        c.restore();
        if(upper<=.01f&&lower<=.01f)return;
        c.save();
        path.rewind();path.addRoundRect(shell,9.6f,9.6f,Path.Direction.CW);c.clipPath(path);
        if(upper>.01f){
            float y=10.5f+23*upper;
            brush.setColor(tone);c.drawRect(x-10,3,x+10,y,brush);
            lid(c,x,y,2.6f*(1-upper));
        }
        if(lower>.01f){
            float y=33.5f-23*lower;
            brush.setColor(tone);c.drawRect(x-10,y,x+10,45,brush);
            lid(c,x,y,-3.2f);
        }
        c.restore();
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        c.scale(getWidth()/48f,getHeight()/48f);
        if(left){c.translate(48,0);c.scale(-1,1);}
        long phase=SystemClock.uptimeMillis()%5800;
        boolean animate=android.animation.ValueAnimator.areAnimatorsEnabled();
        float openness=animate?Math.min(1f,Math.max(.08f,Math.abs(phase-5700)/95f)):1f;
        float gaze=animate && phase>=3400 && phase<3850 && bubble==null?1.6f:-2.3f;
        // Cada situação tem a cor da dupla e uma expressão, para não depender só da cor.
        int tone=mode==SPEND?state.spendTint:state.tint;
        float upper=mode==WAIT?.5f:0,lower=mode==EARN?.36f:0;
        if(mode==EARN)gaze=-.5f;
        eye(c,12,gaze,openness,tone,upper,lower);
        eye(c,36,gaze,openness,tone,upper,lower);
        // Sleep until the next expression instead of continuously redrawing the window.
        if(shown && animate)postInvalidateDelayed(phase<3400?3400-phase:phase<3850?3850-phase:phase<5600?5600-phase:24);
    }
}
