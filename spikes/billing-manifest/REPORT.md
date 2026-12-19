# REPORT.md — Spike B: Merged Manifest & Dependensi Play Billing

| | |
|---|---|
| **Tanggal uji build** | 2026-12-19 |
| **Tujuan** | Memverifikasi izin dan komponen yang disuntikkan oleh Google Play Billing Library ke *merged manifest* rilis dan APK rilis, sebagai masukan faktual untuk **ADR-0003** dan **ADR-0005** |
| **Lingkungan build** | Ubuntu 24.04, OpenJDK 21.0.13, Gradle 8.8, AGP `8.5.2`, Kotlin `2.3.0`, Android SDK `compileSdk=35`, `minSdk=24`, `targetSdk=35`, `build-tools 35.0.0` |
| **Library diuji** | `com.android.billingclient:billing-ktx:9.2.1` (versi stabil terbaru pada Google Maven per 2026-12-19; dicek langsung dari `dl.google.com/dl/android/maven2/com/android/billingclient/billing-ktx/maven-metadata.xml`) |
| **Keputusan ADR-0003** | **TIDAK DISIMPULKAN DI SINI** — keputusan tetap milik manusia |

---

## 1. Ringkasan Temuan Terverifikasi (Build & Manifest)

Pada aplikasi Android kosong yang **tidak** mendeklarasikan `INTERNET` atau `ACCESS_NETWORK_STATE` dan **hanya** bergantung pada `com.android.billingclient:billing-ktx:9.2.1`:

1. **Klaim "Play Billing hanya menambah `com.android.vending.BILLING`" TERBANTAHKAN pada konfigurasi standar `billing-ktx:9.2.1`.**
2. Baik *merged manifest* rilis (`:app:processReleaseMainManifest`) maupun APK rilis (`aapt2 dump permissions`) **mengandung `android.permission.INTERNET` dan `android.permission.ACCESS_NETWORK_STATE`**.
3. Sumber penyuntikan izin jaringan berasal dari dependensi transitif **`com.google.android.datatransport:transport-backend-cct:3.1.8`** (dan `transport-runtime:3.1.8`), yaitu komponen transport/logging Google yang ditarik oleh `com.android.billingclient:billing:9.2.1`.
4. `billing:9.2.1` juga menarik secara transitif **`com.google.android.gms:play-services-location:19.0.0`** dan **`play-services-places-placereport:17.0.0`** (bersama `play-services-base:18.5.0`, `play-services-basement:18.9.0`, `play-services-tasks:18.2.0`), yang relevan untuk audit `AGENTS.md` G1 dan SBOM.

---

## 2. Perintah Verifikasi yang Dijalankan

```bash
cd spikes/billing-manifest
gradle :app:processReleaseMainManifest :app:assembleRelease --no-daemon
/opt/android-sdk/build-tools/35.0.0/aapt2 dump permissions app/build/outputs/apk/release/app-release-unsigned.apk
gradle :app:dependencies --configuration releaseRuntimeClasspath --no-daemon -q
```

Status build: **BUILD SUCCESSFUL** (exit code 0).

---

## 3. Daftar Izin di APK Rilis (Terverifikasi `aapt2 dump permissions`)

```text
package: dev.prayerengine.spike.billing
uses-permission: name='com.android.vending.BILLING'
permission: dev.prayerengine.spike.billing.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION
uses-permission: name='dev.prayerengine.spike.billing.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION'
uses-permission: name='android.permission.ACCESS_NETWORK_STATE'
uses-permission: name='android.permission.INTERNET'
```

### Asal-usul tiap izin (dari `app/build/outputs/logs/manifest-merger-release-report.txt`)

| Izin | Sumber penyuntik |
|---|---|
| `com.android.vending.BILLING` | `com.android.billingclient:billing-ktx:9.2.1` & `billing:9.2.1` |
| `android.permission.INTERNET` | `com.google.android.datatransport:transport-backend-cct:3.1.8` (transitif dari `billing:9.2.1`) |
| `android.permission.ACCESS_NETWORK_STATE` | `com.google.android.datatransport:transport-backend-cct:3.1.8` & `transport-runtime:3.1.8` (transitif dari `billing:9.2.1`) |
| `*.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (`signature`) | `androidx.core:core:1.15.0` (transitif dari `billing:9.2.1`) |

---

## 4. Komponen & Query yang Disuntikkan ke Merged Manifest Rilis

| Elemen Manifest | Nama | Sumber |
|---|---|---|
| `<queries>` | `com.android.vending.billing.InAppBillingService.BIND` | `billing:9.2.1` |
| `<queries>` | `com.google.android.apps.play.billingtestcompanion.BillingOverrideService.BIND` | `billing:9.2.1` |
| `<meta-data>` | `com.google.android.play.billingclient.version = 9.2.1` | `billing:9.2.1` |
| `<activity>` | `com.android.billingclient.api.ProxyBillingActivity` (`exported=false`) | `billing:9.2.1` |
| `<activity>` | `com.android.billingclient.api.ProxyBillingActivityV2` (`exported=false`) | `billing:9.2.1` |
| `<activity>` | `com.google.android.gms.common.api.GoogleApiActivity` (`exported=false`) | `play-services-base:18.5.0` |
| `<meta-data>` | `com.google.android.gms.version` | `play-services-basement:18.9.0` |
| `<service>` | `com.google.android.datatransport.runtime.backends.TransportBackendDiscovery` (`CctBackendFactory`) | `transport-backend-cct:3.1.8` |
| `<service>` | `com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService` (`BIND_JOB_SERVICE`) | `transport-runtime:3.1.8` |
| `<receiver>` | `com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver` | `transport-runtime:3.1.8` |
| `<provider>` | `androidx.startup.InitializationProvider` | `startup-runtime:1.1.1` |
| `<receiver>` | `androidx.profileinstaller.ProfileInstallReceiver` (`exported=true`, `permission=DUMP`) | `profileinstaller:1.3.0` |

---

## 5. Dependensi Transitif Signifikan (`releaseRuntimeClasspath`)

* `com.android.billingclient:billing:9.2.1`
* `com.google.android.datatransport:transport-api:3.0.0`, `transport-runtime:3.1.8`, `transport-backend-cct:3.1.8`
* `com.google.firebase:firebase-encoders:17.0.0`, `firebase-encoders-json:18.0.0`, `firebase-encoders-proto:16.0.0`
* `com.google.android.gms:play-services-base:18.5.0`, `play-services-basement:18.9.0`, `play-services-tasks:18.2.0`
* `com.google.android.gms:play-services-location:19.0.0`, `play-services-places-placereport:17.0.0`
* `androidx.core:core:1.15.0`, `androidx.activity:activity:1.2.3`, `androidx.fragment:fragment:1.1.0`, `androidx.lifecycle:*:2.6.2`, `androidx.profileinstaller:1.3.0`

---

## 6. Hal yang Belum Terjawab / Membutuhkan Manusia

1. **Eksperimen penghapusan izin (`tools:node="remove"`):** Belum diuji apakah menghapus `INTERNET` dan `ACCESS_NETWORK_STATE` lewat `tools:node="remove"` di manifest (sambil tetap memakai `billing-ktx:9.2.1`) menyebabkan `SecurityException`/crash di runtime (mis. dari `datatransport` internal) atau tetap mengizinkan alur beli IPC ke aplikasi Play Store berjalan normal. Ini hanya dapat dibuktikan di **perangkat Android fisik** via jalur uji internal Play Console.
2. **Alur pembelian nyata & perilaku offline (`TEST-CHECKLIST.md` B1–B8):** Belum dijalankan pada perangkat fisik dengan akun penguji lisensi (koneksi, pembelian, `acknowledgePurchase`, `queryPurchasesAsync` di mode pesawat, setelah reboot, dan setelah instal ulang).
3. **Packet capture runtime:** Belum diukur apakah `com.google.android.datatransport` di dalam `billing:9.2.1` mengirim lalu lintas telemetri keluar saat `BillingClient` dipakai (atau bahkan saat aplikasi hanya dibuka).
4. **Kebijakan Google Play untuk alternatif Opsi B (aplikasi kunci berbayar terpisah) dan M5 (tautan donasi eksternal):** Perlu diverifikasi manusia terhadap kebijakan Play terkini.

---

## 7. Hasil Uji Perangkat Fisik (Diisi Manusia)

* **Tanggal uji:** *(belum diisi)*
* **Perangkat & versi Android:** *(belum diisi)*
* **Ringkasan hasil B1–B9 (`TEST-CHECKLIST.md`):** *(belum diisi)*
