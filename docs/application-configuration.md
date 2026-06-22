# Application Configuration

Spring Boot imports the optional project-root `.env` file from `starter-app/src/main/resources/application.yaml`.
Use `.env` only for application runtime variables. Keep Codex and MCP credentials in `.env.mcp`.

## Local Setup

Create the local application env file:

```bash
cp .env.example .env
```

Edit `.env` for your local PostgreSQL and JWT settings. The file is shell-compatible and uses uppercase environment-style keys only.
Do not put `SPRING_PROFILES_ACTIVE` or `spring.profiles.active` in `.env`; choose the profile explicitly from the command line or IDE.

Run the local profile:

```bash
./mvnw -pl starter-app -am spring-boot:run -Dspring-boot.run.profiles=local
```

Run tests with the PostgreSQL test database available:

```bash
./mvnw test
```

By default tests use `starter_test` on localhost. Override that with `TEST_DB_HOST`, `TEST_DB_PORT`, `TEST_DB_NAME`, `TEST_DB_USERNAME`, and `TEST_DB_PASSWORD` in your environment or local `.env`.

## Profiles

The app keeps profile structure in YAML files:

- `application-local.yaml`
- `application-dev.yaml`
- `application-staging.yaml`
- `application-prod.yaml`
- `src/test/resources/application-test.yaml`

`local` and `dev` include safe localhost fallbacks. `staging` and `prod` must receive database credentials and `APP_JWT_SECRET` from the deployment environment, not from a committed file.
