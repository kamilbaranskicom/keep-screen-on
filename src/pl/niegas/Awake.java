package pl.niegas;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.provider.Settings;
import android.service.quicksettings.TileService;

/**
 * Keeps the screen on while it runs by setting a very long screen timeout: HyperOS ignores wake locks of background apps.
 * The user's own timeout is stored first and always put back, even if the system kills the app or the phone restarts.
 *  Ends on a second tap, from the notification, or when the screen is switched off by hand.
 */
public class Awake extends Service {
    private static final String STOP = "stop";
    static volatile boolean on;
    static volatile int minutes;  // 0 = until switched off
    static volatile long until;   // wall clock, 0 = no limit
    private final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable end = this::stopSelf;
    private final Runnable tick = new Runnable() { // the widget counts down in minutes
        @Override public void run() {
            Widget.refresh(Awake.this);
            if (until > 0) main.postDelayed(this, 30000);
        }
    };
    private final BroadcastReceiver screenOff = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { stopSelf(); }
    };

    static boolean allowed(Context c) { return Settings.System.canWrite(c); }

    /** Puts the user's timeout back if an earlier run could not do it. */
    static void restore(Context c) {
        int old = c.getSharedPreferences("app", 0).getInt("timeout", 0);
        if (old <= 0 || !allowed(c)) return;
        Settings.System.putInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, old);
        c.getSharedPreferences("app", 0).edit().remove("timeout").commit();
    }

    /** Returns the new state. */
    static boolean toggle(Context c) {
        if (on) { stop(c); return false; }
        start(c, 0);
        return true;
    }

    static void start(Context c, int minutes) { c.startForegroundService(new Intent(c, Awake.class).putExtra("minutes", minutes)); }

    static void stop(Context c) {
        on = false; // at once, so that an open menu shows it without waiting for onDestroy
        c.stopService(new Intent(c, Awake.class));
    }

    /** The user's own timeout, also while the long one is in force. */
    static int usual(Context c) {
        int stored = c.getSharedPreferences("app", 0).getInt("timeout", 0);
        return stored > 0 ? stored : Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 60000);
    }

    /** The timeout to go back to: the one found at first use, or the one the user marked with a long press. */
    static int base(Context c) {
        int b = c.getSharedPreferences("app", 0).getInt("base", 0);
        if (b <= 0) setBase(c, b = usual(c));
        return b;
    }

    static void setBase(Context c, int ms) { c.getSharedPreferences("app", 0).edit().putInt("base", ms).commit(); }

    /** Takes effect at once: choosing a usual timeout also ends keeping the screen on. */
    static void setUsual(Context c, int ms) {
        c.getSharedPreferences("app", 0).edit().remove("timeout").commit(); // nothing left for onDestroy to put back
        Settings.System.putInt(c.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, ms);
        if (on) stop(c);
    }

    static String untilText(Context c) { return until == 0 ? null : c.getString(R.string.until, android.text.format.DateFormat.getTimeFormat(c).format(until)); }

    private Notification note() {
        PendingIntent stop = PendingIntent.getService(this, 0, new Intent(this, Awake.class).setAction(STOP), PendingIntent.FLAG_IMMUTABLE);
        String t = getString(R.string.tap_to_stop), u = untilText(this);
        return new Notification.Builder(this, "on").setSmallIcon(R.drawable.sun).setContentTitle(getString(R.string.is_on))
                .setContentText(u == null ? t : u + ". " + t).setContentIntent(stop).setOngoing(true).build();
    }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager n = getSystemService(NotificationManager.class);
        n.createNotificationChannel(new NotificationChannel("on", getString(R.string.app_name), NotificationManager.IMPORTANCE_LOW));
        startForeground(1, note());
        if (!allowed(this)) { stopSelf(); return; }
        restore(this); // so that a long timeout left by a killed run is never stored as the user's own
        int old = Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 60000);
        getSharedPreferences("app", 0).edit().putInt("timeout", old).commit();
        Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, 24 * 60 * 60 * 1000);
        registerReceiver(screenOff, new IntentFilter(Intent.ACTION_SCREEN_OFF));
        state(true);
    }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        if (i != null && STOP.equals(i.getAction())) { stopSelf(); return START_NOT_STICKY; }
        minutes = i == null ? 0 : i.getIntExtra("minutes", 0);
        until = minutes == 0 ? 0 : System.currentTimeMillis() + minutes * 60000L;
        main.removeCallbacks(end);
        main.removeCallbacks(tick);
        main.post(tick);
        if (minutes > 0) main.postDelayed(end, minutes * 60000L);
        getSystemService(NotificationManager.class).notify(1, note());
        TileService.requestListeningState(this, new ComponentName(this, Tile.class));
        return START_REDELIVER_INTENT; // after a kill the chosen time starts again rather than being lost
    }

    @Override public void onDestroy() {
        main.removeCallbacks(end);
        main.removeCallbacks(tick);
        until = 0;
        try { unregisterReceiver(screenOff); } catch (IllegalArgumentException notRegistered) { }
        restore(this);
        state(false);
        super.onDestroy();
    }

    private void state(boolean s) {
        on = s;
        Widget.refresh(this);
        TileService.requestListeningState(this, new ComponentName(this, Tile.class));
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
