# prayer-engine — Trusted Prayer Companion (Android)

Aplikasi Android jadwal sholat, adzan, dan kiblat yang tepercaya (dimulai dari 3–5 wilayah pilot di Indonesia, lalu Malaysia).

**Status saat ini: Stage 0 (Penemuan & Spike Teknis — pra-G0).** Kode produksi belum dimulai sampai pemilik produk menyatakan **Gerbang G0** lulus (`docs/PRD.md` §3.2).

## Peta Dokumen & Artefak

* `AGENTS.md` — kontrak kerja agen, aturan sesi, & guardrail proyek (menggabungkan `CLAUDE.md`)
* `docs/HANDOVER.md` — peta dokumen, keputusan, batas wewenang, dan urutan tugas
* `docs/PRD.md` — otoritas produk saat ini (PRD 2.1)
* `docs/ARCHITECTURE.md` & `docs/ROADMAP.md` — arsitektur dan peta jalan (telah diselaraskan terhadap PRD 2.1; catatan tambalan di `docs/PATCH-PROPOSALS.md`)
* `docs/adr/` — Architecture Decision Records (`0001`, `0003` Opsi D, `0004` MVP/1.0, `0006` **Accepted**; `0002`, `0005`, `0007` **Pending**)
* `docs/stage-0/` — bahan dukungan penemuan pasar (panduan wawancara, lembar kode ulasan, templat teardown, templat korpus fixture)
* `spikes/billing-manifest/` — **Spike B** (sekali pakai): audit *merged manifest* & dependensi Play Billing `9.2.1` + daftar periksa uji fisik (`REPORT.md`, `TEST-CHECKLIST.md`)
* `spikes/alarm-spike/` — **Spike A** (sekali pakai): aplikasi uji 4 varian alarm (`V1`–`V4`, tanpa `INTERNET`), nada sintetis, ekspor log CSV/JSON, serta lembar skenario matriks Phase 0 (`SCENARIOS-AND-SHEET.md`, `REPORT.md`)
