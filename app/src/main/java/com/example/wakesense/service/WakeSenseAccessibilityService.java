package com.example.wakesense.service;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;

public class WakeSenseAccessibilityService extends AccessibilityService {
    public static final String ACTION_LOCK_SCREEN = "com.example.wakesense.LOCK_SCREEN";

    private static final String[] BANKING_PACKAGES = {
            "com.bca.mobile",
            "id.co.mandiri.livin",
            "id.co.bri.brimo",
            "id.co.bni.newmobilebanking",
            "com.shopeepay.id",
            "com.dana",
            "com.gojek.app",
            "id.dana",
            "com.btpn.p7",
            "id.co.ocbcnisp.one.mobile",
            "com.bsm.p7"
    };

    private boolean isPausedByBank = false;
    private com.example.wakesense.util.PreferencesManager prefs;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        prefs = new com.example.wakesense.util.PreferencesManager(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_LOCK_SCREEN.equals(intent.getAction())) {
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        }
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            String packageName = event.getPackageName() != null ? event.getPackageName().toString() : "";
            boolean isWhitelisted = false;
            
            // Check hardcoded list
            for (String bank : BANKING_PACKAGES) {
                if (packageName.equals(bank)) {
                    isWhitelisted = true;
                    break;
                }
            }

            // Check dynamic list from preferences
            if (!isWhitelisted && prefs != null) {
                String dynamicList = prefs.getWhitelistPackages();
                if (dynamicList != null && !dynamicList.isEmpty()) {
                    String[] userPackages = dynamicList.split(",");
                    for (String pkg : userPackages) {
                        if (packageName.equals(pkg.trim())) {
                            isWhitelisted = true;
                            break;
                        }
                    }
                }
            }

            if (isWhitelisted && !isPausedByBank) {
                isPausedByBank = true;
                sendCommandToService(WakeSenseService.ACTION_PAUSE);
            } else if (!isWhitelisted && isPausedByBank) {
                isPausedByBank = false;
                sendCommandToService(WakeSenseService.ACTION_RESUME);
            }
        }
    }

    private void sendCommandToService(String action) {
        Intent intent = new Intent(this, WakeSenseService.class);
        intent.setAction(action);
        startService(intent);
    }

    @Override
    public void onInterrupt() {
    }
}
