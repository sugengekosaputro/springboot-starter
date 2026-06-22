---
name: starter-auth-security
description: Work on authentication, JWT, refresh-token rotation, revoked access tokens, password changes, role checks, and admin/owner authorization in this Spring Boot starter. Use when Codex changes auth controllers/services/config, CurrentUser mapping, security handlers, user login eligibility, or tests around protected endpoints.
---

# Starter Auth Security

## Overview

Use this skill for authentication and authorization changes. Read `references/auth-flow.md` before editing security configuration, JWT claims, token persistence, password behavior, or role/owner access rules.

## Workflow

1. Inspect the current controller, service, token provider/converter, repositories, and integration tests before editing.
2. Keep `/api/v1/auth/login` and `/api/v1/auth/refresh` public unless the task explicitly changes the auth contract.
3. Preserve stateless JWT resource-server behavior and JSON error handlers.
4. Check both API response shape and security status codes. A successful compilation is not enough for auth changes.
5. Verify with targeted integration tests first, then `./mvnw clean verify` for token/session changes.

## Security Guardrails

- Never commit real JWT secrets or database credentials.
- Keep refresh tokens stored as hashes, not raw token values.
- Rotation must revoke the old refresh token and issue a new refresh token.
- Logout and password change must invalidate usable sessions according to the existing model.
- User-facing authorization rules distinguish unauthenticated `401`, authenticated-but-forbidden `403`, admin-only operations, and owner self-service operations.

## References

- `references/auth-flow.md` contains endpoint behavior, token lifecycle, role rules, and required test scenarios.
