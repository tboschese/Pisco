package br.com.capi.tempo;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import android.widget.ImageView;

/** Ilustrações do Pisco em res/drawable-nodpi. Se uma faltar no pacote, entram os olhos em vetor. */
final class Art {
    static View sticker(Context c,String name,int fallbackMood){
        int id=c.getResources().getIdentifier(name,"drawable",c.getPackageName());
        if(id==0){Eyes eyes=new Eyes(c);eyes.mood(fallbackMood);return eyes;}
        ImageView image=new ImageView(c);image.setImageResource(id);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setAdjustViewBounds(true);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return image;
    }
    /** Balanço lento, respeitando a opção do sistema de remover animações. */
    static void floatGently(View v,float pixels){
        if(!ValueAnimator.areAnimatorsEnabled())return;
        ObjectAnimator bob=ObjectAnimator.ofFloat(v,"translationY",-pixels,pixels);
        bob.setDuration(2600);bob.setRepeatMode(ValueAnimator.REVERSE);bob.setRepeatCount(ValueAnimator.INFINITE);
        bob.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View view){bob.start();}
            @Override public void onViewDetachedFromWindow(View view){bob.cancel();}
        });
        if(v.isAttachedToWindow())bob.start();
    }
}
