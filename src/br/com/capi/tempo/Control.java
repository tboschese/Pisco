package br.com.capi.tempo;

import android.content.*;
import android.content.pm.*;
import android.os.SystemClock;
import android.provider.Telephony;
import android.telecom.TelecomManager;
import java.util.*;
import java.time.*;
import org.json.*;

final class Control {
    private static Control singleton;
    static synchronized Control get(Context c){
        if(singleton==null)singleton=new Control(c.getApplicationContext());
        return singleton;
    }
    final SharedPreferences prefs;
    final Budget b=new Budget();
    /** Toques vistos pelo serviço. Só o instante fica na memória, e nada disso é salvo. */
    final Attention attention=new Attention();
    /** Motivo de o app que rende, aberto agora, não pontuar. Budget.COUNTING quando pontua ou não há app que rende na tela. */
    volatile int hold;
    /** App de escuta que está rendendo fora da tela agora. Vazio quando não há. */
    volatile String heard="";
    /** Cor escolhida para o Pisco, o nível já visto na coleção e a dupla em uso, já validada pelo nível: tint no ganho e spendTint no gasto. */
    volatile int skin,seenLevel,tint=Levels.COLORS[0],spendTint=Levels.SPENDING[0];
    private final Context ctx;
    private volatile Map<String,String> labels=Collections.emptyMap(),reasons=Collections.emptyMap();
    private volatile Map<String,Integer> kinds=Collections.emptyMap();
    private long saved,changed;
    private String observed="";
    /** wanted guarda a intenção da pessoa. Só uma pausa explícita desliga. */
    volatile boolean connected,pet,voice,wanted,onboarded,toured;
    /** Nome do perfil, guardado só no aparelho. */
    volatile String profileName="";
    private Control(Context context){
        ctx=context;prefs=ctx.getSharedPreferences("control",0);
        boolean migrated=prefs.contains("exchangeBase");
        b.day=prefs.getLong("day",0);
        b.base=prefs.getLong("exchangeBase",15*Budget.MIN);
        b.bonus=prefs.getLong("bonus",0);b.appBonus=prefs.getLong("appBonus",0);
        b.excess=prefs.getLong("excess",0);
        b.start=prefs.getLong("planStart",0);
        b.mode=prefs.getInt("levelMode",0);
        // Antes o progresso era a fração de um ponto, em centésimos de ms multiplicados pela taxa.
        b.progress=Math.max(0,Math.min(Budget.PACK-1,prefs.contains("pack")?prefs.getLong("pack",0):prefs.getLong("progress100",0)/b.rate()));
        pet=prefs.getBoolean("pet",false);
        // A fala vinha ligada por padrão. Na atualização ela passa a ficar desligada, e quem quiser pode religar em Ajustes.
        if(!prefs.getBoolean("quietVoice",false)){
            voice=false;
            prefs.edit().putBoolean("quietVoice",true).putBoolean("voice",false).apply();
        }else voice=prefs.getBoolean("voice",false);
        wanted=prefs.getBoolean("wanted",false);
        b.selected.addAll(prefs.getStringSet("selected",Collections.emptySet()));
        b.earning.addAll(prefs.getStringSet("earning",Collections.emptySet()));
        b.earning.removeAll(b.selected);
        b.credited.addAll(prefs.getStringSet("credited",Collections.emptySet()));
        load("usage",b.usage);load("reading",b.reading);load("waiting",b.waiting);
        // O histórico entra antes da virada, para o último dia usado ser arquivado.
        b.journal.load(prefs.getString("journal",""));
        b.rollover(LocalDate.now().toEpochDay());
        if(!migrated)b.setBase(15*Budget.MIN);
        profileName=prefs.getString("profileName","");
        onboarded=prefs.getBoolean("onboarded",false)||!b.selected.isEmpty()||!b.earning.isEmpty();
        toured=prefs.getBoolean("toured",false);
        skin=prefs.getInt("skin",0);seenLevel=prefs.getInt("seenLevel",0);
        if(seenLevel==0)seenLevel=level();
        tint=Levels.tint(skin,level());spendTint=Levels.spending(skin,level());
        try{
            JSONObject map=new JSONObject(prefs.getString("names","{}"));
            Map<String,String> savedLabels=new HashMap<>();
            for(Iterator<String> it=map.keys();it.hasNext();){String k=it.next();savedLabels.put(k,map.optString(k,k));}
            labels=savedLabels;
        }catch(JSONException ignored){}
        persist();
    }
    private void load(String key,Map<String,Long> to){
        try{
            JSONObject obj=new JSONObject(prefs.getString(key,"{}"));
            for(Iterator<String> it=obj.keys();it.hasNext();){String id=it.next();to.put(id,obj.getLong(id));}
        }catch(JSONException ignored){}
    }
    String name(String id){return labels.getOrDefault(id,Readers.name(id,id));}
    private void persist(){
        saved=SystemClock.elapsedRealtime();
        Map<String,String> chosenNames=new HashMap<>();
        for(String id:b.selected)chosenNames.put(id,name(id));
        for(String id:b.earning)chosenNames.put(id,name(id));
        prefs.edit().putLong("day",b.day).putLong("exchangeBase",b.base).putLong("bonus",b.bonus)
            .putLong("appBonus",b.appBonus).putLong("pack",b.progress).remove("progress100").putLong("excess",b.excess)
            .putLong("planStart",b.start).putInt("levelMode",b.mode)
            .putBoolean("pet",pet).putBoolean("voice",voice).putBoolean("quietVoice",true).putBoolean("wanted",wanted)
            .putBoolean("onboarded",onboarded).putBoolean("toured",toured).putInt("skin",skin).putInt("seenLevel",seenLevel).putString("profileName",profileName).remove("profileAccount")
            .putString("journal",b.journal.save())
            .putStringSet("selected",new HashSet<>(b.selected)).putStringSet("credited",new HashSet<>(b.credited))
            .putStringSet("earning",new HashSet<>(b.earning)).putString("names",new JSONObject(chosenNames).toString())
            .putString("reading",new JSONObject(b.reading).toString()).putString("waiting",new JSONObject(b.waiting).toString()).putString("usage",new JSONObject(b.usage).toString()).apply();
    }
    synchronized void today(){if(b.rollover(LocalDate.now().toEpochDay()))persist();}
    /** playing é o app de escuta com reprodução em segundo plano, ou vazio. Só vale com áudio tocando e no grupo que rende. */
    synchronized void account(List<UsageTracker.Span> spans,String app,String cls,String beside,String playing){
        if(!b.enabled){hold=Budget.COUNTING;heard="";return;}
        ZonedDateTime now=ZonedDateTime.now();
        boolean reset=b.rollover(now.toLocalDate().toEpochDay());
        long midnight=now.toLocalDate().atStartOfDay(now.getZone()).toInstant().toEpochMilli();
        long before=b.bonus;
        UsageTracker.post(b,spans,midnight,changed,attention,playing);
        String id=b.watches(app)?app:"";
        hold=b.earning.contains(id)?b.hold(id,cls,beside,System.currentTimeMillis(),attention):Budget.COUNTING;
        heard=b.listening(playing,app,beside,hold,attention.sound());
        // A escuta fora da tela também avança o pacote, e ele precisa sobreviver a uma parada do serviço.
        if(reset||before!=b.bonus||!id.equals(observed)||((!id.isEmpty()||!heard.isEmpty())&&SystemClock.elapsedRealtime()-saved>=5000))persist();
        observed=id;
    }
    /** Áudio com a tela apagada: o app de escuta recebe o intervalo direto. */
    synchronized void listen(String id,long ms){
        if(!b.enabled||!b.earning.contains(id)||ms<=0||ms>30000)return;
        today();
        long before=b.bonus;
        b.apply(id,ms);
        if(before!=b.bonus||SystemClock.elapsedRealtime()-saved>=5000)persist();
    }
    synchronized boolean selected(String id){return b.watches(id);}
    synchronized boolean earns(String id){return b.earning.contains(id);}
    synchronized boolean blocked(String id){return b.block(id);}
    synchronized boolean hasApps(){return !b.selected.isEmpty()||!b.earning.isEmpty();}
    synchronized boolean enabled(){return b.enabled;}
    synchronized long left(){today();return b.left();}
    /** Leitura que falta para fechar o pacote e o saldo que ele libera. */
    synchronized long[] pack(){today();return new long[]{b.untilPack(),b.reward()};}
    synchronized boolean credit(String key,int amount){
        today();
        boolean earned=b.credit(key,amount);if(earned)persist();return earned;
    }
    // Query the launcher on a background thread. Store labels for selected apps only.
    Map<String,String> available(){
        PackageManager pm=ctx.getPackageManager();
        Set<String> skip=new HashSet<>(Arrays.asList(ctx.getPackageName(),"com.android.settings","com.android.systemui",
            "com.android.phone","com.google.android.dialer","com.android.dialer","com.samsung.android.dialer",
            "com.android.emergency","com.android.permissioncontroller","com.google.android.permissioncontroller",
            "com.google.android.apps.safetyhub","com.android.contacts","com.android.packageinstaller",
            "com.google.android.packageinstaller","com.android.server.telecom","com.android.vending"));
        try{skip.add(ctx.getSystemService(TelecomManager.class).getDefaultDialerPackage());skip.add(Telephony.Sms.getDefaultSmsPackage(ctx));}catch(Exception ignored){}
        for(ResolveInfo ri:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),0))skip.add(ri.activityInfo.packageName);
        for(ResolveInfo ri:pm.queryIntentActivities(new Intent(android.provider.Settings.ACTION_SETTINGS),0))skip.add(ri.activityInfo.packageName);
        Map<String,String> all=new HashMap<>(),why=new HashMap<>();
        Map<String,Integer> found=new HashMap<>();
        for(ResolveInfo ri:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
            String id=ri.activityInfo.packageName;
            if(!skip.contains(id)&&ri.activityInfo.enabled&&ri.activityInfo.exported){
                try{
                    all.put(id,Readers.name(id,ri.loadLabel(pm).toString()));
                    int category=ri.activityInfo.applicationInfo.category;
                    found.put(id,Catalog.kind(id,category));why.put(id,Catalog.why(id,category));
                }catch(RuntimeException ignored){}
            }
        }
        kinds=found;reasons=why;
        labels=Collections.unmodifiableMap(all);return labels;
    }
    int kind(String id){Integer k=kinds.get(id);return k==null?Catalog.NEUTRAL:k;}
    String why(String id){String text=reasons.get(id);return text==null?"":text;}
    /** Apps instalados que parecem pertencer ao grupo, em ordem alfabética. Vale após available(). */
    List<String> suggested(boolean earn){
        Map<String,String> names=labels;
        List<String> ids=new ArrayList<>();
        for(String id:names.keySet())if(kind(id)==(earn?Catalog.EARN:Catalog.SPEND))ids.add(id);
        ids.sort((a,z)->names.get(a).compareToIgnoreCase(names.get(z)));
        return ids;
    }
    synchronized void assign(Set<String> earn,Set<String> spend){
        today();
        if(!labels.keySet().containsAll(earn)||!labels.keySet().containsAll(spend))throw new IllegalArgumentException();
        b.assign(earn,spend);changed=System.currentTimeMillis();
        if(b.enabled&&!b.earning.isEmpty()&&b.start==0)b.start=b.day;
        persist();
    }
    synchronized void want(boolean on){wanted=on;persist();}
    synchronized void profile(String name){
        String clean=name==null?"":name.trim();
        profileName=clean.length()>24?clean.substring(0,24):clean;persist();
    }
    synchronized void finishOnboarding(){onboarded=true;persist();}
    synchronized void finishTour(){toured=true;persist();}
    /** Nível do Pisco pela leitura acumulada, com o dia em curso. */
    synchronized int level(){return Levels.level(b.journal.totalRead(b.learned()));}
    synchronized void skin(int color){
        if(!Levels.unlocked(color,level()))return;
        skin=color;tint=Levels.COLORS[color];spendTint=Levels.SPENDING[color];persist();
    }
    /** Marca o card de um nível como revelado. Nunca passa do nível alcançado nem volta atrás. */
    synchronized void sawLevel(int shown){int now=Math.min(shown,level());if(now>seenLevel){seenLevel=now;persist();}}

    synchronized void choose(boolean earn,Set<String> ids){
        today();
        if(!labels.keySet().containsAll(ids))throw new IllegalArgumentException();
        b.choose(earn,ids);changed=System.currentTimeMillis();
        if(b.enabled&&!b.earning.isEmpty()&&b.start==0)b.start=b.day;
        persist();
    }
    synchronized void options(int minutes,boolean petOn,boolean voiceOn){
        today();
        if(b.base!=minutes*Budget.MIN)b.setBase(minutes*Budget.MIN);
        pet=petOn;voice=voiceOn;
        changed=System.currentTimeMillis();persist();
    }
    synchronized void level(int mode){
        today();if(mode<0||mode>Budget.RATIOS.length)throw new IllegalArgumentException();
        b.mode=mode;changed=System.currentTimeMillis();persist();
    }
    synchronized void enable(boolean on){
        today();b.enabled=on&&hasApps();changed=System.currentTimeMillis();observed="";
        if(b.enabled)wanted=true;
        if(b.enabled&&!b.earning.isEmpty()&&b.start==0)b.start=b.day;
        persist();
    }
    synchronized String state(){
        today();
        try{return new JSONObject().put("limit",b.base/Budget.MIN).put("bonus",b.bonus/Budget.MIN)
            .put("used",b.used()/1000).put("left",b.left()/1000).toString();}
        catch(JSONException e){return "{}";}
    }
}
