package com.example.wakesense.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

public class PreferencesManager {
    private static final String PREF_NAME = "WakeSensePrefs";
    private static final String KEY_SERVICE_ENABLED = "service_enabled";
    public static final String KEY_ACCEL_SENSITIVITY = "accel_sensitivity";
    public static final String KEY_WHITELIST_PACKAGES = "whitelist_packages";

    private final SharedPreferences sp;

    public PreferencesManager(Context context) {
        Context ctx = context;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ctx = context.createDeviceProtectedStorageContext();
        }
        sp = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isServiceEnabled() {
        return sp.getBoolean(KEY_SERVICE_ENABLED, false);
    }

    public void setServiceEnabled(boolean enabled) {
        sp.edit().putBoolean(KEY_SERVICE_ENABLED, enabled).apply();
    }

    public float getAccelSensitivity() {
        return sp.getFloat(KEY_ACCEL_SENSITIVITY, 0.85f);
    }

    public void setAccelSensitivity(float s) {
        sp.edit().putFloat(KEY_ACCEL_SENSITIVITY, s).apply();
    }

    public String getWhitelistPackages() {
        return sp.getString(KEY_WHITELIST_PACKAGES, "");
    }

    public void setWhitelistPackages(String packages) {
        sp.edit().putString(KEY_WHITELIST_PACKAGES, packages).apply();
    }

    public void registerListener(SharedPreferences.OnSharedPreferenceChangeListener l) {
        sp.registerOnSharedPreferenceChangeListener(l);
    }

    public void unregisterListener(SharedPreferences.OnSharedPreferenceChangeListener l) {
        sp.unregisterOnSharedPreferenceChangeListener(l);
    }
}
