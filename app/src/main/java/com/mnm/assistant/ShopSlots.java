package com.mnm.assistant;
import android.graphics.Rect;
import java.util.*;
public final class ShopSlots {
 private ShopSlots(){}
 // Approximate centered layout; includes spell slots. Not a card detector.
 public static List<Rect> propose(int width,int height,int count){
 if(width<=0||height<=0||count<1||count>7)throw new IllegalArgumentException("Invalid shop dimensions or slot count");
 float step=Math.min(.085f,.48f/count);
 float half=Math.min(step*.39f,.033f);
 List<Rect> result=new ArrayList<>();
 for(int i=0;i<count;i++){
 float center=.495f+(i-(count-1)/2f)*step;
 result.add(ScreenZones.rect(new float[]{center-half,.285f,center+half,.425f},width,height));
 }
 return result;
 }
}
