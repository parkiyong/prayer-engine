# HANDOVER — Trusted Prayer Companion (repo: `prayer-engine`) → antigravity

Dibuat: 18 Desember 2026. Penulis: sesi Claude (chat) bersama pemilik produk. Pembaca: sesi Claude Code yang akan bekerja di repo.

---

## 0. Cara memakai

1. Letakkan berkas sesuai peta di §2.
2. Buka Claude Code di akar repo.
3. Tempel **prompt awal** di §11. Sesi pertama bersifat **membaca, merangkum, dan mengusulkan**. Jangan langsung menulis kode.

---

## 1. Konteks singkat

* **Produk:** aplikasi Android untuk jadwal sholat, adzan, dan kiblat yang tepercaya, dimulai dari Indonesia (3 sampai 5 wilayah pilot), lalu Malaysia. Nama kerja TBD; repo `prayer-engine`.
* **Ambisi pemilik:** menggantikan Muslim Pro. Strategi: menang di satu alur harian yang menuntut kepercayaan (jadwal dan adzan), buktikan, lalu perluas. MVP sengaja sempit.
* **Wedge bukan "tanpa iklan/privasi"** (sudah diduduki Pillars, Salam App, Al-Islam). Wedge adalah **bukti**: sumber waktu sholat yang jelas dan berlabel jujur, adzan yang diuji di perangkat nyata dengan diagnostik jujur, dan privasi yang dapat diperiksa.
* **Pemilik:** Widi, engineer solo di luar pekerjaan utamanya (paruh waktu). Ini membatasi kapasitas; usulan yang menambah cakupan harus dibenarkan.
* **Monetisasi:** pemilik menyatakan akan memakai **paywall**. Detail dan mekanisme belum diputuskan (ADR-0005, ADR-0003).
* **Tanggal penting:** Ramadan 1448 diperkirakan sekitar 8 Februari 2027 (penetapan resmi masing-masing otoritas). Ramadan 1449 sekitar akhir Januari 2028 adalah target kampanye utama.

---

## 2. Peta dokumen dan lokasi di repo

| Berkas sumber | Letakkan di | Status |
|---|---|---|
| `PRD-2.1.md` | `docs/PRD.md` | **Otoritas produk saat ini.** Draf, belum disetujui untuk implementasi penuh |
| `PRD.md` (versi 2.0 lama) | `docs/archive/PRD-2.0.md` | **Usang**, hanya arsip |
| `PRD-v2.md` (draf strategis milik pemilik) | `docs/inputs/PRD-strategic-draft.md` | Input; telah digabung ke PRD 2.1 (dilewati atas keputusan pemilik pada 2026-12-19) |
| `AGENTS.md` | `AGENTS.md` (akar) | Kontrak agen. **Sebagian usang** (lihat §6) |
| `CLAUDE.md` | `CLAUDE.md` (akar) | Penunjuk ke `AGENTS.md` dan aturan sesi ini |
| `ARCHITECTURE.md` | `docs/ARCHITECTURE.md` | **Sebagian usang** |
| `ROADMAP.md` | `docs/ROADMAP.md` | **Sebagian usang** |
| `adr/README.md`, `adr/0001` sampai `0005` | `docs/adr/` | 0001 Proposed; 0002, 0003, 0004, 0005 Pending |
| `HANDOVER.md` | `docs/HANDOVER.md` | Berkas ini |

**Urutan otoritas bila dokumen bertentangan:** guardrail di `AGENTS.md` yang tidak terdampak keputusan baru > ADR berstatus *Accepted* > `docs/PRD.md` (2.1) > `docs/ARCHITECTURE.md` > `docs/ROADMAP.md`. Karena beberapa bagian sudah usang, **jangan memilih sendiri; laporkan pertentangan**.

---

## 3. Keputusan

### Ditetapkan pemilik produk
* Ambisi menggantikan Muslim Pro.
* Paywall akan dipakai (arah, bukan detail).
* Inti jadwal/adzan tidak berbayar dan tanpa iklan (prinsip di PRD 2.1; dipertahankan kecuali pemilik mengubahnya).

### Diusulkan di PRD 2.1 (menunggu persetujuan manusia)
* Indonesia dulu, Malaysia kemudian.
* Native Kotlin + Compose dulu; KMP hanya bila terbukti bermanfaat (ADR-0006, belum ditulis).
* Struktur modul minimal, tanpa modul kosong prematur.
* Jadwal berlabel jenis sumber (Resmi / Masjid / Dihitung / Manual); tidak ada lencana "Terverifikasi" untuk hasil hitung.
* Model status adzan bertahap (`SCHEDULED`, `TRIGGER_RECEIVED`, `AUDIO_STARTED`, `AUDIO_FAILED`, `PERMISSION_BLOCKED`, `UNKNOWN_AFTER_OS_RESTRICTION`).
* Gerbang keandalan publik ≥ 98% (pemicu dan audio) pada matriks perangkat yang dinyatakan; target internal ≥ 99,5%.
* Stage 0 penemuan berjalan paralel dengan spike teknis.

### Belum diputuskan (jangan diasumsikan)
ADR-0002 (strategi alarm dan izin), ADR-0003 (izin `INTERNET` vs paywall), ADR-0004 (konten Quran), ADR-0005 (model bisnis), ADR-0006 (stack), ADR-0007 (sumber data dan presedensi; belum ditulis). Juga: akses data resmi Kemenag/JAKIM, nama produk, wilayah pilot, model perangkat lab.

---

## 4. Batas wewenang Claude Code

**Boleh dan diharapkan:** membaca dokumen, menemukan pertentangan, menulis draf dokumen yang diminta, membuat kode spike sekali pakai, menulis tes dan skrip verifikasi, menyiapkan templat (log uji, panduan wawancara, lembar kode ulasan), menjalankan build dan tes lokal.

**Harus berhenti dan bertanya:** menerima/mengubah status ADR; menambah izin Android, komponen manifest, atau dependensi di luar spike; memilih sumber konten atau lisensi; mengubah cakupan MVP; memulai modul produksi sebelum G0.

**Tidak boleh:**
* Menyatakan uji perangkat/OEM **lulus** (tidak punya perangkat fisik; hasil diisi manusia).
* Mengetik, mengedit, atau "memperbaiki" teks Al-Qur'an.
* Memakai API/scraper tak resmi sebagai sumber produksi tanpa hak yang jelas; jangan menyebut jadwal "resmi" atau "terverifikasi" tanpa dasar.
* Menambah SDK iklan, analitik, atribusi, atau pelapor *crash* jarak jauh.
* Menyetel toleransi tes agar lulus.
* Menulis `INTERNET`/`ACCESS_NETWORK_STATE` ke aplikasi produksi tanpa ADR-0003 diputuskan.

---

## 5. Prinsip kerja yang tidak boleh bergeser

* **Honesty:** laporkan hanya yang teramati. Jangan klaim "adzan diputar" karena alarm terjadwal. Status tidak diketahui tidak pernah "sehat".
* **Sumber sebelum kemudahan:** setiap jadwal membawa asal dan jenis sumber.
* **Tanpa klaim berlebihan:** hindari "100% akurat", "tidak pernah terlewat", "bekerja di semua perangkat".
* **Bukti, bukan janji:** klaim privasi dan keandalan harus punya prosedur verifikasi yang dapat diulang.
* **Cakupan kecil:** kapasitas satu orang paruh waktu.

---

## 6. Ketidaksinkronan dokumen yang diketahui (jangan diperbaiki diam-diam)

| Dokumen | Bagian | Masalah terhadap PRD 2.1 |
|---|---|---|
| `AGENTS.md` | §1 | Mengunci KMP; PRD 2.1 mengusulkan native-first (ADR-0006) |
| `AGENTS.md` | G2 | Melarang `INTERNET` secara mutlak; bergantung ADR-0003 (paywall) |
| `AGENTS.md` | G3 | Daftar modul `core:*` mengikuti topologi lama |
| `AGENTS.md` | G1 | Larangan Google Play Services tegas; Play Billing adalah komponen Google (ADR-0005) |
| `docs/ARCHITECTURE.md` | §2 | Topologi KMP lengkap dengan modul kosong; PRD 2.1 meminta struktur minimal |
| `docs/ARCHITECTURE.md` | §4 | Kebijakan jaringan mutlak tanpa `INTERNET` |
| `docs/ARCHITECTURE.md` | §6 dan §7 | Status `OK`/`FALLBACK_TONE`/`MISSED_OEM`; PRD 2.1 memakai model status baru |
| `docs/ROADMAP.md` | Semua | Tanpa Stage 0 penemuan; Phase 1 membuat kerangka modul kosong; target 99,5% sebagai gerbang; Indonesia+Malaysia bersamaan |
| `docs/adr/README.md` dan 0003, 0005 | Indeks | Perlu ADR-0006 dan ADR-0007 |
| PRD 2.1 | M2 | Tidak ada lencana "Terverifikasi" untuk hasil hitung; dokumen lain masih memakainya |

Tugas T1 (§8) menangani ini lewat **usulan tambalan untuk disetujui**, bukan perubahan langsung.

---

## 7. Hal yang belum terverifikasi (periksa sebelum mengandalkan)

| Klaim | Cara memeriksa |
|---|---|
| Play Billing hanya menambah `com.android.vending.BILLING` dan tidak menambah `INTERNET`/`ACCESS_NETWORK_STATE` | **Spike B** |
| Alur beli Play berfungsi tanpa `INTERNET` di manifest aplikasi | Spike B di perangkat nyata dengan akun penguji lisensi |
| `setAlarmClock` tidak memerlukan izin exact alarm dan perilakunya di OEM | Spike A |
| Pembatasan pemulaian layanan latar depan tertentu dari `BOOT_COMPLETED` di Android 15 ke atas | Dokumentasi Android + Spike A |
| Kebijakan Play untuk `USE_EXACT_ALARM`, aplikasi kunci berbayar, dan tautan donasi | Baca kebijakan Play terkini; uji unggah ke jalur uji internal |
| Proses token API Kemenag SIHAT dan syarat penggunaan data | Manusia: pengajuan resmi dan korespondensi |
| Angka Muslim Pro di Play (100M+, ±1,9 juta ulasan, 4,4), serta angka Pillars/Salam di Android | Cek listing Play terkini |
| Perilaku `adb` seperti `dumpsys deviceidle force-idle` dan `am set-standby-bucket` | Coba di perangkat lab sebelum dijadikan prosedur baku |
| Pustaka kripto KMP/JVM untuk SHA-256 dan tanda tangan yang lolos G5 | Evaluasi minimal sebelum dipilih |

---

## 8. Tugas berurutan

### T0 — Pasang dokumen dan baca
* Tempatkan berkas (§2). Pastikan `CLAUDE.md` terbaca di sesi baru.
* Baca semua dokumen. Keluarkan **ringkasan pemahaman** dan **daftar pertentangan tambahan** yang kamu temukan di luar §6.
* **Keluaran:** pesan ringkas. Tidak ada kode.

### T1 — Usulan penyelarasan dokumen (docs-only, perlu persetujuan)
* Buat `docs/PATCH-PROPOSALS.md`: untuk setiap baris di §6, tuliskan teks lama, teks usulan, dan alasan. Jangan menerapkan sebelum disetujui.
* Tulis draf **ADR-0006** (stack: native-first vs KMP; struktur modul awal minimal) dan **ADR-0007** (sumber data: hierarki, presedensi, aturan label, jalur akses, syarat redistribusi, perantara bila ada). Status **Proposed** atau **Pending**, sesuai format `docs/adr/README.md`.
* **Gerbang:** persetujuan manusia sebelum tambalan diterapkan.

### T2 — Spike B: manifest dan alur Play Billing (±0,5 sampai 1 hari)
* Lokasi: `spikes/billing-manifest/` (proyek terpisah, tidak termasuk build utama).
* Langkah:
  1. Modul Android kosong; tambahkan Play Billing Library stabil terbaru (periksa versi terbaru dari repositori resmi, jangan dari ingatan).
  2. Hasilkan *merged manifest* rilis; daftar semua izin dan komponen yang ditambahkan library (mis. `./gradlew :app:processReleaseMainManifest`, atau `aapt2 dump permissions` pada APK rilis).
  3. Siapkan kode alur beli dasar dan daftar periksa uji untuk **manusia** (akun penguji lisensi, jalur uji internal, perilaku offline `queryPurchases`).
  4. Tulis `spikes/billing-manifest/REPORT.md` berisi izin yang ditemukan, versi library, dan hal yang belum terjawab.
* **Keluaran:** laporan. Hasilnya menjadi masukan ADR-0003. **Jangan** menyimpulkan keputusan.

### T3 — Spike A: alarm dan adzan di perangkat fisik (3 sampai 4 minggu kalender)
* Lokasi: `spikes/alarm-spike/`. **Kode sekali pakai**; jangan menjadi dasar modul produksi.
* Varian penjadwalan (sesuai ADR-0002): V1 `USE_EXACT_ALARM`; V2 `SCHEDULE_EXACT_ALARM` dengan alur izin; V3 `setAlarmClock`; V4 tidak-exact (garis dasar).
* Audio: nada buatan atau berkas berlisensi yang disediakan pemilik. **Jangan memasukkan rekaman adzan berhak cipta.**
* Layanan latar depan hanya untuk pemutaran saat pemicu.
* **Log lokal** (CSV/JSON, diekspor lewat SAF atau berbagi berkas), kolom minimal: varian, waktu terjadwal, tahap (status model PRD 2.1), waktu kejadian, selisih, tag skenario, produsen/model/versi Android, status izin exact alarm, status optimasi baterai, standby bucket bila tersedia.
* Aplikasi spike **tidak mendeklarasikan `INTERNET`**.
* Siapkan **lembar hasil** dan **templat skenario** mengikuti matriks di `docs/ROADMAP.md` Phase 0 (reboot, Doze, geser dari recents, penghemat baterai, pengaturan vendor, DND/senyap, gangguan audio, perubahan waktu/zona, mode pesawat, *force-stop*, pemulaian layanan dari penerima alarm, soak 7 hari).
* **Pelaksanaan skenario dan pengisian hasil dilakukan manusia** di perangkat fisik.
* **Keluaran:** aplikasi spike, templat hasil, dan `spikes/alarm-spike/REPORT.md` setelah manusia mengisi data. Keputusan strategi (ADR-0002) tetap milik manusia.

### T4 — Tertahan sampai **G0**
Bootstrap repo produksi, mesin kalkulasi, penyimpanan, UI. **Jangan dimulai** sebelum pemilik menyatakan G0 lulus (PRD 2.1 §3.2).

### Dukungan Stage 0 (dipimpin manusia; Claude Code hanya menyiapkan bahan)
* Panduan wawancara dan penyaring peserta untuk tiga segmen (PRD 2.1 §4.2).
* Lembar kode tema ulasan (negara, perangkat, aplikasi saat ini, pemicu peralihan). Ikuti ketentuan layanan toko; jangan melakukan scraping agresif; gunakan ekspor manual atau jalur resmi.
* Templat teardown dan templat korpus fixture (format saja; **data fixture diperoleh manusia dari sumber yang hak penggunaannya jelas**).

---

## 9. Sumber riset (dikumpulkan 18 Desember 2026; periksa ulang)

* Aturan exact alarm Android 14: https://developer.android.com/about/versions/14/changes/schedule-exact-alarms
* Ramadan 1448: Muhammadiyah menetapkan 8 Februari 2027, pemerintah menunggu Sidang Isbat: https://www.antaranews.com/berita/5748000/muhammadiyah-tetapkan-1-ramadan-1448-h-pada-8-februari-2027 ; perkiraan BRIN: https://www.metrotvnews.com/read/KYVC0XgP-prediksi-awal-ramadan-dan-lebaran-2027-versi-brin
* Insiden X-Mode 2020: https://www.vice.com/en/article/muslim-apps-location-data-military-xmode ; bantahan Muslim Pro: https://www.aljazeera.com/news/2020/11/18/muslim-pro-app-denies-selling-user-data-to-us-military
* Pesaing (listing iOS): Pillars https://apps.apple.com/us/app/-/id1559086853 ; Salam App https://apps.apple.com/app/id1629159763 ; Al-Islam https://apps.apple.com/app/id6449729655
* Manifest Play Billing (belum konklusif): https://forum.defold.com/t/android-builds-billing-permission-is-being-injected-solved/66858 ; https://github.com/android/snippets/pull/709/files
* Daftar API Indonesia pihak ketiga yang mengaku bersumber dari Kemenag (syarat hukum tidak jelas; **bukan sumber produksi**): https://github.com/farizdotid/DAFTAR-API-LOKAL-INDONESIA
* Kebijakan Play exact alarm dan klaim SIHAT/JAKIM/Muslim Pro Play berasal dari `docs/inputs/PRD-strategic-draft.md`; belum saya verifikasi.

---

## 10. Gaya kerja dan komunikasi

* **Bahasa Indonesia** untuk percakapan dan dokumen.
* **Kritis dan jujur:** pemilik secara eksplisit meminta kritik tajam. Jangan melunakkan temuan atau menyetujui hanya karena sudah tertulis di dokumen.
* **Bukti sebelum kesimpulan.** Tandai jelas mana yang diverifikasi, mana yang dugaan, mana yang perlu perangkat fisik.
* **Laporan setiap tugas:** (1) dikerjakan, (2) terverifikasi dan hasilnya, (3) belum terverifikasi atau butuh manusia, (4) pertentangan atau pertanyaan terbuka.
* Satu kekhawatiran per commit. Ubah dokumen hanya dengan persetujuan.

---

## 11. Prompt awal untuk ditempel

```text
Kamu bergabung di proyek "prayer-engine" (aplikasi Android jadwal sholat, adzan, dan kiblat yang tepercaya, Indonesia dulu). Mulai dengan membaca, bukan menulis kode.

1. Baca berurutan: CLAUDE.md, AGENTS.md, docs/HANDOVER.md, docs/PRD.md (versi 2.1), docs/ARCHITECTURE.md, docs/ROADMAP.md, docs/adr/*.md. File di docs/archive dan docs/inputs hanya untuk konteks.
2. Beri saya ringkasan pemahaman dalam maksimal 15 baris: tujuan, wedge, apa yang sudah diputuskan, apa yang belum.
3. Daftar pertentangan antar dokumen. Mulai dari tabel di HANDOVER §6, lalu tambahkan temuanmu sendiri. Jangan memperbaiki apa pun dulu.
4. Usulkan rencana kerja untuk T1 (usulan tambalan dokumen + draf ADR-0006 dan ADR-0007) dan T2 (Spike B manifest Play Billing). Sebutkan file yang akan kamu buat dan hal yang tidak bisa kamu verifikasi sendiri.
5. Berhenti dan tunggu persetujuan saya sebelum membuat atau mengubah file.

Aturan: kamu tidak boleh menyatakan uji perangkat lulus, tidak boleh memutuskan ADR, tidak boleh menambah izin atau dependensi di luar folder spikes/, dan tidak boleh memulai modul produksi sebelum saya menyatakan G0 lulus. Laporkan hanya yang terverifikasi.
```
