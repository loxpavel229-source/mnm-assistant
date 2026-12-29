package com.mnm.assistant;
import android.content.Context;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
public final class CatalogStore {
 private static final String URL_STRING="https://api.hearthstonejson.com/v1/latest/ruRU/cards.json";
 private static final int LIMIT=64*1024*1024;
 private final File cache;
 public CatalogStore(Context context){cache=new File(context.getFilesDir(),"cards-ru.json");}
 private byte[] read(InputStream input)throws IOException{
 try(InputStream in=input;ByteArrayOutputStream out=new ByteArrayOutputStream()){
 byte[] b=new byte[16384];int n;while((n=in.read(b))!=-1){if(out.size()+n>LIMIT)throw new IOException("Catalog too large");out.write(b,0,n);}return out.toByteArray();}
 }
 public CardCatalog load()throws Exception{return new CardCatalog(new String(read(new FileInputStream(cache)),StandardCharsets.UTF_8));}
 // Call from a background thread.
 public CardCatalog refresh()throws Exception{
 HttpURLConnection c=(HttpURLConnection)new URL(URL_STRING).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(30000);
 byte[] bytes;try{if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());bytes=read(c.getInputStream());}finally{c.disconnect();}
 CardCatalog catalog=new CardCatalog(new String(bytes,StandardCharsets.UTF_8));if(catalog.size()==0)throw new IOException("Empty catalog");
 android.util.AtomicFile file=new android.util.AtomicFile(cache);FileOutputStream out=file.startWrite();try{out.write(bytes);file.finishWrite(out);}catch(IOException e){file.failWrite(out);throw e;}return catalog;
 }
}
