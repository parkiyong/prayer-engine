# SOURCES.md — Registri Sumber Data, Konten, Lisensi, dan Checksum

Acuan: `AGENTS.md` G6 & G9, `docs/PRD.md` §9 & §12, `docs/ARCHITECTURE.md` §9, `docs/adr/0007-prayer-data-sources-and-precedence.md`.

> **Aturan keras:**
> * Setiap sumber data jadwal, kalender Hijriah, audio, font, atau teks yang masuk ke repo atau rilis wajib dicatat di sini **sebelum dipakai**.
> * Jika hak penggunaan atau lisensi tidak jelas, statusnya **BLOCKED** dan dilarang masuk ke repo/produksi.
> * Dilarang menempelkan label `RESMI` atau `TERVERIFIKASI` tanpa izin tertulis yang terdokumentasi di berkas ini.

---

## 1. Sumber Data Jadwal Sholat & Korpus Fixture (`ADR-0007`)

| ID Sumber | Otoritas / Penyedia | Jenis (`RESMI`/`MASJID`/`DIHITUNG`) | Negara / Wilayah | Jalur Akses / URL | Hak Penyimpanan Lokal & Redistribusi | Kewajiban Atribusi | Tanggal Verifikasi & Peninjau | SHA-256 Berkas Mentah | Status |
|---|---|---|---|---|---|---|---|---|---|
| `id-kemenag-sihat` | Kementerian Agama RI (SIHAT / Bimas Islam) | `RESMI` *(jika izin diperoleh)* | Indonesia (pilot 3–5 wilayah) | *isi URL / kanal resmi* | *belum dikonfirmasi — wajib diisi manusia* | *isi* | *isi* | *isi* | **PENDING (G0)** |
| `my-jakim-esolat` | JAKIM (e-Solat) | `RESMI` *(untuk fase Malaysia)* | Malaysia (≥ 6 kota / zona) | *isi URL / kanal resmi* | *belum dikonfirmasi — wajib diisi manusia* | *isi* | *isi* | *isi* | **PENDING (Pasca-ID)** |
| `calc-local-profiles` | Profil hitung astronomi lokal (Kemenag, JAKIM, MWL, ISNA, Umm al-Qura, Karachi) | `DIHITUNG` | Global / Pilot | Implementasi lokal di `prayer-domain` | Tidak ada klaim resmi | Label wajib `"Dihitung"` | *isi saat Phase 2* | n/a | **DRAF** |

---

## 2. Data Kalender Hijriah

| ID Sumber | Otoritas | Cakupan Tahun | Status Penetapan (`resmi`/`perkiraan`) | Hak Penggunaan | Tanggal Verifikasi & Peninjau | SHA-256 | Status |
|---|---|---|---|---|---|---|---|
| *belum ada* | | | | | | | **PENDING** |

---

## 3. Aset Audio Adzan / Nada (`AGENTS.md` G6)

> Catatan: `spikes/alarm-spike/` menggunakan nada sintetis PCM yang dihasilkan secara programatik (`SyntheticTonePlayer.kt`) dan tidak memasukkan rekaman adzan berhak cipta.

| ID Aset | Nama / Qari / Pembuat | Lisensi | Bukti Lisensi / URL | Penggunaan Komersial Diizinkan? | Peninjau | SHA-256 | Status |
|---|---|---|---|---|---|---|---|
| *belum ada aset produksi* | | | | | | | **PENDING** |

---

## 4. Model Magnetik (WMM) untuk Kiblat

| Versi WMM | Sumber Resmi (NOAA/NCEI) | Masa Berlaku Koefisien | SHA-256 Berkas Koefisien (`WMM.COF`) | Peninjau | Status |
|---|---|---|---|---|---|
| *isi saat Phase 2* | *NOAA NCEI World Magnetic Model* | *isi (mis. 2025–2030)* | *isi* | *isi* | **PENDING (Phase 2)** |

---

## 5. Teks Al-Qur'an, Terjemahan, & Font (`ADR-0004`)

Sesuai `ADR-0004` (*Accepted* untuk MVP/1.0), **tidak ada konten mushaf di MVP/1.0**. Bagian ini hanya diisi sebelum Stage 2 (v1.1) dimulai dan wajib memenuhi seluruh 7 gerbang `ADR-0004`.
