package br.com.capi.tempo;
import java.util.*;

/** Meta diária, sequência, totais, conquistas e persistência do histórico. */
public class JournalTest {
    static final long M=60_000;
    static void ok(boolean v,String name){if(!v)throw new AssertionError(name);}
    public static void main(String[] args){
        Journal j=new Journal();
        ok(j.streak(100,0)==0&&j.best(100,0)==0,"começo sem sequência");
        ok(j.streak(100,10*M)==1,"meta batida hoje conta");
        ok(j.streak(100,10*M-1)==0,"um milissegundo a menos não conta");
        j.close(100,10*M,3*M,30);
        ok(j.streak(101,0)==1,"sequência de ontem vale até a meia-noite");
        ok(j.streak(101,12*M)==2,"hoje soma");
        j.close(101,12*M,0,36);j.close(101,99*M,0,99);
        ok(j.totalRead==22*M&&j.totalPoints==66&&j.goalDays==2&&j.best==2,"fechar o mesmo dia duas vezes não duplica");
        j.close(102,4*M,20*M,12);
        ok(j.streak(103,0)==0,"dia abaixo da meta quebra a sequência");
        ok(j.best(103,0)==2,"melhor sequência fica");
        j.close(103,0,0,0);
        ok(!j.days.containsKey(103L),"dia sem uso não entra no histórico");
        j.close(104,10*M,0,30);
        ok(j.streak(105,10*M)==2&&j.streak(106,10*M)==1,"lacuna de um dia reinicia");
        long[] week=j.week(105,7*M);
        ok(week.length==7&&week[6]==7*M&&week[5]==10*M&&week[4]==0&&week[3]==4*M&&week[2]==12*M&&week[1]==10*M&&week[0]==0,"últimos sete dias");
        long[] gone=j.weekSpent(105,2*M);
        ok(gone.length==7&&gone[6]==2*M&&gone[1]==3*M&&gone[5]==0&&gone[0]==0,"distração dos últimos sete dias");
        boolean[] b=j.badges(105,0,0,1);
        ok(b[0]&&b[1]&&!b[2]&&!b[3]&&!b[4]&&!b[5]&&!b[6]&&!b[7],"conquistas iniciais");
        ok(j.badges(105,24*M,0,2)[4]&&!j.badges(105,0,0,4)[6]&&j.badges(105,0,0,5)[6]&&!j.badges(105,0,0,11)[7]&&j.badges(105,0,0,12)[7],"hora total e níveis do Pisco");
        ok(Journal.BADGES.length==b.length&&Journal.LEVELS.length==Budget.RATIOS.length,"tabelas alinhadas");

        Journal copy=new Journal();copy.load(j.save());
        ok(copy.save().equals(j.save())&&copy.best==2&&copy.days.size()==4&&copy.streak(105,10*M)==2,"salvar e carregar");
        for(String bad:new String[]{null,"","lixo","v1|1|2","v1|a|b|c|d|","v1|1|1|1|1|1|5|5,x,1,1;","v1|-1|0|0|0|0|0|","v1|1|1|1|1|9|5|"}){
            Journal broken=new Journal();broken.load(bad);
            ok(broken.days.isEmpty()&&broken.totalRead==0&&broken.best==0,"texto malformado: "+bad);
        }
        Journal run=new Journal();
        for(int d=1;d<=60;d++)run.close(d,10*M,0,30);
        ok(run.days.size()==Journal.KEEP&&run.best==60&&run.goalDays==60&&run.totalRead==600*M,"poda mantém os totais");
        ok(run.badges(61,0,0,4)[3]&&run.badges(61,0,0,4)[5],"sete seguidos e cinco horas");

        // A virada do dia arquiva antes de zerar, e o saldo do dia novo não muda.
        Budget budget=new Budget();budget.enabled=true;budget.earning.add("Kindle");budget.selected.add("Social");
        budget.rollover(200);budget.apply("Kindle",10*M);budget.apply("Social",5*M);
        ok(budget.journal.days.isEmpty()&&budget.journal.streak(budget.day,budget.learned())==1,"dia em curso fica fora do arquivo");
        budget.rollover(201);
        Journal.Day closed=budget.journal.days.get(200L);
        ok(closed!=null&&closed.read==10*M&&closed.spent==5*M&&closed.points==20,"virada arquiva o dia");
        ok(budget.left()==15*M&&budget.learned()==0&&budget.journal.streak(201,0)==1,"virada preserva a regra do saldo");
        System.out.println("Meta, sequência, conquistas e histórico OK");
    }
}
