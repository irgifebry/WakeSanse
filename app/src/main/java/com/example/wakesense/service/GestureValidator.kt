package com.example.wakesense.service

import android.hardware.SensorEvent
import android.hardware.SensorManager
import kotlin.math.sqrt
import kotlin.math.abs

class GestureValidator(private val onGesture: (String) -> Unit) {

    private var lastTapTime = 0L
    private var tapCounter = 0
    var tapThreshold = 0.85f 
    
    private val tapWindow = 850L 
    private val tapDebounce = 65L 

    private var inOffZone = false
    private var zoneStartTime = 0L
    private var lastLockTime = 0L
    private var lastWakeTime = 0L
    private var lastActivityTime = 0L
    
    private val usageThreshold = 0.2f 
    private val usageCooldown = 4500L 
    private val luxThreshold = 3.0f

    private var isDark = false
    private var lastY = 0f
    private var lastMag = 0f

    fun handleLightSensor(event: SensorEvent) {
        isDark = event.values[0] < luxThreshold
    }

    fun handleGyroscope(event: SensorEvent) {
        if (abs(event.values[1]) > 3.0f && !isDark) { 
            onGesture("FLIP_GESTURE")
            lastWakeTime = System.currentTimeMillis()
        }
    }

    fun handleAccelerometer(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val now = System.currentTimeMillis()
        
        val mag = abs(sqrt(x*x + y*y + z*z) - SensorManager.GRAVITY_EARTH)
        if (mag > usageThreshold) lastActivityTime = now

        val absX = abs(x)
        val absY = abs(y)
        
        val isFlat = absX < 1.8f && absY < 1.8f && z > 8.8f
        val isPocket = x in -6.2f..2.8f && y in -11.8f..-4.2f
        val inSleepArea = isFlat || isPocket || isDark

        if (inOffZone) {
            val isViewing = y > 2.5f && z > 0.0f
            if ((isViewing || (y - lastY) > 3.0f) && mag > 0.5f) {
                onGesture("LIFT_TO_WAKE")
                inOffZone = false
                zoneStartTime = 0
                lastWakeTime = now
                tapCounter = 0
                return 
            }
        }

        if (inSleepArea) {
            if (!inOffZone) {
                inOffZone = true
                zoneStartTime = now
            } else if (now - zoneStartTime > 3000) {
                if (now - lastWakeTime < 5000) return 
                if (mag < 0.38f && (now - lastActivityTime > usageCooldown)) {
                    if (now - lastLockTime > 6000) {
                        onGesture("ZONE_OFF_TRIGGER")
                        lastLockTime = now
                    }
                }
            }
        } else if (absY < 4.0f || mag > 0.4f) {
            inOffZone = false
            zoneStartTime = 0
        }

        if (mag > 18.0f && (now - lastWakeTime > 3000)) {
            onGesture("SUDDEN_MOVE_WAKE")
            lastWakeTime = now
        }

        if (abs(mag - lastMag) > (tapThreshold * 0.5f) && mag > tapThreshold) {
            if (now - lastWakeTime >= 1500) {
                val dt = now - lastTapTime
                if (dt in tapDebounce..tapWindow) {
                    tapCounter++
                    if (tapCounter >= 2) {
                        onGesture("DOUBLE_TAP")
                        lastWakeTime = now
                        tapCounter = 0
                    }
                    lastTapTime = now
                } else if (dt > tapWindow) {
                    tapCounter = 1
                    lastTapTime = now
                }
            }
        }

        lastMag = mag
        lastY = y
    }
}
