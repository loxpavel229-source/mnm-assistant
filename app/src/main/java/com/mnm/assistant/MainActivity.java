package com.mnm.assistant;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.widget.*;
public class MainActivity extends Activity {
 private ImageView preview;
 private TextView status;
 @Override public void onCreate(Bundle state) {
 super.onCreate(state);
 ScrollView scroll = new ScrollView(this);
 LinearLayout root = new LinearLayout(this);
 root.setOrientation(1); root.setPadding(32,64,32,32); root.setBackgroundColor(Color.rgb(20,23,30));
 TextView title = new TextView(this); title.setText("MNM Assistant"); title.setTextSize(30); title.setTextColor(Color.WHITE); root.addView(title);
 status = new TextView(this); status.setText("Battlegrounds • Прототип\nВыберите скриншот игрового поля. Распознавание пока не подключено."); status.setTextSize(18); status.setTextColor(Color.LTGRAY); root.addView(status);
 Button pick = new Button(this); pick.setText("Загрузить скриншот"); root.addView(pick);
 preview = new ImageView(this); preview.setAdjustViewBounds(true); preview.setContentDescription("Игровой скриншот"); root.addView(preview,new LinearLayout.LayoutParams(-1,-2));
 pick.setOnClickListener(v -> { Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,42); });
 scroll.addView(root); setContentView(scroll);
 }
 @Override protected void onActivityResult(int request,int result,Intent data) {
 super.onActivityResult(request,result,data);
 if(request==42 && result==RESULT_OK && data!=null && data.getData()!=null) {
 preview.setImageURI(data.getData()); status.setText("Скриншот загружен. Анализ карт пока недоступен.");
 }
 }
}
