# Architecture Decision Records (ADR)

Setiap keputusan arsitektur yang memengaruhi batas modul, izin Android, dependensi, konten, atau model bisnis dicatat di sini. ADR adalah sumber otoritas di atas `ARCHITECTURE.md` (lihat urutan otoritas di `AGENTS.md`).

## Siklus status

| Status | Arti | Mengikat agen? |
|---|---|---|
| **Proposed** | Usulan lengkap dengan alasan; menunggu keputusan manusia | Tidak. Agen mengikuti sebagai arahan rancangan tetapi tidak boleh menambah izin atau dependensi karenanya |
| **Pending** | Keputusan bergantung pada data yang belum ada (mis. hasil spike) | Tidak. Agen tidak boleh mengasumsikan hasilnya |
| **Accepted** | Diputuskan oleh manusia | **Ya** |
| **Superseded** | Digantikan ADR lain (tautkan) | Tidak |
| **Rejected** | Ditolak, alasan dicatat | Tidak |

**Hanya manusia yang mengubah status menjadi Accepted, Rejected, atau Superseded.**

## Indeks

| ADR | Judul | Status | Terkait |
|---|---|---|---|
| [0001](0001-no-prayer-times-cache.md) | Tidak ada cache jadwal sholat; hitung saat dibutuhkan | **Accepted** (2026-12-19) | PRD M2, §10.1; Arsitektur §1.3, §3, §7; ADR-0007 |
| [0002](0002-exact-alarm-strategy.md) | Strategi penjadwalan alarm, izin exact alarm, dan stream audio | **Pending** (hasil Phase 0) | PRD M3, M4, §10.3, §12; Arsitektur §6 |
| [0003](0003-no-internet-permission.md) | Izin `INTERNET`, impor aset via berkas, dan kaitannya dengan paywall | **Accepted — Opsi D** (2026-12-19) | PRD M7, §5.1, §9.4, §10.4, §14; Arsitektur §4 |
| [0004](0004-quran-content-scope.md) | Cakupan konten mushaf dan sumber berlisensi | **Accepted — Opsi A (MVP/1.0)** (v1.1 tetap *Pending*) | PRD §3.1 (Stage 2), §6 #6, §7.3, §14.1; Arsitektur §9 |
| [0005](0005-monetization.md) | Model bisnis dan kecocokan dengan "tanpa izin internet" | **Pending** (verifikasi) | PRD §3, §14; ADR-0003 |
| [0006](0006-tech-stack-and-module-structure.md) | Strategi stack (native-first vs KMP) dan struktur modul awal minimal | **Accepted** (2026-12-19) | PRD §10.1–10.2; Arsitektur §2–3; AGENTS §1, G3 |
| [0007](0007-prayer-data-sources-and-precedence.md) | Hierarki sumber data jadwal, presedensi, pelabelan, dan jalur akses resmi | **Pending** (akses resmi) | PRD M1, M2, §9, §10.5; ADR-0001, ADR-0003 |

## Templat

```markdown
# ADR-XXXX: Judul

| | |
|---|---|
| **Status** | Proposed / Pending / Accepted / Superseded / Rejected |
| **Tanggal** | YYYY-MM-DD |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | PRD ..., Arsitektur ..., ADR ... |

## Konteks
## Opsi yang dipertimbangkan
## Keputusan (atau kriteria keputusan bila Pending)
## Konsekuensi
## Cara memverifikasi
## Pemicu tinjau ulang
## Pertanyaan terbuka
```
