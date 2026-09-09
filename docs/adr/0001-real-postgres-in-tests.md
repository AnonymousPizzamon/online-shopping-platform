# ADR 0001 — Tests run against real PostgreSQL, not H2

- **Status:** Accepted
- **Date:** 2026-09-09
- **Owner:** Cloud / infra
- **Supersedes:** the initial scaffold, which used in-memory H2 for tests

## Context

The Week 1 tech stack decision states: *"Everyone runs PostgreSQL in Docker from day
one. No H2 for local development. SQL dialect differences between databases cause
problems that only appear at integration."*

The initial scaffold applied that rule to development but not to tests: the test
profile pointed at an in-memory H2 database. That was harmless while the project had
no entities, but it becomes a correctness problem the moment JPA repositories exist.

The two candidate approaches:

1. **H2 in tests.** Zero setup, tests start in about a second, no Docker needed for
   `mvnw verify`.
2. **Testcontainers.** A disposable PostgreSQL container is started by the test run
   itself. Same engine and same version as development and production, at the cost of
   Docker being required and roughly 10 to 20 seconds of container startup.

## Decision

Tests run against PostgreSQL 16 through Testcontainers. H2 is removed from the build.

`TestcontainersConfiguration` declares the container as a Spring bean annotated
`@ServiceConnection`; Spring Boot reads the container's generated connection details
after startup and configures the DataSource from them, so no JDBC URL is hardcoded.
Tests opt in with `@Import(TestcontainersConfiguration.class)`.

## Rationale

- **Docker is already required.** The stack decision makes Docker Desktop a day-one
  prerequisite for every team member, so the main cost of Testcontainers is already
  paid. On a team where Docker were optional, H2 would be the better trade.
- **The failure mode of H2 is the dangerous direction.** An H2 test suite fails to
  reproduce Postgres-specific behavior, so a defect passes CI and appears for the
  first time in the environment being graded. Concretely: sequence state after seeded
  inserts, `ILIKE` and case-insensitive search, `TIMESTAMP` precision, reserved words
  such as `user` and `order`, and `ON CONFLICT`.
- **Parity is the point of the infra role.** CI that exercises the same database
  engine as the deploy target is the reason CI exists.

## Consequences

- Docker must be running for `mvnw verify`. Failure is immediate and the message
  names Docker, so the cause is not mysterious.
- First run pulls the `postgres:16` image; later runs use the cached image.
- GitHub Actions `ubuntu-latest` runners ship with Docker, so CI needs no change.
- The image tag is pinned in two places, `compose.yaml` and
  `TestcontainersConfiguration`. Moving one means moving the other.
- Tests may now assert on real Postgres behavior — constraint violations, sequence
  values, native queries — which was not previously possible.

## Alternatives considered

- **H2 in PostgreSQL compatibility mode.** Narrows the dialect gap but does not close
  it; compatibility mode emulates syntax, not behavior, and the remaining differences
  are exactly the subtle ones that cost debugging time.
- **A shared Postgres container started by Compose before tests.** Works, but state
  leaks between runs and every developer and CI job must remember to start it.
  Testcontainers gives a clean database per run with no external step.
