# Project Map

## Modules

- `starter-app`: Spring Boot entrypoint, runtime YAML profiles, Flyway migrations, context/profile tests, integration tests.
- `starter-auth-client`: public auth contracts such as `CurrentUser` and `AuthSessionClient`.
- `starter-auth`: auth controllers, services, JWT beans/properties, security filter chain, refresh/revoked token persistence.
- `starter-user-client`: public user contracts, commands, views, role enum, search criteria, `UserClient`.
- `starter-user`: user REST API, service, JPA entity, repository, specifications.
- `starter-shared`: response envelope, exception handling, pagination, audit, security JSON handlers, auditor provider.

## Module Boundaries

- `starter-auth` and `starter-user` communicate through client-module interfaces, not through each other's controller/service/entity/repository packages.
- Client modules must not depend on implementation packages.
- `starter-shared` must not depend on auth/user implementation packages.
- Architecture rules live in `starter-app/src/test/java/com/springboot/starter/architecture/ArchitectureTest.java`.

## Runtime And Config

- Profiles are `local`, `dev`, `staging`, `prod`, and test-only `test`.
- All profiles use PostgreSQL, Flyway, and `spring.jpa.hibernate.ddl-auto: validate`.
- Base `starter-app/src/main/resources/application.yaml` imports `optional:file:.env[.properties]`.
- `.env` is for Spring Boot application runtime variables only, including `DB_*`, `TEST_DB_*`, and `APP_JWT_*`.
- `.env.mcp` is for Codex/MCP credentials only, including `POSTGRES_URL`, `POSTMAN_API_KEY`, and external access tokens.
- Keep Spring Boot profile activation explicit in the command or IDE. Do not put `SPRING_PROFILES_ACTIVE` or `spring.profiles.active` in `.env`.
- `local` and `dev` may have localhost/default env fallbacks. `staging` and `prod` require external secrets for database and JWT secret values.
- Keep safe non-secret defaults in base YAML only.

## API And Testing Conventions

- REST APIs use `/api/v1/...` and return `ApiResponse` unless a `ResponseEntity<ApiResponse<...>>` is needed for status/Location.
- Use `PageResponse` for paginated content.
- Use `@SpringBootTest` for app wiring and `@AutoConfigureMockMvc` for HTTP/security integration tests.
- Commands: `scripts/starter-build-run.sh test` for unit/context checks, `scripts/starter-build-run.sh verify` for full suite including failsafe integration tests, and `scripts/starter-build-run.sh run --profile local` for startup smoke workflows. The script delegates to the Maven wrapper.
