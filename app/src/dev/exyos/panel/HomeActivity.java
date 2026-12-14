// SPDX-License-Identifier: GPL-3.0-or-later
package dev.exyos.panel;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.os.PowerManager;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.Toast;
import android.app.LocaleManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.LocaleList;
import android.graphics.Typeface;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class HomeActivity extends Activity {
    private boolean busy;
    private TextView metrics;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (metrics == null || isFinishing() || isDestroyed()) return;
            metrics.setText(deviceMetrics());
            metrics.postDelayed(this, 2000);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 33 && !getPreferences(MODE_PRIVATE).getBoolean("language_initialized", false)) {
            getPreferences(MODE_PRIVATE).edit().putBoolean("language_initialized", true).apply();
            LocaleManager manager = getSystemService(LocaleManager.class);
            if (manager != null && manager.getApplicationLocales().isEmpty()) {
                manager.setApplicationLocales(LocaleList.forLanguageTags("es"));
            }
        }
    }

    @Override protected void onResume() {
        super.onResume();
        render();
    }

    @Override protected void onPause() {
        if (metrics != null) metrics.removeCallbacks(tick);
        super.onPause();
    }

    private void render() {
        if (metrics != null) metrics.removeCallbacks(tick);
        Ui ui = new Ui(this);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(ui.bg);
        scroll.setFitsSystemWindows(true);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(ui.dp(24), ui.dp(24), ui.dp(24), ui.dp(32));
        scroll.addView(body);
        ui.column(body);
        TextView title = ui.label(body, "ExyOS", 36, ui.accent);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        ui.text(body, getString(R.string.home_subtitle), 15, ui.textSecondary, 4);
        LinearLayout system = ui.card(body, getString(R.string.home_system));
        boolean installed = Kernel.hasFirmware(this);
        Button start = ui.button(system, getString(installed ? R.string.home_start : R.string.home_setup),
                v -> openGuest(false));
        ui.primary(start);
        start.setEnabled(!busy);
        ui.text(system, getString(installed ? R.string.home_installed : R.string.home_not_installed),
                14, ui.textSecondary, 8);
        if (installed) {
            Button restart = ui.button(system, getString(R.string.home_restart), v -> confirmStop(true));
            Button stop = ui.button(system, getString(R.string.home_stop), v -> confirmStop(false));
            restart.setEnabled(!busy);
            stop.setEnabled(!busy);
        }
        if (busy) ui.text(system, getString(R.string.home_busy), 14, ui.textSecondary, 8);
        ui.row(system, getString(R.string.settings_title), getString(R.string.home_settings_detail),
                v -> startActivity(new Intent(this, SettingsActivity.class)));
        if (PerformanceProfile.supported(this)) {
            LinearLayout profile = ui.card(body, getString(R.string.home_profile));
            ui.text(profile, "Galaxy S24 FE", 20, ui.textPrimary, 12);
            ui.text(profile, "Exynos 2400e / Xclipse 940", 15, ui.textSecondary, 4);
            PerformanceProfile selected = PerformanceProfile.current(this);
            ui.row(profile, getString(R.string.home_profile),
                getString(selected == null ? R.string.profile_custom : selected.label),
                v -> chooseProfile(ui));
            ui.paragraph(body, getString(R.string.profile_note));
            if (PerformanceProfile.conservative(this))
                ui.paragraph(body, getString(R.string.home_thermal_guard));
        }
        LinearLayout status = ui.card(body, getString(R.string.home_metrics));
        metrics = ui.text(status, deviceMetrics(), 15, ui.textPrimary, 12);
        metrics.setPadding(ui.dp(16), 0, ui.dp(16), ui.dp(16));
        ui.paragraph(body, getString(R.string.home_metrics_note));
        if (Build.VERSION.SDK_INT >= 33) {
            LinearLayout language = ui.card(body, getString(R.string.home_language));
            ui.row(language, "Español", null, v -> language("es"));
            ui.row(language, "English", null, v -> language("en"));
            ui.row(language, getString(R.string.home_system_language), null, v -> language(""));
        }
        ui.paragraph(body, getString(R.string.home_version));
        setContentView(scroll);
        metrics.postDelayed(tick, 2000);
    }

    private String deviceMetrics() {
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        getSystemService(ActivityManager.class).getMemoryInfo(m);
        String heat = "—";
        if (Build.VERSION.SDK_INT >= 29) {
            PowerManager p = getSystemService(PowerManager.class);
            String[] levels = getResources().getStringArray(R.array.diag_heat);
            int h = p == null ? -1 : p.getCurrentThermalStatus();
            if (h >= 0 && h < levels.length) heat = levels[h];
        }
        String result = getString(R.string.diag_host, m.availMem >> 20, m.totalMem >> 20, heat);
        BootStats b = Kernel.stats;
        if (b != null) synchronized (b) {
            if (!b.ended() && b.sampled >= 0 && b.fps >= 0)
                result += "\n" + getString(R.string.home_last_sample, b.fps,
                    Math.max(0, SystemClock.elapsedRealtime() - b.sampled) / 1000);
        }
        return result;
    }

    private void chooseProfile(Ui ui) {
        PerformanceProfile[] all = PerformanceProfile.values();
        String[] labels = new String[all.length];
        PerformanceProfile selected = PerformanceProfile.current(this);
        for (int i = 0; i < all.length; i++)
            labels[i] = getString(all[i].label) + " · " +
                getString(all[i].refresh.label) + " · " + all[i].scale + "×";
        ui.choose(getString(R.string.home_profile), labels, selected == null ? -1 : selected.ordinal(),
            which -> { all[which].save(this); render(); });
    }

    private void openGuest(boolean fresh) {
        if (busy) return;
        Intent i = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        i.addFlags(fresh ? Intent.FLAG_ACTIVITY_CLEAR_TASK :
            Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    private void confirmStop(boolean restart) {
        if (busy) return;
        new AlertDialog.Builder(this)
            .setMessage(restart ? R.string.home_restart_confirm : R.string.home_stop_confirm)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok, (d, w) -> stopGuest(restart)).show();
    }

    private void stopGuest(boolean restart) {
        if (busy) return;
        busy = true;
        render();
        android.content.Context app = getApplicationContext();
        new Thread(() -> {
            boolean success = false;
            try {
                Kernel.switchTo(app, Device.current(app));
                success = true;
            } catch (RuntimeException e) {
                android.util.Log.e("ExyOS", "Unable to stop guest", e);
            }
            final boolean done = success;
            runOnUiThread(() -> {
                busy = false;
                if (isFinishing() || isDestroyed()) return;
                render();
                if (!done) Toast.makeText(this, R.string.home_failed, Toast.LENGTH_LONG).show();
                else if (restart) openGuest(true);
            });
        }, "exyos-stop").start();
    }

    private void language(String tag) {
        if (Build.VERSION.SDK_INT >= 33) {
            LocaleManager manager = getSystemService(LocaleManager.class);
            if (manager != null) manager.setApplicationLocales(LocaleList.forLanguageTags(tag));
        }
    }
}
