package br.com.capi.tempo;

import java.util.*;
public final class UsageTrackerTest {
    public static void main(String[] args){
        Budget b=new Budget();b.enabled=true;b.earning.add("a");b.earning.add("c");b.selected.add("b");
        UsageTracker t=new UsageTracker();
        t.reset(1000);t.consume(100,1,"a","X");
        assert t.current().isEmpty();
        t.consume(1100,1,"a","X");
        t.consume(1300,1,"a","Y");
        t.consume(1400,23,"a","X");
        assert t.current().equals("a");
        t.consume(2000,1,"b","Z");t.consume(2010,2,"a","Y");
        assert t.current().equals("b");
        t.consume(2400,2,"b","Z");
        t.consume(2700,1,"c","B");
        UsageTracker.post(b,t.finish(2800),0,0);
        assert b.used()==400&&b.learned()==1000:"split";
        t.consume(2700,1,"c","B");
        // Na plataforma 16 é a tela apagada e 15 a tela acesa. Os dois códigos estavam trocados aqui e no rastreador.
        t.consume(2900,16,"android",null);
        t.consume(3000,1,"a","X");
        assert t.current().isEmpty();
        t.consume(3500,15,"android",null);
        t.consume(3600,17,"android",null);
        t.consume(3700,1,"a","X");
        assert t.current().isEmpty();
        t.consume(3900,18,"android",null);
        t.consume(4100,1,"a","X");t.consume(4200,23,"a","X");
        UsageTracker.post(b,t.finish(5000),0,0);
        assert b.learned()==1200:"lock";
        t.consume(5100,1,"a","X");t.consume(5350,2,"a","X");
        UsageTracker.post(b,t.finish(5450),5200,5150);
        assert b.learned()==1350:"midnight";
        t.consume(5500,1,"b","Y");UsageTracker.post(b,t.finish(6000),0,5900);
        assert b.used()==500:"configuration cutoff";
        t.reset(10000);t.consume(7300,1,"a",null);
        assert t.finish(11000).isEmpty();
        assert !UsageTracker.safeGap(65000,65000)&&!UsageTracker.safeGap(4000,1000)&&UsageTracker.safeGap(1000,1040);
        System.out.println("Transições rápidas, tela apagada, bloqueio, duplicação, meia-noite e pausas OK");
        recovery();
        System.out.println("Recuperação do primeiro plano após reset, sem crédito retroativo e sem dupla contagem OK");
    }
    static final int RESUME=UsageTracker.RESUME,PAUSE=UsageTracker.PAUSE,STOP=UsageTracker.STOP,OFF=UsageTracker.SCREEN_OFF,
        ON=UsageTracker.SCREEN_ON,LOCK=UsageTracker.LOCK,UNLOCK=UsageTracker.UNLOCK;
    static long total(List<UsageTracker.Span> spans,String id,long from){
        long sum=0;
        for(UsageTracker.Span s:spans){assert s.begin>=from&&s.end>s.begin:"trecho";if(s.id.equals(id))sum+=s.end-s.begin;}
        return sum;
    }
    /** P0-02. Depois de um reset o app que já estava aberto volta a contar, sempre a partir do reset. */
    static void recovery(){
        assert ON==15&&OFF==16&&LOCK==17&&UNLOCK==18&&RESUME==1&&PAUSE==2&&STOP==23:"códigos de UsageEvents.Event";
        // Lacuna longa com o leitor aberto o tempo todo. O RESUME antigo volta em toda consulta e conta uma vez só.
        Budget b=new Budget();b.enabled=true;b.earning.add("kindle");
        UsageTracker t=new UsageTracker();
        t.reset(0);
        assert t.window(0)==0&&t.window(9000)==9000-UsageTracker.OVERLAP:"janela curta";
        t.consume(1000,RESUME,"kindle","Reader");
        assert total(t.finish(10000),"kindle",1000)==9000;
        t.reset(50000);
        assert t.window(10000)==0:"busca longa limitada a zero";
        t.consume(1000,RESUME,"kindle","Reader");
        assert t.current().equals("kindle"):"estado recuperado";
        assert t.finish(50000).isEmpty():"sem crédito anterior ao reset";
        for(long now=50850,previous=50000;previous<650000;previous=now,now=Math.min(650000,now+850)){
            assert t.window(previous)==previous-UsageTracker.OVERLAP:"uma busca longa por reset";
            t.consume(1000,RESUME,"kindle","Reader");
            UsageTracker.post(b,t.finish(now),0,0);
        }
        assert b.learned()==600000&&b.left()==45*Budget.MIN:"dez minutos após o reset";

        // A busca longa recua LOOKBACK a partir do reset e não se repete sem outro reset.
        long day=3*UsageTracker.LOOKBACK;
        t.reset(day);
        assert t.window(day-40000)==day-UsageTracker.LOOKBACK&&t.window(day)==day-UsageTracker.OVERLAP:"alcance";

        // Sem a janela longa nada antigo entra. Com ela, o último evento decide, e fim em pausa, parada, tela apagada ou bloqueio fica vazio.
        t.reset(day);t.consume(day-9000,RESUME,"a","X");
        assert t.current().isEmpty()&&t.finish(day+850).isEmpty():"sem busca longa";
        int[] last={PAUSE,STOP,OFF,LOCK,UsageTracker.SHUTDOWN};
        for(int type:last){
            t.reset(day);t.window(day);
            t.consume(day-9000,RESUME,"a","X");t.consume(day-5000,type,type==PAUSE||type==STOP?"a":"android",type==PAUSE||type==STOP?"X":null);
            assert t.current().isEmpty()&&t.finish(day+850).isEmpty():"fim vazio "+type;
            t.consume(day+900,RESUME,"a","X");
            assert total(t.finish(day+1700),"a",day+900)==800:"evento novo após fim vazio "+type;
        }
        // A parada da atividade anterior do mesmo app não derruba a atual. Outro app retomado depois vence.
        t.reset(day);t.window(day);
        t.consume(day-9000,RESUME,"a","X");t.consume(day-8000,RESUME,"a","Y");t.consume(day-7900,STOP,"a","X");
        assert t.current().equals("a");
        t.consume(day-7000,PAUSE,"a","Y");t.consume(day-7000,RESUME,"b","Z");t.consume(day-6900,STOP,"a","Y");
        assert t.current().equals("b")&&t.finish(day).isEmpty();
        assert total(t.finish(day+850),"b",day)==850;

        // Janelas sobrepostas depois da semeadura: eventos antigos repetidos não trocam o app nem repetem tempo.
        long previous=day+850;
        t.window(previous);
        t.consume(day-9000,RESUME,"a","X");
        assert t.current().equals("b"):"evento mais antigo que o último visto";
        t.consume(day-7000,RESUME,"b","Z");t.consume(day+1000,PAUSE,"b","Z");t.consume(day+1000,RESUME,"a","X");
        List<UsageTracker.Span> mixed=t.finish(day+1700);
        assert total(mixed,"b",day+850)==150&&total(mixed,"a",day+850)==700:"troca";
        t.window(day+1700);
        t.consume(day-7000,RESUME,"b","Z");t.consume(day+1000,PAUSE,"b","Z");t.consume(day+1000,RESUME,"a","X");
        assert t.current().equals("a")&&total(t.finish(day+2550),"a",day+1700)==850:"sobreposição";

        // Evento atrasado: anterior ao reset, mas só visível na consulta seguinte. Recupera o estado e não rende o passado.
        t.reset(day);t.window(day);
        assert t.finish(day).isEmpty();
        t.window(day);t.consume(day-200,RESUME,"a","X");
        assert t.current().equals("a")&&total(t.finish(day+850),"a",day)==850:"atrasado sem crédito anterior";
        // O mesmo instante com pausa e retomada, reentregue pela sobreposição, não interrompe a contagem.
        t.reset(day);t.window(day);
        t.consume(day-300,RESUME,"a","X");t.consume(day-100,PAUSE,"a","X");t.consume(day-100,RESUME,"a","X");
        assert t.finish(day).isEmpty();
        t.window(day);t.consume(day-100,PAUSE,"a","X");t.consume(day-100,RESUME,"a","X");
        assert total(t.finish(day+850),"a",day)==850:"empate reentregue";

        // Bloqueado: reset a cada consulta. No desbloqueio só contam eventos novos, do RESUME em diante,
        // qualquer que seja a ordem entre o RESUME e o aviso de desbloqueio.
        for(int order=0;order<2;order++){
            t.reset(day);t.window(day);
            t.consume(day-9000,RESUME,"a","X");
            assert t.finish(day).isEmpty()&&total(t.finish(day+850),"a",day)==850;
            t.consume(day+900,PAUSE,"a","X");t.consume(day+950,OFF,"android",null);t.consume(day+960,LOCK,"android",null);t.consume(day+990,STOP,"a","X");
            assert total(t.finish(day+1700),"a",day+850)==50;
            t.reset(day+1700);t.reset(day+3200);t.reset(day+61700);
            assert t.window(day+60200)==day+61700-UsageTracker.LOOKBACK;
            t.consume(day-9000,RESUME,"a","X");t.consume(day+900,PAUSE,"a","X");t.consume(day+950,OFF,"android",null);
            t.consume(day+960,LOCK,"android",null);t.consume(day+990,STOP,"a","X");
            assert t.current().isEmpty():"bloqueio antigo derruba o app";
            t.consume(day+62000,ON,"android",null);
            if(order==0)t.consume(day+62100,UNLOCK,"android",null);
            t.consume(day+62300,RESUME,"a","X");
            if(order==1)t.consume(day+62400,UNLOCK,"android",null);
            assert total(t.finish(day+63200),"a",day+62300)==900:"desbloqueio "+order;
        }

        // Corrida do desbloqueio: o RESUME sai antes de o aparelho informar o desbloqueio e uma consulta cai no meio.
        // O app é recuperado, mas só conta depois da consulta que viu o aparelho desbloqueado.
        for(int order=0;order<2;order++){
            t.reset(day);t.window(day);
            t.consume(day-9000,OFF,"android",null);t.consume(day-8990,LOCK,"android",null);
            t.reset(day+1500);
            long resume=day+2700,race=day+3000,seen=day+3850;
            t.reset(race);
            assert t.window(day+1500)==race-UsageTracker.LOOKBACK;
            t.consume(day-9000,OFF,"android",null);t.consume(day-8990,LOCK,"android",null);t.consume(day+2600,ON,"android",null);
            if(order==0)t.consume(day+2650,UNLOCK,"android",null);
            t.consume(resume,RESUME,"kindle","Reader");
            if(order==1)t.consume(race+300,UNLOCK,"android",null);
            assert t.current().equals("kindle"):"corrida "+order;
            assert t.finish(seen).isEmpty():"sem crédito enquanto o bloqueio é incerto "+order;
            t.window(seen);t.consume(resume,RESUME,"kindle","Reader");
            assert total(t.finish(seen+850),"kindle",seen)==850:"corrida conta depois "+order;
        }

        // Um bloqueio posterior ao reset continua valendo: o app recuperado conta só até ele.
        t.reset(day);t.window(day);
        t.consume(day-9000,RESUME,"a","X");
        assert t.finish(day).isEmpty();
        t.consume(day+100,LOCK,"android",null);t.consume(day+200,RESUME,"a","X");
        assert t.current().isEmpty()&&total(t.finish(day+850),"a",day)==100:"bloqueio novo";
    }
}
