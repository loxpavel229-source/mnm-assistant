package com.mnm.assistant;
import org.json.*;
import java.util.*;
public final class CardCatalog {
 public static final class Card {
 public final String id,name,text,race; public final int tier;
 Card(JSONObject o){id=o.optString("id");name=o.optString("name");text=o.optString("text");race=o.optString("race");tier=o.optInt("techLevel",0);}
 }
 private final Map<String,Card> byId=new HashMap<>();
 private final Map<String,List<Card>> byName=new HashMap<>();
 public CardCatalog(String json) throws JSONException {
 JSONArray a=new JSONArray(json);
 for(int i=0;i<a.length();i++){
 JSONObject o=a.optJSONObject(i);if(o==null)continue;
 if(!"MINION".equals(o.optString("type"))||o.optInt("techLevel",0)<=0||!o.optBoolean("isBattlegroundsPoolMinion",false)||o.optBoolean("isBattlegroundsDuosExclusive",false)||o.optInt("battlegroundsNormalDbfId",0)>0)continue;
 Card c=new Card(o);if(c.id.isEmpty()||c.name.isEmpty()||byId.containsKey(c.id))continue;
 byId.put(c.id,c);byName.computeIfAbsent(normalize(c.name),k->new ArrayList<>()).add(c);
 }
 }
 public Card get(String id){return byId.get(id);}
 public List<String> ids(){List<String> ids=new ArrayList<>(byId.keySet());Collections.sort(ids);return ids;}
 public int size(){return byId.size();}
 public List<Card> find(String name){List<Card> result=byName.get(normalize(name));return result==null?Collections.emptyList():Collections.unmodifiableList(result);}
 private static String normalize(String s){return s==null?"":s.toLowerCase(Locale.ROOT).replace('ё','е').replaceAll("\\s+"," ").trim();}
}
