package br.com.capi.tempo;
import java.util.*;

/** Values in ms. progress is the reading time inside the open pack. 1 point = one extra minute. */
final class Budget {
    static final long MIN=60000L;
    /** Leitura que fecha um pacote. O saldo do pacote entra inteiro, de uma vez. */
    static final long PACK=10*MIN;
    final Map<String,Long> usage=new HashMap<>(), reading=new HashMap<>();
    /** Tempo de hoje em app que rende sem pontuar: parado, fora do livro ou dividindo a tela. */
    final Map<String,Long> waiting=new HashMap<>();
    /** Leitores em que a tela de leitura já apareceu hoje. Não é salvo. */
    final Set<String> strict=new HashSet<>();
    static final int COUNTING=0,IDLE=1,MENU=2,SHARED=3,SILENT=4;
    final Set<String> selected=new LinkedHashSet<>(), earning=new LinkedHashSet<>(), credited=new HashSet<>();
    long day, base=15*MIN, bonus, appBonus, progress, start, excess;
    boolean enabled;
    final Journal journal=new Journal();
    int mode=0; // Automatic when 0, fixed otherwise.
    static final int[] RATIOS={200,150,120,100};

    static long sum(Map<String,Long> amounts){
        long n=0;for(long x:amounts.values())n+=x;return n;
    }
    long used(){return sum(usage);}
    long left(){return Math.max(0,base+bonus+excess-used());}
    long learned(){return sum(reading);}
    int week(){return start<=0?1:Math.max(1,(int)((day-start)/7)+1);}
    int level(){return mode>=1&&mode<=RATIOS.length?mode:Math.min(RATIOS.length,week());}
    int rate(){return RATIOS[level()-1];}
    /** Saldo liberado por pacote fechado, no nível atual. */
    long reward(){return PACK*rate()/100;}
    long untilPack(){return PACK-progress;}
    boolean rollover(long today){
        if(day==today)return false;
        journal.close(day,learned(),used(),bonus/MIN);
        day=today;usage.clear();reading.clear();waiting.clear();strict.clear();credited.clear();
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
            // O pacote em andamento soma entre apps e sessões do dia. Vale o nível do momento em que fecha.
            progress+=ms;
            long extra=progress/PACK*reward();
            bonus+=extra;appBonus+=extra;progress%=PACK;
        }else if(selected.contains(id)){
            long spent=Math.min(ms,left());
            if(spent>0)usage.merge(id,spent,Long::sum);
        }
    }
    void skip(String id,long ms){
        if(enabled&&id!=null&&ms>0&&earning.contains(id))waiting.merge(id,ms,Long::sum);
    }
    /**
     * Leitor conhecido só pontua na tela de leitura, e a regra só vale depois de essa tela aparecer no dia.
     * Assim um nome de tela que mudou numa atualização do leitor não zera o ganho.
     */
    boolean reading(String id,String cls){
        if(!Readers.known(id))return true;
        if(Readers.page(id,cls)){strict.add(id);return true;}
        return !strict.contains(id);
    }
    /** Por que o app que rende, aberto agora, não está pontuando. COUNTING quando está. */
    int hold(String id,String cls,String beside,long now,Attention a){
        if(beside!=null&&!beside.isEmpty())return SHARED;
        if(!reading(id,cls))return MENU;
        if(a==null||(Readers.audio(id)&&a.sound())||a.counted(now-1,now)>0)return COUNTING;
        return Readers.audio(id)?SILENT:IDLE;
    }
    boolean credit(String id,int minutes) {
        if(minutes<1||minutes>100000||id==null||id.length()>300||id.isEmpty()||!credited.add(id))return false;
        bonus+=minutes*MIN;return true;
    }
}
