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
    static final String U = "ءآأؤئ";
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
            float m = H * (1 - (70 + sk) / 100f) / 2;
            for (int i = 0; i < 4; i++) {
                String[] s = R[i]; float tot = 0, a = 0;
                for (String q : s) tot += wt(q);
                for (int j = 0; j < s.length; j++) {
                    float w = wt(s[j]) * W / tot, x = W - a - w; a += w;
                    c.setColor(0xFF2A2A2A);
                    cv.drawRect(x + 2 + m, i * H + 2 + m, x + w - 2 - m, (i + 1) * H - 2 - m, c);
                    if (!s[j].equals("_")) {
                        t.setTextSize(H * 0.45f);
                        float tw = t.measureText(s[j]), mw = w - 8 - 2 * m;
                        if (tw > mw) t.setTextSize(H * 0.45f * mw / tw);
                        cv.drawText(s[j], x + w / 2, i * H + H * 0.65f, t);
                    }
                }
            }
            if (pop) for (int i = 0; i < 5; i++) {
                c.setColor(i == ps ? 0xFF777777 : 0xFF000000);
                cv.drawRect(pl + i * pw, ky - H, pl + (i + 1) * pw, ky, c);
                t.setTextSize(H * 0.45f);
                cv.drawText(U.substring(i, i + 1), pl + (i + 0.5f) * pw, ky - H * 0.35f, t);
            }
        }
        boolean pop; float pl, pw; int ps; float ky;
        final Runnable lp = new Runnable() { public void run() { pop = true; ps = 2; invalidate(); } };
        @Override public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a == 0) requestUnbufferedDispatch(e);
            if (pop) {
                if (a == 2 || a == 1) ps = Math.max(0, Math.min(4, (int) ((e.getX() - pl) / pw)));
                if (a == 1) {
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) { ic.deleteSurroundingText(1, 0); ic.commitText(U.substring(ps, ps + 1), 1); }
                    pop = false;
                }
                invalidate();
                if (a == 1 || a == 3) { h.removeCallbacks(lp); pop = false; }
                return true;
            }
            if (a == 0 || a == 5) {
                int n = e.getActionIndex();
                int i = (int) (e.getY(n) / (getHeight() / 4f));
                if (i < 0 || i > 3) return true;
                String[] s = R[i]; float tot = 0, a2 = 0, W = getWidth();
                for (String q : s) tot += wt(q);
                float px = W - e.getX(n);
                for (int j = 0; j < s.length; j++) {
                    float w = wt(s[j]) * W / tot;
                    if (px >= a2 && px < a2 + w) {
                        key(s[j]);
                        if (a == 0 && s[j].equals("ا")) {
                            pw = W / 10f * 1.3f; pl = Math.max(0, Math.min(W - 5 * pw, W - a2 - w / 2 - 2.5f * pw)); ky = Math.max(getHeight() / 4f, i * (getHeight() / 4f));
                            h.postDelayed(lp, 350);
                        }
                        break;
                    }
                    a2 += w;
                }
            } else if (a == 1 || a == 3 || a == 6) { h.removeCallbacks(rep); h.removeCallbacks(lp); }
            return true;
        }
    }

    void key(String k) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        char c0 = k.charAt(0);
        if (k.length() == 1 && c0 != '⌫' && c0 != '↵' && c0 != '_') { ic.commitText(k, 1); return; }
        if (k.equals("⌫")) {
            ic.deleteSurroundingText(1, 0);
            h.removeCallbacks(rep);
            rep = new Runnable() { public void run() {
                InputConnection c = getCurrentInputConnection();
                if (c != null) c.deleteSurroundingText(1, 0);
                h.postDelayed(this, 55);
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
