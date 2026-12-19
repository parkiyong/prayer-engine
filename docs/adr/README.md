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
| [0001](0001-no-prayer-times-cache.md) | Tidak ada cache jadwal sholat; hitung saat dibutuhkan | Proposed | PRD FR-1, FR-2; Arsitektur §3, §7 |
| [0002](0002-exact-alarm-strategy.md) | Strategi penjadwalan alarm, izin exact alarm, dan stream audio | **Pending** (hasil Phase 0) | PRD FR-2, FR-3; Arsitektur §6 |
| [0003](0003-no-internet-permission.md) | Izin `INTERNET`, impor aset via berkas, dan kaitannya dengan paywall | **Pending** (Spike B) | PRD FR-4, §5 M1, §7, §8; Arsitektur §4 |
| [0004](0004-quran-content-scope.md) | Cakupan konten mushaf dan sumber berlisensi | **Pending** (lisensi) | PRD §6.2; Arsitektur §9 |
| [0005](0005-monetization.md) | Model bisnis dan kecocokan dengan "tanpa izin internet" | **Pending** (verifikasi) | PRD §8 |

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
