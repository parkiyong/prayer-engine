# SCENARIOS-AND-SHEET.md — Skenario & Lembar Hasil Spike A (Matriks Phase 0)

Acuan: `docs/ROADMAP.md` Phase 0, `docs/PRD.md` (v2.1) M3 & §12, `docs/adr/0002-exact-alarm-strategy.md`.

> **PERINGATAN:** Seluruh skenario di bawah **wajib dijalankan oleh manusia pada perangkat Android fisik**. Agen tidak punya perangkat fisik dan dilarang mengisi atau menyatakan hasil lulus.

---

## 1. Empat Flavor APK Spike A

Bangun semua 4 APK terpisah (masing-masing punya `applicationId` berbeda dan **tidak** saling mencemari izin `USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM`; seluruhnya **tanpa izin `INTERNET`**):

* `v1UseExact` (`dev.prayerengine.spike.alarm.v1`) — `USE_EXACT_ALARM` + `setExactAndAllowWhileIdle`
* `v2ScheduleExact` (`dev.prayerengine.spike.alarm.v2`) — `SCHEDULE_EXACT_ALARM` + alur izin + `setExactAndAllowWhileIdle`
* `v3AlarmClock` (`dev.prayerengine.spike.alarm.v3`) — `AlarmManager.setAlarmClock` (tanpa izin exact alarm)
* `v4Inexact` (`dev.prayerengine.spike.alarm.v4`) — `setAndAllowWhileIdle` (garis dasar)

---

## 2. Profil Perangkat Lab (Isi Manusia — 5 Perangkat Minimal)

| ID Lab | Peran | Produsen & Model | Skin OS | Versi Android / API | Pengaturan Pabrik? |
|---|---|---|---|---|---|
| `DEV-01` | Referensi stok (Pixel) | *isi* | Stock | *isi* | *Ya/Tidak* |
| `DEV-02` | OEM A (Xiaomi/Redmi/POCO) | *isi* | HyperOS/MIUI | *isi* | *Ya/Tidak* |
| `DEV-03` | OEM B (Samsung seri A) | *isi* | One UI | *isi* | *Ya/Tidak* |
| `DEV-04` | OEM C (Oppo/Realme) | *isi* | ColorOS/Realme UI | *isi* | *Ya/Tidak* |
| `DEV-05` | OEM D (Vivo / Infinix / Tecno) | *isi* | Funtouch/XOS/HiOS | *isi* | *Ya/Tidak* |

---

## 3. Matriks Skenario Uji (Ulangi per Perangkat & Varian)

| # | Tag Skenario | Prosedur | Periksa juga |
|---|---|---|---|
| S01 | `normal_overnight` | Jadwalkan seri 5 alarm; kunci layar semalaman (pengaturan baterai bawaan) | `TRIGGER_RECEIVED`, `AUDIO_STARTED`, `delta_ms` |
| S02 | `reboot` | Jadwalkan alarm +15 menit → reboot perangkat → jangan buka aplikasi → amati pemicu | Rekonsiliasi `BOOT_COMPLETED` berjalan tanpa crash FGS di Android 15+ |
| S03 | `doze_force_idle` | Jadwalkan alarm +5 menit → matikan layar → jalankan `adb shell dumpsys deviceidle force-idle` *(verifikasi perilaku adb pada perangkat dulu)* | `TRIGGER_RECEIVED` & `delta_ms` |
| S04 | `standby_bucket_rare` | Jalankan `adb shell am set-standby-bucket <pkg> rare` → jadwalkan alarm +10 menit | Kolom `standby_bucket` di log & ketepatan pemicu |
| S05 | `swipe_recents` | Jadwalkan alarm +5 menit → geser aplikasi keluar dari *Recents* → kunci layar | Apakah OEM membunuh proses/alarm? |
| S06 | `battery_saver_default` / `battery_unrestricted` | Bandingkan mode Penghemat Baterai aktif (default) vs pengecualian "Tanpa batasan" | Selisih `TRIGGER_RECEIVED` & `AUDIO_STARTED` |
| S07 | `vendor_settings` | Catat dampak Autostart, kunci di Recents, "Tanpa batasan" baterai per vendor; ukur waktu wizard ≤ 3 menit | Jumlah langkah nyata & keakuratan deep link |
| S08 | `dnd_silent` | Uji pada mode Normal, Getar, Senyap, dan DND (prioritas alarm vs total senyap) | Apakah nada terdengar? Catat perilaku `USAGE_ALARM` |
| S09 | `audio_interrupt` | Saat panggilan masuk, audio Bluetooth terhubung, atau media lain diputar | Perilaku `AudioFocus` & `AUDIO_STARTED`/`AUDIO_FAILED` |
| S10 | `time_tz_change` | Jadwalkan alarm → ubah jam manual atau zona waktu (mis. WIB → WITA) | `ReconcileReceiver` menjadwalkan ulang dengan benar |
| S11 | `airplane_mode` | Aktifkan Mode Pesawat penuh → jalankan beberapa alarm | Pastikan nol ketergantungan jaringan |
| S12 | `force_stop` | Jadwalkan alarm +2 menit → lakukan *Force Stop* dari Pengaturan → tunggu lewat +4 menit → buka aplikasi | Sistem membatalkan alarm (perilaku platform) & aplikasi mencatat `UNKNOWN_AFTER_OS_RESTRICTION` saat dibuka kembali |
| S13 | `fgs_from_receiver` | Amati khusus Android 14 & Android 15+: mulai `AlarmPlaybackService` dari `AlarmReceiver` saat layar mati | Tidak ada `ForegroundServiceStartNotAllowedException` |
| S14 | `soak_7d` | Jalankan ≥ 5 jadwal harian selama **≥ 7 hari berturut-turut** (termasuk min. 1 reboot & pemakaian harian normal) | Hitung rasio `TRIGGER_RECEIVED / SCHEDULED` dan `AUDIO_STARTED / SCHEDULED` secara terpisah |

---

## 4. Lembar Rekap Hasil (Diisi Manusia)

| ID Lab | Varian | Skenario | Terjadwal (N) | `TRIGGER_RECEIVED` (%) | `AUDIO_STARTED` (%) | Median / P95 `delta_ms` | `AUDIO_FAILED` | `PERMISSION_BLOCKED` | `UNKNOWN_AFTER_OS_RESTRICTION` | Catatan / Berkas Log CSV |
|---|---|---|---|---|---|---|---|---|---|---|
| `DEV-01` | V1 | `soak_7d` | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* | *tautkan CSV* |
| `DEV-01` | V2 | `soak_7d` | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* | *tautkan CSV* |
| `DEV-01` | V3 | `soak_7d` | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* | *tautkan CSV* |
| `DEV-01` | V4 | `soak_7d` | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* | *tautkan CSV* |

---

## 5. Uji Penerimaan Play Console (Diisi Manusia)

| Varian | Jalur Uji | Hasil Review Play Console | Deklarasi yang Diminta | Tanggal & Bukti |
|---|---|---|---|---|
| V1 (`USE_EXACT_ALARM`) | Internal Testing | *isi* | *isi* | *isi* |
| V2 (`SCHEDULE_EXACT_ALARM`) | Internal Testing | *isi* | *isi* | *isi* |
| V3 (`setAlarmClock`) | Internal Testing | *isi* | *isi* | *isi* |
