#!/usr/bin/env bash
set -euo pipefail

# Generated from api-collections/manifest.json. Edit the manifest, then run:
#   python3 scripts/generate_api_client_artifacts.py

BASE_URL="${BASE_URL:-http://localhost:8080}"
ADMIN_EMAIL="${ADMIN_EMAIL:-admin.demo@example.com}"
ADMIN_PASSWORD="${ADMIN_PASSWORD:-Password123!}"
NEW_ADMIN_PASSWORD="${NEW_ADMIN_PASSWORD:-newAdminPass123}"
TEST_USER_EMAIL="${TEST_USER_EMAIL:-user.one@example.com}"
TEST_USER_FULL_NAME="${TEST_USER_FULL_NAME:-User One}"
TEST_USER_PASSWORD="${TEST_USER_PASSWORD:-Password123!}"
ACCESS_TOKEN="${ACCESS_TOKEN:-}"
REFRESH_TOKEN="${REFRESH_TOKEN:-}"
OLD_REFRESH_TOKEN="${OLD_REFRESH_TOKEN:-}"
ADMIN_USER_ID="${ADMIN_USER_ID:-}"
USER_ID="${USER_ID:-}"
USER_ACCESS_TOKEN="${USER_ACCESS_TOKEN:-}"
RUN_MANUAL_CHANGE_PASSWORD="${RUN_MANUAL_CHANGE_PASSWORD:-false}"



# Auth
######
# Sign in as Admin (expected 200)
# Authenticates the local admin account and stores accessToken, refreshToken, and adminUserId for later requests.
curl -i -X POST \
  "${BASE_URL}/api/v1/auth/login" \
  -H 'Content-Type: application/json' \
  --data "{
  \"email\": \"${ADMIN_EMAIL}\",
  \"password\": \"${ADMIN_PASSWORD}\"
}"

# Get Current Profile (expected 200)
# Returns the profile for the active bearer token.
curl -i -X GET \
  "${BASE_URL}/api/v1/auth/me" \
  -H "Authorization: Bearer ${ACCESS_TOKEN}"

# Refresh Access Token (expected 200)
# Uses refreshToken to issue a new token pair and saves the previous refresh token as oldRefreshToken.
curl -i -X POST \
  "${BASE_URL}/api/v1/auth/refresh" \
  -H 'Content-Type: application/json' \
  --data "{
  \"refreshToken\": \"${REFRESH_TOKEN}\"
}"

# Refresh with Rotated Token (401) (expected 401)
# Confirms the previous refresh token cannot be reused after rotation.
curl -i -X POST \
  "${BASE_URL}/api/v1/auth/refresh" \
  -H 'Content-Type: application/json' \
  --data "{
  \"refreshToken\": \"${OLD_REFRESH_TOKEN}\"
}"

# Sign in as Standard User (expected 200)
# Authenticates testUserEmail and stores userAccessToken and userId for authorization checks.
curl -i -X POST \
  "${BASE_URL}/api/v1/auth/login" \
  -H 'Content-Type: application/json' \
  --data "{
  \"email\": \"${TEST_USER_EMAIL}\",
  \"password\": \"${TEST_USER_PASSWORD}\"
}"

# Sign out Current Session (expected 200)
# Revokes the current admin access token and refresh token pair.
curl -i -X POST \
  "${BASE_URL}/api/v1/auth/logout" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer ${ACCESS_TOKEN}" \
  --data "{
  \"refreshToken\": \"${REFRESH_TOKEN}\"
}"

# Change Password (Manual) (expected 200)
# Skipped by default in collection runs. Set runManualChangePassword=true only when intentionally changing the admin sample password.
curl -i -X POST \
  "${BASE_URL}/api/v1/auth/change-password" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer ${ACCESS_TOKEN}" \
  --data "{
  \"currentPassword\": \"${ADMIN_PASSWORD}\",
  \"newPassword\": \"${NEW_ADMIN_PASSWORD}\"
}"


# Users
#######
# Search Users (expected 200)
# Admin-only search across email and fullName with paging, sorting, role, and active filters.
curl -i -X GET \
  "${BASE_URL}/api/v1/users?page=0&size=20&sort=email&direction=ASC&keyword=${TEST_USER_EMAIL}&role=USER&active=true" \
  -H "Authorization: Bearer ${ACCESS_TOKEN}"

# Create Standard User (expected 201)
# Creates the standard test user from testUserEmail, testUserFullName, and testUserPassword, then stores userId.
curl -i -X POST \
  "${BASE_URL}/api/v1/users" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer ${ACCESS_TOKEN}" \
  --data "{
  \"email\": \"${TEST_USER_EMAIL}\",
  \"fullName\": \"${TEST_USER_FULL_NAME}\",
  \"password\": \"${TEST_USER_PASSWORD}\",
  \"role\": \"USER\",
  \"active\": true
}"

# Get User by ID (expected 200)
# Fetches userId as the current admin.
curl -i -X GET \
  "${BASE_URL}/api/v1/users/${USER_ID}" \
  -H "Authorization: Bearer ${ACCESS_TOKEN}"

# Replace User (expected 200)
# Replaces editable fields for userId while keeping the user active.
curl -i -X PUT \
  "${BASE_URL}/api/v1/users/${USER_ID}" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer ${ACCESS_TOKEN}" \
  --data "{
  \"fullName\": \"User One Replaced\",
  \"role\": \"USER\",
  \"active\": true
}"

# Update User Partially (expected 200)
# Updates only supplied fields for userId.
curl -i -X PATCH \
  "${BASE_URL}/api/v1/users/${USER_ID}" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer ${ACCESS_TOKEN}" \
  --data "{
  \"fullName\": \"User One Patched\"
}"

# Delete User (expected 200)
# Soft-deletes userId as an admin.
curl -i -X DELETE \
  "${BASE_URL}/api/v1/users/${USER_ID}" \
  -H "Authorization: Bearer ${ACCESS_TOKEN}"


# Authorization Checks
######################
# List Users without Token (401) (expected 401)
# Verifies anonymous callers cannot search users.
curl -i -X GET \
  "${BASE_URL}/api/v1/users"

# Search Users as Standard User (403) (expected 403)
# Verifies standard users cannot use the admin-only search endpoint.
curl -i -X GET \
  "${BASE_URL}/api/v1/users" \
  -H "Authorization: Bearer ${USER_ACCESS_TOKEN}"

# Get Admin User as Standard User (403) (expected 403)
# Verifies a standard user cannot read a different user's profile.
curl -i -X GET \
  "${BASE_URL}/api/v1/users/${ADMIN_USER_ID}" \
  -H "Authorization: Bearer ${USER_ACCESS_TOKEN}"

# Update Own Profile as Standard User (200) (expected 200)
# Verifies a standard user can update their own profile fields.
curl -i -X PATCH \
  "${BASE_URL}/api/v1/users/${USER_ID}" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer ${USER_ACCESS_TOKEN}" \
  --data "{
  \"fullName\": \"User One Self Updated\"
}"

# Self-Promote as Standard User (403) (expected 403)
# Verifies role changes are blocked for standard users updating themselves.
curl -i -X PATCH \
  "${BASE_URL}/api/v1/users/${USER_ID}" \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer ${USER_ACCESS_TOKEN}" \
  --data "{
  \"role\": \"ADMIN\"
}"
