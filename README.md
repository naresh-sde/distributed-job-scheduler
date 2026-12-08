# Distributed Job Scheduler & Execution Engine

A fault-tolerant scheduler that runs recurring and one-off jobs across multiple application nodes safely. Only one node acts as the **leader** at a time (via a distributed lock), guaranteeing a job is not double-executed. Every run is tracked with retries and full execution history.

## Problem

A single-node `@Scheduled` scheduler breaks when you run several replicas: the same job fires on every instance. Production schedulers need **leader election**, **idempotent execution**, **retries with backoff**, and **observable execution history**.

## Architecture

```
        ┌───────────────────────────────┐
        │   Node A        Node B         │   (multiple replicas)
        │  @Scheduled ... @Scheduled     │
        │      │              │          │
        │      ▼              ▼          │
        │  Redis distributed lock (SET NX + TTL)
        │   only the lock holder = LEADER
        │      │                          │
        │      ▼  poll due jobs           │
        │  find jobs where next_run_at <= now && status = ACTIVE
        │      │                          │
        │      ▼  execute with retries    │
        │  record JobExecution(success/failure, attempt)
        │      │                          │
        │      ▼  compute next run (cron) │
        │  UPDATE job.next_run_at         │
        └───────────────┬────────────────┘
                        ▼
                  PostgreSQL (jobs, job_executions)
```

## Tech Stack

- **Java 21**, **Spring Boot 3.3**
- **PostgreSQL** (Spring Data JPA) — job definitions & execution history
- **Redis** — distributed lock / leader election
- **Spring `@Scheduled` + `CronExpression`** — scheduling loop
- **MapStruct**, **Micrometer/Prometheus**, **springdoc-openapi**
- Docker Compose for local infrastructure

## How it works

1. A `@Scheduled` poller runs every few seconds on **every** node.
2. Each poll tries to acquire a **Redis lock** (`SET NX` with TTL). Only the winner proceeds — that node is the leader for this tick.
3. The leader loads jobs where `status = ACTIVE` and `next_run_at <= now`.
4. Each due job is executed with **retries + backoff**; an attempt that fails is logged and retried up to `max-attempts`.
5. A `JobExecution` row is written per attempt (status, attempt, timings, error).
6. The job's `next_run_at` is recomputed from its cron expression (or it's marked `COMPLETED` when no next run remains).
7. The lock is released in a `finally` block.

## Quick Start

```bash
docker compose up -d
./mvnw spring-boot:run
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## API

**Create a recurring job**

```bash
curl -X POST http://localhost:8080/api/v1/jobs \
  -H "Content-Type: application/json" \
  -d '{
        "name": "daily-report",
        "cronExpression": "0 */5 * * * *",
        "jobType": "SAMPLE",
        "payload": "{\"report\":\"sales\"}"
      }'
```

Supported `jobType`: `NOOP`, `SAMPLE` (sleeps), `FAIL` (always fails — demonstrates retries + DLQ-style failure recording).

**List / get**

```bash
curl http://localhost:8080/api/v1/jobs
curl http://localhost:8080/api/v1/jobs/{id}
```

**Trigger now / pause / resume**

```bash
curl -X POST   http://localhost:8080/api/v1/jobs/{id}/trigger
curl -X PATCH  http://localhost:8080/api/v1/jobs/{id}/pause
curl -X PATCH  http://localhost:8080/api/v1/jobs/{id}/resume
```

**Execution history**

```bash
curl http://localhost:8080/api/v1/jobs/{id}/executions
```

## Design decisions & trade-offs

- **Redis `SET NX` + TTL for leader election** — simple and good enough for a POC. Production would add **fencing tokens** and a lock watchdog to guard against a paused leader.
- **Poll-based scheduling** (`next_run_at`) — resilient and simple; scales by partitioning jobs across nodes (roadmap) rather than polling all.
- **Retry with backoff in-process** — fast to reason about; at higher scale this moves to a durable queue (Kafka/DB-backed outbox).
- **Execution history in PostgreSQL** — easy querying; would be moved to a time-series store for very high volumes.

## Testing

```bash
mvn test     # unit tests (cron + mapping), no infrastructure needed
```

- `JobMapperTest` — mapping correctness (runs always).
- `JobRepositoryIT` — PostgreSQL integration test using **Testcontainers**. Marked `disabledWithoutDocker = true`, so it is skipped automatically when Docker is unavailable.

## Project Structure

```
src/main/java/com/naresh/jobscheduler
├── config/        # OpenAPI, scheduling
├── controller/    # REST controllers
├── dto/           # request/response records
├── mapper/        # MapStruct
├── service/       # CRUD + scheduler (interface + impl)
├── repository/    # Spring Data JPA
├── domain/        # JPA entities + status enums
├── lock/          # Redis distributed lock
├── exception/     # exceptions + ProblemDetail handler
├── web/           # correlation-id filter
└── constant/      # constants
```

## Roadmap

- [ ] Fencing tokens + lock watchdog
- [ ] Partition jobs across workers (consistent hashing)
- [ ] Durable outbox for high-volume execution
- [ ] OpenTelemetry tracing across the scheduler loop
- [ ] Kubernetes manifests / deployment

## License

MIT
