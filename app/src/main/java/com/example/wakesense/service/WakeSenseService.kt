package com.example.wakesense.service

import android.app.*
import android.content.*
import android.hardware.*
import android.media.AudioManager
import android.os.*
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.wakesense.MainActivity
import com.example.wakesense.R
import com.example.wakesense.util.PreferencesManager
import com.example.wakesense.ui.WakeActivity

class WakeSenseService : Service(), SensorEventListener, SharedPreferences.OnSharedPreferenceChangeListener {

    private lateinit var sensorManager: SensorManager
    private lateinit var powerManager: PowerManager
    private lateinit var notificationManager: NotificationManager
    private lateinit var gestureValidator: GestureValidator
    private lateinit var prefs: PreferencesManager
    private var wakeLock: PowerManager.WakeLock? = null
    
    private var isMonitoring = false
    private var isPaused = false
    private var isCharging = false
    private var lastWakeRequestTime = 0L

    companion object {
        const val CHANNEL_ID = "WakeSenseChannel"
        const val NOTIF_ID = 1001
        const val ACTION_PAUSE = "com.example.wakesense.service.PAUSE"
        const val ACTION_RESUME = "com.example.wakesense.service.RESUME"
        const val ACTION_CHARGING_STATE_CHANGED = "com.example.wakesense.ACTION_CHARGING_STATE_CHANGED"
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        powerManager = getSystemService(POWER_SERVICE) as PowerManager
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        prefs = PreferencesManager(this)
        gestureValidator = GestureValidator { handleTrigger(it) }
        
        isMonitoring = prefs.isServiceEnabled()
        gestureValidator.tapThreshold = prefs.accelSensitivity

        setupNotification()
        if (isMonitoring) startMonitoring()
        prefs.registerListener(this)
    }

    private fun handleTrigger(trigger: String) {
        if (!isMonitoring) return
        val isScreenOn = powerManager.isInteractive
        val now = System.currentTimeMillis()
        
        when (trigger) {
            "LIFT_TO_WAKE", "SUDDEN_MOVE_WAKE", "FLIP_GESTURE" -> if (!isScreenOn) {
                performHapticFeedback()
                wakeScreen()
            }
            "DOUBLE_TAP" -> {
                performHapticFeedback()
                if (isScreenOn) {
                    if (now - lastWakeRequestTime > 2000 && !isMediaPlaying()) lockScreen()
                } else wakeScreen()
            }
            "ZONE_OFF_TRIGGER" -> if (isScreenOn && now - lastWakeRequestTime > 3000 && !isMediaPlaying()) {
                performHapticFeedback()
                lockScreen()
            }
        }
    }

    private fun isMediaPlaying(): Boolean {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return am.isMusicActive
    }

    private fun lockScreen() {
        startService(Intent(this, WakeSenseAccessibilityService::class.java).apply {
            action = WakeSenseAccessibilityService.ACTION_LOCK_SCREEN
        })
    }

    private fun startMonitoring() {
        registerSensors()
        if (wakeLock == null) {
            wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "WakeSense:ServiceWakeLock")
        }
        if (wakeLock?.isHeld == false) wakeLock?.acquire()
    }

    private fun stopMonitoring() {
        sensorManager.unregisterListener(this)
        wakeLock?.let { if (it.isHeld) it.release() }
    }

    private fun registerSensors() {
        sensorManager.unregisterListener(this)
        val delay = SensorManager.SENSOR_DELAY_FASTEST
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sensorManager.registerListener(this, it, delay) }
        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onSharedPreferenceChanged(sp: SharedPreferences?, key: String?) {
        when (key) {
            PreferencesManager.KEY_ACCEL_SENSITIVITY -> {
                val base = prefs.accelSensitivity
                gestureValidator.tapThreshold = if (isCharging) base * 0.85f else base
            }
            "service_enabled" -> {
                val enabled = prefs.isServiceEnabled()
                if (enabled != isMonitoring) {
                    isMonitoring = enabled
                    if (isMonitoring && !isPaused) startMonitoring() else stopMonitoring()
                    notificationManager.notify(NOTIF_ID, buildNotification(isMonitoring && !isPaused))
                }
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!isMonitoring) return
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> gestureValidator.handleAccelerometer(event)
            Sensor.TYPE_LIGHT -> gestureValidator.handleLightSensor(event)
            Sensor.TYPE_GYROSCOPE -> gestureValidator.handleGyroscope(event)
        }
    }

    override fun onAccuracyChanged(s: Sensor?, a: Int) {}

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent != null) {
            when (intent.action) {
                ACTION_PAUSE -> {
                    isPaused = true
                    stopMonitoring()
                    notificationManager.notify(NOTIF_ID, buildNotification(false))
                }
                ACTION_RESUME -> {
                    isPaused = false
                    if (isMonitoring) startMonitoring()
                    notificationManager.notify(NOTIF_ID, buildNotification(isMonitoring))
                }
                ACTION_CHARGING_STATE_CHANGED -> {
                    isCharging = intent.getBooleanExtra("is_charging", false)
                    val baseSensitivity = prefs.accelSensitivity
                    gestureValidator.tapThreshold = if (isCharging) baseSensitivity * 0.85f else baseSensitivity
                }
            }
        }
        val enabled = prefs.isServiceEnabled()
        if (enabled != isMonitoring) {
            isMonitoring = enabled
            if (isMonitoring && !isPaused) startMonitoring() else stopMonitoring()
            notificationManager.notify(NOTIF_ID, buildNotification(isMonitoring && !isPaused))
        }
        return START_STICKY
    }

    private fun setupNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "WakeSense Service", NotificationManager.IMPORTANCE_LOW)
            notificationManager.createNotificationChannel(channel)
        }
        startForeground(NOTIF_ID, buildNotification(isMonitoring))
    }

    private fun buildNotification(active: Boolean): Notification {
        val pendingIntent = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_UPDATE_CURRENT)

        val views = RemoteViews(packageName, R.layout.notification_custom).apply {
            setTextViewText(R.id.notif_content_text, getString(if (active) R.string.notif_active else R.string.notif_inactive))
            setInt(R.id.notif_status_dot, "setBackgroundResource", if (active) R.drawable.notif_dot_active else android.R.drawable.presence_invisible)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(views)
            .setCustomBigContentView(views)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    private fun performHapticFeedback() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(45)
        }
    }

    private fun wakeScreen() {
        lastWakeRequestTime = System.currentTimeMillis()
        try {
            @Suppress("DEPRECATION")
            powerManager.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "WakeSense:ManualWake")
                .acquire(3000L)
            startActivity(Intent(this, WakeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
            })
        } catch (e: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        prefs.unregisterListener(this)
        stopMonitoring()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
