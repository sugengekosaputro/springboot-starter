#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd -- "${SCRIPT_DIR}/.." && pwd)"

usage() {
  cat <<'USAGE'
Usage:
  scripts/starter-build-run.sh test
  scripts/starter-build-run.sh package
  scripts/starter-build-run.sh verify
  scripts/starter-build-run.sh run [--profile local|dev|staging|prod]
  scripts/starter-build-run.sh help

Notes:
  - The run profile defaults to local.
  - Ports follow .env and profile YAML configuration.
  - This script does not source .env or .env.mcp.
USAGE
}

fail() {
  printf 'Error: %s\n\n' "$1" >&2
  usage >&2
  exit 2
}

ensure_repo_root() {
  if [[ ! -x "${REPO_ROOT}/mvnw" ]]; then
    fail "Maven wrapper not found at ${REPO_ROOT}/mvnw"
  fi
}

validate_profile() {
  case "$1" in
    local | dev | staging | prod) ;;
    *) fail "unsupported profile '$1'" ;;
  esac
}

run_app() {
  local profile="local"

  while [[ $# -gt 0 ]]; do
    case "$1" in
      --profile)
        [[ $# -ge 2 ]] || fail "--profile requires a value"
        profile="$2"
        shift 2
        ;;
      -h | --help | help)
        usage
        exit 0
        ;;
      *)
        fail "unknown run option '$1'"
        ;;
    esac
  done

  validate_profile "$profile"

  cd "$REPO_ROOT"
  exec ./mvnw -pl starter-app -am spring-boot:run "-Dspring-boot.run.profiles=${profile}"
}

main() {
  ensure_repo_root

  local command="${1:-help}"
  if [[ $# -gt 0 ]]; then
    shift
  fi

  case "$command" in
    test)
      [[ $# -eq 0 ]] || fail "test does not accept extra arguments"
      cd "$REPO_ROOT"
      exec ./mvnw test
      ;;
    package)
      [[ $# -eq 0 ]] || fail "package does not accept extra arguments"
      cd "$REPO_ROOT"
      exec ./mvnw clean package
      ;;
    verify)
      [[ $# -eq 0 ]] || fail "verify does not accept extra arguments"
      cd "$REPO_ROOT"
      exec ./mvnw clean verify
      ;;
    run)
      run_app "$@"
      ;;
    help | -h | --help)
      usage
      ;;
    *)
      fail "unknown command '$command'"
      ;;
  esac
}

main "$@"
