# Repository Guidelines

## Project Structure & Module Organization

This is a Maven-based Spring Boot starter project. Application source lives in `src/main/java/com/springboot/starter`, with `StarterApplication.java` as the boot entry point. Tests live in the matching package under `src/test/java/com/springboot/starter`. Configuration is kept in `src/main/resources/application.yaml`. There are no static assets yet; if needed, place them under `src/main/resources/static` and templates under `src/main/resources/templates`.

## Build, Test, and Development Commands

Use the Maven wrapper so contributors run the same Maven version. The repo-local runner wraps the common commands:

- `scripts/starter-build-run.sh test` runs the JUnit/Spring Boot test suite via `./mvnw test`.
- `scripts/starter-build-run.sh package` compiles, tests, and builds the application artifact via `./mvnw clean package`.
- `scripts/starter-build-run.sh verify` runs full Maven verification via `./mvnw clean verify`.
- `scripts/starter-build-run.sh run --profile local` starts the application locally via `./mvnw -pl starter-app -am spring-boot:run -Dspring-boot.run.profiles=local`.

The runner does not source `.env` or `.env.mcp`; Spring Boot imports `.env` through `application.yaml`, and ports follow `.env` or profile YAML configuration. On Windows, use `mvnw.cmd` with the equivalent Maven goals.

## Coding Style & Naming Conventions

Target Java 17, as configured in `pom.xml`. Keep package names lowercase and aligned with `com.springboot.starter`. Use PascalCase for classes, camelCase for methods and fields, and descriptive test method names such as `contextLoads` or `createsUserWhenInputIsValid`. Follow the existing indentation and import style in generated Spring Boot files. Keep application configuration in YAML and prefer clear, nested keys over flat names.

## Testing Guidelines

The project uses Spring Boot Test with JUnit Jupiter through `spring-boot-starter-test`. Add tests under `src/test/java` using the same package structure as the code under test. Use `@SpringBootTest` for context-level checks and narrower tests for isolated behavior when new services or components are added. Run `./mvnw test` before opening a pull request.

## Commit & Pull Request Guidelines

Git history is not available in this checkout, so use a simple imperative commit style, for example `Add starter health check` or `Fix application configuration`. Keep commits focused on one logical change. Pull requests should include a short summary, test results such as `./mvnw test`, related issue links when applicable, and screenshots only for visible UI changes.

## Security & Configuration Tips

Do not commit secrets, local credentials, or machine-specific paths. Use environment variables or external configuration for sensitive values, and keep safe defaults in `application.yaml`.

Copy `.env.example` to `.env` for Spring Boot application runtime variables only. The base `starter-app/src/main/resources/application.yaml` imports `optional:file:.env[.properties]`, so app variables such as `DB_*`, `TEST_DB_*`, and `APP_JWT_*` belong there.

Copy `.env.mcp.example` to `.env.mcp` for Codex/MCP credentials only. MCP variables such as `POSTGRES_URL` and external access tokens must not be used as Spring Boot application configuration.

Keep the active Spring Boot profile explicit in the run command or IDE configuration. Do not put `SPRING_PROFILES_ACTIVE` or `spring.profiles.active` in `.env`; use commands such as `-Dspring-boot.run.profiles=local` instead.

## Skill Lokal Proyek (Project-Local Skills)

This repo includes project-local Codex skills under `.codex/skills`. Pakai label ramah di bawah saat menjelaskan kerja, sementara ID teknis tetap tidak berubah:

- Pilih Jalur Kerja: `starter-agent-intake-router` untuk broad, ambiguous, atau multi-step repo requests sebelum memilih implementation skills.
- Perubahan Aplikasi: `springboot-starter-maintainer` untuk general repo work.
- Database & Migrasi: `starter-flyway-postgres` untuk PostgreSQL/Flyway/schema changes.
- Login & Akses: `starter-auth-security` untuk authentication atau authorization changes.
- Artefak API Collections: `starter-api-collections-artifacts` untuk curl, Postman import collection/environment, manifest request, dan API smoke artifacts lokal.

## Cek Awal / Intake Agent

Mulai setiap task broad atau unclear dengan membaca requirement dan mengidentifikasi skill serta alat bantu MCP/lokal yang relevan sebelum planning atau editing. Pakai Pilih Jalur Kerja (`starter-agent-intake-router`) saat user meminta requirement analysis, feature work, debugging, migration, auth/security changes, build/test/run workflows, API testing workflows, skill/tool selection, atau task lain yang implementation path-nya belum jelas.

Untuk task large, ambiguous, schema-changing, security-sensitive, atau cross-module, buat rencana singkat sebelum implementation. Untuk task kecil dan jelas, pilih skill/tool yang tepat lalu lanjut langsung. Untuk curl/Postman/API smoke, pakai artefak lokal di `api-collections/` dan generator `scripts/generate_api_client_artifacts.py`; jangan pakai Postman MCP kecuali user eksplisit meminta restore atau sync dari Postman cloud. Jika MCP relevan tidak terkonfigurasi atau credentials tidak tersedia, fallback ke local file inspection, local commands, focused tests, atau jelaskan blocker.
