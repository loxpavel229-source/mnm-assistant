package com.mnm.assistant;
import org.json.*;
import java.util.*;
public final class BuildRules {
 public static final class Rule {
 public final String name,patch,source,explanation;
 public final Set<String> required;
 Rule(JSONObject o)throws JSONException{
 name=o.getString("name");patch=o.getString("patch");source=o.getString("source");explanation=o.getString("explanation");
 Set<String> ids=new HashSet<>();JSONArray a=o.getJSONArray("required");for(int i=0;i<a.length();i++)ids.add(a.getString(i));
 if(ids.size()<2||patch.trim().isEmpty()||source.trim().isEmpty())throw new JSONException("Incomplete build rule");
 required=Collections.unmodifiableSet(ids);
 }
 }
 private final List<Rule> rules=new ArrayList<>();
 public BuildRules(String json)throws JSONException{
 JSONArray a=new JSONArray(json);for(int i=0;i<a.length();i++)rules.add(new Rule(a.getJSONObject(i)));
 }
 public List<Rule> matches(List<CardCatalog.Card> board,String patch){
 Set<String> ids=new HashSet<>();for(CardCatalog.Card c:board)if(c!=null)ids.add(c.id);
 List<Rule> result=new ArrayList<>();for(Rule r:rules)if(r.patch.equals(patch)&&ids.containsAll(r.required))result.add(r);
 return Collections.unmodifiableList(result);
 }
}
