package com.wizard.dj;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
 MediaPlayer A=new MediaPlayer(), B=new MediaPlayer();
 int deck=0; float cross=0.5f;
 TextView nA,nB;
 String PASS="Wakwabubi.1";

 public void onCreate(Bundle s){
  super.onCreate(s);
  setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  lockScreen();
 }

 void lockScreen(){
  LinearLayout r=new LinearLayout(this);
  r.setOrientation(LinearLayout.VERTICAL);
  r.setBackgroundColor(Color.BLACK);
  r.setGravity(Gravity.CENTER);
  r.setPadding(40,40,40,40);
  TextView t=txt("WIZARD DJ LOCKED");
  t.setTextSize(28); r.addView(t);
  final EditText pin=new EditText(this);
  pin.setHint("Enter passcode");
  pin.setInputType(129);
  pin.setTextColor(Color.WHITE);
  pin.setHintTextColor(Color.GRAY);
  pin.setGravity(Gravity.CENTER);
  r.addView(pin);
  Button unlock=btn("UNLOCK");
  unlock.setOnClickListener(new View.OnClickListener(){
   public void onClick(View v){
    if(pin.getText().toString().equals(PASS)) djScreen();
    else Toast.makeText(MainActivity.this,"Wrong passcode",Toast.LENGTH_SHORT).show();
   }
  });
  r.addView(unlock);
  setContentView(r);
 }

 void djScreen(){
  LinearLayout r=new LinearLayout(this);
  r.setOrientation(LinearLayout.VERTICAL);
  r.setBackgroundColor(Color.BLACK);
  r.setPadding(10,10,10,10);
  LinearLayout names=new LinearLayout(this);
  nA=txt("DECK A"); nB=txt("DECK B");
  names.addView(nA,lp()); names.addView(nB,lp());
  r.addView(names);
  LinearLayout decks=new LinearLayout(this);
  decks.addView(deckView(0),lp());
  decks.addView(mixer());
  decks.addView(deckView(1),lp());
  r.addView(decks,new LinearLayout.LayoutParams(-1,0,1));
  r.addView(txt("CROSSFADER"));
  SeekBar c=new SeekBar(this);
  c.setMax(100); c.setProgress(50);
  c.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar b,int p,boolean u){cross=p/100f;vol();}
   public void onStartTrackingTouch(SeekBar b){}
   public void onStopTrackingTouch(SeekBar b){}
  });
  r.addView(c);
  LinearLayout pads=new LinearLayout(this);
  String[] p={"KICK","SNARE","HAT","CLAP","ALARM","HORN"};
  for(String x:p){
   Button b=btn(x);
   b.setOnClickListener(new View.OnClickListener(){
    public void onClick(View v){
     ToneGenerator tg=new ToneGenerator(AudioManager.STREAM_MUSIC,100);
     tg.startTone(ToneGenerator.TONE_PROP_BEEP,300);
    }
   });
   pads.addView(b,lp());
  }
  r.addView(pads);
  setContentView(r);
 }

 LinearLayout.LayoutParams lp(){return new LinearLayout.LayoutParams(0,-2,1);}
 TextView txt(String t){TextView v=new TextView(this);v.setText(t);v.setTextColor(Color.CYAN);v.setGravity(Gravity.CENTER);return v;}
 Button btn(String t){Button b=new Button(this);b.setText(t);b.setTextColor(Color.WHITE);b.setBackgroundColor(Color.DKGRAY);return b;}

 View deckView(final int d){
  LinearLayout l=new LinearLayout(this);
  l.setOrientation(LinearLayout.VERTICAL);
  Button jog=btn(d==0?"◉ DECK A":"◉ DECK B");
  jog.setTextSize(24);
  l.addView(jog,new LinearLayout.LayoutParams(-1,0,1));
  Button load=btn("LOAD MP3");
  load.setOnClickListener(new View.OnClickListener(){
   public void onClick(View v){
    deck=d;
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
    i.setType("audio/*");
    startActivityForResult(i,1);
   }
  });
  l.addView(load);
  Button play=btn("PLAY / PAUSE");
  play.setOnClickListener(new View.OnClickListener(){
   public void onClick(View v){
    MediaPlayer m=d==0?A:B;
    try{if(m.isPlaying())m.pause();else m.start();}catch(Exception e){}
   }
  });
  l.addView(play);
  Button cue=btn("CUE");
  cue.setOnClickListener(new View.OnClickListener(){
   public void onClick(View v){
    MediaPlayer m=d==0?A:B;
    try{m.pause();m.seekTo(0);}catch(Exception e){}
   }
  });
  l.addView(cue);
  return l;
 }
 View mixer(){
  LinearLayout l=new LinearLayout(this);
  l.setOrientation(LinearLayout.VERTICAL);
  l.addView(txt("MIXER"));
  String[] fx={"ECHO","REVERB","FLANGER","LOOP","SYNC"};
  for(String x:fx) l.addView(btn(x));
  return l;
 }
 void vol(){try{A.setVolume(1-cross,1-cross);B.setVolume(cross,cross);}catch(Exception e){}}
 protected void onActivityResult(int q,int c,Intent data){
  super.onActivityResult(q,c,data);
  if(c!=RESULT_OK||data==null)return;
  Uri u=data.getData();
  MediaPlayer m=deck==0?A:B;
  try{
   m.reset();m.setDataSource(this,u);m.prepare();vol();m.start();
   if(deck==0)nA.setText(u.getLastPathSegment());else nB.setText(u.getLastPathSegment());
  }catch(Exception e){Toast.makeText(this,"Load failed",Toast.LENGTH_LONG).show();}
 }
}