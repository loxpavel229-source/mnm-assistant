package com.mnm.assistant;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.*;
import android.view.View;
import android.widget.*;
public class MainActivity extends Activity {
 private Bitmap screenshot;
 private Bitmap selectedPortrait;
 private float startX,startY;
 private RectF selection;
 private CardCatalog catalog;
 private TextView catalogStatus;
 private EditText query;
 private ZoneView preview;
 private TextView status;
 private Spinner phase;
 @Override public void onCreate(Bundle state) {
 super.onCreate(state);
 ScrollView scroll=new ScrollView(this);
 LinearLayout root=new LinearLayout(this);
 root.setOrientation(1); root.setPadding(24,64,24,32); root.setBackgroundColor(Color.rgb(20,23,30));
 TextView title=new TextView(this); title.setText("MNM Assistant"); title.setTextSize(30); title.setTextColor(Color.WHITE); root.addView(title);
 status=new TextView(this); status.setText("Загрузите скриншот и выберите фазу для проверки зон."); status.setTextColor(Color.LTGRAY); root.addView(status);
 Button pick=new Button(this); pick.setText("Загрузить скриншот"); root.addView(pick);
 phase=new Spinner(this); phase.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Выбор героя","Таверна","Бой"})); root.addView(phase);
 preview=new ZoneView(); root.addView(preview,new LinearLayout.LayoutParams(-1,360));
 phase.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
 public void onItemSelected(AdapterView<?> p,View v,int pos,long id){preview.invalidate();}
 public void onNothingSelected(AdapterView<?> p){}
 });
 pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,42);});
 TextView hint=new TextView(this);hint.setText("Проведите пальцем по портрету на скриншоте, чтобы выделить его.");hint.setTextColor(Color.LTGRAY);root.addView(hint);
 EditText sampleId=new EditText(this);sampleId.setHint("ID карты из каталога");sampleId.setSingleLine(true);root.addView(sampleId);
 Button saveSample=new Button(this);saveSample.setText("Сохранить эталон");root.addView(saveSample);
 Button recognize=new Button(this);recognize.setText("Распознать выделение");root.addView(recognize);
 saveSample.setOnClickListener(v->{try{if(selectedPortrait==null)throw new Exception("Выделите портрет");String id=sampleId.getText().toString().trim();if(catalog==null||catalog.get(id)==null)throw new Exception("Введите существующий ID из каталога");new PortraitSamples(this).saveGameSample(id,selectedPortrait);hint.setText("Эталон сохранён: "+id);}catch(Exception e){hint.setText(e.getMessage());}});
 recognize.setOnClickListener(v->{if(selectedPortrait==null){hint.setText("Выделите портрет");return;}PortraitMatcher matcher=new PortraitSamples(this).load();PortraitMatcher.Match m=matcher.nearest(selectedPortrait);CardCatalog.Card card=m==null||catalog==null?null:catalog.get(m.id);if(m==null){hint.setText("Недостаточно эталонов: "+matcher.size());return;}boolean accepted=m.distance<=.15&&m.margin>=.025;hint.setText((accepted?"Распознано: ":"Отклонено. Ближайший кандидат: ")+(card==null?m.id:card.name)+" ("+m.id+")\n"+String.format(java.util.Locale.US,"Расстояние: %.4f (макс. 0.1500)\nОтрыв: %.4f (мин. 0.0250)",m.distance,m.margin)+"\nЭталонов: "+matcher.size()+"\nРазмер выделения: "+selectedPortrait.getWidth()+" x "+selectedPortrait.getHeight());});
 Button testPortrait=new Button(this);testPortrait.setText("Проверить точность на новом портрете");root.addView(testPortrait);
 testPortrait.setOnClickListener(v->{if(selectedPortrait==null||catalog==null){hint.setText("Выделите новый тестовый портрет и загрузите каталог");return;}String expected=sampleId.getText().toString().trim();if(catalog.get(expected)==null){hint.setText("Укажите правильный ID тестовой карты");return;}new android.app.AlertDialog.Builder(this).setTitle("Независимый тест").setMessage("Этот портрет не должен быть ранее сохранён как эталон. Подтверждаете?").setNegativeButton("Отмена",null).setPositiveButton("Проверить",(d,w)->{PortraitMatcher.Match m=new PortraitSamples(this).load().match(selectedPortrait);android.content.SharedPreferences prefs=getSharedPreferences("recognition_test",MODE_PRIVATE);int total=prefs.getInt("total",0)+1,correct=prefs.getInt("correct",0)+(m!=null&&expected.equals(m.id)?1:0),unknown=prefs.getInt("unknown",0)+(m==null?1:0);prefs.edit().putInt("total",total).putInt("correct",correct).putInt("unknown",unknown).apply();hint.setText("Ожидалось: "+expected+"; результат: "+(m==null?"не распознано":m.id)+"\\nТестов: "+total+"; верно: "+correct+"; ошибок: "+(total-correct-unknown)+"; отказов: "+unknown+"; точность: "+Math.round(100.0*correct/total)+"%");}).show();});
 Button resetTests=new Button(this);resetTests.setText("Сбросить статистику тестов");root.addView(resetTests);resetTests.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setMessage("Удалить накопленные результаты тестов?").setPositiveButton("Сбросить",(d,w)->{getSharedPreferences("recognition_test",MODE_PRIVATE).edit().clear().apply();hint.setText("Статистика сброшена");}).setNegativeButton("Отмена",null).show());
 Spinner slots=new Spinner(this);slots.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"1","2","3","4","5","6","7"}));slots.setSelection(3);root.addView(slots);
 Button autoSlots=new Button(this);autoSlots.setText("Определить число слотов");root.addView(autoSlots);
 autoSlots.setOnClickListener(v->{if(screenshot==null){hint.setText("Загрузите скриншот");return;}Bitmap image=screenshot;autoSlots.setEnabled(false);new Thread(()->{try{ShopLayoutEstimator.Result r=ShopLayoutEstimator.estimate(image,new PortraitSamples(this).load());runOnUiThread(()->{autoSlots.setEnabled(true);if(image!=screenshot)return;if(r==null){hint.setText("Недостаточно уверенности. Выберите число слотов вручную.");return;}slots.setSelection(r.slots-1);hint.setText("Предполагаемое число слотов: "+r.slots+"; совпадений: "+r.recognized);});}catch(Exception e){runOnUiThread(()->{autoSlots.setEnabled(true);hint.setText("Ошибка анализа: "+e.getMessage());});}}).start();});
 Button importPack=new Button(this);importPack.setText("Импорт портретов ZIP");root.addView(importPack);
 importPack.setOnClickListener(v->{if(catalog==null){hint.setText("Сначала загрузите каталог");return;}Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/zip");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,43);});
 Button downloadArt=new Button(this);downloadArt.setText("Загрузить 20 новых портретов");root.addView(downloadArt);
 downloadArt.setOnClickListener(v->{CardCatalog current=catalog;if(current==null){hint.setText("Сначала загрузите каталог");return;}downloadArt.setEnabled(false);new Thread(()->{int ok=0,failed=0;PortraitSamples samples=new PortraitSamples(this);for(String id:current.ids()){if(ok+failed>=20)break;if(!id.matches("[A-Za-z0-9_]+")||new java.io.File(getFilesDir(),"portraits/"+id+".png").isFile())continue;try{ArtDownloader.fetch(id,current,samples);ok++;}catch(Exception e){failed++;}if(failed>=5)break;try{Thread.sleep(350);}catch(InterruptedException e){Thread.currentThread().interrupt();break;}}final int a=ok,b=failed;runOnUiThread(()->{downloadArt.setEnabled(true);hint.setText("Загружено: "+a+"; ошибок: "+b+" (архивные карты возможны)");});}).start();});
 Button scanShop=new Button(this);scanShop.setText("Проверить портреты таверны");root.addView(scanShop);
 scanShop.setOnClickListener(v->{if(screenshot==null){hint.setText("Загрузите скриншот таверны");return;}PortraitMatcher matcher=new PortraitSamples(this).load();StringBuilder report=new StringBuilder();int n=0;for(Rect r:ShopSlots.propose(screenshot.getWidth(),screenshot.getHeight(),slots.getSelectedItemPosition()+1)){Bitmap crop=PortraitSamples.crop(screenshot,r);PortraitMatcher.Match m=matcher.nearest(crop);if(crop!=screenshot)crop.recycle();CardCatalog.Card card=m==null||catalog==null?null:catalog.get(m.id);boolean ok=m!=null&&m.distance<=.15&&m.margin>=.025;report.append(++n).append(": ").append(ok?"Распознано: ":"Отклонено: ").append(m==null?"нет кандидата":card==null?m.id:card.name).append("\n");if(m!=null)report.append(String.format(java.util.Locale.US,"d=%.4f; margin=%.4f\n",m.distance,m.margin));report.append("Рамка: ").append(r.toShortString()).append("\n");}hint.setText(report.toString());});
 EditText boardIds=new EditText(this);boardIds.setHint("ID существ после партии, через пробел");root.addView(boardIds);
 Button addRecognized=new Button(this);addRecognized.setText("Добавить выделенное существо в разбор");root.addView(addRecognized);
 addRecognized.setOnClickListener(v->{if(selectedPortrait==null||catalog==null){hint.setText("Загрузите каталог и выделите портрет");return;}PortraitMatcher.Match m=new PortraitSamples(this).load().match(selectedPortrait);CardCatalog.Card card=m==null?null:catalog.get(m.id);if(card==null){hint.setText("Нет уверенного совпадения");return;}String old=boardIds.getText().toString().trim();if(!old.isEmpty()&&old.split("[,\\s]+").length>=7){hint.setText("Уже добавлено 7 существ");return;}new android.app.AlertDialog.Builder(this).setTitle("Подтвердите распознавание").setMessage(card.name+" — "+card.id).setPositiveButton("Добавить",(d,w)->boardIds.setText(old.isEmpty()?card.id:old+" "+card.id)).setNegativeButton("Отмена",null).show();});
 Button autoBoard=new Button(this);autoBoard.setText("Определить число существ на столе");root.addView(autoBoard);
 autoBoard.setOnClickListener(v->{if(screenshot==null){hint.setText("Загрузите скриншот завершённой партии");return;}Bitmap image=screenshot;autoBoard.setEnabled(false);new Thread(()->{try{ShopLayoutEstimator.Result r=ShopLayoutEstimator.estimate(image,new PortraitSamples(this).load(),true);runOnUiThread(()->{autoBoard.setEnabled(true);if(image!=screenshot)return;if(r==null){hint.setText("Число существ не определено уверенно. Выберите вручную.");return;}slots.setSelection(r.slots-1);hint.setText("Предполагаемое число существ: "+r.slots+"; распознано: "+r.recognized);});}catch(Exception e){runOnUiThread(()->{autoBoard.setEnabled(true);hint.setText("Ошибка: "+e.getMessage());});}}).start();});
 Button scanBoard=new Button(this);scanBoard.setText("Распознать стол завершённой партии");root.addView(scanBoard);
 scanBoard.setOnClickListener(v->{if(screenshot==null||catalog==null){hint.setText("Загрузите скриншот и каталог");return;}Bitmap image=screenshot;CardCatalog current=catalog;int count=slots.getSelectedItemPosition()+1;scanBoard.setEnabled(false);new Thread(()->{try{PortraitMatcher matcher=new PortraitSamples(this).load();StringBuilder ids=new StringBuilder(),report=new StringBuilder();int i=0;for(Rect shop:ShopSlots.propose(image.getWidth(),image.getHeight(),count)){Rect r=new Rect(shop);r.offset(0,Math.round(image.getHeight()*.25f));Bitmap crop=PortraitSamples.crop(image,r);PortraitMatcher.Match m=matcher.match(crop);if(crop!=image)crop.recycle();CardCatalog.Card card=m==null?null:current.get(m.id);report.append(++i).append(": ").append(card==null?"Не распознано":card.name).append("\n");if(card!=null)ids.append(card.id).append(" ");}runOnUiThread(()->{scanBoard.setEnabled(true);if(image!=screenshot)return;new android.app.AlertDialog.Builder(this).setTitle("Проверьте состав: "+count+" слотов").setMessage(report.toString()+"\nНеопознанные существа нужно добавить вручную.").setPositiveButton("Принять",(d,w)->boardIds.setText(ids.toString().trim())).setNegativeButton("Отмена",null).show();});}catch(Exception e){runOnUiThread(()->{scanBoard.setEnabled(true);hint.setText("Ошибка: "+e.getMessage());});}}).start();});
 Button clearBoard=new Button(this);clearBoard.setText("Очистить состав");root.addView(clearBoard);clearBoard.setOnClickListener(v->boardIds.setText(""));
 Button reviewBoard=new Button(this);reviewBoard.setText("Разобрать завершённую партию");root.addView(reviewBoard);
 reviewBoard.setOnClickListener(v->{if(catalog==null){hint.setText("Загрузите каталог");return;}java.util.List<CardCatalog.Card> board=new java.util.ArrayList<>();for(String id:boardIds.getText().toString().trim().split("[,\\s]+")){if(id.isEmpty())continue;CardCatalog.Card card=catalog.get(id);if(card==null){hint.setText("Неизвестный ID: "+id);return;}board.add(card);}if(board.isEmpty()||board.size()>7){hint.setText("Введите от 1 до 7 существ");return;}try{java.util.List<String> notes=new java.util.ArrayList<>(BoardReview.describe(board));notes.addAll(BuildCandidateReview.review(this,board,"37.2.2"));hint.setText(android.text.TextUtils.join("\n\n",notes));}catch(Exception e){hint.setText("Ошибка разбора: "+e.getMessage());}});
 catalogStatus=new TextView(this);catalogStatus.setTextColor(Color.LTGRAY);catalogStatus.setText("Каталог не загружен");root.addView(catalogStatus);
 Button refresh=new Button(this);refresh.setText("Обновить базу карт");root.addView(refresh);
 query=new EditText(this);query.setHint("Название существа");query.setSingleLine(true);root.addView(query);
 Button search=new Button(this);search.setText("Найти карту");root.addView(search);
 TextView resultText=new TextView(this);resultText.setTextColor(Color.WHITE);root.addView(resultText);
 refresh.setOnClickListener(v->{refresh.setEnabled(false);catalogStatus.setText("Загрузка каталога…");new Thread(()->{try{CardCatalog loaded=new CatalogStore(this).refresh();runOnUiThread(()->{catalog=loaded;catalogStatus.setText("Записей: "+loaded.size()+" (включая архивные)");refresh.setEnabled(true);});}catch(Exception e){runOnUiThread(()->{catalogStatus.setText("Ошибка загрузки: "+e.getMessage());refresh.setEnabled(true);});}}).start();});
 search.setOnClickListener(v->{if(catalog==null){resultText.setText("Сначала загрузите каталог");return;}StringBuilder b=new StringBuilder();for(CardCatalog.Card card:catalog.find(query.getText().toString())){b.append(card.name).append(" • уровень ").append(card.tier).append("\n").append(android.text.Html.fromHtml(card.text,0)).append("\n").append(card.id).append("\n\n");}resultText.setText(b.length()==0?"Точное совпадение не найдено":b.toString());});
 new Thread(()->{try{CardCatalog loaded=new CatalogStore(this).load();runOnUiThread(()->{if(catalog==null){catalog=loaded;catalogStatus.setText("Локальный каталог: "+loaded.size());}});}catch(Exception ignored){}}).start();
 scroll.addView(root);setContentView(scroll);
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
 super.onActivityResult(request,result,data);
 if(request==43&&result==RESULT_OK&&data!=null&&data.getData()!=null){
 android.net.Uri uri=data.getData();CardCatalog current=catalog;if(current==null){status.setText("Каталог не загружен");return;}
 status.setText("Импорт портретов…");new Thread(()->{try(java.io.InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new java.io.IOException("Файл недоступен");int count=PortraitPack.importPack(in,new PortraitSamples(this),current);runOnUiThread(()->status.setText("Импортировано портретов: "+count));}catch(Exception e){runOnUiThread(()->status.setText("Импорт прерван; часть портретов могла сохраниться: "+e.getMessage()));}}).start();return;
 }
 if(request!=42||result!=RESULT_OK||data==null||data.getData()==null)return;
 try {
 screenshot=ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(),data.getData()),(decoder,info,source)->{int w=info.getSize().getWidth(),h=info.getSize().getHeight();float scale=Math.min(1f,2048f/Math.max(w,h));decoder.setTargetSize(Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)));decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);});
 selectedPortrait=null;selection=null;
 status.setText("Скриншот загружен. Проверьте рамки. Это калибровка, не распознавание карт.");preview.invalidate();
 }catch(Exception e){status.setText("Не удалось открыть изображение: "+e.getMessage());}
 }
 private class ZoneView extends View {
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 ZoneView(){super(MainActivity.this);}
 @Override public boolean onTouchEvent(android.view.MotionEvent e){
 if(screenshot==null)return false;
 float s=Math.min((float)getWidth()/screenshot.getWidth(),(float)getHeight()/screenshot.getHeight());
 float x=(getWidth()-screenshot.getWidth()*s)/2,y=(getHeight()-screenshot.getHeight()*s)/2;
 float px=Math.max(0,Math.min(screenshot.getWidth(),(e.getX()-x)/s)),py=Math.max(0,Math.min(screenshot.getHeight(),(e.getY()-y)/s));
 switch(e.getActionMasked()){
 case android.view.MotionEvent.ACTION_DOWN:startX=px;startY=py;selectedPortrait=null;selection=null;getParent().requestDisallowInterceptTouchEvent(true);invalidate();return true;
 case android.view.MotionEvent.ACTION_MOVE:
 case android.view.MotionEvent.ACTION_UP:
 selection=new RectF(Math.min(startX,px),Math.min(startY,py),Math.max(startX,px),Math.max(startY,py));
 if(e.getActionMasked()==android.view.MotionEvent.ACTION_UP){getParent().requestDisallowInterceptTouchEvent(false);Rect r=new Rect();selection.roundOut(r);if(r.width()>4&&r.height()>4)selectedPortrait=PortraitSamples.crop(screenshot,r);}
 invalidate();return true;
 case android.view.MotionEvent.ACTION_CANCEL:getParent().requestDisallowInterceptTouchEvent(false);selection=null;selectedPortrait=null;invalidate();return true;
 default:return true;
 }
 }
 @Override protected void onDraw(Canvas c){
 super.onDraw(c);if(screenshot==null)return;
 float s=Math.min((float)getWidth()/screenshot.getWidth(),(float)getHeight()/screenshot.getHeight());
 float w=screenshot.getWidth()*s,h=screenshot.getHeight()*s,x=(getWidth()-w)/2,y=(getHeight()-h)/2;
 paint.setStyle(Paint.Style.FILL);paint.setColor(Color.WHITE);c.drawBitmap(screenshot,null,new RectF(x,y,x+w,y+h),paint);
 if(selection!=null){paint.setColor(Color.YELLOW);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);c.drawRect(x+selection.left*s,y+selection.top*s,x+selection.right*s,y+selection.bottom*s,paint);}
 int p=phase.getSelectedItemPosition();
 float[][] zones=p==0?ScreenZones.HERO:p==1?ScreenZones.SHOP:ScreenZones.COMBAT;
 String[] names=p==0?ScreenZones.HERO_NAMES:p==1?ScreenZones.SHOP_NAMES:ScreenZones.COMBAT_NAMES;
 for(int i=0;i<zones.length;i++){float[] z=zones[i];float l=x+z[0]*w,t=y+z[1]*h,r=x+z[2]*w,b=y+z[3]*h;
 paint.setColor(Color.GREEN);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);c.drawRect(l,t,r,b,paint);
 paint.setStyle(Paint.Style.FILL);paint.setTextSize(18);paint.setColor(Color.BLACK);c.drawRect(l,t,Math.min(x+w,l+paint.measureText(names[i])+6),t+22,paint);paint.setColor(Color.WHITE);c.drawText(names[i],l+3,t+17,paint);
 }
 }
 }
}
