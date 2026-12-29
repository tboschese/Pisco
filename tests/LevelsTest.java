package br.com.capi.tempo;
public class LevelsTest {
    static final long P=Budget.PACK;
    static void ok(boolean v,String name){if(!v)throw new AssertionError(name);}
    public static void main(String[] args){
        ok(Levels.NAMES.length==12&&Levels.PACKS.length==12,"doze níveis");
        ok(Levels.COLORS.length==Levels.COLOR_NAMES.length&&Levels.COLORS.length==Levels.COLOR_LEVELS.length,"cores alinhadas");
        for(int i=1;i<Levels.PACKS.length;i++)ok(Levels.PACKS[i]>Levels.PACKS[i-1],"níveis crescentes");
        ok(Levels.level(0)==1&&Levels.level(-5)==1&&Levels.level(P-1)==1&&Levels.level(P)==2,"primeiro pacote sobe para o nível 2");
        ok(Levels.level(3*P-1)==2&&Levels.level(3*P)==3&&Levels.level(66*P)==12&&Levels.level(9000*P)==12,"faixas e teto");
        ok(Levels.missing(0)==P&&Levels.missing(P+60000)==2*P-60000&&Levels.missing(66*P)==0,"quanto falta");
        ok(Levels.progress(0)==0&&Levels.progress(2*P)==500&&Levels.progress(66*P)==1000,"caminho dentro do nível");
        ok(Levels.unlocked(0,1)&&!Levels.unlocked(1,2)&&Levels.unlocked(1,3)&&!Levels.unlocked(5,11)&&Levels.unlocked(5,12)&&!Levels.unlocked(9,12)&&!Levels.unlocked(-1,12),"cores por nível");
        ok(Levels.SPENDING.length==Levels.COLORS.length&&Levels.spending(1,2)==Levels.SPENDING[0]&&Levels.spending(1,3)==Levels.SPENDING[1],"dupla de cores segue o nível");
        for(int i=0;i<Levels.COLORS.length;i++)for(int j=0;j<Levels.COLORS.length;j++)ok(Levels.SPENDING[i]!=Levels.COLORS[j],"cor de gasto nunca repete uma de ganho");
        ok(Levels.tint(1,2)==Levels.COLORS[0]&&Levels.tint(1,3)==Levels.COLORS[1]&&Levels.tint(42,12)==Levels.COLORS[0],"cor bloqueada volta para a lima");
        ok(Levels.rarity(1)==0&&Levels.rarity(3)==0&&Levels.rarity(4)==1&&Levels.rarity(9)==2&&Levels.rarity(10)==3&&Levels.rarity(12)==3&&Levels.rarity(0)==0&&Levels.rarity(40)==3,"raridade por faixa de três níveis");
        ok(Levels.card(1).equals("card_01")&&Levels.card(12).equals("card_12"),"nomes dos cards");
        // Os níveis não mexem na recompensa do plano.
        Budget b=new Budget();b.enabled=true;b.earning.add("Kindle");b.day=b.start=1;
        b.apply("Kindle",70*P);
        ok(Levels.level(b.learned())==12&&b.level()==1&&b.reward()==20*Budget.MIN,"nível do Pisco não altera a fase do plano");
        System.out.println("Níveis do Pisco, cores e cards OK");
    }
}
