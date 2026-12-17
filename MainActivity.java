package com.wizard.dj;
import android.app.*;import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.media.*;import android.net.*;import android.os.*;import android.view.*;import android.widget.*;import java.nio.*;import java.util.*;
public class MainActivity extends Activity{
 MediaPlayer[] p=new MediaPlayer[2];float[] pitch={1,1},vol={1,1};int[] cue={0,0};int[][] hot=new int[2][8];int[] mode={2,2};
 TextView[] title=new TextView[2],jog=new TextView[2];Button[] play=new Button[2];
 LinearLayout[] padsBox=new LinearLayout[2];Wave[] wave=new Wave[2];int loading=-1;boolean fxOn=false;
 String[] modes={"HOT","SMP","FX","STEMS"};
 class Wave extends View{
  int[] amp=new int[120];int deck;Wave(int d){super(MainActivity.this);deck=d;Arrays.fill(amp,20);}
  protected void onDraw(Canvas c){super.onDraw(c);Paint pt=new Paint();int W=getWidth(),H=getHeight();
   float prog=0;try{if(p[deck]!=null&&p[deck].getDuration()>0)prog=(float)p[deck].getCurrentPosition()/p[deck].getDuration();}catch(Exception e){}
   for(int i=0;i<amp.length;i++){float x=i*W/amp.length;float h=Math.max(4,amp[i]*H/100f);
    pt.setColor(i<prog*amp.length?(deck==0?Color.rgb(0,170,255):Color.rgb(255,140,0)):Color.GRAY);
    c.drawRect(x,H/2-h/2,x+3,H/2+h/2,pt);}
   pt.setColor(Color.WHITE);c.drawRect(prog*W,0,prog*W+3,H,pt);}
  public boolean onTouchEvent(MotionEvent e){if(p[deck]!=null&&e.getAction()==0)
   p[deck].seekTo((int)(e.getX()/getWidth()*p[deck].getDuration()));return true;}
 }
 protected void onCreate(Bundle b){super.onCreate(b);setRequestedOrientation(0);
  getWindow().setFlags(1024,1024);getWindow().getDecorView().setSystemUiVisibility(5894);
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(Color.rgb(14,14,18));
  LinearLayout decks=new LinearLayout(this);
  decks.addView(deck(0),new LinearLayout.LayoutParams(0,-1,3));
  decks.addView(mixer(),new LinearLayout.LayoutParams(0,-1,1));
  decks.addView(deck(1),new LinearLayout.LayoutParams(0,-1,3));
  root.addView(decks,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout bottom=new LinearLayout(this);bottom.setGravity(17);bottom.setPadding(16,0,16,4);
  TextView a=new TextView(this);a.setText("A ◀ ");a.setTextColor(Color.rgb(0,170,255));bottom.addView(a);
  SeekBar cross=new SeekBar(this);cross.setMax(100);cross.setProgress(50);
  cross.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int v,boolean u){vol[0]=1-v/100f;vol[1]=v/100f;applyVol();}
   public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
  bottom.addView(cross,new LinearLayout.LayoutParams(0,36,1));
  TextView bb=new TextView(this);bb.setText(" ▶ B");bb.setTextColor(Color.rgb(255,140,0));bottom.addView(bb);
  root.addView(bottom);setContentView(root);
  new Thread(()->{while(true){try{Thread.sleep(200);}catch(Exception e){}
   runOnUiThread(()->{for(int i=0;i<2;i++){wave[i].invalidate();
    try{if(p[i]!=null&&p[i].isPlaying()){jog[i].setRotation(jog[i].getRotation()+20);
     jog[i].setText("BPM "+(int)(128*pitch[i])+"\n◉\n"+fmt(p[i].getCurrentPosition()));}}catch(Exception e){}}});}}).start();
 }
 String fmt(int ms){int s=ms/1000;return s/60+":"+String.format("%02d",s%60);}
 GradientDrawable bg(int c){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(10);return g;}
 Button btn(String s,int c){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setBackground(bg(c));
  b.setPadding(2,2,2,2);b.setLayoutParams(new LinearLayout.LayoutParams(0,68,1));return b;}
 LinearLayout deck(final int i){
  int col=i==0?Color.rgb(0,150,255):Color.rgb(255,130,0);
  LinearLayout d=new LinearLayout(this);d.setOrientation(1);d.setPadding(6,4,6,4);d.setBackground(bg(Color.rgb(28,28,34)));
  LinearLayout top=new LinearLayout(this);
  Button load=btn("♪ LOAD",col);load.setOnClickListener(v->{loading=i;Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT);in.setType("audio/*");startActivityForResult(in,1);});
  title[i]=new TextView(this);title[i].setText(" Tap to load");title[i].setTextColor(Color.LTGRAY);title[i].setTextSize(12);title[i].setSingleLine(true);
  top.addView(load);top.addView(title[i],new LinearLayout.LayoutParams(0,68,2));d.addView(top);
  wave[i]=new Wave(i);wave[i].setBackgroundColor(Color.rgb(10,10,14));d.addView(wave[i],new LinearLayout.LayoutParams(-1,90));
  LinearLayout mid=new LinearLayout(this);mid.setGravity(17);
  LinearLayout filt=new LinearLayout(this);filt.setOrientation(1);
  for(String s:new String[]{"LP","HP","LOOP","BRAKE"}){
   Button f=btn(s,Color.rgb(45,45,55));f.setTextSize(10);f.setLayoutParams(new LinearLayout.LayoutParams(-1,48));
   f.setOnClickListener(v->{if(s.equals("BRAKE"))brake(i);
    else if(s.equals("LOOP")&&p[i]!=null)p[i].seekTo(Math.max(0,p[i].getCurrentPosition()-2000));
    else Toast.makeText(this,s+" soon",0).show();});filt.addView(f);}
  mid.addView(filt,new LinearLayout.LayoutParams(0,-2,1));
  jog[i]=new TextView(this);jog[i].setText("BPM 0\n◉\n0:00");jog[i].setTextColor(col);jog[i].setGravity(17);jog[i].setTextSize(13);
  GradientDrawable cir=new GradientDrawable();cir.setShape(1);cir.setColor(Color.rgb(20,20,26));cir.setStroke(6,col);jog[i].setBackground(cir);
  jog[i].setOnTouchListener(new View.OnTouchListener(){float lx;
   public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0)lx=e.getX();
    if(e.getAction()==2&&p[i]!=null){float dx=e.getX()-lx;lx=e.getX();jog[i].setRotation(jog[i].getRotation()+dx);
     p[i].seekTo(Math.max(0,p[i].getCurrentPosition()+(int)dx*8));}return true;}});
  mid.addView(jog[i],new LinearLayout.LayoutParams(160,160));
  mid.addView(new TextView(this),new LinearLayout.LayoutParams(0,-2,1));d.addView(mid);
  SeekBar ps=new SeekBar(this);ps.setMax(40);ps.setProgress(20);
  ps.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int v,boolean u){pitch[i]=.8f+v/100f;applyPitch(i);}
   public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
  d.addView(ps,new LinearLayout.LayoutParams(-1,34));
  LinearLayout tabs=new LinearLayout(this);
  for(int m=0;m<4;m++){final int mm=m;Button t=btn(modes[m],Color.rgb(55,55,65));t.setTextSize(11);
   t.setOnClickListener(v->{mode[i]=mm;buildPads(i);});tabs.addView(t);}
  d.addView(tabs);
  padsBox[i]=new LinearLayout(this);padsBox[i].setOrientation(1);d.addView(padsBox[i]);buildPads(i);
  LinearLayout bot=new LinearLayout(this);
  Button cueB=btn("CUE",Color.rgb(60,60,70));
  cueB.setOnClickListener(v->{if(p[i]==null)return;if(p[i].isPlaying())p[i].seekTo(cue[i]);else cue[i]=p[i].getCurrentPosition();});
  play[i]=btn("▶ PLAY",col);play[i].setOnClickListener(v->toggle(i));
  Button sync=btn("SYNC",Color.rgb(60,60,70));sync.setOnClickListener(v->{pitch[i]=pitch[1-i];applyPitch(i);});
  bot.addView(cueB);bot.addView(play[i]);bot.addView(sync);d.addView(bot);return d;
 }
 void buildPads(final int i){padsBox[i].removeAllViews();
  String[][] labels={{"1","2","3","4","5","6","7","8"},{"HAAAA","AAAH","BEST DJ","FAYA","FEVER","FIRE","HOE","HORN"},
   {"Landing","Echo Out","Reverb","Gate","Flanger","Alarm","Hydrant","Chop"},{"DRUMS","BASS","MELODY","VOCALS","FX1","FX2","FX3","INSTRU"}};
  for(int r=0;r<2;r++){LinearLayout row=new LinearLayout(this);
   for(int c=0;c<4;c++){final int n=r*4+c;Button pad=btn(labels[mode[i]][n],Color.rgb(42,42,52));pad.setTextSize(10);
    pad.setOnClickListener(v->padTap(i,n));row.addView(pad);}padsBox[i].addView(row);}}
 void padTap(int i,int n){
  if(mode[i]==0){if(p[i]==null)return;if(hot[i][n]==0)hot[i][n]=p[i].getCurrentPosition();else p[i].seekTo(hot[i][n]);}
  else if(mode[i]==1)new ToneGenerator(3,100).startTone(24+n,400);
  else if(mode[i]==2)fx(i,n);else Toast.makeText(this,"STEMS soon",0).show();}
 LinearLayout mixer(){LinearLayout m=new LinearLayout(this);m.setOrientation(1);m.setGravity(17);
  TextView t=new TextView(this);t.setText("🧙 WIZARD");t.setTextColor(Color.CYAN);t.setGravity(17);t.setTextSize(12);m.addView(t);
  for(String s:new String[]{"HIGH","MID","LOW","FILTER"}){
   TextView l=new TextView(this);l.setText(s);l.setTextColor(Color.WHITE);l.setGravity(17);l.setTextSize(10);m.addView(l);
   SeekBar sb=new SeekBar(this);sb.setMax(100);sb.setProgress(50);m.addView(sb,new LinearLayout.LayoutParams(-1,34));}return m;}
 void toggle(int i){if(p[i]==null)return;
  if(p[i].isPlaying()){p[i].pause();play[i].setText("▶ PLAY");}
  else{p[i].start();applyPitch(i);play[i].setText("⏸ PAUSE");}}
 void applyPitch(int i){try{if(p[i]!=null&&p[i].isPlaying())setSpeed(i,pitch[i]);}catch(Exception e){}}
 void applyVol(){for(int i=0;i<2;i++)try{if(p[i]!=null)p[i].setVolume(vol[i],vol[i]);}catch(Exception e){}}
 void setSpeed(int i,float s){try{p[i].setPlaybackParams(p[i].getPlaybackParams().setSpeed(s));}catch(Exception e){}}
 void brake(int i){if(p[i]==null||!p[i].isPlaying())return;
  new Thread(()->{try{for(float s=pitch[i];s>.15f;s-=.1f){float x=s;runOnUiThread(()->setSpeed(i,x));Thread.sleep(90);}
   runOnUiThread(()->{p[i].pause();play[i].setText("▶ PLAY");});}catch(Exception e){}}).start();}
 void fx(int i,int n){
  if(n==5){new ToneGenerator(3,100).startTone(ToneGenerator.TONE_PROP_BEEP,700);return;}
  if(p[i]==null||!p[i].isPlaying())return;fxOn=!fxOn;if(!fxOn){applyPitch(i);applyVol();return;}
  new Thread(()->{try{while(fxOn){
   if(n==0){for(float s=.5f;s<1.4f&&fxOn;s+=.1f){float x=s;runOnUiThread(()->setSpeed(i,x));Thread.sleep(80);}fxOn=false;runOnUiThread(()->applyPitch(i));}
   else if(n==1||n==2){for(float v=vol[i];v>0&&fxOn;v-=.1f){float x=v;runOnUiThread(()->p[i].setVolume(x,x));Thread.sleep(120);}fxOn=false;runOnUiThread(()->{p[i].pause();play[i].setText("▶ PLAY");applyVol();});}
   else if(n==3||n==7){runOnUiThread(()->p[i].setVolume(0,0));Thread.sleep(150);runOnUiThread(()->applyVol());Thread.sleep(150);}
   else{runOnUiThread(()->setSpeed(i,pitch[i]*1.06f));Thread.sleep(180);runOnUiThread(()->setSpeed(i,pitch[i]*.94f));Thread.sleep(180);}
  }}catch(Exception e){}}).start();}
 void loadWave(final int i,final Uri uri){
  new Thread(()->{try{MediaExtractor ex=new MediaExtractor();ex.setDataSource(this,uri,null);
   for(int t=0;t<ex.getTrackCount();t++)if(ex.getTrackFormat(t).getString(MediaFormat.KEY_MIME).startsWith("audio")){ex.selectTrack(t);break;}
   ArrayList<Integer> list=new ArrayList<>();ByteBuffer buf=ByteBuffer.allocate(65536);
   while(true){int size=ex.readSampleData(buf,0);if(size<0)break;list.add(Math.min(100,size/40));ex.advance();}
   ex.release();int[] amp=new int[120];
   for(int k=0;k<120;k++){int idx=k*list.size()/120;amp[k]=list.isEmpty()?20:Math.max(8,list.get(Math.min(idx,list.size()-1)));}
   runOnUiThread(()->{wave[i].amp=amp;wave[i].invalidate();});
  }catch(Exception e){}}).start();}
 protected void onActivityResult(int r,int res,Intent data){super.onActivityResult(r,res,data);
  if(res!=RESULT_OK||data==null||loading<0)return;Uri uri=data.getData();int i=loading;
  try{if(p[i]!=null)p[i].release();p[i]=new MediaPlayer();p[i].setDataSource(this,uri);p[i].prepare();
   applyVol();cue[i]=0;hot[i]=new int[8];
   String name=uri.getLastPathSegment();title[i].setText(" ♪ "+name.substring(name.lastIndexOf('/')+1));
   loadWave(i,uri);
  }catch(Exception e){Toast.makeText(this,"Load failed",1).show();}}
}