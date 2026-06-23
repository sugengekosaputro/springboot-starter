# MCP Setup

This repo uses Codex project-scoped MCP configuration in `.codex/config.toml`.
Project config loads only when Codex trusts this project.

## Active Servers

- `context7`: streamable HTTP server at `https://mcp.context7.com/mcp`.
- `filesystem`: local stdio server restricted to `/Users/mypro/gengs/ai-research/springboot-starter`.
- `postgres`: local stdio server backed by `.mcp-cache/runtime` and `POSTGRES_URL` from `.env.mcp`.

All servers are optional (`required = false`) so Codex can still start if a dependency is unavailable.
The filesystem server uses `default_tools_approval_mode = "prompt"` because it can access repository files.

## Disabled Placeholders

The following servers are configured with `enabled = false` until their prerequisites are ready:

- `git`: requires this directory to be initialized as a Git repository and `uvx` to be installed.
- `github`: requires Docker and `GITHUB_PERSONAL_ACCESS_TOKEN`.

Do not commit real tokens or database URLs. `.env`, `.env.mcp`, and `.mcp-cache/` are ignored.
`.env.example` is the Spring Boot application template, and `.env.mcp.example` is the MCP credentials template.

## Verify Current Configuration

From the project root:

```bash
codex mcp list
```

Expected state:

- `context7` is enabled.
- `filesystem` is enabled.
- `postgres` is enabled.
- `git` and `github` are present but disabled.

If Codex does not show project-scoped servers, make sure the project is trusted and run the command from `/Users/mypro/gengs/ai-research/springboot-starter`.
The first Codex session that starts an `npx`-backed server may need network access to download its package.
For PostgreSQL, this repo uses a local ignored runtime folder instead of `npx` at startup.

## Optional MCP Environment File

Create a local `.env.mcp` from the template when you are ready to enable credential-backed servers:

```bash
cp .env.mcp.example .env.mcp
```

Edit `.env.mcp` locally. The credential-backed MCP commands source `.env.mcp` from this project before starting, so the Codex app and IDE extension can use those values without storing secrets in `.codex/config.toml`.
Keep Spring Boot application variables in `.env`; see `docs/application-configuration.md`.

For terminal-launched Codex, exporting the values is still useful:

```bash
set -a
source .env.mcp
set +a
```

For the Codex app or IDE extension, start a new session after editing `.env.mcp` so project-scoped MCP servers read the new file values.

## Enable Git MCP

Prerequisites:

```bash
git init
uvx --version
```

Then set `enabled = true` under `[mcp_servers.git]` in `.codex/config.toml` and verify:

```bash
codex mcp list
```

For a one-off Codex session without editing the file:

```bash
codex -c mcp_servers.git.enabled=true
```

Do not enable this server until the repo has a `.git` directory. This setup intentionally does not install `uvx` or initialize Git automatically.

## Enable GitHub MCP

Prerequisites:

```bash
docker version
export GITHUB_PERSONAL_ACCESS_TOKEN=your_token_here
```

Then set `enabled = true` under `[mcp_servers.github]` in `.codex/config.toml` and verify:

```bash
codex mcp list
```

For a one-off Codex session without editing the file:

```bash
codex -c mcp_servers.github.enabled=true
```

The configured Docker command sources `.env.mcp`, then forwards `GITHUB_PERSONAL_ACCESS_TOKEN` into the container. Docker Desktop must be running before this server can start.

## Enable PostgreSQL MCP

Prerequisite:

```bash
export POSTGRES_URL=postgresql://user:password@localhost:5432/starter
npm install --prefix .mcp-cache/runtime @modelcontextprotocol/server-postgres@0.6.2
```

Then set `enabled = true` under `[mcp_servers.postgres]` in `.codex/config.toml` and verify:

```bash
codex mcp list
```

For a one-off Codex session without editing the file:

```bash
codex -c mcp_servers.postgres.enabled=true
```

The configured command sources `.env.mcp`, then passes `POSTGRES_URL` to `.mcp-cache/runtime/node_modules/.bin/mcp-server-postgres` without storing a real database URL in the repo.

## Postman Import Workflow

Postman MCP is not part of the default workflow. Codex maintains local importable artifacts instead:

```bash
python3 scripts/generate_api_client_artifacts.py
```

Import these files in the Postman app:

- `api-collections/postman/spring-boot-starter.postman_collection.json`
- `api-collections/postman/environments/spring-boot-starter-local.postman_environment.json`
- `api-collections/postman/environments/spring-boot-starter-dev.postman_environment.json`
- `api-collections/postman/environments/spring-boot-starter-staging.postman_environment.json`

The one-time sanitized Postman cloud snapshot is archived under `api-collections/postman/archive/2026-06-23/`.
For endpoint changes, update `api-collections/manifest.json`, regenerate artifacts, and import the generated files again.

Use Postman MCP only when the user explicitly asks to restore, compare, or sync with Postman cloud.
