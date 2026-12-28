package br.com.capi.tempo;

/**
 * Sinal de presença: guarda só o instante do último toque na tela, sem posição e sem saber em que app.
 * Um toque vale GRACE de leitura. Enquanto nenhum toque de outro app foi visto, o sinal não é confiável e tudo conta.
 */
final class Attention {
    static final long GRACE=120000L;
    private volatile long last;
    private volatile boolean seen,sound;
    void reset(){last=0;seen=sound=false;}
    /** Há áudio tocando no aparelho. O Android não diz de qual app. */
    void sound(boolean on){sound=on;}
    boolean sound(){return sound;}
    /** foreign marca o toque visto sobre a janela de outro app, a prova de que o aparelho entrega o sinal. */
    void touch(long at,boolean foreign){last=at;if(foreign)seen=true;}
    /** Desbloquear também é presença, mas não prova que o sinal funciona. */
    void wake(long at){last=at;}
    /** Parte de [begin,end] que conta para o ganho. */
    long counted(long begin,long end){
        if(end<=begin)return 0;
        if(!seen)return end-begin;
        return Math.max(0,Math.min(end,last+GRACE)-begin);
    }
}
