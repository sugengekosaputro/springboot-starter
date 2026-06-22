---
name: springboot-starter-maintainer
description: Maintain this repository-specific Maven Spring Boot modular monolith starter. Use when Codex is asked to add or refactor application features, adjust module dependencies, change controllers/services/repositories/entities, update configuration, run verification, or prepare project-local guidance for this repo. For schema/database-specific work also use starter-flyway-postgres; for authentication, JWT, or authorization behavior also use starter-auth-security.
---

# Spring Boot Starter Maintainer

## Overview

Use this skill to work safely inside this specific starter project. Start by reading the requested files and `references/project-map.md` when the change touches module boundaries, public API shape, build/test commands, or runtime configuration.

## Workflow

1. Inspect the current code before planning edits. Use `rg` or `rg --files` first.
2. Keep changes inside the existing module boundaries. Public cross-module contracts live in `starter-*-client`; implementation packages do not depend on another module's implementation packages.
3. Preserve the response envelope and security posture unless the user explicitly asks to change them.
4. Use Context7 for Spring Boot, Maven, Flyway, Spring Security, JPA, or other library/API docs whenever syntax or behavior is part of the task.
5. Verify with the narrowest meaningful Maven command, then broaden to `./mvnw test` or `./mvnw clean verify` when app wiring, persistence, or security flows are affected.

## Project Guardrails

- Keep Java at the parent `java.version` and follow the existing package root `com.springboot.starter`.
- Keep application entrypoint and runtime resources in `starter-app`.
- Keep reusable API/DTO contracts in client modules; avoid exposing JPA entities or repositories through client modules.
- Keep shared concerns in `starter-shared`; shared code must not depend on auth or user implementation packages.
- Do not reintroduce H2 or Hibernate schema generation. Runtime and tests use PostgreSQL with Flyway and `ddl-auto: validate`.

## References

- Read `references/project-map.md` for module layout, command choices, config profile behavior, and architecture-test constraints.
- For database/entity/schema work, use `starter-flyway-postgres`.
- For login, token, password, role, or security-filter work, use `starter-auth-security`.
