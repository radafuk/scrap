package org.fellas.nafokeys;

import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.Locale;

public final class Keys extends InputMethodService {
    private final Casing casing = new Casing();
    private LinearLayout board;
    private boolean shift, symbols, sentences;

    @Override public boolean onEvaluateFullscreenMode() { return false; }

    @Override public void onStartInput(EditorInfo field, boolean restarting) {
        super.onStartInput(field, restarting);
        if (casing.active()) release();
        int t = field.inputType;
        int kind = t & InputType.TYPE_MASK_CLASS;
        int variation = t & InputType.TYPE_MASK_VARIATION;
        sentences = kind == InputType.TYPE_CLASS_TEXT
            && (variation == InputType.TYPE_TEXT_VARIATION_NORMAL
                || variation == InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE
                || variation == InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE)
            && (t & InputType.TYPE_TEXT_FLAG_CAP_SENTENCES) != 0
            && (t & InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) == 0;
        symbols = kind == InputType.TYPE_CLASS_NUMBER || kind == InputType.TYPE_CLASS_PHONE
                || kind == InputType.TYPE_CLASS_DATETIME;
        shift = false;
        if (board != null) drawKeys();
    }

    private void release() {
        casing.reset();
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.finishComposingText();
    }

    @Override public void onFinishInput() {
        casing.reset();
        super.onFinishInput();
    }

    @Override public void onFinishInputView(boolean finishing) {
        casing.reset();
        super.onFinishInputView(finishing);
    }

    @Override public void onUpdateSelection(int os, int oe, int s, int e, int start, int end) {
        super.onUpdateSelection(os, oe, s, e, start, end);
        if (casing.active() && (start < 0 || s != end || e != end)) release();
    }

    private void tap(String key) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        switch (key) {
            case "⇧":
                shift = !shift;
                drawKeys();
                return;
            case "123": case "ABC":
                symbols = !symbols;
                shift = false;
                drawKeys();
                return;
            case "⌫":
                if (!casing.active()) sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                else write(ic, casing.back());
                return;
            case "NAFO": case "↵":
                if (casing.active()) ic.commitText(casing.finish(false), 1);
                if (key.equals("NAFO"))
                    getSystemService(InputMethodManager.class).showInputMethodPicker();
                else if (!sendDefaultEditorAction(true)) sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
                break;
            default:
                char c = key.equals("space") ? ' ' : key.charAt(0);
                boolean auto = sentences && !shift && !casing.active() && c >= 'a' && c <= 'z'
                    && ic.getCursorCapsMode(InputType.TYPE_TEXT_FLAG_CAP_SENTENCES) != 0;
                write(ic, casing.key(c, auto));
        }
        if (shift) { shift = false; drawKeys(); }
    }

    private void write(InputConnection ic, String value) {
        if (!casing.active()) ic.commitText(value, 1);
        else if (!ic.setComposingText(value, 1)) release();
    }

    @Override public View onCreateInputView() {
        board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        board.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        board.setBackgroundColor(0xff102036);
        drawKeys();
        return board;
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private void drawKeys() {
        board.removeAllViews();
        if (symbols) {
            row("1234567890", false);
            row("@#$%&-+()/", false);
            row("!?*=:;_~", true);
            row("[]{}<>^|", false);
        } else {
            row("qwertyuiop", false);
            row("asdfghjkl", false);
            row("zxcvbnm", true);
        }
        LinearLayout bottom = line();
        add(bottom, symbols ? "ABC" : "123", 1.5f);
        add(bottom, "NAFO", 1.6f);
        add(bottom, ",", 1);
        add(bottom, "space", 3);
        add(bottom, ".", 1);
        add(bottom, "↵", 1.5f);
    }

    private LinearLayout line() {
        LinearLayout line = new LinearLayout(this);
        int height = Math.min(54, getResources().getConfiguration().screenHeightDp / 10);
        board.addView(line, -1, dp(height));
        return line;
    }

    private void row(String chars, boolean controls) {
        LinearLayout line = line();
        if (controls) add(line, symbols ? "'" : "⇧", 1.4f);
        if (shift) chars = chars.toUpperCase(Locale.ROOT);
        for (int i = 0; i < chars.length(); i++) add(line, chars.substring(i,i+1), 1);
        if (controls) add(line, "⌫", 1.4f);
        else if (chars.length() == 9) add(line, "'", 1);
        else if (symbols && chars.length() == 8) { add(line, "\"", 1); add(line, "\\", 1); }
    }

    private void add(LinearLayout line, String label, float weight) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setPadding(0,0,0,0);
        b.setTextSize(label.length() > 1 ? 13 : 20);
        b.setSingleLine();
        if (label.equals("NAFO")) b.setContentDescription("Switch keyboard");
        if (label.equals("⇧")) b.setContentDescription(shift ? "Shift on" : "Shift off");
        if (label.equals("⌫")) b.setContentDescription("Backspace");
        if (label.equals("↵")) b.setContentDescription("Enter");
        boolean gold = label.equals("NAFO") || (label.equals("⇧") && shift);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(7));
        bg.setColor(gold ? 0xffffd446 : label.equals("↵") ? 0xff1565cf : 0xff293f5b);
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x55ffffff), bg, null));
        b.setTextColor(gold ? 0xff102036 : 0xffffffff);
        b.setOnClickListener(v -> tap(label));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,-1,weight);
        int m = dp(2);
        p.setMargins(m,m,m,m);
        line.addView(b,p);
    }
}
