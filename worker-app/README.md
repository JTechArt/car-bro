# Car-bro Worker App

Flutter mobile app for Car-bro washers — receive job requests, navigate to clients, complete washes.

**Stack:** Flutter 3.x · Dart · Riverpod · GoRouter · Dio · Firebase Messaging · Geolocator

---

## Prerequisites

Same as the client app — Flutter 3.x, Xcode (iOS), Android Studio (Android).

See [client-app/README.md](../client-app/README.md) for the full Flutter setup guide.

---

## 1 — Get Dependencies

```bash
cd worker-app
flutter pub get
```

---

## 2 — Configure API URL

Same pattern as the client app — pass the backend URL at run time:

```bash
# iOS Simulator
flutter run --dart-define=API_BASE_URL=http://localhost:8080

# Android Emulator
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080

# Physical device (replace with your Mac's local IP)
flutter run --dart-define=API_BASE_URL=http://192.168.x.x:8080
```

> **Tip:** Find your Mac's local IP with `ifconfig | grep "inet " | grep -v 127`

---

## 3 — Run the App

### iOS Simulator

```bash
cd worker-app
flutter run --dart-define=API_BASE_URL=http://localhost:8080
```

### Android Emulator

```bash
cd worker-app

# Start emulator from Android Studio, then:
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080
```

### Physical Device

```bash
flutter devices                    # confirm device is listed
flutter run --dart-define=API_BASE_URL=http://192.168.x.x:8080
```

---

## 4 — Worker Account Setup

Workers must be registered and approved by an admin before they can log in.

**To create a test worker account:**

1. Start the backend and admin panel
2. Open the admin panel at `http://localhost:3000`
3. The worker app registration flow sends an application — submit it from the worker app
4. Approve the worker in the admin panel under **Washers → Approval Queue**
5. The worker can now log in and go online

**Quick test via API (skip the app UI):**
```bash
# 1. Send OTP (role=WORKER)
curl -X POST http://localhost:8080/api/auth/otp/send \
  -H "Content-Type: application/json" \
  -d '{"phone": "+37491000002"}'

# 2. OTP printed in backend terminal — verify it
curl -X POST http://localhost:8080/api/auth/otp/verify \
  -H "Content-Type: application/json" \
  -d '{"phone": "+37491000002", "code": "XXXXXX", "role": "WORKER"}'

# 3. Register worker profile (use token from step 2)
curl -X POST http://localhost:8080/api/workers/register \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{"name": "Test Washer", "phone": "+37491000002", "idPhotoUrl": "https://example.com/photo.jpg"}'

# 4. Approve via admin panel or API (requires admin JWT)
```

---

## 5 — Background Location

The worker app tracks location while online. On iOS and Android, you must grant **"Always Allow"** location permission when prompted.

- **iOS:** Settings → Worker App → Location → Always
- **Android:** Settings → Apps → Worker App → Permissions → Location → Allow all the time

---

## 6 — Run Tests

```bash
cd worker-app
flutter test
```

---

## Common Issues

| Problem | Fix |
|---------|-----|
| Can't log in | Worker not approved — approve in admin panel first |
| Location not updating | Grant "Always Allow" location permission |
| `Connection refused` | Backend not running, or wrong API URL for your platform |
| Incoming request screen not appearing | Worker must be online (toggle on home screen) |
| FCM push not working | Firebase not configured — see Firebase section in client-app README |

---

## Project Structure

```
worker-app/lib/
├── main.dart               App entry point
├── app.dart                Router + providers setup
├── core/
│   ├── network/            Dio HTTP client, API endpoints
│   ├── storage/            Secure JWT storage
│   ├── router/             GoRouter navigation
│   └── theme/              Colors, typography (green/teal — distinct from client)
└── features/
    ├── auth/               Registration (ID photo upload), OTP login, pending approval
    ├── home/               Dashboard, online/offline toggle, daily stats
    ├── availability/       Auto-offline handling, reactivation
    ├── requests/           Incoming request screen (60s countdown timer)
    ├── active_order/       Navigation to client, evidence upload, complete wash
    ├── chat/               Order chat with client, admin chat
    ├── earnings/           Per-job earnings, payout status
    ├── orders/             Order history
    ├── reviews/            Rate the client
    ├── profile/            Worker profile, rating, strikes
    └── location/           Background GPS tracking, WebSocket sender
```

## Key Worker Flows

```
Register → Admin Approval → Login → Go Online
  → Receive Request (60s to accept) → Navigate to Client
  → Start Wash → Upload Evidence (required) → Complete
  → Rate Client
```
