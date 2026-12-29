package com.mnm.assistant;
import android.content.Context;
import android.graphics.*;
import java.io.*;
public final class PortraitSamples {
 private final File dir;
 public PortraitSamples(Context context){dir=new File(context.getFilesDir(),"portraits");}
 public void save(String id,Bitmap portrait)throws IOException{
 if(id==null||!id.matches("[A-Za-z0-9_]+"))throw new IOException("Invalid card ID");
 if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create sample directory");
 android.util.AtomicFile file=new android.util.AtomicFile(new File(dir,id+".png"));
 FileOutputStream out=file.startWrite();
 try{if(!portrait.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException("Cannot encode portrait");file.finishWrite(out);}catch(IOException e){file.failWrite(out);throw e;}
 }
 public PortraitMatcher load(){
 PortraitMatcher matcher=new PortraitMatcher();File[] files=dir.listFiles();if(files==null)return matcher;
 for(File f:files){String n=f.getName();if(!n.endsWith(".png"))continue;Bitmap b=BitmapFactory.decodeFile(f.getPath());if(b==null)continue;try{matcher.add(n.substring(0,n.length()-4),b);}finally{b.recycle();}}
 return matcher;
 }
 public static Bitmap crop(Bitmap source,Rect bounds){
 Rect r=new Rect(bounds);if(!r.intersect(0,0,source.getWidth(),source.getHeight())||r.isEmpty())throw new IllegalArgumentException("Empty portrait");
 return Bitmap.createBitmap(source,r.left,r.top,r.width(),r.height());
 }
}
