# TaskFlow Engineering Audit

Audit date: 2026-12-17. Scope: all files in the checked-out workspace. The provided GitHub URL could not be opened with the available repository/web tools, so this audit does not claim to describe any remote changes that are absent from this workspace.

## Existing architecture

- Spring Boot REST controller maps `/api/tasks` operations to `TaskService`.
- `Task` is a JPA entity with UUID identity and lifecycle fields.
- `TaskRepository` is a Spring Data JPA repository.
- `TaskService` validates submissions and coordinates persistence and the local queue.
- `TaskQueue` is a process-local `LinkedBlockingQueue<UUID>`.
- `TaskWorker` runs one background thread and delegates execution to `TaskExecutionService`.
- `DefaultTaskProcessor` supports fixed `PRINT_MESSAGE`, `ADD`, and `SIMULATE` operations.
- H2 is the local default; Docker Compose provisions PostgreSQL.

## Implemented before this hardening phase

Task submit/list/get/cancel endpoints, task status persistence, an in-memory FIFO worker, three fixed processors, task DTOs, domain validation, basic error mapping, Docker assets, and Mockito unit tests were present. There was no pagination, migration framework, broker, durable delivery, security, or test-database integration suite.

## Findings and disposition

### Critical bugs and concurrency risks

- **Shutdown:** the worker was a daemon thread and `@PreDestroy` interrupted it without waiting. In-flight tasks could be abandoned while Spring closed the database. Phase 1 replaces this with a non-daemon worker, timed queue polling, queue draining, a 35-second grace period, and a bounded forced-interrupt fallback. The configured simulation task maximum is 30 seconds.
- **Claim/cancel race:** the conditional `PENDING` update already prevented double claims and cancellation after claim. Phase 1 retains this guard as separate `claimPending` and `cancelPending` updates and adds concurrent database tests.
- **Submission/queue race:** enqueueing before the database transaction committed could let the worker claim an uncommitted row. The existing after-commit enqueue hook is retained.
- **Lifecycle invariants:** entity completion and failure previously had no state guard. They now require `RUNNING`; the only database claims/cancellations condition on `PENDING`.
- **Worker exception boundary:** execution errors are now stored as a safe error category and logged with task identity, without persisting arbitrary exception messages to the API response.

### Validation and API risks

- The initial validation accepted unrelated payload fields. Validation now rejects fields that do not belong to the selected task type.
- Malformed JSON, enum values, and UUID path values now map to the same JSON 400 error format as validation failures.
- The original list endpoint loaded every task and had no stable ordering. It now returns a page envelope, defaults to 20 records sorted by creation time descending, caps page size at 100, and accepts only `id`, `createdAt`, `updatedAt`, `status`, and `type` sort fields.

### Database risks

- Hibernate `ddl-auto: update` remains enabled for the MVP. It is unsuitable as a production migration strategy; Flyway and PostgreSQL constraints/indexes are deferred to Phase 2.
- H2 is suitable for fast local tests but does not fully reproduce PostgreSQL behavior. The Phase 1 integration tests exercise actual relational transactions and conditional updates against H2; PostgreSQL Testcontainers coverage remains a Phase 2 gap.
- Task rows persist, but pending queue entries are process-local and are not rebuilt after a restart.

### Security risks

- There is no authentication or authorization; anyone who can reach the service can inspect and cancel tasks. This is acceptable only for local development and is deferred to the security phase.
- Database credentials are supplied by environment variables. Compose still has a development-only fallback credential; deployments must set a strong secret.
- No arbitrary code or shell command execution is supported.

### Testing gaps

- Existing tests were mostly Mockito/unit tests and had no concurrent claim coverage, real database context, or worker shutdown test.
- Phase 1 adds concurrent claim/submission tests using Spring Boot and H2 plus a worker lifecycle test. They have not been executed in this environment because Maven is unavailable and the installed JDK is 17 while the build requires Java 21.
- PostgreSQL, RabbitMQ, outbox, worker crash/recovery, retries, and load testing remain future work.

## Recommended implementation order

1. **Phase 1:** worker lifecycle, transition guards, strict validation, pagination, consistent HTTP errors, and concurrency/integration tests. Implemented in this update; execution is unverified due to the local toolchain.
2. **Phase 2:** PostgreSQL schema, Flyway migrations, constraints/indexes, optimistic locking where needed, and Testcontainers integration coverage.
3. **Phase 3:** RabbitMQ topology and transactional outbox, publisher confirms, idempotent consumer behavior, and dead-letter routing.
4. **Phase 4:** independently deployable workers, attempt/lease metadata, crash recovery, execution timeouts, and configurable concurrency.
5. **Phase 5:** bounded retries, backoff, attempt history, and manual retry operations.
6. **Later phases:** priority/scheduling, observability, security, CI, benchmarks, and operational documentation.

## Current assessment

The project is still a single-process queue MVP. The Phase 1 changes improve local correctness but do not make task delivery durable or distributed and do not provide production security or crash recovery.
