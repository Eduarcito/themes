package io.github.eduarcito.themes;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class Updates extends JobService {
    static final String REPO="Eduarcito/themes", CHANNEL="releases", ACTION="io.github.eduarcito.themes.UPDATE";
    static final int JOB=1802;
    static final ExecutorService workers=Executors.newSingleThreadExecutor();
    static SharedPreferences data(Context c){return c.getSharedPreferences("updates",0);}
    static boolean newer(String label,String current){
        if(!label.matches("v?[0-9]{1,7}([.][0-9]{1,7}){0,2}"))return false;
        String[] a=label.replace("v","").split("[.]"),b=current.split("[.]");
        for(int i=0;i<3;i++){
            int diff=(i<a.length?Integer.parseInt(a[i]):0)-(i<b.length?Integer.parseInt(b[i]):0);
            if(diff!=0)return diff>0;
        }
        return false;
    }
    static String check(Context ctx)throws Exception{
        HttpURLConnection http=(HttpURLConnection)new URL("https://api.github.com/repos/"+REPO+"/releases/latest").openConnection();
        http.setRequestProperty("User-Agent","Eduarcito-Themes-Android");
        http.setConnectTimeout(10000);http.setReadTimeout(12000);
        try(BufferedReader in=new BufferedReader(new InputStreamReader(http.getInputStream(),"UTF-8"))){
            StringBuilder json=new StringBuilder();
            for(String line;(line=in.readLine())!=null;){
                json.append(line);if(json.length()>2000000)throw new IOException();
            }
            JSONObject release=new JSONObject(json.toString());
            String tag=release.getString("tag_name");
            if(!newer(tag,ctx.getPackageManager().getPackageInfo(ctx.getPackageName(),0).versionName))return null;
            JSONArray files=release.getJSONArray("assets");
            for(int i=0;i<files.length();i++){
                JSONObject file=files.getJSONObject(i);
                if("Themes.apk".equals(file.optString("name"))&&"uploaded".equals(file.optString("state"))
                    &&download(tag).equals(file.optString("browser_download_url")))return tag;
            }
            throw new IOException();
        }finally{http.disconnect();}
    }
    static String download(String tag){return "https://github.com/"+REPO+"/releases/download/"+tag+"/Themes.apk";}
    static void schedule(Context ctx){
        JobScheduler js=ctx.getSystemService(JobScheduler.class);
        if(js.getPendingJob(JOB)==null)js.schedule(new JobInfo.Builder(JOB,new ComponentName(ctx,Updates.class))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).setPeriodic(6*3600000L).build());
    }
    static void prompt(Main m,String tag){
        new AlertDialog.Builder(m).setTitle("Themes "+tag+" disponible")
            .setMessage("Descarga Themes.apk desde GitHub. Abre el archivo descargado y confirma la actualización en Android.")
            .setNegativeButton("Después",null).setPositiveButton("Descargar",(d,i)->{
                try{m.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(download(tag))));}
                catch(ActivityNotFoundException e){m.toast("Abre github.com/Eduarcito/themes/releases en un navegador.");}
            }).show();
    }
    static void foreground(Main m,boolean manual){
        Context ctx=m.getApplicationContext();
        schedule(ctx);
        long now=System.currentTimeMillis();
        if(!manual&&now-data(ctx).getLong("last",0)<3600000L)return;
        data(ctx).edit().putLong("last",now).apply();
        if(manual)m.toast("Buscando actualizaciones…");
        workers.execute(()->{
            try{
                String tag=check(ctx);
                m.runOnUiThread(()->{
                    if(tag==null)ctx.getSystemService(NotificationManager.class).cancel(JOB);
                    if(m.isFinishing()||m.isDestroyed())return;
                    if(tag!=null&&(manual||!tag.equals(data(ctx).getString("shown","")))){
                        data(ctx).edit().putString("shown",tag).apply();prompt(m,tag);
                    }else if(manual)m.toast("Ya tienes la última versión publicada.");
                });
            }catch(Exception e){if(manual)m.runOnUiThread(()->m.toast("No se pudo consultar GitHub. Inténtalo más tarde."));}
        });
    }
    Future<?> work;
    public boolean onStartJob(JobParameters params){
        work=workers.submit(()->{
            try{
                String tag=check(this);
                NotificationManager n=getSystemService(NotificationManager.class);
                if(tag!=null&&n.areNotificationsEnabled()&&!tag.equals(data(this).getString("sent",""))){
                    n.createNotificationChannel(new NotificationChannel(CHANNEL,"Actualizaciones",NotificationManager.IMPORTANCE_DEFAULT));
                    PendingIntent p=PendingIntent.getActivity(this,0,new Intent(this,Main.class).setAction(ACTION),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
                    n.notify(JOB,new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.stat_sys_download_done)
                        .setContentTitle("Themes "+tag+" disponible").setContentText("Toca para actualizar desde GitHub.")
                        .setAutoCancel(true).setContentIntent(p).build());
                    data(this).edit().putString("sent",tag).apply();
                }
            }catch(Exception ignored){}finally{if(!Thread.currentThread().isInterrupted())jobFinished(params,false);}
        });
        return true;
    }
    public boolean onStopJob(JobParameters params){if(work!=null)work.cancel(true);return true;}
}

