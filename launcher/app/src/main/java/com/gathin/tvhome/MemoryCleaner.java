package com.gathin.tvhome;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Handler;
import android.os.Looper;

/**
 * The top bar's clear-memory button: asks Android to stop the background processes of every other app.
 * Only cached and background processes die (KILL_BACKGROUND_PROCESSES never touches a foreground app or a
 * system service), so it is safe; apps simply cold-start the next time they are opened.
 */
final class MemoryCleaner {
    /** Kills are asynchronous; give the kernel a moment to reclaim before measuring again. */
    private static final long SETTLE_MS = 1500;

    interface Listener {
        void onDone(long freeBeforeMb, long freeAfterMb);
    }

    private MemoryCleaner() {
    }

    static void clean(Context context, Listener listener) {
        Context app = context.getApplicationContext();
        ActivityManager am = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
        long before = freeMb(am);
        for (ApplicationInfo info : app.getPackageManager().getInstalledApplications(0)) {
            if (info.packageName.equals(app.getPackageName())) continue; // never the launcher itself
            am.killBackgroundProcesses(info.packageName);
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> listener.onDone(before, freeMb(am)), SETTLE_MS);
    }

    /** What the button reports as freed; the system can also give memory back on its own, so never negative. */
    static long freedMb(long beforeMb, long afterMb) {
        return Math.max(0, afterMb - beforeMb);
    }

    private static long freeMb(ActivityManager am) {
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(info);
        return info.availMem / (1024 * 1024);
    }
}
