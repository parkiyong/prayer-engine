# ARCHITECTURE.md

Dokumen ini adalah acuan arsitektur untuk **Trusted Prayer Companion** (repo: `prayer-engine`; MVP, Android-first, native Kotlin + Jetpack Compose sesuai usulan `ADR-0006`). Semua perubahan kode, oleh manusia maupun *coding agent*, wajib mematuhi batas modul dan gerbang verifikasi di bawah ini.

Status keputusan yang belum final ditandai **[PENDING ADR-xxxx]** dan tidak boleh diasumsikan oleh agen (lihat §10).

---

## 1. Prinsip Non-Negotiable

1. **Privasi yang dapat diperiksa.** Alur sholat inti beroperasi dengan **nol lalu lintas eksternal** (dibuktikan *packet capture* dan inspeksi *merged manifest*). Klaim tingkat izin `INTERNET` bergantung pada `ADR-0003`.
2. **Adzan adalah produknya.** Keandalan alarm dan audio lintas *skin* Android diprioritaskan di atas semua fitur lain. Risiko terbesar dikerjakan lebih dulu (Phase 0 spike), bukan terakhir.
3. **Hitung, jangan simpan cache rumus.** Jadwal sholat hasil rumus, kiblat, dan konversi Hijriah dihitung deterministik oleh domain (`prayer-domain`). Penyimpanan lokal hanya untuk pengaturan, status, log alarm (`ADR-0001`), serta paket data jadwal resmi/masjid bertanda tangan (`ADR-0007`).
4. **Deterministic Domain.** Seluruh logika astronomi, kalender, dan semantik sumber hidup di modul Pure Kotlin (`prayer-domain`) tanpa dependensi `android.*`, dengan jam dan zona waktu yang diinjeksi.
5. **Verifiable by Construction.** Build dapat direproduksi, dependensi dikunci, dan setiap rilis disertai SBOM dan *checksum*.
6. **Tidak ada telemetri tersembunyi, tidak ada kebutaan total.** Pengembang belajar dari data yang **diekspor sendiri oleh pengguna** (§8), bukan dari pengiriman otomatis.

---

## 2. Topologi Modul Gradle (Usulan Minimal `ADR-0006`)

Tidak ada modul kosong prematur. Struktur awal pasca-G0 dimulai dari batas minimal berikut dan hanya dipecah ketika kode nyata membutuhkannya:

```text
prayer-engine/
├── prayer-domain/              # Pure Kotlin (JVM): model, semantik sumber, kalkulasi sholat, kiblat/WMM, Hijriah
├── app/                        # Android + Jetpack Compose:
│   ├── ui/                     #   Layar (Jadwal, Kiblat, Diagnostik OEM, Trust Center), widget, onboarding
│   ├── data/                   #   Penyimpanan lokal (Settings, AlarmState, AlarmLog, UserSnapshot) & paket bertanda tangan
│   ├── verification/           #   Validasi SHA-256 & tanda tangan paket/aset
│   └── platform/               #   AlarmManager, ForegroundService, AudioFocus, lokasi kasar, sensor, SAF
├── build-logic/                # (Opsional jika perlu plugin terpisah) tugas verify*, SBOM & SHA-256 generator
└── docs/
    ├── PRD.md  ARCHITECTURE.md  ROADMAP.md  PATCH-PROPOSALS.md
    ├── adr/                    # Architecture Decision Records (0001..0007)
    ├── oem-matrix/             # Hasil uji per perangkat/OEM (diisi manusia)
    ├── stage-0/                # Bahan penemuan Stage 0
    ├── SOURCES.md              # Sumber data, konten, lisensi, checksum
    └── DEPENDENCIES.md         # Alasan setiap dependensi
```

---

## 3. Aturan Dependensi (default-deny)

Panah berarti "boleh bergantung pada". Apa pun yang tidak tercantum **dilarang**.

| Modul | Boleh bergantung pada | Kendala |
|---|---|---|
| `prayer-domain` | (tidak ada dependensi Android) | Pure Kotlin (JVM), tanpa `android.*`/`androidx.*`; WMM diimplementasikan sendiri |
| `app` | `prayer-domain` | Satu-satunya modul Android; memisahkan lapisan `ui`, `data`, `verification`, dan `platform` secara disiplin |

Larangan lintas modul yang berlaku sampai `ADR-0003` diputuskan: **tidak ada modul produksi yang boleh memakai API jaringan**. Tidak ada pengecualian tanpa ADR *Accepted*.

---

## 4. Kebijakan Jaringan (`ADR-0003` Accepted — Opsi D)

* Klaim "tanpa izin `INTERNET` di Play Store" dilepas. Izin `INTERNET` / `ACCESS_NETWORK_STATE` hanya boleh hadir pada manifest produksi jika dibawa secara sah oleh mekanisme pembayaran toko (`ADR-0005`) atau pembaruan paket data yang dimulai pengguna (`ADR-0007`), bukan oleh alur inti.
* **Alur sholat inti wajib nol lalu lintas eksternal** (dibuktikan *packet capture* pada instalasi bersih dan hangat).
* Aset tambahan (audio adzan/murottal, data kalender Hijriah resmi, paket jadwal) mendukung **impor berkas** (SAF atau intent berbagi) dengan verifikasi:
  1. cek SHA-256 terhadap manifest aset;
  2. untuk data kalender/jadwal resmi: verifikasi tanda tangan dengan kunci publik yang tertanam di aplikasi;
  3. tolak dan laporkan melalui status eksplisit bila gagal.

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
* **Fallback eksplisit:** berkas audio tidak valid → *fallback tone* + notifikasi persisten. Setiap tahap yang teramati dicatat di log lokal menggunakan model status bertahap `PRD.md` M3: `SCHEDULED`, `TRIGGER_RECEIVED`, `AUDIO_STARTED`, `AUDIO_FAILED`, `PERMISSION_BLOCKED`, dan `UNKNOWN_AFTER_OS_RESTRICTION`. Aplikasi tidak pernah melaporkan "adzan diputar" hanya karena `SCHEDULED`, dan status tidak diketahui tidak pernah dilabeli "sehat".
* **Komponen manifest yang diizinkan:** receiver alarm, receiver boot/timezone/time-change, receiver perubahan status izin alarm, satu `ForegroundService`. Penambahan lain butuh keputusan manusia.

---

## 7. Penyimpanan Lokal (`app/data`)

Tabel (tanpa cache hasil perhitungan rumus jadwal sholat):

* `Settings` — lokasi terpilih, preset/sumber aktif, mazhab, aturan lintang tinggi, offset manual, preferensi adzan.
* `AlarmState` — status penjadwalan terakhir dan alasan degradasi (`AlarmStatus`).
* `AlarmLog` — riwayat tahap pemicuan lokal (`SCHEDULED`, `TRIGGER_RECEIVED`, `AUDIO_STARTED`, `AUDIO_FAILED`, `PERMISSION_BLOCKED`, `UNKNOWN_AFTER_OS_RESTRICTION`) dengan batas retensi.
* `UserSnapshot` — pengaturan lokal untuk ekspor/impor berkas via SAF (tanpa enkripsi di MVP sesuai `PRD.md` M10; enkripsi ditunda pasca-MVP sesuai `ADR-0005`).
* Paket jadwal resmi/masjid bertanda tangan (jika `ADR-0007` menggunakan data resmi tersimpan; bukan cache hasil rumus).

Konfigurasi driver Android: `WAL`, `foreign_keys = ON`, `synchronous = NORMAL`. Migrasi skema wajib punya tes.

---

## 8. Verifikasi, Kepercayaan, dan Pembelajaran Tanpa Telemetri

**Gerbang otomatis (CI + DoD):** `verifyNoInternetPermission` *(atau kebijakan izin pengganti sesuai `ADR-0003`)*, `verifyForbiddenDependencies`, `verifyModuleBoundaries`, `verifyNoNetworkApis`, `gradle/verification-metadata.xml`, SBOM, dan SHA-256 artefak rilis.

**Bukti publik yang dihasilkan tiap rilis:**
* Build yang dapat direproduksi + instruksi verifikasi.
* SBOM dan *checksum* artefak.
* Hasil pemindaian *tracker* pihak ketiga (mis. Exodus Privacy) dan packet capture dari alur inti.
* Layar "Diagnostik & Privasi" (Trust Center) di aplikasi: izin yang diminta, versi aset dan *checksum*, status alarm.

**Pembelajaran tanpa telemetri otomatis:**
* Pengguna dapat **mengekspor paket diagnostik** ke berkas lokal (model perangkat, versi OS, status izin, ringkasan `AlarmLog`, tanpa lokasi dan tanpa identitas), lalu mengirimkannya sendiri bila mau (surel atau *issue* publik).
* Kontribusi ini memperkaya **`docs/oem-matrix/`**: matriks kompatibilitas OEM publik berisi perilaku per vendor/versi OS dan langkah perbaikan terverifikasi. Matriks ini juga menjadi sumber panduan di modul/paket diagnostik OEM.

---

## 9. Konten & Sumber Data

Semua sumber data dan konten dicatat di `docs/SOURCES.md` dengan: asal, lisensi, versi, *checksum*, dan siapa yang meninjau.

* **Teks Al-Qur'an:** hanya dari sumber berlisensi jelas dan dikunci dengan *checksum*; tidak diedit manual (`AGENTS.md` G6). **[PENDING ADR-0004]**
* **Audio adzan/murottal:** hanya rekaman dengan lisensi yang terdokumentasi.
* **Fixture jadwal:** dari jadwal resmi Kemenag RI (prioritas pilot) dan JAKIM, beberapa kota per otoritas (`ADR-0007`).

---

## 10. Daftar ADR

| ADR | Judul | Status |
|---|---|---|
| ADR-0001 | Tidak ada cache jadwal sholat; hitung saat dibutuhkan | **Accepted** (2026-12-19) |
| ADR-0002 | Strategi izin *exact alarm*, stream audio, dan DND | **Pending** (hasil Phase 0 spike) |
| ADR-0003 | Izin `INTERNET`, impor aset via berkas, dan kaitannya dengan paywall | **Accepted — Opsi D** (2026-12-19) |
| ADR-0004 | Cakupan konten mushaf dan lisensi sumber | **Accepted — Opsi A (MVP/1.0)** (v1.1 tetap *Pending*) |
| ADR-0005 | Model monetisasi (termasuk keputusan Play Billing) | **Pending** |
| ADR-0006 | Strategi stack (native-first vs KMP) dan struktur modul awal minimal | **Accepted** (2026-12-19) |
| ADR-0007 | Hierarki sumber data jadwal, presedensi, pelabelan, dan jalur akses resmi | **Pending** |

Hanya manusia yang mengubah status ADR menjadi *Accepted*. Hingga itu terjadi, agen memperlakukan isi ADR sebagai usulan yang harus diikuti dalam rancangan, tetapi tidak sebagai dasar untuk menambah izin atau dependensi baru.
