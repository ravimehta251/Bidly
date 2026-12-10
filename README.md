# Bidly — Real-Time Auction Platform

Bidly is a full-stack auction application with JWT authentication, scheduled auction lifecycles,
concurrency-safe bidding, and live bid updates over STOMP/WebSockets. The React client is served as a
production image behind the same Nginx gateway as the Spring Boot API.

## Features

- Register and authenticate users with JWT access tokens.
- Browse auctions and filter by `LIVE`, `SCHEDULED`, or `ENDED` status.
- Start an auction immediately or schedule it for later; sellers can delete their auctions.
- Place validated bids while an auction is live.
- View bid history and receive live start, price, and close events without refreshing.
- Protect concurrent bids with a Redisson distributed lock and JPA optimistic locking.
- Use Redis for distributed locking and event delivery; the default local Compose stack runs one backend instance.


## Architecture

```text
Browser → Nginx :80 ─┬→ React frontend
                     └→ Spring Boot API :8080 ─┬→ PostgreSQL
                                                └→ Redis (locks and events)
```

Nginx serves the SPA and proxies `/api` and `/ws` to Spring Boot. The default Compose stack runs one
backend instance; Redis pub/sub lets additional instances forward events to their own WebSocket clients.

## Code to show in a presentation

- `src/main/java/com/bidflare/bid/service/BidService.java` — per-auction distributed lock, bid validation, idempotency, optimistic locking, and anti-snipe extension.
- `src/main/java/com/bidflare/auction/service/AuctionScheduler.java` — scheduled start and close transitions.
- `src/main/java/com/bidflare/messaging/` — Redis event publication and WebSocket delivery.
- `src/test/java/com/bidflare/bid/ConcurrencyTest.java` — concurrent bidding test.

## Quick start with Docker

**Prerequisites:** Docker Engine and Docker Compose v2. Run from the repository root:

```bash
docker compose up --build
```

Open the application at <http://localhost>. Useful endpoints:

- Application: <http://localhost>
- API health: <http://localhost/actuator/health>
- Swagger UI: <http://localhost/swagger-ui.html>
- Frontend health: internal `frontend:80/health`

Stop the stack with `docker compose down`. Add `-v` only if you want to delete the PostgreSQL data.
For a shared deployment, copy `.env.example` to `.env` and replace its JWT secret before starting Compose.
The `.env` file is ignored by Git.


## Local frontend development

The frontend uses relative `/api` and `/ws` paths. Start the backend stack first, then run Vite:

```bash
cd frontend
npm install
npm run dev
```

The Vite development server is available at <http://localhost:5173> and proxies API/WebSocket requests
to the gateway at `http://localhost:80`. Production builds can be checked with `npm run build` and
`npm run preview`.

## Tests and checks

```bash
# Backend tests; Testcontainers requires a running Docker daemon
./mvnw test

# Frontend lint and production build
cd frontend
npm run lint
npm run build
```

On Windows, use `.\mvnw.cmd test` for the backend tests.

## API overview

All API routes are prefixed with `/api`.

| Method | Path | Auth | Purpose |
|---|---|---:|---|
| POST | `/auth/register` | No | Create an account |
| POST | `/auth/login` | No | Return a JWT access token |
| GET | `/auctions` | No | List and optionally filter auctions |
| GET | `/auctions/{id}` | No | Get auction details |
| POST | `/auctions` | Yes | Create an auction |
| DELETE | `/auctions/{id}` | Yes | Delete an owned auction |
| GET | `/auctions/{id}/bids` | No | Read bid history |
| POST | `/auctions/{id}/bids` | Yes | Place a bid |

The complete request/response schema is available in Swagger UI. The STOMP SockJS endpoint is `/ws`.
Clients subscribe to `/topic/auctions/{id}` for bids, `/topic/auctions/{id}/started` for the start event,
and `/topic/auctions/{id}/closed` for the close event. Events are distributed through Redis.

## Tech stack

- **Backend:** Spring Boot 3.3, Java 21, Spring Web, WebSocket/STOMP, Spring Data JPA, Spring Security, Bean Validation
- **Data:** PostgreSQL 16, Redis 7, Redisson, Flyway
- **Frontend:** React 19, Vite, React Router, Axios, STOMP.js, SockJS, Lucide React
- **Testing:** JUnit 5, Spring Security Test, Testcontainers
- **Infrastructure:** Docker Compose, Nginx, multi-stage Docker builds

## Project structure

- `src/main/java` — Spring Boot API, authentication, auctions, bids, scheduling, and messaging
- `src/main/resources/db/migration` — Flyway database migrations
- `frontend/src` — React pages, components, API client, and STOMP client
- `Dockerfile` — backend image
- `frontend/Dockerfile` — production frontend image
- `docker-compose.yml` — complete local stack
- `nginx/nginx.conf` — public routing and backend proxy


