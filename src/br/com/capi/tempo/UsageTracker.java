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
    /**
     * App que continuava retomado quando o atual entrou: tela dividida ou janela flutuante. Na troca comum a pausa
     * do anterior chega em seguida e esvazia o campo. Uma pausa perdida se desfaz na próxima troca ou no bloqueio.
     */
    private String beside="",besideActivity="";
    /** stale pede a reconstrução do estado e seeding marca a consulta que a faz. held segura o tempo do app recuperado nela. */
    private boolean asleep,locked,stale,seeding,held;
    private final List<Span> pending=new ArrayList<>();
    static final class Span {
        /** cls é a tela do app e beside o outro app visível, vazio quando o app está sozinho. */
        final String id,cls,beside;
        final long begin,end;
        Span(String app,String screen,String other,long at,long to){id=app;cls=screen;beside=other;begin=at;end=to;}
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
    private void clear(){current=activity=beside=besideActivity="";}
    String current(){return current;}
    String activity(){return activity;}
    String beside(){return beside;}
    private static boolean same(String screen,String cls){return cls==null||screen.isEmpty()||screen.equals(cls);}
    private void advance(long time){
        if(time<=cursor)return;
        if(!current.isEmpty()&&!asleep&&!locked&&!held)pending.add(new Span(current,activity,beside,cursor,time));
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
                if(!current.isEmpty()&&!current.equals(app)){beside=current;besideActivity=activity;}
                current=app;activity=cls==null?"":cls;return;
            default:
                // Sai o app da frente e o que dividia a tela assume. Sai o do lado e o da frente fica sozinho.
                if(current.equals(app)&&same(activity,cls)){current=beside;activity=besideActivity;beside=besideActivity="";}
                else if(beside.equals(app)&&same(besideActivity,cls))beside=besideActivity="";
        }
    }
    List<Span> finish(long end){
        advance(end);held=seeding=false;
        List<Span> result=new ArrayList<>(pending);pending.clear();return result;
    }
    static boolean safeGap(long wall,long elapsed){
        return wall>=0&&elapsed>=0&&elapsed<=30000&&Math.abs(wall-elapsed)<=1500;
    }
    static void post(Budget b,List<Span> spans,long midnight,long since){post(b,spans,midnight,since,null,"");}
    static void post(Budget b,List<Span> spans,long midnight,long since,Attention a){post(b,spans,midnight,since,a,"");}
    /**
     * O gasto conta com o app na frente ou dividindo a tela. A leitura pede o app sozinho, na tela de leitura
     * e com toque recente. A escuta só pede áudio tocando e nenhum app de gasto à vista: playing é o app de
     * escuta que toca fora da tela e recebe o tempo que a tela não pontuou. Nenhum intervalo conta duas vezes.
     * O resto do tempo no app que rende fica registrado como espera.
     */
    static void post(Budget b,List<Span> spans,long midnight,long since,Attention a,String playing){
        boolean sound=a!=null&&a.sound();
        String ear=sound&&playing!=null&&b.earning.contains(playing)?playing:"";
        for(Span s:spans){
            long from=Math.max(Math.max(midnight,since),s.begin),ms=s.end-from;
            if(ms<=0)continue;
            boolean shared=!s.beside.isEmpty();
            if(b.selected.contains(s.id))b.apply(s.id,ms);
            else if(shared&&b.selected.contains(s.beside)){b.apply(s.beside,ms);b.skip(s.id,ms);}
            else if(!b.earning.contains(s.id)){
                if(!ear.isEmpty())b.apply(ear,ms);
                else if(shared)b.skip(s.beside,ms);
            }else{
                long good=sound&&Readers.audio(s.id)?ms:shared||!b.reading(s.id,s.cls)?0:a==null?ms:a.counted(from,s.end);
                b.apply(s.id,good);
                if(good<ms&&!ear.isEmpty()&&!ear.equals(s.id))b.apply(ear,ms-good);
                else b.skip(s.id,ms-good);
            }
        }
    }
}
