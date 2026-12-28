package br.com.capi.tempo;

import java.util.*;

/** Splits a poll at Android's foreground changes, rather than assigning the full poll to one app. */
final class UsageTracker {
    /** Códigos de UsageEvents.Event. 15 é SCREEN_INTERACTIVE, tela acesa, e 16 é SCREEN_NON_INTERACTIVE. */
    static final int RESUME=1,PAUSE=2,SCREEN_ON=15,SCREEN_OFF=16,LOCK=17,UNLOCK=18,STOP=23,DESTROY=24,SHUTDOWN=26,STARTUP=27;
    /** Sobreposição entre consultas seguidas e alcance da busca única feita depois de um reset. */
    static final long OVERLAP=2500,LOOKBACK=12*3600000L;
    private long cursor,lastEvent,origin;
    private String current="",activity="";
    /** stale pede a reconstrução do estado e seeding marca a consulta que a faz. held segura o tempo do app recuperado nela. */
    private boolean asleep,locked,stale,seeding,held;
    private final List<Span> pending=new ArrayList<>();
    static final class Span {
        final String id;
        final long begin,end;
        Span(String app,long at,long to){id=app;begin=at;end=to;}
    }
    void reset(long now){
        cursor=lastEvent=origin=now;clear();pending.clear();locked=asleep=seeding=held=false;stale=true;
    }
    /**
     * Início da janela da próxima consulta. Depois de um reset volta LOOKBACK uma única vez e libera os
     * eventos antigos, que refazem só o estado. O cursor de tempo fica no instante do reset.
     */
    long window(long previous){
        if(!stale)return Math.max(0,previous-OVERLAP);
        stale=false;seeding=true;lastEvent=Long.MIN_VALUE;
        return Math.max(0,origin-LOOKBACK);
    }
    private void clear(){current=activity="";}
    String current(){return current;}
    private void advance(long time){
        if(time<=cursor)return;
        if(!current.isEmpty()&&!asleep&&!locked&&!held)pending.add(new Span(current,cursor,time));
        cursor=time;
    }
    void consume(long at,int type,String app,String cls){
        if(at<lastEvent)return;
        if(type!=RESUME&&type!=PAUSE&&type!=STOP&&type!=DESTROY&&type!=SCREEN_OFF&&type!=LOCK&&type!=UNLOCK&&type!=SCREEN_ON
                &&type!=SHUTDOWN&&type!=STARTUP)return;
        // Anterior ao reset: derruba ou recupera o app, sem marcar tela ou bloqueio. Quem semeia já conferiu o aparelho.
        boolean old=at<origin;
        advance(at);lastEvent=at;
        switch(type){
            case SCREEN_OFF:asleep|=!old;clear();return;
            case LOCK:locked|=!old;clear();return;
            case SCREEN_ON:asleep=false;return;
            case UNLOCK:locked=false;return;
            case SHUTDOWN:case STARTUP:clear();return;
            case RESUME:
                if(asleep||locked||app==null){clear();return;}
                // O app recuperado na reconstrução só conta depois do fim dessa consulta, que viu o aparelho desbloqueado.
                held=old&&seeding;
                current=app;activity=cls==null?"":cls;return;
            default:
                if(current.equals(app)&&(cls==null||activity.isEmpty()||activity.equals(cls)))clear();
        }
    }
    List<Span> finish(long end){
        advance(end);held=seeding=false;
        List<Span> result=new ArrayList<>(pending);pending.clear();return result;
    }
    static boolean safeGap(long wall,long elapsed){
        return wall>=0&&elapsed>=0&&elapsed<=30000&&Math.abs(wall-elapsed)<=1500;
    }
    static void post(Budget b,List<Span> spans,long midnight,long since){
        for(Span s:spans)b.apply(s.id,s.end-Math.max(Math.max(midnight,since),s.begin));
    }
}
