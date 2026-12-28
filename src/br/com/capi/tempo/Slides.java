package br.com.capi.tempo;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.function.IntConsumer;

/** Páginas lado a lado dentro de um cartão. Cada uma ocupa a largura inteira e o gesto para na mais próxima. */
final class Slides extends HorizontalScrollView {
    private final LinearLayout row;
    private final IntConsumer changed;
    private int page;
    private boolean flung;
    Slides(Context c,IntConsumer onPage){
        super(c);changed=onPage;
        setHorizontalScrollBarEnabled(false);setOverScrollMode(OVER_SCROLL_NEVER);
        row=new LinearLayout(c);addView(row,new LayoutParams(-2,-2));
        changed.accept(0);
    }
    void page(View v){row.addView(v,new LinearLayout.LayoutParams(-2,-1));}
    int page(){return page;}
    @Override protected void onMeasure(int w,int h){
        int width=MeasureSpec.getSize(w);
        for(int i=0;i<row.getChildCount();i++)row.getChildAt(i).getLayoutParams().width=width;
        super.onMeasure(w,h);
    }
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        post(()->scrollTo(page*getWidth(),0));
    }
    void go(int target){
        int next=Math.max(0,Math.min(row.getChildCount()-1,target));
        smoothScrollTo(next*getWidth(),0);
        if(next!=page){page=next;changed.accept(page);}
    }
    @Override public void fling(int velocity){flung=true;go(velocity>0?page+1:page-1);}
    @Override public boolean onTouchEvent(MotionEvent e){
        flung=false;
        boolean used=super.onTouchEvent(e);
        int action=e.getActionMasked();
        if((action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)&&!flung&&getWidth()>0)
            go((getScrollX()+getWidth()/2)/getWidth());
        return used;
    }
}
