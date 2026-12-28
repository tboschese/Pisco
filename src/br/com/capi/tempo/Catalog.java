package br.com.capi.tempo;
import java.util.*;

/** Sugere o grupo de um app pelo pacote conhecido ou pela categoria que ele declara. A pessoa sempre confirma. */
final class Catalog {
    static final int EARN=1,NEUTRAL=0,SPEND=-1;
    /** Valores de ApplicationInfo.category usados aqui. */
    static final int GAME=0,VIDEO=2,SOCIAL=4;
    private static final Map<String,String> SPENDERS=new HashMap<>();
    // Conversa, chamadas, fotos e música ficam livres mesmo quando declaram categoria social ou de vídeo.
    private static final Set<String> FREE=new HashSet<>(Arrays.asList(
        "com.whatsapp","com.whatsapp.w4b","org.telegram.messenger","org.thoughtcrime.securesms","com.facebook.orca",
        "com.google.android.apps.messaging","com.samsung.android.messaging","com.google.android.apps.tachyon",
        "us.zoom.videomeetings","com.microsoft.teams","com.linkedin.android","com.google.android.apps.photos",
        "com.sec.android.gallery3d","com.samsung.android.video","com.google.android.apps.youtube.music","com.spotify.music"));
    private static void put(String type,String...ids){for(String id:ids)SPENDERS.put(id,type);}
    static{
        put("Rede social","com.instagram.android","com.instagram.lite","com.instagram.barcelona","com.facebook.katana",
            "com.facebook.lite","com.twitter.android","com.snapchat.android","com.reddit.frontpage","com.pinterest",
            "com.tumblr","xyz.blueskyweb.app","com.bereal.ft","com.discord");
        put("Vídeos curtos","com.zhiliaoapp.musically","com.zhiliaoapp.musically.go","com.ss.android.ugc.trill","com.kwai.video");
        put("Vídeos","com.google.android.youtube","tv.twitch.android.app");
        put("Streaming","com.netflix.mediaclient","com.amazon.avod.thirdpartyclient","com.disney.disneyplus",
            "com.globo.globotv","com.wbd.stream","com.hbo.hbonow");
        put("Encontros","com.tinder","com.bumble.app");
    }
    static int kind(String id,int category){
        if(id==null||id.isEmpty())return NEUTRAL;
        if(Readers.picks.containsKey(id))return EARN;
        if(FREE.contains(id))return NEUTRAL;
        if(SPENDERS.containsKey(id))return SPEND;
        return category==GAME||category==SOCIAL||category==VIDEO?SPEND:NEUTRAL;
    }
    /** Motivo curto da sugestão, mostrado ao lado do nome do app. */
    static String why(String id,int category){
        switch(kind(id,category)){
            case EARN:return Readers.type(id);
            case SPEND:
                String known=SPENDERS.get(id);
                return known!=null?known:category==GAME?"Jogo":category==SOCIAL?"Rede social":"Vídeo";
            default:return "";
        }
    }
}
