package com.wizarddj.app;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;

public class MainActivity extends Activity {
 MediaPlayer A=new MediaPlayer(),B=new MediaPlayer();
 int loadDeck=0; float cross=0.5f;
 TextView nameA,nameB,timeA,timeB;
 SeekBar waveA,waveB;
 Handler h=new Handler();

 protected void onCreate(Bundle s){
  super.onCreate(s);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  root.setBackgroundColor(Color.BLACK); root.setPadding(12,12,12,12);

  LinearLayout waves=new LinearLayout(this);
  waveA=wave(); waveB=wave();
  waves.addView(waveA,lp(1)); waves.addView(waveB,lp(1));
  root.addView(waves);

  LinearLayout names=new LinearLayout(this);
  nameA=txt("DECK A - LOAD MP3"); nameB=txt("DECK B - LOAD MP3");
  names.addView(nameA,lp(1)); names.addView(nameB,lp(1));
  root.addView(names);

  LinearLayout decks=new LinearLayout(this);
  decks.addView(deck(0),lp(1));
  decks.addView(mixer(),new LinearLayout.LayoutParams(220,-1));
  decks.addView(deck(1),lp(1));
  root.addView(decks,new LinearLayout