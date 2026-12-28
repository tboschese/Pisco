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
    }
}
