package br.com.capi.tempo;

import android.app.AppOpsManager;
import android.content.Context;
import android.content.pm.PackageInstaller;
import android.os.Build;
import android.os.Process;
import android.provider.Settings;

final class Access {
    static boolean usage(Context context) {
        try {
            AppOpsManager ops=context.getSystemService(AppOpsManager.class);
            String op=AppOpsManager.OPSTR_GET_USAGE_STATS;
            int uid=Process.myUid();
            String p=context.getPackageName();
            int mode=Build.VERSION.SDK_INT>=29?ops.unsafeCheckOpNoThrow(op,uid,p):ops.checkOpNoThrow(op,uid,p);
            return mode==AppOpsManager.MODE_ALLOWED;
        } catch(RuntimeException e){return false;}
    }
    /**
     * Instalação por arquivo. A partir do Android 15 ela deixa as chaves dos acessos especiais travadas
     * até a pessoa liberar na página do app. O modo da trava em si não pode ser lido por apps comuns.
     */
    static boolean sideloaded(Context context) {
        if(Build.VERSION.SDK_INT<33)return false;
        try {
            int source=context.getPackageManager().getInstallSourceInfo(context.getPackageName()).getPackageSource();
            return source==PackageInstaller.PACKAGE_SOURCE_LOCAL_FILE||source==PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE;
        } catch(Exception e){return false;}
    }
    static boolean ready(Context c){return usage(c)&&Settings.canDrawOverlays(c);}
}
