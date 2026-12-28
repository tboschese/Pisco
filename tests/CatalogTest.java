package br.com.capi.tempo;
import java.util.*;

/** Sugestões automáticas de grupo e atribuição dos dois grupos de uma vez. */
public class CatalogTest {
    static void ok(boolean v,String name){if(!v)throw new AssertionError(name);}
    public static void main(String[] args){
        int none=-1;
        ok(Catalog.kind("com.amazon.kindle",none)==Catalog.EARN,"leitor conhecido rende");
        ok(Catalog.kind("com.amazon.kindle",Catalog.SOCIAL)==Catalog.EARN,"leitor vence a categoria");
        ok(Catalog.kind("com.instagram.android",none)==Catalog.SPEND,"rede social conhecida gasta");
        ok(Catalog.kind("com.google.android.youtube",none)==Catalog.SPEND,"vídeo conhecido gasta");
        ok(Catalog.kind("com.exemplo.jogo",Catalog.GAME)==Catalog.SPEND,"jogo pela categoria");
        // A loja marca navegador, e-mail e mensagens como social, e players e editores como vídeo.
        ok(Catalog.kind("com.sec.android.app.sbrowser",Catalog.SOCIAL)==Catalog.NEUTRAL,"navegador com categoria social fica livre");
        ok(Catalog.kind("com.google.android.gm",Catalog.SOCIAL)==Catalog.NEUTRAL,"e-mail com categoria social fica livre");
        ok(Catalog.kind("com.exemplo.editor",Catalog.VIDEO)==Catalog.NEUTRAL,"categoria de vídeo não basta");
        ok(Catalog.why("com.sec.android.app.sbrowser",Catalog.SOCIAL).isEmpty(),"navegador sem motivo de rede social");
        ok(Catalog.kind("com.globo.globotv",Catalog.SOCIAL)==Catalog.SPEND&&Catalog.why("com.globo.globotv",Catalog.SOCIAL).equals("Streaming"),"streaming conhecido mantém o motivo próprio");
        ok(Catalog.kind("com.whatsapp",Catalog.SOCIAL)==Catalog.NEUTRAL,"mensagens ficam livres");
        ok(Catalog.kind("com.google.android.apps.photos",Catalog.VIDEO)==Catalog.NEUTRAL,"fotos ficam livres");
        ok(Catalog.kind("com.google.android.apps.maps",none)==Catalog.NEUTRAL,"app comum é neutro");
        ok(Catalog.kind("com.exemplo.banco",7)==Catalog.NEUTRAL,"produtividade é neutra");
        ok(Catalog.kind(null,none)==Catalog.NEUTRAL&&Catalog.kind("",Catalog.GAME)==Catalog.NEUTRAL,"identificador vazio");
        ok(Catalog.why("com.amazon.kindle",none).equals("Livros digitais"),"motivo do leitor");
        ok(Catalog.why("com.zhiliaoapp.musically",none).equals("Vídeos curtos"),"motivo conhecido");
        ok(Catalog.why("com.exemplo.jogo",Catalog.GAME).equals("Jogo"),"motivo pela categoria");
        ok(Catalog.why("com.whatsapp",Catalog.SOCIAL).isEmpty(),"neutro sem motivo");
        // Nenhum pacote pode ser sugerido para os dois grupos.
        for(String id:Readers.picks.keySet())ok(Catalog.kind(id,Catalog.GAME)==Catalog.EARN,"exclusivo "+id);

        Budget b=new Budget();
        b.assign(Arrays.asList("Kindle","PDF"),Arrays.asList("Social"));
        ok(b.earning.size()==2&&b.selected.contains("Social")&&!b.enabled,"atribuição não ativa o controle");
        try{b.assign(Arrays.asList("Kindle"),Arrays.asList("Kindle"));throw new AssertionError("duplo");}catch(IllegalArgumentException expected){}
        ok(b.earning.size()==2&&b.selected.size()==1,"conflito preserva a seleção anterior");
        b.enabled=true;b.apply("Kindle",Budget.PACK);b.apply("Social",Budget.MIN);
        b.assign(Arrays.asList("PDF"),Arrays.asList("Social","Game"));
        ok(b.enabled&&b.bonus==20*Budget.MIN&&b.used()==Budget.MIN,"reatribuir preserva saldo e consumo");
        b.assign(Collections.<String>emptyList(),Collections.<String>emptyList());
        ok(!b.enabled,"sem apps encerra o controle");
        System.out.println("Sugestões automáticas, apps livres e atribuição dos grupos OK");
    }
}
