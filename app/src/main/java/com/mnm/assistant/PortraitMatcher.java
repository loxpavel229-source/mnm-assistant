package com.mnm.assistant;
import android.graphics.Bitmap;
import java.util.*;
public final class PortraitMatcher {
 private static final int SIDE=24;
 private final Map<String,List<float[]>> references=new HashMap<>();
 public static final class Match {
 public final String id; public final double distance,margin;
 Match(String id,double distance,double margin){this.id=id;this.distance=distance;this.margin=margin;}
 }
 private static float[] features(Bitmap source){
 Bitmap b=Bitmap.createScaledBitmap(source,SIDE,SIDE,true);
 int[] pixels=new int[SIDE*SIDE];b.getPixels(pixels,0,SIDE,0,0,SIDE,SIDE);
 float[] f=new float[pixels.length*3];
 for(int i=0;i<pixels.length;i++){int p=pixels[i];f[i*3]=((p>>16)&255)/255f;f[i*3+1]=((p>>8)&255)/255f;f[i*3+2]=(p&255)/255f;}
 if(b!=source)b.recycle();return f;
 }
 public void add(String id,Bitmap portrait){if(id==null||id.isEmpty()||portrait==null)throw new IllegalArgumentException();references.computeIfAbsent(id,k->new ArrayList<>()).addAll(variants(portrait));}
 public int size(){return references.size();}
 private static List<float[]> variants(Bitmap b){
 List<float[]> result=new ArrayList<>();result.add(features(b));
 for(float scale:new float[]{.90f,.78f})for(float dx:new float[]{-.05f,0,.05f})for(float dy:new float[]{-.05f,0,.05f}){
 int w=Math.max(1,Math.round(b.getWidth()*scale)),h=Math.max(1,Math.round(b.getHeight()*scale));
 int x=Math.max(0,Math.min(b.getWidth()-w,Math.round((b.getWidth()-w)/2f+dx*b.getWidth())));
 int y=Math.max(0,Math.min(b.getHeight()-h,Math.round((b.getHeight()-h)/2f+dy*b.getHeight())));
 Bitmap crop=Bitmap.createBitmap(b,x,y,w,h);try{result.add(features(crop));}finally{if(crop!=b)crop.recycle();}
 }return result;
 }
 private static double distance(float[] a,float[] b){double sum=0,weights=0;
 for(int y=0;y<SIDE;y++)for(int x=0;x<SIDE;x++){
 double nx=(x+.5-SIDE/2.0)/(SIDE/2.0),ny=(y+.5-SIDE*.43)/(SIDE*.43);
 double w=Math.max(0,1-nx*nx-ny*ny);
 for(int k=0;k<3;k++){int i=(y*SIDE+x)*3+k;double d=a[i]-b[i];sum+=w*d*d;weights+=w;}
 }return Math.sqrt(sum/weights);}
 // Thresholds are provisional and must be calibrated against real screenshots.
 public Match match(Bitmap portrait){
 Match m=nearest(portrait);return m!=null&&m.distance<=.15&&m.margin>=.025?m:null;
 }
 public Match nearest(Bitmap portrait){
 if(references.size()<2)return null;
 List<float[]> query=variants(portrait);String id=null;double best=Double.POSITIVE_INFINITY,second=Double.POSITIVE_INFINITY;
 for(Map.Entry<String,List<float[]>> e:references.entrySet()){double d=Double.POSITIVE_INFINITY;for(float[] sample:e.getValue())for(float[] f:query)d=Math.min(d,distance(f,sample));if(d<best){second=best;best=d;id=e.getKey();}else if(d<second)second=d;}
 return id==null?null:new Match(id,best,second-best);
 }
}
