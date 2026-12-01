package tv.bestseat.launcher;

import android.content.Context;
import android.content.res.Configuration;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lets the system night mode of the whole TV follow Best Seat's own Light/Dark (setting
 * "Sync system theme"). Apps with two banner variants then show the matching one.
 * Switching goes through the own adb client; without adb access nothing happens.
 */
final class SystemTheme {

    private static final String TAG = "SystemTheme";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static long lastTry;
    private static boolean lastWant;

    private SystemTheme() {
    }

    /** Whether the system currently runs in night mode, as seen by this process. */
    static boolean night(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Bring the system night mode in line with the effective Best Seat theme. Call only while a
     * Best Seat screen is in front, so a running app is not rebuilt by the change.
     */
    static void sync(Context context) {
        final Context app = context.getApplicationContext();
        if (!Prefs.syncSystemTheme(app)) return;
        final boolean wantNight = !Prefs.isLight(app);
        if (night(app) == wantNight) return;
        long now = System.currentTimeMillis();
        synchronized (SystemTheme.class) {
            // The state seen here can lag; do not repeat the same request within 20 s.
            if (wantNight == lastWant && now - lastTry < 20000) return;
            lastWant = wantNight;
            lastTry = now;
        }
        WORKER.execute(() -> {
            try {
                if (!Permissions.granted(app, Permissions.ADB)) return;
                tv.bestseat.launcher.switcher.AdbClient.shell(app,
                        "cmd uimode night " + (wantNight ? "yes" : "no"), 5000);
                // Wait until this process sees the new configuration, then reload the banners.
                for (int i = 0; i < 20 && night(app) != wantNight; i++) Thread.sleep(200);
                HomeActivity.reloadTiles();
            } catch (Exception e) {
                Log.w(TAG, "system theme switch failed", e);
            }
        });
    }
}
