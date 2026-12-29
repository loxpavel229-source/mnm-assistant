package com.mnm.assistant;
import android.graphics.*;
import java.io.*;
import java.net.*;
public final class ArtDownloader {
 private ArtDownloader(){}
 // Background thread only. Full artwork is not yet calibrated to the in-game crop.
 public static void fetch(String id,CardCatalog catalog,PortraitSamples samples)throws IOException{
 if(id==null||!id.matches("[A-Za-z0-9_]+")||catalog.get(id)==null)throw new IOException("Unknown card ID");
 HttpURLConnection c=(HttpURLConnection)new URL("https://art.hearthstonejson.com/v1/256x/"+id+".jpg").openConnection();
 c.setConnectTimeout(15000);c.setReadTimeout(15000);
 try{
 if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());
 ByteArrayOutputStream out=new ByteArrayOutputStream();
 try(InputStream in=c.getInputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>1024*1024)throw new IOException("Image too large");out.write(b,0,n);}}
 byte[] bytes=out.toByteArray();BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,opts);
 if(opts.outWidth!=256||opts.outHeight!=256)throw new IOException("Unexpected artwork dimensions");
 Bitmap image=BitmapFactory.decodeByteArray(bytes,0,bytes.length);if(image==null)throw new IOException("Invalid artwork");
 try{samples.save(id,image);}finally{image.recycle();}
 }finally{c.disconnect();}
 }
}
