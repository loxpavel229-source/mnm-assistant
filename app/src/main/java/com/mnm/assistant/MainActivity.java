package com.mnm.assistant;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle state) {
 super.onCreate(state);
 LinearLayout root = new LinearLayout(this);
 root.setOrientation(1); root.setPadding(32,64,32,32); root.setBackgroundColor(Color.rgb(20,23,30));
 TextView title = new TextView(this); title.setText("MNM Assistant"); title.setTextSize(30); title.setTextColor(Color.WHITE); root.addView(title);
 TextView subtitle = new TextView(this); subtitle.setText("Battlegrounds • Прототип 0.1\n\nПервый этап: проверка установки приложения.\nРаспознавание карт и рекомендации ещё не подключены."); subtitle.setTextSize(18); subtitle.setTextColor(Color.LTGRAY); root.addView(subtitle);
 setContentView(root);
 }
}
