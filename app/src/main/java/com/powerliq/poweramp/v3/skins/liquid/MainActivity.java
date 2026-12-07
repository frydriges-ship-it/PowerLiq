package com.powerliq.poweramp.v3.skins.liquid;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateDecelerateInterpolator;
import org.json.*;
import java.util.*;
import java.io.*;

public class MainActivity extends Activity {
    private static final int PAPER=0xff12151b, CARD=0xff1d222b, SOFT=0xffaeb9c9, INK=0xfff4f6fb, ACCENT=0xffc7d7ed;
    private static final int ART_REQUEST=41;
    private boolean ru;
    private JSONObject schema;
    private JSONArray pages;
    private final Map<String,Integer> selected=new LinkedHashMap<>();
    private final Map<String,String> values=new HashMap<>();
    private SharedPreferences prefs;
    private LinearLayout root, tabs, controls;
    private ScrollView scroll;
    private HorizontalScrollView tabScroll;
    private Preview preview;
    private TextView detailButton;
    private int pageIndex=0;
    private boolean detail=true, playing=false;
    private Bitmap art;
    private ValueAnimator transition;
    private float playBlend=0f;
    private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private String tr(String en,String russian){return ru?russian:en;}
    private String label(JSONObject o){return o==null?"":o.optString(ru?"ru":"en",o.optString("en"));}
    private GradientDrawable bg(int color,float radius,int border){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));if(border!=0)g.setStroke(dp(1),border);return g;}
    private TextView text(String str,float size,int color){TextView t=new TextView(this);t.setText(str);t.setTextSize(size);t.setTextColor(color);t.setIncludeFontPadding(false);return t;}
    private TextView action(String str){TextView t=text(str,13,INK);t.setGravity(Gravity.CENTER);t.setPadding(dp(13),dp(11),dp(13),dp(11));t.setBackground(bg(CARD,12,0xff353d4c));return t;}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void space(LinearLayout l,int n){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(n)));}
    private void margin(LinearLayout l,View child,int height,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,height<0?height:dp(height));p.topMargin=dp(top);l.addView(child,p);}
    private void readSchema() throws Exception {
        try(InputStream in=getAssets().open("studio.json"); ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
            schema=new JSONObject(out.toString("UTF-8"));pages=schema.getJSONArray("pages");
        }
        for(int p=0;p<pages.length();p++){
            JSONArray cc=pages.getJSONObject(p).getJSONArray("controls");
            for(int j=0;j<cc.length();j++){
                JSONObject c=cc.getJSONObject(j);String k=c.getString("key");
                int d=c.optInt("def");int max=c.getJSONArray("options").length()-1;
                selected.put(k,Math.max(0,Math.min(max,prefs.getInt(k,d))));
            }
        }
        recalc();
    }
    private void recalc(){
        values.clear();merge(schema.optJSONObject("base"));
        for(int p=0;p<pages.length();p++){
            JSONArray cc=pages.optJSONObject(p).optJSONArray("controls");
            for(int j=0;j<cc.length();j++){JSONObject c=cc.optJSONObject(j);JSONArray oo=c.optJSONArray("options");int i=selected.containsKey(c.optString("key"))?selected.get(c.optString("key")):c.optInt("def");JSONObject o=oo.optJSONObject(i);if(o!=null)merge(o.optJSONObject("values"));}
        }
        if(preview!=null)preview.invalidate();
    }
    private void merge(JSONObject o){if(o==null)return;Iterator<String> it=o.keys();while(it.hasNext()){String k=it.next();values.put(k,o.optString(k));}}
    private void choose(String k,int index){selected.put(k,index);prefs.edit().putInt(k,index).apply();recalc();}
    private float num(String k,float fallback){try{return Float.parseFloat(values.get(k).replace("dp","").replace("sp",""));}catch(Exception e){return fallback;}}
    private int col(String k,int fallback){try{return Color.parseColor(values.get(k));}catch(Exception e){return fallback;}}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);ru=Locale.getDefault().getLanguage().equals("ru");
        prefs=getSharedPreferences("studio_05",MODE_PRIVATE);
        getWindow().setStatusBarColor(PAPER);getWindow().setNavigationBarColor(PAPER);
        try{readSchema();}catch(Exception e){TextView err=text("PowerLiq Studio: "+e.getMessage(),16,INK);err.setBackgroundColor(PAPER);setContentView(err);return;}
        root=vertical();root.setBackgroundColor(PAPER);root.setPadding(dp(14),dp(8),dp(14),dp(8));
        LinearLayout head=horizontal();TextView brand=text("PowerLiq  Studio",23,INK);brand.setTypeface(Typeface.DEFAULT,Typeface.BOLD);head.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView version=text("0.5.0",12,SOFT);head.addView(version);root.addView(head);
        TextView subtitle=text(tr("Live demo • change any option below","Живое демо • меняй параметры ниже"),12,SOFT);margin(root,subtitle,-2,5);
        LinearLayout toolbar=horizontal();
        detailButton=action(tr("Full screen","Весь экран"));detailButton.setOnClickListener(v->{detail=!detail;detailButton.setText(detail?tr("Full screen","Весь экран"):tr("Focus","Деталь"));updatePreviewHeight();preview.invalidate();});toolbar.addView(detailButton,new LinearLayout.LayoutParams(0,-2,1));
        TextView demo=action("▶ / Ⅱ");LinearLayout.LayoutParams second=new LinearLayout.LayoutParams(0,-2,1);second.leftMargin=dp(6);toolbar.addView(demo,second);demo.setOnClickListener(v->togglePlay());
        TextView chooseArt=action(tr("Artwork","Обложка"));LinearLayout.LayoutParams third=new LinearLayout.LayoutParams(0,-2,1);third.leftMargin=dp(6);toolbar.addView(chooseArt,third);
        chooseArt.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);try{startActivityForResult(i,ART_REQUEST);}catch(Exception e){Toast.makeText(this,tr("No image picker","Нет выбора изображений"),Toast.LENGTH_SHORT).show();}});
        margin(root,toolbar,-2,9);
        preview=new Preview();preview.setContentDescription(tr("Interactive model of the player","Интерактивная модель плеера"));preview.setOnClickListener(v->togglePlay());margin(root,preview,240,8);updatePreviewHeight();
        tabScroll=new HorizontalScrollView(this);tabScroll.setHorizontalScrollBarEnabled(false);tabs=horizontal();tabScroll.addView(tabs);margin(root,tabScroll,-2,8);
        scroll=new ScrollView(this);scroll.setFillViewport(false);controls=vertical();controls.setPadding(0,dp(3),0,dp(8));scroll.addView(controls,new ScrollView.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView hint=text(tr("Demo only. Transfer values to Poweramp's skin menu.","Это демо. Перенеси значения в меню скина Poweramp."),11,SOFT);margin(root,hint,-2,5);
        LinearLayout footer=horizontal();TextView copy=action(tr("Copy settings","Копировать"));footer.addView(copy,new LinearLayout.LayoutParams(0,-2,1));copy.setOnClickListener(v->copySettings());
        TextView open=action(tr("Poweramp","Poweramp"));LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(0,-2,1);op.leftMargin=dp(6);footer.addView(open,op);open.setOnClickListener(v->openPlayer());
        TextView reset=action(tr("Reset demo","Сброс демо"));LinearLayout.LayoutParams re=new LinearLayout.LayoutParams(0,-2,1);re.leftMargin=dp(6);footer.addView(reset,re);reset.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(tr("Reset preview?","Сбросить предпросмотр?")).setMessage(tr("Only Studio settings will be reset.","Сбросятся только настройки студии.")).setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(d,w)->{prefs.edit().clear().apply();selected.clear();try{readSchema();}catch(Exception ignored){}showPage(pageIndex);}).show());
        margin(root,footer,-2,8);
        setContentView(root);makeTabs();showPage(0);
        String saved=prefs.getString("art_uri",null);if(saved!=null)loadArt(Uri.parse(saved));
    }
    private void updatePreviewHeight(){if(preview==null)return;int screen=getResources().getDisplayMetrics().heightPixels;int height=detail?Math.min(dp(245),Math.round(screen*.30f)):Math.min(dp(405),Math.round(screen*.48f));ViewGroup.LayoutParams lp=preview.getLayoutParams();lp.height=height;preview.setLayoutParams(lp);}
    private void makeTabs(){tabs.removeAllViews();for(int p=0;p<pages.length();p++){final int ix=p;TextView chip=action(label(pages.optJSONObject(p).optJSONObject("name")));chip.setTextColor(ix==pageIndex?0xff12151b:SOFT);chip.setBackground(bg(ix==pageIndex?ACCENT:CARD,18,0));LinearLayout.LayoutParams t=new LinearLayout.LayoutParams(-2,-2);t.rightMargin=dp(6);tabs.addView(chip,t);chip.setOnClickListener(v->showPage(ix));}}
    private void showPage(int ix){pageIndex=ix;makeTabs();controls.removeAllViews();JSONObject p=pages.optJSONObject(ix);TextView title=text(label(p.optJSONObject("name")),20,INK);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);margin(controls,title,-2,7);
        if(ix==0){TextView help=text(tr("Preset colors and material apply until you explicitly override them.","Цвета и материал задаёт пресет, пока ты не переопределишь их вручную."),12,SOFT);margin(controls,help,-2,7);}
        JSONArray cc=p.optJSONArray("controls");for(int j=0;j<cc.length();j++)addControl(cc.optJSONObject(j));scroll.scrollTo(0,0);preview.invalidate();
        if(ix<tabs.getChildCount())tabScroll.post(()->{View v=tabs.getChildAt(ix);if(v!=null)tabScroll.smoothScrollTo(Math.max(0,v.getLeft()-dp(20)),0);});
    }
    private void addControl(JSONObject c){
        final String key=c.optString("key");final JSONArray opts=c.optJSONArray("options");if(opts==null||opts.length()==0)return;
        final int index=selected.containsKey(key)?selected.get(key):c.optInt("def");
        LinearLayout panel=vertical();panel.setPadding(dp(12),dp(12),dp(12),dp(12));panel.setBackground(bg(CARD,14,0xff2b3441));
        LinearLayout bar=horizontal();TextView name=text(label(c.optJSONObject("name")),14,INK);name.setTypeface(Typeface.DEFAULT,Typeface.BOLD);bar.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        TextView value=text(label(opts.optJSONObject(index).optJSONObject("name")),12,ACCENT);value.setGravity(Gravity.END);value.setMaxWidth(dp(124));bar.addView(value);panel.addView(bar);
        if(c.optString("kind").equals("seekbarOptions")){
            SeekBar slider=new SeekBar(this);slider.setMax(opts.length()-1);slider.setProgress(index);slider.setProgressTintList(ColorStateList.valueOf(ACCENT));slider.setThumbTintList(ColorStateList.valueOf(ACCENT));slider.setContentDescription(label(c.optJSONObject("name")));margin(panel,slider,-2,5);
            LinearLayout ends=horizontal();TextView l=text(label(opts.optJSONObject(0).optJSONObject("name")),11,SOFT),rr=text(label(opts.optJSONObject(opts.length()-1).optJSONObject("name")),11,SOFT);ends.addView(l,new LinearLayout.LayoutParams(0,-2,1));ends.addView(rr);panel.addView(ends);
            slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int i,boolean user){if(user){choose(key,i);value.setText(label(opts.optJSONObject(i).optJSONObject("name")));}}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
        }else{
            final ArrayList<TextView> chips=new ArrayList<>();final ArrayList<Integer> swatches=new ArrayList<>();
            for(int k=0;k<opts.length();k+=2){
                LinearLayout row=horizontal();for(int l=0;l<2&&k+l<opts.length();l++){final int oi=k+l;JSONObject opt=opts.optJSONObject(oi);JSONObject v=opt.optJSONObject("values");int sw=swatch(v);swatches.add(sw);TextView chip=action((sw!=0?"●  ":"")+label(opt.optJSONObject("name")));chip.setTextSize(12);chip.setMinHeight(dp(43));chip.setGravity(Gravity.CENTER);chip.setTextColor(oi==index?PAPER:(sw!=0?sw:INK));chip.setBackground(bg(oi==index?ACCENT:0xff262d39,10,oi==index?0:0xff3d4655));LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(0,-2,1);if(l==1)q.leftMargin=dp(6);row.addView(chip,q);chips.add(chip);chip.setOnClickListener(w->{choose(key,oi);value.setText(label(opt.optJSONObject("name")));for(int z=0;z<chips.size();z++){TextView t=chips.get(z);int swc=swatches.get(z);t.setTextColor(z==oi?PAPER:(swc!=0?swc:INK));t.setBackground(bg(z==oi?ACCENT:0xff262d39,10,z==oi?0:0xff3d4655));}});}
                if(row.getChildCount()==1)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));margin(panel,row,-2,6);
            }
        }
        margin(controls,panel,-2,9);
    }
    private int swatch(JSONObject v){if(v==null)return 0;for(String k:new String[]{"liq_button_ink","colorWaveseekTint","colorNavbarIcons","liq_button_top","colorBgPrimary"}){String c=v.optString(k);if(c.startsWith("#"))try{int n=Color.parseColor(c);if(Color.alpha(n)<30)return 0;return Color.rgb(Math.max(90,Color.red(n)),Math.max(90,Color.green(n)),Math.max(90,Color.blue(n)));}catch(Exception ignored){}}return 0;}
    private void copySettings(){StringBuilder out=new StringBuilder("PowerLiq 0.5.0 — "+tr("Studio choices","Настройки студии")+"\n");for(int p=0;p<pages.length();p++){JSONObject page=pages.optJSONObject(p);out.append("\n").append(label(page.optJSONObject("name"))).append("\n");JSONArray cc=page.optJSONArray("controls");for(int j=0;j<cc.length();j++){JSONObject c=cc.optJSONObject(j);JSONArray oo=c.optJSONArray("options");int i=selected.get(c.optString("key"));out.append(label(c.optJSONObject("name"))).append(": ").append(label(oo.optJSONObject(i).optJSONObject("name"))).append("\n");}}
        android.content.ClipboardManager cb=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cb!=null)cb.setPrimaryClip(ClipData.newPlainText("PowerLiq",out));Toast.makeText(this,tr("Copied. Apply in Poweramp manually.","Скопировано. Примени в меню Poweramp."),Toast.LENGTH_LONG).show();}
    private void openPlayer(){Intent i=getPackageManager().getLaunchIntentForPackage("com.maxmpz.audioplayer");if(i!=null)startActivity(i);else Toast.makeText(this,tr("Poweramp not installed","Poweramp не установлен"),Toast.LENGTH_LONG).show();}
    private void togglePlay(){playing=!playing;if(transition!=null)transition.cancel();transition=ValueAnimator.ofFloat(playBlend,playing?1f:0f);transition.setDuration(190);transition.setInterpolator(new AccelerateDecelerateInterpolator());transition.addUpdateListener(a->{playBlend=(Float)a.getAnimatedValue();preview.invalidate();});transition.start();}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==ART_REQUEST&&result==RESULT_OK&&data!=null&&data.getData()!=null){Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}prefs.edit().putString("art_uri",u.toString()).apply();loadArt(u);}}
    private void loadArt(Uri u){try{BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;try(InputStream in=getContentResolver().openInputStream(u)){BitmapFactory.decodeStream(in,null,o);}o.inJustDecodeBounds=false;o.inSampleSize=Math.max(1,Integer.highestOneBit(Math.max(o.outWidth,o.outHeight)/640));try(InputStream in=getContentResolver().openInputStream(u)){Bitmap b=BitmapFactory.decodeStream(in,null,o);if(b!=null){if(art!=null)art.recycle();art=b;preview.invalidate();}}}catch(Exception e){Toast.makeText(this,tr("Cannot open artwork","Не удалось открыть обложку"),Toast.LENGTH_SHORT).show();}}
    private class Preview extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        private final RectF rect=new RectF();
        Preview(){super(MainActivity.this);setBackground(bg(0xff0c0e13,16,0xff2b3441));}
        private void round(Canvas c,float l,float t,float r,float b,float rad,int color){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawRoundRect(l,t,r,b,Math.max(0,rad),Math.max(0,rad),p);}
        private void line(Canvas c,float x,float y,float a,float b,float width,int color){p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(color);c.drawLine(x,y,a,b,p);p.setStyle(Paint.Style.FILL);}
        private int withAlpha(int c,int a){return (c&0xffffff)|(Math.max(0,Math.min(255,a))<<24);}
        private void word(Canvas c,String s,float x,float y,float size,int color,boolean bold,float limit){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create(values.containsKey("liq_font")?values.get("liq_font"):"sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));p.setTextAlign(Paint.Align.LEFT);if(limit>0){while(s.length()>1&&p.measureText(s)>limit)s=s.substring(0,s.length()-2)+"…";}c.drawText(s,x,y,p);}
        private void cover(Canvas c,RectF r,float rad){
            c.save();Path clip=new Path();clip.addRoundRect(r,rad,rad,Path.Direction.CW);c.clipPath(clip);
            if(art!=null&&!art.isRecycled()){float sc=Math.max(r.width()/art.getWidth(),r.height()/art.getHeight());RectF dst=new RectF(r.centerX()-art.getWidth()*sc/2,r.centerY()-art.getHeight()*sc/2,r.centerX()+art.getWidth()*sc/2,r.centerY()+art.getHeight()*sc/2);p.setShader(null);p.setColor(Color.WHITE);c.drawBitmap(art,null,dst,p);}
            else{
                p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(r.left,r.top,r.right,r.bottom,new int[]{0xff1b283f,0xff53657f,0xffb77d78,0xff261e37},new float[]{0,.39f,.68f,1},Shader.TileMode.CLAMP));c.drawRect(r,p);p.setShader(null);
                float w=r.width(),h=r.height();for(int j=0;j<9;j++){p.setColor(withAlpha(j%2==0?0xffe6c1a8:0xffa6c2dd,30+j*9));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*.008f);c.drawOval(new RectF(r.left+w*(.08f+j*.013f),r.top+h*(.07f+j*.013f),r.right-w*(.08f+j*.013f),r.bottom-h*(.07f+j*.013f)),p);}p.setStyle(Paint.Style.FILL);
                p.setColor(0x70ffffff);Path ridge=new Path();ridge.moveTo(r.left,r.bottom);ridge.lineTo(r.left+w*.38f,r.top+h*.39f);ridge.lineTo(r.left+w*.57f,r.top+h*.65f);ridge.lineTo(r.right,r.top+h*.20f);ridge.lineTo(r.right,r.bottom);ridge.close();c.drawPath(ridge,p);
                if(w>120){word(c,"NIGHT",r.left+w*.10f,r.bottom-h*.22f,w*.092f,0xfff7f1e7,true,w*.8f);word(c,"FREQUENCIES",r.left+w*.10f,r.bottom-h*.12f,w*.039f,0xfff7f1e7,false,w*.8f);}
            }c.restore();
        }
        private void surface(Canvas c,float x,float y,float size,float radius,int top,int mid,int bot,int stroke,float sw,int glint){float l=x-size/2,t=y-size/2,r=x+size/2,b=y+size/2;radius=Math.min(radius,size/2);
            p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(x,t,x,b,new int[]{top,mid,bot},null,Shader.TileMode.CLAMP));c.drawRoundRect(l,t,r,b,radius,radius,p);p.setShader(null);
            if(Color.alpha(glint)>0){p.setShader(new LinearGradient(x,t,x,b,new int[]{glint,0x00000000,0x08000000},null,Shader.TileMode.CLAMP));c.drawRoundRect(l+2,t+2,r-2,b-2,Math.max(0,radius-2),Math.max(0,radius-2),p);p.setShader(null);}
            if(sw>0&&Color.alpha(stroke)>0){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(sw);p.setColor(stroke);c.drawRoundRect(l+.5f,t+.5f,r-.5f,b-.5f,radius,radius,p);p.setStyle(Paint.Style.FILL);}
        }
        private void triangle(Canvas c,float x,float y,float size,boolean right,int color){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(color);Path path=new Path();float a=right?1:-1;path.moveTo(x-a*size*.34f,y-size*.5f);path.lineTo(x+a*size*.5f,y);path.lineTo(x-a*size*.34f,y+size*.5f);path.close();c.drawPath(path,p);}
        private void button(Canvas c,float x,float y,float size,int which){int ink=col("liq_button_ink",INK);surface(c,x,y,size,num("liq_button_radius",100),col("liq_button_top",0x38ffffff),col("liq_button_mid",0x1cffffff),col("liq_button_end",0x26ffffff),col("liq_button_stroke",0x35ffffff),num("liq_button_border",1),col("liq_button_glint",0x36ffffff));float h=size*.36f;
            if(which==0){triangle(c,x,y,h,true,withAlpha(ink,Math.round(Color.alpha(ink)*(1-playBlend))));int a=withAlpha(ink,Math.round(Color.alpha(ink)*playBlend));round(c,x-h*.36f,y-h*.5f,x-h*.08f,y+h*.5f,1.8f,a);round(c,x+h*.08f,y-h*.5f,x+h*.36f,y+h*.5f,1.8f,a);}
            else if(Math.abs(which)==1){boolean right=which>0;triangle(c,x-h*.2f,y,h*.75f,right,ink);triangle(c,x+h*.2f,y,h*.75f,right,ink);}
            else{triangle(c,x,y,h*.8f,which>0,ink);float bx=x+(which>0?1:-1)*h*.55f;round(c,bx-1.1f,y-h*.4f,bx+1.1f,y+h*.4f,1,ink);}
        }
        private void backdrop(Canvas c){
            int base=col("colorBgPrimary",0xff171719),sample=0xff53637e;
            if(art!=null&&!art.isRecycled())sample=art.getPixel(art.getWidth()/2,art.getHeight()/3);
            float sat=num("aaBlurSaturation",1.5f),dark=num("aaBlurDarken",1),intensity=num("aaBlurIntensity",.45f);
            float[] hsv=new float[3];Color.colorToHSV(sample,hsv);hsv[1]=Math.min(1,hsv[1]*sat*.62f);hsv[2]=Math.max(.09f,Math.min(.55f,hsv[2]*dark*.68f));sample=Color.HSVToColor(hsv);
            p.setShader(new LinearGradient(0,0,360,620,new int[]{sample,base,0xff101116},new float[]{0,Math.max(.25f,Math.min(.85f,.62f-intensity*.12f)),1},Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);c.drawRoundRect(0,0,360,620,19,19,p);p.setShader(null);
        }
        private void nav(Canvas c,float y){
            float inset=num("navbar_marginLR",8),bottom=num("navbar_marginB",6);y-=bottom-6;String nav=values.get("Navbar");int fill=nav!=null&&nav.contains("Frost")?0x385e6777:nav!=null&&nav.contains("Deep")?0xcc20232b:0;
            if(fill!=0){round(c,inset,y-24,360-inset,y+24,num("liq_nav_radius",23),fill);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);p.setColor(0x35ffffff);c.drawRoundRect(inset,y-24,360-inset,y+24,num("liq_nav_radius",23),num("liq_nav_radius",23),p);p.setStyle(Paint.Style.FILL);}
            float size=num("liq_nav_size",20),k=size/20;int color=col("colorNavbarIcons",0xffc2c7cf);
            for(int i=0;i<4;i++){float x=45+i*90;switch(i){case 0:for(int j=0;j<3;j++)round(c,x-9*k+j*7*k,y-9*k,x-5*k+j*7*k,y+9*k,1.1f,color);break;case 1:for(int j=0;j<5;j++){float h=(j%3+1)*4*k;line(c,x+(j-2)*4*k,y-h,x+(j-2)*4*k,y+h,1.8f*k,color);}break;case 2:for(int j=0;j<3;j++)line(c,x-8*k,y+(j-1)*6*k,x+8*k,y+(j-1)*6*k,1.8f*k,color);break;default:for(int j=-1;j<=1;j++)round(c,x+j*7*k-1.8f*k,y-1.8f*k,x+j*7*k+1.8f*k,y+1.8f*k,1.8f*k,color);}}
        }
        private void drawPlayer(Canvas c){
            backdrop(c);float size=258*(num("liq_art_scale_playing",1)*(.975f+.025f*playBlend));size=Math.max(170,Math.min(268,size));float artTop=29+(268-size)/2;RectF a=new RectF(180-size/2,artTop,180+size/2,artTop+size);float rad=num("corners_aa_scene_aa",24);float shadow=num("aa_elevation",4);
            for(int i=(int)shadow;i>0;i--)round(c,a.left-i,a.top+i/3f,a.right+i,a.bottom+i,rad+i,0x07000000);cover(c,a,rad);
            float t=artTop+size+29;float titleSize=18*num("liq_title_scale",1);float subSize=13*num("liq_line_scale",1);word(c,"Midnight Signals",22,t,titleSize,col("liq_title_ink",INK),num("liq_title_weight",1)==1,278);word(c,"Northline  •  Night Frequencies",22,t+22,subSize,col("liq_line_ink",0xffb8b8bc),false,278);
            String menu=values.get("liq_menu_bg");if(menu==null||!menu.equals("#00000000"))round(c,312,t-17,340,t+11,14,0x22ffffff);for(int i=0;i<3;i++)round(c,318+i*7,t-5,321+i*7,t-2,1.5f,INK);
            float wh=num("liq_wave_height",30),wp=num("liq_wave_padding",24),wg=num("liq_wave_gap",2),wm=num("liq_wave_margin",4),base=t+44+wm;int n=Math.max(12,(int)num("liq_wave_bars",72));float spacing=(360-2*wp)/n;float width=Math.max(.65f,spacing-Math.min(wg,spacing*.85f));int wave=col("colorWaveseekTint",0xffc0cbd8);
            for(int i=0;i<n;i++){float h=Math.max(num("liq_wave_min",2),wh*(.15f+.8f*(float)Math.abs(Math.sin(i*1.71)*Math.cos(i*.19))));float x=wp+i*spacing;round(c,x,base+(wh-h)/2,x+width,base+(wh+h)/2,width/2,i<n*.39f?wave:withAlpha(wave,75));}
            float timeY=base+wh+15,tm=num("liq_time_margin",22),ts=12*num("liq_time_scale",.8f);int time=col("liq_time_ink",0xb3ffffff);word(c,"1:42",tm,timeY,ts,time,false,70);word(c,"4:21",360-tm-28,timeY,ts,time,false,70);
            word(c,"↻",65,455,21,0xffaeb8c7,false,35);word(c,"♪",142,455,20,0xffaeb8c7,false,35);word(c,"≋",220,455,20,0xffaeb8c7,false,35);word(c,"⋯",292,455,19,0xffaeb8c7,false,35);
            float cy=514+num("liq_transport_shift",0);float main=num("liq_play_size",80),mid=num("liq_medium_size",52),small=num("liq_small_size",32),gap=num("liq_transport_gap",12),sg=num("liq_category_gap",9);boolean cats=!String.valueOf(values.get("TopPrevCat")).contains("Hidden");float total=main+2*(mid+gap)+(cats?2*(small+sg):0);float fit=Math.min(1,338/total);main*=fit;mid*=fit;small*=fit;gap*=fit;sg*=fit;float dx=main/2+gap+mid/2;button(c,180,cy,main,0);button(c,180-dx,cy,mid,-1);button(c,180+dx,cy,mid,1);if(cats){float dd=dx+mid/2+sg+small/2;button(c,180-dd,cy,small,-2);button(c,180+dd,cy,small,2);}nav(c,588);
        }
        private void drawLibrary(Canvas c){backdrop(c);word(c,tr("Library","Библиотека"),20,38,26,INK,true,320);round(c,18,53,342,94,num("corners_searchbar",24),0x25ffffff);word(c,tr("Search your music","Поиск музыки"),32,78,13,SOFT,false,290);
            float r=num("corners_aa_albums",18),shadow=num("grid_aa_elevation",2);for(int i=0;i<3;i++){float x=18+i*112;RectF a=new RectF(x,120,x+100,220);round(c,a.left-shadow,a.top,a.right+shadow,a.bottom+shadow, r,0x25000000);cover(c,a,r);word(c,"Album "+(i+1),x,238,12,INK,true,100);}
            for(int i=0;i<4;i++){float y=261+i*53;RectF a=new RectF(19,y,61,y+42);cover(c,a,num("corners_aa_tracks",10));word(c,"Track 0"+(i+1),74,y+18,14,INK,true,235);word(c,"Northline",74,y+35,11,SOFT,false,235);}
            round(c,15,488,345,548,num("corners_medium",16),0xdd222832);cover(c,new RectF(23,497,65,539),num("corners_miniplayer_aa",12));word(c,"Midnight Signals",78,514,14,INK,true,220);word(c,"Northline",78,532,11,SOFT,false,220);triangle(c,318,518,12,true,INK);nav(c,588);
        }
        @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();float y0=0,y1=620;boolean library=pageIndex==7;if(detail){switch(pageIndex){case 1:y1=325;break;case 2:y0=420;y1=570;break;case 3:y0=325;y1=450;break;case 4:y0=284;y1=365;break;case 5:y0=548;y1=620;break;case 7:y0=95;y1=550;break;default:break;}}float w=getWidth()-dp(16),h=getHeight()-dp(12),scale=Math.min(w/360,h/(y1-y0));float left=(getWidth()-360*scale)/2,top=(getHeight()-(y1-y0)*scale)/2;c.clipRect(left,top,left+360*scale,top+(y1-y0)*scale);c.translate(left,top-y0*scale);c.scale(scale,scale);if(library)drawLibrary(c);else drawPlayer(c);c.restore();}
    }
}
