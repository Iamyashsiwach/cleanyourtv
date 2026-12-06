package com.gathin.tvhome;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.widget.Toast;

/**
 * Uninstall from a long press. Some TV firmware leaves it out of its Settings app, yet still ships the system
 * uninstaller screen, so Home opens that directly. The system shows its own confirmation, and removes nothing
 * until the owner agrees there.
 */
final class Uninstall {
    private Uninstall() {
    }

    /** A plain app can be removed; a system app cannot (only an update of one can be rolled back). */
    static boolean allowed(int appFlags) {
        return (appFlags & ApplicationInfo.FLAG_SYSTEM) == 0
                || (appFlags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0;
    }

    /** False for the launcher itself and for anything the package manager cannot see. */
    static boolean allowed(Context context, String pkg) {
        if (pkg == null || pkg.equals(context.getPackageName())) return false;
        try {
            return allowed(context.getPackageManager().getApplicationInfo(pkg, 0).flags);
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    static void start(Activity activity, String pkg) {
        Intent intent = new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pkg));
        try {
            activity.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(activity, R.string.not_available, Toast.LENGTH_SHORT).show();
        }
    }
}
