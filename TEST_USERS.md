# Test Users

Predefined test users are declared in [`backend/src/main/resources/local-users.json`](backend/src/main/resources/local-users.json).

When the backend runs with the `local` Spring profile:
- Users are **auto-seeded** into MongoDB on startup (idempotent)
- OTPs are **fixed** — no SMS, no random code, just use the value below

---

## Credentials

| Role | Phone | Email | OTP | Name |
|------|-------|-------|-----|------|
| `CLIENT` | `+37491000001` | client@carbro.am | `111111` | Test Client |
| `WORKER` | `+37491000002` | worker@carbro.am | `222222` | Test Worker |
| `ADMIN` | `+37491000003` | admin@carbro.am | `333333` | Test Admin |

---

## Auth Flow (all roles)

```
POST /api/auth/otp/send
{ "phone": "+37491000001", "role": "CLIENT" }

POST /api/auth/otp/verify
{ "phone": "+37491000001", "code": "111111" }

→ { "accessToken": "...", "refreshToken": "..." }
```

Use `Authorization: Bearer <accessToken>` on subsequent requests.

---

## Worker notes

The test worker is seeded with `WorkerStatus.ACTIVE` and a Yerevan location — no admin approval step needed for local testing.

---

## Admin Dashboard UI

> The email/password login (`POST /api/auth/admin/login`) is **not yet implemented** in the backend. The admin app runs against MSW mocks locally.

| Field | Value |
|-------|-------|
| Email | `admin@carbro.am` |
| Password | any value |

---

## Adding more test users

Edit [`local-users.json`](backend/src/main/resources/local-users.json) — the seeder and OTP generator both read from it automatically.
