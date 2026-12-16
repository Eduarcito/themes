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
    void wall(String dir){
        new AlertDialog.Builder(this).setTitle("¿Dónde aplicar el fondo?").setItems(
            new String[]{"Inicio","Bloqueo","Ambas pantallas"},(d,index)->new Thread(()->{
                try(InputStream in=getAssets().open(dir+"fondo.jpg")){
                    WallpaperManager.getInstance(this).setStream(in,null,false,index+1);
                    runOnUiThread(()->toast("Fondo aplicado"));
                }catch(Exception e){runOnUiThread(()->toast("No se pudo aplicar. Prueba desde Galería con el JPG."));}
            }).start()).show();
    }

    final ArrayList<ResolveInfo> all=new ArrayList<>(), shown=new ArrayList<>();
    final HashMap<String,String> names=new HashMap<>();
    final android.util.LruCache<String,Bitmap> cache=new android.util.LruCache<>(96);
    Set<String> favorites;
    Bitmap[] frames=new Bitmap[2];
    GridView grid;
    EditText query;
    ImageView background;
    TextView themeButton,homeButton;
    PackageManager pm;
    SharedPreferences prefs;
    String id(ResolveInfo r){return r.activityInfo.packageName+"/"+r.activityInfo.name;}
    boolean isHome(){
        if(Build.VERSION.SDK_INT>=29){
            android.app.role.RoleManager roles=getSystemService(android.app.role.RoleManager.class);
            if(roles!=null&&roles.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME))
                return roles.isRoleHeld(android.app.role.RoleManager.ROLE_HOME);
        }
        ResolveInfo r=pm.resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),PackageManager.MATCH_DEFAULT_ONLY);
        return r!=null&&r.activityInfo!=null&&getPackageName().equals(r.activityInfo.packageName);
    }
    void settings(){
        try{startActivity(new Intent(android.provider.Settings.ACTION_HOME_SETTINGS));}
        catch(ActivityNotFoundException e){toast("Busca Aplicaciones predeterminadas en Ajustes.");}
    }
    void defaultHome(){
        if(Build.VERSION.SDK_INT>=29){
            android.app.role.RoleManager rm=getSystemService(android.app.role.RoleManager.class);
            if(rm!=null&&rm.isRoleAvailable(android.app.role.RoleManager.ROLE_HOME)&&!isHome()){
                try{startActivityForResult(rm.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME),7);return;}
                catch(ActivityNotFoundException ignored){}
            }
        }
        settings();
    }
    void apply(int n){
        theme=n;prefs.edit().putInt("selected",n).apply();
        String dir=keys[n]+"/";
        background.setImageBitmap(read(dir+"fondo.jpg",1));
        for(int j=0;j<2;j++)frames[j]=read(dir+"marco"+j+".png",1);
        themeButton.setText(titles[n]+"  ▾");
        cache.evictAll();adapter.notifyDataSetChanged();
    }
    Bitmap badge(ResolveInfo r){
        String key=id(r);
        Bitmap result=cache.get(key);
        if(result!=null)return result;
        result=Artwork.draw(this,theme,r.activityInfo.packageName,names.get(key),frames);
        cache.put(key,result);return result;
    }
    BaseAdapter adapter=new BaseAdapter(){
        public int getCount(){return shown.size();}
        public ResolveInfo getItem(int i){return shown.get(i);}
        public long getItemId(int i){return i;}
        public View getView(int i,View v,ViewGroup parent){
            TextView item=(TextView)v;
            if(item==null){
                item=text("",12,Color.WHITE);item.setSingleLine();item.setGravity(Gravity.CENTER);
                item.setEllipsize(android.text.TextUtils.TruncateAt.END);
                item.setShadowLayer(7,0,2,Color.BLACK);
                item.setCompoundDrawablePadding(dp(3));
            }
            ResolveInfo r=getItem(i);
            BitmapDrawable icon=new BitmapDrawable(getResources(),badge(r));
            icon.setBounds(0,0,dp(64),dp(64));
            item.setCompoundDrawables(null,icon,null,null);
            item.setText((favorites.contains(id(r))?"★ ":"")+names.get(id(r)));
            return item;
        }
    };
    void filter(){
        String s=query.getText().toString().trim().toLowerCase(Locale.ROOT);
        shown.clear();
        for(ResolveInfo r:all)if(names.get(id(r)).toLowerCase(Locale.ROOT).contains(s))shown.add(r);
        shown.sort(Comparator.comparing(r->!favorites.contains(id(r))));
        adapter.notifyDataSetChanged();grid.setSelection(0);
    }
    protected void onResume(){
        super.onResume();homeButton.setText("Opciones");
        all.clear();names.clear();
        for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
            if(!r.activityInfo.exported||getPackageName().equals(r.activityInfo.packageName)||names.containsKey(id(r)))continue;
            all.add(r);names.put(id(r),r.loadLabel(pm).toString());
        }
        all.sort(Comparator.comparing(r->names.get(id(r)),String.CASE_INSENSITIVE_ORDER));
        filter();
    }
    void export(){
        new AlertDialog.Builder(this).setTitle("Iconos para HONOR · Prueba")
            .setMessage("Se guardará un .hnt con los nombres de paquete de tus apps. Mantenlo privado. Prueba guardarlo en Honor/Themes o en Descargas para copiarlo por USB. Abre Temas → Yo → Mis descargas o Personalizar → Iconos. La compatibilidad depende del teléfono.")
            .setNegativeButton("Cancelar",null).setPositiveButton("Guardar .hnt",(d,i)->{
                prefs.edit().putInt("export",theme).apply();
                Intent pick=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/octet-stream").putExtra(Intent.EXTRA_TITLE,"Themes_"+keys[theme]+".hnt");
                try{startActivityForResult(pick,40);}catch(ActivityNotFoundException e){toast("No hay selector de archivos disponible.");}
            }).show();
    }
    protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(code==40&&result==RESULT_OK&&data!=null&&data.getData()!=null){
            android.net.Uri uri=data.getData();
            grid.post(()->Artwork.export(this,uri,prefs.getInt("export",theme)));
        }
    }
    void options(){
        new AlertDialog.Builder(this).setTitle("Opciones").setItems(new String[]{
            "Elegir pantalla de inicio","Aplicar fondo al sistema","Cómo ordenar las apps","Licencia Lucide","Buscar actualizaciones","Avisos de actualizaciones"},(d,i)->{
            if(i==0)settings();
            if(i==4)Updates.foreground(this,true);
            if(i==5)startActivity(new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName()));
            if(i==1)wall(keys[theme]+"/");
            if(i==2)toast("Mantén pulsada una app para añadirla o quitarla de favoritos.");
            if(i==3)try(Scanner sc=new Scanner(getAssets().open("LICENSE-lucide"))){
                new AlertDialog.Builder(this).setMessage(sc.useDelimiter("\\A").next()).setPositiveButton("Cerrar",null).show();
            }catch(IOException e){toast(e.getMessage());}
        }).show();
    }
    void themes(){
        ArrayAdapter<String> choices=new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,titles){
            public View getView(int i,View v,ViewGroup p){
                TextView line=(TextView)super.getView(i,v,p);
                BitmapDrawable icon=new BitmapDrawable(getResources(),read(keys[i]+"/camera.png",1));
                icon.setBounds(0,0,dp(44),dp(44));line.setCompoundDrawables(icon,null,null,null);
                line.setCompoundDrawablePadding(dp(14));line.setText(titles[i]+(i==theme?"   ✓":""));return line;
            }
        };
        new AlertDialog.Builder(this).setTitle("Aplicar a todas las apps").setAdapter(choices,(d,i)->apply(i))
            .setNegativeButton("Cancelar",null).setNeutralButton("Opciones",(d,i)->options()).show();
    }
    protected void onNewIntent(Intent intent){super.onNewIntent(intent);reset();if(Updates.ACTION.equals(intent.getAction()))Updates.foreground(this,true);}
    void reset(){
        query.setText("");query.clearFocus();grid.setSelection(0);
        getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(query.getWindowToken(),0);
    }
    void back(){
        if(query.hasFocus()||query.length()>0||grid.getFirstVisiblePosition()>0)reset();
        else if(!isHome())finish();
    }
    @Override public void onBackPressed(){back();}
    public void onCreate(Bundle state){
        super.onCreate(state);pm=getPackageManager();prefs=getPreferences(0);
        favorites=new HashSet<>(prefs.getStringSet("stars",Collections.emptySet()));
        FrameLayout root=new FrameLayout(this);background=new ImageView(this);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);root.addView(background,-1,-1);
        LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
        page.setFocusableInTouchMode(true);
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x37051020,0x66051020,0xdd050d1b}));
        root.addView(page,-1,-1);
        page.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(dp(10)+i.getSystemWindowInsetLeft(),dp(10)+i.getSystemWindowInsetTop(),dp(10)+i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;
        });
        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER_VERTICAL);
        themeButton=pill("",true);themeButton.setOnClickListener(v->themes());actions.addView(themeButton);
        actions.addView(new Space(this),new LinearLayout.LayoutParams(0,1,1));
        homeButton=pill("Opciones",false);homeButton.setOnClickListener(v->{options();});
        actions.addView(homeButton);page.addView(actions);
        LinearLayout tools=new LinearLayout(this);
        TextView save=pill("Exportar HONOR",false),home=pill("Inicio",false);
        save.setOnClickListener(v->export());home.setOnClickListener(v->{if(isHome())settings();else defaultHome();});
        tools.setGravity(Gravity.CENTER);tools.setPadding(0,dp(6),0,0);tools.addView(save);tools.addView(new Space(this),dp(8),1);tools.addView(home);page.addView(tools);
        TextClock clock=new TextClock(this);clock.setFormat24Hour("HH:mm");clock.setFormat12Hour("h:mm");
        clock.setGravity(Gravity.CENTER);clock.setTextSize(52);clock.setTextColor(Color.WHITE);
        clock.setShadowLayer(9,0,2,Color.BLACK);page.addView(clock,-1,dp(90));
        query=new EditText(this);query.setSingleLine();query.setHint("Buscar aplicaciones");
        query.setTextSize(16);query.setHintTextColor(0xffcbd3e5);query.setTextColor(Color.WHITE);
        query.setPadding(dp(20),0,dp(20),0);
        GradientDrawable g=new GradientDrawable();g.setColor(0xcc151e31);g.setCornerRadius(dp(26));query.setBackground(g);
        page.addView(query,-1,dp(48));
        grid=new GridView(this);grid.setNumColumns(GridView.AUTO_FIT);grid.setColumnWidth(dp(78));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);grid.setVerticalSpacing(dp(8));grid.setPadding(0,dp(12),0,dp(12));
        grid.setAdapter(adapter);page.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        grid.setOnItemClickListener((p,v,i,l)->{
            ActivityInfo a=shown.get(i).activityInfo;
            try{startActivity(Intent.makeMainActivity(new ComponentName(a.packageName,a.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));}
            catch(RuntimeException e){toast("No se pudo abrir esta aplicación.");}
        });
        grid.setOnItemLongClickListener((p,v,i,l)->{
            String key=id(shown.get(i));if(!favorites.remove(key))favorites.add(key);
            prefs.edit().putStringSet("stars",new HashSet<>(favorites)).apply();filter();return true;
        });
        query.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){filter();}
            public void afterTextChanged(android.text.Editable s){}
        });
        if(Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
        apply(prefs.getInt("selected",0));setContentView(root);
        Updates.foreground(this,Updates.ACTION.equals(getIntent().getAction()));
        if(Build.VERSION.SDK_INT>=33&&!prefs.getBoolean("asked",false)){
            prefs.edit().putBoolean("asked",true).apply();
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},45);
        }
    }
}



