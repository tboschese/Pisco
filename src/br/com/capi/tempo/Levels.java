package br.com.capi.tempo;

/**
 * Níveis do Pisco em Java puro. Sobem com a leitura acumulada, em pacotes de 10 min, e liberam cards e cores.
 * Não mudam a recompensa, que segue as fases do plano em Budget.
 */
final class Levels {
    static final String[] NAMES={"Piscadela","Olho aberto","Olho vivo","Curioso","Leitor de bolso","Devorador de capítulos",
        "Coruja","Rato de biblioteca","Maratonista","Sábio","Lenda","Olhar de mestre"};
    /** Pacotes de leitura acumulados para chegar a cada nível. O nível 1 já vem no começo. */
    static final int[] PACKS={0,1,3,6,10,15,21,28,36,45,55,66};
    /** Cores do Pisco, com o nível que libera cada uma. */
    static final int[] COLORS={0xffd3ff32,0xff8fdcff,0xffffb37a,0xffd0a8ff,0xffff9ec0,0xffffd24a};
    /**
     * Par de cada cor: a principal aparece na tela inicial e quando o app aberto rende saldo, e esta quando ele gasta.
     * São todas quentes, para o gasto ser reconhecido em qualquer dupla.
     */
    static final int[] SPENDING={0xffff8f70,0xffffb84d,0xffff6f86,0xffff8a8a,0xffff9d4d,0xffff6b6b};
    static final String[] COLOR_NAMES={"Lima","Céu","Pêssego","Lilás","Rosa","Ouro"};
    static final int[] COLOR_LEVELS={1,3,5,7,9,12};
    /** Raridade do card de cada faixa de três níveis. */
    static final String[] RARITIES={"Comum","Raro","Épico","Lendário"};
    static int rarity(int level){return Math.max(0,Math.min(RARITIES.length-1,(level-1)/3));}
    static int level(long read){
        long packs=Math.max(0,read)/Budget.PACK;int n=1;
        while(n<PACKS.length&&packs>=PACKS[n])n++;
        return n;
    }
    /** Leitura que falta para o próximo nível. Zero no último. */
    static long missing(long read){
        int n=level(read);
        return n>=PACKS.length?0:PACKS[n]*Budget.PACK-Math.max(0,read);
    }
    /** Caminho percorrido dentro do nível atual, de 0 a 1000. */
    static int progress(long read){
        int n=level(read);if(n>=PACKS.length)return 1000;
        long from=PACKS[n-1]*Budget.PACK,to=PACKS[n]*Budget.PACK;
        return (int)(1000*(Math.max(0,read)-from)/(to-from));
    }
    static boolean unlocked(int color,int level){return color>=0&&color<COLORS.length&&level>=COLOR_LEVELS[color];}
    /** Cor em uso. Uma escolha ainda bloqueada ou inválida volta para a lima. */
    static int tint(int color,int level){return unlocked(color,level)?COLORS[color]:COLORS[0];}
    static int spending(int color,int level){return unlocked(color,level)?SPENDING[color]:SPENDING[0];}
    /** Nome do recurso do card de um nível, de 1 a 12. */
    static String card(int level){return "card_"+(level<10?"0":"")+level;}
}
