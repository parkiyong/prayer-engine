# ADR-0007: Hierarki sumber data jadwal, presedensi, pelabelan, dan jalur akses resmi

| | |
|---|---|
| **Status** | **Pending** (menunggu konfirmasi jalur akses resmi Kemenag SIHAT / JAKIM e-Solat dan syarat penggunaan data oleh manusia) |
| **Tanggal** | 2026-12-19 |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | `docs/PRD.md` §2, §3.2 (G0), §7.2 (M1, M2), §9, §10.5; `docs/adr/0001-no-prayer-times-cache.md`; `docs/adr/0003-no-internet-permission.md` |

---

## Konteks

Wedge pertama aplikasi di `docs/PRD.md` (v2.1) adalah **asal-usul waktu sholat yang jelas, jujur, dan dapat ditelusuri**, dimulai dari 3–5 wilayah pilot di Indonesia, lalu Malaysia.

Fakta dan ketegangan yang dihadapi saat ini:
1. **Akses data resmi belum terkonfirmasi:** Portal Kemenag SIHAT dilaporkan memerlukan pengajuan dan persetujuan token API (belum dikonfirmasi langsung oleh pemilik). Untuk Malaysia, JAKIM e-Solat menyajikan jadwal per zona, tetapi syarat pengambilan, penyimpanan lokal, dan redistribusi juga belum dipastikan.
2. **API pihak ketiga bukan dasar produksi:** Terdapat API komunitas/pihak ketiga yang mengklaim bersumber dari Kemenag, namun syarat hukumnya tidak jelas dan **dilarang** dijadikan sumber produksi atau dasar klaim "Resmi".
3. **Konflik dengan prinsip tanpa backend / tanpa rahasia di biner:** `PRD 2.1 §10.5` melarang menyimpan token API atau rahasia di dalam biner APK. Jika syarat API otoritas mengharuskan autentikasi token atau melarang panggilan langsung dari perangkat pengguna, dibutuhkan mekanisme paket data bertanda tangan yang dipublikasikan secara berkala (yang memengaruhi `ADR-0003` dan prinsip tanpa backend `AGENTS G4`).
4. **Konflik dengan `ADR-0001` / `AGENTS G7`:** Larangan cache jadwal sholat di SQLite sebelumnya ditulis untuk hasil perhitungan rumus, belum secara eksplisit membedakan **paket data jadwal resmi/masjid bertanda tangan** yang merupakan data sumber otoritatif.

## Opsi yang dipertimbangkan

### A. Jalur perolehan & distribusi data resmi

| Opsi | Deskripsi | Kelebihan | Kekurangan / Risiko |
|---|---|---|---|
| **D1. Paket data statis bertanda tangan (dibundel per rilis + impor berkas/unduhan statis)** | Pemilik mengambil data resmi sesuai izin/lisensi dalam pipeline rilis (CI/skrip offline), menandatangani paket JSON/biner (metadata sumber, wilayah, periode berlaku, checksum, tanda tangan), lalu membundel ke APK atau menyediakan berkas pembaruan bertanda tangan. | Nol token API di APK; nol panggilan ke API otoritas dari perangkat pengguna; bekerja 100% offline; selaras dengan `ADR-0003` (bahkan tanpa `INTERNET` jika impor via SAF/rilis aplikasi). | Memerlukan hak **redistribusi** eksplisit dari otoritas; paket punya masa berlaku (mis. 1 tahun/bulan) sehingga butuh pembaruan berkala. |
| **D2. Perantara (proxy/CDN statis milik proyek)** | Layanan tipis milik proyek mengambil data resmi secara terjadwal dan menaruh paket bertanda tangan di hosting statis untuk diunduh aplikasi atas permintaan pengguna. | Pembaruan cepat tanpa rilis APK baru; rahasia API tetap di luar biner. | Membutuhkan izin `INTERNET` (memengaruhi `ADR-0003`); tetap memerlukan hak redistribusi dari otoritas; menambah komponen server yang harus dipelihara (kompromi atas `AGENTS G4`). |
| **D3. Peluncuran awal dengan profil "Dihitung" berlabel jujur (tanpa klaim "Resmi")** | Jika izin akses/redistribusi resmi tidak diperoleh sebelum G0, aplikasi meluncurkan profil hitung lokal terdokumentasi (berlabel **"Dihitung"**) + laporan kecocokan fixture terhadap jadwal referensi publik. | Tidak terblokir birokrasi/lisensi; 100% offline dan tanpa backend; tidak melanggar pagar merek. | Melemahkan diferensiasi "sumber resmi" di positioning (PRD 2.1 §3.2 butir 2 & §19 kriteria berhenti #4). |

### B. Hierarki sumber dan aturan presedensi (usulan tetap, berlaku untuk opsi mana pun)

1. **Hierarki jenis sumber (label wajib tampil di UI dan metadata):**
   * `RESMI` — data langsung dari otoritas pemerintah/keagamaan (mis. Kemenag RI, JAKIM) dengan izin akses & redistribusi terdokumentasi.
   * `MASJID` — jadwal dari masjid/institusi tertentu dengan izin tertulis dan cakupan jelas (Stage 3).
   * `DIHITUNG` — hasil perhitungan astronomi lokal menggunakan parameter terdokumentasi (Kemenag, JAKIM, MWL, ISNA, Umm al-Qura, Karachi). **Tidak pernah** dilabeli "Resmi" atau "Terverifikasi".
   * `MANUAL` — jadwal atau penyesuaian *ihtiyati/offset* buatan pengguna; wajib dilabeli "penyesuaian manual" dengan tombol reset.
2. **Aturan presedensi bila sumber berbeda:**
   * Aplikasi **tidak pernah mengganti sumber secara diam-diam**.
   * Urutan saran bawaan untuk wilayah pilot: `RESMI` (jika paket valid dan belum kedaluwarsa) → `DIHITUNG` (hanya setelah ditampilkan transparan dan diterima pengguna).
   * Jika paket `RESMI` kedaluwarsa dan pembaruan tidak tersedia: tampilkan peringatan jelas bahwa paket resmi telah berakhir; **jangan diam-diam jatuh ke `DIHITUNG`** tanpa persetujuan eksplisit pengguna (atau tampilkan opsi satu ketuk untuk beralih ke `DIHITUNG` berlabel jujur).
   * Penyesuaian `MANUAL` selalu menimpa tampilan waktu sebagai lapisan eksplisit di atas sumber aktif, tanpa menghapus asal sumber aslinya.

## Kriteria keputusan (karena status Pending)

Keputusan antara **D1**, **D2**, atau **D3** ditetapkan manusia sebelum Gerbang **G0** berdasarkan:
1. Hasil pengajuan resmi & korespondensi dengan Kemenag (SIHAT/Bimas Islam) mengenai: (a) jalur akses sah, (b) izin penyimpanan lokal di perangkat, (c) izin redistribusi dalam paket bertanda tangan, (d) kewajiban atribusi, dan (e) batasan frekuensi pembaruan.
2. Hasil keputusan `ADR-0003` (apakah aplikasi mempertahankan tanpa-`INTERNET` atau mengizinkan unduhan statis yang dimulai pengguna).
3. Kecocokan hasil hitung lokal terhadap fixture resmi di 3–5 wilayah pilot Indonesia (selisih aktual per waktu sholat sepanjang tahun).

## Keputusan

**Belum diputuskan.** Berlaku sementara sampai ADR ini diterima:
* Jangan memakai API pihak ketiga / scraper tak resmi sebagai sumber produksi.
* Jangan menempelkan label "Resmi" atau "Terverifikasi" pada jadwal hasil hitung.
* Rancang model data jadwal sejak awal agar selalu membawa metadata wajib (`sourceType`, `authorityName`, `regionId`, `timezone`, `validFrom`, `validTo`, `publishedAt`, `version`, `sha256`, `signatureStatus`, `manualOffsets`).

## Konsekuensi

* **Klarifikasi terhadap `ADR-0001` & `AGENTS G7`:** Menyimpan paket data jadwal resmi/masjid bertanda tangan di penyimpanan lokal **bukan** pelanggaran larangan cache, karena paket tersebut adalah data masukan otoritatif (setara data kalender Hijriah resmi), bukan cache hasil hitung.
* Setiap paket data resmi yang masuk repo atau rilis wajib dicatat di `docs/SOURCES.md` lengkap dengan dokumen hak penggunaan, atribusi, periode berlaku, dan checksum.
* Jika **D3** dipilih untuk peluncuran awal, pemilik produk harus secara sadar menerima konsekuensinya pada positioning (PRD 2.1 §3.2 butir 2) dan memperbarui pesan pemasaran.

## Cara memverifikasi

* Dokumen tertulis syarat penggunaan / izin akses dari otoritas tersimpan dan dirujuk di `docs/SOURCES.md` (untuk D1/D2).
* Tes unit pada lapisan domain/verifikasi membuktikan:
  1. Paket dengan tanda tangan/hash tidak valid ditolak secara eksplisit.
  2. Paket kedaluwarsa memicu status peringatan eksplisit dan tidak diam-diam berganti ke `DIHITUNG`.
  3. Jadwal bertipe `DIHITUNG` tidak pernah menampilkan label `RESMI` atau `Terverifikasi`.
* Fixture resmi (bila D1/D2): 100% cocok persis setelah normalisasi zona waktu/format; fixture hitung: memenuhi toleransi yang ditetapkan (hipotesis awal ≤ 1 menit pada kota uji).

## Pemicu tinjau ulang

* Perubahan ketentuan penggunaan atau format API/data dari Kemenag atau JAKIM.
* Ekspansi ke Malaysia (memerlukan verifikasi syarat penggunaan data zona JAKIM e-Solat dan pemetaan koordinat-ke-zona).
* Masuknya jadwal `MASJID` pada Stage 3.

## Pertanyaan terbuka

1. Apakah Kemenag SIHAT mengizinkan redistribusi data jadwal dalam paket bertanda tangan yang dibundel di aplikasi offline (D1)?
2. Wilayah pilot mana saja (3 sampai 5 kota/kabupaten di Indonesia) yang menjadi cakupan korpus fixture awal sebelum beta?
3. Siapa yang menandatangani dan menjaga kunci privat penandatanganan paket data, serta bagaimana prosedur rotasi kuncinya?
