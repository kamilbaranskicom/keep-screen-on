package pl.niegas;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

/** Looks like an app icon, but shows whether the screen is being kept on and for how long. A tap opens the menu. */
public class Widget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { refresh(c); }

    static void refresh(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setInt(R.id.face, "setBackgroundResource", Awake.on ? R.drawable.face_on : R.drawable.face_off);
        v.setInt(R.id.sun, "setColorFilter", c.getColor(Awake.on ? R.color.on_sun : R.color.face_sun));
        long left = Awake.until == 0 ? 0 : Math.max(1, Math.round((Awake.until - System.currentTimeMillis()) / 60000.0));
        v.setTextViewText(R.id.left, !Awake.on ? "" : Awake.until == 0 ? "∞" : left < 60 ? c.getString(R.string.minutes, left) : left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60);
        v.setViewVisibility(R.id.left, Awake.on ? android.view.View.VISIBLE : android.view.View.GONE);
        v.setOnClickPendingIntent(R.id.all, PendingIntent.getActivity(c, 1, new Intent(c, Menu.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE));
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c, Widget.class), v);
    }
}
