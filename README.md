# TaskFlow

TaskFlow is an early-stage Java task queue MVP. It accepts a small set of validated tasks over HTTP, stores task details and lifecycle status in a relational database, and processes accepted tasks sequentially on one in-memory FIFO queue and worker thread.

## Problem statement

Applications often need to accept work quickly and perform it outside the request path. TaskFlow demonstrates that workflow with persisted task records, observable status, and a deliberately small, safe processor catalog.

## Implemented features

- Submit, paginated/sorted list, retrieve, and cancel pending tasks.
- UUID task identifiers and persisted lifecycle states: `PENDING`, `RUNNING`, `COMPLETED`, `FAILED`, and `CANCELLED`.
- In-memory FIFO queue and one dedicated worker thread.
- Predefined `PRINT_MESSAGE`, `ADD`, and bounded `SIMULATE` task types.
- Request validation and JSON error responses.
- H2 for local use; PostgreSQL through Docker Compose or environment configuration.

## Technology stack

Java 21, Spring Boot 3, Spring Web, Spring Data JPA, Bean Validation, Maven, H2, PostgreSQL, JUnit 5, Mockito, and Docker Compose.

## Architecture

```mermaid
flowchart LR
    Client --> Controller[REST Controller]
    Controller --> Service[Task Service]
    Service --> DB[(JPA Repository / Database)]
    Service --> Queue[In-memory FIFO Queue]
    Queue --> Worker[Single Worker Thread]
    Worker --> Execution[Task Execution Service]
    Execution --> Processor[Predefined Task Processor]
    Execution --> DB
```

The controller handles HTTP mapping, the service owns task operations and validation, the repository persists task state, and the worker claims queued IDs before delegating to the processor. `PENDING` to `RUNNING` and `PENDING` to `CANCELLED` are conditional database updates, so only one side wins a claim/cancel race. The claim commits before processing, making `RUNNING` observable while work is in progress. Shutdown stops new queue polling and waits for queued and in-flight work, with a bounded 35-second grace period.

## Project structure

```text
src/main/java/com/taskflow/
  controller/  REST endpoints
  dto/         Request and response records
  entity/      JPA task model and enums
  exception/   Domain exceptions and HTTP error mapping
  processor/   Safe, predefined task implementations
  queue/       In-memory FIFO queue
  repository/  Spring Data persistence
  service/     Task and execution business logic
  worker/      Dedicated background worker lifecycle
src/main/resources/application.yml
src/test/java/com/taskflow/
```

## Database configuration

By default, the app uses a local file-based H2 database at `./data/taskflow`. Override these environment variables to connect another database:

| Variable | Default | Description |
| --- | --- | --- |
| `DATABASE_URL` | `jdbc:h2:file:./data/taskflow;AUTO_SERVER=TRUE` | JDBC connection URL |
| `DATABASE_USERNAME` | `sa` | Database user |
| `DATABASE_PASSWORD` | empty | Database password |
| `DATABASE_DRIVER` | `org.h2.Driver` | JDBC driver class |

For PostgreSQL, use `org.postgresql.Driver` and a PostgreSQL JDBC URL. Hibernate schema update is enabled for this MVP; use managed migrations before production use.

## Run locally

Requirements: Java 21 and Maven 3.9+.

```sh
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. To start the app with PostgreSQL using Docker Compose:

```sh
docker compose up --build
```

Compose reads an optional `.env` file. Copy `.env.example` to `.env` and change `DATABASE_PASSWORD` for local use. The example value is for development only.

## API

### Submit a message task

`POST /api/tasks`

```json
{"type":"PRINT_MESSAGE","message":"Hello from TaskFlow"}
```

Returns `201 Created` with a task response. A newly accepted task normally starts with `PENDING`, then advances asynchronously.

### Submit an addition task

```json
{"type":"ADD","firstNumber":20,"secondNumber":22}
```

### Submit a simulated task

```json
{"type":"SIMULATE","durationMillis":500}
```

Simulation duration must be between 1 and 30,000 milliseconds.

### List and retrieve tasks

`GET /api/tasks` returns a page of tasks. Query parameters include `page` (zero-based), `size` (1–100), and `sort` (repeatable, for example `sort=createdAt,desc`). The default is page 0, 20 results, newest first. Supported sort fields are `id`, `createdAt`, `updatedAt`, `status`, and `type`. `GET /api/tasks/{id}` returns one task or `404 Not Found`.

Example list response:

```json
{"content":[{"id":"4ac45e17-44b8-43bd-bc8b-26d3bd0d1899","type":"ADD","status":"COMPLETED","message":null,"firstNumber":20,"secondNumber":22,"durationMillis":null,"result":"42","error":null,"createdAt":"2026-12-17T10:30:00Z","updatedAt":"2026-12-17T10:30:00Z"}],"page":0,"size":20,"totalElements":1,"totalPages":1}
```

Example response:

```json
{
  "id":"4ac45e17-44b8-43bd-bc8b-26d3bd0d1899",
  "type":"ADD",
  "status":"COMPLETED",
  "message":null,
  "firstNumber":20,
  "secondNumber":22,
  "durationMillis":null,
  "result":"42",
  "error":null,
  "createdAt":"2026-12-17T10:30:00Z",
  "updatedAt":"2026-12-17T10:30:00Z"
}
```

### Cancel a pending task

`POST /api/tasks/{id}/cancel` transitions a pending task to `CANCELLED`. If a task has already started or finished, its current status is returned unchanged. Cancellation does not interrupt work that is already running.

Validation and domain errors use a JSON body with `timestamp`, `status`, `error`, and `message` fields. Invalid requests return 400; unknown task IDs return 404.

## Tests

Run the automated unit tests with:

```sh
mvn test
```

The tests cover task creation and strict validation, queue FIFO and removal behavior, processor success and overflow failure, execution success/failure and duplicate claims, concurrent submissions and database claim/cancellation races against H2, and graceful worker shutdown. Run `mvn test` with Java 21 and Maven installed.

## Current limitations

- One process, one worker, and an in-memory queue; queued tasks are not recovered after a restart.
- Database task rows persist, but queue delivery is not durable or distributed.
- No retry policy, scheduling, rate limiting, authentication, metrics, or admin UI.
- Cancellation applies only before a worker claims a task.
- The processor catalog is intentionally fixed and does not run arbitrary user code or shell commands.
- This is an early-stage MVP and is not production ready, highly available, fault tolerant, or a distributed execution system.

## Roadmap

1. Add Flyway migrations, PostgreSQL constraints/indexes, and PostgreSQL Testcontainers coverage.
2. Add durable message delivery and recovery semantics.
3. Introduce configurable retries and delayed scheduling.
4. Support multiple workers and distributed coordination.
5. Add authentication, metrics, and operational monitoring.

## License

MIT. See [LICENSE](LICENSE).
