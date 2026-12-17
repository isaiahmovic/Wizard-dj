package com.wizard.dj;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
public class MainActivity extends Activity {
 MediaPlayer[] mp=new MediaPlayer[2];
 TextView[] song=new TextView[2], jog=new TextView[2];
 Button[] play=new Button[2];
 SeekBar cross; Handler h=new Handler(); int pick=0; float volA=1,volB=1;
 protected void onCreate(Bundle b){super.onCreate(b);pass();}
 void pass(){
  EditText e=new EditText(this);
  e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  new AlertDialog.Builder(this).setTitle("Enter passcode").setView(e).setCancelable(false)
  .setPositiveButton("OK",(d,w)->{
   if(e.getText().toString().equals("Wakwabubi.1")) build(); else pass();
  }).show();
 }
 TextView tv(String s,int size,int color){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);
  t.setTextColor(color);t.setGravity(Gravity.CENTER);return t;
 }
 Button btn(String s){
  Button b=new Button(this);b.setText(s);b.setTextSize(12);return b;
 }
 LinearLayout deck(int i){
  LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
  l.setGravity(Gravity.CENTER);l.setPadding(8,8,8,8);
  l.addView(tv(i==0?"DECK A":"DECK B",18,i==0?Color.CYAN:Color.MAGENTA));
  jog[i]=tv("◉",110,Color.WHITE);l.addView(jog[i]);
  song[i]=tv("No song",12,Color.LTGRAY);song[i].setMaxLines(2);l.addView(song[i]);
  Button load=btn("LOAD SONG");l.addView(load);
  load.setOnClickListener(v->{pick=i;Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT);
   in.setType("audio/*");in.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(in,1);});
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);
  Button cue=btn("CUE"),baby=btn("BABY");
  play[i]=btn("▶ PLAY");
  row.addView(cue);row.addView(play[i]);row.addView(baby);l.addView(row);
  play[i].setOnClickListener(v->toggle(i));
  cue.setOnClickListener(v->{if(mp[i]!=null){mp[i].pause();mp[i].seekTo(0);play[i].setText("▶ PLAY");}});
  baby.setOnClickListener(v->{if(mp[i]!=null)mp[i].seekTo(Math.max(0,mp[i].getCurrentPosition()-700));});
  return l;
 }
 void toggle(int i){
  if(mp[i]==null){Toast.makeText(this,"Load song first",0).show();return;}
  if(mp[i].isPlaying()){mp[i].pause();play[i].setText("▶ PLAY");}
  else{mp[i].start();play[i].setText("⏸ PAUSE");}
 }
 void build(){
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
  root.setBackgroundColor(Color.rgb(10,10,25));root.setPadding(12,30,12,12);
  root.addView(tv("𝔗 THIS PC BELONGS TO ISAIAH MOVIC 𝔖\nSIMPLE WIZARD DJ",16,Color.WHITE));
  LinearLayout decks=new LinearLayout(this);
  decks.addView(deck(0),new LinearLayout.LayoutParams(0,-2,1));
  decks.addView(deck(1),new LinearLayout.LayoutParams(0,-2,1));
  root.addView(decks);
  root.addView(tv("A  ◀ CROSSFADER ▶  B",13,Color.YELLOW));
  cross=new SeekBar(this);cross.setMax(100);cross.setProgress(50);root.addView(cross);
  cross.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int p,boolean f){
    volA=p<=50?1:(100-p)/50f;volB=p>=50?1:p/50f;applyVol();}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){}
  });
  LinearLayout fx=new LinearLayout(this);fx.setGravity(Gravity.CENTER);
  String[] names={"ECHO OUT","BRAKE","FLANGER","HORN"};
  for(String n:names){Button b=btn(n);fx.addView(b);b.setOnClickListener(v->fx(n));}
  root.addView(tv("FX PADS",13,Color.CYAN));root.addView(fx);
  setContentView(root);spin();
 }
 void applyVol(){
  if(mp[0]!=null)mp[0].setVolume(volA,volA);
  if(mp[1]!=null)mp[1].setVolume(volB,volB);
 }
 void fx(String n){
  for(int i=0;i<2;i++)if(mp[i]!=null&&mp[i].isPlaying()){
   if(n.equals("BRAKE")||n.equals("ECHO OUT"))toggle(i);
   if(n.equals("FLANGER"))mp[i].seekTo(Math.max(0,mp[i].getCurrentPosition()-300));
  }
  if(n.equals("HORN"))ToneGenerator.class.getName();
  Toast.makeText(this,n,0).show();
 }
 void spin(){
  for(int i=0;i<2;i++)if(jog[i]!=null&&mp[i]!=null&&mp[i].isPlaying())
   jog[i].setRotation(jog[i].getRotation()+8);
  h.postDelayed(this::spin,50);
 }
 protected void onActivityResult(int r,int c,Intent d){
  super.onActivityResult(r,c,d);
  if(r==1&&c==RESULT_OK&&d!=null){
   Uri u=d.getData();
   try{
    if(mp[pick]!=null)mp[pick].release();
    mp[pick]=new MediaPlayer();mp[pick].setDataSource(this,u);mp[pick].prepare();
    song[pick].setText(u.getLastPathSegment());applyVol();
   }catch(Exception e){Toast.makeText(this,"Cannot play",0).show();}
  }
 }
}