# Troubleshooting Guide 🔍

WakeSense runs as a background service. Because modern Android systems are very aggressive about saving battery, you might encounter situations where the app stops working. Follow this guide to fix them.

## 1. App Stops Working After Some Time
The most common cause is the Android "Battery Optimizer" or "Task Killer".
- **Fix**: Go to **App Info > Battery** and set it to **"Unrestricted"** or **"Don't Optimize"**.
- **Samsung Users**: Go to **Settings > Device Care > Battery > Background power usage limits** and add WakeSense to **"Never sleeping apps"**.

## 2. Screen Doesn't Lock
- **Cause**: The Accessibility Service is not active.
- **Fix**: Open WakeSense, click the **"Enable Accessibility"** button, find **WakeSense** in the list, and turn the switch **ON**.

## 3. Screen Doesn't Wake Up
- **Cause**: Overlay permission missing or sensor is sleeping.
- **Fix**:
  - Ensure **"Appear on top"** (Overlay) permission is granted.
  - Try increasing the **Sensitivity** in the app settings to `1.0g` or higher.
  - Some devices disable sensors in "Extreme Power Saving Mode". Disable this mode.

## 4. Gestures Are Too Sensitive (Accidental Wakes)
- **Fix**: Decrease the **Sensitivity** in the app settings (try `0.7g` or `0.6g`).

## 5. App Doesn't Start After Reboot
- **Cause**: "Auto-start" is disabled by the system.
- **Fix**: Check your phone's security settings (like "Security" or "Mobile Manager" app) and ensure **WakeSense** is allowed to **"Auto-start"** or **"Start on boot"**.

---
*Still having issues? Try turning the Master Switch OFF and then ON again.*
