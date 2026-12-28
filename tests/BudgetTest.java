package br.com.capi.tempo;
import java.util.*;
public class BudgetTest {
    static final long M=60_000;
    static int tests;
    static void ok(boolean v,String name){if(!v)throw new AssertionError(name);System.out.println("OK "+(++tests)+" "+name);}
    static Set<String> group(String...names){return new HashSet<>(Arrays.asList(names));}
    public static void main(String[] args){
        Budget b=new Budget();b.start=b.day=100;
        b.choose(true,group("Kindle","PDF"));b.choose(false,group("Social","Game"));
        ok(b.left()==15*M,"saldo inicial");
        b.apply("Kindle",M);b.apply("Game",M);
        ok(b.bonus==0&&b.used()==0,"pausado");
        b.enabled=true;
        b.apply("Kindle",10*M);
        ok(b.left()==35*M&&b.bonus==20*M&&b.learned()==10*M,"10 min no Kindle rendem 20 min e totalizam 35 min");
        b.apply("Social",10*M);b.apply("Game",5*M);
        ok(b.left()==20*M&&b.usage.get("Social")==10*M&&b.usage.get("Game")==5*M,"saldo compartilhado e tempos individuais");
        b.apply("outro",50*M);
        ok(b.left()==20*M&&b.learned()==10*M,"neutro");
        b.apply("Game",21*M);
        ok(b.left()==0&&b.used()==35*M&&b.block("Social")&&b.block("Game")&&!b.block("Kindle")&&!b.block("outro"),"pausa só nos apps de gasto");
        b.apply("PDF",14999);b.apply("Kindle",15000);
        ok(b.left()==0&&b.untilPoint()==1,"segmentos fracionários compartilhados");
        b.apply("PDF",1);
        ok(b.left()==M&&!b.block("Social"),"30 segundos liberam um minuto no nível 1");
        try{b.choose(false,group("PDF"));throw new AssertionError("duplo");}catch(IllegalArgumentException expected){}
        ok(b.selected.contains("Social")&&!b.selected.contains("PDF"),"grupos exclusivos");
        b.choose(false,group("Game"));
        ok(b.used()==35*M&&b.left()==M,"editar apps não reembolsa consumo");
        ok(b.credit("training",5)&&b.left()==6*M&&!b.credit("training",5),"exercício sem repetição");
        b.apply("PDF",15000);b.mode=4;
        b.apply("PDF",30000);
        ok(b.left()==7*M&&b.progress==0,"troca manual preserva saldo e frações");
        b.mode=0;b.rollover(101);
        ok(b.left()==15*M&&b.progress==0&&b.learned()==0&&b.credited.isEmpty()&&b.selected.size()==1,"meia-noite");
        for(int i=0;i<5;i++){
            b.rollover(100+7*i);b.apply("Kindle",10*M);
            ok(b.bonus==new int[]{20,15,12,10,10}[i]*M,"plano semana "+(i+1));
        }
        b.mode=2;b.rollover(200);b.apply("PDF",10*M);
        ok(b.left()==30*M,"nível manual fixo");
        b.setBase(0);b.apply("Social",M);b.apply("Game",30*M);
        ok(b.left()==0&&b.used()==15*M,"saldo inicial zero");
        b.rollover(201);b.setBase(60*M);b.apply("Game",40*M);b.setBase(15*M);b.apply("PDF",10*M);
        ok(b.left()==15*M,"diminuir limite não cria dívida");
        b.choose(true,group());b.choose(false,group());ok(!b.enabled,"sem seleção encerra o controle");
        ok(!b.credit("",5)&&!b.credit("x",-5),"rejeitar bônus inválidos");
    }
}
