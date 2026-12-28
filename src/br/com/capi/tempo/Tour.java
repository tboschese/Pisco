package br.com.capi.tempo;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.os.Build;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.util.*;

import static br.com.capi.tempo.QuickPanel.*;

/** Passeio guiado pela tela inicial: escurece a janela e ilumina um elemento por vez, com um balão curto. */
final class Tour extends FrameLayout {
    private static final class Stop {
        final View target;final String title,note;final int radius;
        Stop(View v,String t,String n,int r){target=v;title=t;note=n;radius=r;}
    }
    private final QuickPanel q;
    private final Runnable done;
    private final List<Stop> stops=new ArrayList<>();
    private final Paint scrim=new Paint(Paint.ANTI_ALIAS_FLAG),ring=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private final RectF hole=new RectF();
    private final LinearLayout card;
    private final TextView count,title,note;
    private final Button next;
    private ValueAnimator move;
    private float radius;
    private int at=-1;
    private boolean started,closed;

    Tour(QuickPanel panel,Runnable finished){
        super(panel.host);q=panel;done=finished;
        setWillNotDraw(false);setClickable(true);setOnClickListener(v->go(at+1));
        scrim.setColor(0xe0160d21);
        ring.setStyle(Paint.Style.STROKE);ring.setStrokeWidth(q.dp(2));ring.setColor(LIME);
        radius=q.dp(22);
        card=q.box(false);card.setBackground(q.shape(PAPER,22));card.setClickable(true);
        card.setPadding(q.dp(18),q.dp(8),q.dp(18),q.dp(16));card.setElevation(q.dp(8));card.setAlpha(0);
        LinearLayout top=q.add(card,q.box(true),0);
        count=q.text("",12,PURPLE,true);top.addView(count);
        q.spacer(top);
        TextView skip=q.text("Pular",14,MUTED,true);skip.setGravity(Gravity.CENTER);
        skip.setMinimumHeight(q.dp(48));skip.setPadding(q.dp(16),0,0,0);skip.setOnClickListener(v->finish());
        top.addView(skip);
        title=q.add(card,q.text("",20,INK,true),0);
        note=q.add(card,q.text("",15,MUTED,false),6);note.setLineSpacing(q.dp(2),1);
        next=q.add(card,q.action("",LIME,INK,v->go(at+1)),14);
        addView(card,new LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
    }
    /** Inclui o elemento se ele estiver na tela. Os ocultos ficam fora do passeio. */
    void add(View target,String heading,String text,int corner){
        if(target!=null&&target.isShown())stops.add(new Stop(target,heading,text,corner));
    }
    void show(){
        if(stops.isEmpty()){closed=true;done.run();return;}
        ((ViewGroup)q.host.getWindow().getDecorView()).addView(this,new ViewGroup.LayoutParams(-1,-1));
        setAlpha(0);animate().alpha(1).setDuration(220);
    }
    /** Encerra em qualquer ponto. O passeio conta como visto. */
    void finish(){
        if(closed)return;
        closed=true;
        if(move!=null)move.cancel();
        done.run();
        q.smoothScrollTo(0,0);
        animate().alpha(0).setDuration(180).withEndAction(()->{
            ViewGroup parent=(ViewGroup)getParent();if(parent!=null)parent.removeView(this);
        });
    }
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        super.onLayout(changed,l,t,r,b);
        if(!started&&r>l&&b>t){started=true;post(()->go(0));}
    }
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        if(at>=0&&oldW>0)post(()->place(false));
    }
    @Override protected void onDraw(Canvas canvas){
        path.rewind();path.setFillType(Path.FillType.EVEN_ODD);
        path.addRect(0,0,getWidth(),getHeight(),Path.Direction.CW);
        if(!hole.isEmpty())path.addRoundRect(hole,radius,radius,Path.Direction.CW);
        canvas.drawPath(path,scrim);
        if(!hole.isEmpty())canvas.drawRoundRect(hole,radius,radius,ring);
    }
    private void go(int index){
        if(closed||index<0)return;
        if(index>=stops.size()){finish();return;}
        at=index;place(true);
    }
    /** Área do elemento nas coordenadas do passeio, com uma folga em volta. */
    private void locate(View v,RectF out){
        int[] a=new int[2],b=new int[2];
        v.getLocationInWindow(a);getLocationInWindow(b);
        float x=a[0]-b[0],y=a[1]-b[1],pad=q.dp(6);
        out.set(x-pad,y-pad,x+v.getWidth()+pad,y+v.getHeight()+pad);
    }
    private int[] bars(){
        WindowInsets in=getRootWindowInsets();
        if(in==null)return new int[]{0,0};
        if(Build.VERSION.SDK_INT>=30){
            android.graphics.Insets i=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            return new int[]{i.top,i.bottom};
        }
        return new int[]{in.getSystemWindowInsetTop(),in.getSystemWindowInsetBottom()};
    }
    /** Rola a tela até o elemento, leva o foco até ele e posiciona o balão onde houver espaço. */
    private void place(boolean animated){
        if(closed||at<0||getWidth()==0)return;
        final Stop stop=stops.get(at);
        final boolean first=hole.isEmpty();
        if(move!=null)move.cancel();
        final int fromScroll=q.getScrollY();
        final RectF target=new RectF();locate(stop.target,target);
        View content=q.getChildAt(0);
        int room=q.getHeight()-q.getPaddingTop()-q.getPaddingBottom();
        int max=Math.max(0,content.getHeight()-room);
        int[] panel=new int[2],self=new int[2];q.getLocationInWindow(panel);getLocationInWindow(self);
        float inPanel=target.top-(panel[1]-self[1])+fromScroll;
        float lead=Math.max(q.dp(24),(q.getHeight()-target.height())/4f);
        final int toScroll=Math.max(0,Math.min(max,Math.round(inPanel-lead)));
        final RectF end=new RectF(target);end.offset(0,fromScroll-toScroll);

        boolean last=at==stops.size()-1;
        count.setText((at+1)+" de "+stops.size());
        title.setText(stop.title);note.setText(stop.note);
        next.setText(last?"Entendi":"Próximo");
        int[] bar=bars();
        int width=Math.min(getWidth()-q.dp(32),q.dp(420));
        card.getLayoutParams().width=width;card.requestLayout();
        card.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
        int tall=card.getMeasuredHeight(),gap=q.dp(14);
        float safeTop=bar[0]+q.dp(12),safeBottom=getHeight()-bar[1]-q.dp(12);
        float y=end.bottom+gap+tall<=safeBottom?end.bottom+gap:end.top-gap-tall>=safeTop?end.top-gap-tall:safeBottom-tall;
        card.animate().cancel();card.setAlpha(0);card.setTranslationY(y);
        card.animate().alpha(1).setStartDelay(animated?160:0).setDuration(200);
        announceForAccessibility(stop.title+". "+stop.note);

        final float fromRadius=radius,toRadius=q.dp(stop.radius);
        if(!animated){
            q.setScrollY(toScroll);locate(stop.target,hole);radius=toRadius;invalidate();return;
        }
        final RectF begin=new RectF(first?target:hole);
        if(first)begin.inset(-q.dp(56),-q.dp(56));
        move=ValueAnimator.ofFloat(0,1);move.setDuration(first?460:380);move.setInterpolator(new DecelerateInterpolator(1.6f));
        final RectF a=new RectF(),b=new RectF();
        move.addUpdateListener(an->{
            float f=(float)an.getAnimatedValue();
            q.setScrollY(Math.round(fromScroll+(toScroll-fromScroll)*f));
            // O ponto de partida e o de chegada acompanham a rolagem durante o movimento.
            a.set(begin);a.offset(0,fromScroll-q.getScrollY());
            locate(stop.target,b);
            hole.set(a.left+(b.left-a.left)*f,a.top+(b.top-a.top)*f,a.right+(b.right-a.right)*f,a.bottom+(b.bottom-a.bottom)*f);
            radius=fromRadius+(toRadius-fromRadius)*f;
            invalidate();
        });
        move.start();
    }
}
