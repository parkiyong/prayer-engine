# ROADMAP.md — Rencana Eksekusi MVP (Risiko Terbesar Lebih Dulu)

Dokumen ini menerjemahkan `docs/PRD.md` (**v2.1**) dan `docs/ARCHITECTURE.md` ke urutan kerja. Berlaku bersama `AGENTS.md`.

**Prinsip urutan:** kerjakan lebih dulu hal yang paling mungkin membunuh proyek ini, bukan hal yang paling mudah. Risiko terbesar adalah **adzan tidak andal di OEM agresif**, **kebijakan Play untuk izin alarm**, **akses sah sumber jadwal**, dan **kecocokan paywall dengan klaim privasi**. Maka **Stage 0** (penemuan pasar paralel + Spike A & Spike B) berjalan sebelum satu pun modul produksi ditulis.

**Asumsi jadwal (sesuaikan):** satu pengembang, paruh waktu di luar pekerjaan utama. Durasi di bawah adalah **perkiraan kalender** dan bukan komitmen. Gerbang menentukan kelanjutan, bukan tanggal (`PRD.md` §17).

---

## Ringkasan Fase

| Fase | Fokus | Perkiraan | Gerbang keluar |
|---|---|---|---|
| **0 (Stage 0)** | Penemuan pasar (wawancara, ulasan, teardown, niat bayar) + Spike A alarm (fisik) + Spike B Play Billing + akses data resmi | 3 sampai 4 minggu | **Gerbang G0** (`PRD.md` §3.2) |
| **1** | Bootstrap repo minimal (`ADR-0006`) & gerbang verifikasi otomatis | 1 minggu | Verifikasi otomatis lulus |
| **2** | `prayer-domain` (jadwal berlabel sumber, kalkulasi, WMM, Hijriah) + korpus fixture pilot Indonesia | 4 sampai 6 minggu | Fixture pilot Indonesia + WMM lulus |
| **3** | Penyimpanan lokal & verifikasi paket/aset bertanda tangan (`app/data`, `app/verification`) | 2 sampai 3 minggu | Migrasi, impor/ekspor SAF, tanda tangan lulus |
| **4** | Lapisan platform alarm/lokasi/sensor & diagnostik OEM (versi produksi) | 4 sampai 6 minggu | Soak 14 hari (publik ≥ 98%, target internal ≥ 99,5%) |
| **5** | UI Compose (`M1`–`M10`), widget, mode Ramadan dasar, onboarding (< 2 menit) | 4 sampai 6 minggu | Alpha tertutup Indonesia (3–5 wilayah) siap |
| **6** | Beta terbuka Indonesia & matriks OEM publik | 6 sampai 8 minggu | Metrik beta & gerbang keandalan tercapai |
| **7** | Audit, build terverifikasi, rilis 1.0 Indonesia (lalu ekspansi Malaysia ≥ 6 kota) | 4 sampai 6 minggu | Gerbang rilis `PRD.md` §12.2 & §22 lulus |

Total perkiraan: mengikuti pencapaian gerbang (`PRD.md` §17: Stage 0 Des 2026–Feb 2027, Alpha Q2 2027, Beta Q3 2027, 1.0 publik Q3–Q4 2027, kampanye utama Ramadan 1449 akhir Jan 2028). Jika durasi nyata melebihi perkiraan, geser tanggal, bukan gerbang.

---

## Jalur Paralel Stage 0 dan Sepanjang Proyek

| Jalur | Isi | Penanggung jawab |
|---|---|---|
| **A. Sumber & Lisensi** | Pengajuan akses resmi Kemenag SIHAT (lalu JAKIM e-Solat untuk tahap Malaysia); kumpulkan jadwal resmi untuk korpus fixture (`docs/stage-0/fixture-corpus-template.md`); catat sumber, lisensi, versi, checksum di `docs/SOURCES.md`; riset sumber teks Al-Qur'an untuk `ADR-0004` (tidak masuk 1.0) | Manusia |
| **B. Laboratorium Perangkat** | Pengadaan dan pemeliharaan 5 perangkat uji awal (lalu 10–12 perangkat di pilot); pelaksanaan Spike A & Spike B | Manusia |
| **C. Penemuan Pasar & Komunitas** | ≥ 15 wawancara terstruktur, ≥ 200 kode ulasan kritis, teardown pesaing, uji landing page & eksperimen niat bayar (`PRD.md` §16); publikasi panduan & Matriks OEM v0 sekitar Ramadan 2027 | Manusia |
| **D. Tata Kelola** | Putuskan `ADR-0001` sampai `ADR-0007`; lisensi; nama produk; wilayah pilot Indonesia | Manusia |

---

## Phase 0: Spike Alarm & Uji Kebijakan Play (3 sampai 4 minggu)

**Tujuan:** membuktikan atau membantah bahwa adzan yang andal bisa dicapai pada OEM agresif dengan strategi izin yang bisa dipublikasikan di Play.

**Aturan:** kode spike adalah **sekali pakai**. Letakkan di direktori/repo terpisah. Jangan menjadi bagian arsitektur produksi dan jangan dipakai ulang tanpa menulis ulang sesuai `AGENTS.md`.

### Deliverables
1. **Aplikasi spike minimal** yang menjadwalkan serangkaian alarm uji berdasarkan daftar waktu tetap (tanpa engine) dan memutar audio adzan lewat `ForegroundService` dengan *Audio Focus*.
2. **Empat varian penjadwalan**, dibandingkan pada kondisi yang sama:
   * V1: exact alarm dengan `USE_EXACT_ALARM`
   * V2: exact alarm dengan `SCHEDULE_EXACT_ALARM` + alur permintaan izin ke pengguna
   * V3: `setAlarmClock`
   * V4: alarm tidak-exact (sebagai garis dasar yang menunjukkan seberapa buruk fallback)
3. **Log selisih** (waktu terjadwal vs waktu bunyi nyata) ke berkas lokal untuk setiap pemicuan.
4. **Matriks skenario uji** (di bawah) yang dijalankan pada setiap perangkat lab.
5. **Uji Play Console:** unggah build ke jalur uji internal dengan strategi izin yang dipilih; catat apakah Play menolak, meminta deklarasi, atau menerima.
6. **Draf ADR-002** berdasarkan data, dan **draf "Matriks OEM v0"** (`docs/oem-matrix/`) dari hasil lab.

### Matriks skenario uji (per perangkat, per varian)

| Skenario | Cara |
|---|---|
| Kondisi normal, layar mati semalaman | Biarkan beberapa jadwal berjalan |
| Reboot | Mulai ulang; periksa penjadwalan ulang |
| Doze | Paksa idle (mis. `adb shell dumpsys deviceidle force-idle`) lalu amati alarm |
| Standby bucket rendah | Atur bucket (mis. `adb shell am set-standby-bucket <paket> rare`) |
| Geser dari recents | Hapus aplikasi dari daftar aplikasi terbaru; amati apakah alarm berikutnya hidup |
| Penghemat baterai & optimasi baterai | Aktif dengan dan tanpa pengecualian |
| Pengaturan khusus vendor | Autostart, kunci di recents, "tanpa batasan" baterai; catat dampaknya |
| DND / mode senyap / volume | Amati perilaku stream audio |
| Gangguan audio | Panggilan masuk, audio Bluetooth, aplikasi media lain |
| Perubahan waktu & zona waktu | Ubah manual; periksa penjadwalan ulang |
| Mode pesawat | Pastikan tidak ada ketergantungan jaringan |
| *Force-stop* | Verifikasi bahwa alarm dibatalkan oleh sistem, dan bahwa deteksi saat dibuka berikutnya bekerja |
| Pemulaian layanan audio dari penerima alarm | Verifikasi di Android 14 dan versi terbaru yang diuji |
| Soak | Jalankan jadwal harian selama ≥ 7 hari berturut-turut pada perangkat utama |

### Daftar Perangkat Laboratorium

Pilih **model spesifik berdasarkan data pasar lokal** (statistik Play Console, sumber pangsa pasar publik, dan survei komunitas) agar mewakili pengguna nyata. Saya sengaja tidak menyebut model tertentu karena belum diverifikasi.

| Peran | Syarat | Mengapa |
|---|---|---|
| Referensi stok | Pixel dengan Android versi terbaru | Garis dasar tanpa lapisan OEM |
| OEM A | Xiaomi/Redmi/POCO (HyperOS atau MIUI) | Salah satu OEM paling agresif dan populer di Asia Tenggara |
| OEM B | Samsung seri A (One UI) | Pangsa besar; perilaku baterai berbeda |
| OEM C | Oppo atau Realme (ColorOS) | Agresif dalam pengelolaan latar belakang |
| OEM D | Vivo (Funtouch/OriginOS) **atau** Infinix/Tecno (XOS/HiOS) | Populer di segmen anggaran; sering terlewat dalam pengujian |

Aturan tambahan: mayoritas perangkat kelas menengah ke bawah; minimal **dua versi Android berbeda** di seluruh lab; perangkat dibiarkan dengan pengaturan pabrik kecuali skenario menyatakan lain. Layanan perangkat awan dapat melengkapi uji singkat, tetapi **tidak menggantikan soak**, karena soak butuh perangkat fisik yang dipegang berhari-hari.

### Gerbang G0 / GO-NO-GO (diputuskan manusia; `PRD.md` §3.2)

**GO** hanya jika **semua** berikut benar:
1. Ada masalah berulang yang nyata dari wawancara penemuan (`PRD.md` §16 & §19 #1).
2. Ada **jalur data lokal yang sah dan dapat dipelihara** untuk 3–5 wilayah pilot Indonesia, **atau** keputusan sadar untuk meluncurkan jadwal berlabel **"Dihitung"** (`ADR-0007`).
3. Strategi izin alarm **diterima Play Console** (atau jalur distribusi yang disetujui) dan memenuhi kelayakan keandalan (`PRD.md` §12: gerbang publik **≥ 98%** penerimaan pemicu dan awal pemutaran audio terpisah pada perangkat yang dinyatakan; target internal **≥ 99,5%**), pemulaian audio di Android 14/15+ berfungsi, serta deteksi *force-stop* (`UNKNOWN_AFTER_OS_RESTRICTION`) terverifikasi (`ADR-0002`).
4. **Spike B (`spikes/billing-manifest/`)** menghasilkan keputusan jalur privasi dan paywall (`ADR-0003`, `ADR-0005`).

**NO-GO atau PIVOT:** ikuti kriteria berhenti dan berputar haluan pada `PRD.md` §19.

**Keluaran wajib fase ini:** `ADR-0002`, `ADR-0003`, `ADR-0005`, `ADR-0006`, `ADR-0007` siap diputuskan; Matriks OEM v0; laporan Spike A & Spike B; log penemuan Stage 0.

> **Pemanfaatan Ramadan 2027** (sekitar 8 Februari 2027, bergantung penetapan otoritas): hasil spike dan Matriks OEM v0 diterbitkan sebagai panduan publik ("Apakah notifikasi adzanku sudah benar?" per merek) untuk merekrut peserta beta. Alpha tidak dipaksakan sebelum Ramadan 2027 (`PRD.md` §15.4 & §17).

---

## Phase 1: Bootstrap Repo Minimal & Gerbang Kepercayaan (1 minggu)

**Syarat masuk:** Gerbang G0 = GO.

### Deliverables
* `settings.gradle.kts`, `gradle/libs.versions.toml`.
* Struktur modul awal minimal sesuai `ADR-0006` & `docs/ARCHITECTURE.md` §2 (`prayer-domain` Pure Kotlin + `app` Android/Compose) — **tanpa modul kosong prematur**.
* Tugas Gradle kontrak: `verifyNoInternetPermission` *(atau kebijakan izin sesuai `ADR-0003`)*, `verifyForbiddenDependencies`, `verifyModuleBoundaries`, `verifyNoNetworkApis`.
* `gradle/verification-metadata.xml`, SBOM, generator SHA-256 artefak.
* `docs/DEPENDENCIES.md`, `docs/SOURCES.md` (kerangka).
* CI yang menjalankan semua tugas `verify*` pada setiap perubahan.
* **Pondasi build yang dapat direproduksi** (versi alat dikunci; uji reproduksi pertama).

### Gerbang
* `./gradlew assembleDebug` dan semua tugas `verify*` lulus pada kerangka minimal.
* Uji negatif: menambahkan izin terlarang, dependensi terlarang, atau impor `android.*` di `prayer-domain` **membuat CI gagal**.

---

## Phase 2: `prayer-domain` (4 sampai 6 minggu)

**Pemilik:** agen (kode dan tes) + manusia (sumber fixture dan tinjauan).

### Deliverables
* **Kontrak & semantik sumber:** `LocationBucket`, `CalculationPreset`, `ScheduleSourceType` (`RESMI`/`MASJID`/`DIHITUNG`/`MANUAL`), `PrayerTimesDay` (Imsak, Subuh, Terbit, Dhuha, Dzuhur, Ashar, Maghrib, Isya), `AlarmSlot`, `AlarmStage` (6 status bertahap `PRD.md` M3), `ClockProvider`, `TimeZoneProvider`, antarmuka platform.
* **Mesin waktu sholat:** profil hitung lokal (Kemenag, JAKIM, MWL, ISNA, Umm al-Qura, Karachi) — berlabel **"Dihitung"**, **bukan "Terverifikasi"** (`PRD.md` M2); mazhab Asr; aturan lintang tinggi; *ihtiyati/offset*.
* **Penyedia kalender Hijriah** per otoritas (antarmuka + pemuat data bertanda tangan dengan label "perkiraan" vs "resmi").
* **Kiblat:** sudut + implementasi WMM Pure Kotlin dengan masa berlaku koefisien tercatat.
* **Fixture resmi (Jalur A — bertahap sesuai pasar):**
  * **Pra-beta (Pilot Indonesia):** 3 sampai 5 wilayah pilot Indonesia.
  * **Pra-1.0 (Indonesia):** **≥ 10 kota** mencakup WIB, WITA, WIT.
  * **Pra-rilis Malaysia:** **≥ 6 kota** mencakup Semenanjung dan Borneo + kebijakan pemetaan koordinat ke zona JAKIM.
  * Cakupan waktu: lintas bulan, tahun kabisat, pergantian tahun, dan DST untuk lokasi yang relevan.

### Gerbang
* Paket sumber resmi (bila dipakai): 100% cocok persis setelah normalisasi (`PRD.md` §12).
* Fixture hitung: memenuhi toleransi spesifik metode yang didokumentasikan (hipotesis awal ≤ 1 menit pada kota uji). **Toleransi tidak dilonggarkan agar tes lulus.**
* Fixture WMM dan kiblat lulus terhadap data referensi.
* `verifyModuleBoundaries` tetap hijau (tidak ada `android.*` di `prayer-domain`).
* `docs/SOURCES.md` memuat sumber, lisensi, dan checksum setiap fixture.

---

## Phase 3: Penyimpanan Lokal & Verifikasi (`app/data`, `app/verification`) (2 sampai 3 minggu)

### Deliverables
* **Penyimpanan lokal (SQLDelight/Room/SQLite):** `Settings`, `AlarmState`, `AlarmLog`, `UserSnapshot` (sesuai `ARCHITECTURE.md` §7). **Tidak ada tabel cache hasil rumus jadwal.**
* Konfigurasi driver Android: `WAL`, `foreign_keys = ON`, `synchronous = NORMAL`.
* Ekspor/impor pengaturan sebagai berkas lokal via SAF (`PRD.md` M10; enkripsi ditunda).
* **Validator SHA-256** untuk aset audio impor; **verifikasi tanda tangan** untuk data kalender Hijriah dan paket jadwal resmi (kunci publik tertanam).
* Kebijakan retensi `AlarmLog`.

### Gerbang
* Tes migrasi skema dan *round-trip* ekspor/impor lulus 100%.
* Berkas audio/paket korup atau bertanda tangan salah **terdeteksi sebelum dipakai** dan memicu status eksplisit tanpa *crash*.
* Tidak ada jaringan pada alur ini (`verifyNoNetworkApis`).

---

## Phase 4: Lapisan Platform & Diagnostik OEM (versi produksi) (4 sampai 6 minggu)

**Syarat masuk:** `ADR-0002` berstatus *Accepted* (diputuskan manusia setelah Phase 0).

### Deliverables
* Penjadwalan alarm sesuai `ADR-0002`, rekonsiliasi saat boot/perubahan waktu/perubahan zona/perubahan status izin/aplikasi dibuka; `ForegroundService` khusus saat pemicu dengan *Audio Focus*; *fallback tone* + notifikasi; pencatatan 6-status `AlarmLog`; deteksi `UNKNOWN_AFTER_OS_RESTRICTION` saat dibuka berikutnya.
* Lokasi kasar sekali ambil (tanpa Google Play Services), sensor kompas, *deep link* ke pengaturan sistem, SAF.
* Diagnostik OEM (`PRD.md` M4): evaluasi izin, notifikasi, optimasi baterai (dengan tingkat keyakinan; status tidak diketahui tidak pernah dilabeli "sehat"), panduan per vendor berbasis Matriks OEM; "Uji adzan sekarang"; **ekspor paket diagnostik** (tanpa lokasi atau pengenal perangkat).
* Skenario uji tertulis dan templat hasil di `docs/oem-matrix/`.

### Gerbang (diisi oleh manusia pada perangkat fisik)
* **Soak 14 hari**, perangkat lab & pilot (`PRD.md` §12.1): penerimaan pemicu dan awal pemutaran audio terpisah memenuhi **gerbang publik ≥ 98%** (target internal **≥ 99,5%**), mencakup reboot, Doze, dan geser dari recents.
* Skenario: file audio hilang/korup → fallback tanpa *crash*; peringatan izin/baterai tampil jujur; perubahan zona waktu → penjadwalan ulang benar.
* Matriks OEM diperbarui dengan hasil nyata.

**Catatan untuk agen:** agen menulis kode dan skenario uji, tetapi **tidak boleh menyatakan fase ini lulus**. Hasil lab diisi manusia (`AGENTS.md` §3).

---

## Phase 5: UI Compose & Alpha Tertutup Indonesia (4 sampai 6 minggu)

### Deliverables
* **Layar inti Compose:** Jadwal & Sumber (`M2`), Kiblat (`M5`), Diagnostik Kesiapan Adzan (`M4`), Trust Center (`M7`).
* **Widget layar utama** (`M6`; tanpa layanan latar depan persisten demi hitung mundur).
* **Mode Ramadan dasar & Hijriah (`M9`):** alarm sahur/imsak, hitung mundur iftar, pilihan otoritas Hijriah dengan label "perkiraan" vs "resmi".
* **Onboarding & beralih dari aplikasi lain (`M8`):** target setup **< 2 menit**, perbandingan berdampingan dengan referensi lokal, dan daftar periksa mematikan notifikasi aplikasi lama.
* Lokalisasi Bahasa Indonesia (lalu Melayu & Inggris); aksesibilitas dasar (skala font, TalkBack).
* Halaman Data Safety yang jujur (disiapkan untuk Play).

### Gerbang
* Semua kriteria penerimaan `M1`–`M10` di `PRD.md` diverifikasi (tes, log lab, tangkapan layar).
* *Merged manifest* sesuai `ADR-0003` dan bebas `AD_ID`.
* Uji kegunaan onboarding: **≥ 80%** peserta selesai **< 2 menit** tanpa bantuan (`PRD.md` M8).
* **Alpha tertutup Indonesia siap:** 50 sampai 200 peserta di 3–5 wilayah pilot (`PRD.md` §17).

---

## Phase 6: Beta Terbuka & Matriks OEM Publik (6 sampai 8 minggu)

### Deliverables
* Distribusi beta sesuai keputusan `ADR-0005` dan kebijakan kanal.
* **Matriks OEM publik** (`docs/oem-matrix/`) dan panduan per merek ("Apakah notifikasi adzanku sudah benar?").
* Saluran kontribusi paket diagnostik sukarela; proses peninjauan kontribusi.
* Laporan keandalan, akurasi, dan privasi publik per rilis beta.
* Pendekatan institusi/masjid untuk pilot dan dukungan.

### Gerbang
* Penerimaan pemicu & awal audio memenuhi **gerbang publik ≥ 98%** pada matriks perangkat yang dinyatakan (target internal ≥ 99,5% di lab).
* Tidak ada isu kepercayaan terbuka (kebocoran izin, dependensi terlarang, klaim sumber tak berizin) pada rilis beta.
* Aktivasi, retensi D30 (≥ 25%), dan penggantian aplikasi utama (≥ 40%) memenuhi ambang `PRD.md` §12.

---

## Phase 7: Audit, Build Terverifikasi & Rilis 1.0 (4 sampai 6 minggu)

### Deliverables
* **Audit independen** (cakupan dan penyedia diputuskan manusia) + packet capture alur inti.
* **Build dapat direproduksi** dengan instruksi verifikasi publik; SBOM dan checksum setiap rilis.
* Pindaian tracker publik sebagai bukti tambahan.
* Rilis **1.0 publik** (Q3–Q4 2027) sebelum kampanye utama **Ramadan 1449** (akhir Jan 2028), diikuti ekspansi Malaysia (≥ 6 kota) sesuai kesiapan sumber JAKIM.
* Laporan akurasi dan keandalan 1.0; matriks OEM terbit.

### Gerbang 1.0 (selaras `PRD.md` §12.2 & §22)
* Audit independen & audit nol lalu lintas eksternal pada alur inti lulus tanpa temuan kritis.
* Build dapat direproduksi oleh pihak ketiga; SBOM, manifest, dan checksum tersedia.
* Seluruh kriteria "Definisi MVP Selesai" (`PRD.md` §22) terpenuhi.

---

## Setelah 1.0 (tidak dikomitmenkan)

Urutan prioritas dan syarat pembukaan (lihat PRD §6.2):
1. **v1.1:** mushaf teks berlisensi (hanya jika ADR-004 *Accepted*), iqamah masjid, persiapan Ramadan 2028.
2. **v1.2:** Mode Masjid, jalur lisensi institusi.
3. **v1.3:** Wear OS.
4. **Berikutnya:** paket murottal berlisensi (impor berkas), iOS (PRD terpisah), enkripsi cadangan.

---

## Aturan Eksekusi Bersama

1. **Jangan melompati gerbang.** UI tidak dimulai sebelum Phase 4 lulus; engine tidak dimulai sebelum Phase 0 = GO.
2. **Gerbang diputuskan manusia** bila menyangkut perangkat fisik, lisensi, atau ADR.
3. **Jika hasil lab bertentangan dengan asumsi dokumen, dokumen yang diubah**, bukan hasilnya.
4. **Setiap fase menghasilkan artefak publik atau dapat diaudit** (laporan, matriks, SBOM) yang menjadi bagian moat.
5. **Perubahan cakupan** MVP hanya lewat pembaruan PRD yang disetujui manusia.
