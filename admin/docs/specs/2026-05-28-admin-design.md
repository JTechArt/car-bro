# Car-Bro Admin Panel — Design Spec
**Date:** 2026-05-28
**Stack:** React, TypeScript
**Users:** Car-bro operations team managing the platform

---

## Overview
The admin panel is the operational control center for Car-bro. It covers washer onboarding, order oversight, dispute resolution, service configuration, payouts, promo codes, analytics, and system configuration.

---

## Epic 1: Authentication

### Story 1.1 — Admin Login
**As an** admin, **I want to** log in securely **so that** only authorized staff access the panel.
- Email + password login (admin accounts created manually, no self-registration)
- JWT stored in memory (not localStorage) for security
- Session expires after 8 hours of inactivity
- **Acceptance:** non-admin JWT rejected, session expiry redirects to login

---

## Epic 2: Dashboard

### Story 2.1 — Operations Dashboard
**As an** admin, **I want to** see a real-time overview of the platform **so that** I can monitor daily operations.
- Live stats cards: active orders, online workers, today's revenue (AMD), completed orders today, cancelled today
- Alert cards (highlighted if non-zero): open disputes, pending washer approvals, auto-offlined workers
- Live map: all ONLINE workers as pins with their current location
- Recent orders feed (last 10, auto-refreshing)
- **Acceptance:** stats refresh every 30 seconds, map updates every 10 seconds

---

## Epic 3: Washer Management

### Story 3.1 — Approval Queue
**As an** admin, **I want to** review pending washer applications **so that** only vetted washers join Car-bro.
- List of PENDING_APPROVAL workers: name, phone, submitted date, ID photo
- Inline ID photo viewer
- Actions: **Approve** / **Reject** (with optional rejection note)
- Worker notified via push on decision
- **Acceptance:** approved worker status → ACTIVE, rejected → REJECTED with note

### Story 3.2 — Worker List & Search
**As an** admin, **I want to** view and search all workers **so that** I can manage the workforce.
- Table: name, phone, status, rating, jobs completed, strikes, joined date
- Filters: status (ACTIVE / SUSPENDED / PENDING / REJECTED), rating range, has strikes
- Search by name or phone
- **Acceptance:** filters combinable, results update immediately

### Story 3.3 — Worker Detail Page
**As an** admin, **I want to** see a full worker profile **so that** I can make informed management decisions.
- Personal info: name, phone, ID photo, joined date
- Stats: total jobs, rating average, strike count, equipment assigned
- Order history (last 20)
- Reviews received (last 10)
- Disputes involving this worker
- Actions: Suspend / Reactivate / Clear Strikes / Add Note
- **Acceptance:** all actions reflected immediately in worker's app experience

### Story 3.4 — Equipment Tracking
**As an** admin, **I want to** note which equipment is assigned to each worker **so that** inventory is tracked.
- Equipment field on worker profile: free-text list of assigned items
- Admin editable
- **Acceptance:** equipment notes saved and visible on worker detail

---

## Epic 4: Order Management

### Story 4.1 — Order List
**As an** admin, **I want to** view all orders with filtering **so that** I can investigate specific orders.
- Table: order ID, client name, worker name, service, status, amount, assignment mode, date
- Filters: status, date range, assignment mode, worker, client
- **Acceptance:** filters combinable, export to CSV available

### Story 4.2 — Order Detail
**As an** admin, **I want to** see full order details **so that** I can understand what happened.
- Full status timeline with timestamps
- Client and worker info (linked to their profiles)
- Service + add-ons + pricing breakdown
- Payment status and gateway reference
- Review (if submitted)
- Dispute (if filed, with link)
- Map showing client location and worker route
- **Acceptance:** all fields populated, timeline accurate

### Story 4.3 — Manual Order Override
**As an** admin, **I want to** manually intervene on orders **so that** I can resolve edge cases.
- Reassign order to a different worker (if ASSIGNED/EN_ROUTE)
- Force cancel order with reason
- Issue manual refund
- **Acceptance:** override actions logged with admin ID and timestamp

---

## Epic 5: Dispute Management

### Story 5.1 — Dispute Queue
**As an** admin, **I want to** see all open disputes in a queue **so that** I can resolve them promptly.
- List: dispute ID, client name, worker name, reason, date opened, status
- Filter by status (OPEN / ESCALATED / RESOLVED)
- Sort by date opened (oldest first by default)
- **Acceptance:** OPEN disputes shown first, ESCALATED highlighted

### Story 5.2 — Dispute Detail & Resolution
**As an** admin, **I want to** review dispute evidence and resolve the dispute **so that** a fair decision is reached.
- Evidence viewer: inline image gallery, video player
- Order details, client profile, worker profile (with strike history)
- Both parties' reviews of each other
- Resolution actions:
  - **Resolve: Client Favor** — triggers refund, adds strike to worker
  - **Resolve: Worker Favor** — closes dispute, no financial action
  - **Escalate** — marks for further review, adds note
- Admin note field (required on resolution)
- **Acceptance:** resolution recorded with timestamp and admin ID, both parties notified

---

## Epic 6: Client Management

### Story 6.1 — Client List
**As an** admin, **I want to** view all clients **so that** I can monitor for problematic users.
- Table: name, phone, orders count, rating average, disputes filed, joined date, status
- Filters: status, has open disputes, low rating (< 3)
- **Acceptance:** filters work correctly, search by name/phone available

### Story 6.2 — Client Detail
**As an** admin, **I want to** see a full client profile **so that** I can make informed decisions.
- Personal info, order history (last 20), disputes filed, reviews received
- Actions: Suspend / Reactivate / Add Note
- **Acceptance:** suspension prevents client from placing new orders

---

## Epic 7: Service & Pricing Management

### Story 7.1 — Service List
**As an** admin, **I want to** see all services **so that** I have an overview of the catalog.
- Table: name, type, price (AMD), duration, active status
- Toggle active/inactive inline
- **Acceptance:** inactive toggle takes effect immediately for new orders

### Story 7.2 — Create & Edit Service
**As an** admin, **I want to** create and edit services **so that** the catalog stays current.
- Form: name, description, type (FIXED / TIER / ADDON), price (AMD), duration (min), display order
- Edit existing service (all fields editable)
- Delete service (soft delete — sets inactive)
- **Acceptance:** new services appear in client app immediately, edited prices apply to new orders only

---

## Epic 8: Payout Management

### Story 8.1 — Payout Overview
**As an** admin, **I want to** see worker earnings and payout status **so that** I can process payments.
- Table: worker name, period, orders count, total earned, payout amount, status (PENDING / PROCESSED)
- Filter by period and status
- **Acceptance:** figures match order totals × payout percentage

### Story 8.2 — Mark Payouts as Processed
**As an** admin, **I want to** mark payouts as processed **so that** the record is accurate after manual transfer.
- Select one or multiple workers → "Mark as Processed"
- Confirmation dialog
- **Acceptance:** status updated, workers notified via push that payout was processed

---

## Epic 9: Promo Codes

### Story 9.1 — Create Promo Code
**As an** admin, **I want to** create promo codes **so that** I can run promotions.
- Fields: code (auto-generate or manual), discount type (PERCENT / FIXED AMD), value, max uses, expiry date
- **Acceptance:** code active immediately, valid at client checkout

### Story 9.2 — Promo Code List & Stats
**As an** admin, **I want to** monitor promo code usage **so that** I understand promotion performance.
- Table: code, type, value, used/max, expiry, status (ACTIVE / EXPIRED / EXHAUSTED)
- Deactivate code manually
- **Acceptance:** usage count updates in real time

---

## Epic 10: System Configuration

### Story 10.1 — Config Editor
**As an** admin, **I want to** edit system configuration values **so that** I can tune operations without a deployment.
- Table of all config keys with current values and descriptions:
  | Key | Description | Default |
  |-----|-------------|---------|
  | `auto_offline_threshold` | Missed requests before auto-offline | 2 |
  | `broadcast_radius_km` | Default broadcast search radius | 5 |
  | `dispute_window_hours` | Hours after completion to file dispute | 48 |
  | `payout_percentage` | Worker payout % of order total | 80 |
  | `review_window_hours` | Hours after completion to submit review | 24 |
  | `strike_threshold` | Strikes before auto-suspension | 3 |
- Inline edit with save confirmation
- **Acceptance:** updated value takes effect on next use, change logged with admin ID

---

## Epic 11: Analytics

### Story 11.1 — Revenue Analytics
**As an** admin, **I want to** see revenue trends **so that** I can track business growth.
- Line chart: revenue over time (toggle: daily / weekly / monthly)
- Total revenue for selected period
- **Acceptance:** data accurate, period toggle updates chart

### Story 11.2 — Order Analytics
**As an** admin, **I want to** see order breakdowns **so that** I understand usage patterns.
- Bar chart: orders by status (completed / cancelled / disputed)
- Pie chart: orders by assignment mode (AUTO / BROADCAST / PICK)
- **Acceptance:** charts reflect real order data

### Story 11.3 — Worker Performance
**As an** admin, **I want to** see top-performing workers **so that** I can recognize and reward them.
- Top 10 workers table: name, completed jobs, rating, earnings
- Sortable by each column
- **Acceptance:** accurate, sortable

### Story 11.4 — Dispute Analytics
**As an** admin, **I want to** monitor dispute rates **so that** I can identify problematic patterns.
- Total disputes, resolution breakdown (client favor / worker favor / escalated / open)
- Dispute rate % (disputes / completed orders)
- Workers with most disputes (top 5)
- **Acceptance:** figures match dispute collection data

---

## Epic 12: Chat & Support

### Story 12.1 — Support Chat with Clients
**As an** admin, **I want to** respond to client support messages **so that** clients get help.
- Sidebar item: **Support** with unread badge (total unread across all client conversations)
- Conversation list: client name, last message preview, time, unread count
- Click conversation → full chat view
- Admin name NOT shown to client — client always sees "Car-bro Support"
- Any admin can respond to any conversation
- Real-time via WebSocket
- **Acceptance:** messages delivered in real time, admin identity hidden from client, unread counts accurate

### Story 12.2 — Chat with Workers
**As an** admin, **I want to** message workers directly **so that** I can communicate operational matters.
- Accessible from Worker detail page → "Message Worker" button
- Sidebar item: **Worker Chats** with unread badge
- Conversation list: worker name, last message, time, unread count
- Admin name shown to workers (workers see who they're talking to)
- Real-time via WebSocket
- **Acceptance:** messages delivered in real time, admin name shown correctly

### Story 12.3 — Order Completion Evidence Viewer
**As an** admin, **I want to** view work evidence uploaded by workers **so that** I can verify job quality.
- Evidence gallery shown on Order Detail page (photos + video playback inline)
- Also surfaced alongside dispute evidence when a dispute is open
- **Acceptance:** all uploaded files accessible, displayed in chronological order

---

## Navigation Structure
```
Sidebar Navigation:
  Dashboard
  Washers
    ├── Approval Queue (badge: pending count)
    ├── All Washers
  Orders
  Disputes (badge: open count)
  Clients
  Support (badge: unread client messages)
  Worker Chats (badge: unread worker messages)
  Services
  Payouts
  Promo Codes
  Analytics
  System Config
```
