package br.com.capi.tempo;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import java.util.Map;
import java.util.concurrent.*;

/** Ícones dos apps instalados, lidos fora da thread da interface e guardados só na memória. */
final class Icons {
    private static final Map<String,Drawable> cache=new ConcurrentHashMap<>();
    private static final ExecutorService loader=Executors.newSingleThreadExecutor();
    private static Drawable copy(Drawable icon){
        Drawable.ConstantState state=icon.getConstantState();
        return state==null?icon:state.newDrawable();
    }
    static void into(ImageView view,String id){
        view.setTag(id);
        Drawable ready=cache.get(id);
        if(ready!=null){view.setImageDrawable(copy(ready));return;}
        view.setImageDrawable(null);
        Context app=view.getContext().getApplicationContext();
        loader.execute(()->{
            Drawable icon;
            try{icon=app.getPackageManager().getApplicationIcon(id);}catch(Exception missing){return;}
            cache.put(id,icon);
            view.post(()->{if(id.equals(view.getTag()))view.setImageDrawable(copy(icon));});
        });
    }
}
