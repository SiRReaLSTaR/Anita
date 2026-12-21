package com.white.anita;

import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class LocalScreenshots {
    private static final String STORE="anita_own_screenshot";
    private static final String LAST="last_capture";

    static void save(Context context,Bitmap bitmap) throws IOException {
        ContentResolver media=context.getContentResolver();
        ContentValues meta=new ContentValues();
        String time=new SimpleDateFormat("yyyyMMdd-HHmmss-SSS",Locale.ROOT).format(new Date());
        meta.put(MediaStore.Images.Media.DISPLAY_NAME,"ANITA-"+time+".png");
        meta.put(MediaStore.Images.Media.MIME_TYPE,"image/png");
        meta.put(MediaStore.Images.Media.RELATIVE_PATH,Environment.DIRECTORY_PICTURES+"/Screenshots");
        meta.put(MediaStore.Images.Media.IS_PENDING,1);
        Uri link=media.insert(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),meta);
        if(link==null)throw new IOException("Insert failed");
        boolean published=false;
        try{
            try(OutputStream out=media.openOutputStream(link)){
                if(out==null||!bitmap.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException("Save failed");
            }
            ContentValues ready=new ContentValues();
            ready.put(MediaStore.Images.Media.IS_PENDING,0);
            if(media.update(link,ready,null,null)==0)throw new IOException("Publish failed");
            published=true;
            context.getSharedPreferences(STORE,Context.MODE_PRIVATE).edit().putString(LAST,link.toString()).apply();
        }finally{
            if(!published)try{media.delete(link,null,null);}catch(RuntimeException ignored){}
        }
    }

    static String share(Context context){
        String value=context.getSharedPreferences(STORE,Context.MODE_PRIVATE).getString(LAST,null);
        if(value==null)return "Önce Tül’den yeni bir ekran görüntüsü al.";
        Uri link=Uri.parse(value);
        if(!"content".equals(link.getScheme())||!"media".equals(link.getAuthority()))
            return "Paylaşılabilecek bir ekran görüntüsü bulunamadı.";
        try(AssetFileDescriptor ready=context.getContentResolver().openAssetFileDescriptor(link,"r")){
            if(ready==null)return "Son ekran görüntüsü bulunamadı. Yenisini al.";
        }catch(IOException|SecurityException e){return "Son ekran görüntüsü bulunamadı. Yenisini al.";}
        Intent share=new Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM,link)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        share.setClipData(ClipData.newUri(context.getContentResolver(),"ANITA ekran görüntüsü",link));
        Intent chooser=Intent.createChooser(share,"Ekran görüntüsünü paylaş")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try{context.startActivity(chooser);return null;}
        catch(ActivityNotFoundException|SecurityException e){return "Android paylaşım menüsü açılamadı.";}
    }
}
