package com.mnm.assistant;
import android.content.Context;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public final class BuildCandidateReview {
 private BuildCandidateReview(){}
 public static List<String> review(Context context,List<CardCatalog.Card> board,String patch)throws Exception{
 ByteArrayOutputStream out=new ByteArrayOutputStream();
 try(InputStream in=context.getAssets().open("builds-candidates.json")){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
 JSONArray a=new JSONArray(new String(out.toByteArray(),StandardCharsets.UTF_8));
 Set<String> present=new HashSet<>();for(CardCatalog.Card c:board)if(c!=null)present.add(c.id);
 List<String> result=new ArrayList<>();
 for(int i=0;i<a.length();i++){
 JSONObject o=a.getJSONObject(i);
 if(!"identity_verified".equals(o.optString("status"))||!patch.equals(o.optString("patch")))continue;
 JSONObject ids=o.getJSONObject("verifiedIds");Set<String> expected=new HashSet<>();
 Iterator<String> keys=ids.keys();while(keys.hasNext())expected.add(ids.getString(keys.next()));
 Set<String> matched=new HashSet<>(expected);matched.retainAll(present);
 if(matched.size()<2)continue;
 result.add(o.getString("name")+": "+matched.size()+"/"+expected.size()+" совпадений с примером состава. Не оценка силы. Источник: "+o.getString("source"));
 }
 return result;
 }
}
