package com.powerliq.poweramp.v3.skins.liquid;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b) {super.onCreate(b);boolean ru=java.util.Locale.getDefault().getLanguage().equals("ru");
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(32,32,32,32);root.setBackgroundColor(0xff101114);
 TextView title=new TextView(this);title.setText("PowerLiq 0.7.0");title.setTextColor(Color.WHITE);title.setTextSize(30);root.addView(title);
 TextView info=new TextView(this);info.setText(ru?"Все параметры находятся внутри Poweramp.\nНастройки → Оформление → Скин → PowerLiq.":"All customization is inside Poweramp.\nSettings → Look and Feel → Skin → PowerLiq.");info.setTextSize(16);info.setTextColor(0xffbfc4ce);info.setGravity(Gravity.CENTER);info.setPadding(0,30,0,30);root.addView(info);
 Button open=new Button(this);open.setText(ru?"Открыть Poweramp":"Open Poweramp");open.setOnClickListener(v->{Intent i=getPackageManager().getLaunchIntentForPackage("com.maxmpz.audioplayer");if(i!=null)startActivity(i);else Toast.makeText(this,"Poweramp not found",Toast.LENGTH_SHORT).show();});root.addView(open);setContentView(root);
 }
}