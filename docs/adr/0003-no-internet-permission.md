# ADR-0003: Izin `INTERNET`, impor aset via berkas, dan kaitannya dengan paywall

| | |
|---|---|
| **Status** | **Pending** (sebelumnya Proposed; diturunkan karena keputusan monetisasi paywall) |
| **Tanggal** | 2026-12-18 |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | PRD M7, §5.1, §9.4, §10.4, §14; Arsitektur §4; AGENTS G1, G2, G4; ADR-0005 |

## Konteks

Usulan awal: aplikasi **tidak** mendeklarasikan `INTERNET` dan `ACCESS_NETWORK_STATE`, sehingga klaim privasi dapat diperiksa siapa pun di halaman izin Play Store dalam satu detik. Aset tambahan masuk lewat impor berkas (SAF atau intent berbagi), divalidasi SHA-256 atau tanda tangan.

**Informasi baru (2026-12-18):** pemilik produk akan memonetisasi dengan paywall. Pertanyaannya: apakah paywall mengharuskan jaringan?

Yang **bisa** membutuhkan jaringan bukan paywall-nya, melainkan:

| Kebutuhan | Perlu `INTERNET` di aplikasi? |
|---|---|
| Pembayaran dan pembelian lewat Google Play Billing | Belum terbukti. Pembayaran berjalan lewat aplikasi Play Store. Manifest library menyematkan `com.android.vending.BILLING`; penambahan `INTERNET` oleh library **belum dikonfirmasi** (aplikasi contoh Google mendeklarasikan `INTERNET` sendiri, sehingga bukti tidak konklusif). **Harus diuji (Spike B)** |
| Verifikasi pembelian sisi server (anti-pemalsuan) | **Ya**, dan membutuhkan backend (bertentangan dengan G4) |
| Pembayaran di luar Play (Stripe, dll.) | **Ya** |
| Pemulihan pembelian lintas perangkat tanpa Play | **Ya**, dan butuh akun/backend |

Catatan teknis: izin Android bersifat **per aplikasi (UID)**. Tidak ada cara membatasi `INTERNET` hanya pada satu modul atau proses di dalam satu aplikasi. Karena itu, "jaringan hanya untuk billing" tidak bisa dicapai lewat pemisahan modul; hanya lewat pemisahan **paket aplikasi**.

## Opsi yang dipertimbangkan

| Opsi | Deskripsi | Kelebihan | Kekurangan |
|---|---|---|---|
| **A** | Core tanpa `INTERNET`; Play Billing; hak akses offline (cache pembelian di Play Store + verifikasi tanda tangan lokal) | Klaim M1 tetap utuh **jika** Spike B bersih; sederhana; tanpa backend | Mudah dibajak pada perangkat yang dimodifikasi; hanya di Play; tidak ada pemulihan di luar Play |
| **B** | Dua aplikasi: core gratis tanpa `INTERNET` + aplikasi "Pendukung" berbayar sebagai kunci (core memeriksa tanda tangan aplikasi kunci) | M1 utuh dan terbukti; pemisahan bersih | Dua listing; kompleksitas deteksi kunci dan visibilitas paket; **kebijakan Play untuk pola ini perlu diverifikasi** |
| **C** | Dua build: Play (billing) dan F-Droid/GitHub (tanpa) | Menjangkau kedua dunia | Klaim izin terpecah; narasi kepercayaan lebih rumit |
| **D** | Lepas klaim "tanpa `INTERNET`"; kembali ke "zero-telemetry" yang dibuktikan packet capture, SBOM, dan audit | Fleksibel untuk monetisasi apa pun | M1 melemah drastis; bukti tidak lagi satu detik; kompetitor lebih mudah meniru klaim |
| **E** | Monetisasi tanpa pembelian di aplikasi (lisensi institusi, donasi via tautan peramban, sponsor) | M1 utuh | Pendapatan kemungkinan lebih kecil; **bukan paywall** |

## Kriteria keputusan

1. Hasil **Spike B**: apakah *merged manifest* dengan Play Billing hanya menambah `BILLING` (dan bukan `INTERNET`/`ACCESS_NETWORK_STATE`), dan apakah alur pembelian berfungsi tanpa izin tersebut di perangkat nyata.
2. Toleransi terhadap pembajakan (lihat ADR-0005).
3. Hasil pengecekan kebijakan Play untuk pola aplikasi kunci (Opsi B).
4. Seberapa penting klaim "tanpa izin internet" bagi positioning (PRD M1) dibanding fleksibilitas monetisasi.

Arah kerja yang diusulkan (bukan keputusan): jalankan Spike B; bila bersih, **Opsi A**; bila tidak bersih, evaluasi **Opsi B** sebelum memutuskan **Opsi D**.

## Keputusan sementara (berlaku sampai ADR ini diputuskan)

* AGENTS G2 tetap berlaku: tidak ada `INTERNET`, tidak ada API jaringan, tidak ada modul unduhan.
* **Play Billing tidak ditambahkan** ke build produksi sebelum Spike B selesai dan ADR-0005 diputuskan.
* Aset tambahan masuk lewat impor berkas dan divalidasi (Arsitektur §4).

## Konsekuensi (bergantung opsi)

* **A:** Trust Center harus menyatakan dengan jujur bahwa pembayaran ditangani Google Play. Klaim tanpa-`INTERNET` hanya boleh dipakai jika daftar izin akhir benar-benar tidak memuatnya. G1 dan G2 perlu diperbarui secara eksplisit untuk Billing.
* **B:** Dua rantai rilis, dua halaman toko; perlu desain protokol kunci yang tidak membuka celah privasi.
* **C:** Dokumentasi harus jelas membedakan klaim tiap build.
* **D:** PRD §2, §5 (M1), §7, dan Trust Center ditulis ulang; gerbang CI `verifyNoInternetPermission` diganti kebijakan jaringan lain (mis. daftar izin eksplisit, `network_security_config` yang membatasi, bukti packet capture per rilis).
* Implementasi kripto di `core:verification` (Pure Kotlin) memerlukan SHA-256 dan verifikasi tanda tangan; Kotlin stdlib tidak menyediakannya, sehingga perlu pustaka KMP minimal atau `expect/actual` ke JDK. Penambahan harus mengikuti G5 (kandidat perlu diperiksa, belum direkomendasikan).

## Cara memverifikasi

**Spike B (±0,5 sampai 1 hari):**
1. Modul Android kosong dengan Play Billing Library versi stabil terbaru.
2. Hasilkan *merged manifest* rilis; daftar semua izin dan komponen yang dimasukkan library.
3. Jalankan alur beli menggunakan akun penguji lisensi pada jalur uji internal; catat apakah alur berhasil tanpa `INTERNET` di manifest aplikasi.
4. Uji perilaku offline: `queryPurchases` tanpa jaringan, kedaluwarsa, dan pemulihan setelah instal ulang.
5. Tambahkan hasilnya ke ADR ini dan ke `docs/DEPENDENCIES.md`.

**Untuk opsi mana pun:** `verifyNoInternetPermission` (atau penggantinya sesuai keputusan) lulus di CI; hasil dipublikasikan di Trust Center.

## Pemicu tinjau ulang

* Library Billing atau kebijakan Play berubah.
* Kebutuhan fitur yang secara sah butuh jaringan (mis. distribusi aset resmi).
* Bukti bahwa pembajakan merusak model bisnis lebih dari yang ditoleransi.

## Pertanyaan terbuka

* Apakah pembelian harus dapat dipulihkan di luar ekosistem Play?
* Apakah ada kebutuhan hukum atau pajak yang menuntut catatan transaksi di luar Play?
* Pustaka kripto KMP mana yang memenuhi G5, atau apakah `expect/actual` lebih disukai?
