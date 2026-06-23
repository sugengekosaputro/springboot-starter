---
name: starter-agent-intake-router
description: Pilih jalur kerja (work router) for Spring Boot starter repo requests through cek awal / intake. Use when Codex receives broad, ambiguous, multi-step, feature, debugging, migration, authentication, authorization, API testing, requirement-analysis, skill-selection, or MCP/local-tool-selection tasks in this repo, especially before planning or editing when the user did not name a specific project skill.
---

# Pilih Jalur Kerja (Work Router)

## Gambaran

Pakai skill ini sebagai titik awal saat jalur kerja repo belum jelas. Jalankan cek awal / intake: klasifikasikan permintaan, pilih skill proyek dan alat MCP/lokal yang relevan, lalu tentukan apakah perlu rencana dulu atau bisa langsung eksekusi.

## Cek Awal / Intake

1. Tulis ulang outcome konkret dalam satu kalimat untuk diri sendiri sebelum membuka file.
2. Klasifikasikan jenis kerja:
   - Feature/API/module changes
   - Database, entity, migration, repository, or PostgreSQL profile changes
   - Authentication, JWT, refresh token, password, role, authorization, or security changes
   - Documentation, skill, or agent workflow changes
   - API collection, mock, smoke-test, or external workflow setup
   - Pure inspection, review, or explanation
3. Baca `references/intake-matrix.md` sebagai panduan pilih skill, lalu pilih hanya skill dan alat yang cocok dengan klasifikasi.
4. Inspeksi file lokal sebelum membuat implementation plan. Prioritaskan `rg` dan targeted file reads.
5. Tentukan mode eksekusi:
   - Rencana dulu untuk task ambiguous, broad, security-sensitive, schema-changing, atau cross-module.
   - Eksekusi langsung untuk edit kecil, jelas, dan low-risk setelah memilih skill/tool yang relevan.
6. Jika MCP pilihan tidak tersedia atau credentials tidak ada, fallback ke local file inspection, local commands, tests, atau blocker yang jelas.

## Aturan Rencana

- Jaga rencana tetap terikat pada repo boundaries dan skill yang dipilih.
- Sebutkan skill/tools terpilih saat pilihan itu memengaruhi kerja.
- Baca downstream skill references hanya saat bagian task itu benar-benar in scope.
- Pakai Context7 untuk pertanyaan library, framework, SDK, API, CLI, atau cloud-service documentation sebelum mengandalkan memory.

## Alias Skill

- Pilih Jalur Kerja: `starter-agent-intake-router`
- Perubahan Aplikasi: `springboot-starter-maintainer`
- Database & Migrasi: `starter-flyway-postgres`
- Login & Akses: `starter-auth-security`
- Artefak API Collections: `starter-api-collections-artifacts`

## Contoh Pilihan

- "Tambah CRUD role dan integrasikan user": pakai Perubahan Aplikasi (`springboot-starter-maintainer`); tambahkan Database & Migrasi (`starter-flyway-postgres`) jika perlu table/entity/migration; pakai Login & Akses (`starter-auth-security`) karena role memengaruhi authorization dan user behavior.
- "Ubah schema refresh token": pakai Database & Migrasi (`starter-flyway-postgres`) untuk persistence dan Login & Akses (`starter-auth-security`) untuk token behavior.
- "Buat Postman collection untuk auth flow": pakai Login & Akses (`starter-auth-security`) untuk flow, lalu Artefak API Collections (`starter-api-collections-artifacts`) untuk manifest, curl, dan import file lokal.
