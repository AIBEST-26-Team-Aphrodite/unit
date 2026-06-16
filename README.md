# unit

Monolithic Go API backend with PostgreSQL and Redis, designed to connect with a Compose Multiplatform frontend.

## Architecture

```
cmd/server/          — application entrypoint
internal/
├── config/          — environment-based configuration
├── database/        — PostgreSQL connection + migration runner
├── redis/           — Redis client connection
├── handler/         — HTTP handlers (health, readiness) + router
└── middleware/      — HTTP middleware (logging, panic recovery)
migrations/          — SQL migration files
```

## Prerequisites

- Go 1.24+
- Docker & Docker Compose

## Quick Start

```bash
# 1. Start PostgreSQL and Redis
make docker-up

# 2. Copy and configure environment variables
cp .env.example .env

# 3. Run the server (migrations run automatically on startup)
make run
```

The server starts on `http://localhost:8080`.

## Endpoints

| Method | Path     | Description                        |
|--------|----------|------------------------------------|
| GET    | /ping    | Lightweight liveness probe         |
| GET    | /health  | Health check (degraded if partial) |
| GET    | /ready   | Readiness probe (all or nothing)   |

## Makefile Targets

| Target      | Description                      |
|-------------|----------------------------------|
| `run`       | Run the server locally           |
| `build`     | Build the binary to `bin/server` |
| `docker-up` | Start PostgreSQL + Redis         |
| `docker-down` | Stop infrastructure            |
| `test`      | Run all tests                    |
| `tidy`      | Tidy Go modules                  |
| `lint`      | Run golangci-lint                |

## Docker Build

```bash
docker build -t unit-api .
docker run -p 8080:8080 --env-file .env unit-api
```
