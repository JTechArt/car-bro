# Car-bro Backend

Spring Boot 3 REST API — serves the admin panel, client app, and worker app.

**Stack:** Java 21 · Spring Boot 3.3 · Maven · MongoDB · Spring Security (JWT) · Spring WebSocket (STOMP)

---

## Prerequisites

- **Java 21** — install via [SDKMAN](https://sdkman.io):
  ```bash
  curl -s "https://get.sdkman.io" | bash
  source "$HOME/.sdkman/bin/sdkman-init.sh"
  sdk install java 21-tem
  sdk use java 21-tem
  java -version   # must show 21
  ```
- **MongoDB** — either local installation **or** Docker

---

## 1 — Start MongoDB

### Option A: Local MongoDB (no auth — default for local dev)

If MongoDB is installed locally without authentication, no extra setup is needed.
The backend connects to `mongodb://localhost:27017/carbro` by default.

Verify MongoDB is running:
```bash
mongosh --eval "db.runCommand({ connectionStatus: 1 })"
# Should show: ok: 1
```

### Option B: Docker MongoDB (with auth)

```bash
cd backend
docker compose up -d
```

Then override the connection string:
```bash
export MONGODB_URI="mongodb://carbro:carbro_secret@localhost:27017/carbro?authSource=admin"
```

---

## 2 — Configure Environment Variables

Create a `.env` file in `backend/` (or export in your shell):

```bash
# backend/.env  (never commit this file)
JWT_SECRET=your-very-long-secret-key-at-least-32-characters-here

# Optional — only needed for production features
# MONGODB_URI=mongodb+srv://user:pass@cluster.mongodb.net/carbro
# AWS_S3_BUCKET=carbro-evidence
# AWS_REGION=us-east-1
# AWS_ACCESS_KEY_ID=AKIA...
# AWS_SECRET_ACCESS_KEY=...
# FIREBASE_CREDENTIALS_PATH=/path/to/firebase-service-account.json
```

> **Note:** `JWT_SECRET` is the only required variable for local development.
> S3 and Firebase use stub adapters locally (they log to console instead of calling real services).

Export the variable before running:
```bash
export JWT_SECRET="local-dev-secret-minimum-32-chars-long-here"
```

---

## 3 — Run the Backend

```bash
cd backend
export JWT_SECRET="local-dev-secret-minimum-32-chars-long-here"
./mvnw spring-boot:run
```

First run downloads dependencies (~2 min). Subsequent runs are fast.

**Expected output:**
```
Started CarBroApplication in X.XXX seconds
```

The API is now available at **http://localhost:8080**

> **From VS Code / Cursor:** Use the **`Backend: Run via Maven (terminal)`** launch config — no terminal needed.

---

## 4 — Verify It Works

Open Swagger UI in your browser:
```
http://localhost:8080/swagger-ui/index.html
```

Or test the health endpoint:
```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

Or send an OTP (logs code to console in dev):
```bash
curl -X POST http://localhost:8080/api/auth/otp/send \
  -H "Content-Type: application/json" \
  -d '{"phone": "+37491000001"}'
# Check terminal — OTP printed: [SMS] To: +37491000001
```

---

## 5 — Run Tests

```bash
cd backend
./mvnw test
```

Tests use **embedded MongoDB** (Flapdoodle) — no real MongoDB needed for tests.

## Common Maven Commands

| Command | What it does |
|---------|-------------|
| `./mvnw spring-boot:run` | Start the app |
| `./mvnw compile` | Compile only (fast) |
| `./mvnw test` | Run all 80 tests |
| `./mvnw package -DskipTests` | Build JAR without tests |
| `./mvnw clean` | Delete `target/` folder |
| `./mvnw clean package` | Clean + build JAR |

Run a specific test class:
```bash
./mvnw test -Dtest="com.carbro.auth.AuthServiceTest"
```

---

## Common Issues

| Problem | Fix |
|---------|-----|
| `JWT_SECRET not set` | Export `JWT_SECRET` env var (see step 2) |
| `Connection refused :27017` | Start MongoDB (local or Docker) |
| `Port 8080 already in use` | `lsof -i :8080` then kill the process |
| `mvnw not executable` | `chmod +x mvnw` |
| Java version wrong | `sdk use java 21-tem` or set `JAVA_HOME` |
| Adobe registry SSL error | `.mvn/settings.xml` handles this automatically |

---

## Project Structure

```
backend/
├── src/main/java/com/carbro/
│   ├── auth/           OTP login, JWT tokens
│   ├── workers/        Worker profiles, online/offline
│   ├── orders/         Order lifecycle, assignment modes
│   ├── services/       Service catalog
│   ├── payments/       Payment methods (stub)
│   ├── reviews/        Mutual ratings
│   ├── disputes/       Dispute filing and resolution
│   ├── chat/           Real-time chat (WebSocket)
│   ├── notifications/  Push notifications (FCM stub)
│   └── admin/          Admin operations, analytics, config
├── src/test/           Unit + integration tests
├── pom.xml             Maven dependencies
├── .mvn/               Maven wrapper + settings
└── docker-compose.yml  Optional: Docker MongoDB
```

## API Reference

Full interactive docs at: **http://localhost:8080/swagger-ui/index.html**

Key endpoints:
- `POST /api/auth/otp/send` — send OTP to phone
- `POST /api/auth/otp/verify` — verify OTP, get JWT tokens
- `GET  /api/services` — list active wash services
- `POST /api/orders` — create a wash order
- `GET  /api/workers/nearby?lat=&lng=` — nearby online workers
