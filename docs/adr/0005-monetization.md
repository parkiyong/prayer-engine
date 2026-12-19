# ADR-0005: Model bisnis dan paywall

| | |
|---|---|
| **Status** | **Pending** (arah ditetapkan pemilik produk; mekanisme bergantung ADR-0003) |
| **Tanggal** | 2026-12-18 |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | PRD §3, §5, §8; ADR-0003; ADR-0004; AGENTS G1, G2, G4 |

## Konteks

Pemilik produk menyatakan akan memonetisasi dengan **paywall**. Keputusan ini harus selaras dengan wedge dan moat di PRD 2.0:

* **Muslim Pro** memagari pengalaman bebas iklan dan fitur tertentu di balik langganan. Jika aplikasi kita juga memagari hal yang sama, keunggulan utama hilang.
* **Wedge** adalah adzan andal, jadwal yang terbukti cocok dengan otoritas resmi, dan bukti privasi. Ini **tidak boleh** di balik paywall.
* **Tanpa akun dan tanpa backend** (G4) membatasi model langganan yang butuh layanan sisi server.

Bagian yang butuh teknologi tertentu (pembelian, verifikasi hak akses) sangat dipengaruhi ADR-0003.

## Prinsip yang diusulkan

1. **Inti gratis dan bebas iklan selamanya:** jadwal, adzan, diagnostik OEM, kiblat, Trust Center, widget dasar, mode Ramadan dasar, kalender Hijriah resmi, cadangan pengaturan.
2. **Paywall hanya untuk nilai tambah yang tidak menyentuh wedge.** Tidak ada iklan di mana pun.
3. **Tanpa langganan wajib untuk fungsi yang tidak butuh layanan berkelanjutan.** Nilai produk kita statis dan offline; langganan berulang sulit dibenarkan tanpa nilai berulang.
4. **Tidak ada akun.** Hak akses diikat ke ekosistem toko, bukan ke akun kita.

## Kandidat fitur premium (bukan wedge)

| Kandidat | Catatan |
|---|---|
| Tema dan gaya widget lanjutan | Rendah risiko |
| Paket suara adzan tambahan (impor, berlisensi) | Lisensi audio wajib jelas |
| Cadangan terenkripsi | Setelah MVP |
| Mode Masjid / layar jadwal institusi | Jalur B2B; lisensi institusi |
| Wear OS | Setelah keandalan inti terbukti |
| Fitur mushaf tambahan | Hanya jika lisensi sumber mengizinkan penggunaan komersial (ADR-0004) |

**Tidak boleh dipagari:** adzan, jadwal, diagnostik OEM, kiblat, dan Trust Center.

## Opsi model pendapatan

| Opsi | Kelebihan | Kekurangan |
|---|---|---|
| **M1. Pembelian sekali bayar ("Pro")** | Selaras dengan nilai offline; mudah dipahami; tanpa backend | Pendapatan sekali; perlu aliran pengguna baru |
| **M2. Langganan** | Pendapatan berulang | Sulit dibenarkan tanpa layanan berkelanjutan; menyerupai model kompetitor; butuh verifikasi hak akses berkelanjutan |
| **M3. Hibrida:** M1 + dukungan sukarela | Menjangkau yang ingin mendukung | Kompleksitas pesan |
| **M4. Lisensi institusi** (masjid, lembaga, layar jadwal) | Pendapatan lebih besar per pelanggan; endorsement institusi | Siklus penjualan lebih panjang; butuh dukungan |
| **M5. Donasi/sponsor via tautan peramban** | Tanpa pembelian di aplikasi | Pendapatan tidak pasti; **kebijakan Play perlu diperiksa** |
| **M6. Hibah** (audit, perangkat lab) | Mengurangi biaya tetap | Tidak andal sebagai pendapatan utama |

**Arah yang diusulkan (hipotesis):** **M1 + M4**, tanpa langganan di MVP. Mekanisme pembelian mengikuti hasil ADR-0003.

## Ketegangan yang harus diputuskan

1. **Paywall vs sumber terbuka (M4 di PRD).** Fitur premium di dalam kode sumber terbuka mudah dilewati pada build sendiri. Pilihan: (a) fitur premium di modul tertutup dan hanya build resmi Play yang memilikinya, (b) menerima pembajakan sebagai biaya karena inti gratis, (c) membuka sumber hanya untuk `core` dan menutup `app-android` premium. Keputusan menentukan lisensi.
2. **Pembajakan:** tanpa backend, verifikasi hak akses hanya lokal dan dapat dilewati pada perangkat modifikasi. Diterima sebagai risiko bila inti gratis dan harga terjangkau.
3. **Kecocokan dengan "tanpa izin internet":** ditentukan ADR-0003 (Spike B).
4. **Daya beli regional:** harga harus mengikuti daya beli Indonesia dan Malaysia. Gunakan harga regional toko; angka diputuskan setelah riset, bukan ditetapkan di sini.
5. **Biaya toko dan pajak:** ketentuan biaya layanan toko dan kewajiban pajak/entitas penerima pembayaran perlu dicek (tidak ditetapkan di sini).

## Keputusan

**Belum diputuskan.** Yang sudah ditetapkan pemilik produk: paywall akan digunakan. Yang menunggu: daftar fitur premium final, model (M1/M3/M4), mekanisme pembelian (ADR-0003), keputusan lisensi (butir 1), dan harga.

## Konsekuensi

* Perubahan pada dokumen lain setelah ADR ini diterima: PRD §8 ditulis ulang; AGENTS G1 diperbarui untuk Play Billing (komponen Google) dan G2/G4 disesuaikan hasil ADR-0003; Trust Center memuat pernyataan pembayaran yang jujur.
* Metrik pendapatan datang dari laporan penjualan toko (agregat), bukan telemetri aplikasi.
* Mengaitkan kembali ke moat: monetisasi tidak boleh melemahkan M1 (kepercayaan) atau M2 (keandalan); fitur yang dipagari harus jelas terpisah dari keduanya.

## Cara memverifikasi

* **Spike B** (ADR-0003) selesai dan hasilnya terdokumentasi.
* **Pemeriksaan kebijakan Play** untuk: pola aplikasi kunci berbayar terpisah, tautan donasi eksternal, dan ketentuan terkait pembelian fitur digital. Hasil dicatat di ADR ini.
* **Tinjauan lisensi** untuk setiap konten premium (audio, teks, font).
* **Uji harga di beta** menggunakan laporan penjualan toko; target konversi ditetapkan setelah baseline.

## Pemicu tinjau ulang

* Konversi atau pendapatan jauh di bawah titik impas biaya tetap (lab perangkat, audit, hosting statis).
* Perubahan kebijakan toko.
* Pembajakan merusak model.
* Kebutuhan layanan sisi server yang membenarkan langganan.

## Pertanyaan terbuka

1. Apakah Anda bersedia membuka sumber `core` bila `app-android` premium tetap tertutup?
2. Apakah ada target pendapatan atau titik impas yang ingin dikejar (biaya lab, audit)?
3. Siapa penerima pembayaran secara hukum (perorangan atau entitas), dan apa dampak pajaknya?
4. Seberapa penting kanal F-Droid/GitHub dibanding Play untuk strategi distribusi?
