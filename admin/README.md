# Car-bro Admin Panel

React + TypeScript web application for the Car-bro operations team.

**Stack:** React 18 · TypeScript · Vite · TanStack Query · Zustand · React Router · Tailwind CSS · Recharts

---

## Prerequisites

- **Node.js 20+** — install via [nvm](https://github.com/nvm-sh/nvm):
  ```bash
  # Install nvm (if not installed)
  curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.39.7/install.sh | bash
  source ~/.nvm/nvm.sh

  # Install and use Node 20
  nvm install 20
  nvm use 20
  node --version   # must show v20.x
  ```
- **Backend running** on `http://localhost:8080` (see [backend/README.md](../backend/README.md))

---

## 1 — Install Dependencies

```bash
cd admin
nvm use 20        # ensure Node 20 is active
npm install
```

This installs all packages from `package.json` into `node_modules/`. Takes ~30 seconds on first run.

---

## 2 — Configure Environment

Create a `.env.local` file in `admin/`:

```bash
# admin/.env.local  (never commit this file)
VITE_API_URL=http://localhost:8080/api
VITE_WS_URL=http://localhost:8080/ws
```

> If these are not set, the app defaults to `/api` and `/ws` — which works when the admin panel is served through a proxy pointing to the backend.
> For local development with the backend on port 8080, **set these explicitly**.

---

## 3 — Start the Dev Server

```bash
cd admin
nvm use 20
npm run dev
```

**Expected output:**
```
  VITE v5.x.x  ready in XXXms

  ➜  Local:   http://localhost:3000/
  ➜  Network: http://192.168.x.x:3000/
```

Open **http://localhost:3000** in your browser.

---

## 4 — Log In

Default admin credentials (configured on the backend):
- **Email:** admin@carbro.am  
- **Password:** your-admin-password

> In local development, the backend currently uses the `POST /api/auth/admin/login` endpoint. An admin account must exist in the database. You can seed one via MongoDB Compass or the backend's admin API.

---

## 5 — Run Tests

```bash
cd admin
nvm use 20
npm run test:run      # run all tests once
npm test              # run in watch mode
```

All 47 tests should pass.

---

## 6 — Build for Production

```bash
cd admin
nvm use 20
npm run build
```

Output goes to `admin/dist/`. Serve it with any static file server:
```bash
npm run preview       # preview the production build locally
```

---

## Common Issues

| Problem | Fix |
|---------|-----|
| `node: command not found` | Run `nvm use 20` or set Node 20 as default |
| `crypto.getRandomValues` error | Node version is < 18. Run `nvm use 20` |
| Blank page / no data | Backend is not running. Start it first (port 8080) |
| `CORS` errors in browser | Check `VITE_API_URL` in `.env.local` and backend CORS config |
| Port 3000 already in use | Change port: `npm run dev -- --port 3001` |

---

## Project Structure

```
admin/src/
├── types/index.ts          Shared TypeScript types
├── store/                  Zustand state (auth, UI)
├── lib/                    Axios client, React Query, WebSocket
├── hooks/                  Shared hooks (useToast)
├── components/
│   ├── layout/             AppLayout, Sidebar, SidebarItem
│   └── ui/                 Button, Badge, Modal, Table, etc.
└── features/
    ├── auth/               Login page
    ├── dashboard/          Stats, alerts, live worker map
    ├── washers/            Approval queue, worker list, detail
    ├── orders/             Order list, detail, admin actions
    ├── disputes/           Dispute queue, resolution form
    ├── clients/            Client list, detail
    ├── chat/               Support + worker chat (two-panel)
    ├── services/           Service catalog management
    ├── payouts/            Worker payout processing
    ├── promos/             Promo code management
    ├── analytics/          Revenue, order stats, top workers
    └── config/             System configuration editor
```

## Pages Overview

| URL | Description |
|-----|-------------|
| `/login` | Admin sign-in |
| `/dashboard` | Live ops overview |
| `/washers/approval` | Pending washer approvals |
| `/washers` | All washers with filters |
| `/washers/:id` | Washer detail + actions |
| `/orders` | Order list with filters |
| `/orders/:id` | Order detail + timeline + evidence |
| `/disputes` | Dispute queue |
| `/disputes/:id` | Dispute detail + resolution |
| `/clients` | Client list |
| `/chat/support` | Client support chat |
| `/chat/workers` | Worker chat |
| `/services` | Service catalog |
| `/payouts` | Worker payouts |
| `/promos` | Promo codes |
| `/analytics` | Charts and stats |
| `/config` | System config editor |
