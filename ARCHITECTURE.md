# WakeSense Technical Architecture

This document describes the internal workings of WakeSense, focusing on its sensor logic, background persistence, and cross-version compatibility.

## 🏗️ Core Components

### 1. WakeSenseService (Foreground Service)
The heart of the application. It maintains a constant presence to listen for sensor events.
- **Persistence**: Marked as `START_STICKY` and runs as a `FOREGROUND_SERVICE` to avoid being killed by the OS.
- **WakeLock**: Uses `PARTIAL_WAKE_LOCK` to keep the CPU alive just enough to process sensor data while the screen is off.
- **Direct Boot**: Marked `directBootAware="true"` in the Manifest to start immediately after a cold boot.

### 2. GestureValidator (The Logic Engine)
A dedicated class that filters raw sensor data into meaningful gestures.
- **Universal Calibration**: Uses a mathematically derived "Sweet Spot" algorithm.
- **Double Tap Logic**: Implements a time-windowed debounce system (65ms - 850ms) to distinguish intentional taps from random movements.
- **Orientation Zones**: Defines specific X/Y/Z gravitational ranges to detect if the phone is "Flat" or "In-Pocket" to avoid accidental triggers.

### 3. WakeSenseAccessibilityService
Required specifically for the **Lock Screen** functionality. It uses `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)` which is the only reliable way to lock the screen on modern Android versions without Device Admin privileges.

## ⚡ Power Management
To counteract Android's aggressive battery saving:
- **Battery Optimization Bridge**: Redirects users to the specific system settings page to whitelist the app.
- **Low-Impact Sensors**: Uses `SensorManager.SENSOR_DELAY_UI` for non-critical sensors (Light/Gyro) and reserves `SENSOR_DELAY_FASTEST` only for the Accelerometer during active monitoring.

## 📱 Cross-Version Compatibility
- **API 21 - 35 Support**: Uses conditional flag checks for `PendingIntent`, `NotificationChannel`, and `KeyguardManager`.
- **Legacy Wake**: Uses deprecated `SCREEN_BRIGHT_WAKE_LOCK` for older devices (API < 27) and `WakeActivity` with `setShowWhenLocked` for newer devices.

## 🎯 Universal FAT Binary
The build system is configured to bundle all native architectures:
- **ARM64/ARMv7**: Covers almost all modern and legacy smartphones.
- **x86/x86_64**: Ensures compatibility with Chromebooks and Emulators.
