# FirstClub Membership Program

A backend service for a tiered, subscription-based membership program built with **Java 21 + Spring Boot 3.3** and an in-memory **H2** database. No external setup needed — it runs with a single command.

---

## Getting Started

**Prerequisites:** JDK 17+ and Maven 3.9+

```bash
# Run the server (starts on port 8099)
mvn spring-boot:run
```

On startup, the app seeds demo data: 3 plans, 3 tiers with benefits, and 4 sample users (Alice, Bob, Carol, Dave) with order history — so every endpoint returns real data right away.

```bash
# Run tests
mvn test

# Build a jar
mvn clean package
java -jar target/membership-program-1.0.0.jar
```

H2 console: `http://localhost:8099/h2-console`
JDBC URL: `jdbc:h2:mem:membershipdb` | User: `sa` | Password: *(empty)*

---

## What's Built

### 1. Membership Plans
Three plan durations available to subscribe to:

| Plan | Price | Duration |
|------|-------|----------|
| Monthly | ₹199 | 30 days |
| Quarterly | ₹499 | 90 days |
| Yearly | ₹1499 | 365 days |

```bash
curl localhost:8099/api/v1/plans
```

---

### 2. Membership Tiers
Three tiers with configurable requirements and benefits:

| Tier | Min Orders/Month | Min Spend/Month | Benefits |
|------|-----------------|-----------------|----------|
| Silver | 0 | ₹0 | 5% extra discount |
| Gold | 3 | ₹5,000 | Free delivery + 10% discount + early sale access |
| Platinum | 6 | ₹15,000 | All Gold benefits + exclusive deals + priority support |

```bash
# List all tiers
curl localhost:8099/api/v1/tiers

# Get a specific tier
curl localhost:8099/api/v1/tiers/GOLD
```

---

### 3. User Management
Create and fetch users.

```bash
# Create a user
curl -X POST localhost:8099/api/v1/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Jane Doe","email":"jane@example.com"}'

# List all users
curl localhost:8099/api/v1/users

# Get a specific user
curl localhost:8099/api/v1/users/1
```

---

### 4. Orders
Record orders for a user. Orders feed into the tier qualification engine.

```bash
# Record an order
curl -X POST localhost:8099/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"userId":1,"amount":2000.0,"itemCount":3}'

# View a user's order history
curl localhost:8099/api/v1/users/1/orders
```

---

### 5. Subscriptions
Subscribe a user to a plan. The system automatically assigns the highest tier they qualify for — or you can specify one explicitly.

```bash
# Subscribe (auto tier assignment)
curl -X POST localhost:8099/api/v1/subscriptions \
  -H 'Content-Type: application/json' \
  -d '{"userId":3,"planType":"YEARLY","autoRenew":true}'

# Subscribe with a specific tier
curl -X POST localhost:8099/api/v1/subscriptions \
  -H 'Content-Type: application/json' \
  -d '{"userId":1,"planType":"MONTHLY","tier":"SILVER","autoRenew":false}'

# View a subscription
curl localhost:8099/api/v1/subscriptions/1
```

> Trying to subscribe when an active subscription already exists returns a 409 conflict.

---

### 6. Upgrade / Downgrade / Cancel
Manage tier changes and cancellations on an existing subscription.

```bash
# Upgrade tier (user must qualify — returns 409 if they don't)
curl -X POST localhost:8099/api/v1/subscriptions/1/upgrade \
  -H 'Content-Type: application/json' \
  -d '{"targetTier":"GOLD"}'

# Downgrade tier (always allowed)
curl -X POST localhost:8099/api/v1/subscriptions/1/downgrade \
  -H 'Content-Type: application/json' \
  -d '{"targetTier":"SILVER"}'

# Cancel (access continues until the end date)
curl -X POST localhost:8099/api/v1/subscriptions/1/cancel
```

---

### 7. Membership Status
Check if a user has an active membership and when it expires.

```bash
curl localhost:8099/api/v1/users/3/membership
```

**Response includes:** plan, tier, status, expiry date, days remaining, and current benefits.

---

### 8. Tier Evaluation
See which tier a user qualifies for based on their recent activity, with a breakdown per tier.

```bash
curl localhost:8099/api/v1/users/3/tier-evaluation
```

**Response includes:** orders in window, total spend, eligible tier, and exactly which requirements passed or failed for each tier.

---

### 9. Tier Refresh
Apply the criteria-driven tier to a user's active subscription (moves them to the tier they currently earn).

```bash
curl -X POST localhost:8099/api/v1/users/3/tier-refresh
```

---

### 10. Benefits
Check active perks for a user, or preview what those perks do to a specific order.

```bash
# See active benefits
curl localhost:8099/api/v1/users/3/benefits

# Preview benefits on a cart (e.g. ₹1,000 order with ₹50 delivery fee)
curl -X POST localhost:8099/api/v1/users/3/benefits/preview \
  -H 'Content-Type: application/json' \
  -d '{"orderAmount":1000,"deliveryFee":50}'
```

**Preview response includes:** discount applied, free delivery flag, final payable amount, and a list of benefits that were applied.

---

### 11. Admin: Configure Tiers at Runtime
Tier thresholds and benefits live in the database. You can update them without redeploying.

```bash
# Add or replace a benefit on a tier
curl -X POST localhost:8099/api/v1/tiers/SILVER/benefits \
  -H 'Content-Type: application/json' \
  -d '{"type":"EARLY_ACCESS_TO_SALES","description":"Early access to sales"}'

# Change qualification thresholds
curl -X PUT localhost:8099/api/v1/tiers/GOLD/requirements \
  -H 'Content-Type: application/json' \
  -d '{"minMonthlyOrders":2,"minMonthlySpend":3000}'
```

---

## Full Walkthrough (end to end)

```bash
# 1. Create a user
curl -X POST localhost:8099/api/v1/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Test User","email":"test@example.com"}'
# -> returns user with id (e.g. 5)

# 2. Record some orders
curl -X POST localhost:8099/api/v1/orders \
  -H 'Content-Type: application/json' \
  -d '{"userId":5,"amount":6000.0,"itemCount":4}'

# 3. Check what tier they qualify for
curl localhost:8099/api/v1/users/5/tier-evaluation

# 4. Subscribe to a plan (auto tier assignment)
curl -X POST localhost:8099/api/v1/subscriptions \
  -H 'Content-Type: application/json' \
  -d '{"userId":5,"planType":"MONTHLY","autoRenew":true}'

# 5. Check membership status
curl localhost:8099/api/v1/users/5/membership

# 6. Preview benefits on a cart
curl -X POST localhost:8099/api/v1/users/5/benefits/preview \
  -H 'Content-Type: application/json' \
  -d '{"orderAmount":1000,"deliveryFee":50}'
```

---

## All Endpoints

| Method | Path | What it does |
|--------|------|--------------|
| `GET` | `/api/v1/plans` | List membership plans |
| `GET` | `/api/v1/tiers` | List all tiers with benefits |
| `GET` | `/api/v1/tiers/{level}` | Get a single tier (SILVER/GOLD/PLATINUM) |
| `POST` | `/api/v1/tiers/{level}/benefits` | Add/replace a benefit on a tier |
| `PUT` | `/api/v1/tiers/{level}/requirements` | Update tier qualification thresholds |
| `POST` | `/api/v1/users` | Create a user |
| `GET` | `/api/v1/users` | List all users |
| `GET` | `/api/v1/users/{id}` | Get a user |
| `POST` | `/api/v1/orders` | Record an order |
| `GET` | `/api/v1/users/{userId}/orders` | List a user's orders |
| `POST` | `/api/v1/subscriptions` | Subscribe to a plan |
| `GET` | `/api/v1/subscriptions/{id}` | Get a subscription |
| `POST` | `/api/v1/subscriptions/{id}/upgrade` | Upgrade tier |
| `POST` | `/api/v1/subscriptions/{id}/downgrade` | Downgrade tier |
| `POST` | `/api/v1/subscriptions/{id}/cancel` | Cancel subscription |
| `GET` | `/api/v1/users/{userId}/membership` | Current membership + expiry |
| `GET` | `/api/v1/users/{userId}/tier-evaluation` | Eligible tier + breakdown |
| `POST` | `/api/v1/users/{userId}/tier-refresh` | Apply criteria-driven tier |
| `GET` | `/api/v1/users/{userId}/benefits` | Active perks |
| `POST` | `/api/v1/users/{userId}/benefits/preview` | Preview perks on a cart |

See [`api.http`](./api.http) for ready-to-run requests compatible with IntelliJ and VS Code REST clients.