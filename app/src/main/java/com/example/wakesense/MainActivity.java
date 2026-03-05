package com.example.wakesense;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.wakesense.service.WakeSenseService;
import com.example.wakesense.util.PreferencesManager;
import com.example.wakesense.ui.SettingsActivity;
import com.example.wakesense.ui.SensorDashboardActivity;
import com.example.wakesense.service.WakeSenseAccessibilityService;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class MainActivity extends AppCompatActivity {

    private PreferencesManager prefs;
    private SwitchMaterial serviceSwitch;
    private static final int NOTIF_REQ_CODE = 123;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = new PreferencesManager(this);
        serviceSwitch = findViewById(R.id.switch_service);

        serviceSwitch.setChecked(prefs.isServiceEnabled());
        serviceSwitch.setOnCheckedChangeListener((bv, isChecked) -> {
            prefs.setServiceEnabled(isChecked);
            if (isChecked) {
                requestNotifPermission();
                toggleService(true);
            } else {
                toggleService(false);
            }
        });

        findViewById(R.id.btn_settings)
                .setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.btn_dashboard)
                .setOnClickListener(v -> startActivity(new Intent(this, SensorDashboardActivity.class)));

        refreshPermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPermissions();
    }

    private void refreshPermissions() {
        checkPermission(R.id.btn_battery_optimization, isIgnoringBattery());
        checkPermission(R.id.btn_overlay_permission, hasOverlayPermission());
        // Accessibility no longer needed — wake features work without it
        Button accessBtn = findViewById(R.id.btn_accessibility);
        if (accessBtn != null)
            accessBtn.setVisibility(View.GONE);
        requestNotifPermission();
    }

    private void checkPermission(int btnId, boolean granted) {
        Button btn = findViewById(btnId);
        btn.setVisibility(granted ? View.GONE : View.VISIBLE);
        if (!granted) {
            btn.setOnClickListener(v -> {
                Intent intent = null;
                if (btnId == R.id.btn_battery_optimization) {
                    intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                    intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                } else if (btnId == R.id.btn_overlay_permission) {
                    intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                    intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                } else if (btnId == R.id.btn_accessibility) {
                    intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                }
                if (intent != null)
                    startActivity(intent);
            });
        }
    }

    private boolean isIgnoringBattery() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M)
            return true;
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        return pm.isIgnoringBatteryOptimizations(getPackageName());
    }

    private boolean hasOverlayPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M)
            return true;
        return Settings.canDrawOverlays(this);
    }

    private boolean isAccessibilityEnabled() {
        String service = getPackageName() + "/" + WakeSenseAccessibilityService.class.getCanonicalName();
        String setting = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (setting == null)
            return false;
        TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
        splitter.setString(setting);
        while (splitter.hasNext()) {
            if (splitter.next().equalsIgnoreCase(service))
                return true;
        }
        return false;
    }

    private void requestNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[] { Manifest.permission.POST_NOTIFICATIONS },
                        NOTIF_REQ_CODE);
            }
        }
    }

    private void toggleService(boolean start) {
        Intent intent = new Intent(this, WakeSenseService.class);
        if (start) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
        } else {
            stopService(intent);
        }
    }
}
