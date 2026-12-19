# ADR-0002: Strategi penjadwalan alarm, izin exact alarm, dan stream audio

| | |
|---|---|
| **Status** | **Pending** (diputuskan setelah Phase 0 spike) |
| **Tanggal** | 2026-12-18 |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | PRD M3, M4, §10.3, §12; Arsitektur §6; Roadmap Phase 0 dan 4; AGENTS §3 butir 4 |

## Konteks

Keandalan adzan yang terukur dan transparan adalah inti produk. Strategi penjadwalan Android menentukan keandalan, izin yang harus diminta, dan apakah aplikasi bisa dipublikasikan di Play.

Fakta platform yang diketahui (verifikasi ulang terhadap dokumentasi Android dan kebijakan Play terbaru saat spike):

* Pada Android 14 dan lebih baru, `SCHEDULE_EXACT_ALARM` ditolak secara default untuk instalasi baru; pengguna harus memberikannya lewat pengaturan sistem.
* `USE_EXACT_ALARM` diberikan otomatis saat instalasi dan tidak dapat dicabut pengguna, tetapi penggunaannya dibatasi oleh kebijakan Google Play untuk aplikasi seperti jam alarm dan kalender. Aplikasi tidak dapat menerbitkan versi dengan izin ini di manifest kecuali memenuhi syarat kebijakan.
* Terlepas dari izin, OEM agresif (Doze, penghemat baterai, *autostart*, pembersihan dari recents) dapat membunuh proses atau membatalkan alarm. *Force-stop* sejati oleh pengguna membatalkan alarm secara desain.

Hal yang **harus diverifikasi** di spike, bukan diasumsikan:
* Apakah `setAlarmClock` tidak memerlukan izin exact alarm dan bagaimana ia diperlakukan sistem dan OEM.
* Perilaku pemulaian `ForegroundService` tipe pemutaran media dari penerima alarm pada Android 14 dan versi terbaru.
* Pembatasan pemulaian layanan latar depan tertentu dari penerima `BOOT_COMPLETED` pada Android 15 dan lebih baru (kemungkinan mengharuskan reboot hanya menjadwalkan ulang alarm, bukan memutar audio).
* Penerimaan Play Console atas strategi yang dipilih.

## Opsi yang dipertimbangkan

| Opsi | Deskripsi | Risiko utama |
|---|---|---|
| **V1** | Exact alarm dengan `USE_EXACT_ALARM` | Penolakan Play atau perlunya deklarasi use case yang mungkin tidak diterima untuk aplikasi sholat |
| **V2** | Exact alarm dengan `SCHEDULE_EXACT_ALARM` + alur meminta izin ke pengguna + degradasi anggun jika dicabut | Friksi onboarding; sebagian pengguna menolak |
| **V3** | `setAlarmClock` | Muncul indikator alarm di sistem; semantik "alarm jam" mungkin tidak diinginkan; perilaku per OEM perlu diuji |
| **V4** | Alarm tidak-exact | Garis dasar saja: akan terlalu tidak akurat untuk adzan |
| **V5** | Distribusi di luar Play (F-Droid/GitHub) dengan strategi yang tidak dibatasi kebijakan Play | Menutup kanal utama; bertentangan dengan tujuan jangkauan luas |

## Kriteria keputusan

| Kriteria | Bobot | V1 | V2 | V3 | V5 |
|---|---|---|---|---|---|
| Keandalan di OEM agresif (soak) | Tinggi | *isi* | *isi* | *isi* | *isi* |
| Penerimaan Play Console | Tinggi | *isi* | *isi* | *isi* | n/a |
| Friksi pengguna (jumlah langkah onboarding) | Sedang | *isi* | *isi* | *isi* | *isi* |
| Kejujuran dan keterjelasan ke pengguna | Tinggi | *isi* | *isi* | *isi* | *isi* |
| Perilaku saat izin dicabut / OEM membatalkan | Sedang | *isi* | *isi* | *isi* | *isi* |

Hipotesis kerja (untuk dipatahkan atau dikuatkan data, **bukan keputusan**): V2 dan V3 kemungkinan layak diuji paling serius karena tidak bergantung pada pengecualian kebijakan; V1 bergantung pada hasil uji Play Console.

## Keputusan

**Belum diputuskan.** Diisi setelah Phase 0 dengan:

1. Strategi utama dan strategi cadangan.
2. Perilaku saat izin dicabut atau tidak diberikan (`AlarmStatus` dan teks diagnostik yang jujur).
3. Alur permintaan izin dan teksnya.
4. Pola penjadwalan: jendela ke depan, titik rekonsiliasi (boot, perubahan waktu/zona, perubahan status izin, aplikasi dibuka).
5. Atribut audio: penggunaan stream (alarm vs media vs notifikasi), perilaku pada mode senyap dan DND, perilaku volume, *Audio Focus*.
6. Tipe `ForegroundService` dan aturan pemulaian dari setiap pemicu.
7. Penanganan *force-stop*: deteksi saat dibuka berikutnya dan pencatatan `UNKNOWN_AFTER_OS_RESTRICTION`.

## Konsekuensi

Ditentukan setelah keputusan. Catatan pasti: strategi ini menentukan isi layar diagnostik OEM, teks onboarding, dan deklarasi manifest, sehingga mengikat Phase 4 dan Phase 5.

## Cara memverifikasi

* Gerbang G0 di `ROADMAP.md` & `PRD.md` §12: memenuhi gerbang publik **≥ 98%** (penerimaan pemicu dan awal pemutaran audio terpisah) pada matriks perangkat yang dinyatakan serta target internal **≥ 99,5%** pada soak lab (tetapkan definisi toleransi keterlambatan secara eksplisit pada hasil spike); pemulaian audio dari alarm berfungsi di Android 14/15+; *force-stop* terverifikasi; strategi diterima Play Console.
* Keputusan didasarkan pada log selisih alarm dan matriks skenario uji (Roadmap Phase 0), diarsipkan di `docs/oem-matrix/`.

## Pemicu tinjau ulang

* Perubahan perilaku alarm/layanan latar depan pada versi Android baru.
* Perubahan kebijakan Play tentang exact alarm.
* Temuan keandalan baru dari beta atau matriks OEM yang membatalkan asumsi keputusan.

## Pertanyaan terbuka

* Apakah dampak indikator alarm sistem pada `setAlarmClock` dapat diterima pengguna?
* Apakah audio adzan sebaiknya mengikuti stream alarm (tembus DND "alarm") atau media, dan bagaimana pengaturan default yang aman bagi pengguna yang tidur?
* Strategi untuk pengguna yang menolak izin sama sekali.
