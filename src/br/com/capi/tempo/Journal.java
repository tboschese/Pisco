package br.com.capi.tempo;
import java.util.*;

/** Histórico diário em Java puro: meta, sequência, totais e conquistas. Recebe as datas como argumento. */
final class Journal {
    /** Meta diária de uso em apps que rendem pontos. */
    static final long GOAL=10*60000L;
    static final int KEEP=35;
    static final String[] LEVELS={"Piscadela","Olho aberto","Olho vivo","Olhar de mestre"};
    /** Símbolo, nome e como ganhar. A ordem é a de badges(). */
    static final String[][] BADGES={
        {"1","Primeiro pacote","Feche 10 min de leitura"},
        {"✓","Meta do dia","Some 10 min em um dia"},
        {"3","Três seguidos","Bata a meta 3 dias seguidos"},
        {"7","Semana cheia","Bata a meta 7 dias seguidos"},
        {"1h","Uma hora","Some 1 hora no total"},
        {"5h","Cinco horas","Some 5 horas no total"},
        {"N5","Leitor de bolso","Chegue ao nível 5"},
        {"N12","Olhar de mestre","Chegue ao nível 12"}};
    static final class Day {
        final long read,spent,points;
        Day(long r,long s,long p){read=r;spent=s;points=p;}
    }
    final TreeMap<Long,Day> days=new TreeMap<>();
    long totalRead,totalPoints;
    int goalDays,best;
    /** Sequência em curso e o dia em que ela terminou. Não depende dos dias guardados, que são podados. */
    int runLen;
    long runEnd;

    /** Arquiva um dia encerrado. Chamado na virada, antes de zerar o saldo. Dia sem uso não entra. */
    void close(long day,long read,long spent,long points){
        if(day<=0||days.containsKey(day)||(read<=0&&spent<=0&&points<=0))return;
        days.put(day,new Day(Math.max(0,read),Math.max(0,spent),Math.max(0,points)));
        totalRead+=Math.max(0,read);totalPoints+=Math.max(0,points);
        if(read>=GOAL){
            goalDays++;runLen=runEnd==day-1?runLen+1:1;runEnd=day;best=Math.max(best,runLen);
        }
        while(days.size()>KEEP)days.pollFirstEntry();
    }
    /** Dias seguidos com a meta. Hoje soma quando a meta já foi batida. Antes disso, a sequência até ontem continua valendo. */
    int streak(long today,long readToday){
        int before=runEnd==today-1?runLen:0;
        return readToday>=GOAL?before+1:before;
    }
    int best(long today,long readToday){return Math.max(best,streak(today,readToday));}
    int goalDays(long readToday){return goalDays+(readToday>=GOAL?1:0);}
    long totalRead(long readToday){return totalRead+Math.max(0,readToday);}
    long totalPoints(long pointsToday){return totalPoints+Math.max(0,pointsToday);}
    /** Tempo em apps que rendem nos últimos 7 dias, do mais antigo até hoje. */
    long[] week(long today,long readToday){
        long[] out=new long[7];
        for(int i=0;i<6;i++){Day d=days.get(today-6+i);out[i]=d==null?0:d.read;}
        out[6]=Math.max(0,readToday);return out;
    }
    /** Tempo em apps que gastam saldo nos últimos 7 dias, do mais antigo até hoje. */
    long[] weekSpent(long today,long spentToday){
        long[] out=new long[7];
        for(int i=0;i<6;i++){Day d=days.get(today-6+i);out[i]=d==null?0:d.spent;}
        out[6]=Math.max(0,spentToday);return out;
    }
    /** level é o nível do Pisco, de Levels, e não a fase do plano de recompensa. */
    boolean[] badges(long today,long readToday,long pointsToday,int level){
        int top=best(today,readToday);long read=totalRead(readToday);
        return new boolean[]{totalPoints(pointsToday)>=1,goalDays(readToday)>=1,top>=3,top>=7,
            read>=6*GOAL,read>=30*GOAL,level>=5,level>=12};
    }
    String save(){
        StringBuilder s=new StringBuilder("v1|"+totalRead+"|"+totalPoints+"|"+goalDays+"|"+best+"|"+runLen+"|"+runEnd+"|");
        for(Map.Entry<Long,Day> e:days.entrySet()){
            Day d=e.getValue();s.append(e.getKey()).append(',').append(d.read).append(',').append(d.spent).append(',').append(d.points).append(';');
        }
        return s.toString();
    }
    /** Texto malformado deixa o histórico vazio em vez de derrubar o app. */
    void load(String text){
        days.clear();totalRead=totalPoints=runEnd=0;goalDays=best=runLen=0;
        if(text==null||!text.startsWith("v1|"))return;
        try{
            String[] part=text.split("\\|",-1);
            long read=Long.parseLong(part[1]),points=Long.parseLong(part[2]);
            int goals=Integer.parseInt(part[3]),top=Integer.parseInt(part[4]),run=Integer.parseInt(part[5]);
            long end=Long.parseLong(part[6]);
            TreeMap<Long,Day> loaded=new TreeMap<>();
            for(String row:part[7].split(";")){
                if(row.isEmpty())continue;
                String[] f=row.split(",");
                loaded.put(Long.parseLong(f[0]),new Day(Long.parseLong(f[1]),Long.parseLong(f[2]),Long.parseLong(f[3])));
            }
            if(read<0||points<0||goals<0||top<0||run<0||run>top)return;
            days.putAll(loaded);totalRead=read;totalPoints=points;goalDays=goals;best=top;runLen=run;runEnd=end;
        }catch(RuntimeException malformed){days.clear();}
    }
}
