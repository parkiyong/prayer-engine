# ADR-0004: Cakupan konten mushaf dan sumber berlisensi

| | |
|---|---|
| **Status** | **Accepted — Opsi A untuk MVP/1.0** (2026-12-19; rilis v1.1 Opsi B tetap menunggu gerbang lisensi & tinjauan) |
| **Tanggal** | 2026-12-18 (diterima 2026-12-19) |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | PRD §3.1 (Stage 2), §6 #6, §7.3, §14.1; Arsitektur §9; AGENTS G6; Roadmap "Setelah 1.0" |

## Konteks

PRD 1.0 memasukkan pembaca mushaf, terjemahan, dan paket murottal ke MVP. PRD 2.0 menundanya karena: (a) bukan wedge (adzan andal + bukti privasi), (b) risiko lisensi (teks, font, terjemahan, audio), (c) risiko reputasi: kesalahan satu huruf pada teks Al-Qur'an sangat merusak kepercayaan, dan klaim "terverifikasi" justru menjadi beban, (d) biaya hosting dan hak cipta untuk audio.

Tetapi untuk mengalahkan Muslim Pro dalam jangka panjang, pengguna akan mencari mushaf. Karena itu keputusan ini menentukan **kapan dan bagaimana**, bukan **apakah**.

## Opsi yang dipertimbangkan

| Opsi | Deskripsi | Risiko |
|---|---|---|
| **A** | Tanpa mushaf di 1.0 (**diterima untuk MVP/1.0**) | Pengguna yang butuh mushaf tetap memakai aplikasi lain |
| **B** | Mushaf **teks saja** (Arab + terjemahan dasar) dari sumber berlisensi, rilis v1.1 | Lisensi, akurasi, rendering huruf; ukuran APK |
| **C** | Mushaf penuh dengan tata letak halaman, font khusus, dan audio murottal | Risiko lisensi dan biaya paling tinggi; di luar wedge |

## Keputusan

* **MVP / 1.0 menggunakan Opsi A.** Tidak ada teks Al-Qur'an, terjemahan, atau murottal di MVP / 1.0.
* **v1.1 dapat menggunakan Opsi B** (Stage 2), hanya jika **semua gerbang** berikut lulus dan dicatat di ADR ini:
  1. **Lisensi terdokumentasi** untuk teks Arab, redistribusi, kebolehan modifikasi, kewajiban atribusi, dan penggunaan komersial (penting karena paywall; lihat ADR-0005). Dicatat di `docs/SOURCES.md`.
  2. **Integritas teks:** *checksum* terhadap sumber kanonik; tes otomatis terhadap struktur (jumlah surah dan ayat sesuai penomoran riwayat yang dipakai); verifikasi pada impor/bundle.
  3. **Tinjauan oleh orang yang berkompeten**, dengan catatan siapa, kapan, dan apa yang diperiksa.
  4. **Lisensi dan rendering font** diuji pada perangkat nyata (tanda baca, harakat, tanda waqaf, ligatur) di beberapa OEM dan versi Android.
  5. **Lisensi terjemahan** (mis. ketentuan penerbit/otoritas terjemahan Indonesia) terdokumentasi.
  6. **Tidak ada penyuntingan manual** oleh siapa pun, termasuk agen (G6). Perubahan hanya dengan mengganti berkas sumber dan memperbarui checksum.
  7. **Jalur pelaporan kesalahan** publik dan proses perbaikan yang jelas.
* **Opsi C tidak direncanakan.** Murottal hanya dipertimbangkan setelah lisensi dan jalur distribusi (impor berkas, bukan unduhan di aplikasi) jelas.

Kandidat sumber yang perlu **dievaluasi** (bukan rekomendasi, lisensinya belum saya verifikasi): proyek teks Al-Qur'an terbuka seperti Tanzil, data terbuka Quran.com, dan font dari lembaga penerbit mushaf resmi.

## Konsekuensi

* Modul `feature/quran-reader` ditandai **[PENDING]** di arsitektur dan tidak dikerjakan sebelum gerbang lulus.
* Phase 3 tidak memuat modul indeks mushaf; `core:verification` tetap dibangun untuk aset audio dan data kalender.
* Kesalahan pada konten sakral diperlakukan sebagai insiden kepercayaan, bukan bug biasa.
* Penambahan teks suci memengaruhi ukuran APK dan klaim Data Safety (mengikuti kebijakan jaringan yang berlaku di `ADR-0003`).

## Cara memverifikasi

* Setiap gerbang di atas punya bukti tertulis di `docs/SOURCES.md` dan di ADR.
* CI: tes integritas teks dan checksum pada setiap build.
* Tinjauan manusia pada setiap perubahan berkas sumber.

## Pemicu tinjau ulang

* Lisensi sumber berubah atau tidak jelas.
* Ditemukan kesalahan pada teks atau rendering.
* Kebutuhan pengguna beta menunjukkan mushaf lebih menentukan daripada yang diasumsikan.

## Pertanyaan terbuka

* Siapa yang menjadi peninjau yang kompeten dan bagaimana dibiayai?
* Sesuai `PRD.md` §14.1, **akses Quran dasar tidak boleh dipagari** setelah tersedia. Pertanyaan lisensi komersial hanya berlaku untuk fitur mushaf lanjutan/premium (jika ada di `ADR-0005`) atau jika aplikasi memiliki paywall umum di listing toko.
* Format dan ukuran distribusi (dibundel di APK vs impor berkas).
