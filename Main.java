package io.github.eduarcito.themes;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class Main extends Activity {
    String[] keys={"navidad","cristal","puntos","neon","sakura","orbita"};
    String[] titles={"Navidad","Liquid Glass","Puntos","Cyberpunk","Sakura","Órbita"};
    String[] icons="phone message-circle camera globe mail music headphones images video map-pin shopping-bag gamepad-2 clock calendar-days settings calculator folder notebook-pen contact book-open sun cloud wallet radio compass scan-line send play heart tv mic search".split(" ");
    String[] labels="Teléfono Chat Cámara Navegador Correo Música Audífonos Fotos Vídeo Mapas Tienda Juegos Reloj Calendario Ajustes Calculadora Archivos Notas Contactos Lectura Clima Nube Cartera Radio Brújula Escáner Enviar Reproducir Favoritos TV Micrófono Buscar".split(" ");
    int theme;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    TextView text(String s,int size,int color){
        TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
        v.setPadding(dp(6),dp(6),dp(6),dp(6));return v;
    }
    TextView pill(String s,boolean active){
        TextView v=text(s,15,active?0xff072524:Color.WHITE);
        GradientDrawable g=new GradientDrawable();g.setColor(active?0xff95eed4:0xff253045);g.setCornerRadius(dp(24));
        v.setBackground(g);v.setGravity(Gravity.CENTER);v.setPadding(dp(16),dp(13),dp(16),dp(13));
        return v;
    }
    Bitmap read(String path,int sample){
        try(InputStream in=getAssets().open(path)){
            BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=sample;
            return BitmapFactory.decodeStream(in,null,o);
        }catch(IOException e){throw new IllegalStateException(e);}
    }
    public void onCreate(Bundle state){
        super.onCreate(state);theme=getPreferences(0).getInt("theme",0);render();
    }
    void render(){
        String dir=keys[theme]+"/";
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xff0c1321);
        scroll.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;
        });
        LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16),dp(12),dp(16),dp(32));scroll.addView(page);
        page.addView(text("THEMES   /   0"+(theme+1)+"   DE   06",12,0xff95eed4));
        TextView heading=text(titles[theme],32,Color.WHITE);heading.setTypeface(Typeface.DEFAULT_BOLD);page.addView(heading);
        HorizontalScrollView row=new HorizontalScrollView(this);
        LinearLayout chips=new LinearLayout(this);row.addView(chips);page.addView(row);
        for(int i=0;i<keys.length;i++){
            final int j=i;TextView b=pill(titles[i],i==theme);
            b.setOnClickListener(v->{theme=j;getPreferences(0).edit().putInt("theme",j).apply();render();});
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.rightMargin=dp(7);chips.addView(b,p);
            if(i==theme)row.post(()->row.scrollTo(Math.max(0,b.getLeft()-dp(60)),0));
        }
        ImageView hero=new ImageView(this);hero.setImageBitmap(read(dir+"fondo.jpg",2));
        hero.setScaleType(ImageView.ScaleType.FIT_CENTER);hero.setContentDescription("Fondo de "+titles[theme]);
        hero.setPadding(0,dp(14),0,dp(14));page.addView(hero,-1,dp(331));
        TextView apply=pill("Aplicar fondo",true);apply.setOnClickListener(v->wall(dir));page.addView(apply);
        page.addView(text("Accesos directos",22,Color.WHITE));
        page.addView(text("Toca un icono y elige la app que abrirá. El original se conserva.",14,0xffbdcce1));
        for(int i=0;i<icons.length;i+=4){
            LinearLayout line=new LinearLayout(this);page.addView(line);
            for(int j=i;j<i+4;j++){
                final int k=j; Bitmap bmp=read(dir+icons[j]+".png",1);
                ImageView v=new ImageView(this);v.setImageBitmap(bmp);v.setPadding(6,6,6,6);
                v.setContentDescription(labels[j]);v.setOnClickListener(x->choose(bmp,keys[theme]+k));
                line.addView(v,new LinearLayout.LayoutParams(0,dp(78),1));
            }
        }
        page.addView(text("Iconos de Lucide · Ver licencia",14,0xff95eed4));
        page.getChildAt(page.getChildCount()-1).setOnClickListener(v->{
            try(Scanner sc=new Scanner(getAssets().open("LICENSE-lucide"))){
                new AlertDialog.Builder(this).setMessage(sc.useDelimiter("\\A").next()).setPositiveButton("Cerrar",null).show();
            }catch(IOException e){toast(e.getMessage());}
        });
        setContentView(scroll);
    }
    void wall(String dir){
        new AlertDialog.Builder(this).setTitle("¿Dónde aplicar el fondo?").setItems(
            new String[]{"Inicio","Bloqueo","Ambas pantallas"},(d,index)->new Thread(()->{
                try(InputStream in=getAssets().open(dir+"fondo.jpg")){
                    WallpaperManager.getInstance(this).setStream(in,null,false,index+1);
                    runOnUiThread(()->toast("Fondo aplicado"));
                }catch(Exception e){runOnUiThread(()->toast("No se pudo aplicar. Prueba desde Galería con el JPG."));}
            }).start()).show();
    }
    void choose(Bitmap bmp,String key){
        ShortcutManager sm=getSystemService(ShortcutManager.class);
        if(!sm.isRequestPinShortcutSupported()){toast("Tu pantalla de inicio no admite fijar accesos. Usa los PNG con un lanzador compatible.");return;}
        PackageManager pm=getPackageManager();
        List<ResolveInfo> apps=new ArrayList<>(pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        apps.removeIf(r->!r.activityInfo.exported||r.activityInfo.packageName.equals(getPackageName()));
        apps.sort(new ResolveInfo.DisplayNameComparator(pm));
        String[] names=new String[apps.size()];
        for(int i=0;i<names.length;i++)names[i]=apps.get(i).loadLabel(pm).toString();
        new AlertDialog.Builder(this).setTitle("Elige una aplicación").setItems(names,(d,i)->{
            ActivityInfo a=apps.get(i).activityInfo;
            Intent target=Intent.makeMainActivity(new ComponentName(a.packageName,a.name));
            try{
                ShortcutInfo item=new ShortcutInfo.Builder(this,key+"-"+a.name).setShortLabel(names[i])
                    .setIcon(Icon.createWithBitmap(bmp)).setIntent(target).build();
                if(!sm.requestPinShortcut(item,null))toast("El lanzador rechazó la solicitud.");
            }catch(RuntimeException e){toast("No se pudo añadir el acceso en este dispositivo.");}
        }).show();
    }
}
