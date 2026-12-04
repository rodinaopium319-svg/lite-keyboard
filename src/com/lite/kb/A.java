package com.lite.kb;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class A extends Activity implements SeekBar.OnSeekBarChangeListener, View.OnClickListener {
    static final String[] N = {"Font weight (normal - bold)", "Key size (70% - 100%)", "Keyboard height (160 - 320 dp)"};
    static final int[] M = {100, 30, 160}, D = {0, 20, 60};
    SharedPreferences p;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = getSharedPreferences("p", 0);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);
        l.setPadding(32, 32, 32, 32);
        for (int i = 0; i < 3; i++) {
            TextView t = new TextView(this);
            t.setText(N[i]);
            SeekBar s = new SeekBar(this);
            s.setMax(M[i]);
            s.setProgress(p.getInt("s" + i, D[i]));
            s.setTag(i);
            s.setOnSeekBarChangeListener(this);
            l.addView(t);
            l.addView(s);
        }
        Button k = new Button(this);
        k.setText("Enable keyboard");
        k.setOnClickListener(this);
        l.addView(k);
        setContentView(l);
    }

    public void onClick(View v) { startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)); }
    public void onProgressChanged(SeekBar s, int v, boolean u) { p.edit().putInt("s" + s.getTag(), v).apply(); }
    public void onStartTrackingTouch(SeekBar s) {}
    public void onStopTrackingTouch(SeekBar s) {}
}
