package io.github.eduarcito.themes;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.provider.DocumentsContract;
import java.io.*;

final class Honor {
    static final int PICK=42;
    static final String PKG="com.hihonor.android.thememanager";
    static final String DOCS="com.android.externalstorage.documents";
    static final String TREE="honorFolder";
    static final int RW=Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    static void mode(Main m){
        boolean alt=m.prefs.getBoolean("legacy",false);
        String last=m.prefs.getString("lastSaved","Aún sin archivo verificado");
        new AlertDialog.Builder(m).setTitle("Compatibilidad con HONOR")
            .setMessage("Último guardado: "+last+"\n\nModo actual: "+(alt?"HWT":"HNT")+"\nElige un formato para volver a guardar y abrir Temas. Busca el conjunto en Personalizar → Iconos. Si sigue sin aparecer, reinicia el teléfono y revisa Mis descargas. Solo HONOR puede confirmar la importación.")
            .setPositiveButton("Usar HNT",(d,w)->{m.prefs.edit().putBoolean("legacy",false).apply();apply(m);})
            .setNegativeButton("Usar HWT",(d,w)->{m.prefs.edit().putBoolean("legacy",true).apply();apply(m);})
            .setNeutralButton("Cerrar",null).show();
    }
    static void apply(Main m){
        String tree=m.prefs.getString(TREE,null);
        if(tree==null)choose(m);
        else Artwork.export(m,Uri.parse(tree),m.theme,false,true);
    }
    static void choose(Main m){
        new AlertDialog.Builder(m).setTitle("Conectar con Temas de HONOR")
            .setMessage("Selecciona la carpeta HONOR → Themes del almacenamiento interno y pulsa Usar esta carpeta. Si falta, crea HONOR y dentro Themes. Android recordará el permiso. El archivo contiene los nombres de paquete de tus apps. En Temas aplica solo Iconos. Si tu teléfono no lee esta carpeta, la importación puede fallar.")
            .setNegativeButton("Cancelar",null).setPositiveButton("Elegir carpeta",(d,w)->{
                m.prefs.edit().putInt("requestedTheme",m.theme).apply();
                Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                    .putExtra(DocumentsContract.EXTRA_INITIAL_URI,DocumentsContract.buildDocumentUri(DOCS,"primary:HONOR/Themes"))
                    .addFlags(RW|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION|Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
                try{m.startActivityForResult(pick,PICK);}
                catch(ActivityNotFoundException e){m.toast("Selector no disponible. Usa Opciones → Exportar .hnt.");}
            }).show();
    }
    static void selected(Main m,Uri tree){
        if(!DOCS.equals(tree.getAuthority())||!DocumentsContract.isTreeUri(tree)
                ||!"primary:HONOR/Themes".equalsIgnoreCase(DocumentsContract.getTreeDocumentId(tree))){
            m.toast("Elige HONOR/Themes en la memoria interna. No se guardó nada.");return;
        }
        try{
            m.getContentResolver().takePersistableUriPermission(tree,RW);
            m.prefs.edit().putString(TREE,tree.toString()).apply();
            Artwork.export(m,tree,m.prefs.getInt("requestedTheme",m.theme),false,true);
        }catch(SecurityException e){m.toast("Android no concedió permiso. Usa Opciones → Exportar .hnt.");}
    }
    // Only reuse documents created by this installation. Never claim a pre-existing file by name.
    static Uri save(Main m,Uri tree,String key,boolean alt,File archive)throws IOException{
        ContentResolver cr=m.getContentResolver();
        String pref="created:"+tree+":"+key+(alt?":hwt":"");
        String suffix=alt?".hwt":".hnt";
        Uri parent=DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));
        String previous=m.prefs.getString(pref,null);
        Uri file=previous==null?null:Uri.parse(previous);
        if(file!=null){
            try(android.database.Cursor c=cr.query(file,new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
                if(c==null||!c.moveToFirst()||!c.getString(0).equals(m.prefs.getString(pref+":name","")))file=null;
            }
        }
        if(file==null){
            // Avoid Android's automatic " (1)" suffix on name collisions.
            java.util.Set<String> existing=new java.util.HashSet<>();
            Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));
            try(android.database.Cursor c=cr.query(children,new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
                if(c!=null)while(c.moveToNext())existing.add(c.getString(0).toLowerCase(java.util.Locale.ROOT));
            }
            String stem="Themes_"+key, name=stem+suffix;
            for(int i=2;existing.contains(name.toLowerCase(java.util.Locale.ROOT));i++)name=stem+"_"+i+suffix;
            file=DocumentsContract.createDocument(cr,parent,"application/octet-stream",name);
        }
        if(file==null)throw new IOException();
        try(InputStream in=new FileInputStream(archive);OutputStream out=cr.openOutputStream(file,"wt")){
            if(out==null)throw new IOException();
            byte[] buffer=new byte[32768];int count;
            while((count=in.read(buffer))!=-1)out.write(buffer,0,count);
        }
        try(android.database.Cursor c=cr.query(file,new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
            if(c==null||!c.moveToFirst())throw new IOException();
            String name=c.getString(0);
            if(!name.endsWith(suffix))throw new IOException();
            try(InputStream a=new BufferedInputStream(new FileInputStream(archive));InputStream b=new BufferedInputStream(cr.openInputStream(file))){
                byte[] buf=new byte[32768], other=new byte[32768];
                DataInputStream reader=new DataInputStream(b);
                int n;while((n=a.read(buf))!=-1){
                    reader.readFully(other,0,n);
                    for(int i=0;i<n;i++)if(buf[i]!=other[i])throw new IOException();
                }
                if(reader.read()!=-1)throw new IOException();
            }
            m.prefs.edit().putString(pref,file.toString()).putString(pref+":name",name).putString("lastSaved","HONOR/Themes/"+name).apply();
        }
        return file;
    }
    static void open(Main m,Uri file,String key,boolean alt){
        if(m.isFinishing()||m.isDestroyed())return;
        if(!m.hasWindowFocus()){
            m.toast("Archivo guardado en HONOR/Themes. Abre Temas de HONOR.");return;
        }
        String pkg=PKG;
        Intent launch=m.pm.getLaunchIntentForPackage(pkg);
        // On compatible builds a fresh Themes page starts a local catalogue scan.
        // Only use an exported entry point of the HONOR app, never the home app.
        Intent page=new Intent(Intent.ACTION_MAIN).setClassName(PKG,PKG+".PageActivity")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
        try{
            android.content.pm.ActivityInfo info=m.pm.getActivityInfo(page.getComponent(),0);
            if(info.exported&&info.enabled&&PKG.equals(info.packageName)){
                m.startActivity(page);
                m.toast("Busca Themes "+key+(alt?" Classic":"")+" en Personalizar → Iconos.");
                return;
            }
        }catch(android.content.pm.PackageManager.NameNotFoundException|ActivityNotFoundException|SecurityException ignored){}
        for(String type:new String[]{alt?"application/x-hwt":"application/vnd.hihonor.theme","application/x-hnt","application/octet-stream","application/zip",null}){
            Intent view=new Intent(Intent.ACTION_VIEW).setPackage(pkg).setDataAndType(file,type)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try{
                if(view.resolveActivity(m.pm)!=null){m.startActivity(view);return;}
            }catch(ActivityNotFoundException|SecurityException ignored){}
        }
        if(launch!=null){
            try{
                m.startActivity(launch);
                m.toast("En Yo → Personalizar → Iconos, busca Themes "+key+" y confirma.");
                return;
            }catch(ActivityNotFoundException|SecurityException ignored){}
        }
        new AlertDialog.Builder(m).setTitle("Archivo guardado")
            .setMessage("No se pudo abrir Temas de HONOR. El archivo está en HONOR/Themes. Si tienes Temas, busca Themes "+key+" en Mis descargas.")
            .setPositiveButton("Aceptar",null).show();
    }
}

