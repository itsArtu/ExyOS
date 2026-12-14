// SPDX-License-Identifier: GPL-3.0-or-later
package dev.exyos.panel;

import android.content.Context;
import android.os.Build;
import android.os.PowerManager;

/** Profiles are boot-time preferences, not CPU clock or thermal overrides. */
enum PerformanceProfile {
    ECO(R.string.profile_eco, Gpu.RefreshMode.HZ30, 2),
    BALANCED(R.string.profile_balanced, Gpu.RefreshMode.HZ60, 2),
    TURBO(R.string.profile_turbo, Gpu.RefreshMode.AUTO, 2),
    ULTRA(R.string.profile_ultra, Gpu.RefreshMode.AUTO, 3);

    final int label, scale;
    final Gpu.RefreshMode refresh;
    PerformanceProfile(int label, Gpu.RefreshMode refresh, int scale) {
        this.label = label;
        this.refresh = refresh;
        this.scale = scale;
    }

    static boolean supported(Context c) {
        return Device.current(c) == Device.PHONE &&
            ScrollPacing.s24feProfile(Build.MANUFACTURER, Build.MODEL);
    }

    static PerformanceProfile current(Context c) {
        int scale = c.getSharedPreferences(PhoneDisplay.PREFS, Context.MODE_PRIVATE)
            .getInt(PhoneDisplay.SCALE, 2);
        Gpu.RefreshMode refresh = Gpu.RefreshMode.current(c);
        for (PerformanceProfile p : values())
            if (p.scale == scale && p.refresh == refresh) return p;
        return null;
    }

    void save(Context c) {
        refresh.save(c);
        c.getSharedPreferences(PhoneDisplay.PREFS, Context.MODE_PRIVATE)
            .edit().putInt(PhoneDisplay.SCALE, scale).apply();
    }

    static boolean conservative(Context c) {
        if (!supported(c)) return false;
        PowerManager power = c.getSystemService(PowerManager.class);
        return power != null && (power.isPowerSaveMode() ||
            (Build.VERSION.SDK_INT >= 29 &&
             power.getCurrentThermalStatus() >= PowerManager.THERMAL_STATUS_SEVERE));
    }

    static int bootLimit(Context c, int requested) {
        return conservative(c) ? (requested == 0 ? 60 : Math.min(requested, 60)) : requested;
    }

    static int bootQuality(Context c, int requested) {
        return conservative(c) ? 2 : requested;
    }
}
