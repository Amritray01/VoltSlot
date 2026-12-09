# VoltSlot — Smart EV Charger & Grid Load Manager

A standard 5-service **Spring Boot 4.2.0 / Spring Cloud 2026.0.0** microservices project where each domain service owns an isolated **MySQL 8.4** database. Drivers reserve EV fast-chargers with pessimistic row locks (`SELECT ... FOR UPDATE`) + 5-minute TTL holds to prevent double-booking, enforce substation grid-overload protection (`>= 90%` -> `422`) and surge pricing (`>= 75%` -> `1.5x`), and get simple flat kWh billing (`ACTIVE -> COMPLETED / CANCELLED`).

## Architecture

### System Setup & Topology

```mermaid
flowchart TB
    User["Driver / Browser (http://localhost:8080/)"]

    subgraph GW["API Gateway & Discovery"]
        Gateway["api-gateway (:8080) - WebFlux + CorrelationFilter + UI"]
        Eureka["eureka-server (:8761) - Service Registry"]
    end

    subgraph Services["Domain Microservices (Spring Boot 4.2.0)"]
        Session["session-billing-service (:8083)"]
        Charger["charger-slot-service (:8081)"]
        Grid["grid-pricing-service (:8082)"]
    end

    subgraph Docker["Docker Network: voltslot-net (MySQL 8.4)"]
        DBSession[("session_billing_db (:3309)")]
        DBCharger[("charger_slot_db (:3307)")]
        DBGrid[("grid_pricing_db (:3308)")]
    end

    User -->|"HTTP + X-Correlation-Id"| Gateway
    Gateway -->|"lb://CHARGER-SLOT-SERVICE (/api/chargers/**)"| Charger
    Gateway -->|"lb://GRID-PRICING-SERVICE (/api/grid/**)"| Grid
    Gateway -->|"lb://SESSION-BILLING-SERVICE (/api/sessions/**)"| Session

    Session -->|"OpenFeign (check port, lock, release)"| Charger
    Session -->|"OpenFeign (surge quote & overload check)"| Grid

    Gateway -.->|"Register / Discover"| Eureka
    Session -.->|"Register / Discover"| Eureka
    Charger -.->|"Register / Discover"| Eureka
    Grid -.->|"Register / Discover"| Eureka

    Session --> DBSession
    Charger --> DBCharger
    Grid --> DBGrid
```

### User Data Flow (Booking, Billing & TTL Recovery)

```mermaid
sequenceDiagram
    actor Driver as Driver / UI
    participant GW as api-gateway (:8080)
    participant SB as session-billing-service (:8083)
    participant CS as charger-slot-service (:8081)
    participant GP as grid-pricing-service (:8082)

    Driver->>GW: POST /api/sessions (driverId, portId)
    Note over GW: CorrelationFilter attaches X-Correlation-Id
    GW->>SB: Forward POST /api/sessions
    SB->>SB: Check existing ACTIVE session (409 if active)
    SB->>CS: GET /api/chargers/{portId} (verify AVAILABLE)
    SB->>GP: POST /api/grid/quote
    alt Grid load >= 90%
        GP-->>SB: 422 Unprocessable Entity
        SB-->>Driver: 422 Grid Overload
    else Grid load < 90%
        GP-->>SB: 1.5x (>=75%) or 1.0x rate quote
        SB->>CS: POST /api/chargers/lock (PESSIMISTIC_WRITE)
        CS-->>SB: RESERVED + 5-min TTL lockToken
        SB->>SB: Save ChargingSession (ACTIVE)
        alt Local DB save fails
            SB->>CS: POST /api/chargers/release (compensate lock)
        end
        SB-->>GW: 201 Created (sessionCode, lockToken, rate)
        GW-->>Driver: 201 Created + X-Correlation-Id
    end

    alt Driver Completes or Cancels
        Driver->>GW: POST /api/sessions/{code}/complete or /cancel
        GW->>SB: Update status (COMPLETED / CANCELLED) & compute kWh bill
        SB->>CS: POST /api/chargers/release
        CS-->>SB: Port AVAILABLE
        SB-->>Driver: 200 OK
    else 5-Min TTL Expires
        CS->>CS: "@Scheduled expireStaleLocks() releases expired holds"
    end
```

| Service | Port | Responsibility | Isolated DB |
| :--- | :--- | :--- | :--- |
| `eureka-server` | `8761` | Service registry | None |
| `api-gateway` | `8080` | WebFlux Gateway, `X-Correlation-Id` filter & Simple Scenario Tester (`/`) | None |
| `charger-slot-service` | `8081` | Stations, ports, `PESSIMISTIC_WRITE` locks & 5-min TTL expiry | `charger_slot_db` (`:3307`) |
| `grid-pricing-service` | `8082` | Substation load (`kW`), `1.0x`/`1.5x` surge pricing & `>=90%` overload check | `grid_pricing_db` (`:3308`) |
| `session-billing-service` | `8083` | Standard booking (`ACTIVE -> COMPLETED / CANCELLED`), single-session guard & kWh billing | `session_billing_db` (`:3309`) |

## Booking Flow (Standard Spring Boot + OpenFeign)
1. Check `session-billing-service` for an existing `ACTIVE` session for `driverId` (`409` if active).
2. `GET /api/chargers/{portId}` (`charger-slot-service`) -> verify `AVAILABLE`.
3. `POST /api/grid/quote` (`grid-pricing-service`) -> reject `422` if load `>= 90%`, apply `1.5x` if `>= 75%`, else `1.0x`.
4. `POST /api/chargers/lock` (`charger-slot-service`) -> acquire `PESSIMISTIC_WRITE`, mark `RESERVED`, issue 5-minute TTL `lockToken`.
5. Save `ChargingSession` as `ACTIVE` (if local save fails, release lock immediately).
6. Complete (`POST /api/sessions/{code}/complete`) or Cancel (`POST /api/sessions/{code}/cancel`) -> update status and call `releaseLock`.

## Run & Test

```powershell
# Automated tests (H2 MODE=MySQL)
Push-Location eureka-server; .\mvnw.cmd test; Pop-Location
Push-Location api-gateway; .\mvnw.cmd test; Pop-Location
Push-Location charger-slot-service; .\mvnw.cmd test; Pop-Location
Push-Location grid-pricing-service; .\mvnw.cmd test; Pop-Location
Push-Location session-billing-service; .\mvnw.cmd test; Pop-Location
```

Live stack:
1. `docker compose up -d`
2. Start `eureka-server`, `charger-slot-service`, `grid-pricing-service`, `session-billing-service`, `api-gateway`.
3. Open `http://localhost:8080/` to run scenarios, send custom requests, and inspect the transfer path, `X-Correlation-Id`, HTTP status, and JSON response.

---

## Topics to Prepare

1. **Spring Boot & Microservices Architecture**
   - Database-per-Service pattern (`charger_slot_db`, `grid_pricing_db`, `session_billing_db` on MySQL `3307`/`3308`/`3309`) vs shared DB.
   - Service Discovery (`eureka-server` `:8761`, `lb://` client-side load balancing).
   - Reactive API Gateway (`api-gateway` WebFlux `:8080`, `Path` predicates, custom `GlobalFilter` for `X-Correlation-Id`).
   - Declarative HTTP clients (`OpenFeign` + custom `FeignErrorDecoder` mapping `4xx`/`5xx`).
2. **Concurrency, Locking & Overbooking Prevention**
   - Pessimistic locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)` / `SELECT ... FOR UPDATE`) vs Optimistic locking (`@Version`).
   - Application-level guard: single `ACTIVE` session / `LOCKED` reservation per `driverId`.
   - TTL reservation holds (`ChargerReservationLock` + `@Scheduled(fixedDelay = 30_000)` `expireStaleLocks()`).
3. **Validation, Error Handling & Billing**
   - Jakarta Bean Validation (`@Valid`) and centralized `@RestControllerAdvice` (`GlobalExceptionHandler`) returning `400`, `404`, `409`, `422`, `503`.
   - Exact decimal math with `BigDecimal` + `RoundingMode.HALF_UP` for grid surge (`1.0x`/`1.5x`) and kWh billing.
4. **Testing & Containerization**
   - Profile/test isolation with H2 `MODE=MySQL` + `@MockitoBean` for Feign clients.
   - Docker Compose multi-container MySQL setup with healthchecks and bridge network (`voltslot-net`).

---

## Viva / Interview Questions & Key Answers

1. **Why give each microservice its own MySQL database instead of one shared database?**
   - Isolates schema changes, prevents cross-service table coupling, and lets each service scale or fail independently.
2. **How do you prevent two drivers from booking the same charger port at the exact same millisecond?**
   - `ChargerSlotService.lockCharger` queries `ChargerPort` using `@Lock(LockModeType.PESSIMISTIC_WRITE)` (`SELECT ... FOR UPDATE`), serializing concurrent transactions at the DB row level, backed by `@Version` optimistic locking.
3. **Why keep both Pessimistic Locking (`PESSIMISTIC_WRITE`) and Optimistic Locking (`@Version`)?**
   - `PESSIMISTIC_WRITE` serializes hot `lockCharger` requests; `@Version` catches lost updates from any non-locking update path.
4. **What happens if a port is locked (`RESERVED`) and `session-billing-service` crashes before saving the session?**
   - First, `SessionService` tries `releaseLock` in its `catch` block. If that fails too, the 5-minute TTL (`expiresAt`) on `ChargerReservationLock` is reclaimed automatically by `@Scheduled expireStaleLocks()`.
5. **Why use `BigDecimal` instead of `double` for rates (`1.0x`/`1.5x`) and billing (`totalAmountUsd`)?**
   - Binary floating-point (`double`) introduces rounding errors in base-10 money math; `BigDecimal` with `RoundingMode.HALF_UP` guarantees exact cents.
6. **How does `CorrelationFilter` work across services?**
   - `api-gateway` runs a WebFlux `GlobalFilter` that reads or generates `X-Correlation-Id` on every incoming request and forwards it downstream and back in the response header for log tracing.
7. **Why map `grid-pricing-service` overload (`>= 90%`) to `422` and overbooking to `409`?**
   - `409 Conflict` signals resource/state contention (port taken or driver already active); `422` signals a valid request payload rejected by business/grid capacity rules.
8. **How do you test `session-billing-service` without booting the other 4 services or MySQL?**
   - Use H2 in `MODE=MySQL` via `src/test/resources/application.yml` (`eureka.client.enabled: false`) and mock `ChargerSlotClient` / `GridPricingClient` with `@MockitoBean`.
9. **What breaks if you scale `charger-slot-service` to 2+ instances?**
   - `@Scheduled expireStaleLocks()` runs on every instance; without `FOR UPDATE SKIP LOCKED` or a distributed scheduler lock, two instances could pick up the same expired lock.

