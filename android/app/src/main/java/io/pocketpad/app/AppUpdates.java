package io.pocketpad.app;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public final class AppUpdates {
    public static final String RELEASES="https://github.com/SanjayG-xls/PocketPad/releases/latest";
    private final Activity activity;
    private final SharedPreferences prefs;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final Handler main=new Handler(Looper.getMainLooper());
    private boolean checking=false;
    private final java.util.function.BooleanSupplier canPrompt;
    public AppUpdates(Activity activity,SharedPreferences prefs,java.util.function.BooleanSupplier canPrompt){this.activity=activity;this.prefs=prefs;this.canPrompt=canPrompt;}
    public void check(boolean manual){
        if(checking||(!manual&&(!prefs.getBoolean("checkUpdates",true)||System.currentTimeMillis()-prefs.getLong("updateChecked",0)<21600000||System.currentTimeMillis()-prefs.getLong("updateAttempted",0)<900000)))return;
        prefs.edit().putLong("updateAttempted",System.currentTimeMillis()).apply();
        checking=true;if(manual)Toast.makeText(activity,"Checking for updates...",Toast.LENGTH_SHORT).show();
        worker.execute(()->{
            HttpURLConnection request=null;
            try{
                request=(HttpURLConnection)new URL(RELEASES+"/download/update.json").openConnection();request.setConnectTimeout(7000);request.setReadTimeout(7000);request.setRequestProperty("User-Agent","PocketPad-Android-Updater");
                if(request.getResponseCode()!=200)throw new IOException();
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(InputStream in=request.getInputStream()){byte[] block=new byte[4096];int n;while((n=in.read(block))!=-1){bytes.write(block,0,n);if(bytes.size()>65536)throw new IOException();}}
                JSONObject root=new JSONObject(bytes.toString("UTF-8")),android=root.getJSONObject("android");
                int installed=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0).versionCode;
                boolean newer=android.getInt("versionCode")>installed;
                String version=android.getString("version"),url=android.getString("url"),notes=root.optString("summary","A new PocketPad version is available.");
                if(!url.startsWith("https://github.com/SanjayG-xls/PocketPad/releases/"))throw new IOException();
                prefs.edit().putLong("updateChecked",System.currentTimeMillis()).apply();
                main.post(()->{
                    checking=false;if(activity.isFinishing()||activity.isDestroyed())return;
                    if(newer&&(manual||(prefs.getBoolean("checkUpdates",true)&&canPrompt.getAsBoolean()))){
                        if(!manual&&System.currentTimeMillis()-prefs.getLong("updatePrompted",0)<21600000)return;
                        prefs.edit().putLong("updatePrompted",System.currentTimeMillis()).apply();
                        new AlertDialog.Builder(activity).setTitle("PocketPad "+version+" is available").setMessage(notes+"\n\nInstall the APK over PocketPad to keep your settings. Android asks you to confirm installation.").setPositiveButton("Download update",(d,w)->activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)))).setNeutralButton("Release notes",(d,w)->activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(RELEASES)))).setNegativeButton("Later",null).show();
                    }else if(manual)Toast.makeText(activity,"PocketPad is up to date.",Toast.LENGTH_LONG).show();
                });
            }catch(Exception e){main.post(()->{checking=false;if(manual&&!activity.isFinishing())new AlertDialog.Builder(activity).setTitle("Could not check for updates").setMessage("Check your internet connection, or view the latest release in your browser.").setPositiveButton("Open releases",(d,w)->activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(RELEASES)))).setNegativeButton("Close",null).show();});}
            finally{if(request!=null)request.disconnect();}
        });
    }
    public void close(){worker.shutdownNow();}
}
