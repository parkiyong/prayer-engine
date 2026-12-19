# ADR-0006: Strategi stack (native-first vs KMP) dan struktur modul awal minimal

| | |
|---|---|
| **Status** | **Accepted** (2026-12-19) |
| **Tanggal** | 2026-12-19 |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | `docs/PRD.md` §10.1–10.2; `docs/ARCHITECTURE.md` §2–3; `AGENTS.md` §1, G3; `docs/ROADMAP.md` Phase 1 |

---

## Konteks

`AGENTS.md` §1 dan `docs/ARCHITECTURE.md` §2 (warisan PRD 2.0) mengunci **Kotlin Multiplatform (KMP)** sejak hari pertama untuk seluruh lapisan `core/*` beserta topologi 11 modul Gradle (termasuk modul kosong di Phase 1).

Namun realitas proyek di `docs/PRD.md` (v2.1) menetapkan:
1. Platform awal hanya **Android** (iOS, Wear OS, dan web secara eksplisit di luar MVP).
2. Pemilik adalah **engineer solo paruh waktu** di luar pekerjaan utama.
3. Risiko terbesar yang menentukan hidup-matinya produk berada di lapisan **Android/OEM (alarm, izin, audio, diagnostik)** dan **validasi sumber data lokal**, bukan berbagi kode lintas-platform.
4. Menanggung konfigurasi KMP (source set `commonMain`/`androidMain`, `expect/actual`, keterbatasan pustaka kripto/tanggal KMP, waktu build dan pemeliharaan plugin Gradle) serta 11 modul kosong sebelum ada bukti kecocokan pasar menambah gesekan yang tidak menghasilkan nilai bagi pengguna pilot.

Di sisi lain, manfaat inti yang sebelumnya diharapkan dari KMP — yaitu **logika domain sholat yang deterministik, cepat diuji di JVM tanpa emulator Android, dan siap dipindahkan ke iOS kelak** — tetap penting.

## Opsi yang dipertimbangkan

| Opsi | Deskripsi | Kelebihan | Kekurangan |
|---|---|---|---|
| **A. Native Android Kotlin + Compose dulu, struktur modul minimal** (diterima) | Modul `prayer-domain` (**Pure Kotlin JVM**, nol impor `android.*`/`androidx.*`) + modul `app` (Android/Compose, alarm, penyimpanan lokal, diagnostik terorganisir per paket). Modul tambahan hanya dipecah bila ada kode nyata dan batas kepemilikan jelas. | Setup dan build cepat; ekosistem pustaka JVM/Android matang (termasuk kripto JDK standar `MessageDigest`/Ed25519 tanpa cari pustaka KMP baru); domain tetap 100% terisolasi & mudah di-migrate ke KMP kelak; cocok untuk 1 engineer paruh waktu. | Perlu langkah migrasi ke KMP jika dan hanya jika iOS disetujui di masa depan; perlu disiplin CI agar `prayer-domain` tidak bocor ke API spesifik JDK yang sulit dipindahkan (mis. gunakan `Clock`/`TimeZone` yang diinjeksi). |
| **B. KMP penuh sejak Phase 1 dengan topologi 11 modul** (rancangan lama) | `core/{contracts,domain,storage,verification}` (KMP + SQLDelight), `feature/*`, `platform/*`, `app-android`. | Siap secara struktural untuk target iOS sejak hari pertama; batas modul keras di level Gradle. | Overhead konfigurasi KMP, `expect/actual` kripto, dan 11 modul kosong di awal; memperlambat iterasi sebelum PMF terbukti. |
| **C. Single-module monolith (`app` saja)** | Seluruh kode (domain + Android) dalam satu modul Gradle. | Paling cepat di awal. | Sulit menegakkan isolasi Pure Kotlin tanpa `android.*`; tes unit domain rentan tercampur dependensi Android. |

## Keputusan

Pilih **Opsi A**:

1. **Stack MVP:** Native Android (**Kotlin + Jetpack Compose**). Tidak memakai KMP, Flutter, React Native, atau Rust FFI di MVP.
2. **Struktur modul awal minimal (setelah G0 lulus):**
   * `prayer-domain` — modul **Pure Kotlin (JVM)** berisi model domain, semantik asal-usul sumber jadwal, mesin kalkulasi waktu sholat, kiblat + implementasi WMM sendiri, kalender Hijriah, dan antarmuka platform (`ClockProvider`, `TimeZoneProvider`, dll.). **Nol** dependensi `android.*` / `androidx.*`.
   * `app` — modul Android aplikasi (UI Compose, penyimpanan lokal SQLite/Room atau SQLDelight yang diputuskan saat bootstrap, verifikasi paket bertanda tangan, lapisan alarm/notifikasi/audio, diagnostik OEM, widget, Trust Center).
   * `build-logic` *(opsional, hanya bila tugas verifikasi `verifyNoInternetPermission`, `verifyForbiddenDependencies`, `verifyModuleBoundaries` membutuhkan plugin konvensi terpisah; jika cukup dengan skrip Gradle ringkas di akar, tidak perlu modul terpisah)*.
3. **Aturan pertumbuhan modul:** Modul baru (mis. `core-verification`, `platform-alarm`, atau `feature-quran` di Stage 2) **hanya dibuat ketika kode nyatanya siap ditulis**, bukan sebagai kerangka kosong prematur.
4. **Kesiapan migrasi KMP:** `prayer-domain` tidak boleh bergantung pada API Android dan sebaiknya meminimalkan ketergantungan pada API JVM yang tidak tersedia di KMP (injeksi waktu & zona waktu lewat antarmuka) agar ekstraksi ke `commonMain` di masa depan murah bila iOS benar-benar dibutuhkan.

## Konsekuensi

* `AGENTS.md` §1 & G3, `docs/ARCHITECTURE.md` §2–3, dan `docs/ROADMAP.md` Phase 1 perlu diselaraskan (lihat `docs/PATCH-PROPOSALS.md` P1, P3, P5, P8).
* Pertanyaan terbuka di ADR-0003 tentang *"pustaka kripto KMP mana yang lolos G5"* menjadi jauh lebih sederhana: verifikasi SHA-256 dan tanda tangan (mis. Ed25519 / ECDSA) di JVM/Android dapat memanfaatkan API standar JDK / Android tanpa menambah pustaka kripto pihak ketiga yang berisiko (tetap diverifikasi ketersediaan algoritmanya pada `minSdk` terpilih).
* Pemilihan pustaka penyimpanan lokal (SQLDelight vs Room vs SQLite langsung) tetap terbuka dan dapat dipilih yang paling ringkas untuk Android native saat G0 lulus, dengan tetap mematuhi ADR-0001 (tidak ada cache hasil hitung jadwal).

## Cara memverifikasi

* Pada bootstrap produksi (pasca-G0):
  1. Tugas verifikasi Gradle memastikan `prayer-domain` tidak memiliki dependensi maupun impor `android.*` / `androidx.*`.
  2. Seluruh tes fixture jadwal sholat, kiblat/WMM, dan kalender di `prayer-domain` berjalan deterministik lewat `./gradlew :prayer-domain:test` tanpa emulator Android.
  3. Tidak ada modul Gradle kosong di `settings.gradle.kts`.

## Pemicu tinjau ulang

* Keputusan produk untuk membangun klien iOS (Stage 3/4) setelah retensi dan PMF Android terbukti.
* Permintaan eksternal nyata untuk mengemas `prayer-domain` sebagai SDK lintas-platform (Stage 4).
* Modul `app` tumbuh cukup besar sehingga pemisahan modul fitur/platform terbukti mempercepat waktu build atau mencegah kebocoran batas.

## Pertanyaan terbuka

1. Untuk penyimpanan lokal di Android native (`Settings`, `AlarmState`, `AlarmLog`, paket jadwal resmi bertanda tangan), apakah tetap memakai **SQLDelight** atau beralih ke **Room** / SQLite standar?
2. Berapa `minSdk` final berdasarkan kohort pengguna pilot Indonesia (menentukan ketersediaan langsung `java.time` dan Ed25519 tanpa desugaring/library tambahan)?
