# WakeSense
"Intelligence in every lift and tap"

WakeSense is a high-performance native Android application designed as a robust workaround for devices with broken hardware buttons (Power/Fingerprint). Built with a "Low-Level" philosophy, it ensures your device remains accessible through intelligent sensor gestures.

## Key Features
- **Lift-to-Wake**: Automatically lights up the screen when you pick up your phone.
- **Double Tap to Wake**: Mimics the premium feature of high-end devices on any phone.
- **Flip-to-Wake**: Simply flip your device to trigger the screen.
- **USB/Charger Wake**: Screen turns on automatically when you plug in a charger.
- **Smart Haptics**: Subtle vibration feedback confirms every successful gesture.
- **Smart Charging**: Automatically adjusts sensor sensitivity when charging.
- **Banking Safe**: Zero risky permissions — fully compatible with all m-banking apps (SeaBank, BCA, Mandiri, BRI, etc).
- **Direct Boot Support**: Starts working immediately after your phone reboots, even before you unlock it.
- **Premium Dark UI**: A sleek, modern interface optimized for AMOLED screens.

## Technical Prowess
- **Universal FAT APK**: Supports `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64` in a single package.
- **Maximum Compatibility**: Supports Android 5.0 (Lollipop) all the way up to Android 16.
- **Zero-Bleed Battery**: Optimized background service using `PARTIAL_WAKE_LOCK` only when necessary.
- **No Risky Permissions**: Does NOT use Accessibility Service or Device Admin. Safe for all banking apps.

## Installation
1. Download the latest `WakeSense.apk`.
2. Install it on your Android device.
3. Open the app and grant the required permissions:
   - **Overlay Permission**: Required to wake the screen on modern Android versions.
   - **Battery Optimization**: Ensure you "Exclude" WakeSense to prevent it from being killed.

## Calibration
WakeSense uses a "Universal Sweet Spot" calibration by default. However, you can adjust the **Sensitivity Slider** in the settings:
- **Lower Value (0.5g)**: More sensitive (good for high-end, heavy glass phones).
- **Higher Value (1.0g+)**: Less sensitive (good for older or plastic devices with noisy sensors).

You can also monitor your sensor's real-time noise level in the **Dashboard** screen using the built-in Noise Meter.

## Documentation
For more detailed information, please refer to the following documents:
- **[Technical Architecture](ARCHITECTURE.md)**: Deep dive into the internal sensors and background logic.
- **[Troubleshooting Guide](TROUBLESHOOTING.md)**: Common issues and how to fix them (battery optimization, permissions).
- **[Final Handover](FINAL_HANDOVER.md)**: Project completion summary.
