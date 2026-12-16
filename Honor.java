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
    static Uri save(Main m,Uri tree,String key,File archive)throws IOException{
        ContentResolver cr=m.getContentResolver();
        String pref="created:"+tree+":"+key;
        Uri parent=DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));
        String previous=m.prefs.getString(pref,null);
        Uri file=previous==null?null:Uri.parse(previous);
        if(file!=null){
            try(android.database.Cursor c=cr.query(file,new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
                if(c==null||!c.moveToFirst()||!c.getString(0).equals(m.prefs.getString(pref+":name","")))file=null;
            }
        }
        if(file==null)file=DocumentsContract.createDocument(cr,parent,"application/octet-stream","Themes_"+key+".hnt");
        if(file==null)throw new IOException();
        try(InputStream in=new FileInputStream(archive);OutputStream out=cr.openOutputStream(file,"wt")){
            if(out==null)throw new IOException();
            byte[] buffer=new byte[32768];int count;
            while((count=in.read(buffer))!=-1)out.write(buffer,0,count);
        }
        try(android.database.Cursor c=cr.query(file,new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
            if(c!=null&&c.moveToFirst())m.prefs.edit().putString(pref,file.toString()).putString(pref+":name",c.getString(0)).apply();
        }
        return file;
    }
    static void open(Main m,Uri file,String key){
        if(m.isFinishing()||m.isDestroyed())return;
        if(!m.hasWindowFocus()){
            m.toast("Archivo guardado en HONOR/Themes. Abre Temas de HONOR.");return;
        }
        String pkg=PKG;
        Intent launch=m.pm.getLaunchIntentForPackage(pkg);
        for(String type:new String[]{"application/vnd.hihonor.theme","application/x-hnt","application/octet-stream","application/zip",null}){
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

