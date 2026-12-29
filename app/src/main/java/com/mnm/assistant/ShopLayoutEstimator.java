package com.mnm.assistant;
import android.graphics.*;
public final class ShopLayoutEstimator {
 public static final class Result {
 public final int slots,recognized; public final double score;
 Result(int slots,int recognized,double score){this.slots=slots;this.recognized=recognized;this.score=score;}
 }
 // Only infer a layout when reference matches provide sufficient evidence.
 public static Result estimate(Bitmap image,PortraitMatcher matcher){
 return estimate(image,matcher,false);
 }
 public static Result estimate(Bitmap image,PortraitMatcher matcher,boolean board){
 if(matcher.size()<2)return null;
 Result best=null;double second=Double.NEGATIVE_INFINITY;
 for(int n=1;n<=7;n++){
 int hits=0;double sum=0;
 for(Rect r:ShopSlots.propose(image.getWidth(),image.getHeight(),n)){
 if(board)r.offset(0,Math.round(image.getHeight()*.25f));
 Bitmap crop=PortraitSamples.crop(image,r);
 try{PortraitMatcher.Match m=matcher.match(crop);if(m!=null){hits++;sum+=1-m.distance;}}finally{if(crop!=image)crop.recycle();}
 }
 double score=sum-.45*(n-hits);
 if(best==null||score>best.score){if(best!=null)second=best.score;best=new Result(n,hits,score);}else second=Math.max(second,score);
 }
 return best!=null&&best.recognized>=2&&best.recognized*2>=best.slots&&best.score-second>=.25?best:null;
 }
 private ShopLayoutEstimator(){}
}
