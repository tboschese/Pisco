package br.com.capi.tempo;
import java.util.*;

/** Values in ms, except progress in hundredths of ms. 1 point = one extra minute. */
final class Budget {
    static final long MIN=60000L;
    final Map<String,Long> usage=new HashMap<>(), reading=new HashMap<>();
    final Set<String> selected=new LinkedHashSet<>(), earning=new LinkedHashSet<>(), credited=new HashSet<>();
    long day, base=15*MIN, bonus, appBonus, progress, start, excess;
    boolean enabled;
    final Journal journal=new Journal();
    int mode=0; // Automatic when 0, fixed otherwise.
    static final int[] RATIOS={300,250,200,150};

    static long sum(Map<String,Long> amounts){
        long n=0;for(long x:amounts.values())n+=x;return n;
    }
    long used(){return sum(usage);}
    long left(){return Math.max(0,base+bonus+excess-used());}
    long learned(){return sum(reading);}
    int week(){return start<=0?1:Math.max(1,(int)((day-start)/7)+1);}
    int level(){return mode>=1&&mode<=RATIOS.length?mode:Math.min(RATIOS.length,week());}
    int rate(){return RATIOS[level()-1];}
    long untilPoint(){return (100*MIN-progress+rate()-1)/rate();}
    boolean rollover(long today){
        if(day==today)return false;
        journal.close(day,learned(),used(),bonus/MIN);
        day=today;usage.clear();reading.clear();credited.clear();
        bonus=appBonus=progress=excess=0;
        return true;
    }
    void setBase(long ms){
        base=Math.max(0,Math.min(1440*MIN,ms));
        // Reducing the base below yesterday's setting cannot create a debt for future rewards.
        excess=Math.max(0,used()-base-bonus);
    }
    void choose(boolean earn, Collection<String> ids){
        Set<String> to=earn?earning:selected, from=earn?selected:earning;
        Set<String> copy=new LinkedHashSet<>(ids);
        if(!Collections.disjoint(from,copy))throw new IllegalArgumentException("App já selecionado no outro grupo");
        to.clear();to.addAll(copy);
        if(to.isEmpty()&&from.isEmpty())enabled=false;
    }
    /** Define os dois grupos de uma vez, como na configuração automática. */
    void assign(Collection<String> earn,Collection<String> spend){
        Set<String> plus=new LinkedHashSet<>(earn),minus=new LinkedHashSet<>(spend);
        if(!Collections.disjoint(plus,minus))throw new IllegalArgumentException("App nos dois grupos");
        earning.clear();earning.addAll(plus);selected.clear();selected.addAll(minus);
        if(earning.isEmpty()&&selected.isEmpty())enabled=false;
    }
    boolean watches(String id){return enabled&&(earning.contains(id)||selected.contains(id));}
    boolean block(String id){return enabled&&selected.contains(id)&&left()==0;}
    void apply(String id,long ms){
        if(!enabled||id==null||id.isEmpty()||ms<=0)return;
        if(earning.contains(id)){
            reading.merge(id,ms,Long::sum);
            progress+=ms*rate();
            long extra=progress/(MIN*100)*MIN;
            bonus+=extra;appBonus+=extra;progress%=MIN*100;
        }else if(selected.contains(id)){
            long spent=Math.min(ms,left());
            if(spent>0)usage.merge(id,spent,Long::sum);
        }
    }
    boolean credit(String id,int minutes) {
        if(minutes<1||minutes>100000||id==null||id.length()>300||id.isEmpty()||!credited.add(id))return false;
        bonus+=minutes*MIN;return true;
    }
}
