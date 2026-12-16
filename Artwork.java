package io.github.eduarcito.themes;
import android.graphics.*;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import java.io.*;
import java.util.*;
import java.util.zip.*;

final class Artwork {
    static final HashMap<String,String> icons=new HashMap<>();
    static void map(String file,String packages){
        for(String p:packages.split(" "))icons.put(p,file);
    }
    static{
        map("camera","com.android.camera com.android.camera2 com.hihonor.camera com.instagram.android com.huawei.camera com.sec.android.app.camera com.google.android.GoogleCamera");
        map("phone","com.android.dialer com.hihonor.dialer com.google.android.dialer com.samsung.android.dialer com.android.phone com.hihonor.phone");
        map("mail","com.google.android.gm com.android.email com.hihonor.email com.microsoft.office.outlook");
        map("clock","com.android.deskclock com.google.android.deskclock com.hihonor.deskclock com.sec.android.app.clockpackage");
        map("calendar-days","com.android.calendar com.google.android.calendar com.hihonor.calendar com.samsung.android.calendar");
        map("message-circle","com.whatsapp com.whatsapp.w4b com.android.mms com.google.android.apps.messaging com.samsung.android.messaging");
        map("send","org.telegram.messenger com.facebook.orca");
        map("globe","com.android.chrome com.hihonor.browser com.huawei.browser com.sec.android.app.sbrowser org.mozilla.firefox");
        map("contact","com.android.contacts com.google.android.contacts com.samsung.android.app.contacts com.hihonor.contacts com.huawei.contacts");
        map("images","com.google.android.apps.photos com.miui.gallery com.android.gallery3d com.hihonor.gallery3d com.hihonor.photos com.hihonor.gallery com.huawei.photos com.sec.android.gallery3d");
        map("settings","com.android.settings");
        map("shopping-bag","com.android.vending com.hihonor.appmarket com.huawei.appmarket com.sec.android.app.samsungapps");
        map("calculator","com.google.android.calculator com.android.calculator2 com.hihonor.calculator com.hihonor.calculator2 com.sec.android.app.popupcalculator");
        map("folder","com.google.android.apps.nbu.files com.android.documentsui com.google.android.documentsui com.hihonor.filemanager com.hihonor.hidisk com.huawei.hidisk com.sec.android.app.myfiles");
        map("play","com.google.android.youtube");
        map("video","com.netflix.mediaclient com.hihonor.himovie");
        map("music","com.zhiliaoapp.musically com.google.android.apps.youtube.music com.hihonor.music");
        map("headphones","com.spotify.music");
        map("map-pin","com.google.android.apps.maps");
        map("notebook-pen","com.google.android.keep com.hihonor.notepad com.miui.notes");
        map("heart","com.hihonor.health com.huawei.health com.sec.android.app.shealth");
        map("cloud","com.google.android.apps.docs com.microsoft.skydrive");
        map("search","com.google.android.googlequicksearchbox");
        map("wallet","com.google.android.apps.walletnfcrel");
        map("sun","com.hihonor.android.thememanager com.hihonor.thememanager com.huawei.android.thememanager io.github.eduarcito.themes");
        map("mic","com.android.soundrecorder com.hihonor.soundrecorder");
        map("gamepad-2","com.google.android.play.games com.hihonor.gamecenter");
        map("compass","com.hihonor.compass com.huawei.compass");
        map("radio","com.hihonor.android.FMRadio com.android.fmradio");
        map("tv","com.google.android.videos");
        map("book-open","com.google.android.apps.books com.amazon.kindle");
        map("scan-line","com.google.ar.lens");
    }
    static Bitmap draw(Main m,int theme,String pkg,String label,Bitmap[] frames){
        String file=icons.get(pkg);
        if(file!=null)return m.read(m.keys[theme]+"/"+file+".png",1);
        Bitmap result=frames[pkg.hashCode()&1].copy(Bitmap.Config.ARGB_8888,true);
        Canvas c=new Canvas(result);
        String s=label.trim();if(s.isEmpty())s=pkg;
        String initials=s.substring(0,s.offsetByCodePoints(0,Math.min(2,s.codePointCount(0,s.length())))).toUpperCase(Locale.ROOT);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(theme==3?0xff57ffff:Color.WHITE);p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(61);if(p.measureText(initials)>105)p.setTextSize(61*105/p.measureText(initials));
        c.drawText(initials,96,(theme==0?106:96)-(p.ascent()+p.descent())/2,p);return result;
    }
    static void export(Main m,Uri uri,int t){
        Map<String,String> apps=new TreeMap<>();
        for(ResolveInfo r:m.all)apps.put(r.activityInfo.packageName,m.names.get(m.id(r)));
        apps.put(m.getPackageName(),"Themes");
        m.toast("Creando "+apps.size()+" iconos…");
        new Thread(()->{
            try{
                String dir=m.keys[t]+"/", title="Themes "+m.keys[t];
                Bitmap[] frames={m.read(dir+"marco0.png",1),m.read(dir+"marco1.png",1)};
                File temp=File.createTempFile("icons",".zip",m.getCacheDir());
                try{
                    Bitmap preview=Bitmap.createScaledBitmap(m.read(dir+"fondo.jpg",1),540,1206,true).copy(Bitmap.Config.ARGB_8888,true);
                    Canvas c=new Canvas(preview);
                    try(ZipOutputStream z=new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(temp)))){
                        int i=0;
                        for(Map.Entry<String,String> app:apps.entrySet()){
                            Bitmap icon=draw(m,t,app.getKey(),app.getValue(),frames);
                            z.putNextEntry(new ZipEntry(app.getKey()+".png"));
                            icon.compress(Bitmap.CompressFormat.PNG,100,z);z.closeEntry();
                            if(i<16){int x=28+i%4*125,y=640+i/4*126;c.drawBitmap(icon,null,new Rect(x,y,x+108,y+108),null);i++;}
                        }
                    }
                    try(ZipOutputStream z=new ZipOutputStream(new BufferedOutputStream(m.getContentResolver().openOutputStream(uri,"wt")))){
                        z.putNextEntry(new ZipEntry("description.xml"));
                        String xml="<?xml version='1.0' encoding='UTF-8'?><HwTheme><title>"+title+"</title><title-cn>"+title+"</title-cn><author>Eduarcito</author><designer>Eduarcito</designer><version>12.0."+System.currentTimeMillis()/1000+"</version><font>Default</font><font-cn>Default</font-cn></HwTheme>";
                        z.write(xml.getBytes("UTF-8"));z.closeEntry();
                        z.putNextEntry(new ZipEntry("icons"));
                        try(InputStream in=new FileInputStream(temp)){
                            byte[] buf=new byte[32768];int count;
                            while((count=in.read(buf))!=-1)z.write(buf,0,count);
                        }
                        z.closeEntry();z.putNextEntry(new ZipEntry("preview/preview_icons_0.jpg"));
                        preview.compress(Bitmap.CompressFormat.JPEG,92,z);z.closeEntry();
                        z.putNextEntry(new ZipEntry("preview/icon_small.jpg"));
                        Bitmap.createScaledBitmap(preview,180,402,true).compress(Bitmap.CompressFormat.JPEG,90,z);z.closeEntry();
                        z.putNextEntry(new ZipEntry("unlock/theme.xml"));z.write("<HWTheme />".getBytes("UTF-8"));z.closeEntry();
                    }
                }finally{temp.delete();}
                m.runOnUiThread(()->m.toast("Archivo .hnt guardado. Copia a Honor/Themes y revisa Temas → Yo → Mis descargas."));
            }catch(Exception e){m.runOnUiThread(()->m.toast("No se pudo exportar. Prueba guardarlo en Descargas."));}
        }).start();
    }
}

