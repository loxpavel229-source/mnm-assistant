package com.mnm.assistant;
import java.util.*;
public final class SynergySummary {
 private SynergySummary(){}
 public static Map<String,Integer> tribes(List<CardCatalog.Card> board){
 Map<String,Integer> counts=new TreeMap<>();
 for(CardCatalog.Card c:board){
 if(c==null||c.race==null||c.race.isEmpty()||"INVALID".equals(c.race)||"ALL".equals(c.race))continue;
 counts.put(c.race,counts.getOrDefault(c.race,0)+1);
 }
 return Collections.unmodifiableMap(counts);
 }
 public static List<String> mechanics(CardCatalog.Card card){
 if(card==null)return Collections.emptyList();
 String t=card.text.toLowerCase(Locale.ROOT).replaceAll("<[^>]*>","");
 List<String> result=new ArrayList<>();
 String[][] keys={{"Боевой клич","боевой клич"},{"Предсмертный хрип","предсмертный хрип"},{"Божественный щит","божественный щит"},{"Провокация","провокация"},{"Возрождение","возрождение"},{"Месть","месть"},{"Магнетизм","магнетизм"}};
 for(String[] k:keys)if(t.contains(k[1]))result.add(k[0]);
 return Collections.unmodifiableList(result);
 }
}
