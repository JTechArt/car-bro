# Car-bro Client App

Flutter mobile app for end customers — request on-demand car washes anywhere in Yerevan.

**Stack:** Flutter 3.x · Dart · Riverpod · GoRouter · Dio · Firebase Messaging · Google Maps

---

## Prerequisites

### 1 — Install Flutter

Follow the official guide for your OS: [flutter.dev/docs/get-started/install](https://flutter.dev/docs/get-started/install)

Quick install on macOS:
```bash
# Option A: Install via homebrew
brew install --cask flutter

# Option B: Manual download
# Download from https://flutter.dev/docs/development/tools/sdk/releases
# Extract and add to PATH
```

Verify installation:
```bash
flutter --version    # must show 3.x
flutter doctor       # checks all dependencies
```

`flutter doctor` output should show no errors for the platform you want to run on (iOS/Android).

### 2 — Install Xcode (for iOS) — macOS only

```bash
# Install Xcode from App Store, then:
sudo xcode-select --switch /Applications/Xcode.app/Contents/Developer
sudo xcodebuild -runFirstLaunch
```

### 3 — Install Android Studio (for Android)

Download from [developer.android.com/studio](https://developer.android.com/studio).
- Open Android Studio → SDK Manager → Install Android SDK, platform tools, and an emulator image.
- Accept Android licenses: `flutter doctor --android-licenses`

### 4 — Backend running

The app connects to the backend API. Make sure the backend is running:
- Local: `http://localhost:8080`
- See [backend/README.md](../backend/README.md)

---

## 1 — Get Dependencies

```bash
cd client-app
flutter pub get
```

---

## 2 — Configure API URL

The app reads the backend URL from a Dart define. For local development:

Create a file `client-app/.env` (or pass `--dart-define` when running):

```bash
# When running locally, pass the backend URL:
flutter run --dart-define=API_BASE_URL=http://localhost:8080

# For a device on the same WiFi network as your Mac:
flutter run --dart-define=API_BASE_URL=http://192.168.x.x:8080
```

> **iOS Simulator:** use `http://localhost:8080`  
> **Android Emulator:** use `http://10.0.2.2:8080` (emulator's alias for host machine)  
> **Physical device:** use your Mac's local IP (e.g. `http://192.168.1.5:8080`)

---

## 3 — Run the App

### iOS Simulator

```bash
cd client-app

# List available simulators
flutter devices

# Run on iOS Simulator (no device flag needed if only one simulator is open)
flutter run --dart-define=API_BASE_URL=http://localhost:8080
```

### Android Emulator

```bash
cd client-app

# Start an emulator from Android Studio, or:
emulator -avd <your-avd-name> &

# Run
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080
```

### Physical Device (iOS or Android)

Connect your device via USB, enable developer mode / USB debugging, then:
```bash
flutter devices               # confirm your device appears
flutter run --dart-define=API_BASE_URL=http://192.168.x.x:8080
```

Replace `192.168.x.x` with your Mac's IP address on the local network (`ifconfig | grep inet`).

---

## 4 — Firebase Setup (Push Notifications)

Push notifications require a Firebase project. For local development, the backend falls back gracefully when Firebase is not configured — everything works except push notifications.

If you want push notifications:
1. Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
2. Add an iOS and/or Android app
3. Download `google-services.json` (Android) → place in `client-app/android/app/`
4. Download `GoogleService-Info.plist` (iOS) → place in `client-app/ios/Runner/`
5. Place the Firebase Admin SDK JSON on the backend (see backend README)

---

## 5 — Run Tests

```bash
cd client-app
flutter test
```

---

## Common Issues

| Problem | Fix |
|---------|-----|
| `flutter doctor` errors | Follow the fix shown in the doctor output |
| `Connection refused` | Backend not running, or wrong API URL for your platform |
| iOS: no simulators listed | Open Xcode → Preferences → Platforms → Download a simulator |
| Android: `SDK not found` | Set `ANDROID_HOME` or configure in Android Studio |
| `MissingPluginException` | Run `flutter clean && flutter pub get`, then re-run |
| Maps not showing | Requires a Google Maps API key in `AndroidManifest.xml` / `AppDelegate.swift` |

---

## Project Structure

```
client-app/lib/
├── main.dart               App entry point
├── app.dart                Router + providers setup
├── core/
│   ├── network/            Dio HTTP client, API endpoints
│   ├── storage/            Secure JWT storage
│   ├── router/             GoRouter navigation
│   └── theme/              Colors, typography (blue/cyan)
└── features/
    ├── auth/               OTP login, onboarding
    ├── home/               Map view, request button
    ├── services/           Service selection, add-ons
    ├── assignment/         Auto-assign, broadcast, client pick
    ├── orders/             Order tracking, history
    ├── chat/               Order chat, support chat
    ├── payment/            Payment methods, checkout
    ├── reviews/            Star rating, dispute filing
    ├── notifications/      FCM push, notification feed
    └── profile/            User profile, addresses
```
