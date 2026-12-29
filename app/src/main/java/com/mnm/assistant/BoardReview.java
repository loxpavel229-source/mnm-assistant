package com.mnm.assistant;
import java.util.*;
public final class BoardReview {
 private BoardReview(){}
 public static List<String> describe(List<CardCatalog.Card> board){
 List<String> notes=new ArrayList<>();
 for(Map.Entry<String,Integer> e:SynergySummary.tribes(board).entrySet())
 if(e.getValue()>=2)notes.add("Общий тип "+e.getKey()+": "+e.getValue()+" существ. Сам по себе общий тип не гарантирует синергию.");
 Map<String,List<String>> groups=new LinkedHashMap<>();
 for(CardCatalog.Card c:board){if(c==null)continue;for(String m:SynergySummary.mechanics(c))groups.computeIfAbsent(m,k->new ArrayList<>()).add(c.name);}
 for(Map.Entry<String,List<String>> e:groups.entrySet())if(e.getValue().size()>=2)notes.add("Общее упоминание механики "+e.getKey()+": "+String.join(", ",e.getValue())+". Проверьте условия эффектов.");
 if(notes.isEmpty())notes.add("Общие типы и механики не найдены; это не исключает других взаимодействий.");
 return Collections.unmodifiableList(notes);
 }
}
