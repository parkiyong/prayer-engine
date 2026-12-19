# AGENTS.md — Workspace Contract untuk Antigravity

File ini mengatur perilaku agen pengembang di repo ini (menggabungkan dan menggantikan `CLAUDE.md`). Sebelum menulis atau mengubah kode, baca berurutan:

* `docs/HANDOVER.md`
* `docs/PRD.md` (versi 2.1 — otoritas produk saat ini)
* `docs/ARCHITECTURE.md`
* `docs/ROADMAP.md`
* ADR yang relevan di `docs/adr/` (hanya yang berstatus **Accepted** yang mengikat)

**Urutan otoritas bila dokumen bertentangan:** Aturan Sesi (§0) & guardrail di file ini > ADR *Accepted* > `docs/PRD.md` > `docs/ARCHITECTURE.md` > `docs/ROADMAP.md`. Jika menemukan pertentangan, **berhenti dan laporkan**; jangan memilih sendiri.

---

## 0. Aturan Sesi & Prioritas Tertinggi (Override dari `CLAUDE.md`)

Aturan di bagian ini **berlaku di atas seluruh isi lain di `AGENTS.md`** apabila terjadi pertentangan atau ada bagian dokumen yang tertinggal:

1. **Baca dulu `docs/HANDOVER.md`.** Berkas itu memuat peta dokumen, keputusan, batas wewenang, dan daftar pertentangan yang diketahui.
2. **Otoritas produk adalah `docs/PRD.md` (versi 2.1).** Jika ada bagian `AGENTS.md`, `docs/ARCHITECTURE.md`, atau `docs/ROADMAP.md` yang tertinggal terhadapnya, laporkan pertentangan; jangan memilih sendiri.
3. **Jangan menyatakan hasil uji perangkat/OEM lulus.** Hasil diisi manusia.
4. **Jangan memutuskan ADR** dan jangan menambah izin Android, komponen manifest, atau dependensi produksi tanpa persetujuan.
5. **Kode produksi tidak dimulai sebelum G0 dinyatakan lulus** oleh pemilik produk. Spike hanya di `spikes/` dan sekali pakai.
6. **Honesty:** laporkan hanya yang teramati; tandai jelas yang diverifikasi, yang dugaan, dan yang butuh manusia.
7. **Bahasa Indonesia** untuk percakapan dan dokumen. Kritis dan jujur lebih penting daripada menyenangkan.

---

## 1. Identitas Proyek

* **Tujuan:** Membangun **Trusted Prayer Companion** (repo: `prayer-engine`; MVP, Android-first).
* **Nilai inti produk:** adzan yang **terukur keandalannya** di Android OEM agresif dengan diagnostik jujur, sumber waktu sholat yang jelas, serta klaim privasi yang dapat diperiksa. Fitur lain melayani hal ini.
* **Stack (menunggu keputusan final ADR-0006):** Native Android (**Kotlin + Jetpack Compose**) untuk rilis awal, dengan logika domain murni (Pure Kotlin, tanpa `android.*`) agar dapat diekstrak ke KMP kelak jika terbukti bermanfaat.
* **Dilarang mengganti stack** ke React Native, Flutter, atau menambahkan jembatan Rust FFI kecuali ada ADR berstatus *Accepted*.
* Jangan menambah target iOS, web, atau lintas-platform di MVP.

---

## 2. Hard Guardrails (Pelanggaran = Gagal)

### G1. ZERO TELEMETRY
Jangan pernah menambahkan SDK iklan, *analytics*, *attribution*, *crash reporting* pihak ketiga (Firebase Analytics, Crashlytics, AppsFlyer, Adjust, AdMob, OneSignal, Sentry, dll.), maupun *transitive dependency* yang membawanya.

* **Google Play Services tidak dipakai untuk lokasi, push, atau analitik.** Lokasi memakai API lokasi platform Android, bukan Fused Location.
* **Google Play Billing Library** (komponen Google untuk pembayaran toko) **tidak** boleh masuk ke build produksi sebelum Spike B selesai serta `ADR-0003` dan `ADR-0005` berstatus *Accepted*, dan wajib diungkap jujur di Trust Center bila dipakai.

### G2. KEBIJAKAN JARINGAN & IZIN `INTERNET` (bersyarat `ADR-0003`)
* **Sementara (sampai `ADR-0003` *Accepted*):** `app` dilarang mendeklarasikan `android.permission.INTERNET` atau `ACCESS_NETWORK_STATE`, dan tidak ada modul produksi yang boleh melakukan panggilan jaringan (termasuk DNS, `URL.openConnection`, OkHttp, Ktor client, WebView yang memuat URL jarak jauh).
* **Prinsip tetap (apa pun hasil `ADR-0003`):** seluruh alur sholat inti (dasbor, jadwal lokal, kiblat, widget, diagnostik, pemutaran adzan) wajib **nol lalu lintas eksternal**, dibuktikan melalui *packet capture*.
* Aset tambahan (audio, data kalender Hijriah, paket jadwal) masuk melalui impor berkas lokal (Storage Access Framework atau intent berbagi berkas), lalu divalidasi SHA-256 / tanda tangan sebelum dipakai. Jika `ADR-0003` mengizinkan unduhan yang dimulai pengguna atau mekanisme paywall, setiap penggunaan wajib diungkap di Trust Center dan tidak boleh mengirim lokasi maupun pengenal persisten.

### G3. STRICT MODULE BOUNDARY (mengikuti `ADR-0006`)
* Modul domain murni (`prayer-domain` atau setara di `ADR-0006`) wajib **Pure Kotlin (JVM)** dengan **nol** impor `android.*` atau `androidx.*`. Ini termasuk deklinasi magnetik: jangan memakai `android.hardware.GeomagneticField` di domain; gunakan implementasi WMM sendiri.
* Batas ketergantungan antar-lapisan (domain → data/verifikasi → platform Android → UI) dijaga ketat sesuai tabel di `docs/ARCHITECTURE.md` §3; jangan membuat modul kosong prematur sebelum ada kode nyata.

### G4. NO CLOUD / ACCOUNT WALL
Jangan menambahkan alur *login*, *register*, *backend sync*, atau *push notification* dari server. Semua *state* pengguna disimpan di penyimpanan lokal dan diekspor via berkas lokal.

### G5. DEPENDENCY DISCIPLINE
Setiap penambahan *library* di `gradle/libs.versions.toml` wajib: minimal, *open-source*, tanpa *transitive telemetry SDK*, dan **didokumentasikan alasannya** di `docs/DEPENDENCIES.md` (nama, versi, alasan, alternatif yang ditolak). Perbarui `gradle/verification-metadata.xml` dalam commit yang sama.

### G6. KONTEN SAKRAL & BERLISENSI
* **Agen dilarang mengetik, mengedit, "memperbaiki", atau menerjemahkan teks Al-Qur'an secara manual.** Teks hanya boleh berasal dari berkas sumber yang tercatat di `docs/SOURCES.md` dan diverifikasi checksum.
* Jangan menambahkan font, terjemahan, rekaman adzan, atau murottal yang tidak tercatat lisensinya di `docs/SOURCES.md`. Jika lisensi tidak jelas, **jangan masukkan ke repo**; tandai sebagai *blocked* dan laporkan.
* Fitur mushaf tidak dimulai sebelum `ADR-0004` berstatus *Accepted*.

### G7. KOMPUTASI, BUKAN CACHE
Waktu sholat, kiblat, dan konversi Hijriah **dihitung saat dibutuhkan** oleh domain dari (koordinat, tanggal, parameter). Jangan membuat *cache* hasil perhitungan rumus di SQLite (lihat `ADR-0001`). Penyimpanan lokal hanya untuk pengaturan pengguna, status alarm, log pemicuan alarm, *snapshot* pengguna, serta paket data masukan otoritatif bertanda tangan (`ADR-0007`).

### G8. TANPA FALLBACK DIAM-DIAM
Jika berkas audio tidak valid, izin *exact alarm* dicabut, atau izin notifikasi hilang, tangani **secara eksplisit** melalui model status bertahap (`PRD.md` M3) dan layar diagnostik OEM. Jangan menelan eksepsi dan jangan menampilkan "berhasil" atau "sehat" bila belum terbukti atau status tidak diketahui.

### G9. PELABELAN SUMBER JUJUR
Setiap jadwal sholat wajib membawa asal dan jenis sumbernya (`RESMI`, `MASJID`, `DIHITUNG`, atau `MANUAL`). Dilarang menempelkan label **"Resmi"** atau **"Terverifikasi"** pada jadwal hasil perhitungan rumus atau API/scraper pihak ketiga tanpa izin tertulis dan dokumentasi hak penggunaan di `docs/SOURCES.md` (`ADR-0007`).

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
* Semua *unit test* domain lulus deterministik, dan *instrumented test* terkait lulus bila menyentuh lapisan platform Android.
* Tugas Gradle berikut (disediakan saat bootstrap produksi pasca-G0) lulus:
  * `verifyNoInternetPermission` *(atau kebijakan izin pengganti bila `ADR-0003` mengizinkan pengecualian)* — memastikan manifest rilis bersih dari izin tak disetujui dan `AD_ID`.
  * `verifyForbiddenDependencies` — tidak ada artefak pada daftar terlarang di dependency graph (termasuk transitif).
  * `verifyModuleBoundaries` — tidak ada impor `android.*`/`androidx.*` di modul domain murni maupun impor lintas batas yang dilarang G3.
  * `verifyNoNetworkApis` *(berlaku penuh selama `ADR-0003` melarang jaringan; bila `ADR-0003` mengizinkan unduhan/billing terbatas, alur inti tetap wajib lulus audit nol lalu lintas eksternal)*.
* Tidak ada *hardcoded secret*, *telemetry endpoint*, atau *dead code* di luar cakupan `docs/PRD.md`.
* Dokumentasi diperbarui: `docs/DEPENDENCIES.md` bila ada dependensi baru, `docs/SOURCES.md` bila ada konten baru.
* Untuk tugas yang menyentuh penjadwalan alarm atau diagnostik OEM: tersedia skenario uji tertulis di `docs/oem-matrix/` dan **log hasil dari perangkat fisik yang diisi manusia**. Tanpa itu, status tugas adalah *"kode selesai, belum terverifikasi di perangkat"*, bukan *selesai*.

---

## 6. Format Laporan Agen

Setiap kali menyelesaikan atau menghentikan tugas, laporkan secara singkat:

1. **Dikerjakan:** file yang dibuat/diubah.
2. **Terverifikasi:** tes dan tugas Gradle yang dijalankan beserta hasilnya.
3. **Belum terverifikasi:** hal yang butuh perangkat fisik atau keputusan manusia.
4. **Pertentangan/pertanyaan terbuka:** dokumen yang saling bertentangan, data resmi yang belum ada, lisensi yang belum jelas.
