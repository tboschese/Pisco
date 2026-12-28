package br.com.capi.tempo;

import android.app.Dialog;
import android.view.*;
import android.widget.*;

import static br.com.capi.tempo.QuickPanel.*;

/** Página em tela cheia no padrão do app: título, fechar, conteúdo rolável e rodapé fixo para a ação. */
final class Page {
    final Dialog dlg;
    final LinearLayout rows,foot;
    Page(QuickPanel q,String title){
        dlg=new Dialog(q.host,android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout body=q.box(false);body.setBackgroundColor(CREAM);
        int h=q.dp(18),t=q.dp(12);
        body.setPadding(h,t,h,t);
        if(android.os.Build.VERSION.SDK_INT>=30){
            body.setOnApplyWindowInsetsListener((v,in)->{
                android.graphics.Insets bars=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(h+bars.left,t+bars.top,h+bars.right,t+bars.bottom);return WindowInsets.CONSUMED;
            });
        }
        LinearLayout top=q.add(body,q.box(true),0);
        q.fill(top,q.text(title,26,INK,true),0);
        top.addView(q.action("Fechar",CREAM,PURPLE,v->dlg.dismiss()));
        ScrollView scroll=new ScrollView(q.host);body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        rows=q.box(false);rows.setPadding(0,0,0,t);scroll.addView(rows);
        foot=q.add(body,q.box(false),0);
        dlg.setContentView(body);
        dlg.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
    }
    /** Botão principal no rodapé. */
    Button primary(QuickPanel q,String label,View.OnClickListener run){
        Button b=q.add(foot,q.action(label,LIME,INK,run),8);
        b.setMinHeight(q.dp(56));b.setMinimumHeight(q.dp(56));b.setTextSize(17);return b;
    }
}
