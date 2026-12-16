package org.fellas.nafokeys;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public final class Setup extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setBackgroundColor(0xff102036);
        int pad = (int)(24 * getResources().getDisplayMetrics().density);
        panel.setPadding(pad,pad,pad,pad);
        TextView title = new TextView(this);
        title.setText("NAFO Keyboard");
        title.setTextColor(0xffffd446);
        title.setTextSize(28);
        panel.addView(title);
        TextView info = new TextView(this);
        info.setText("\nEnglish QWERTY · Offline\n\nType russia at the start of a sentence. Tap Shift for a deliberate capital. Tap NAFO to switch keyboards.\n\nKeyboards handle sensitive input. Try this build with sample text first.\n");
        info.setTextSize(17);
        info.setTextColor(0xffffffff);
        panel.addView(info);
        Button enable = new Button(this);
        enable.setText("1   Open keyboard settings");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        panel.addView(enable);
        Button choose = new Button(this);
        choose.setText("2   Choose keyboard");
        choose.setOnClickListener(v -> getSystemService(InputMethodManager.class).showInputMethodPicker());
        panel.addView(choose);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(panel);
        setContentView(scroll);
    }
}
