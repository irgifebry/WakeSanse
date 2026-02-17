# WakeSense 📱✨
"Intelligence in every lift and tap"

WakeSense is a high-performance native Android application designed as a robust workaround for devices with broken hardware buttons (Power/Fingerprint). Built with a "Low-Level" philosophy, it ensures your device remains accessible through intelligent sensor gestures.

## 🚀 Key Features
- **Lift-to-Wake**: Automatically lights up the screen when you pick up your phone.
- **Double Tap to Wake/Sleep**: Mimics the premium feature of high-end devices on any phone.
- **Flip-to-Wake**: Simply flip your device to trigger the screen.
- **USB Smart Wake**: Automatically wakes the screen when a charger is connected.
- **Direct Boot Support**: Starts working immediately after your phone reboots, even before you unlock it.
- **Premium Dark UI**: A sleek, modern interface optimized for AMOLED screens.

## 🛠️ Technical Prowess
- **Universal Fatal APK**: Supports `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64` in a single package.
- **Maximum Compatibility**: Supports Android 5.0 (Lollipop) all the way up to Android 16.
- **Zero-Bleeed Battery**: Optimized background service using `PARTIAL_WAKE_LOCK` only when necessary.
- **Integrated Notifications**: Features a real-time status indicator in your notification panel.

## 📦 Installation
1. Download the latest `WakeSense_v1.0_Final_CLEAN_Universal.apk`.
2. Install it on your Android device.
3. Open the app and grant the required permissions:
   - **Accessibility Service**: Required to lock the screen.
   - **Overlay Permission**: Required to wake the screen on modern Android versions.
   - **Battery Optimization**: Ensure you "Exclude" WakeSense to prevent it from being killed.

## ⚙️ Calibration
WakeSense uses a "Universal Sweet Spot" calibration by default. However, you can adjust the **Sensitivity Slider** in the settings:
- **Lower Value (0.5g)**: More sensitive (good for high-end, heavy glass phones).
- **Higher Value (1.0g+)**: Less sensitive (good for older or plastic devices with noisy sensors).

## 📚 Documentation
For more detailed information, please refer to the following documents:
- **[Technical Architecture](ARCHITECTURE.md)**: Deep dive into the internal sensors and background logic.
- **[Troubleshooting Guide](TROUBLESHOOTING.md)**: Common issues and how to fix them (battery optimization, permissions).
- **[Final Handover](FINAL_HANDOVER.md)**: Project summary and completion report.

## 🌍 Localization
Supported languages:
- 🇺🇸 English
- 🇮🇩 Bahasa Indonesia

---
*Developed by Irgi F*
