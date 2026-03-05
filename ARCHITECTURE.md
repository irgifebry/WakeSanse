# WakeSense Technical Architecture

This document describes the internal workings of WakeSense, focusing on its sensor logic, background persistence, and cross-version compatibility.

## Core Components

### 1. WakeSenseService (Foreground Service)
The heart of the application. It maintains a constant presence to listen for sensor events.
- **Type**: `START_STICKY` foreground service with `specialUse` type.
- **Wake Lock**: Uses `PARTIAL_WAKE_LOCK` to keep the CPU active for sensor processing even when the screen is off.
- **Direct Boot**: Marked as `directBootAware` to start before the first unlock.

### 2. GestureValidator (Sensor Logic Engine)
A pure mathematical filtering layer that interprets raw sensor data:
- **Lift-to-Wake**: Detects transition from "Sleep Phase" (flat/pocket) to "Viewing Phase" (tilted up) using accelerometer Z-axis.
- **Double Tap**: Analyzes linear acceleration magnitude peaks within a time window (65ms - 850ms) against a configurable sensitivity threshold (default 0.85g).
- **Flip Gesture**: Uses gyroscope to detect rapid Y-axis rotation.
- **Environmental Context**: Light sensor detects darkness (pockets/bags) to disable gestures and save battery.

### 3. WakeActivity (Screen Wake Helper)
A transparent, single-instance activity used to wake the screen on modern Android versions using `setShowWhenLocked` and `setTurnScreenOn`.

### 4. Receivers
- **BootCompletedReceiver**: Restarts the service after reboot (including Direct Boot / `LOCKED_BOOT_COMPLETED`).
- **UsbConnectionReceiver**: Wakes the screen when a charger is connected and sends charging state to the service for adaptive sensitivity.

## Permission Philosophy
WakeSense is designed to be **banking-app safe**. It does NOT use:
- ~~Accessibility Service~~ — Removed to avoid m-banking conflicts
- ~~Device Admin~~ — Never used
- ~~BIND_NOTIFICATION_LISTENER~~ — Never used

Permissions used:
| Permission | Purpose |
|---|---|
| `WAKE_LOCK` | Keep CPU active for sensor processing |
| `FOREGROUND_SERVICE` | Required for persistent background service |
| `SYSTEM_ALERT_WINDOW` | Required by WakeActivity to turn on screen |
| `RECEIVE_BOOT_COMPLETED` | Auto-start after reboot |
| `VIBRATE` | Haptic feedback on gesture detection |
| `POST_NOTIFICATIONS` | Show service status notification |
| `HIGH_SAMPLING_RATE_SENSORS` | Accurate accelerometer readings |

## Power Management
To counteract Android's aggressive battery saving:
- **Battery Optimization Bridge**: Redirects users to the specific system settings page to whitelist the app.
- **Low-Impact Sensors**: Uses `SensorManager.SENSOR_DELAY_UI` for non-critical sensors (Light/Gyro) and reserves `SENSOR_DELAY_FASTEST` only for the Accelerometer during active monitoring.
- **Sleep Area Detection**: Pauses heavy processing when the phone is stationary to minimize battery drain.

## Cross-Version Compatibility
- **API 21 - 35 Support**: Uses conditional flag checks for `PendingIntent`, `NotificationChannel`, and `KeyguardManager`.
- **Legacy Wake**: Uses deprecated `SCREEN_BRIGHT_WAKE_LOCK` for older devices (API < 27) and `WakeActivity` with `setShowWhenLocked` for newer devices.
- **Vibrator API**: Supports both legacy `Vibrator` and modern `VibratorManager` (API 31+).

## Universal FAT Binary
The build system is configured to bundle all native architectures:
- **ARM64/ARMv7**: Covers almost all modern and legacy smartphones.
- **x86/x86_64**: Ensures compatibility with Chromebooks and Emulators.
