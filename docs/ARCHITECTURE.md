# ARCHITECTURE.md

Dokumen ini adalah *source of truth* arsitektur untuk **Verified Zero-Telemetry Prayer & Qibla Engine** (MVP, Android-first, KMP untuk core). Semua perubahan kode, oleh manusia maupun *coding agent*, wajib mematuhi batas modul dan gerbang verifikasi di bawah ini.

Status keputusan yang belum final ditandai **[PENDING ADR-xxx]** dan tidak boleh diasumsikan oleh agen (lihat §10).

---

## 1. Prinsip Non-Negotiable

1. **Privasi yang terverifikasi dalam 1 detik.** Aplikasi tidak mendeklarasikan izin `INTERNET`. Klaim ini bisa dilihat siapa pun di halaman izin Play Store tanpa membaca kode.
2. **Adzan adalah produknya.** Keandalan alarm dan audio lintas *skin* Android diprioritaskan di atas semua fitur lain. Risiko terbesar dikerjakan lebih dulu (Phase 0 spike), bukan terakhir.
3. **Hitung, jangan simpan.** Jadwal sholat, kiblat, dan konversi Hijriah dihitung deterministik oleh `core:domain`. Penyimpanan hanya untuk pengaturan, status, dan log alarm (ADR-001).
4. **Deterministic Core.** Seluruh logika astronomi, kalender, dan validasi *checksum* hidup di `commonMain` tanpa dependensi `android.*`, dengan jam dan zona waktu yang diinjeksi.
5. **Verifiable by Construction.** Build dapat direproduksi, dependensi dikunci, dan setiap rilis disertai SBOM dan *checksum*.
6. **Tidak ada telemetri tersembunyi, tidak ada kebutaan total.** Pengembang belajar dari data yang **diekspor sendiri oleh pengguna** (§8), bukan dari pengiriman otomatis.

---

## 2. Topologi Modul Gradle

```text
prayer-engine/
├── build-logic/                # Convention plugins, verify* tasks, SBOM & SHA-256 generator
├── core/
│   ├── contracts/              # Model data, interface platform, error types (Pure Kotlin)
│   ├── domain/                 # Waktu sholat, kiblat, WMM, kalender Hijriah (Pure Kotlin)
│   ├── storage/                # SQLDelight: pengaturan, status & log alarm, snapshot pengguna
│   └── verification/           # Validator SHA-256 / tanda tangan untuk aset & data impor (Pure Kotlin)
├── feature/
│   ├── prayer-schedule/        # State jadwal harian, preset lokasi, imsak/sahur
│   ├── qibla/                  # State kompas & indikator kalibrasi
│   ├── quran-reader/           # [PENDING ADR-004] Indeks mushaf lokal & bookmark
│   └── oem-diagnostics/        # Evaluasi izin, battery optimization, panduan per-vendor
├── platform/
│   ├── alarm-android/          # androidMain only: penjadwalan alarm, ForegroundService, AudioFocus
│   └── system-android/         # androidMain only: lokasi kasar, sensor, deep link pengaturan, SAF
├── app-android/                # UI Compose, DI wiring, widget, Data Safety manifest
└── docs/
    ├── PRD.md  ARCHITECTURE.md  ROADMAP.md
    ├── adr/                    # Architecture Decision Records
    ├── oem-matrix/             # Hasil uji per perangkat/OEM (diisi manusia)
    ├── SOURCES.md              # Sumber data, konten, lisensi, checksum
    └── DEPENDENCIES.md         # Alasan setiap dependensi
```

---

## 3. Aturan Dependensi (default-deny)

Panah berarti "boleh bergantung pada". Apa pun yang tidak tercantum **dilarang**.

| Modul | Boleh bergantung pada | Kendala |
|---|---|---|
| `core:contracts` | (tidak ada) | Pure Kotlin, tanpa `android.*`/`androidx.*` |
| `core:domain` | `core:contracts` | Pure Kotlin; WMM diimplementasikan sendiri |
| `core:verification` | `core:contracts` | Pure Kotlin |
| `core:storage` | `core:contracts` | SQLDelight; tanpa jaringan |
| `feature/*` | `core:contracts`, `core:domain`, `core:storage`, `core:verification` | **Tidak** boleh mengimpor `platform/*` |
| `platform/*` | `core:contracts` (+ `core:storage` bila perlu) | `androidMain` saja; mengimplementasikan antarmuka di `contracts` |
| `app-android` | semua modul | Satu-satunya tempat DI wiring dan UI |

Larangan lintas modul yang berlaku semua: **tidak ada modul yang boleh memakai API jaringan**. Tidak ada pengecualian tanpa ADR *Accepted*.

---

## 4. Kebijakan Jaringan

* `INTERNET` dan `ACCESS_NETWORK_STATE` **tidak** dideklarasikan di manifest mana pun (ADR-003).
* Aset tambahan (audio adzan/murottal, data kalender Hijriah resmi) masuk lewat **impor berkas** (SAF atau intent berbagi dari peramban/berkas), lalu melewati `core:verification`:
  1. cek SHA-256 terhadap manifest aset;
  2. untuk data kalender: verifikasi tanda tangan dengan kunci publik yang tertanam di aplikasi;
  3. tolak dan laporkan melalui status eksplisit bila gagal.
* Distribusi aset dilakukan di luar aplikasi (mis. halaman rilis proyek). Aplikasi tidak pernah mengunduh sendiri.
* Pembaruan data kalender Hijriah mengikuti rilis aplikasi atau impor berkas bertanda tangan.

---

## 5. Domain (`core:domain`)

* **Masukan:** koordinat, tanggal, zona waktu (diinjeksi), `CalculationPreset`, mazhab Asr (Syafi'i/Hanafi), aturan lintang tinggi (angle-based, 1/7 malam, tengah malam), *ihtiyati/offset* per waktu.
* **Keluaran `PrayerTimesDay`:** Imsak, Subuh (Fajr), Terbit, Dhuha, Dzuhur, Ashar, Maghrib, Isya.
* **Preset awal:** Kemenag RI, JAKIM Malaysia, MWL, ISNA, Umm al-Qura, Karachi.
* **JAKIM:** otoritas ini menerbitkan jadwal per zona. Kebijakan pemetaan koordinat ke zona (ikuti zona resmi atau koordinat) diputuskan lewat fixture lintas kota; sampai itu diputuskan, jangan mengasumsikan hasil koordinat cocok dengan tabel zona.
* **Kalender Hijriah:** penyedia per otoritas (mis. Kemenag/MABIMS, JAKIM, Umm al-Qura). Awal bulan berbeda antar-otoritas, jadi data resmi dimuat dari berkas bertanda tangan (§4), bukan sekadar *offset* manual. *Offset* manual tetap tersedia sebagai penyesuaian pengguna.
* **Kiblat:** sudut dari koordinat; deklinasi magnetik dari implementasi WMM sendiri dengan koefisien yang masa berlakunya tercatat di `docs/SOURCES.md`.
* **Jam dan zona waktu:** hanya lewat `ClockProvider` dan `TimeZoneProvider`.

---

## 6. Alarm & Adzan (`platform:alarm-android`)

Ini modul paling berisiko. Rancangannya ditetapkan oleh hasil **Phase 0 spike** pada perangkat fisik.

* **Strategi izin penjadwalan [PENDING ADR-002]:** Pada Android 14+, `SCHEDULE_EXACT_ALARM` ditolak secara default untuk instalasi baru, dan `USE_EXACT_ALARM` dibatasi kebijakan Google Play. Kandidat: (a) `USE_EXACT_ALARM` dengan deklarasi use case di Play Console, (b) `SCHEDULE_EXACT_ALARM` yang diminta ke pengguna beserta degradasi anggun, (c) `setAlarmClock`. Keputusan diambil setelah menguji penerimaan Play Console dan perilaku di perangkat nyata.
* **Pola penjadwalan:** jadwalkan alarm berikutnya (jendela kecil ke depan), hitung ulang dari `core:domain` saat setiap alarm berbunyi, saat boot, saat perubahan zona waktu/jam, saat status izin berubah, dan saat aplikasi dibuka. Rekonsiliasi memakai perhitungan baru, bukan baris cache.
* **Audio:** `ForegroundService` dengan tipe sesuai pemutaran media, *Audio Focus*, dan strategi stream/DND yang diputuskan di ADR-002. Verifikasi di spike bahwa memulai layanan dari penerima alarm diizinkan di Android 14+ dan di versi terbaru.
* **Fallback eksplisit:** berkas audio tidak valid → *fallback tone* + notifikasi persisten. Setiap pemicuan dicatat di log lokal dengan status `OK`, `FALLBACK_TONE`, atau `MISSED_OEM`.
* **Komponen manifest yang diizinkan:** receiver alarm, receiver boot/timezone/time-change, receiver perubahan status izin alarm, satu `ForegroundService`. Penambahan lain butuh keputusan manusia.

---

## 7. Penyimpanan (`core:storage`, SQLDelight)

Tabel (tanpa cache jadwal sholat):

* `Settings` — lokasi terpilih, preset, mazhab, aturan lintang tinggi, offset, preferensi adzan.
* `AlarmState` — status penjadwalan terakhir dan alasan degradasi (`AlarmStatus`).
* `AlarmLog` — riwayat pemicuan lokal (`OK`/`FALLBACK_TONE`/`MISSED_OEM`) dengan batas retensi.
* `UserSnapshot` — bookmark dan preferensi untuk ekspor/impor berkas terenkripsi milik pengguna.

Konfigurasi driver Android: `WAL`, `foreign_keys = ON`, `synchronous = NORMAL`. Migrasi skema wajib punya tes.

---

## 8. Verifikasi, Kepercayaan, dan Pembelajaran Tanpa Telemetri

**Gerbang otomatis (CI + DoD):** `verifyNoInternetPermission`, `verifyForbiddenDependencies`, `verifyModuleBoundaries`, `verifyNoNetworkApis`, `gradle/verification-metadata.xml`, SBOM, dan SHA-256 artefak rilis.

**Bukti publik yang dihasilkan tiap rilis:**
* Build yang dapat direproduksi + instruksi verifikasi.
* SBOM dan *checksum* artefak.
* Hasil pemindaian *tracker* pihak ketiga (mis. Exodus Privacy) dan packet capture dari alur inti.
* Layar "Diagnostik & Privasi" di aplikasi: izin yang diminta (tanpa jaringan), versi aset dan *checksum*, status alarm.

**Pembelajaran tanpa telemetri otomatis:**
* Pengguna dapat **mengekspor paket diagnostik** ke berkas lokal (model perangkat, versi OS, status izin, ringkasan `AlarmLog`, tanpa lokasi dan tanpa identitas), lalu mengirimkannya sendiri bila mau (surel atau *issue* publik).
* Kontribusi ini memperkaya **`docs/oem-matrix/`**: matriks kompatibilitas OEM publik berisi perilaku per vendor/versi OS dan langkah perbaikan terverifikasi. Matriks ini juga menjadi sumber panduan di `feature/oem-diagnostics`.

---

## 9. Konten & Sumber Data

Semua sumber data dan konten dicatat di `docs/SOURCES.md` dengan: asal, lisensi, versi, *checksum*, dan siapa yang meninjau.

* **Teks Al-Qur'an:** hanya dari sumber berlisensi jelas dan dikunci dengan *checksum*; tidak diedit manual (AGENTS.md G6). **[PENDING ADR-004]**
* **Audio adzan/murottal:** hanya rekaman dengan lisensi yang terdokumentasi.
* **Fixture jadwal:** dari jadwal resmi Kemenag RI dan JAKIM, beberapa kota per otoritas.

---

## 10. Daftar ADR

| ADR | Judul | Status |
|---|---|---|
| ADR-001 | Tidak ada cache jadwal sholat; hitung saat dibutuhkan | **Proposed** |
| ADR-002 | Strategi izin *exact alarm*, stream audio, dan DND | **Pending** (hasil Phase 0 spike) |
| ADR-003 | Tanpa izin `INTERNET`; impor aset via berkas | **Proposed** |
| ADR-004 | Cakupan konten mushaf dan lisensi sumber | **Pending** |
| ADR-005 | Model monetisasi (termasuk keputusan Play Billing) | **Pending** |

Hanya manusia yang mengubah status ADR menjadi *Accepted*. Hingga itu terjadi, agen memperlakukan isi ADR sebagai usulan yang harus diikuti dalam rancangan, tetapi tidak sebagai dasar untuk menambah izin atau dependensi baru.
