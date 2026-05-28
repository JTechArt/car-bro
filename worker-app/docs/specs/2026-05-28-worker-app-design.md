# Car-Bro Worker App — Design Spec
**Date:** 2026-05-28
**Stack:** Flutter (iOS + Android)
**Users:** Car-bro washers operating on mopeds in Yerevan

---

## Overview
The worker app allows Car-bro washers to go online, receive wash requests, navigate to clients, manage their availability, and track their earnings. Workers are pre-approved by admin before they can use the app.

---

## Epic 1: Onboarding & Registration

### Story 1.1 — Worker Registration Form
**As a** prospective washer, **I want to** submit my registration details **so that** admin can review and approve me.
- Fields: full name, phone number, ID photo upload
- ID photo uploaded directly to S3 via pre-signed URL
- Submission sets status to `PENDING_APPROVAL`
- **Acceptance:** form submitted successfully, pending screen shown immediately after

### Story 1.2 — Pending Approval Screen
**As a** registered worker, **I want to** see a clear waiting screen **so that** I know my application is under review.
- Friendly message: "Your application is being reviewed. We'll notify you once approved."
- Push notification sent when admin approves or rejects
- **Acceptance:** worker cannot access any other screen until approved or rejected

### Story 1.3 — Rejection Handling
**As a** rejected applicant, **I want to** see the reason for rejection **so that** I understand what went wrong.
- Rejection screen shows admin note (if provided)
- Option to re-submit (triggers new application)
- **Acceptance:** rejection reason displayed, re-submission resets status to PENDING_APPROVAL

### Story 1.4 — Approved Worker Login
**As an** approved worker, **I want to** log in with my phone + OTP **so that** I access the worker app.
- OTP flow same as client app
- On login: lands on Home screen
- **Acceptance:** only ACTIVE workers can log in; PENDING/SUSPENDED shown appropriate screen

---

## Epic 2: Home & Availability

### Story 2.1 — Home Dashboard
**As a** worker, **I want to** see my current status and today's summary **so that** I know how my day is going.
- Online/Offline toggle (large, prominent)
- Today's stats: jobs completed, earnings (AMD)
- Rating summary: current average + star display
- Active order card (if order in progress)
- **Acceptance:** stats update in real time after each completed order

### Story 2.2 — Go Online / Offline
**As a** worker, **I want to** toggle my availability **so that** I control when I receive requests.
- Toggle switch with confirmation dialog ("Are you ready to go online?")
- Going online starts background location sharing
- Going offline stops location sharing and hides from client queries
- Cannot go online if status is `SUSPENDED` or `AUTO_OFFLINED`
- **Acceptance:** status change reflected in backend within 3 seconds, location updates begin

### Story 2.3 — Auto-Offlined Screen
**As a** worker who has been auto-offlined, **I want to** see a clear explanation and easy reactivation **so that** I can get back to work.
- Full-screen overlay: "You were marked offline due to missed requests"
- Number of missed requests shown
- "I'm Back & Ready" button — resets count, sets status to ONLINE
- **Acceptance:** worker cannot receive requests until reactivation confirmed

---

## Epic 3: Receiving & Handling Requests

### Story 3.1 — Incoming Request Alert
**As an** online worker, **I want to** see a full-screen alert when a new request comes in **so that** I can decide quickly.
- Full-screen takeover with:
  - Client's location on mini-map
  - Service requested + add-ons
  - Order value (AMD)
  - Client rating (stars + count)
  - Distance from worker to client
  - Estimated travel time
  - 60-second countdown timer
- Two actions: **Accept** / **Decline**
- Sound + vibration alert
- **Acceptance:** alert appears within 5 seconds of dispatch, timer visible and accurate

### Story 3.2 — Accept Order
**As a** worker, **I want to** accept a request **so that** the client is notified and I navigate to them.
- Tap "Accept" → order assigned, transition to Active Order screen
- Client notified immediately
- **Acceptance:** order status → ASSIGNED, navigation screen opens

### Story 3.3 — Decline Order
**As a** worker, **I want to** decline a request **so that** I'm not assigned to an order I can't fulfill.
- Tap "Decline" → request dismissed, `missedRequestCount` does NOT increment (declining is intentional)
- `missedRequestCount` only increments on timeout (no response within 60s)
- Warning shown if approaching auto-offline threshold (e.g., "1 more missed request and you'll go offline")
- **Acceptance:** decline processed, warning shown at threshold - 1

### Story 3.4 — Broadcast Request View
**As an** online worker, **I want to** see broadcast requests on my map **so that** I can choose to accept nearby jobs.
- Broadcast orders appear as pulsing pins on the home map
- Tap pin → see request details (same as incoming alert, without timer pressure)
- "Accept Job" button
- **Acceptance:** broadcast orders appear in real time via WebSocket, disappear once taken

---

## Epic 4: Active Order Execution

### Story 4.1 — Navigation to Client
**As a** worker, **I want to** navigate to the client's location **so that** I arrive at the right place.
- Active Order screen with:
  - Client address + map
  - Client's phone number shown — tap to call directly
  - "Open in Maps" button (Google Maps / Apple Maps / Yandex Maps)
  - Order details summary
  - Chat button to open order chat with client
  - "I've Arrived" / "Mark En-Route" button
- Status bar: ASSIGNED → EN_ROUTE → IN_PROGRESS → COMPLETED
- **Acceptance:** "Mark En-Route" updates order status, client notified

### Story 4.2 — Upload Completion Evidence
**As a** worker, **I want to** upload photos/videos of the completed wash **so that** the work is documented.
- Required before "Complete Wash" button is enabled
- Minimum 1 photo or video
- Upload directly to S3 via pre-signed URL
- Preview of uploaded files shown inline
- **Acceptance:** "Complete Wash" button disabled until at least 1 file uploaded, files linked to order

### Story 4.3 — Start & Complete Wash
**As a** worker, **I want to** mark when I start and finish the wash **so that** the order status is accurate.
- "Start Wash" button → status → IN_PROGRESS, client notified
- Confirmation dialog to prevent accidental taps
- "Complete Wash" button → status → COMPLETED, payment captured (only enabled after evidence uploaded)
- Second confirmation: "Are you sure the wash is complete?"
- **Acceptance:** each status change fires WebSocket update to client, payment captured on COMPLETED

### Story 4.3 — Cancel Active Order
**As a** worker, **I want to** cancel an order I cannot fulfill **so that** the client can find another washer.
- Cancel option available until IN_PROGRESS
- Required: reason selection
- Confirmation dialog
- **Acceptance:** order cancelled, client notified, refund policy applied

---

## Epic 5: Reviews

### Story 5.1 — Rate the Client
**As a** worker, **I want to** rate the client after completing an order **so that** other workers know what to expect.
- Post-completion prompt: 1–5 stars + optional comment
- Dismissible, can rate from order history within 24h window
- **Acceptance:** rating submitted, client's average updated, prompt not shown after window

---

## Epic 6: Chat

### Story 6.1 — Order Chat with Client
**As a** worker, **I want to** chat with the client during an active order **so that** I can coordinate (e.g., can't find the client's car).
- Chat button on Active Order screen
- Real-time messages via WebSocket
- Client's phone number shown in chat header as alternative contact
- Chat becomes read-only when order is COMPLETED or CANCELLED
- Unread message badge on chat button
- **Acceptance:** messages in real time, chat locked after order closes

### Story 6.2 — Chat with Admin
**As a** worker, **I want to** message Car-bro admin directly **so that** I can ask questions or report issues.
- Accessible from Profile → "Contact Admin"
- Persistent conversation (not order-scoped)
- Admin name shown as sender (workers know who they're talking to)
- Unread badge on Profile tab when admin replies
- **Acceptance:** messages delivered in real time, conversation history persists

---

## Epic 7: Earnings

### Story 6.1 — Earnings Dashboard
**As a** worker, **I want to** see my total earnings and payout status **so that** I know what I've made.
- Today / This Week / This Month toggle
- Total earned (AMD)
- Payout status per period (PENDING / PROCESSED)
- **Acceptance:** figures update after each completed order

### Story 6.2 — Per-Order Breakdown
**As a** worker, **I want to** see earnings per order **so that** I understand my income sources.
- List of completed orders with: date, service, client (first name only), order total, my payout amount
- **Acceptance:** payout amount = order total × payout percentage from config

---

## Epic 7: Order History & Profile

### Story 7.1 — Order History
**As a** worker, **I want to** see all my past jobs **so that** I can track my performance.
- List: date, service, client first name, earnings, status
- Tap → order detail with timeline
- **Acceptance:** sorted by date desc, paginated

### Story 7.2 — Profile Screen
**As a** worker, **I want to** see my profile, rating, and performance stats **so that** I understand my standing.
- Name, phone, profile photo
- Rating: stars + average + total reviews
- Strike count (with explanation if > 0)
- Total jobs completed
- Member since date
- **Acceptance:** all figures accurate and up to date

---

## Navigation Structure
```
Bottom Tab Bar:
  Home (Dashboard + Toggle)
  Orders (History)
  Earnings
  Profile

Flows (modal/stack):
  Incoming Request → [Accept → Active Order] / [Decline → Home]
  Active Order → Navigation → Chat → Upload Evidence → Complete → Review
  Home → Auto-Offlined Screen → Reactivation → Home
  Profile → Contact Admin (Chat)
```
