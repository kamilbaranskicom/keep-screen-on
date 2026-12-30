package pl.niegas;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** If the phone was restarted or the app updated while the screen was kept on, puts the user's timeout back. */
public class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(a) && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(a) || Awake.on) return;
        Awake.restore(c);
        Widget.refresh(c);
    }
}
