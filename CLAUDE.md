# Banking System — Project Context for Claude Code

## What this project is

A portfolio project to demonstrate production-grade Java/Spring Boot backend skills for
job applications (Java Developer / Spring Boot Developer roles, 2026 market). This is NOT
a toy CRUD demo — every decision should reflect what a real production system would do,
because the goal is to be able to defend every design choice in a technical interview.

## Current phase: Phase 1 — Monolith foundation

We are deliberately building a single Spring Boot monolith FIRST before splitting into
microservices. Do not introduce microservice patterns (separate services, Kafka, API
gateway, service discovery) yet — that's Phase 2+. Right now the focus is: one clean,
well-tested, secure monolith with three domains: User, Account, Transaction.

## Eventual end state (for context only — not yet)

The monolith will later be split into: user-service, account-service, transaction-service,
notification-service, connected via REST + Kafka, behind a Spring Cloud Gateway, containerized
with Docker, deployed via CI/CD to AWS/Render. Keep domain boundaries clean now (don't let
User/Account/Transaction logic bleed into each other) so the future split is easier.

## Tech stack

- Java 21
- Spring Boot 3.x
- Spring Web, Spring Data JPA, Spring Security, Validation, Lombok
- PostgreSQL (via Docker Compose locally — service name `postgres`, db `banking_db`)
- JUnit 5 + Mockito for testing
- Maven

## Domain model (Phase 1)

- **User**: id, name, email, password (hashed via BCrypt), createdAt
- **Account**: id, user (FK), accountType (enum: SAVINGS, CHECKING), balance, createdAt
- **Transaction**: id, fromAccount (nullable FK), toAccount (nullable FK), type (enum:
  DEPOSIT, WITHDRAW, TRANSFER), amount, status (enum: PENDING, COMPLETED, FAILED), timestamp

Relationships: User 1—N Account. Account 1—N Transaction (a transaction can reference two
accounts for TRANSFER — model this explicitly, don't fake it with a single accountId).

## Conventions & standards to follow

- Layered architecture: Controller → Service → Repository. No business logic in controllers.
- DTOs for request/response — never expose JPA entities directly over REST.
- `@Transactional` on any service method that touches money (especially transfers — must be
  atomic, must handle insufficient-funds correctly, must not allow race conditions).
- Validation via `@Valid` + Bean Validation annotations on DTOs, not manual if-checks.
- Centralized exception handling via `@ControllerAdvice` — consistent error JSON shape.
- Passwords: BCrypt only, never plaintext, never logged.
- JWT for auth: stateless, token issued on login, validated via a security filter.
- Write unit tests alongside each service method, not after the fact. Use Mockito to mock
  repository dependencies in service-layer tests.
- Prefer constructor injection (via Lombok `@RequiredArgsConstructor`) over field injection.
- `spring.jpa.hibernate.ddl-auto=update` is fine for this dev phase, but flag it as
  not-production-safe when discussing it — we'll move to Flyway/Liquibase later.

## What I (the human) want from Claude Code in this phase

- Help scaffold entities, DTOs, repositories, services, controllers based on the domain
  model above — but explain key decisions (e.g. why `@Transactional`, why DTO vs entity)
  rather than just dumping code silently.
- Help me write meaningful unit and integration tests, not just happy-path filler.
- Push back if I ask for something that contradicts the conventions above or skips ahead
  to microservices/Kafka/Docker before Phase 1 is solid.
- Ask me before making an architectural decision I haven't specified (e.g. exact JWT
  expiry time, exact validation rules) rather than silently guessing.

## What NOT to do yet

- No microservices split
- No Kafka / event-driven anything
- No API Gateway
- No Docker/deployment work
- No frontend
