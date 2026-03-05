package com.example.wakesense.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager

class UsbConnectionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_POWER_CONNECTED) {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            
            // Wake screen
            if (!pm.isInteractive) {
                try {
                    @Suppress("DEPRECATION")
                    pm.newWakeLock(PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.ON_AFTER_RELEASE, "WakeSense:UsbWake")
                      .acquire(3000L)
                } catch (e: Exception) {}
            }

            // [New] Smart Charging: Inform service to enter "Charging Mode" (Higher sensitivity)
            val serviceIntent = Intent(context, com.example.wakesense.service.WakeSenseService::class.java).apply {
                action = "com.example.wakesense.ACTION_CHARGING_STATE_CHANGED"
                putExtra("is_charging", true)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } else if (intent.action == Intent.ACTION_POWER_DISCONNECTED) {
            val serviceIntent = Intent(context, com.example.wakesense.service.WakeSenseService::class.java).apply {
                action = "com.example.wakesense.ACTION_CHARGING_STATE_CHANGED"
                putExtra("is_charging", false)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }
    }
}
