# WakeSense Troubleshooting Guide

## Common Issues

### 1. Screen doesn't wake when I lift my phone
- **Check**: Is the service enabled? Look for the persistent notification.
- **Fix**: Open WakeSense and toggle the main switch ON.
- **Calibration**: Try lowering the sensitivity value in Settings (e.g., from 0.85g to 0.6g).

### 2. Service keeps getting killed by the system
- **Cause**: Android's battery optimization is killing the background service.
- **Fix**:
  1. Open WakeSense → Tap "Battery Optimization" button.
  2. Select "Don't Optimize" or "Unrestricted".
  3. On some phones (Xiaomi, Samsung, Oppo), you may also need to:
     - Lock the app in recent apps (swipe down on the app card).
     - Disable "Auto-start management" restrictions.

### 3. WakeSense doesn't start after reboot
- **Cause**: The app needs Boot Completed permission.
- **Fix**: This permission is granted automatically. If it still doesn't work, manually open the app once after reboot.

### 4. Overlay permission keeps resetting
- **Cause**: Some Android skins reset overlay permission after updates.
- **Fix**: Open WakeSense → Tap "Overlay Permission" button → Enable it again.

### 5. Double tap doesn't work reliably
- **Cause**: Sensitivity threshold is too high for your device.
- **Fix**: Go to Settings → Lower the sensitivity slider to around 0.5g - 0.7g.
- **Tip**: Use the Dashboard screen to see your sensor's noise level in real-time.

### 6. Battery drain seems high
- **What's normal**: WakeSense uses approximately 1-3% battery per day.
- **If higher**: 
  - Check that battery optimization exclusion is set (not "Optimized").
  - Ensure no other apps are waking WakeSense unnecessarily.

### 7. M-banking app shows "Risky App Detected"
- **Status**: This issue has been **permanently fixed** in v2.0.
- **How**: WakeSense no longer uses Accessibility Service or any other permission that banking apps flag as risky.
- **If still occurring**: Make sure you are using the latest version of WakeSense. Uninstall the old version completely and install the new APK.

## Device-Specific Notes

### Samsung (One UI)
- Go to Settings → Battery → Background Usage Limits → Never sleeping apps → Add WakeSense.

### Xiaomi (MIUI)
- Go to Settings → Apps → WakeSense → Battery saver → No restrictions.
- Also enable "Autostart" for WakeSense.

### Oppo/Realme (ColorOS)
- Go to Settings → Battery → WakeSense → Allow background activity.
- Add WakeSense to "Startup Manager" whitelist.

### Vivo (FuntouchOS)
- Go to Settings → Battery → High background power consumption → Enable for WakeSense.
