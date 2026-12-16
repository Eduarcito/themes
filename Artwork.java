package io.github.eduarcito.themes;
import android.graphics.*;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import java.io.*;
import java.util.*;
import java.util.zip.*;

final class Artwork {
    // Three stops for shadows, midtones and highlights. Keep brand hues in the mix.
    static final int[][] palette={
        {0x072e2b,0xb82735,0xffefc4},{0x172970,0x77caff,0xffffff},
        {0x090909,0x808080,0xffffff},{0x10072e,0xea12b8,0x6cffff},
        {0x320f37,0xdb5385,0xffebd9},{0x041141,0x166dec,0xbdfaff}
    };
    static Bitmap draw(Main m,int t,ResolveInfo app){
        android.graphics.drawable.Drawable d=app==null?m.getApplicationInfo().loadIcon(m.pm):app.loadIcon(m.pm);
        d=d.mutate();
        Bitmap out=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(out);
        d.setBounds(5,5,187,187);d.draw(c);
        int[] pixels=new int[192*192];out.getPixels(pixels,0,192,0,0,192,192);
        int[] colors=palette[t];
        float mix=t==2?1f:t==3?.74f:.56f;
        for(int i=0;i<pixels.length;i++){
            int rgb=pixels[i],a=rgb>>>24;if(a==0)continue;
            int r=Color.red(rgb),g=Color.green(rgb),b=Color.blue(rgb);
            float value=(r*.299f+g*.587f+b*.114f)/255f;
            if(t==2)value=Math.min(1,Math.max(0,(value-.5f)*1.24f+.5f));
            float level=value*2;int j=level>=1?1:0;float f=level-j;
            int tint=0;
            for(int k=0;k<=16;k+=8){
                float mapped=((colors[j]>>k)&255)*(1-f)+((colors[j+1]>>k)&255)*f;
                tint|=Math.round(mapped*mix+((rgb>>k)&255)*(1-mix))<<k;
            }
            pixels[i]=(a<<24)|tint;
        }
        out.setPixels(pixels,0,192,0,0,192,192);
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        if(t==0){
            // Santa hat sits on the upper edge; leave the centre of the mark visible.
            c.save();c.rotate(-18,49,30);p.setColor(0xffe32140);
            Path hat=new Path();hat.moveTo(15,39);hat.quadTo(44,-15,88,28);hat.quadTo(66,18,69,42);hat.close();
            c.drawPath(hat,p);p.setColor(Color.WHITE);c.drawRoundRect(11,34,74,48,7,7,p);c.drawCircle(87,29,8,p);c.restore();
            c.save();c.translate(152,149);p.setStrokeWidth(4);p.setColor(0xffffdc8d);
            for(int j=0;j<3;j++){c.drawLine(-16,0,16,0,p);c.rotate(60);}c.restore();
        }else if(t==1){
            p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
            p.setShader(new LinearGradient(45,8,100,144,new int[]{0xc0ffffff,0x07ffffff,0x49adfaff},null,Shader.TileMode.CLAMP));
            c.drawOval(-38,-45,214,91,p);
        }else if(t==2){
            p.setColor(0xffff302a);c.drawCircle(151,36,11,p);
        }else if(t==3){
            p.setStrokeWidth(5);p.setColor(0xff24ffff);c.drawLine(20,53,52,21,p);c.drawLine(52,21,88,21,p);
            p.setColor(0xffff37cb);c.drawLine(172,139,140,171,p);c.drawLine(140,171,104,171,p);
        }else if(t==4){
            c.translate(150,39);p.setColor(0xffffc9db);
            for(int j=0;j<5;j++){c.drawOval(-7,-22,7,0,p);c.rotate(72);}
            p.setColor(0xffff9865);c.drawCircle(0,0,5,p);
        }else{
            c.rotate(-37,96,96);p.setColor(0xff89efff);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);
            c.drawArc(-9,54,201,138,16,148,false,p);p.setStyle(Paint.Style.FILL);c.drawCircle(181,121,7,p);
        }
        return out;
    }
    static void export(Main m,Uri uri,int t,boolean zip,boolean direct){
        if(m.creating){m.toast("Ya se están preparando los iconos.");return;}
        m.creating=true;
        final boolean alt=direct&&m.prefs.getBoolean("legacy",false);
        Map<String,ResolveInfo> apps=new TreeMap<>();
        for(ResolveInfo r:m.all)apps.putIfAbsent(r.activityInfo.packageName,r);
        apps.put(m.getPackageName(),null);
        m.toast("Creando "+apps.size()+" iconos…");
        new Thread(()->{
            try{
                String dir=m.keys[t]+"/", title="Themes "+m.keys[t]+(alt?" Classic":"");

                File temp=File.createTempFile("icons",".zip",m.getCacheDir());
                File hnt=null;
                try{
                    if(direct)hnt=File.createTempFile("export",".hnt",m.getCacheDir());
                    Bitmap preview=Bitmap.createScaledBitmap(m.read(dir+"fondo.jpg",1),720,1280,true).copy(Bitmap.Config.ARGB_8888,true);
                    Canvas c=new Canvas(preview);
                    try(ZipOutputStream z=new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(temp)))){
                        int i=0;
                        for(Map.Entry<String,ResolveInfo> app:apps.entrySet()){
                            Bitmap icon=draw(m,t,app.getValue());
                            z.putNextEntry(new ZipEntry(app.getKey()+".png"));
                            icon.compress(Bitmap.CompressFormat.PNG,100,z);z.closeEntry();
                            if(i<16){int x=40+i%4*165,y=592+i/4*164;c.drawBitmap(icon,null,new Rect(x,y,x+146,y+146),null);i++;}
                        }
                    }
                    if(zip){
                        try(InputStream in=new FileInputStream(temp);OutputStream dest=m.getContentResolver().openOutputStream(uri,"wt")){
                            byte[] buf=new byte[32768];int n;
                            while((n=in.read(buf))!=-1)dest.write(buf,0,n);
                        }
                    }else try(ZipOutputStream z=new ZipOutputStream(new BufferedOutputStream(direct?new FileOutputStream(hnt):m.getContentResolver().openOutputStream(uri,"wt")))){
                        ZipEntry directory=new ZipEntry("preview/");
                        directory.setMethod(ZipEntry.STORED);directory.setSize(0);directory.setCompressedSize(0);directory.setCrc(0);
                        z.putNextEntry(directory);z.closeEntry();
                        for(String name:new String[]{"preview_icons_0.jpg","icon_small.jpg","preview_unlock_0.jpg","cover.jpg"}){
                            z.putNextEntry(new ZipEntry("preview/"+name));
                            if(!preview.compress(Bitmap.CompressFormat.JPEG,92,z))throw new IOException();
                            z.closeEntry();
                        }
                        z.putNextEntry(new ZipEntry("description.xml"));
                        String xml="<?xml version='1.0' encoding='UTF-8'?><HwTheme>"+(alt?"":"<formatType>91</formatType>")+"<title>"+title+"</title><title-cn>"+title+"</title-cn><author>Eduarcito</author><designer>Eduarcito</designer><version>12.0."+System.currentTimeMillis()/1000+"</version><font>Default</font><font-cn>Default</font-cn></HwTheme>";
                        z.write(xml.getBytes("UTF-8"));z.closeEntry();
                        z.putNextEntry(new ZipEntry("icons"));
                        try(InputStream in=new FileInputStream(temp)){
                            byte[] buf=new byte[32768];int count;
                            while((count=in.read(buf))!=-1)z.write(buf,0,count);
                        }
                        z.closeEntry();
                    }
                    if(direct){
                        Uri file=Honor.save(m,uri,m.keys[t],alt,hnt);
                        m.runOnUiThread(()->Honor.open(m,file,m.keys[t],alt));return;
                    }
                }finally{temp.delete();if(hnt!=null)hnt.delete();}
                m.runOnUiThread(()->m.toast(zip?"ZIP de iconos guardado.":"Archivo .hnt guardado. Copia a Honor/Themes y revisa Temas → Yo → Mis descargas."));
            }catch(Exception e){
                if(direct)m.prefs.edit().remove(Honor.TREE).apply();
                m.runOnUiThread(()->m.toast(direct?"No se pudo guardar. Pulsa Aplicar para elegir la carpeta otra vez.":"No se pudo exportar. Prueba guardarlo en Descargas."));
            }finally{m.runOnUiThread(()->m.creating=false);}
        }).start();
    }
}

