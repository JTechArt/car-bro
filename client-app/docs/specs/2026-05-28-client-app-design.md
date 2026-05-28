# Car-Bro Client App — Design Spec
**Date:** 2026-05-28
**Stack:** Flutter (iOS + Android)
**Users:** End customers requesting car washes in Yerevan

---

## Overview
The client app allows users to request a mobile car wash at their current location. It supports three washer assignment modes, live order tracking, in-app payment, reviews, and dispute filing.

---

## Epic 1: Onboarding & Authentication

### Story 1.1 — Phone Number Registration
**As a** new user, **I want to** register with my phone number **so that** I have a verified account.
- Enter phone number → receive SMS OTP → verify → account created
- Name entry after verification
- **Acceptance:** OTP expires in 5 minutes, account created on successful verify

### Story 1.2 — Login with OTP
**As a** returning user, **I want to** log in with my phone number and OTP **so that** I access my account securely.
- Same OTP flow as registration — no password required
- JWT stored in Flutter Secure Storage
- **Acceptance:** successful login lands user on Home screen

### Story 1.3 — Onboarding Walkthrough
**As a** first-time user, **I want to** see a brief intro to Car-bro **so that** I understand how the service works.
- 3-screen swipeable walkthrough: "Request anywhere", "We come to you", "Quick dry wash"
- Skip option on each screen
- Only shown on first launch
- **Acceptance:** walkthrough not shown on subsequent launches

---

## Epic 2: Home & Location

### Story 2.1 — Home Map Screen
**As a** user, **I want to** see a map with my current location **so that** I can confirm where the wash will happen.
- Full-screen map (Google Maps or Mapbox)
- GPS pin at current location
- "Request a Wash" CTA button
- Nearby online washer count shown as a badge
- **Acceptance:** map loads with accurate GPS location, CTA enabled when location available

### Story 2.2 — Location Confirmation & Manual Pin
**As a** user, **I want to** adjust my wash location on the map **so that** I can pin an exact spot.
- Drag pin to adjust location
- Search bar to look up an address
- "Use current location" button to reset to GPS
- Saved addresses accessible as shortcuts
- **Acceptance:** selected coordinates passed to order creation

---

## Epic 3: Service Selection

### Story 3.1 — Browse Services
**As a** user, **I want to** browse available wash services **so that** I can choose what I need.
- List view: Fixed services, Tier options, Add-ons
- Each item: name, description, price (AMD), estimated duration
- **Acceptance:** only active services shown, grouped by type

### Story 3.2 — Build Order Summary
**As a** user, **I want to** select a base service and optional add-ons **so that** I know my total before requesting.
- Select one base service (FIXED or TIER)
- Toggle add-ons independently
- Live price total updates as selections change
- Apply promo code field
- **Acceptance:** total calculated correctly, promo code validated against API before proceeding

---

## Epic 4: Washer Assignment

### Story 4.1 — Assignment Mode Selection
**As a** user, **I want to** choose how a washer is assigned **so that** I control speed vs. choice.
- Three options presented with short descriptions:
  - **Quick (Auto-assign):** fastest, system picks nearest
  - **Broadcast:** see all nearby washers on map, first to accept
  - **Pick:** browse washers by rating and ETA, choose yourself
- **Acceptance:** selected mode passed to order creation API

### Story 4.2 — Auto-Assign Waiting Screen
**As a** user, **I want to** see a live status while the system finds me a washer **so that** I know something is happening.
- Animated "Finding your washer..." screen
- Shows estimated wait time
- Cancel option available
- If no washer found after 2 attempts → prompt to switch to Broadcast or Pick
- **Acceptance:** transitions to Order Tracking on acceptance, offers fallback on failure

### Story 4.3 — Broadcast Map View
**As a** user, **I want to** see all nearby washers on a map **so that** I can watch who accepts first.
- Live map showing online washers as pins
- Default radius shown as a circle overlay
- Radius slider to expand coverage area
- Washer pins show rating badge
- First to accept → transition to Order Tracking
- **Acceptance:** map updates in real-time via WebSocket, radius slider adjusts query

### Story 4.4 — Client Pick View
**As a** user, **I want to** see a list of nearby washers with ratings and ETA **so that** I can choose the best one.
- Scrollable list: washer avatar, name, rating (stars + count), distance, ETA
- Tap a washer → see their profile (rating breakdown, total jobs, reviews)
- "Request this washer" button
- If washer declines → list shown again with that washer removed
- **Acceptance:** list sorted by distance, real-time availability reflected

---

## Epic 5: Order Tracking

### Story 5.1 — Live Order Tracking Map
**As a** user, **I want to** track my washer on a map in real time **so that** I know when they'll arrive.
- Map showing washer's moving location pin
- Client location pin (wash destination)
- ETA countdown
- Order status bar at bottom: ASSIGNED → EN_ROUTE → IN_PROGRESS → COMPLETED
- Washer's phone number shown in header — tap to call directly
- Chat button in header to open order chat
- **Acceptance:** washer pin updates every 5–10 seconds via WebSocket

### Story 5.2 — Order Status Updates
**As a** user, **I want to** receive status notifications during my order **so that** I'm always informed.
- Push notification + in-app update on each status transition
- IN_PROGRESS: "Your wash has started"
- COMPLETED: "Your car is clean! Tap to review"
- **Acceptance:** notifications delivered promptly, in-app status bar reflects latest state

### Story 5.3 — Cancel Order
**As a** user, **I want to** cancel my order before it starts **so that** I'm not charged if plans change.
- Cancel button available until `IN_PROGRESS`
- Confirmation dialog with refund policy info
- Reason selection required
- **Acceptance:** cancellation confirmed, refund initiated per policy, washer notified

---

## Epic 6: Payment

### Story 6.1 — Add Payment Method
**As a** user, **I want to** add TelCell, IDram, or Apple Pay **so that** I can pay in-app.
- Payment method selection screen at first checkout
- Supported: TelCell, IDram, Apple Pay
- Saved for future orders
- **Acceptance:** at least one method required to place order

### Story 6.2 — Checkout & Order Confirmation
**As a** user, **I want to** review my order and confirm payment **so that** I know exactly what I'll be charged.
- Summary: service, add-ons, promo discount (if any), total (AMD)
- Selected payment method shown with option to change
- "Confirm & Request" button
- **Acceptance:** payment authorized on confirm, order created in PENDING state

### Story 6.3 — Payment Receipt
**As a** user, **I want to** see a payment receipt after order completion **so that** I have a record.
- Receipt screen: order details, amount charged, date, washer name
- Accessible from order history
- **Acceptance:** receipt available immediately after COMPLETED status

---

## Epic 7: Reviews & Disputes

### Story 7.1 — Rate Your Washer
**As a** user, **I want to** rate my washer after a completed wash **so that** quality is maintained.
- Post-completion prompt: 1–5 stars + optional comment
- Dismissible (can rate later from order history within 24h window)
- **Acceptance:** rating submitted, washer's average updated, prompt not shown after window closes

### Story 7.2 — Open a Dispute
**As a** user, **I want to** report an issue with my wash (e.g., scratches) with evidence **so that** it's investigated.
- Available within 48h of completion
- Required: at least 1 photo or video (uploaded to S3 via pre-signed URL)
- Required: reason selection (Scratch/Damage, Incomplete Job, No-show, Other)
- Optional: written description
- **Acceptance:** dispute submitted, order marked DISPUTED, user receives confirmation

### Story 7.3 — Dispute Status Tracking
**As a** user, **I want to** see the status of my open dispute **so that** I know when it's resolved.
- Dispute card in order detail: status (OPEN / RESOLVED / ESCALATED)
- Push notification on resolution with outcome
- **Acceptance:** status updates reflected in app, resolution outcome shown clearly

---

## Epic 8: Chat & Support

### Story 8.1 — Order Chat with Washer
**As a** client, **I want to** chat with my washer during an active order **so that** we can coordinate if needed.
- Chat accessible from the Order Tracking screen (button in header)
- Real-time messages via WebSocket
- Washer's name shown as sender, client's name shown to washer
- Chat automatically becomes read-only when order is COMPLETED or CANCELLED
- Unread message badge on chat button
- **Acceptance:** messages appear in real time, chat locked after order closes, history viewable from order detail

### Story 8.2 — Contact Car-bro Support
**As a** client, **I want to** message Car-bro support **so that** I can get help with any issue.
- Accessible from Profile → "Contact Support"
- Sender always shown as **"Car-bro Support"** (admin identity hidden)
- Persistent conversation (not order-scoped)
- Unread badge on Profile tab when support replies
- **Acceptance:** messages delivered in real time, client never sees admin name

---

## Epic 9: Order History & Profile

### Story 9.1 — Order History
**As a** user, **I want to** see all my past orders **so that** I can track my wash history.
- List: date, service, washer name, price, status
- Tap order → full detail with timeline, receipt, review, dispute (if any), chat history
- **Acceptance:** orders sorted by date desc, paginated

### Story 9.2 — Profile Management
**As a** user, **I want to** manage my name, saved addresses, and payment methods **so that** my account stays up to date.
- Edit name
- Add/remove saved addresses (label + map pin)
- Manage payment methods
- Contact Support link
- **Acceptance:** all changes persisted, reflected immediately in checkout flow

### Story 9.3 — Notifications Screen
**As a** user, **I want to** view all my past notifications **so that** I don't miss important updates.
- List of notifications, unread highlighted
- Mark all as read
- Tap notification → navigate to related order/dispute/chat
- **Acceptance:** unread badge on tab icon, clears on read

---

## Navigation Structure
```
Bottom Tab Bar:
  Home (Map)
  Orders (History)
  Notifications
  Profile

Flows (modal/stack):
  Home → Service Selection → Assignment Mode → [Auto/Broadcast/Pick] → Order Tracking → Chat / Review / Dispute
  Orders → Order Detail → Dispute Filing / Chat History
  Profile → Edit Profile / Addresses / Payment Methods / Support Chat
```
