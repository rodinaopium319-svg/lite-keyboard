package com.lite.kb;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;

public class I extends InputMethodService {
    static final String[][] R = {
        "ج ح خ ه ع غ ف ق ص ض".split(" "), "ك م ن ت ا ل ب ي س ش".split(" "),
        "⌫ ث ة و ر ز د ذ ط ظ".split(" "), "↵ ههه _ لصق".split(" ")};
    final Handler h = new Handler();
    Runnable rep;
    V v;
    int sw, sk = 20, sh = 60;

    class V extends View {
        final Paint c = new Paint(), t = new Paint(1);
        V() {
            super(I.this);
            t.setColor(-1); t.setTextAlign(Paint.Align.CENTER);
        }
        @Override protected void onMeasure(int w, int hh) { setMeasuredDimension(MeasureSpec.getSize(w), (int) ((160 + sh) * getResources().getDisplayMetrics().density)); }
        // key slots per row: letters weigh 1, space 8, enter 2; Arabic is laid out right to left
        float wt(String k) { return k.equals("_") ? 4 : k.length() > 1 ? 1.5f : 1; }
        @Override protected void onDraw(Canvas cv) {
            cv.drawColor(0xFF111111);
            float H = getHeight() / 4f, W = getWidth();
            t.setTextSize(H * 0.45f);
            t.setStyle(Paint.Style.FILL_AND_STROKE); t.setStrokeWidth(sw * H * 0.0006f);
            float m = (1 - (70 + sk) / 100f) / 2;
            for (int i = 0; i < 4; i++) {
                String[] s = R[i]; float tot = 0, a = 0;
                for (String q : s) tot += wt(q);
                for (int j = 0; j < s.length; j++) {
                    float w = wt(s[j]) * W / tot, x = W - a - w; a += w;
                    c.setColor(0xFF2A2A2A);
                    cv.drawRect(x + 2 + w * m, i * H + 2 + H * m, x + w - 2 - w * m, (i + 1) * H - 2 - H * m, c);
                    if (!s[j].equals("_")) cv.drawText(s[j], x + w / 2, i * H + H * 0.65f, t);
                }
            }
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a == 0 || a == 5) {
                int n = e.getActionIndex();
                int i = (int) (e.getY(n) / (getHeight() / 4f));
                if (i < 0 || i > 3) return true;
                String[] s = R[i]; float tot = 0, a2 = 0, W = getWidth();
                for (String q : s) tot += wt(q);
                float px = W - e.getX(n);
                for (int j = 0; j < s.length; j++) {
                    float w = wt(s[j]) * W / tot;
                    if (px >= a2 && px < a2 + w) { key(s[j]); break; }
                    a2 += w;
                }
            } else if (a == 1 || a == 3 || a == 6) h.removeCallbacks(rep);
            return true;
        }
    }

    void key(String k) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        if (k.equals("⌫")) {
            ic.deleteSurroundingText(1, 0);
            h.removeCallbacks(rep);
            rep = new Runnable() { public void run() {
                InputConnection c = getCurrentInputConnection();
                if (c != null) c.deleteSurroundingText(1, 0);
                h.postDelayed(this, 30);
            } };
            h.postDelayed(rep, 260);
        } else if (k.equals("↵")) {
            ic.sendKeyEvent(new KeyEvent(0, 66)); ic.sendKeyEvent(new KeyEvent(1, 66));
        } else if (k.equals("_")) ic.commitText(" ", 1);
        else if (k.equals("ههه")) ic.commitText("هههههههههههههههههههههههههههههههههه", 1);
        else if (k.equals("لصق")) {
            ClipData d = ((ClipboardManager) getSystemService("clipboard")).getPrimaryClip();
            if (d != null && d.getItemCount() > 0) ic.commitText(d.getItemAt(0).coerceToText(this), 1);
        } else ic.commitText(k, 1);
    }

    @Override public View onCreateInputView() { return v = new V(); }
    @Override public void onStartInputView(android.view.inputmethod.EditorInfo e, boolean r) {
        android.content.SharedPreferences p = getSharedPreferences("p", 0);
        sw = p.getInt("s0", 0); sk = p.getInt("s1", 20); sh = p.getInt("s2", 60);
        if (v != null) { v.requestLayout(); v.invalidate(); }
    }
    @Override public boolean onEvaluateFullscreenMode() { return false; }
}
