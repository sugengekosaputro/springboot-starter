#!/usr/bin/env python3
"""Generate local curl and Postman artifacts from api-collections/manifest.json."""

from __future__ import annotations

import json
import re
import uuid
from pathlib import Path
from typing import Any


ROOT = Path(__file__).resolve().parents[1]
MANIFEST_PATH = ROOT / "api-collections" / "manifest.json"
POSTMAN_DIR = ROOT / "api-collections" / "postman"
ENV_DIR = POSTMAN_DIR / "environments"
CURL_DIR = ROOT / "api-collections" / "curl"
COLLECTION_PATH = POSTMAN_DIR / "spring-boot-starter.postman_collection.json"
CURL_PATH = CURL_DIR / "spring-boot-starter.curl.sh"


def main() -> None:
    manifest = load_manifest()
    ensure_dirs()
    write_json(COLLECTION_PATH, build_collection(manifest))
    for environment in manifest["environments"]:
        write_json(ENV_DIR / environment["file"], build_environment(environment, manifest["collection"]["exportedAt"]))
    write_text(CURL_PATH, build_curl_script(manifest))
    write_archive(manifest)


def load_manifest() -> dict[str, Any]:
    with MANIFEST_PATH.open(encoding="utf-8") as handle:
        return json.load(handle)


def ensure_dirs() -> None:
    POSTMAN_DIR.mkdir(parents=True, exist_ok=True)
    ENV_DIR.mkdir(parents=True, exist_ok=True)
    CURL_DIR.mkdir(parents=True, exist_ok=True)


def write_json(path: Path, payload: dict[str, Any]) -> None:
    write_text(path, json.dumps(payload, indent=2, ensure_ascii=True) + "\n")


def write_text(path: Path, payload: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(payload, encoding="utf-8")


def build_collection(manifest: dict[str, Any], snapshot_only: bool = False) -> dict[str, Any]:
    collection = manifest["collection"]
    payload: dict[str, Any] = {
        "info": {
            "name": collection["name"],
            "description": collection["description"],
            "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json",
        },
        "item": [build_folder(folder, snapshot_only) for folder in manifest["folders"]],
        "auth": bearer_auth(collection["authTokenVariable"]),
        "variable": [
            {"key": variable["key"], "value": variable["value"], "type": variable.get("type", "string")}
            for variable in collection.get("variables", [])
        ],
    }
    payload["item"] = [folder for folder in payload["item"] if folder["item"]]
    return payload


def build_folder(folder: dict[str, Any], snapshot_only: bool) -> dict[str, Any]:
    requests = [
        build_request(request)
        for request in folder["requests"]
        if not (snapshot_only and request.get("introducedAfterSnapshot"))
    ]
    payload: dict[str, Any] = {"name": folder["name"], "item": requests}
    if "description" in folder:
        payload["description"] = folder["description"]
    return payload


def build_request(request: dict[str, Any]) -> dict[str, Any]:
    payload: dict[str, Any] = {
        "name": request["name"],
        "request": {
            "method": request["method"],
            "header": request_headers(request),
            "url": request_url(request),
        },
        "response": [],
    }
    auth = request.get("auth", "inherit")
    if auth == "none":
        payload["request"]["auth"] = {"type": "noauth"}
    elif auth.startswith("bearer:"):
        payload["request"]["auth"] = bearer_auth(auth.split(":", 1)[1])
    if "description" in request:
        payload["request"]["description"] = request["description"]
    if "body" in request:
        payload["request"]["body"] = {
            "mode": "raw",
            "raw": json.dumps(request["body"], indent=2),
            "options": {"raw": {"language": "json"}},
        }
    events = request_events(request)
    if events:
        payload["event"] = events
    return payload


def request_headers(request: dict[str, Any]) -> list[dict[str, str]]:
    headers = list(request.get("headers", []))
    if "body" in request and not any(header.get("key", "").lower() == "content-type" for header in headers):
        headers.insert(0, {"key": "Content-Type", "value": "application/json"})
    return headers


def request_url(request: dict[str, Any]) -> dict[str, Any]:
    raw_path = request["path"]
    raw = "{{baseUrl}}" + raw_path
    query = request.get("query", [])
    if query:
        raw += "?" + "&".join(f"{item['key']}={item['value']}" for item in query)
    url: dict[str, Any] = {
        "raw": raw,
        "host": ["{{baseUrl}}"],
        "path": [part for part in raw_path.lstrip("/").split("/") if part],
    }
    if query:
        url["query"] = [{"key": item["key"], "value": str(item["value"])} for item in query]
    return url


def request_events(request: dict[str, Any]) -> list[dict[str, Any]]:
    events: list[dict[str, Any]] = []
    scripts = request.get("postman", {})
    for listen, key in (("prerequest", "prerequest"), ("test", "test")):
        lines = scripts.get(key)
        if lines:
            events.append({
                "listen": listen,
                "script": {"type": "text/javascript", "exec": lines},
            })
    return events


def bearer_auth(token_variable: str) -> dict[str, Any]:
    return {
        "type": "bearer",
        "bearer": [
            {"key": "token", "value": "{{" + token_variable + "}}", "type": "string"}
        ],
    }


def build_environment(environment: dict[str, Any], exported_at: str) -> dict[str, Any]:
    return {
        "id": str(uuid.uuid5(uuid.NAMESPACE_URL, "spring-boot-starter:" + environment["name"])),
        "name": environment["name"],
        "values": environment["values"],
        "_postman_variable_scope": "environment",
        "_postman_exported_at": exported_at,
        "_postman_exported_using": "springboot-starter local generator",
    }


def build_curl_script(manifest: dict[str, Any]) -> str:
    local_env = next(env for env in manifest["environments"] if env["name"].endswith("Local"))
    env_lookup = {value["key"]: value["value"] for value in local_env["values"]}
    lines = [
        "#!/usr/bin/env bash",
        "set -euo pipefail",
        "",
        "# Generated from api-collections/manifest.json. Edit the manifest, then run:",
        "#   python3 scripts/generate_api_client_artifacts.py",
        "",
    ]
    for key in manifest["curl"]["exportVariables"]:
        lines.append(f"{shell_var(key)}=\"${{{shell_var(key)}:-{env_default(env_lookup.get(key, ''))}}}\"")
    lines.extend(["", ""])
    for folder in manifest["folders"]:
        lines.append(section_header(folder["name"]))
        for request in folder["requests"]:
            lines.extend(render_curl_request(request))
            lines.append("")
    return "\n".join(lines).rstrip() + "\n"


def render_curl_request(request: dict[str, Any]) -> list[str]:
    command = [
        f"# {request['name']} (expected {request['expectedStatus']})",
        "curl -i -X " + request["method"] + " \\",
    ]
    if "description" in request:
        command.insert(1, "# " + request["description"])
    url = "${BASE_URL}" + substitute_vars(request["path"])
    if request.get("query"):
        url += "?" + "&".join(f"{item['key']}={substitute_vars(str(item['value']))}" for item in request["query"])
    command.append(f"  {shell_expand_quote(url)} \\")
    for header in request_headers(request):
        command.append(f"  -H {shell_quote(header['key'] + ': ' + header['value'])} \\")
    auth = request.get("auth", "inherit")
    if auth == "inherit":
        command.append("  -H \"Authorization: Bearer ${ACCESS_TOKEN}\" \\")
    elif auth.startswith("bearer:"):
        command.append(f"  -H \"Authorization: Bearer ${{{shell_var(auth.split(':', 1)[1])}}}\" \\")
    if "body" in request:
        body = substitute_vars(json.dumps(request["body"], indent=2))
        command.append(f"  --data {shell_expand_quote(body)}")
    else:
        command[-1] = command[-1].rstrip(" \\")
    if command[-1].endswith(" \\"):
        command[-1] = command[-1].rstrip(" \\")
    return command


def substitute_vars(value: str) -> str:
    def replace(match: re.Match[str]) -> str:
        return "${" + shell_var(match.group(1)) + "}"

    return re.sub(r"\{\{([^}]+)}}", replace, value)


def shell_var(postman_key: str) -> str:
    pieces = re.findall(r"[A-Z]?[a-z]+|[A-Z]+(?=[A-Z]|$)|\d+", postman_key)
    return "_".join(piece.upper() for piece in pieces) if pieces else postman_key.upper()


def shell_quote(value: str) -> str:
    return "'" + value.replace("'", "'\"'\"'") + "'"


def shell_expand_quote(value: str) -> str:
    return '"' + value.replace("\\", "\\\\").replace('"', '\\"').replace("`", "\\`") + '"'


def env_default(value: str) -> str:
    return str(value).replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")


def section_header(name: str) -> str:
    return "\n# " + name + "\n" + "#" * (len(name) + 2)


def write_archive(manifest: dict[str, Any]) -> None:
    archive = manifest["archive"]
    archive_dir = POSTMAN_DIR / "archive" / archive["date"]
    write_json(archive_dir / "postman-mcp-snapshot.json", archive)
    write_json(archive_dir / "spring-boot-starter.postman_collection.json", build_collection(manifest, snapshot_only=True))
    for environment in manifest["environments"]:
        write_json(archive_dir / "environments" / environment["file"], build_environment(environment, manifest["collection"]["exportedAt"]))


if __name__ == "__main__":
    main()
