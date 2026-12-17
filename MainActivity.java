package com.wizard.dj;
import android.app.*;
import android.os.*;
import android.widget.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle s){
  super.onCreate(s);
  TextView t=new TextView(this);
  t.setText("WIZARD DJ WORKS");
  t.setTextSize(30);
  setContentView(t);
 }
}