package com.example.wakesense.service;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;

public class WakeSenseAccessibilityService extends AccessibilityService {
    public static final String ACTION_LOCK_SCREEN = "com.example.wakesense.LOCK_SCREEN";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_LOCK_SCREEN.equals(intent.getAction())) {
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        }
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }
}
