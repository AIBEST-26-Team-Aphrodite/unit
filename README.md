<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://github.com/user-attachments/assets/ff7839f5-de14-46c9-8e2f-accfbe53edbd">
  <img alt="Unit — Every event. Every moment. Together." src="https://github.com/user-attachments/assets/ff7839f5-de14-46c9-8e2f-accfbe53edbd">
</picture>

<h1 align="center">Unit</h1>

<p align="center">
  <strong>Every event. Every moment. Together.</strong>
  <br>
  The student events platform that keeps your whole school connected — from sports finals to drama premieres, science fairs to prom night.
  <br><br>
  <a href="https://github.com/AIBEST-26-Team-Aphrodite/unit/blob/main/docs/SPEC.md"><strong>Read the spec »</strong></a>
  <br><br>
  <img src="https://img.shields.io/badge/Rust-000000?logo=rust&logoColor=white" alt="Rust">
  <img src="https://img.shields.io/badge/Vue-4FC08D?logo=vue.js&logoColor=white" alt="Vue">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/Kafka-231F20?logo=apachekafka&logoColor=white" alt="Kafka">
  <img src="https://img.shields.io/badge/GPLv3-blue" alt="License: GPL v3">
</p>

---

## ✨ What is Unit?

Unit is a full-stack, event-driven student events platform. Students can discover events, register for them, and receive real-time notifications — all through a web app or a native Android client. Organizers create and manage events with waitlist support, cancellations, and attendee oversight.

The platform is built as a set of polyglot microservices orchestrated by a lightweight API gateway:

| Layer | Tech | What it does |
|---|---|---|
| **Gateway** | Servo | Reverse proxy, JWT verification, rate limiting, caching |
| **Backend** | Rust (Axum) | Auth, CRUD, real-time notifications over Kafka + WebSocket |
| **Web** | Vue 3 / Nuxt 4 | Browser-based event browsing |
| **Mobile** | Kotlin / Compose MP | Native Android client "Aphrodite" |
| **Messaging** | Kafka (KRaft) | Async event bus and log aggregation |
| **Cache** | Dragonfly (Redis) | Offline notification queue, gateway cache |
| **DB** | PostgreSQL | Users, events, registrations, refresh tokens |
| **Observability** | Vector → Loki → Grafana | Centralized structured logging |

---

## 🚀 Quick Start

### Prerequisites

- [Nix](https://nixos.org/download) with flakes enabled
- Docker & Docker Compose
- (Optional) [direnv](https://direnv.net/)

### Development

```bash
# Enter the reproducible dev environment
nix develop --command $SHELL

# Start infrastructure
docker compose up -d postgres kafka dragonfly

# Run services (each in its own terminal)
cargo run --bin auth
cargo run --bin crud
cargo run --bin notificater

# Start the frontend
cd src/vue && npm run dev
```

### Or run everything with Docker

```bash
docker compose up -d --build
```

---

## 🏗️ Architecture

```mermaid
flowchart LR
    Web["Web App\n(Vue/Nuxt)"]
    Mobile["Mobile App\n(Aphrodite)"]
    Gateway["Servo Gateway\n:21212"]
    Auth["Auth\n:6565"]
    Crud["CRUD\n:15353"]
    Notif["Notificater\n:6464"]
    PG[("PostgreSQL")]
    DF[("Dragonfly")]
    Kafka[("Kafka")]

    Web --> Gateway
    Mobile --> Gateway
    Gateway --> Auth
    Gateway --> Crud
    Gateway --> Notif
    Auth --> PG
    Crud --> PG
    Auth --> Kafka
    Crud --> Kafka
    Notif --> DF
    Notif --> Kafka
```

### Services

| Service | Port | Role |
|---|---|---|
| **Servo Gateway** | `21212` | Authenticates, rate-limits, and routes requests to upstream services. Verifies JWTs and injects claims as `X-Gateway-*` headers. |
| **Auth** | `6565` | Registration, login (Argon2 + RS256 JWT), token refresh, logout. |
| **CRUD** | `15353` | Events CRUD, registration management, user profiles. Publishes notifications to Kafka. |
| **Notificater** | `6464` | Real-time WebSocket delivery. Consumes Kafka notifications and pushes to connected clients; caches offline in Dragonfly. |

### Real-time Notification Flow

```mermaid
flowchart LR
    Crud -->|publish Notification| Kafka
    Kafka -->|background consumer| Notif
    Notif -->|user online?| WS["WebSocket"]
    Notif -->|offline → cache| DF
    WS --> Client
    DF -->|on reconnect → drain| Client
```

---

## 🗄️ Database Schema

Users, events, and registrations are stored in PostgreSQL:

- **`users`** — email, name, password hash, roles (`organizer` | `student`)
- **`events`** — title, description, time range, capacity, status (`DRAFT` | `PUBLISHED` | `CANCELLED`)
- **`registrations`** — user ↔ event join with status (`CONFIRMED` | `WAITLISTED` | `CANCELLED`); partial unique index prevents duplicate active registrations
- **`refresh_tokens`** — persisted refresh tokens for session renewal

Migrations live in [`src/rust/migrations/`](src/rust/migrations/) and run automatically on service startup.

---

## 📱 Components

### Rust Backend (`src/rust/`)

Cargo workspace with three binary services and eight shared library crates:

| Crate | Purpose |
|---|---|
| `unit_init` | Bootstrapping (env, Kafka, Postgres, Redis, logger) |
| `unit_auth` | RSA key generation, JWT sign/verify (RS256), validation |
| `unit_crud` | SQLx data access for events, registrations, users |
| `unit_schemas` | Shared request/response types |
| `unit_middleware` | JWT extraction, structured logging middleware |
| `unit_notifications` | `Notification` enum, `send_notification()` to Kafka |
| `unit_http_error` | Standardized HTTP errors |
| `unit_macros` | `#[exn_error]` proc-macro for error handling |

### Web Frontend (`src/vue/`)

- **Nuxt 4** + **Vue 3** + **TypeScript**
- **Tailwind CSS v4** + **daisyUI v5** with dark "night" theme
- Custom local fonts: 3270 (monospace), Cy Grotesk (display)

### Mobile App — Aphrodite (`src/kotlin/`)

- **Compose Multiplatform** Android client
- **Koin** dependency injection
- **Kotzilla** monitoring
- Foreground `UnitNotificationService` for WebSocket-backed remote messaging
- [Download releases](https://github.com/AIBEST-26-Team-Aphrodite/unit/releases)

---

## 🔐 Security

- **Passwords:** Argon2 hashing, validated length (5–64 chars)
- **JWTs:** RS256-signed with ephemeral RSA-2048 keys, 1-hour lifetime
- **Refresh tokens:** 365-day lifetime, stored hashed in the database
- **Gateway:** All JWT verification happens at the Servo layer; downstream services trust `X-Gateway-*` headers
- **Network:** Services communicate over isolated Docker bridge networks
- **Compile-time:** SQLx offline mode ensures all queries are verified at build time

---

## 📊 Observability

All services emit structured JSON logs to Kafka topics. The **Vector → Loki → Grafana** pipeline aggregates and visualizes them:

```
Service logs → Kafka → Vector (parse + label) → Loki → Grafana
```

Grafana is available at `http://localhost:3000` (admin / admin) in the dev stack.

---

## 📚 API Docs

Each service exposes auto-generated Swagger UI:

| Service | Direct | Via Gateway |
|---|---|---|
| Auth | `http://localhost:6565/swagger` | `http://localhost:21212/auth/swagger` |
| CRUD | `http://localhost:15353/swagger` | `http://localhost:21212/crud/swagger` |
| Notificater | `http://localhost:6464/swagger` | `http://localhost:21212/notificater/swagger` |

---

## 📄 License

This project is licensed under the **GNU General Public License v3.0** — see [LICENSE](LICENSE) for details.

---

<p align="center">
  <a href="https://github.com/AIBEST-26-Team-Aphrodite/unit/releases">
    <img width="200" alt="Get from GitHub" src="https://img.shields.io/badge/Download-APK-7F52FF?style=for-the-badge&logo=android&logoColor=white">
  </a>
</p>