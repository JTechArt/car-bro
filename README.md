# Car-bro — On-Demand Car Washing Platform

Car-bro is an on-demand mobile car wash service for Yerevan, Armenia. Washers travel to clients on mopeds and perform quick dry washes at the client's location.

## Monorepo Structure

```
car-bro/
├── backend/        Java 21 + Spring Boot 3 API (serves all clients)
├── admin/          React + TypeScript admin panel (operations team)
├── client-app/     Flutter mobile app (end customers)
└── worker-app/     Flutter mobile app (washers/workers)
```

## Prerequisites — Install These First

| Tool | Version | Install |
|------|---------|---------|
| Java | 21 | [sdkman.io](https://sdkman.io) → `sdk install java 21-tem` |
| Docker | latest | [docker.com](https://www.docker.com/get-started) |
| Node.js | 20+ | [nvm](https://github.com/nvm-sh/nvm) → `nvm install 20 && nvm use 20` |
| Flutter | 3.x | [flutter.dev](https://flutter.dev/docs/get-started/install) |
| Git | any | pre-installed on macOS |

Verify installations:
```bash
java -version        # should show 21.x
docker --version     # should show 20+
node --version       # should show v20.x
flutter --version    # should show 3.x
```

## Quick Start — Run Everything Locally

### Step 1 — Clone the repo
```bash
git clone <repo-url>
cd car-bro
```

### Step 2 — Start MongoDB (required by backend)
```bash
cd backend
docker compose up -d
```
MongoDB runs on `localhost:27017` with credentials `carbro / carbro_secret`.

### Step 3 — Start the backend
See [backend/README.md](backend/README.md)

### Step 4 — Start the admin panel
See [admin/README.md](admin/README.md)

### Step 5 — Run mobile apps
See [client-app/README.md](client-app/README.md) and [worker-app/README.md](worker-app/README.md)

## Recommended Startup Order

```
MongoDB  →  Backend (port 8080)  →  Admin Panel (port 3000)  →  Mobile Apps
```

## Port Reference

| Service | URL |
|---------|-----|
| Backend API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Admin Panel | http://localhost:3000 |
| MongoDB | localhost:27017 |
