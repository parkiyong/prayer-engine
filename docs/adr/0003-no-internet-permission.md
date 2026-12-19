# ADR-0003: Izin `INTERNET`, impor aset via berkas, dan kaitannya dengan paywall

| | |
|---|---|
| **Status** | **Accepted — Opsi D** (2026-12-19, berdasarkan hasil build Spike B) |
| **Tanggal** | 2026-12-18 (diterima 2026-12-19) |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | PRD M7, §5.1, §9.4, §10.4, §14; Arsitektur §4; AGENTS G1, G2, G4; ADR-0005 |

## Konteks

Usulan awal: aplikasi **tidak** mendeklarasikan `INTERNET` dan `ACCESS_NETWORK_STATE`, sehingga klaim privasi dapat diperiksa siapa pun di halaman izin Play Store dalam satu detik. Aset tambahan masuk lewat impor berkas (SAF atau intent berbagi), divalidasi SHA-256 atau tanda tangan.

**Informasi baru (2026-12-18):** pemilik produk akan memonetisasi dengan paywall. Pertanyaannya: apakah paywall mengharuskan jaringan?

**Hasil terverifikasi Spike B (2026-12-19, `spikes/billing-manifest/REPORT.md`):**
* Dengan `com.android.billingclient:billing-ktx:9.2.1` (tanpa deklarasi izin jaringan di manifest aplikasi), *merged manifest* rilis dan `aapt2 dump permissions` pada APK rilis tetap menyuntikkan **`android.permission.INTERNET`** dan **`android.permission.ACCESS_NETWORK_STATE`** melalui dependensi transitif `com.google.android.datatransport:transport-backend-cct:3.1.8` dan `transport-runtime:3.1.8`, serta menarik `com.google.android.gms:play-services-location:19.0.0`.
* Karena itu, mempertahankan klaim "tanpa izin `INTERNET` di Play Store" sambil memakai Google Play Billing standar tidak memungkinkan tanpa memelihara dua listing terpisah (Opsi B) atau meretas manifest transitif (`tools:node="remove"`).

Yang **bisa** membutuhkan jaringan bukan paywall-nya, melainkan:

| Kebutuhan | Perlu `INTERNET` di aplikasi? |
|---|---|
| Pembayaran dan pembelian lewat Google Play Billing (`billing-ktx:9.2.1`) | **Ya pada konfigurasi standar**, disuntikkan transitif oleh `datatransport:3.1.8` (`spikes/billing-manifest/REPORT.md`) |
| Verifikasi pembelian sisi server (anti-pemalsuan) | **Ya**, dan membutuhkan backend (bertentangan dengan G4) |
| Pembayaran di luar Play (Stripe, dll.) | **Ya** |
| Pemulihan pembelian lintas perangkat tanpa Play | **Ya**, dan butuh akun/backend |

Catatan teknis: izin Android bersifat **per aplikasi (UID)**. Tidak ada cara membatasi `INTERNET` hanya pada satu modul atau proses di dalam satu aplikasi.

## Opsi yang dipertimbangkan

| Opsi | Deskripsi | Kelebihan | Kekurangan |
|---|---|---|---|
| **A** | Core tanpa `INTERNET`; Play Billing; hak akses offline | Klaim M1 tetap utuh **jika** manifest bersih | **Gugur pada konfigurasi standar** (Spike B membuktikan `billing-ktx:9.2.1` menyuntikkan `INTERNET` via `datatransport`) |
| **B** | Dua aplikasi: core gratis tanpa `INTERNET` + aplikasi "Pendukung" berbayar sebagai kunci | M1 utuh dan terbukti; pemisahan bersih | Dua listing; kompleksitas deteksi kunci; beban pemeliharaan tinggi untuk 1 engineer paruh waktu |
| **C** | Dua build: Play (billing) dan F-Droid/GitHub (tanpa) | Menjangkau kedua dunia | Klaim izin terpecah; narasi kepercayaan lebih rumit |
| **D** | **Lepas klaim "tanpa izin `INTERNET`"; pertahankan "nol lalu lintas eksternal pada alur sholat inti"** yang dibuktikan packet capture, SBOM, dan audit (diterima) | Selaras dengan paywall Play Billing maupun pembaruan paket data yang dimulai pengguna (`ADR-0007` Opsi D2); realistis untuk 1 engineer | Bukti privasi tidak lagi "1 detik di halaman izin Play Store"; wajib audit runtime `datatransport` |
| **E** | Monetisasi tanpa pembelian di aplikasi (lisensi institusi, donasi via tautan peramban, sponsor) | M1 utuh | Pendapatan kemungkinan lebih kecil; **bukan paywall** |

## Keputusan

Pilih **Opsi D**:

1. **Klaim "tanpa izin `INTERNET`" di Play Store dilepas.** Izin `INTERNET` / `ACCESS_NETWORK_STATE` tidak lagi menjadi larangan mutlak pada manifest jika dibawa secara sah oleh mekanisme pembayaran (`ADR-0005`) atau pembaruan paket data yang dimulai pengguna (`ADR-0007`).
2. **Alur sholat inti wajib nol lalu lintas eksternal:** dasbor sholat, jadwal lokal, kalkulasi kiblat, widget, diagnostik OEM, dan pemutaran adzan **dilarang** melakukan panggilan jaringan apa pun dan harus berjalan penuh dalam mode pesawat.
3. **Pembatasan Play Billing sebelum ADR-0005:** Google Play Billing Library **tetap tidak boleh** ditambahkan ke build produksi sebelum **ADR-0005** berstatus *Accepted*.
4. **Audit komponen transitif wajib:** karena Spike B menunjukkan `billing-ktx:9.2.1` menarik `com.google.android.datatransport` dan `play-services-location`, setiap rilis produksi yang memakai Play Billing wajib diaudit dengan *packet capture* runtime untuk membuktikan nol lalu lintas telemetri/latar belakang pada alur inti.
5. **Impor aset lokal tetap didukung:** impor aset/paket bertanda tangan lewat berkas lokal (SAF/berbagi berkas) tetap bekerja penuh dan diverifikasi SHA-256 / tanda tangan.

## Konsekuensi

* `PRD.md` §5.1 & §10.4 sudah mengantisipasi jalur ini ("nol lalu lintas pada alur inti, dibuktikan audit").
* `AGENTS.md` G2 dan `docs/ARCHITECTURE.md` §4 diperbarui agar selaras dengan Opsi D.
* Gerbang CI `verifyNoInternetPermission` diganti dengan audit daftar izin yang disetujui (*allowlist* manifest) + larangan `AD_ID` + audit *packet capture* alur inti per rilis.
* Trust Center wajib menjelaskan secara jujur setiap izin yang ada di manifest, fungsi jaringan yang dimulai pengguna (jika ada), serta hasil audit lalu lintas alur inti.

## Cara memverifikasi

* **Spike B (selesai untuk build & manifest):** `spikes/billing-manifest/REPORT.md` mendokumentasikan versi `billing-ktx:9.2.1`, daftar izin `aapt2`, dan sumber transitifnya (`datatransport:3.1.8`).
* **Pada rilis produksi:**
  1. Inspeksi *merged manifest* memastikan tidak ada izin di luar daftar yang disetujui dan tidak ada `AD_ID`.
  2. *Packet capture* pada instalasi bersih dan hangat membuktikan **0 permintaan eksternal** pada alur inti (dasbor, jadwal, kiblat, diagnostik, pemutaran adzan).
  3. Hasil dipublikasikan di Trust Center.

## Pemicu tinjau ulang

* Library Billing atau kebijakan Play berubah.
* Kebutuhan fitur yang secara sah butuh jaringan (mis. distribusi aset resmi).
* Bukti bahwa pembajakan merusak model bisnis lebih dari yang ditoleransi.

## Pertanyaan terbuka

* Apakah pembelian harus dapat dipulihkan di luar ekosistem Play?
* Apakah ada kebutuhan hukum atau pajak yang menuntut catatan transaksi di luar Play?
* Pustaka kripto KMP mana yang memenuhi G5, atau apakah `expect/actual` lebih disukai?
