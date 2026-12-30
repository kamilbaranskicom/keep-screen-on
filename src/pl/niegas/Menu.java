package pl.niegas;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Opened by the app icon, the widget and a long press on the tile: how long to stay on, the usual timeout, and the system page. */
public class Menu extends Activity {
    private static final int[] KEEP = {15, 30, 60, 120, 240, 0};          // minutes, 0 = until switched off
    private static final int[] USUAL = {15, 30, 60, 120, 300, 600};       // seconds
    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT, WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;
    private final Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private LinearLayout sheet;
    private float dp;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!Awake.allowed(this)) {
            Toast.makeText(this, R.string.allow, Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + getPackageName())));
            finish();
            return;
        }
        if (!Awake.on) Awake.restore(this);
        dp = getResources().getDisplayMetrics().density;
        sheet = column();
        sheet.setPadding(px(20), px(22), px(20), px(22));
        setContentView(sheet);
        Window w = getWindow();
        w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels - px(24), px(440)), WRAP);
        w.setGravity(Gravity.BOTTOM);
        WindowManager.LayoutParams p = w.getAttributes();
        p.y = px(12);
        w.setAttributes(p);
        w.setBackgroundDrawable(round(getColor(R.color.sheet), 32));
        if (Build.VERSION.SDK_INT >= 31) { // the same frosted glass as the control centre
            w.setBackgroundBlurRadius(px(40));
            w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            w.getAttributes().setBlurBehindRadius(px(14));
        }
        show();
    }

    private void show() {
        sheet.removeAllViews();
        header();
        label(R.string.keep_for);
        for (int row = 0; row < 2; row++) {
            LinearLayout l = row(px(8));
            for (int i = 0; i < 3; i++) {
                int m = KEEP[row * 3 + i];
                boolean chosen = Awake.on && Awake.minutes == m;
                TextView t = text(m == 0 ? getString(R.string.until_off) : minutes(m), 15, chosen ? R.color.on_sun : R.color.text, true);
                t.setGravity(Gravity.CENTER);
                t.setBackground(touch(round(getColor(chosen ? R.color.sun : R.color.chip), 18), 18));
                t.setOnClickListener(v -> { Awake.start(this, m); finish(); });
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, px(52), 1);
                if (i > 0) p.setMarginStart(px(8));
                l.addView(t, p);
            }
        }
        int now = Awake.usual(this) / 1000, base = Awake.base(this) / 1000;
        LinearLayout head = row(0);
        TextView title = text(getString(R.string.usual), 13, R.color.dim, false);
        title.setPadding(px(4), px(20), 0, px(2));
        head.addView(title, new LinearLayout.LayoutParams(0, WRAP, 1));
        TextView back = text(getString(now == base ? R.string.base_is : R.string.base_back, time(base)), 13, now == base ? R.color.dim : R.color.sun, false);
        back.setPadding(px(12), px(20), px(4), px(2));
        if (now != base) back.setOnClickListener(v -> { Awake.setUsual(this, base * 1000); show(); });
        head.addView(back);
        LinearLayout track = row(px(8));
        track.setBackground(round(getColor(R.color.chip), 18));
        track.setPadding(px(4), px(4), px(4), px(4));
        for (int sec : USUAL) {
            TextView t = text(time(sec), 13, sec == now ? R.color.text : R.color.dim, true);
            t.setGravity(Gravity.CENTER);
            t.setMaxLines(1);
            t.setBackground(touch(sec == now ? round(getColor(R.color.thumb), 14) : null, 14));
            GradientDrawable dot = round(sec == base ? getColor(R.color.sun) : 0, 2); // every segment has one, so the texts stay level
            dot.setSize(px(4), px(4));
            t.setCompoundDrawablesWithIntrinsicBounds(null, null, null, dot);
            t.setPadding(0, px(11), 0, px(7));
            t.setOnClickListener(v -> { Awake.setUsual(this, sec * 1000); show(); });
            t.setOnLongClickListener(v -> { Awake.setBase(this, sec * 1000); Awake.setUsual(this, sec * 1000); show(); return true; });
            track.addView(t, new LinearLayout.LayoutParams(0, px(42), 1));
        }
    }

    /** The round sun works like the tile itself. */
    private void header() {
        LinearLayout h = row(0);
        h.setGravity(Gravity.CENTER_VERTICAL);
        ImageView sun = new ImageView(this);
        sun.setImageResource(R.drawable.sun);
        sun.setImageTintList(ColorStateList.valueOf(getColor(Awake.on ? R.color.on_sun : R.color.text)));
        sun.setPadding(px(13), px(13), px(13), px(13));
        sun.setBackground(touch(round(getColor(Awake.on ? R.color.sun : R.color.chip), 26), 26));
        sun.setContentDescription(getString(Awake.on ? R.string.turn_off : R.string.until_off));
        sun.setOnClickListener(v -> { Awake.toggle(this); finish(); });
        h.addView(sun, new LinearLayout.LayoutParams(px(52), px(52)));
        LinearLayout names = column();
        names.addView(text(getString(R.string.app_name), 20, R.color.text, true));
        String until = Awake.untilText(this);
        names.addView(text(!Awake.on ? getString(R.string.is_off) : until != null ? until : getString(R.string.is_on), 13, R.color.dim, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, WRAP, 1);
        p.setMarginStart(px(14));
        h.addView(names, p);
        corner(h, R.drawable.info, R.string.app_page, () -> new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
        corner(h, R.drawable.gear, R.string.system_page, () -> {
            Intent i = new Intent("android.settings.SCREEN_TIMEOUT_SETTINGS");
            return i.resolveActivity(getPackageManager()) != null ? i : new Intent(Settings.ACTION_DISPLAY_SETTINGS);
        });
    }

    /** A small icon that leads to a settings page. */
    private void corner(LinearLayout h, int icon, int name, java.util.function.Supplier<Intent> page) {
        ImageView v = new ImageView(this);
        v.setImageResource(icon);
        v.setImageTintList(ColorStateList.valueOf(getColor(R.color.dim)));
        v.setPadding(px(10), px(10), px(10), px(10));
        v.setBackground(touch(null, 22));
        v.setContentDescription(getString(name));
        v.setTooltipText(getString(name));
        v.setOnClickListener(x -> { startActivity(page.get()); finish(); });
        h.addView(v, new LinearLayout.LayoutParams(px(44), px(44)));
    }

    private String time(int sec) { return sec < 60 ? getString(R.string.seconds, sec) : minutes(sec / 60); }

    private String minutes(int m) { return m < 60 ? getString(R.string.minutes, m) : getString(R.string.hours, m / 60); }

    private void label(int s) {
        TextView t = text(getString(s), 13, R.color.dim, false);
        t.setPadding(px(4), px(20), 0, px(2));
        sheet.addView(t);
    }

    private TextView text(String s, int sp, int color, boolean strong) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(getColor(color));
        t.setIncludeFontPadding(false);
        if (strong) t.setTypeface(medium);
        if (sp == 13 && !strong) t.setPadding(0, px(4), 0, 0);
        return t;
    }

    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }

    private LinearLayout row(int top) {
        LinearLayout l = new LinearLayout(this);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH, WRAP);
        p.topMargin = top;
        sheet.addView(l, p);
        return l;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(px(radius));
        return g;
    }

    private Drawable touch(Drawable content, int radius) {
        return new RippleDrawable(ColorStateList.valueOf(getColor(R.color.press)), content, round(0xffffffff, radius));
    }

    private int px(int d) { return Math.round(d * dp); }
}
