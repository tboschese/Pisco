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
        context();
        System.out.println("Tela dividida, tela de leitura e toque recente OK");
    }
    /** Ganho só com o leitor sozinho, na tela de leitura e com toque recente. O resto vira espera. */
    static void context(){
        final String KINDLE="com.amazon.kindle",BOOK="com.amazon.kcp.reader.StandAloneBookReaderActivity",LIB="com.amazon.kcp.library.LibraryActivity";
        Budget b=new Budget();b.enabled=true;b.earning.add("reader");b.earning.add(KINDLE);b.selected.add("video");
        UsageTracker t=new UsageTracker();t.reset(0);
        // Janela flutuante: o vídeo continua retomado quando o leitor entra. O leitor não pontua e o saldo cai.
        t.consume(1000,RESUME,"video","V");t.consume(2000,RESUME,"reader","R");
        assert t.current().equals("reader")&&t.beside().equals("video");
        UsageTracker.post(b,t.finish(5000),0,0);
        assert b.used()==4000&&b.learned()==0&&b.waiting.get("reader")==3000:"vídeo ao lado";
        // O vídeo fecha e o leitor fica sozinho. Depois o leitor fecha e o app livre que dividia a tela assume.
        t.consume(5000,STOP,"video","V");
        assert t.beside().isEmpty();
        t.consume(6000,RESUME,"free","F");t.consume(7000,PAUSE,"reader","R");
        assert t.current().equals("free")&&t.beside().isEmpty();
        UsageTracker.post(b,t.finish(8000),0,0);
        assert b.used()==4000&&b.learned()==1000&&b.waiting.get("reader")==4000:"app livre ao lado";
        // Na troca comum a pausa do anterior chega logo depois e a tela deixa de estar dividida.
        t.consume(8000,RESUME,"reader","R");t.consume(8040,PAUSE,"free","F");
        UsageTracker.post(b,t.finish(9040),0,0);
        assert b.learned()==2000&&b.waiting.get("reader")==4040:"troca comum";
        // Bloqueio limpa também o app ao lado.
        t.consume(9100,RESUME,"video","V");t.consume(9200,LOCK,"android",null);
        assert t.current().isEmpty()&&t.beside().isEmpty();
        t.finish(9300);

        // Leitor conhecido: antes de a tela de leitura aparecer no dia, tudo conta. Depois, só ela.
        assert Readers.known(KINDLE)&&Readers.page(KINDLE,BOOK)&&!Readers.page(KINDLE,LIB)&&!Readers.page(KINDLE,null)&&!Readers.known("reader");
        assert !Readers.page("com.adobe.reader","com.adobe.reader.AdobeReader")&&Readers.page("com.adobe.reader","com.adobe.reader.viewer.ARViewerActivity");
        b=new Budget();b.enabled=true;b.earning.add(KINDLE);b.day=10;
        t.reset(20000);
        t.consume(20000,RESUME,KINDLE,LIB);t.consume(21000,RESUME,KINDLE,BOOK);t.consume(21010,PAUSE,KINDLE,LIB);
        t.consume(23000,RESUME,KINDLE,LIB);t.consume(23010,PAUSE,KINDLE,BOOK);
        UsageTracker.post(b,t.finish(26000),0,0);
        assert b.learned()==3000&&b.waiting.get(KINDLE)==3000:"biblioteca depois do livro";
        assert b.hold(KINDLE,LIB,"",26000,null)==Budget.MENU&&b.hold(KINDLE,BOOK,"",26000,null)==Budget.COUNTING
            &&b.hold(KINDLE,BOOK,"video",26000,null)==Budget.SHARED;
        b.rollover(11);
        assert b.waiting.isEmpty()&&b.reading(KINDLE,LIB):"a regra recomeça no dia seguinte";

        // Toque: sem prova de que o aparelho entrega o sinal, tudo conta. Com ela, cada toque vale GRACE.
        Attention a=new Attention();long g=Attention.GRACE;
        assert a.counted(0,5000)==5000;
        a.touch(1000,false);
        assert a.counted(g+2000,g+3000)==1000:"toque do próprio Pisco não prova o sinal";
        a.touch(1000,true);
        assert a.counted(1000,2000)==1000&&a.counted(g,g+2000)==1000&&a.counted(g+2000,g+3000)==0&&a.counted(5,5)==0;
        a.wake(g+2500);
        assert a.counted(g+2500,g+3000)==500:"desbloqueio vale como presença";
        a.reset();
        assert a.counted(g+2000,g+3000)==1000;
        b=new Budget();b.enabled=true;b.earning.add("reader");
        a.touch(100000,true);
        t.reset(100000);t.consume(100000,RESUME,"reader","R");
        UsageTracker.post(b,t.finish(100000+g+60000),0,0,a);
        assert b.learned()==g&&b.waiting.get("reader")==60000:"dois minutos por toque";
        assert b.hold("reader","R","",100000+g+60000,a)==Budget.IDLE;
        a.touch(100000+g+60000,true);
        UsageTracker.post(b,t.finish(100000+g+90000),0,0,a);
        assert b.learned()==g+30000&&b.hold("reader","R","",100000+g+90000,a)==Budget.COUNTING:"volta com o toque";
        // Audiolivro: com áudio tocando não precisa de toque. Sem áudio, vale a regra do toque. Música não dispensa o toque nos outros apps.
        final String AUDIBLE="com.audible.application";
        assert Readers.audio(AUDIBLE)&&!Readers.audio(KINDLE)&&Readers.picks.containsKey(AUDIBLE)&&Catalog.kind(AUDIBLE,Catalog.VIDEO)==Catalog.EARN;
        Budget ear=new Budget();ear.enabled=true;ear.earning.add(AUDIBLE);ear.earning.add("reader");
        Attention s=new Attention();s.touch(500000,true);s.sound(true);
        UsageTracker u=new UsageTracker();u.reset(500000);u.consume(500000,RESUME,AUDIBLE,"P");
        UsageTracker.post(ear,u.finish(500000+3*g),0,0,s);
        assert ear.reading.get(AUDIBLE)==3*g&&ear.hold(AUDIBLE,"P","",500000+3*g,s)==Budget.COUNTING:"áudio tocando";
        s.sound(false);
        UsageTracker.post(ear,u.finish(500000+4*g),0,0,s);
        assert ear.reading.get(AUDIBLE)==3*g&&ear.hold(AUDIBLE,"P","",500000+4*g,s)==Budget.SILENT:"áudio parado";
        s.sound(true);u.consume(500000+4*g,PAUSE,AUDIBLE,"P");u.consume(500000+4*g,RESUME,"reader","R");
        UsageTracker.post(ear,u.finish(500000+5*g),0,0,s);
        assert !ear.reading.containsKey("reader")&&ear.hold("reader","R","",500000+5*g,s)==Budget.IDLE:"música não dispensa o toque";
        // Escuta fora da tela: o serviço em primeiro plano do app de escuta diz quem toca, e só vale com áudio.
        Playback pb=new Playback();
        assert pb.app().isEmpty();
        pb.consume(Playback.START,KINDLE,"S");pb.consume(Playback.START,"music","S");
        assert pb.app().isEmpty():"só apps de escuta";
        pb.consume(Playback.START,AUDIBLE,"Player");pb.consume(Playback.START,AUDIBLE,"Download");
        pb.consume(Playback.STOP,AUDIBLE,"Download");
        assert pb.app().equals(AUDIBLE):"um serviço ainda aberto";
        pb.consume(Playback.START,AUDIBLE,"Player");pb.consume(Playback.STOP,AUDIBLE,"Player");
        assert pb.app().isEmpty():"repetir o início não segura o app";
        pb.consume(Playback.STOP,AUDIBLE,"Player");pb.consume(Playback.CONTINUING,AUDIBLE,"Player");
        pb.consume(Playback.START,"com.storytel","P");
        assert pb.app().equals("com.storytel"):"vale o que começou por último";
        pb.consume(Playback.STOP,"com.storytel","P");
        assert pb.app().equals(AUDIBLE);
        pb.consume(UsageTracker.SHUTDOWN,null,null);
        assert pb.app().isEmpty():"desligar o aparelho encerra tudo";
        Budget bg=new Budget();bg.enabled=true;bg.setBase(Budget.MIN*600);
        bg.earning.add(AUDIBLE);bg.earning.add("reader");bg.selected.add("video");
        Attention h=new Attention();h.touch(900000,true);h.sound(true);
        UsageTracker w=new UsageTracker();w.reset(900000);w.consume(900000,RESUME,"mapa","M");
        UsageTracker.post(bg,w.finish(900000+g),0,0,h,AUDIBLE);
        assert bg.reading.get(AUDIBLE)==g&&bg.waiting.isEmpty():"ouvindo com app livre na frente";
        assert bg.listening(AUDIBLE,"mapa","",Budget.COUNTING,true).equals(AUDIBLE)&&bg.listening(AUDIBLE,"","",Budget.COUNTING,true).equals(AUDIBLE);
        UsageTracker.post(bg,w.finish(900000+2*g),0,0,h,"");
        UsageTracker.post(bg,w.finish(900000+3*g),0,0,h,"mapa");
        assert bg.reading.get(AUDIBLE)==g:"sem reprodução em segundo plano não rende";
        h.sound(false);
        UsageTracker.post(bg,w.finish(900000+4*g),0,0,h,AUDIBLE);
        assert bg.reading.get(AUDIBLE)==g&&bg.listening(AUDIBLE,"mapa","",Budget.COUNTING,false).isEmpty():"pausado não rende";
        h.sound(true);
        w.consume(900000+4*g,PAUSE,"mapa","M");w.consume(900000+4*g,RESUME,"video","V");
        UsageTracker.post(bg,w.finish(900000+5*g),0,0,h,AUDIBLE);
        assert bg.reading.get(AUDIBLE)==g&&bg.used()==g:"com app de gasto na frente só gasta";
        assert bg.listening(AUDIBLE,"video","",Budget.COUNTING,true).isEmpty()&&bg.listening(AUDIBLE,"mapa","video",Budget.COUNTING,true).isEmpty();
        // Leitor parado na frente: o tempo que a tela não pontuou vai para a escuta, sem contar duas vezes.
        w.consume(900000+5*g,PAUSE,"video","V");w.consume(900000+5*g,RESUME,"reader","R");
        UsageTracker.post(bg,w.finish(900000+7*g),0,0,h,AUDIBLE);
        assert bg.learned()==3*g&&bg.reading.get(AUDIBLE)==3*g&&!bg.reading.containsKey("reader")&&bg.waiting.isEmpty():"leitor parado e áudio tocando";
        assert bg.listening(AUDIBLE,"reader","",Budget.IDLE,true).equals(AUDIBLE)&&bg.listening(AUDIBLE,"reader","",Budget.COUNTING,true).isEmpty();
        h.touch(900000+7*g,true);
        UsageTracker.post(bg,w.finish(900000+8*g),0,0,h,AUDIBLE);
        assert bg.learned()==4*g&&bg.reading.get("reader")==g&&bg.reading.get(AUDIBLE)==3*g:"lendo e ouvindo conta uma vez";
        // App de escuta dividindo a tela com um app livre rende. Com um app de gasto ao lado, não.
        w.consume(900000+8*g,PAUSE,"reader","R");w.consume(900000+8*g,RESUME,"mapa","M");w.consume(900000+8*g,RESUME,AUDIBLE,"P");
        UsageTracker.post(bg,w.finish(900000+9*g),0,0,h,AUDIBLE);
        assert bg.reading.get(AUDIBLE)==4*g&&bg.hold(AUDIBLE,"P","mapa",900000+9*g,h)==Budget.COUNTING:"escuta ao lado de app livre";
        assert bg.hold(AUDIBLE,"P","video",900000+9*g,h)==Budget.SHARED&&bg.hold("reader","R","mapa",900000+9*g,h)==Budget.SHARED;
        assert bg.listening("outro","mapa","",Budget.COUNTING,true).isEmpty()&&bg.listening(null,"mapa","",Budget.COUNTING,true).isEmpty():"só app que rende";
        // App de gasto não depende de toque.
        b.selected.add("video");b.setBase(Budget.MIN*600);
        t.consume(100000+g+90000,PAUSE,"reader","R");t.consume(100000+g+90000,RESUME,"video","V");
        UsageTracker.post(b,t.finish(100000+3*g+90000),0,0,a);
        assert b.used()==2*g:"vídeo parado gasta";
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
        assert b.learned()==600000&&b.left()==35*Budget.MIN:"dez minutos após o reset";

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
