# PATCH-PROPOSALS.md — Usulan Penyelarasan Dokumen terhadap PRD 2.1

| | |
|---|---|
| **Status** | **Diterapkan (2026-12-19)** — disetujui pemilik produk ("Terapkan tambalan") |
| **Tanggal** | 2026-12-19 |
| **Acuan otoritas** | `docs/PRD.md` (versi 2.1), `docs/HANDOVER.md` §6, `CLAUDE.md` |
| **Aturan** | Seluruh usulan `P1`–`P20` telah diterapkan ke `AGENTS.md`, `docs/ARCHITECTURE.md`, `docs/ROADMAP.md`, dan `docs/adr/`. Status ADR tetap *Proposed*/*Pending* sampai diputuskan manusia. |

---

## Bagian A — Ketidaksinkronan dari `docs/HANDOVER.md` §6

### P1. `AGENTS.md` §1 — Stack terkunci KMP vs native-first (ADR-0006)
* **Lokasi:** `AGENTS.md` baris 18–20
* **Teks lama:**
  > * **Stack terkunci:** Kotlin Multiplatform (KMP) untuk `core/*`, **SQLDelight** (SQLite lokal), **Jetpack Compose** untuk UI Android.
  > * **Dilarang mengganti stack** ke React Native, Flutter, atau menambahkan jembatan Rust FFI kecuali ada ADR berstatus *Accepted*.
  > * Jangan menambah dukungan iOS atau Compose Multiplatform lintas-platform di MVP. KMP dipakai untuk portabilitas dan tes deterministik `core`, bukan untuk target iOS saat ini.
* **Teks usulan:**
  > * **Stack (menunggu keputusan final ADR-0006):** Native Android (**Kotlin + Jetpack Compose**) untuk rilis awal, dengan logika domain murni (Pure Kotlin, tanpa `android.*`) agar dapat diekstrak ke KMP kelak jika terbukti bermanfaat.
  > * **Dilarang mengganti stack** ke React Native, Flutter, atau menambahkan jembatan Rust FFI kecuali ada ADR berstatus *Accepted*.
  > * Jangan menambah target iOS, web, atau lintas-platform di MVP.
* **Alasan:** Menyelaraskan dengan PRD 2.1 §10.1 dan mencegah kompleksitas KMP prematur pada tim 1 engineer paruh waktu sebelum PMF terbukti.

### P2. `AGENTS.md` G2 — Larangan `INTERNET` mutlak vs bersyarat ADR-0003
* **Lokasi:** `AGENTS.md` baris 32–36
* **Teks lama:**
  > ### G2. NO INTERNET PERMISSION (default-deny jaringan)
  > * `app-android` **dilarang** mendeklarasikan `android.permission.INTERNET` di manifest mana pun, termasuk *merged manifest*. Ini klaim privasi utama yang dapat dilihat pengguna di halaman izin Play Store.
  > * **Tidak ada modul mana pun** yang boleh melakukan panggilan jaringan (termasuk DNS, `URL.openConnection`, OkHttp, Ktor client, WebView yang memuat URL jarak jauh).
* **Teks usulan:**
  > ### G2. KEBIJAKAN JARINGAN & IZIN `INTERNET` (bersyarat ADR-0003)
  > * **Sementara (sampai ADR-0003 *Accepted*):** `app-android` dilarang mendeklarasikan `android.permission.INTERNET` atau `ACCESS_NETWORK_STATE`, dan tidak ada modul produksi yang boleh melakukan panggilan jaringan.
  > * **Prinsip tetap (apa pun hasil ADR-0003):** seluruh alur sholat inti (dasbor, jadwal lokal, kiblat, widget, diagnostik, pemutaran adzan) wajib **nol lalu lintas eksternal**, dibuktikan melalui *packet capture*.
  > * Jika ADR-0003 mengizinkan jaringan terbatas (mis. pembaruan paket data bertanda tangan yang dimulai pengguna atau mekanisme paywall), setiap penggunaan wajib diungkap di Trust Center dan tidak boleh mengirim lokasi maupun pengenal persisten.
* **Alasan:** Pemilik menetapkan arah paywall; PRD 2.1 §10.4 & ADR-0003 menjadikan klaim tingkat izin bersyarat terhadap hasil Spike B.

### P3. `AGENTS.md` G3 — Daftar modul `core:*` topologi lama vs struktur minimal
* **Lokasi:** `AGENTS.md` baris 38–41
* **Teks lama:**
  > ### G3. STRICT MODULE BOUNDARY
  > * `core:contracts`, `core:domain`, `core:verification` harus *Pure Kotlin* (`commonMain`), **nol** impor `android.*` atau `androidx.*`. Ini termasuk deklinasi magnetik: jangan memakai `android.hardware.GeomagneticField` di `core`; gunakan implementasi WMM sendiri.
  > * `feature/*` **dilarang** mengimpor modul `platform/*` secara langsung. Semua akses platform (alarm, lokasi, sensor, intent pengaturan sistem, SAF) lewat antarmuka di `core:contracts`.
  > * Dependensi hanya boleh mengalir sesuai tabel di `docs/ARCHITECTURE.md` §3. Dependensi baru antar-modul yang tidak ada di tabel = pelanggaran.
* **Teks usulan:**
  > ### G3. STRICT MODULE BOUNDARY (mengikuti ADR-0006)
  > * Modul domain murni (`prayer-domain` atau setara di ADR-0006) wajib **Pure Kotlin (JVM)** dengan **nol** impor `android.*` atau `androidx.*`, termasuk implementasi WMM sendiri (tanpa `android.hardware.GeomagneticField`).
  > * Batas ketergantungan antar-lapisan (domain → data/verifikasi → platform Android → UI) dijaga ketat; jangan membuat modul kosong prematur sebelum ada kode nyata.
  > * Tabel dependensi definitif mengacu pada `docs/ARCHITECTURE.md` §3 setelah diselaraskan dengan ADR-0006.
* **Alasan:** PRD 2.1 §10.1–10.2 meminta struktur modul minimal tanpa modul kosong prematur, sambil tetap menjaga isolasi domain Pure Kotlin.

### P4. `AGENTS.md` G1 — Google Play Services vs Play Billing
* **Lokasi:** `AGENTS.md` baris 29–30
* **Teks lama:**
  > * **Google Play Services tidak dipakai.** Lokasi memakai API lokasi platform Android, bukan Fused Location.
  > * **Play Billing** hanya boleh ditambahkan setelah ADR monetisasi berstatus *Accepted*.
* **Teks usulan:**
  > * **Google Play Services tidak dipakai untuk lokasi, push, atau analitik.** Lokasi memakai API lokasi platform Android, bukan Fused Location.
  > * **Google Play Billing Library** (komponen Google untuk pembayaran toko) **tidak** boleh masuk ke build produksi sebelum Spike B selesai serta ADR-0003 dan ADR-0005 berstatus *Accepted*, dan wajib diungkap jujur di Trust Center bila dipakai.
* **Alasan:** Menghilangkan ambiguitas antara larangan Google Play Services dan kemungkinan pemakaian Google Play Billing untuk paywall (ADR-0005).

### P5. `docs/ARCHITECTURE.md` §2 & §3 — Topologi KMP penuh vs struktur minimal
* **Lokasi:** `docs/ARCHITECTURE.md` baris 3, 20–63
* **Teks lama:**
  > Dokumen ini adalah *source of truth* arsitektur untuk **Verified Zero-Telemetry Prayer & Qibla Engine** (MVP, Android-first, KMP untuk core).
  > *(pohon direktori berisi 11 modul: `build-logic`, `core/{contracts,domain,storage,verification}`, `feature/{prayer-schedule,qibla,quran-reader,oem-diagnostics}`, `platform/{alarm-android,system-android}`, `app-android`)*
* **Teks usulan:**
  > Dokumen ini adalah acuan arsitektur untuk **Trusted Prayer Companion** (Android-first; native Kotlin + Compose sesuai usulan ADR-0006).
  > *(Ganti topologi awal menjadi struktur minimal 2–3 modul sesuai ADR-0006: `prayer-domain` (Pure Kotlin JVM), `app` (Android/Compose + penyimpanan lokal + alarm/platform terorganisir per paket), dan `build-logic` bila tugas verifikasi membutuhkannya; modul baru hanya dipecah ketika batas nyata dan kode nyata hadir.)*
* **Alasan:** Menyelaraskan dengan PRD 2.1 §10.1–10.2 dan kapasitas 1 engineer paruh waktu.

### P6. `docs/ARCHITECTURE.md` §4 — Kebijakan jaringan mutlak
* **Lokasi:** `docs/ARCHITECTURE.md` baris 11, 67–76
* **Teks lama:**
  > 1. **Privasi yang terverifikasi dalam 1 detik.** Aplikasi tidak mendeklarasikan izin `INTERNET`.
  > * `INTERNET` dan `ACCESS_NETWORK_STATE` **tidak** dideklarasikan di manifest mana pun (ADR-003).
* **Teks usulan:**
  > 1. **Privasi yang dapat diperiksa.** Alur sholat inti beroperasi dengan **nol lalu lintas eksternal** (dibuktikan *packet capture* dan inspeksi manifest).
  > * Status deklarasi izin `INTERNET` dan jalur pembaruan paket data mengikuti keputusan **ADR-0003** (saat ini **Pending** Spike B). Sampai ADR-0003 diputuskan, default kerja tetap tanpa `INTERNET` dan impor aset melalui berkas lokal (SAF/berbagi berkas) yang diverifikasi SHA-256/tanda tangan.
* **Alasan:** Menyelaraskan dengan PRD 2.1 §5.1, §9.4, §10.4, dan ADR-0003.

### P7. `docs/ARCHITECTURE.md` §6 & §7 — Model status adzan lama (`OK`/`FALLBACK_TONE`/`MISSED_OEM`)
* **Lokasi:** `docs/ARCHITECTURE.md` baris 98, 108–109
* **Teks lama:**
  > Setiap pemicuan dicatat di log lokal dengan status `OK`, `FALLBACK_TONE`, atau `MISSED_OEM`.
  > * `AlarmLog` — riwayat pemicuan lokal (`OK`/`FALLBACK_TONE`/`MISSED_OEM`) dengan batas retensi.
* **Teks usulan:**
  > Setiap tahap siklus hidup alarm yang teramati dicatat di log lokal menggunakan model status bertahap PRD 2.1 M3: `SCHEDULED`, `TRIGGER_RECEIVED`, `AUDIO_STARTED`, `AUDIO_FAILED`, `PERMISSION_BLOCKED`, dan `UNKNOWN_AFTER_OS_RESTRICTION`.
  > * `AlarmLog` — riwayat tahap pemicuan lokal dengan 6 status teramati tersebut dan batas retensi. Aplikasi tidak pernah melaporkan "adzan diputar" hanya karena `SCHEDULED`, dan status tidak diketahui tidak pernah dilabeli "sehat".
* **Alasan:** Menyelaraskan dengan PRD 2.1 M3 & prinsip kejujuran observabilitas.

### P8. `docs/ROADMAP.md` — Menyelaraskan seluruh fase dengan PRD 2.1
* **Lokasi:** `docs/ROADMAP.md` seluruh berkas (baris 3, 13–24, 90–147, 176–236)
* **Teks lama (ringkasan masalah):**
  * Merujuk `docs/PRD.md (v2.0)` (baris 3) dan `FR-1`..`FR-9`, `PRD §10.2`, `PRD §6.2`.
  * Tidak mencantumkan Stage 0 penemuan pasar (wawancara, analisis ulasan, teardown, pengajuan akses data resmi, eksperimen niat bayar) paralel dengan Spike A & Spike B.
  * Phase 1 membuat kerangka 11 modul kosong sekaligus.
  * Phase 0, 4, 6 memakai 99%/99,5% sebagai gerbang publik, bukan gerbang publik ≥ 98% (pemicu & audio terpisah) dan target internal ≥ 99,5%.
  * Phase 2 langsung mengerjakan Indonesia ≥ 10 kota + Malaysia ≥ 6 kota bersamaan (sebelum pilot Indonesia 3–5 wilayah).
* **Teks usulan:**
  * Perbarui rujukan ke `docs/PRD.md` (v2.1: Stage 0–4, M1–M10, §12, §16, §17).
  * Tambahkan jalur paralel **Stage 0 Penemuan & Spike B** menuju **Gerbang G0** (`PRD 2.1 §3.2`) sebelum Phase 1 dimulai.
  * Ubah Phase 1 menjadi bootstrap struktur modul minimal (ADR-0006) + tugas verifikasi otomatis.
  * Selaraskan gerbang keandalan: gerbang publik **≥ 98%** (penerimaan pemicu dan awal pemutaran audio terpisah) pada matriks perangkat yang dinyatakan; target internal **≥ 99,5%** pada soak lab.
  * Urutkan cakupan fixture: **pilot 3–5 wilayah Indonesia** sebelum beta → **≥ 10 kota Indonesia** sebelum 1.0 → **Malaysia (≥ 6 kota)** pada tahap ekspansi Malaysia.
* **Alasan:** Menyelaraskan urutan kerja dengan strategi *Indonesia dulu, bukti sebelum ekspansi* pada PRD 2.1.

### P9. `docs/adr/README.md` — Indeks ADR belum memuat ADR-0006 dan ADR-0007
* **Lokasi:** `docs/adr/README.md` baris 19–25
* **Teks lama:** Hanya memuat ADR `0001` sampai `0005` dengan rujukan bagian PRD 2.0.
* **Teks usulan:** Tambahkan baris untuk:
  * `[0006](0006-tech-stack-and-module-structure.md)` | Strategi stack (native-first vs KMP) dan struktur modul awal minimal | **Proposed** | PRD §10.1–10.2; Arsitektur §2–3; AGENTS §1, G3
  * `[0007](0007-prayer-data-sources-and-precedence.md)` | Hierarki sumber data jadwal, presedensi, pelabelan, dan jalur akses resmi | **Pending** (akses resmi) | PRD M1, M2, §9; ADR-0001, ADR-0003
  * Perbarui kolom "Terkait" pada 0001–0005 agar merujuk penomoran PRD 2.1.
* **Alasan:** Menjaga kelengkapan indeks ADR sesuai PRD 2.1 §21 dan HANDOVER §6.

### P10. Penghapusan lencana "Terverifikasi" untuk hasil hitung & penambahan aturan pelabelan sumber
* **Lokasi:** `AGENTS.md` §1 (baris 16) + aturan baru; `docs/ARCHITECTURE.md` (baris 3); `docs/ROADMAP.md` Phase 2 (baris 131, 142)
* **Teks lama:**
  * `AGENTS.md` baris 16: *Verified Zero-Telemetry Prayer & Qibla Engine*
  * `ROADMAP.md` baris 131: `preset Kemenag, JAKIM (terverifikasi)`
* **Teks usulan:**
  * Ganti nama kerja di `AGENTS.md` dan `ARCHITECTURE.md` menjadi *Trusted Prayer Companion (repo: `prayer-engine`)*.
  * Di `ROADMAP.md` baris 131: `profil hitung lokal (Kemenag, JAKIM, MWL, ISNA, Umm al-Qura, Karachi) — berlabel "Dihitung", bukan "Terverifikasi"`.
  * Tambahkan guardrail baru di `AGENTS.md` (mis. **G9. PELABELAN SUMBER JUJUR**): setiap jadwal wajib membawa jenis sumber (*Resmi* / *Masjid* / *Dihitung* / *Manual*); dilarang menempelkan label "Resmi" atau "Terverifikasi" pada hasil perhitungan rumus atau API pihak ketiga tanpa izin tertulis.
* **Alasan:** Menegakkan pagar merek PRD 2.1 §2 dan kriteria M2.

---

## Bagian B — Pertentangan Tambahan yang Ditemukan Saat Audit T0

### P11. `AGENTS.md` baris 10 — Urutan otoritas dokumen terbalik terhadap `HANDOVER §2` & `CLAUDE.md`
* **Lokasi:** `AGENTS.md` baris 10
* **Teks lama:**
  > **Urutan otoritas bila dokumen bertentangan:** guardrail di file ini > ADR *Accepted* > `docs/ARCHITECTURE.md` > `docs/PRD.md` > `docs/ROADMAP.md`.
* **Teks usulan:**
  > **Urutan otoritas bila dokumen bertentangan:** guardrail di file ini > ADR *Accepted* > `docs/PRD.md` > `docs/ARCHITECTURE.md` > `docs/ROADMAP.md`.
* **Alasan:** `docs/PRD.md` (2.1) adalah otoritas produk di atas `docs/ARCHITECTURE.md` (sesuai `CLAUDE.md` baris 10 & `HANDOVER §2`).

### P12. `AGENTS.md` §1 & `ADR-0002` — Klaim terlarang "tidak pernah meleset"
* **Lokasi:** `AGENTS.md` baris 17; `docs/adr/0002-exact-alarm-strategy.md` baris 12
* **Teks lama:**
  * `AGENTS.md`: *"adzan yang **tidak pernah meleset** di Android OEM agresif"*
  * `ADR-0002`: *"Adzan yang tidak meleset adalah inti produk."*
* **Teks usulan:**
  * `AGENTS.md`: *"adzan yang **terukur keandalannya** di Android OEM agresif dengan diagnostik jujur"*
  * `ADR-0002`: *"Keandalan adzan yang terukur dan transparan adalah inti produk."*
* **Alasan:** PRD 2.1 §2 secara eksplisit melarang klaim "tidak pernah meleset" / "tidak pernah melewatkan sholat".

### P13. `AGENTS.md` G7, `ARCHITECTURE.md` §1.3 & `ADR-0001` — Pengecualian paket data jadwal resmi bertanda tangan
* **Lokasi:** `AGENTS.md` baris 54–55; `docs/ARCHITECTURE.md` baris 13; `docs/adr/0001-no-prayer-times-cache.md` baris 28–30
* **Teks lama:** Hanya mengecualikan tabel zona JAKIM dan data kalender Hijriah; melarang penyimpanan jadwal sholat di SQLite.
* **Teks usulan:** Perjelas bahwa larangan berlaku untuk **cache hasil perhitungan rumus** (derivatif). **Paket data jadwal resmi/masjid bertanda tangan** (masukan otoritatif sebagaimana PRD 2.1 §9.4 & ADR-0007) adalah sumber data primer, bukan cache, dan boleh disimpan lokal setelah verifikasi checksum/tanda tangan.
* **Alasan:** Tanpa klarifikasi ini, G7 dan ADR-0001 akan bertabrakan langsung dengan hierarki sumber prioritas 1 di PRD 2.1 §9.1.

### P14. `docs/ARCHITECTURE.md` §10 — Status dan judul ADR-0003 usang
* **Lokasi:** `docs/ARCHITECTURE.md` baris 148
* **Teks lama:** `| ADR-003 | Tanpa izin INTERNET; impor aset via berkas | **Proposed** |`
* **Teks usulan:** `| ADR-0003 | Izin INTERNET, impor aset via berkas, dan kaitannya dengan paywall | **Pending** (Spike B) |`
  *(Sekaligus tambahkan baris ADR-0006 dan ADR-0007 serta seragamkan penomoran 4 digit `ADR-0001`..`ADR-0007` di seluruh dokumen.)*
* **Alasan:** Menyelaraskan tabel status dengan `docs/adr/0003-no-internet-permission.md` dan `docs/adr/README.md`.

### P15. `docs/adr/0002-exact-alarm-strategy.md` baris 58 & 66 — Status `MISSED_OEM` dan gerbang Phase 0
* **Lokasi:** `docs/adr/0002-exact-alarm-strategy.md` baris 58 dan 66
* **Teks lama:**
  * Baris 58: *"pencatatan `MISSED_OEM`"*
  * Baris 66: *"≥ 99% keandalan dalam soak 7 hari pada ≥ 3 perangkat OEM agresif"*
* **Teks usulan:**
  * Baris 58: *"pencatatan `UNKNOWN_AFTER_OS_RESTRICTION`"*
  * Baris 66: *"Selaraskan dengan gerbang publik PRD 2.1 §12 (≥ 98% penerimaan pemicu dan ≥ 98% awal audio terpisah) serta target internal ≥ 99,5%; tetapkan definisi toleransi keterlambatan (mis. ±5 detik atau ±30 detik) secara eksplisit pada hasil spike."*
* **Alasan:** Menghilangkan konflik model status dan ambang gerbang antara ADR-0002, ROADMAP, dan PRD 2.1 §12.

### P16. `docs/ARCHITECTURE.md` §7 — Enkripsi `UserSnapshot` ditunda pasca-MVP
* **Lokasi:** `docs/ARCHITECTURE.md` baris 110
* **Teks lama:** *"`UserSnapshot` — bookmark dan preferensi untuk ekspor/impor berkas **terenkripsi** milik pengguna."*
* **Teks usulan:** *"`UserSnapshot` — pengaturan lokal untuk ekspor/impor berkas via SAF (tanpa enkripsi di MVP sesuai PRD 2.1 M10; enkripsi ditunda pasca-MVP sesuai ADR-0005)."*
* **Alasan:** Menyelaraskan dengan PRD 2.1 M10 ("Enkripsi ditunda") dan ADR-0005.

### P17. `docs/ROADMAP.md` Phase 5 — Hapus "notifikasi persisten opsional" dan selaraskan target onboarding
* **Lokasi:** `docs/ROADMAP.md` baris 189, 192, 199, 214
* **Teks lama:** *"notifikasi persisten opsional (FR-6)"*; *"Onboarding 'Pindah dalam 60 Detik'"*; *"≤ 3 menit pada perangkat lab"*.
* **Teks usulan:** Hapus "notifikasi persisten opsional" (cukup widget layar utama sesuai PRD 2.1 M6 & larangan layanan persisten M3). Gunakan satu target konsisten sesuai PRD 2.1 M8: **setup < 2 menit** (≥ 80% selesai tanpa bantuan pada uji kegunaan).
* **Alasan:** Menghilangkan kontradiksi spesifikasi fitur dan metrik onboarding.

### P18. `AGENTS.md` §5 (DoD) & `ADR-0004` — Pernyataan jaringan dibuat bersyarat ADR-0003
* **Lokasi:** `AGENTS.md` baris 93–97; `docs/adr/0004-quran-content-scope.md` baris 44
* **Teks lama:** DoD mewajibkan `verifyNoInternetPermission` & `verifyNoNetworkApis` mutlak; ADR-0004 menulis *"(tidak ada, karena tanpa jaringan)"*.
* **Teks usulan:** Catat bahwa `verifyNoInternetPermission` & `verifyNoNetworkApis` berlaku penuh selama ADR-0003 belum mengizinkan pengecualian; bila ADR-0003 berubah, DoD diganti kebijakan verifikasi penggantinya (mis. daftar izin eksplisit + audit packet capture alur inti). Di ADR-0004, ganti menjadi *"mengikuti kebijakan jaringan yang berlaku di ADR-0003"*.
* **Alasan:** Mencegah DoD menjadi mustahil dipenuhi apabila ADR-0003 memutuskan opsi selain tanpa-`INTERNET`.

### P19. `docs/adr/0004-quran-content-scope.md` baris 61 — Batas paywall akses Quran dasar
* **Lokasi:** `docs/adr/0004-quran-content-scope.md` baris 61
* **Teks lama:** *"Apakah mushaf teks boleh berada di balik paywall menurut lisensi sumbernya?"*
* **Teks usulan:** *"Sesuai PRD 2.1 §14.1, **akses Quran dasar tidak boleh dipagari** setelah tersedia. Pertanyaan lisensi komersial hanya berlaku untuk fitur mushaf lanjutan/premium (jika ada di ADR-0005) atau jika aplikasi memiliki paywall umum."*
* **Alasan:** Menyelaraskan ADR-0004 dengan prinsip monetisasi PRD 2.1 §14.1.

### P20. Penyeragaman rujukan PRD 2.1 dan format nomor ADR (`ADR-000x`)
* **Lokasi:** `AGENTS.md`, `docs/ARCHITECTURE.md`, `docs/ROADMAP.md`, `docs/adr/0001`–`0005`
* **Teks usulan:** Ganti seluruh rujukan `FR-1`..`FR-9`, `PRD §5 M1`, `PRD §6.2`, `PRD §8`, `PRD §10.2` dengan rujukan aktual PRD 2.1 (`M1`..`M10`, `§5`, `§7`, `§12`, `§14`, `§17`), dan seragamkan penulisan `ADR-001`..`ADR-005` menjadi `ADR-0001`..`ADR-0007`.
* **Alasan:** Menghindari salah rujuk saat implementasi pasca-G0.
