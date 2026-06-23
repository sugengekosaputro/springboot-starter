---
name: starter-api-collections-artifacts
description: Maintain local API collection artifacts for this Spring Boot starter. Use when Codex needs to add or update curl examples, Postman import collections, Postman environments, API smoke workflows, endpoint examples, or request scripts after controller/DTO/security behavior changes. Prefer this skill over Postman MCP unless the user explicitly asks to restore or sync from Postman cloud.
---

# Starter API Collections Artifacts

## Overview

Use this skill to keep `api-collections/manifest.json` as the local source of truth for request examples, Postman import files, environments, and copy-paste curl commands.

## Workflow

1. Inspect local controllers, request DTOs, response contracts, and relevant security tests before editing API collection files.
2. Update `api-collections/manifest.json` for changed endpoints, request bodies, query params, auth requirements, environment variables, and Postman scripts.
3. Run:

```bash
python3 scripts/generate_api_client_artifacts.py
```

4. Validate generated JSON with `python3 -m json.tool` or an equivalent parser.
5. Check `api-collections/curl/spring-boot-starter.curl.sh` includes every public endpoint scenario affected by the change.

## Rules

- Do not use Postman MCP for routine endpoint updates. The Postman app should import files from `api-collections/postman/`.
- Use Postman MCP only when the user explicitly asks to restore, compare, or sync with Postman cloud.
- Keep environment variable names stable: `baseUrl`, `adminEmail`, `adminPassword`, `newAdminPassword`, `testUserEmail`, `testUserFullName`, `testUserPassword`, `accessToken`, `refreshToken`, `oldRefreshToken`, `adminUserId`, `userId`, `userAccessToken`, and `runManualChangePassword`.
- Keep live secrets, API keys, bearer tokens, and database credentials out of committed artifacts.
- Preserve protective scripts for destructive operations. `Manual Change Password` must stay skipped by default unless `runManualChangePassword=true`.

## Files

- `api-collections/manifest.json`: canonical request, environment, script, and archive metadata.
- `scripts/generate_api_client_artifacts.py`: deterministic generator.
- `api-collections/postman/spring-boot-starter.postman_collection.json`: importable Postman collection.
- `api-collections/postman/environments/*.postman_environment.json`: importable Postman environments.
- `api-collections/curl/spring-boot-starter.curl.sh`: generated curl reference.
- `api-collections/postman/archive/<date>/`: one-time sanitized Postman MCP snapshot.
