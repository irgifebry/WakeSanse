package com.example.wakesense.service;

import android.accessibilityservice.AccessibilityService;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;
import androidx.core.app.NotificationCompat;

public class WakeSenseAccessibilityService extends AccessibilityService {
    public static final String ACTION_LOCK_SCREEN = "com.example.wakesense.LOCK_SCREEN";
    private static final String REENABLE_CHANNEL_ID = "WakeSenseReEnable";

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
            "com.bsm.p7",
            "id.co.bankbkemobile.digitalbank", // SeaBank
            "com.mandirikartu.android",
            "id.co.cimbniaga.octo.mobile",
            "com.permatabank.permatabiz"
    };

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

            if (isBankingApp(packageName)) {
                // Nuclear option: completely remove ourselves from the system's
                // enabled accessibility services list so banking apps can't see us
                showReEnableNotification();

                // disableSelf() removes this service from
                // Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                // This is the ONLY way to become truly invisible to banking app security checks
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    disableSelf();
                }
            }
        }
    }

    private boolean isBankingApp(String packageName) {
        // Check hardcoded list
        for (String bank : BANKING_PACKAGES) {
            if (packageName.equals(bank)) {
                return true;
            }
        }

        // Check dynamic list from preferences
        if (prefs != null) {
            String dynamicList = prefs.getWhitelistPackages();
            if (dynamicList != null && !dynamicList.isEmpty()) {
                String[] userPackages = dynamicList.split(",");
                for (String pkg : userPackages) {
                    if (packageName.equals(pkg.trim())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void showReEnableNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    REENABLE_CHANNEL_ID,
                    "Re-enable Screen Lock",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notification to re-enable WakeSense screen lock after banking");
            nm.createNotificationChannel(channel);
        }

        // Tapping the notification opens Accessibility Settings directly
        Intent accessibilityIntent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        accessibilityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, accessibilityIntent,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                        ? PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
                        : PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, REENABLE_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
                .setContentTitle("WakeSense Screen Lock Dinonaktifkan")
                .setContentText("Ketuk untuk mengaktifkan kembali setelah selesai m-banking")
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("WakeSense telah menonaktifkan fitur kunci layar agar m-banking Anda aman. " +
                                "Fitur bangunkan layar (angkat/ketuk) tetap berjalan normal. " +
                                "Ketuk notifikasi ini untuk mengaktifkan kembali kunci layar."))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER);

        nm.notify(2002, builder.build());
    }

    @Override
    public void onInterrupt() {
    }
}
