package br.com.capi.tempo;

import java.util.*;

/** Splits a poll at Android's foreground changes, rather than assigning the full poll to one app. */
final class UsageTracker {
    static final int RESUME=1,PAUSE=2,SCREEN_OFF=15,SCREEN_ON=16,LOCK=17,UNLOCK=18,STOP=23,DESTROY=24;
    private long cursor, lastEvent;
    private String current="",activity="";
    private boolean asleep,locked;
    private final List<Span> pending=new ArrayList<>();
    static final class Span {
        final String id;
        final long begin,end;
        Span(String app,long at,long to){id=app;begin=at;end=to;}
    }
    void reset(long now){
        cursor=lastEvent=now;clear();pending.clear();locked=asleep=false;
    }
    private void clear(){current=activity="";}
    String current(){return current;}
    private void advance(long time){
        if(time<=cursor)return;
        if(!current.isEmpty()&&!asleep&&!locked)pending.add(new Span(current,cursor,time));
        cursor=time;
    }
    void consume(long at,int type,String app,String cls){
        if(at<lastEvent)return;
        if(type!=RESUME&&type!=PAUSE&&type!=STOP&&type!=DESTROY&&type!=SCREEN_OFF&&type!=LOCK&&type!=UNLOCK&&type!=SCREEN_ON)return;
        advance(at);lastEvent=at;
        switch(type){
            case SCREEN_OFF:asleep=true;clear();return;
            case LOCK:locked=true;clear();return;
            case SCREEN_ON:asleep=false;return;
            case UNLOCK:locked=false;return;
            case RESUME:
                if(asleep||locked||app==null){clear();return;}
                current=app;activity=cls==null?"":cls;return;
            default:
                if(current.equals(app)&&(cls==null||activity.isEmpty()||activity.equals(cls)))clear();
        }
    }
    List<Span> finish(long end){
        advance(end);
        List<Span> result=new ArrayList<>(pending);pending.clear();return result;
    }
    static boolean safeGap(long wall,long elapsed){
        return wall>=0&&elapsed>=0&&elapsed<=30000&&Math.abs(wall-elapsed)<=1500;
    }
    static void post(Budget b,List<Span> spans,long midnight,long since){
        for(Span s:spans)b.apply(s.id,s.end-Math.max(Math.max(midnight,since),s.begin));
    }
}
