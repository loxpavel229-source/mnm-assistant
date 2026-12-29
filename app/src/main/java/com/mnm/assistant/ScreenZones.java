package com.mnm.assistant;
import android.graphics.Rect;
public final class ScreenZones {
 public enum Phase { HERO, SHOP, COMBAT }
 public static final String[] HERO_NAMES = {"Герой 1","Герой 2","Герой 3","Герой 4","Типы существ"};
 public static final float[][] HERO = {{.17f,.27f,.32f,.70f},{.34f,.27f,.50f,.70f},{.51f,.27f,.68f,.70f},{.69f,.27f,.85f,.70f},{.39f,.12f,.62f,.19f}};
 public static final String[] SHOP_NAMES = {"Таверна","Наш стол","Золото","Улучшение","Обновление","Заморозка","Таймер","Рука"};
 public static final float[][] SHOP = {{.24f,.24f,.75f,.52f},{.23f,.51f,.75f,.75f},{.75f,.74f,.82f,.86f},{.38f,.06f,.44f,.24f},{.55f,.06f,.61f,.24f},{.61f,.04f,.67f,.21f},{.75f,.44f,.85f,.55f},{.63f,.80f,.83f,1f}};
 public static final String[] COMBAT_NAMES = {"Противник","Наш стол","Рука"};
 public static final float[][] COMBAT = {{.23f,.26f,.75f,.50f},{.23f,.50f,.75f,.75f},{.63f,.80f,.83f,1f}};
 public static Rect rect(float[] zone,int width,int height) {
 return new Rect(Math.round(zone[0]*width),Math.round(zone[1]*height),Math.round(zone[2]*width),Math.round(zone[3]*height));
 }
 private ScreenZones(){}
}
