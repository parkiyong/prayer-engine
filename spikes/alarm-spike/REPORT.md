# REPORT.md — Spike A: Keandalan Alarm & Adzan di Perangkat Fisik

| | |
|---|---|
| **Status laporan** | **BELUM TERVERIFIKASI DI PERANGKAT FISIK** — aplikasi spike & manifest telah dibangun; seluruh hasil skenario, soak 7 hari, dan uji Play Console wajib diisi manusia |
| **Tanggal build spike** | 2026-12-19 |
| **Tujuan** | Mengumpulkan bukti empiris untuk memilih strategi penjadwalan alarm dan izin di **ADR-0002** serta menyusun **Matriks OEM v0** sebelum Gerbang G0 |
| **Keputusan ADR-0002** | **TIDAK DISIMPULKAN DI SINI** — keputusan tetap milik manusia |

---

## 1. Yang Sudah Terverifikasi (Build & Manifest Lokal)

Perintah yang dijalankan pada 2026-12-19 (`spikes/alarm-spike`, Gradle 8.8, AGP 8.5.2, Kotlin 2.0.21, `compileSdk=35`, `minSdk=24`, `targetSdk=35`):

```bash
gradle :app:assembleRelease --no-daemon
```

Status: **BUILD SUCCESSFUL** untuk seluruh 4 flavor (`v1UseExact`, `v2ScheduleExact`, `v3AlarmClock`, `v4Inexact`).

Hasil `aapt2 dump permissions` (`build-tools 35.0.0`) pada keempat APK rilis:

* **Nol `android.permission.INTERNET`**, **nol `ACCESS_NETWORK_STATE`**, **nol `AD_ID`** pada keempat flavor.
* `v1UseExact` (`dev.prayerengine.spike.alarm.v1`): `USE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `WAKE_LOCK`.
* `v2ScheduleExact` (`dev.prayerengine.spike.alarm.v2`): `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `WAKE_LOCK`.
* `v3AlarmClock` (`dev.prayerengine.spike.alarm.v3`): `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `WAKE_LOCK`.
* `v4Inexact` (`dev.prayerengine.spike.alarm.v4`): `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `WAKE_LOCK`.
* Audio uji menggunakan nada sintetis PCM (`SyntheticTonePlayer.kt`), tanpa rekaman adzan berhak cipta.
* `ReconcileReceiver` hanya menjadwalkan ulang alarm saat `BOOT_COMPLETED` / perubahan waktu / zona / izin dan tidak memulai `ForegroundService` dari `BOOT_COMPLETED`.

---

## 2. Ringkasan Hasil Uji Perangkat Fisik (Diisi Manusia)

* **Periode soak:** *(belum diisi)*
* **Perangkat lab yang diuji:** *(belum diisi — rujuk `SCENARIOS-AND-SHEET.md`)*
* **Hasil penerimaan pemicu (`TRIGGER_RECEIVED`) per varian & OEM:** *(belum diisi)*
* **Hasil awal pemutaran audio (`AUDIO_STARTED`) per varian & OEM:** *(belum diisi)*
* **Hasil perilaku `setAlarmClock` (V3) — indikator alarm sistem & penerimaan OEM:** *(belum diisi)*
* **Hasil Android 14 / 15+ (`ForegroundService` dari `AlarmReceiver` & perilaku `BOOT_COMPLETED`):** *(belum diisi)*
* **Hasil *force-stop* & deteksi `UNKNOWN_AFTER_OS_RESTRICTION`:** *(belum diisi)*
* **Hasil uji unggah Play Console (V1 vs V2 vs V3):** *(belum diisi)*

---

## 3. Pertanyaan Terbuka Menuju ADR-0002

1. Apakah strategi terpilih memenuhi gerbang publik **≥ 98%** (penerimaan pemicu dan awal audio terpisah) pada matriks perangkat yang dinyatakan?
2. Apakah perilaku `adb shell dumpsys deviceidle force-idle` dan `am set-standby-bucket` konsisten di seluruh perangkat lab?
3. Strategi stream audio mana (`USAGE_ALARM` vs `USAGE_MEDIA`) yang paling aman terhadap mode senyap/DND dan tidur pengguna?
