/*
 * SPDX-FileCopyrightText: GrapheneOS
 * SPDX-FileCopyrightText: Lineage OS Special Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.server.policy.keyguard;

import android.content.Context;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.Slog;

import java.util.concurrent.TimeUnit;

class AutoReboot {
    private static final String TAG = AutoReboot.class.getSimpleName();

    // writes to this system property are special-cased in init
    private static final String SYS_PROP = "sys.auto_reboot_ctl";

    static final String SETTING = "losp_auto_reboot_timeout";
    static final int DEFAULT_TIMEOUT_MS = (int) TimeUnit.HOURS.toMillis(18);

    // Called when the keyguard is shown (device locked, also at boot) and when it is dismissed.
    static void onKeyguardShowingStateChanged(Context ctx, boolean showing) {
        if (!ctx.getPackageManager().hasSystemFeature("com.losp.privacy")) {
            return;
        }
        if (!showing) {
            SystemProperties.set(SYS_PROP, "on_device_unlocked");
            return;
        }
        final int timeoutMillis = Settings.Global.getInt(ctx.getContentResolver(), SETTING,
                DEFAULT_TIMEOUT_MS);
        final int timeoutSeconds = timeoutMillis / 1000;
        if (timeoutSeconds > 0) {
            SystemProperties.set(SYS_PROP, Integer.toString(timeoutSeconds));
        }
        Slog.d(TAG, "timeoutSeconds: " + timeoutSeconds);
    }
}
