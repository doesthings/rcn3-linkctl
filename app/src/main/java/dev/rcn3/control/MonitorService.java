package dev.rcn3.control;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

/**
 * Reserved for a future always-on monitor.  Declared so the companion app
 * has a stable service entry point; intentionally does nothing today.
 */
public final class MonitorService extends Service {

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
