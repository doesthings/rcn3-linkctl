package dev.rcn3.control;

import android.content.Context;
import android.content.pm.PackageManager;

/**
 * Whether the flight application is present and listening.
 */
final class LinkProbe {

    private static final String FLIGHT_PACKAGE = "dji.go.v5";

    private LinkProbe() {
    }

    static boolean flightAppInstalled(Context context) {
        try {
            context.getPackageManager().getPackageInfo(FLIGHT_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}
