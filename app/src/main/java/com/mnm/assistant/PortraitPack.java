package com.mnm.assistant;
import android.graphics.*;
import java.io.*;
import java.util.zip.*;
public final class PortraitPack {
 private PortraitPack(){}
 public static int importPack(InputStream input,PortraitSamples samples,CardCatalog catalog)throws IOException{
 int saved=0,entries=0;long total=0;
 try(ZipInputStream zip=new ZipInputStream(input)){
 ZipEntry entry;
 while((entry=zip.getNextEntry())!=null){
 if(++entries>5000)throw new IOException("Too many entries");
 ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buffer=new byte[8192];int n;
 while((n=zip.read(buffer))!=-1){total+=n;if(total>128L*1024*1024||out.size()+n>1024*1024)throw new IOException("Pack size limit exceeded");out.write(buffer,0,n);}
 String name=entry.getName();
 if(!entry.isDirectory()&&name.matches("[A-Za-z0-9_]+[.]png")){
 String id=name.substring(0,name.length()-4);
 if(catalog.get(id)!=null){
 byte[] data=out.toByteArray();BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(data,0,data.length,opts);
 if(opts.outWidth>0&&opts.outHeight>0&&opts.outWidth<=512&&opts.outHeight<=512){
 Bitmap b=BitmapFactory.decodeByteArray(data,0,data.length);
 if(b!=null){try{samples.save(id,b);saved++;}finally{b.recycle();}}
 }
 }
 }
 zip.closeEntry();
 }
 }
 return saved;
 }
}
