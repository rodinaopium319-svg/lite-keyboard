package com.lite.kb;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;

public class A extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        finish();
    }
}
