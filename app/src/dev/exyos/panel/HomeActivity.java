// SPDX-License-Identifier: GPL-3.0-or-later
package dev.exyos.panel;

import android.app.Activity;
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
        ui.row(system, getString(installed ? R.string.home_start : R.string.home_setup),
                getString(installed ? R.string.home_installed : R.string.home_not_installed),
                v -> startActivity(new Intent(this, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)));
        ui.row(system, getString(R.string.settings_title), getString(R.string.home_settings_detail),
                v -> startActivity(new Intent(this, SettingsActivity.class)));
        if (ScrollPacing.s24feProfile(Build.MANUFACTURER, Build.MODEL)) {
            LinearLayout profile = ui.card(body, getString(R.string.home_profile));
            ui.text(profile, "Galaxy S24 FE", 20, ui.textPrimary, 12);
            ui.text(profile, "Exynos 2400e / Xclipse 940", 15, ui.textSecondary, 4);
            ui.paragraph(body, getString(R.string.home_profile_detail));
        }
        if (Build.VERSION.SDK_INT >= 33) {
            LinearLayout language = ui.card(body, getString(R.string.home_language));
            ui.row(language, "Español", null, v -> language("es"));
            ui.row(language, "English", null, v -> language("en"));
            ui.row(language, getString(R.string.home_system_language), null, v -> language(""));
        }
        setContentView(scroll);
    }

    private void language(String tag) {
        if (Build.VERSION.SDK_INT >= 33) {
            LocaleManager manager = getSystemService(LocaleManager.class);
            if (manager != null) manager.setApplicationLocales(LocaleList.forLanguageTags(tag));
        }
    }
}
