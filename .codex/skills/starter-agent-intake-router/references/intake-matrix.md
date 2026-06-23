# Panduan Pilih Skill (Skill Selection Guide)

Pakai panduan pilih skill ini setelah cek awal / intake. Pilih set terkecil yang mencakup task.

| Jenis permintaan | Pakai | Catatan |
| --- | --- | --- |
| General repo/module work, controllers, services, DTOs, dependencies, verification | Perubahan Aplikasi (`springboot-starter-maintainer`) | Mulai di sini untuk sebagian besar perubahan Spring Boot starter. |
| Build, test, package, verify, run, local startup, or startup smoke requests | Local runner (`scripts/starter-build-run.sh`) | Pakai script repo untuk command konsisten, explicit profile, dan stop workflow. Port mengikuti `.env` dan profile YAML. |
| Database schema, JPA entity, repository, Flyway migration, indexes, constraints, PostgreSQL profile, test database behavior | Database & Migrasi (`starter-flyway-postgres`) | Pasangkan dengan Perubahan Aplikasi jika module/API behavior juga berubah. |
| Authentication, login, JWT, refresh-token rotation, revoked tokens, password changes, role checks, owner/admin authorization, security handlers | Login & Akses (`starter-auth-security`) | Pasangkan dengan Database & Migrasi jika token/user/role persistence berubah. |
| Creating or updating Codex skills | `skill-creator` | Pakai initializer/validator dan jaga isi skill tetap minimal. |
| Library, framework, SDK, API, CLI, or cloud-service documentation | Context7 MCP | Resolve library ID first, then query docs. Prefer over web search for docs. |
| Repo and file inspection, local validation, Maven commands | Filesystem/local shell | Prioritaskan `rg`, targeted reads, dan command tersempit yang bermakna. |
| Database state, schema, or data inspection | PostgreSQL MCP if configured; otherwise `psql`, migrations, repositories, or tests | Jelaskan blocker jika credentials atau server access tidak tersedia. |
| MCP credentials or tool environment setup | `.env.mcp` and relevant MCP tool | Jangan ambil MCP credentials dari `.env`; `.env` hanya untuk Spring Boot app runtime. |
| API collections, curl examples, Postman import files, or smoke workflows | Artefak API Collections (`starter-api-collections-artifacts`) | Gunakan manifest dan generator lokal. Postman MCP hanya untuk restore/compare/sync cloud jika user eksplisit meminta. |

## Alias Skill

| Nama ramah | ID teknis |
| --- | --- |
| Pilih Jalur Kerja | `starter-agent-intake-router` |
| Perubahan Aplikasi | `springboot-starter-maintainer` |
| Database & Migrasi | `starter-flyway-postgres` |
| Login & Akses | `starter-auth-security` |
| Artefak API Collections | `starter-api-collections-artifacts` |

## Keputusan Default

- Jika user tidak menyebut skill, pilih otomatis dari panduan ini.
- Jika task broad atau ambiguous, buat rencana singkat sebelum editing.
- Jika task kecil dan jelas, eksekusi setelah memilih skill/tool yang relevan.
- Jika beberapa skill berlaku, pakai urutan dependensi: Pilih Jalur Kerja, Perubahan Aplikasi, Database & Migrasi, Login & Akses, lalu local runner atau external workflow tools.
