# Auth And Security Flow

## Endpoints

- `POST /api/v1/auth/login`: public; authenticates email/password and returns bearer access token, refresh token, expirations, and user view.
- `POST /api/v1/auth/refresh`: public; accepts refresh token, rejects inactive/rotated tokens, rotates refresh token, and returns a new token pair.
- `POST /api/v1/auth/logout`: authenticated; validates the refresh token belongs to actor, revokes it if active, and revokes current access token when possible.
- `POST /api/v1/auth/change-password`: authenticated; checks current password, updates password hash, increments token version, and revokes refresh sessions.
- `/api/v1/users`: unauthenticated calls return `401`; user role cannot list users; admin can create/search/delete.
- `/api/v1/users/{id}`: admin or owner can read/update allowed fields; non-owner user gets `403`.

## Token Lifecycle

- Access tokens are JWTs signed with configured HS256 secret and include user identity, role, token id, token version, and expiration claims.
- Refresh tokens are random opaque values; only hashes are stored in `user_refresh_tokens`.
- Refresh rotation revokes the old refresh token with reason `rotated` and records the replacement token hash.
- Revoked access token ids are stored in `revoked_access_tokens` until expiration checks no longer need them.

## Authorization Rules

- Distinguish `401 Authentication required` from `403 Access denied`.
- Admin-only endpoints use role checks; owner logic lives in service methods where the target user id is available.
- Inactive or soft-deleted users cannot log in.
- Deactivating, deleting, or changing password should invalidate refresh sessions according to the current `AuthSessionClient` behavior.

## Test Scenarios

- Login, refresh rotation, old refresh rejection, logout, revoked access rejection.
- Change password invalidates old password, old refresh token, and old access token.
- Anonymous user gets `401` on protected endpoints.
- Non-admin user gets `403` for admin-only list/create/delete and for another user's resource.
- Owner can update allowed profile fields but cannot self-promote role.
