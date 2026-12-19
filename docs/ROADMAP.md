# ROADMAP.md — Rencana Eksekusi MVP (Risiko Terbesar Lebih Dulu)

Dokumen ini menerjemahkan `docs/PRD.md` (v2.0) dan `docs/ARCHITECTURE.md` ke urutan kerja. Berlaku bersama `AGENTS.md`.

**Prinsip urutan:** kerjakan lebih dulu hal yang paling mungkin membunuh proyek ini, bukan hal yang paling mudah. Risiko terbesar adalah **adzan tidak andal di OEM agresif** dan **kebijakan Play untuk izin alarm**. Maka Phase 0 adalah spike alarm, sebelum satu pun modul `core` ditulis.

**Asumsi jadwal (sesuaikan):** satu pengembang, paruh waktu di luar pekerjaan utama. Durasi di bawah adalah **perkiraan kalender** dan bukan komitmen. Gerbang menentukan kelanjutan, bukan tanggal.

---

## Ringkasan Fase

| Fase | Fokus | Perkiraan | Gerbang keluar |
|---|---|---|---|
| **0** | Spike alarm di perangkat fisik + uji Play Console | 3 sampai 4 minggu | **GO/NO-GO** |
| **1** | Bootstrap repo & gerbang kepercayaan | 1 sampai 2 minggu | Verifikasi otomatis lulus |
| **2** | `core:contracts` + `core:domain` | 4 sampai 6 minggu | Fixture resmi + WMM lulus |
| **3** | `core:storage` + `core:verification` | 2 sampai 3 minggu | Migrasi, impor aset, tanda tangan lulus |
| **4** | `platform/*` + diagnostik OEM (versi produksi) | 4 sampai 6 minggu | Soak 14 hari ≥ 99,5% |
| **5** | `app-android`: 4 layar + widget + Ramadan + onboarding | 4 sampai 6 minggu | Alpha tertutup siap |
| **6** | Beta terbuka & matriks OEM publik | 6 sampai 8 minggu | Metrik beta tercapai |
| **7** | Audit, build terverifikasi, rilis 1.0 | 4 sampai 6 minggu | Gerbang 1.0 PRD lulus |

Total perkiraan: **sekitar 7 sampai 10 bulan** dari awal Januari 2027, selaras dengan target 1.0 sekitar Q3 2027 di PRD. Jika durasi nyata melebihi ini, geser tanggal, bukan gerbang.

---

## Jalur Paralel (berjalan di sepanjang fase)

| Jalur | Isi | Penanggung jawab |
|---|---|---|
| **A. Sumber & Lisensi** | Kumpulkan jadwal resmi untuk fixture; catat sumber, lisensi, versi, checksum di `docs/SOURCES.md`; periksa ketentuan penggunaan data resmi; riset sumber teks Al-Qur'an untuk ADR-004 (tidak masuk MVP) | Manusia |
| **B. Laboratorium Perangkat** | Pengadaan dan pemeliharaan perangkat uji (lihat daftar di bawah); jadwal uji | Manusia |
| **C. Komunitas & Distribusi** | Terbitkan hasil spike sebagai konten; rekrut penguji beta dari komunitas OEM; siapkan repo publik matriks OEM; hubungi institusi untuk dukungan | Manusia |
| **D. Tata Kelola** | Tulis dan putuskan ADR-001 sampai ADR-005; lisensi `core`; nama produk | Manusia |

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

### Gerbang GO/NO-GO (diputuskan manusia)

**GO** hanya jika **semua** berikut benar:
1. Ada **strategi izin alarm** yang **diterima Play Console** (atau jalur distribusi alternatif yang disetujui secara sadar) dan dapat dijelaskan secara jujur kepada pengguna.
2. Pada **≥ 3 perangkat OEM agresif**, strategi terpilih mencapai **≥ 99%** keandalan (±5 detik) dalam **soak 7 hari**, dengan langkah penyiapan pengguna yang masuk akal (tidak lebih dari yang bisa dipandu wizard dalam ≤ 3 menit).
3. Pemulaian layanan audio dari alarm **berfungsi** pada Android 14 dan versi terbaru yang diuji.
4. Perilaku *force-stop* terverifikasi dan deteksi saat dibuka berikutnya berfungsi.

**NO-GO atau PIVOT:** jika kriteria 1 gagal, evaluasi strategi alternatif di ADR-002 (mis. `setAlarmClock`, distribusi di luar Play) dan kaji ulang posisi produk; jika kriteria 2 gagal walau semua strategi dicoba, wedge keandalan tidak terbukti dan PRD harus ditinjau ulang **sebelum** menulis modul lain.

**Keluaran wajib fase ini:** ADR-002 (status diajukan untuk diputuskan), Matriks OEM v0, dan laporan spike.

> **Pemanfaatan Ramadan 2027** (sekitar 8 Februari 2027, bergantung penetapan otoritas): hasil spike dan Matriks OEM v0 dapat diterbitkan sebagai panduan publik ("Adzan mati di HP kamu? Ini cara memperbaikinya per merek") untuk membangun audiens dan kontributor sebelum aplikasi ada. Rilis alpha sebelum Ramadan 2027 **bukan target** kecuali Phase 0 selesai dan Phase 2 hampir selesai pada akhir Januari. Jika tidak, lewati Ramadan 2027 dan jangan memaksakan.

---

## Phase 1: Bootstrap Repo & Gerbang Kepercayaan (1 sampai 2 minggu)

**Syarat masuk:** Phase 0 = GO.

### Deliverables
* `settings.gradle.kts`, `gradle/libs.versions.toml`, `build-logic` (convention plugins).
* Kerangka modul kosong sesuai `docs/ARCHITECTURE.md` §2: `core/{contracts,domain,storage,verification}`, `feature/*` (tanpa `quran-reader`), `platform/{alarm-android,system-android}`, `app-android`.
* Tugas Gradle kontrak: `verifyNoInternetPermission`, `verifyForbiddenDependencies`, `verifyModuleBoundaries`, `verifyNoNetworkApis`.
* `gradle/verification-metadata.xml`, SBOM, generator SHA-256 artefak.
* `docs/DEPENDENCIES.md`, `docs/SOURCES.md` (kerangka), `docs/adr/` dengan ADR-001 sampai ADR-005 (status ditandai jelas).
* CI yang menjalankan semua tugas `verify*` pada setiap perubahan.
* **Pondasi build yang dapat direproduksi** (versi alat dikunci; uji reproduksi pertama).

### Gerbang
* `./gradlew assembleDebug` dan semua tugas `verify*` lulus pada kerangka kosong.
* Uji negatif: menambahkan `INTERNET`, dependensi terlarang, atau impor lintas batas **membuat CI gagal**.

---

## Phase 2: `core:contracts` & `core:domain` (4 sampai 6 minggu)

**Pemilik:** agen (kode dan tes) + manusia (sumber fixture dan tinjauan).

### Deliverables
* **Kontrak:** `LocationBucket`, `CalculationPreset`, `PrayerTimesDay` (Imsak, Subuh, Terbit, Dhuha, Dzuhur, Ashar, Maghrib, Isya), `AlarmSlot`, `AlarmStatus`, `ClockProvider`, `TimeZoneProvider`, antarmuka platform (alarm, lokasi, sensor, intent pengaturan, SAF).
* **Mesin waktu sholat:** preset Kemenag, JAKIM (terverifikasi), MWL, ISNA, Umm al-Qura, Karachi (standar); mazhab Asr; aturan lintang tinggi; *ihtiyati/offset*.
* **Penyedia kalender Hijriah** per otoritas (antarmuka + implementasi awal), siap memuat data bertanda tangan.
* **Kiblat:** sudut + implementasi WMM Pure Kotlin dengan masa berlaku koefisien tercatat.
* **Fixture resmi (Jalur A):**
  * Indonesia: **≥ 10 kota** mencakup WIB, WITA, WIT (mis. Jakarta, Medan, Surabaya, Makassar, Jayapura, Banda Aceh, Pontianak, Denpasar, Manado, Ambon).
  * Malaysia: **≥ 6 kota** mencakup Semenanjung dan Borneo (mis. Kuala Lumpur, Johor Bahru, Kuching, Kota Kinabalu, George Town, Kota Bharu).
  * Lintang tinggi: beberapa lokasi dengan sumber otoritatif setempat untuk menguji aturan lintang tinggi.
  * Cakupan waktu: lintas bulan, tahun kabisat, pergantian tahun, dan DST untuk lokasi yang relevan.
* **Kebijakan pemetaan koordinat ke zona JAKIM** ditetapkan dari hasil fixture dan didokumentasikan.

### Gerbang
* Semua fixture di `commonTest` lulus dengan selisih **≤ 1 menit** terhadap jadwal resmi untuk preset terverifikasi. **Toleransi tidak dilonggarkan agar tes lulus.**
* Fixture WMM dan kiblat lulus terhadap data referensi.
* `verifyModuleBoundaries` tetap hijau (tidak ada `android.*` di `core`).
* `docs/SOURCES.md` memuat sumber, lisensi, dan checksum setiap fixture.
* Laporan akurasi (suite regresi) dapat diterbitkan.

---

## Phase 3: `core:storage` & `core:verification` (2 sampai 3 minggu)

### Deliverables
* **SQLDelight:** `Settings`, `AlarmState`, `AlarmLog`, `UserSnapshot` (sesuai `ARCHITECTURE.md` §7). **Tidak ada tabel cache jadwal.**
* Konfigurasi driver Android: `WAL`, `foreign_keys = ON`, `synchronous = NORMAL`.
* Ekspor/impor pengaturan sebagai JSON lokal (FR-9).
* **Validator SHA-256** untuk aset audio impor; **verifikasi tanda tangan** untuk data kalender Hijriah (kunci publik tertanam).
* Kebijakan retensi `AlarmLog`.

### Gerbang
* Tes migrasi skema dan *round-trip* ekspor/impor lulus 100%.
* Berkas audio korup atau bertanda tangan salah **terdeteksi sebelum dipakai** dan memicu status eksplisit tanpa *crash*.
* Tidak ada jaringan di modul ini (`verifyNoNetworkApis`).

---

## Phase 4: `platform/*` & Diagnostik OEM, versi produksi (4 sampai 6 minggu)

**Syarat masuk:** ADR-002 berstatus *Accepted* (diputuskan manusia setelah Phase 0).

### Deliverables
* `platform/alarm-android`: penjadwalan sesuai ADR-002, rekonsiliasi saat boot/perubahan waktu/perubahan zona/perubahan status izin/aplikasi dibuka; `ForegroundService` dengan *Audio Focus*; *fallback tone* + notifikasi persisten; pencatatan `AlarmLog`; deteksi kejadian *force-stop* saat dibuka berikutnya.
* `platform/system-android`: lokasi kasar sekali ambil (tanpa Google Play Services), sensor kompas, *deep link* ke pengaturan sistem, SAF.
* `feature/oem-diagnostics`: evaluasi izin, notifikasi, optimasi baterai, wizard per vendor berbasis Matriks OEM; "Uji adzan sekarang"; **ekspor paket diagnostik** (tanpa lokasi atau pengenal perangkat).
* Skenario uji tertulis dan templat hasil di `docs/oem-matrix/`.

### Gerbang (diisi oleh manusia pada perangkat fisik)
* **Soak 14 hari**, **≥ 4 perangkat OEM agresif**, **≥ 99,5%** adzan terpicu dalam ±5 detik, mencakup reboot, Doze, dan geser dari recents.
* Skenario: file audio hilang atau korup → fallback tanpa *crash*; peringatan optimasi baterai muncul dengan benar; perubahan zona waktu → penjadwalan ulang benar.
* Matriks OEM diperbarui dengan hasil nyata.

**Catatan untuk agen:** agen menulis kode dan skenario uji, tetapi **tidak boleh menyatakan fase ini lulus**. Hasil lab diisi manusia (`AGENTS.md` §3).

---

## Phase 5: `app-android` UI & Alpha Tertutup (4 sampai 6 minggu)

### Deliverables
* **Empat layar inti Compose:** **Jadwal & Adzan**, **Kiblat**, **Kesehatan Adzan**, **Privasi & Bukti** (Trust Center).
* **Widget layar utama** dan notifikasi persisten opsional (FR-6).
* **Mode Ramadan:** alarm sahur/imsak dan hitung mundur iftar.
* **Kalender Hijriah resmi** dengan pilihan otoritas dan label perkiraan vs resmi (FR-7).
* **Onboarding "Pindah dalam 60 Detik"** termasuk daftar periksa pindahan dan wizard OEM (FR-8).
* Lokalisasi Bahasa Indonesia, Melayu, Inggris; aksesibilitas dasar (skala font, TalkBack).
* Halaman Data Safety yang jujur dan sederhana (disiapkan untuk Play).

### Gerbang
* Semua kriteria penerimaan FR-1 sampai FR-9 di PRD diverifikasi (dengan bukti: tes, log lab, tangkapan layar).
* *Merged manifest* tanpa `INTERNET`, `ACCESS_NETWORK_STATE`, `AD_ID`.
* Onboarding dari awal hingga "adzan sehat" ≤ 3 menit pada perangkat lab (diukur oleh manusia).
* **Alpha tertutup siap:** 50 sampai 200 penguji dari komunitas OEM (rekrutmen via Jalur C).

---

## Phase 6: Beta Terbuka & Matriks OEM Publik (6 sampai 8 minggu)

### Deliverables
* Distribusi beta: F-Droid/IzzyOnDroid, GitHub, dan uji terbuka Play (sesuai keputusan ADR-005 dan kebijakan).
* **Matriks OEM publik** (`docs/oem-matrix/`) dan situs statis panduan per merek (Bahasa Indonesia dan Melayu).
* Saluran kontribusi paket diagnostik sukarela; proses peninjauan kontribusi.
* Laporan keandalan dan akurasi publik per rilis beta.
* Pendekatan institusi (masjid, lembaga) untuk pilot dan dukungan.

### Gerbang
* ≥ 90% kohort beta mencapai "adzan sehat" dalam ≤ 3 menit.
* Keandalan dari lab dan kohort sukarela konsisten dengan target (≥ 99,5% di lab).
* Matriks OEM mencakup ≥ **30 kombinasi perangkat/OS** dan ≥ **20 kontributor** (target 1.0, boleh tercapai sepanjang fase 6 sampai 7).
* Tidak ada isu kepercayaan terbuka (kebocoran izin, dependensi terlarang) pada rilis beta.

---

## Phase 7: Audit, Build Terverifikasi & Rilis 1.0 (4 sampai 6 minggu)

### Deliverables
* **Audit independen** (cakupan dan penyedia diputuskan manusia).
* **Build dapat direproduksi** dengan instruksi verifikasi publik; SBOM dan checksum setiap rilis.
* Pindaian tracker publik dan hasil packet capture alur inti sebagai bukti tambahan.
* Rilis 1.0 di Play (dan kanal lain) dengan halaman toko jujur dan terukur.
* Laporan akurasi dan keandalan 1.0; matriks OEM terbit.
* Keputusan lisensi sumber terbuka `core` diterapkan.

### Gerbang 1.0 (selaras PRD §10.2)
* Audit independen selesai tanpa temuan kritis terbuka.
* Build dapat direproduksi oleh pihak ketiga.
* Pindaian tracker bersih; tidak ada izin jaringan.
* Matriks OEM dan suite akurasi dipublikasikan.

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
