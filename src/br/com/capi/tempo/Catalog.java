package br.com.capi.tempo;
import java.util.*;

/**
 * Sugere o grupo de um app pelo pacote conhecido. Só jogos entram pela categoria. A pessoa sempre confirma.
 * As categorias social e de vídeo do Android não servem de sinal: a loja marca navegador, e-mail e
 * mensagens como social, e players e editores como vídeo.
 */
final class Catalog {
    static final int EARN=1,NEUTRAL=0,SPEND=-1;
    /** Valores de ApplicationInfo.category. Só GAME decide uma sugestão. */
    static final int GAME=0,VIDEO=2,SOCIAL=4;
    private static final Map<String,String> SPENDERS=new HashMap<>();
    // Conversa, chamadas, fotos e música ficam livres mesmo que um dia entrem em outra lista.
    private static final Set<String> FREE=new HashSet<>(Arrays.asList(
        "com.whatsapp","com.whatsapp.w4b","org.telegram.messenger","org.thoughtcrime.securesms","com.facebook.orca",
        "com.google.android.apps.messaging","com.samsung.android.messaging","com.google.android.apps.tachyon",
        "us.zoom.videomeetings","com.microsoft.teams","com.linkedin.android","com.google.android.apps.photos",
        "com.sec.android.gallery3d","com.samsung.android.video","com.google.android.apps.youtube.music","com.spotify.music"));
    private static void put(String type,String...ids){for(String id:ids)SPENDERS.put(id,type);}
    static{
        put("Rede social","com.instagram.android","com.instagram.lite","com.instagram.barcelona","com.facebook.katana",
            "com.facebook.lite","com.twitter.android","com.snapchat.android","com.reddit.frontpage","com.pinterest",
            "com.tumblr","xyz.blueskyweb.app","com.bereal.ft","com.discord","org.joinmastodon.android","com.vkontakte.android",
            "com.ninegag.android.app");
        put("Vídeos curtos","com.zhiliaoapp.musically","com.zhiliaoapp.musically.go","com.ss.android.ugc.trill","com.kwai.video");
        put("Vídeos","com.google.android.youtube","tv.twitch.android.app");
        put("Streaming","com.netflix.mediaclient","com.amazon.avod.thirdpartyclient","com.disney.disneyplus",
            "com.globo.globotv","com.wbd.stream","com.hbo.hbonow","com.crunchyroll.crunchyroid","tv.pluto.android");
        put("Encontros","com.tinder","com.bumble.app");
    }
    static int kind(String id,int category){
        if(id==null||id.isEmpty())return NEUTRAL;
        if(Readers.picks.containsKey(id))return EARN;
        if(FREE.contains(id))return NEUTRAL;
        if(SPENDERS.containsKey(id))return SPEND;
        return category==GAME?SPEND:NEUTRAL;
    }
    /** Motivo curto da sugestão, mostrado ao lado do nome do app. */
    static String why(String id,int category){
        switch(kind(id,category)){
            case EARN:return Readers.type(id);
            case SPEND:
                String known=SPENDERS.get(id);
                return known!=null?known:"Jogo";
            default:return "";
        }
    }
}
