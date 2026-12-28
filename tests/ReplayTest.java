package br.com.capi.tempo;
import java.util.*;

/** Replay overlapping UsageEvents windows, comparing against a known foreground timeline. */
public class ReplayTest {
    public static void main(String[] args){
        for(int seed=1;seed<=100;seed++){
            Random rng=new Random(seed);
            Budget b=new Budget();b.enabled=true;b.mode=1+seed%4;
            b.earning.add("reader");b.earning.add("pdf");b.selected.add("video");b.selected.add("social");
            b.setBase(0);
            String[] names={"reader","pdf","video","social","free"};
            List<Long> at=new ArrayList<>();List<String> apps=new ArrayList<>();
            int interval=new int[]{20,24,30,40}[b.mode-1]*1000;
            long reading=0,spent=0,clock=0;
            for(int n=0;n<1000;n++){
                long duration=1+rng.nextInt(5400);int idx=rng.nextInt(names.length);
                at.add(clock);apps.add(names[idx]);
                if(idx<=1)reading+=duration;
                else if(idx<=3)spent=Math.min(reading/interval*60000,spent+duration);
                clock+=duration;
            }
            UsageTracker tracker=new UsageTracker();tracker.reset(0);
            int p=0;
            for(long start=0;start<clock;){
                long end=Math.min(clock,start+20+rng.nextInt(1200));
                while(p<at.size()&&at.get(p)<start-2500)p++;
                for(int i=p;i<at.size()&&at.get(i)<=end;i++){
                    if(i>0)tracker.consume(at.get(i),2,apps.get(i-1),"A");
                    tracker.consume(at.get(i),1,apps.get(i),"A");
                }
                UsageTracker.post(b,tracker.finish(end),0,0);start=end;
            }
            if(b.used()!=spent||b.learned()!=reading||b.left()!=reading/interval*60000-spent)throw new AssertionError("Seed "+seed);
        }
        System.out.println("100.000 intervalos em sessões com janelas sobrepostas e quatro níveis OK");
        resets();
    }
    /**
     * P0-02. O mesmo laço do serviço, agora com lacunas acima de 30 s, bloqueios e o aviso de desbloqueio atrasado.
     * Depois de cada reset o app aberto volta pela busca longa. O total por app precisa bater com a linha do tempo.
     */
    static void resets(){
        final int RESUME=UsageTracker.RESUME,PAUSE=UsageTracker.PAUSE,OFF=UsageTracker.SCREEN_OFF,ON=UsageTracker.SCREEN_ON,
            LOCK=UsageTracker.LOCK,UNLOCK=UsageTracker.UNLOCK;
        String[] names={"reader","pdf","video","social","free"};
        long base=3*UsageTracker.LOOKBACK,polls=0,seeds=0,races=0;
        for(int seed=1;seed<=100;seed++){
            Random rng=new Random(seed);
            // Linha do tempo: trechos de app e de bloqueio. open[i] é quando o aparelho passa a informar o desbloqueio.
            List<Long> begin=new ArrayList<>(),open=new ArrayList<>();List<String> owner=new ArrayList<>();
            List<Long> at=new ArrayList<>();List<Integer> type=new ArrayList<>();List<String> app=new ArrayList<>();
            long clock=base;String last=null;
            for(int n=0;n<1000;n++){
                boolean lock=last!=null&&rng.nextInt(25)==0;
                String name=lock?null:names[rng.nextInt(names.length)];
                begin.add(clock);owner.add(name);
                if(last!=null){at.add(clock);type.add(PAUSE);app.add(last);}
                if(lock){
                    at.add(clock);type.add(OFF);app.add("android");at.add(clock);type.add(LOCK);app.add("android");
                    open.add(clock);clock+=3000+rng.nextInt(20000);
                }else{
                    boolean unlock=n>0&&last==null,first=rng.nextBoolean();
                    if(unlock){at.add(clock);type.add(ON);app.add("android");}
                    if(unlock&&first){at.add(clock);type.add(UNLOCK);app.add("android");}
                    at.add(clock);type.add(RESUME);app.add(name);
                    if(unlock&&!first){at.add(clock);type.add(UNLOCK);app.add("android");}
                    open.add(unlock?clock+rng.nextInt(400):clock);clock+=1+rng.nextInt(5400);
                }
                last=name;
            }
            begin.add(clock);
            Map<String,Long> expected=new HashMap<>(),counted=new HashMap<>();
            UsageTracker tracker=new UsageTracker();tracker.reset(base);
            boolean awakeBefore=true;long edge=base;
            for(long previous=base;previous<clock;){
                boolean gap=rng.nextInt(60)==0;
                long now=Math.min(clock,previous+(gap?30001+rng.nextInt(60000):20+rng.nextInt(1200)));
                int segment=Collections.binarySearch(begin,now);if(segment<0)segment=-segment-2;
                segment=Math.min(segment,owner.size()-1);
                boolean awake=owner.get(segment)!=null&&now>=open.get(segment);
                if(!awake||gap){tracker.reset(now);edge=now;}
                long from=-1;
                if(awake){
                    long start=tracker.window(previous);
                    if(start<previous-UsageTracker.OVERLAP){seeds++;if(!gap&&open.get(segment)>begin.get(segment)&&previous>=begin.get(segment))races++;}
                    for(int i=0;i<at.size()&&at.get(i)<=now;i++)if(at.get(i)>=start){
                        tracker.consume(at.get(i),type.get(i),app.get(i),"A");
                        if(from<0&&type.get(i)==RESUME&&at.get(i)>=previous)from=at.get(i);
                    }
                }
                long before=edge;
                for(UsageTracker.Span s:tracker.finish(now)){
                    if(s.begin<before||s.end<=s.begin||s.end>now)throw new AssertionError("Trecho retroativo ou repetido "+seed);
                    before=s.end;counted.merge(s.id,s.end-s.begin,Long::sum);
                }
                edge=now;
                // Sem reset conta o intervalo inteiro. Depois de uma consulta bloqueada, só a partir de um RESUME novo.
                if(awake&&!gap&&(awakeBefore||from>=0)){
                    long since=awakeBefore?previous:from;
                    for(int i=0;i<owner.size();i++){
                        long part=Math.min(now,begin.get(i+1))-Math.max(since,begin.get(i));
                        if(part>0&&owner.get(i)!=null)expected.merge(owner.get(i),part,Long::sum);
                    }
                }
                awakeBefore=awake;previous=now;polls++;
            }
            if(!expected.equals(counted))throw new AssertionError("Seed "+seed+" "+expected+" "+counted);
        }
        if(seeds<1000||races<100)throw new AssertionError("Cenário fraco "+seeds+" "+races);
        System.out.println(polls+" consultas com "+seeds+" reconstruções após lacuna ou bloqueio, "+races+" na corrida do desbloqueio OK");
    }
}
