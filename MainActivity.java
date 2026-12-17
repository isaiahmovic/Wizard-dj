package com.wizard.dj.app;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    MediaPlayer A = new MediaPlayer();
    MediaPlayer B = new MediaPlayer();
    int deck = 0;
    float cross = 0.5f;
    TextView nA, nB, tA, tB;
    SeekBar wA, wB;
    Handler h = new Handler();

    public void onCreate(Bundle s) {
        super.onCreate(s);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setBackgroundColor(Color.BLACK);
        r.setPadding(10,10,10,10);

        LinearLayout waves = new LinearLayout(this);
        wA = new SeekBar(this); wA.setMax(1000);
        wB = new SeekBar(this); wB.setMax(1000);
        waves.addView(wA, lp()); waves.addView(wB, lp());
        r.addView(waves);

        LinearLayout names = new LinearLayout(this);
        nA = txt("DECK A - LOAD MP3");
        nB = txt("DECK B - LOAD MP3");
        names.addView(nA, lp()); names.addView(nB, lp());
        r.addView(names);

        LinearLayout decks = new LinearLayout(this);
        decks.addView(deckView(0), lp());
        decks.addView(mixer());
        decks.addView(deckView(1), lp());
        r.addView(decks, new LinearLayout.LayoutParams(-1,0,1));

        r.addView(txt("◀ CROSSFADER ▶"));
        SeekBar c = new SeekBar(this);
        c.setMax(100); c.setProgress(50);
        c.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int p,boolean u){ cross=p/100f; vol(); }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        r.addView(c);

        LinearLayout pads = new LinearLayout(this);
        String[] p = {"KICK","SNARE","HAT","CLAP","ALARM","SIREN","HORN","ECHO"};
        for (String x : p) {
            Button b = btn(x);
            b.setOnClickListener(v -> tone(x));
            pads.addView(b, lp());
        }
        r.addView(pads);
        setContentView(r);
        tick();
    }

    LinearLayout.LayoutParams lp(){ return new LinearLayout.LayoutParams(0,-2,1); }

    TextView txt(String t){
        TextView v = new TextView(this);
        v.setText(t); v.setTextColor(Color.CYAN);
        v.setGravity(Gravity.CENTER); v.setTextSize(13);
        return v;
    }

    Button btn(String t){
        Button b = new Button(this);
        b.setText(t); b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.rgb(30,30,45));
        return b;
    }

    View deckView(int d){
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);

        Jog j = new Jog(d==0 ? Color.CYAN : Color.MAGENTA);
        j.setOnTouchListener((v,e) -> {
            MediaPlayer m = d==0 ? A : B;
            try {
                if (e.getAction()==MotionEvent.ACTION_MOVE && m.getDuration()>0) {
                    int pos = m.getCurrentPosition() + (e.getX()>v.getWidth()/2 ? 300 : -300);
                    m.seekTo(Math.max(0, Math.min(m.getDuration(), pos)));
                }
            } catch(Exception ex){}
            return true;
        });
        l.addView(j, new LinearLayout.LayoutParams(-1,0,1));

        TextView time = txt("0:00");
        l.addView(time);
        if (d==0) tA=time; else tB=time;

        Button load = btn("LOAD MP3");
        load.setOnClickListener(v -> {
            deck=d;
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("audio/*");
            startActivityForResult(i,1);
        });
        l.addView(load);

        Button play = btn("▶ PLAY / ❚❚ PAUSE");
        play.setOnClickListener(v -> {
            MediaPlayer m=d==0?A:B;
            try{ if(m.isPlaying()) m.pause(); else m.start(); }catch(Exception e){}
        });
        l.addView(play);

        Button cue = btn("CUE");
        cue.setOnClickListener(v -> {
            MediaPlayer m=d==0?A:B;
            try{ m.pause(); m.seekTo(0); }catch(Exception e){}
        });
        l.addView(cue);

        l.addView(txt("PITCH"));
        SeekBar ps=new SeekBar(this);
        ps.setMax(40); ps.setProgress(20);
        ps.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int p,boolean u){
                try{ (d==0?A:B).setPlaybackParams(new PlaybackParams().setSpeed(0.8f+p*0.01f)); }catch(Exception e){}
            }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        l.addView(ps);
        return l;
    }

    View mixer(){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.addView(txt("MIXER"));
        String[] fx={"ECHO","REVERB","FLANGER","GATE","LOOP 4","SYNC","FX ON"};
        for(String x:fx){
            Button b=btn(x);
            b.setOnClickListener(v->Toast.makeText(this,x,Toast.LENGTH_SHORT).show());
            l.addView(b);
        }
        return l;
    }

    void vol(){
        try{ A.setVolume(1-cross,1-cross); B.setVolume(cross,cross); }catch(Exception e){}
    }

    void tone(String x){
        ToneGenerator tg=new ToneGenerator(AudioManager.STREAM_MUSIC,100);
        int t=ToneGenerator.TONE_PROP_BEEP;
        if(x.equals("ALARM")) t=ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD;
        if(x.equals("HORN")) t=ToneGenerator.TONE_DTMF_0;
        if(x.equals("SIREN")) t=ToneGenerator.TONE_CDMA_HIGH_L;
        tg.startTone(t,400);
    }

    protected void onActivityResult(int q,int c,Intent data){
        super.onActivityResult(q,c,data);
        if(c!=RESULT_OK || data==null) return;
        Uri u=data.getData();
        MediaPlayer m=deck==0?A:B;
        try{
            m.reset(); m.setDataSource(this,u); m.prepare(); vol(); m.start();
            (deck==0?nA:nB).setText(u.getLastPathSegment());
        }catch(Exception e){
            Toast.makeText(this,"Load failed",Toast.LENGTH_LONG).show();
        }
    }

    void tick(){
        h.postDelayed(() -> {
            try{
                if(A.getDuration()>0){
                    wA.setProgress(A.getCurrentPosition()*1000/A.getDuration());
                    tA.setText(fmt(A.getCurrentPosition()));
                }
                if(B.getDuration()>0){
                    wB.setProgress(B.getCurrentPosition()*1000/B.getDuration());
                    tB.setText(fmt(B.getCurrentPosition()));
                }
            }catch(Exception e){}
            tick();
        },500);
    }

    String fmt(int ms){ return (ms/60000)+":"+String.format("%02d",(ms/1000)%60); }

    class Jog extends View {
        int col; float a=0;
        Jog(int c){ super(MainActivity.this); col=c; }
        protected void onDraw(Canvas cv){
            a+=3;
            int x=getWidth()/2, y=getHeight()/2;
            int r=Math.min(x,y)-8;
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(Color.rgb(25,25,35));
            cv.drawCircle(x,y,r,p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(8); p.setColor(col);
            cv.drawCircle(x,y,r-4,p);
            cv.drawCircle(x,y,r/3,p);
            cv.drawLine(x,y,
                (float)(x+r*Math.cos(Math.toRadians(a))),
                (float)(y+r*Math.sin(Math.toRadians(a))),p);
            invalidate();
        }
    }
}