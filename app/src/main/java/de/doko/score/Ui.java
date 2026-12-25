package de.doko.score;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

import static android.view.ViewGroup.LayoutParams.*;
import static de.doko.score.Art.Shape;
import static de.doko.score.Art.Shape.*;

/** Shared view components for screens and bottom sheets. Measurements are in dp. */
abstract class Ui extends Activity {
    static final int PAPER = 0xfff6f7f9, WHITE = 0xffffffff, FELT = 0xffffffff,
            GREEN = 0xff111111, INK = 0xff111111, MUTED = 0xff606773,
            FAINT = 0xffeceef2, LINE = 0xffe1e3e7, MINT = 0xffe5e8ed,
            GOLD = 0xff111111, ORANGE = 0xff111111, RED = 0xffbe3838, POSITIVE = 0xff187343;
    static final int FULL = MATCH_PARENT, AUTO = WRAP_CONTENT;
    static final Typeface HEAVY = Typeface.create("sans-serif",Typeface.BOLD);
    static final Typeface MEDIUM = Typeface.create("sans-serif-medium",Typeface.NORMAL);
    LinearLayout root, body;
    ScrollView scroll;
    Dialog dialog;

    boolean tablet() { return getResources().getConfiguration().screenWidthDp >= 840; }
    boolean compact() { return getResources().getConfiguration().screenHeightDp < 750; }
    int dp(float n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    int dim(int n) { return n <= 0 ? n : dp(n); }
    String str(int id, Object... args) { return getString(id,args); }

    LinearLayout stack() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    <T extends View> T add(LinearLayout parent, T v, int width, int height, float weight) {
        parent.addView(v, new LinearLayout.LayoutParams(dim(width), dim(height), weight));
        return v;
    }

    <T extends View> T put(LinearLayout parent, T v, int width, int height) {
        return add(parent,v,width,height,0);
    }

    <T extends View> T put(LinearLayout parent, T v) {
        return put(parent,v,parent.getOrientation()==LinearLayout.VERTICAL ? FULL : AUTO,AUTO);
    }
    <T extends View> T grow(LinearLayout parent, T v) { return add(parent,v,0,AUTO,1); }
    void gap(LinearLayout parent, int size) { put(parent,new View(this),size,size); }
    void pad(View v, int x, int y) { v.setPadding(dp(x),dp(y),dp(x),dp(y)); }

    void margin(View v, int left, int top, int right, int bottom) {
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams)v.getLayoutParams();
        lp.setMargins(dp(left),dp(top),dp(right),dp(bottom));
        v.setLayoutParams(lp);
    }

    GradientDrawable box(int color, int radius, int stroke) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(Math.min(radius,12)));
        if (stroke != 0) bg.setStroke(dp(1),stroke);
        return bg;
    }

    void tap(View v, int color, int radius, int border, Runnable action) {
        int ripple = 0x18000000;
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple),
                box(color,radius,border),box(WHITE,radius,0)));
        v.setFocusable(true);
        v.setOnClickListener(clicked -> action.run());
    }

    TextView text(String value, int size, int color, Typeface face) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setTypeface(face);
        v.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        v.setIncludeFontPadding(false);
        v.setLineSpacing(0,1.08f);
        if (size >= 22) v.setLetterSpacing(-.026f);
        return v;
    }

    TextView bold(String value, int size, int color) { return text(value,size,color,Typeface.DEFAULT_BOLD); }
    TextView normal(String value, int size) { return text(value,size,MUTED,Typeface.DEFAULT); }

    TextView center(TextView v) {
        v.setGravity(Gravity.CENTER);
        return v;
    }

    TextView single(TextView v) {
        v.setSingleLine();
        v.setEllipsize(TextUtils.TruncateAt.END);
        return v;
    }

    TextView caption(String label) {
        TextView v = text(label.toUpperCase(Locale.getDefault()),11,MUTED,MEDIUM);
        v.setLetterSpacing(.08f);
        return v;
    }

    Art icon(Shape shape, int color) { return new Art(this,shape,color); }

    Art iconButton(Shape shape, int color, String label, Runnable action) {
        Art v = icon(shape,color);
        v.setContentDescription(label);
        pad(v,11,11);
        tap(v,0,24,0,action);
        return v;
    }

    TextView avatar(int seat, String name, int size) {
        String initial = name.trim().isEmpty() ? String.valueOf(seat+1)
                : name.trim().substring(0,name.trim().offsetByCodePoints(0,1)).toUpperCase(Locale.getDefault());
        TextView v = center(bold(initial,size,MUTED));
        v.setBackground(box(FAINT,24,0));
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return v;
    }

    LinearLayout primary(String title, Shape shape, Runnable action) {
        LinearLayout b = row();
        b.setGravity(Gravity.CENTER);
        b.setMinimumHeight(dp(56));
        pad(b,12,10);
        if (shape != null) {
            put(b,icon(shape,WHITE),22,22);
            gap(b,9);
        }
        put(b,center(bold(title,17,WHITE)),AUTO,AUTO);
        tap(b,0xff282b31,10,0,action);
        b.setContentDescription(title);
        return b;
    }

    void footer(String title, Shape shape, Runnable action) {
        LinearLayout line = put(root,row());
        line.setGravity(Gravity.END);
        pad(line,20,12);
        line.setBackgroundColor(WHITE);
        put(line,primary(title,shape,action),tablet() ? 300 : FULL,AUTO);
    }

    EditText input(String value, String hint) {
        EditText e = new EditText(this);
        e.setSingleLine();
        e.setTextSize(16);
        e.setTextColor(INK);
        e.setTypeface(MEDIUM);
        e.setHintTextColor(0xff555555);
        e.setHint(hint);
        e.setFilters(new InputFilter[] { new InputFilter.LengthFilter(32) });
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS |
                InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        e.setBackground(null);
        e.setText(value);
        pad(e,0,0);
        e.setSelectAllOnFocus(true);
        e.setMinimumHeight(dp(48));
        return e;
    }

    void divider(LinearLayout parent) {
        View line = new View(this);
        line.setBackgroundColor(LINE);
        parent.addView(line,new LinearLayout.LayoutParams(FULL,Math.max(1,dp(.65f))));
    }

    void keyboardOff() {
        View focus = getCurrentFocus();
        if (focus != null) getSystemService(InputMethodManager.class)
                .hideSoftInputFromWindow(focus.getWindowToken(),0);
    }

    void page(boolean home) {
        keyboardOff();
        dismissSheet();
        getWindow().setStatusBarColor(WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR |
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        FrameLayout surface = new FrameLayout(this);
        surface.setBackgroundColor(PAPER);
        root = stack();
        root.setBackgroundColor(PAPER);
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        int max = Math.min(dp(1120),getResources().getDisplayMetrics().widthPixels);
        surface.addView(root,new FrameLayout.LayoutParams(max,FULL,Gravity.CENTER_HORIZONTAL));
        scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        body = stack();
        scroll.addView(body,new ScrollView.LayoutParams(FULL,AUTO));
        add(root,scroll,FULL,0,1);
        setContentView(surface);
        if (!home) pad(body,20,0);
    }

    void bar(String title, Shape end, String desc, Runnable click) {
        LinearLayout nav = row();
        pad(nav,8,2);
        nav.setBackgroundColor(WHITE);
        put(nav,iconButton(BACK,INK,str(R.string.back),this::onBackPressed),48,48);
        grow(nav,center(single(bold(title,title.startsWith("Runde ") ? 14 : 19,INK))));
        if (end != null) put(nav,iconButton(end,INK,desc,click),48,48);
        else gap(nav,48);
        root.addView(nav,0,new LinearLayout.LayoutParams(FULL,dp(60)));
    }

    void dismissSheet() {
        if (dialog != null) dialog.dismiss();
        dialog = null;
    }

    LinearLayout sheet(String title) {
        keyboardOff();
        dismissSheet();
        dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout layout = stack();
        layout.setBackground(box(PAPER,24,0));
        layout.setFocusableInTouchMode(true);
        layout.requestFocus();
        pad(layout,20,12);
        LinearLayout header = put(layout,row());
        grow(header,bold(title,21,INK));
        put(header,iconButton(CLOSE,MUTED,str(R.string.cancel),this::dismissSheet),46,46);
        gap(layout,8);
        ScrollView sv = new ScrollView(this);
        sv.addView(layout);
        dialog.setContentView(sv);
        Window w = dialog.getWindow();
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.setGravity(tablet() ? Gravity.CENTER : Gravity.BOTTOM);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        w.setDimAmount(.42f);
        dialog.show();
        w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels,dp(620)),AUTO);
        return layout;
    }

    void option(LinearLayout parent, Shape shape, String label, int color, Runnable action) {
        LinearLayout line = put(parent,row());
        line.setMinimumHeight(dp(54));
        pad(line,6,9);
        put(line,icon(shape,color),22,22);
        gap(line,14);
        grow(line,text(label,16,color,MEDIUM));
        tap(line,0,12,0,()-> { dismissSheet(); action.run(); });
    }

    void confirm(String title, String detail, Runnable action) {
        LinearLayout content = sheet(title);
        put(content,normal(detail,16));
        gap(content,20);
        LinearLayout b = put(content,primary(title,null,action));
        tap(b,RED,10,0,()-> { dismissSheet(); action.run(); });
        TextView cancel = put(content,center(bold(str(R.string.cancel),16,MUTED)),FULL,52);
        tap(cancel,0,14,0,this::dismissSheet);
    }

    LinearLayout segments(LinearLayout parent, String[] choices, int current, java.util.function.IntConsumer onChange) {
        LinearLayout group = put(parent,row());
        group.setBackground(box(FAINT,15,0));
        pad(group,4,4);
        for (int i=0; i<choices.length; i++) {
            int value = i;
            boolean selected = i == current;
            TextView t = grow(group,center(bold(choices[i],15,INK)));
            t.setMinimumHeight(dp(40));
            t.setSelected(selected);
            tap(t,selected ? WHITE : FAINT,8,selected ? LINE : 0,()-> { if (!selected) onChange.accept(value); });
        }
        return group;
    }
}
