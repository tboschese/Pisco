package br.com.capi.tempo;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.provider.Settings;
import android.webkit.*;
import android.net.Uri;
import android.widget.*;
import java.io.*;
import java.util.*;

public final class MainActivity extends Activity {
    private static final String ORIGIN="https://appassets.androidplatform.net/";
    private Control control;
    private FrameLayout root;
    private QuickPanel panel;
    private LinearLayout loader;
    private String destination;
    private boolean visible;
    private final Handler ui=new Handler(Looper.getMainLooper());
    private WebView view;
    private ValueCallback<Uri[]> picker;

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        control=Control.get(this);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root=new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(255,244,223));setContentView(root);
        if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,insets)->{
            android.graphics.Insets bar=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
            v.setPadding(bar.left,bar.top,bar.right,bar.bottom);return WindowInsets.CONSUMED;
        });
        panel=new QuickPanel(this,control);root.addView(panel);
        if(!control.onboarded)root.post(()->{if(!isFinishing()&&!isDestroyed())new Onboarding(panel).show();});
    }
    private void closeFull(boolean error){
        WebView old=view;
        view=null; visible=false;
        if(loader!=null){root.removeView(loader);loader=null;}
        if(old!=null){root.removeView(old);old.destroy();}
        panel.setVisibility(View.VISIBLE);panel.update();
        if(error&&!isFinishing()&&!isDestroyed()){
            Toast.makeText(this,"Essa tela não abriu. O saldo e o controle de apps continuam disponíveis.",Toast.LENGTH_LONG).show();
        }
    }
    void full(String target){
        if(view!=null||loader!=null)return;
        destination=target;
        final LinearLayout progress=new LinearLayout(this);
        loader=progress;
        progress.setOrientation(LinearLayout.VERTICAL);progress.setGravity(Gravity.CENTER);
        progress.setBackgroundColor(0xfffff4df);progress.setClickable(true);
        TextView label=new TextView(this);label.setTextColor(0xff291c38);label.setTextSize(20);
        label.setText(target.equals("library")?"Abrindo seus livros…":"Abrindo exercícios…");
        progress.addView(label);Button cancel=new Button(this);cancel.setText("Voltar ao saldo");cancel.setAllCaps(false);
        cancel.setOnClickListener(v->closeFull(false));
        progress.addView(cancel);root.addView(progress);
        progress.post(()->{
            if(loader!=progress||isDestroyed())return;
            try{openWeb();}
            catch(RuntimeException|LinkageError e){closeFull(true);}
        });
        ui.postDelayed(()->{if(loader==progress&&!isDestroyed())closeFull(true);},20000);
    }
    private void openWeb(){
        view=new WebView(this);view.setBackgroundColor(0xfffff4df);
        root.addView(view,root.indexOfChild(loader));
        WebSettings w=view.getSettings();w.setJavaScriptEnabled(true);w.setDomStorageEnabled(true);
        w.setAllowFileAccess(false);w.setAllowContentAccess(false);
        w.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        w.setJavaScriptCanOpenWindowsAutomatically(false);w.setGeolocationEnabled(false);
        view.setWebViewClient(new WebViewClient(){
            @Override public boolean onRenderProcessGone(WebView page,RenderProcessGoneDetail detail){
                if(page==view)closeFull(true);
                return true;
            }
            @Override public void onPageFinished(WebView page,String url){
                if(page!=view||loader==null||!(ORIGIN+"index.html").equals(url))return;
                String command=destination.equals("exercise")?"exercise()":"go('library')";
                page.evaluateJavascript("(function(){if(!window.refreshPisco)return false;"+command+";return true;})()",ok->{
                    if(page!=view||loader==null)return;
                    if(!"true".equals(ok)){closeFull(true);return;}
                    panel.setVisibility(View.GONE);root.removeView(loader);loader=null;visible=true;
                    page.requestFocus();
                });
            }
            @Override public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){
                return true;
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView w, WebResourceRequest r){
                String url=r.getUrl().toString();
                if(url.startsWith(ORIGIN)){
                    String path=r.getUrl().getPath().substring(1);
                    if(!path.contains("..")&&(!r.isForMainFrame()||path.equals("index.html"))){
                        try{
                            String type="application/octet-stream";
                            if(path.endsWith(".html"))type="text/html";
                            if(path.endsWith(".js")||path.endsWith(".mjs"))type="application/javascript";
                            if(path.endsWith(".css"))type="text/css";
                            if(path.endsWith(".svg"))type="image/svg+xml";
                            if(path.endsWith(".png"))type="image/png";
                            if(path.endsWith(".woff"))type="font/woff";
                            if(path.endsWith(".wasm"))type="application/wasm";
                            return new WebResourceResponse(type,type.startsWith("text/")||type.contains("javascript")?"utf-8":null,getAssets().open(path));
                        }catch(IOException ignored){}
                    }
                }
                return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));
            }
        });
        view.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> result,FileChooserParams p){
                if(picker!=null)picker.onReceiveValue(null);picker=result;
                Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                for(String mime:p.getAcceptTypes())if("application/pdf".equals(mime))i.setType(mime);
                try{startActivityForResult(i,42);}catch(Exception ex){picker.onReceiveValue(null);picker=null;}
                return true;
            }
        });
        view.addJavascriptInterface(new Bridge(),"PiscoControl");view.loadUrl(ORIGIN+"index.html");
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==42&&picker!=null){
            Uri uri=result==RESULT_OK&&data!=null?data.getData():null;
            picker.onReceiveValue(uri!=null&&"content".equals(uri.getScheme())?new Uri[]{uri}:null);picker=null;
        }
    }
    private Tour tour;
    /** Quando a tela inicial volta ao foco com os apps escolhidos, o passeio aparece uma vez. */
    @Override public void onWindowFocusChanged(boolean focused){
        super.onWindowFocusChanged(focused);
        // A espera cobre a troca entre dois diálogos, quando o foco passa pela tela inicial por um instante.
        if(focused&&!control.toured)ui.postDelayed(()->{if(hasWindowFocus())tour(false);},450);
    }
    /** Passeio guiado pela tela inicial. Com again, repete a pedido da pessoa. */
    void tour(boolean again){
        if(tour!=null||isFinishing()||isDestroyed()||view!=null||loader!=null)return;
        if(!again&&(control.toured||!control.onboarded||!control.hasApps()))return;
        final View decor=getWindow().getDecorView();
        final int flags=decor.getSystemUiVisibility();
        tour=panel.tour(()->{
            tour=null;control.finishTour();
            decor.setSystemUiVisibility(flags);panel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        });
        // Ícones claros nas barras do sistema enquanto a tela está escura. O leitor de tela fica só no balão.
        decor.setSystemUiVisibility(0);panel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        tour.show();
    }
    private Setup setup;
    private Runnable watch;
    /** Abre a tela do Android e observa o acesso. Ao ser concedido, tenta trazer o Pisco de volta. */
    void permission(String action,java.util.function.BooleanSupplier granted){
        Intent intent=new Intent(action, Uri.parse("package:"+getPackageName()));
        try{startActivity(intent);}
        catch(RuntimeException ex){
            try{startActivity(new Intent(action));}catch(RuntimeException second){
                Toast.makeText(this,"Abra o acesso especial do Pisco nas configurações do Android.",Toast.LENGTH_LONG).show();
                return;
            }
        }
        ui.removeCallbacks(watch);
        final long limit=SystemClock.elapsedRealtime()+180000;
        watch=new Runnable(){
            public void run(){
                if(isDestroyed()||SystemClock.elapsedRealtime()>limit)return;
                if(!granted.getAsBoolean()){ui.postDelayed(this,600);return;}
                // O Android pode recusar a volta automática. Nesse caso a pessoa volta e o passo já aparece concluído.
                try{startActivity(new Intent(MainActivity.this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
                catch(RuntimeException ignored){}
            }
        };
        ui.postDelayed(watch,900);
    }
    /** Página do app no Android, onde fica a opção de permitir configurações restritas. */
    void appInfo(){
        try{startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}
        catch(RuntimeException ex){Toast.makeText(this,"Abra Configurações, Apps e o Pisco.",Toast.LENGTH_LONG).show();}
    }
    void askNotifications(){
        if(Build.VERSION.SDK_INT<33)return;
        boolean asked=control.prefs.getBoolean("notificationAsked",false);
        if(asked&&!shouldShowRequestPermissionRationale("android.permission.POST_NOTIFICATIONS")){
            // Depois de duas recusas o Android não pergunta de novo. O ajuste fica na página do app.
            try{startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));}
            catch(RuntimeException ex){Toast.makeText(this,"Ative as notificações do Pisco nas configurações do Android.",Toast.LENGTH_LONG).show();}
            return;
        }
        control.prefs.edit().putBoolean("notificationAsked",true).apply();
        requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},93);
    }
    @Override public void onRequestPermissionsResult(int request,String[] names,int[] results){
        super.onRequestPermissionsResult(request,names,results);
        if(request==93&&setup!=null&&setup.showing())setup.refresh();
    }
    /** Explica os acessos e pede a confirmação antes de qualquer contagem. */
    void consent(){
        if(isFinishing()||isDestroyed())return;
        if(setup==null)setup=new Setup(panel);
        setup.show();
    }
    /** Retoma o controle. Com os acessos já concedidos basta um toque. */
    void resume(){
        if(Access.ready(this)&&control.hasApps())startMonitoring();else consent();
    }
    void setupClosed(Setup closed){if(panel!=null)panel.update();}
    void startMonitoring(){
        if(!Access.ready(this)||!control.hasApps()){refresh();return;}
        try{
            control.enable(true);
            startForegroundService(new Intent(this,FocusService.class));
            refresh();root.postDelayed(this::refresh,400);
        }catch(RuntimeException e){
            control.enable(false);
            Toast.makeText(this,"Não consegui iniciar o controle. Reveja as permissões.",Toast.LENGTH_LONG).show();
        }
    }
    /** Pausa pedida pela pessoa. O controle só volta quando ela iniciar de novo. */
    void stopMonitoring(){
        control.want(false);control.enable(false);
        stopService(new Intent(this,FocusService.class));
    }
    public final class Bridge {
        @JavascriptInterface public String status(){return control.state();}
        @JavascriptInterface public void close(){runOnUiThread(()->closeFull(false));}
        @JavascriptInterface public boolean reward(String id,int minutes){return control.credit(id,minutes);}
    }
    void refresh(){
        if(panel!=null&&!visible)panel.update();
        if(view==null||!visible)return;
        view.evaluateJavascript("if(window.refreshPisco)window.refreshPisco(false)",null);
    }
    @Override public void onNewIntent(Intent in){
        super.onNewIntent(in);
        if("br.com.capi.tempo.LIMIT".equals(in.getAction())&&(loader!=null||view!=null))closeFull(false);
        refresh();
    }
    @Override protected void onResume(){
        super.onResume();
        ui.removeCallbacks(watch);
        boolean ready=Access.ready(this),guiding=setup!=null&&setup.showing();
        if(control.enabled()&&!ready){
            // Acesso revogado: para a contagem e mantém a intenção para orientar a pessoa.
            control.enable(false);stopService(new Intent(this,FocusService.class));
        }else if(control.wanted&&!control.enabled()&&ready&&control.hasApps()&&!guiding)startMonitoring();
        if(view!=null)view.onResume();
        refresh();
        if(guiding)setup.refresh();
        ui.postDelayed(pulse,1200);
    }
    private final Runnable pulse=new Runnable(){
        public void run(){if(!visible&&panel!=null)panel.refreshBalance();ui.postDelayed(this,1200);}
    };
    @Override protected void onPause(){ui.removeCallbacks(pulse);if(view!=null)view.onPause();super.onPause();}
    @Override public void onBackPressed(){
        if(tour!=null){tour.finish();return;}
        if(loader!=null){closeFull(false);return;}
        if(view==null){moveTaskToBack(true);return;}
        final WebView original=view;
        view.evaluateJavascript("window.piscoBack?window.piscoBack():false",res->{
            if(original==view&&!"true".equals(res))closeFull(false);
        });
    }
    @Override protected void onDestroy(){
        ui.removeCallbacksAndMessages(null);
        if(setup!=null)setup.dismiss();
        if(picker!=null)picker.onReceiveValue(null);
        if(view!=null){root.removeView(view);view.removeJavascriptInterface("PiscoControl");view.destroy();view=null;}
        super.onDestroy();
    }
}
