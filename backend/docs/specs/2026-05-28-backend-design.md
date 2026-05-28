# Car-Bro Backend — Design Spec
**Date:** 2026-05-28
**Stack:** Java 21, Spring Boot, MongoDB Atlas
**Architecture:** Modular Monolith + Hexagonal (Ports & Adapters)

---

## Architecture Overview

Single deployable Spring Boot application organized into strict modules. Each module follows hexagonal architecture:

```
module/
  domain/           → entities, value objects, domain events (pure Java, no framework deps)
  application/      → use cases, inbound ports (interfaces), outbound ports (interfaces)
  infrastructure/   → adapters: MongoDB repos, HTTP controllers, FCM, payment adapters
```

### Modules
| Module | Responsibility |
|--------|---------------|
| `auth` | Registration, login, JWT, OTP, roles |
| `users` | Client profiles, saved addresses |
| `workers` | Profiles, online/offline, location, auto-offline |
| `orders` | Order lifecycle, assignment modes |
| `services` | Service catalog, pricing |
| `payments` | TelCell, IDram, Apple Pay, payouts |
| `notifications` | FCM push, in-app notification feed |
| `reviews` | Mutual ratings, review locking |
| `disputes` | Evidence upload, resolution workflow, strikes |
| `chat` | Order-scoped client↔worker chat, admin↔worker chat, support↔client chat |
| `admin` | Washer approval, config, analytics |

### Real-time
- WebSockets via STOMP over SockJS
- FCM for push notifications

#### WebSocket Channels (updated)
| Channel | Direction | Payload |
|---------|-----------|---------|
| `/topic/worker/{workerId}/request` | Server → Worker | Incoming order request |
| `/topic/order/{orderId}/status` | Server → Client | Order status change |
| `/topic/order/{orderId}/location` | Server → Client | Worker live location |
| `/app/worker/location` | Worker → Server | Worker pushes location update |
| `/topic/broadcast/{radius}` | Server → Workers | New broadcast order in area |
| `/topic/chat/{chatId}` | Server → Participant | New chat message |
| `/app/chat/{chatId}/send` | Client/Worker → Server | Send chat message |

### Database
- MongoDB Atlas, single cluster
- `2dsphere` geospatial index on `worker_profiles.location`

---

## Epic 1: Authentication & Authorization

### Story 1.1 — Phone + OTP Registration
**As a** new user (client or worker), **I want to** register with my phone number via OTP **so that** I have a verified account.
- `POST /api/auth/otp/send` — sends OTP to phone
- `POST /api/auth/otp/verify` — verifies OTP, creates user if new
- Roles: CLIENT (default for client app), WORKER (worker app registration flow)
- **Acceptance:** OTP expires after 5 minutes, max 3 attempts before lockout

### Story 1.2 — JWT Login & Refresh
**As a** registered user, **I want to** receive a JWT access token and refresh token **so that** I stay authenticated.
- Access token TTL: 15 minutes
- Refresh token TTL: 30 days, stored securely
- `POST /api/auth/refresh` — issues new access token from valid refresh token
- **Acceptance:** expired access token returns 401, valid refresh returns new token pair

### Story 1.3 — Role-Based Access Control
**As the** system, **I want to** enforce roles (CLIENT / WORKER / ADMIN) on all endpoints **so that** users can only access their permitted resources.
- Spring Security with JWT role extraction
- Admin endpoints return 403 for non-admin tokens
- **Acceptance:** each role only accesses its designated endpoints

---

## Epic 2: User & Worker Profiles

### Story 2.1 — Client Profile Management
**As a** client, **I want to** manage my profile and saved addresses **so that** I can reuse them for orders.
- `GET/PATCH /api/users/me`
- Saved addresses: label (Home, Work, Other), coordinates
- **Acceptance:** profile updates persist, addresses are retrievable on order creation

### Story 2.2 — Worker Registration & Pending Approval
**As a** worker applicant, **I want to** submit my registration with ID photo **so that** admin can review and approve me.
- `POST /api/workers/register` — name, phone, ID photo upload (pre-signed S3 URL)
- Status set to `PENDING_APPROVAL`
- Admin notified via FCM
- **Acceptance:** worker cannot log in or go online until status is `ACTIVE`

### Story 2.3 — Worker Online/Offline Toggle
**As a** worker, **I want to** toggle my availability **so that** I receive or stop receiving job requests.
- `PATCH /api/workers/me/status` — body: `{ "online": true/false }`
- Cannot go online if status is `SUSPENDED` or `PENDING_APPROVAL`
- **Acceptance:** status change reflected immediately in geo queries

### Story 2.4 — Worker Location Updates
**As the** system, **I want to** receive continuous location updates from online workers **so that** clients can track them and nearby queries are accurate.
- WebSocket: `/app/worker/location` — worker pushes `{ lat, lng }` every 5 seconds while online
- Fallback: `PATCH /api/workers/me/location` for REST polling
- **Acceptance:** worker location in DB updated within 10 seconds of movement

### Story 2.5 — Worker Auto-Offline
**As the** system, **I want to** automatically offline workers who miss requests **so that** active order routing is reliable.
- `missedRequestCount` increments on each unanswered request (60s timeout)
- Warning push sent at threshold - 1
- At threshold (configurable, default 2): status → `AUTO_OFFLINED`, push notification sent
- `POST /api/workers/me/reactivate` — resets count, sets status back to `ONLINE`
- **Acceptance:** worker cannot receive requests while `AUTO_OFFLINED`

---

## Epic 3: Service Catalog

### Story 3.1 — Service CRUD (Admin)
**As an** admin, **I want to** create and manage services **so that** the catalog is always up to date.
- `GET/POST/PATCH/DELETE /api/admin/services`
- Types: `FIXED`, `TIER`, `ADDON`
- Fields: name, description, price (AMD), duration (minutes), isActive
- **Acceptance:** inactive services do not appear in client-facing catalog

### Story 3.2 — Client Service Listing
**As a** client, **I want to** browse available services and add-ons **so that** I can build my order.
- `GET /api/services` — returns only `isActive: true` services
- **Acceptance:** response groups by type (FIXED/TIER/ADDON), sorted by display order

---

## Epic 4: Order Management

### Story 4.1 — Create Order
**As a** client, **I want to** place a wash order with a service, location, and assignment mode **so that** a washer is dispatched.
- `POST /api/orders` — serviceId, addOnIds[], location (lat/lng + address), assignmentMode
- Payment authorized (not captured) at creation
- Status: `PENDING`
- **Acceptance:** order created, payment authorization succeeded, assignment flow triggered

### Story 4.2 — Auto-Assign
**As the** system, **I want to** automatically assign the nearest available worker **so that** the client gets a quick result.
- Geo query: find nearest `ONLINE` worker within configurable radius
- WebSocket + FCM notification sent to worker
- Worker has 60s to accept; on timeout → try next nearest
- After 2 failed attempts → notify client to choose BROADCAST or CLIENT_PICK
- **Acceptance:** worker assigned within 3 nearest attempts or fallback triggered

### Story 4.3 — Broadcast Assignment
**As a** client, **I want to** broadcast my request to all nearby workers **so that** the fastest available one accepts.
- Order visible on all nearby `ONLINE` workers' apps via WebSocket topic
- Client sees workers on map with adjustable radius
- First worker to accept wins; order locked to that worker
- **Acceptance:** simultaneous accepts handled — only first wins, others get "already taken" response

### Story 4.4 — Client Pick Assignment
**As a** client, **I want to** browse nearby workers and pick one **so that** I choose based on rating and ETA.
- `GET /api/workers/nearby` — returns online workers with rating, ETA estimate, distance
- Client selects worker → targeted notification sent
- Worker has 60s to accept/decline
- On decline → client picks again
- **Acceptance:** worker list sorted by distance, includes ratingAverage and ratingCount

### Story 4.5 — Order Status Lifecycle
**As the** system, **I want to** track order status transitions **so that** both parties see real-time progress.
- States: `PENDING → ASSIGNED → EN_ROUTE → IN_PROGRESS → COMPLETED / CANCELLED`
- Worker drives transitions: marks EN_ROUTE, IN_PROGRESS, COMPLETED
- Each transition fires WebSocket event to client: `/topic/order/{orderId}/status`
- **Acceptance:** invalid transitions rejected (e.g., cannot skip EN_ROUTE)

### Story 4.6 — Order Cancellation
**As a** client or worker, **I want to** cancel an order with a reason **so that** the other party is notified.
- `POST /api/orders/:id/cancel` — body: `{ reason }`
- Cancellation before `ASSIGNED`: full refund automatically
- Cancellation after `ASSIGNED`: configurable policy (partial refund or no refund)
- **Acceptance:** payment refunded per policy, both parties notified via push

---

## Epic 5: Payments

### Story 5.1 — Payment Method Management
**As a** client, **I want to** add and manage my payment methods **so that** checkout is fast.
- `POST /api/payments/methods` — add TelCell / IDram / Apple Pay
- `GET /api/payments/methods` — list saved methods
- `DELETE /api/payments/methods/:id`
- **Acceptance:** at least one method required to place an order

### Story 5.2 — Payment Authorization & Capture
**As the** system, **I want to** authorize payment at order creation and capture on completion **so that** clients are only charged for completed washes.
- Authorize on `POST /api/orders`
- Capture on order → `COMPLETED`
- **Acceptance:** authorization held correctly, capture fires automatically on completion

### Story 5.3 — Worker Payout
**As a** worker, **I want to** receive my earnings after each completed job **so that** I am paid fairly.
- Payout triggered on order `COMPLETED`
- Amount = order total × payout percentage (from `system_config`)
- Payout logged in `payments` collection
- **Acceptance:** payout record created per completed order, visible in worker earnings screen

### Story 5.4 — Refunds
**As the** system, **I want to** issue refunds for cancellations and dispute resolutions **so that** clients are protected.
- Auto-refund on pre-assignment cancellation
- Manual refund triggered by admin on dispute resolution (client favor)
- **Acceptance:** refund processed within same payment method, status updated to `REFUNDED`

---

## Epic 6: Reviews & Ratings

### Story 6.1 — Submit Review
**As a** client or worker, **I want to** rate the other party after a completed order **so that** reputation is maintained.
- `POST /api/reviews` — orderId, rating (1–5), comment (optional)
- Direction inferred from caller's role (CLIENT → CLIENT_TO_WORKER, WORKER → WORKER_TO_CLIENT)
- Review window: configurable (default 24h after completion)
- One review per direction per order (unique index)
- **Acceptance:** second review attempt returns 409, expired window returns 403

### Story 6.2 — Rating Aggregation
**As the** system, **I want to** update rating averages after each review **so that** profiles reflect current reputation.
- `worker_profiles.ratingAverage` and `ratingCount` updated on new review
- `users.ratingAverage` and `ratingCount` updated on new review
- **Acceptance:** average recalculated correctly, reflected immediately on profile fetch

### Story 6.3 — Worker Sees Client Rating Before Accepting
**As a** worker, **I want to** see a client's rating before accepting their request **so that** I can make an informed decision.
- Incoming request payload includes: clientRatingAverage, clientRatingCount
- **Acceptance:** all three assignment modes include client rating in worker notification payload

---

## Epic 7: Disputes

### Story 7.1 — Open Dispute
**As a** client, **I want to** open a dispute with evidence after a completed order **so that** issues like scratches are investigated.
- `POST /api/disputes` — orderId, reason (enum), description (optional), evidenceUrls[]
- Evidence uploaded directly to S3 via pre-signed URL before submitting dispute
- Dispute window: configurable (default 48h after completion)
- Order status → `DISPUTED`
- **Acceptance:** at least 1 evidence file required, window enforced, admin notified via push

### Story 7.2 — Admin Dispute Resolution
**As an** admin, **I want to** review dispute evidence and resolve disputes **so that** fair outcomes are reached.
- `PATCH /api/admin/disputes/:id` — status: RESOLVED_CLIENT_FAVOR / RESOLVED_WORKER_FAVOR / ESCALATED, adminNote
- RESOLVED_CLIENT_FAVOR: triggers refund, adds strike to worker
- Strike threshold reached (configurable): worker auto-suspended
- **Acceptance:** resolution updates order status, notifies both parties, triggers payment action

### Story 7.3 — Strike System
**As the** system, **I want to** track worker strikes and auto-suspend at threshold **so that** repeat offenders are flagged.
- `worker_profiles.strikeCount` incremented on each RESOLVED_CLIENT_FAVOR dispute
- At `strikeThreshold` (configurable): status → `SUSPENDED`, admin notified
- Admin can clear strikes and reactivate manually
- **Acceptance:** suspension triggers at exact threshold, worker cannot go online while suspended

---

## Epic 8: Notifications

### Story 8.1 — Push Notifications (FCM)
**As the** system, **I want to** send push notifications for key events **so that** users are informed in real time.
- Events: new order request, order accepted, worker en-route, order completed, dispute opened/resolved, auto-offlined, account approved/suspended
- FCM token stored on login, updated on app open
- **Acceptance:** notifications delivered within 5 seconds of triggering event

### Story 8.2 — In-App Notification Feed
**As a** user, **I want to** see a history of my notifications in the app **so that** I can review missed alerts.
- `GET /api/notifications` — paginated, sorted by createdAt desc
- `PATCH /api/notifications/:id/read` — mark as read
- `PATCH /api/notifications/read-all`
- **Acceptance:** unread count shown as badge, read state persists

---

## Epic 9: Admin Operations

### Story 9.1 — Washer Approval Workflow
**As an** admin, **I want to** review and approve/reject worker applications **so that** only vetted washers work for Car-bro.
- `GET /api/admin/workers?status=PENDING_APPROVAL`
- `PATCH /api/admin/workers/:id` — status: ACTIVE / REJECTED, note
- Worker notified via push on decision
- **Acceptance:** approved worker can log in and go online, rejected worker sees rejection reason

### Story 9.2 — System Config Management
**As an** admin, **I want to** update system configuration values without a code deploy **so that** operational parameters can be tuned live.
- `GET /api/admin/config` — returns all key-value config entries
- `PUT /api/admin/config/:key` — update a value
- Keys: `auto_offline_threshold`, `broadcast_radius_km`, `dispute_window_hours`, `payout_percentage`, `review_window_hours`, `strike_threshold`
- **Acceptance:** updated config values take effect on next use without restart

### Story 9.3 — Analytics Endpoints
**As an** admin, **I want to** query operational analytics **so that** I can monitor business health.
- `GET /api/admin/analytics/revenue?period=daily|weekly|monthly`
- `GET /api/admin/analytics/orders?groupBy=assignmentMode|status`
- `GET /api/admin/analytics/workers/top` — top 10 by completed orders and rating
- `GET /api/admin/analytics/disputes` — dispute rate, resolution breakdown
- **Acceptance:** all endpoints return data aggregated correctly from MongoDB

### Story 9.4 — Promo Codes
**As an** admin, **I want to** create and manage promo codes **so that** I can run promotions.
- `POST /api/admin/promos` — code, discountType (PERCENT/FIXED), value, maxUses, expiresAt
- `GET /api/admin/promos` — list with usage stats
- Client applies code at checkout: `POST /api/orders/apply-promo`
- **Acceptance:** expired/exhausted codes rejected at checkout, discount applied to order total

---

## Epic 10: Chat

### Story 10.1 — Client ↔ Worker Order Chat
**As a** client or worker, **I want to** chat during an active order **so that** we can coordinate (e.g., worker can't find the client).
- Chat opens automatically when order reaches `ASSIGNED` status
- Chat type: `ORDER` — scoped to a single order, both parties identified by their role
- Real-time via WebSocket: `/topic/chat/{chatId}` for incoming, `/app/chat/{chatId}/send` to send
- Chat is **read-only (archived)** when order reaches `COMPLETED` or `CANCELLED` — no new messages
- Phone numbers of both parties shown in chat header for out-of-app contact
- `GET /api/chats/order/{orderId}` — fetch chat history
- `POST /api/chats/order/{orderId}/messages` — REST fallback for sending
- **Acceptance:** messages delivered in real time, chat locked after order closes, history preserved

### Story 10.2 — Admin ↔ Worker Chat
**As an** admin or worker, **I want to** message each other directly **so that** operational issues can be resolved quickly.
- Chat type: `ADMIN_WORKER` — not order-scoped, persistent conversation per worker
- Initiated by either side
- Admin sees all worker conversations in the admin panel
- Worker sees chat in their app's notification/support section
- `GET /api/admin/chats/workers` — list of worker conversations
- `GET /api/admin/chats/workers/{workerId}` — conversation history
- **Acceptance:** messages delivered in real time, history persists indefinitely

### Story 10.3 — Support ↔ Client Chat
**As a** client, **I want to** contact Car-bro support **so that** I can get help with issues.
- Chat type: `SUPPORT_CLIENT` — persistent conversation per client
- Client sees sender as **"Car-bro Support"** (admin identity hidden)
- Multiple admins can respond to the same conversation; client always sees "Car-bro Support"
- Admin panel shows all open support conversations with unread counts
- `GET /api/chats/support` — client fetches their support conversation
- `POST /api/chats/support/messages` — client sends message
- `GET /api/admin/chats/support` — admin lists all support conversations
- **Acceptance:** client never sees admin name/identity, any admin can respond, unread badge shown

---

## Epic 11: Work Evidence

### Story 11.1 — Worker Uploads Completion Evidence
**As a** worker, **I want to** upload photo/video evidence of the completed wash **so that** the quality of work is documented.
- Worker must upload at least 1 photo or video before the "Complete Wash" button is enabled
- Evidence uploaded directly to S3 via pre-signed URL: `POST /api/orders/{orderId}/evidence/upload-url`
- After upload, worker registers the URL: `POST /api/orders/{orderId}/evidence`
- Evidence stored in order record as `completionEvidenceUrls[]`
- **Acceptance:** COMPLETED status transition blocked until at least 1 evidence file registered

### Story 11.2 — Evidence Visible to Admin
**As an** admin, **I want to** view work evidence for any order **so that** I can verify work quality and support dispute resolution.
- Order detail in admin panel shows completion evidence gallery
- Evidence also surfaced alongside dispute evidence when a dispute exists
- **Acceptance:** evidence files accessible from order detail, displayed inline

---

## Data Models

### Collections Summary
| Collection | Key Fields |
|-----------|-----------|
| `users` | id, name, phone, role, fcmToken, ratingAverage, ratingCount, status |
| `worker_profiles` | id, userId, onlineStatus, location (Point), ratingAverage, ratingCount, strikeCount, missedRequestCount |
| `orders` | id, clientId, workerId, assignmentMode, status, location, serviceId, addOnIds, totalPrice, paymentStatus, completionEvidenceUrls[] |
| `services` | id, name, type, price, durationMinutes, isActive |
| `payments` | id, orderId, clientId, workerId, amount, status, gatewayRef |
| `reviews` | id, orderId, reviewerId, revieweeId, direction, rating, comment |
| `disputes` | id, orderId, clientId, workerId, reason, evidenceUrls, status, strikeIssued, adminNote |
| `notifications` | id, userId, title, body, type, referenceId, read |
| `system_config` | key, value |
| `promos` | id, code, discountType, value, maxUses, usedCount, expiresAt |
| `chats` | id, type (ORDER/ADMIN_WORKER/SUPPORT_CLIENT), participantIds[], orderId (nullable), status (OPEN/ARCHIVED) |
| `chat_messages` | id, chatId, senderId, senderRole, body, sentAt, readBy[] |
