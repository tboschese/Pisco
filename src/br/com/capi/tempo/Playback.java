package br.com.capi.tempo;

import java.util.*;

/**
 * Reprodução em segundo plano dos apps de escuta. O Android não diz qual app está tocando, mas registra nos dados
 * de uso quando um app põe e tira um serviço do primeiro plano, e é assim que um tocador segue vivo fora da tela.
 * Só os apps de Readers.audio entram, e nada disso é salvo.
 */
final class Playback {
    /** Códigos de UsageEvents.Event a partir do Android 10. CONTINUING repete o início na virada do dia. */
    static final int START=19,STOP=20,CONTINUING=21;
    /** Serviços abertos por app. A ordem é a do último início. */
    private final Map<String,Set<String>> open=new LinkedHashMap<>();
    void reset(){open.clear();}
    /** Repetir um trecho já visto, na mesma ordem, chega ao mesmo estado. Por isso as consultas podem se sobrepor. */
    void consume(int type,String app,String cls){
        if(type==UsageTracker.SHUTDOWN||type==UsageTracker.STARTUP){open.clear();return;}
        if(type!=START&&type!=STOP&&type!=CONTINUING)return;
        if(app==null||!Readers.audio(app))return;
        String key=cls==null?"":cls;
        if(type==STOP){
            Set<String> services=open.get(app);
            if(services!=null&&services.remove(key)&&services.isEmpty())open.remove(app);
            return;
        }
        // Quem começa vai para o fim da fila.
        Set<String> services=open.remove(app);
        if(services==null)services=new HashSet<>();
        services.add(key);open.put(app,services);
    }
    /** App de escuta com reprodução em segundo plano, o que começou por último. Vazio sem nenhum. */
    String app(){
        String last="";
        for(String id:open.keySet())last=id;
        return last;
    }
}
