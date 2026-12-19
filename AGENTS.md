# AGENTS.md — Workspace Contract untuk Antigravity

File ini mengatur perilaku agen pengembang di repo ini. Sebelum menulis atau mengubah kode, baca:

* `docs/PRD.md`
* `docs/ARCHITECTURE.md`
* `docs/ROADMAP.md`
* ADR yang relevan di `docs/adr/` (hanya yang berstatus **Accepted** yang mengikat)

**Urutan otoritas bila dokumen bertentangan:** guardrail di file ini > ADR *Accepted* > `docs/ARCHITECTURE.md` > `docs/PRD.md` > `docs/ROADMAP.md`. Jika menemukan pertentangan, **berhenti dan laporkan**; jangan memilih sendiri.

---

## 1. Identitas Proyek

* **Tujuan:** Membangun *Verified Zero-Telemetry Prayer & Qibla Engine* (MVP, Android-first).
* **Nilai inti produk:** adzan yang **tidak pernah meleset** di Android OEM agresif, dengan klaim privasi yang bisa diverifikasi siapa pun. Fitur lain melayani dua hal ini.
* **Stack terkunci:** Kotlin Multiplatform (KMP) untuk `core/*`, **SQLDelight** (SQLite lokal), **Jetpack Compose** untuk UI Android.
* **Dilarang mengganti stack** ke React Native, Flutter, atau menambahkan jembatan Rust FFI kecuali ada ADR berstatus *Accepted*.
* Jangan menambah dukungan iOS atau Compose Multiplatform lintas-platform di MVP. KMP dipakai untuk portabilitas dan tes deterministik `core`, bukan untuk target iOS saat ini.

---

## 2. Hard Guardrails (Pelanggaran = Gagal)

### G1. ZERO TELEMETRY
Jangan pernah menambahkan SDK iklan, *analytics*, *attribution*, *crash reporting* pihak ketiga (Firebase Analytics, Crashlytics, AppsFlyer, Adjust, AdMob, OneSignal, Sentry, dll.), maupun *transitive dependency* yang membawanya.

* **Google Play Services tidak dipakai.** Lokasi memakai API lokasi platform Android, bukan Fused Location.
* **Play Billing** hanya boleh ditambahkan setelah ADR monetisasi berstatus *Accepted*.

### G2. NO INTERNET PERMISSION (default-deny jaringan)
* `app-android` **dilarang** mendeklarasikan `android.permission.INTERNET` di manifest mana pun, termasuk *merged manifest*. Ini klaim privasi utama yang dapat dilihat pengguna di halaman izin Play Store.
* **Tidak ada modul mana pun** yang boleh melakukan panggilan jaringan (termasuk DNS, `URL.openConnection`, OkHttp, Ktor client, WebView yang memuat URL jarak jauh).
* Aset tambahan (audio, data kalender Hijriah) masuk **hanya** melalui impor berkas lokal (Storage Access Framework atau intent berbagi berkas), lalu divalidasi SHA-256 / tanda tangan sebelum dipakai.
* Jika suatu fitur tampak membutuhkan jaringan, **berhenti dan ajukan ADR**. Jangan membuat modul unduhan atas inisiatif sendiri.

### G3. STRICT MODULE BOUNDARY
* `core:contracts`, `core:domain`, `core:verification` harus *Pure Kotlin* (`commonMain`), **nol** impor `android.*` atau `androidx.*`. Ini termasuk deklinasi magnetik: jangan memakai `android.hardware.GeomagneticField` di `core`; gunakan implementasi WMM sendiri.
* `feature/*` **dilarang** mengimpor modul `platform/*` secara langsung. Semua akses platform (alarm, lokasi, sensor, intent pengaturan sistem, SAF) lewat antarmuka di `core:contracts`.
* Dependensi hanya boleh mengalir sesuai tabel di `docs/ARCHITECTURE.md` §3. Dependensi baru antar-modul yang tidak ada di tabel = pelanggaran.

### G4. NO CLOUD / ACCOUNT WALL
Jangan menambahkan alur *login*, *register*, *backend sync*, atau *push notification* dari server. Semua *state* pengguna disimpan di SQLite lokal dan diekspor via berkas lokal.

### G5. DEPENDENCY DISCIPLINE
Setiap penambahan *library* di `gradle/libs.versions.toml` wajib: minimal, *open-source*, tanpa *transitive telemetry SDK*, dan **didokumentasikan alasannya** di `docs/DEPENDENCIES.md` (nama, versi, alasan, alternatif yang ditolak). Perbarui `gradle/verification-metadata.xml` dalam commit yang sama.

### G6. KONTEN SAKRAL & BERLISENSI
* **Agen dilarang mengetik, mengedit, "memperbaiki", atau menerjemahkan teks Al-Qur'an secara manual.** Teks hanya boleh berasal dari berkas sumber yang tercatat di `docs/SOURCES.md` dan diverifikasi checksum.
* Jangan menambahkan font, terjemahan, rekaman adzan, atau murottal yang tidak tercatat lisensinya di `docs/SOURCES.md`. Jika lisensi tidak jelas, **jangan masukkan ke repo**; tandai sebagai *blocked* dan laporkan.
* Fitur mushaf tidak dimulai sebelum ADR konten berstatus *Accepted*.

### G7. KOMPUTASI, BUKAN CACHE
Waktu sholat, kiblat, dan konversi Hijriah **dihitung saat dibutuhkan** oleh `core:domain` dari (koordinat, tanggal, parameter). Jangan membuat *cache* jadwal sholat di SQLite (lihat ADR-001). SQLite hanya menyimpan pengaturan pengguna, status alarm, log pemicuan alarm, dan *snapshot* pengguna.

### G8. TANPA FALLBACK DIAM-DIAM
Jika berkas audio tidak valid, izin *exact alarm* dicabut, atau izin notifikasi hilang, tangani **secara eksplisit** melalui `AlarmStatus` dan layar diagnostik OEM. Jangan menelan eksepsi dan jangan menampilkan "berhasil" bila belum terbukti.

---

## 3. Keputusan yang HANYA Boleh Diambil Manusia

Agen **tidak** boleh memutuskan atau mengklaim hal berikut. Siapkan bahan, lalu berhenti dan minta keputusan:

1. Menerima atau mengubah ADR (status *Proposed* tidak mengikat).
2. Menyatakan bahwa uji OEM **lulus**. Agen tidak punya perangkat fisik. Agen hanya menyiapkan skenario uji dan tempat mencatat hasil di `docs/oem-matrix/`; hasilnya diisi manusia.
3. Memilih sumber konten (teks Qur'an, terjemahan, audio, font) dan lisensinya.
4. Memilih strategi izin *exact alarm* untuk Play Store (ADR-002).
5. Menambah izin Android baru, `uses-feature`, `queries`, atau komponen manifest baru selain yang tercantum di `docs/ARCHITECTURE.md` §6.
6. Mengubah target rilis atau cakupan MVP.

---

## 4. Cara Kerja Agen per Tugas

1. **Rencanakan dulu.** Untuk setiap *task* dari `docs/ROADMAP.md`, tulis (a) daftar file yang akan dibuat/diubah, (b) modul yang tersentuh dan kepatuhannya terhadap tabel dependensi, (c) hal yang tidak bisa Anda verifikasi sendiri. Tunggu persetujuan bila menyentuh §3.
2. **Urutan fase dihormati.** Jangan mulai UI sebelum gerbang Phase 0 (spike alarm) dan gerbang fase sebelumnya dinyatakan lulus oleh manusia.
3. **Vertical slice kecil.** Selesaikan satu modul/fitur beserta *unit test*-nya sampai hijau sebelum pindah.
4. **Determinisme.** Gunakan `ClockProvider` dan `TimeZoneProvider` yang diinjeksi lewat antarmuka agar seluruh kalkulasi sholat, kalender Hijriah, dan penjadwalan alarm dapat dites deterministik di `commonTest`.
5. **Golden fixture, bukan angka mengambang.** Setiap rumus waktu sholat atau kiblat harus punya fixture yang bersumber dari jadwal resmi (lihat `docs/SOURCES.md`), minimal beberapa kota per otoritas, lintas bulan, tahun kabisat, DST, dan pergantian tahun. Jangan menyesuaikan toleransi agar tes lulus.
6. **Jangan mengarang.** Jika data resmi tidak tersedia (mis. batas zona JAKIM), tulis sebagai pertanyaan terbuka, bukan tebakan.
7. **Satu kekhawatiran per commit.** Perubahan dependensi, manifest, dan logika bisnis tidak dicampur dalam satu commit.

---

## 5. Definition of Done (DoD)

Sebuah tugas dianggap selesai jika **semua** berikut benar:

* Kompilasi Gradle berhasil tanpa *warning* dependensi terlarang.
* Semua *unit test* di `commonTest` lulus, dan *instrumented test* terkait lulus bila menyentuh `androidMain`.
* Tugas Gradle berikut (disediakan `build-logic` pada Phase 0) lulus:
  * `verifyNoInternetPermission` — *merged manifest* tidak mengandung `INTERNET`, `ACCESS_NETWORK_STATE`, atau `AD_ID`.
  * `verifyForbiddenDependencies` — tidak ada artefak pada daftar terlarang di dependency graph (termasuk transitif).
  * `verifyModuleBoundaries` — tidak ada impor lintas batas yang dilarang G3.
  * `verifyNoNetworkApis` — pemindaian kode terhadap penggunaan API jaringan.
* Tidak ada *hardcoded secret*, *telemetry endpoint*, atau *dead code* di luar cakupan `docs/PRD.md`.
* Dokumentasi diperbarui: `docs/DEPENDENCIES.md` bila ada dependensi baru, `docs/SOURCES.md` bila ada konten baru.
* Untuk tugas yang menyentuh `platform/alarm-android` atau diagnostik OEM: tersedia skenario uji tertulis di `docs/oem-matrix/` dan **log hasil dari perangkat fisik yang diisi manusia**. Tanpa itu, status tugas adalah *"kode selesai, belum terverifikasi di perangkat"*, bukan *selesai*.

---

## 6. Format Laporan Agen

Setiap kali menyelesaikan atau menghentikan tugas, laporkan secara singkat:

1. **Dikerjakan:** file yang dibuat/diubah.
2. **Terverifikasi:** tes dan tugas Gradle yang dijalankan beserta hasilnya.
3. **Belum terverifikasi:** hal yang butuh perangkat fisik atau keputusan manusia.
4. **Pertentangan/pertanyaan terbuka:** dokumen yang saling bertentangan, data resmi yang belum ada, lisensi yang belum jelas.
