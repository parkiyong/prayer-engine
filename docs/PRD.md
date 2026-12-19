# PRD 2.1 — Trusted Prayer Companion

| | |
|---|---|
| **Nama kerja** | TBD (repo: `prayer-engine`). Nama final diputuskan setelah validasi positioning |
| **Versi** | 2.1 (menggantikan PRD 1.0 dan PRD 2.0; menggabungkan PRD 2.0 "Adzan Kokoh" dan `PRD-v2.md` "Trusted Muslim Companion") |
| **Tanggal** | 18 Desember 2026 |
| **Status** | Draf strategis + spesifikasi eksekusi. **Belum disetujui untuk implementasi penuh**; Stage 0 (validasi dan spike) boleh berjalan |
| **Platform awal** | Android |
| **Pasar awal** | Indonesia (3 sampai 5 wilayah pilot), lalu Malaysia |
| **Ambisi** | Menjadi pendamping ibadah harian utama bagi pengguna Muslim Pro, lalu merebut pangsa pasar yang berarti darinya dengan menjadi lebih tepercaya, lebih dapat diandalkan, dan akhirnya cukup lengkap untuk menggantikannya |
| **Dokumen terkait** | `AGENTS.md`, `docs/ARCHITECTURE.md`, `docs/ROADMAP.md`, `docs/adr/` (beberapa perlu disesuaikan; lihat Lampiran B) |

> **Ambisi tingkat pendiri: mengalahkan Muslim Pro, bukan sekadar meluncurkan aplikasi sholat bebas iklan lain.**
> Cara: menangkan satu alur harian yang paling sering dipakai dan paling menuntut kepercayaan (jadwal sholat dan adzan), buktikan, lalu perluas. MVP sengaja sempit; ambisinya tidak.

---

## 0. Ringkasan Eksekutif

1. **Realitas:** Muslim Pro mengungguli kita dalam distribusi dan cakupan fitur. "Bebas iklan dan privasi" **sudah diduduki** pemain lain (Pillars, Salam App, Al-Islam) dan hanya menjadi *table stakes*.
2. **Wedge kami adalah bukti, bukan klaim:** (a) **sumber waktu sholat yang jelas dan dapat ditelusuri**, (b) **adzan yang diuji di perangkat nyata dan didiagnosis secara jujur**, (c) **privasi yang dapat diperiksa**, bukan sekadar dijanjikan.
3. **Strategi:** *fokus, buktikan, perluas* dalam lima tahap (Stage 0 sampai 4), dengan gerbang berbasis bukti pasar dan bukti teknis.
4. **MVP kecil tetapi kuat:** jadwal berbasis sumber, adzan dan notifikasi dengan diagnostik jujur, kiblat, widget, Trust Center, onboarding "beralih dari aplikasi lain", dan mode Ramadan dasar.
5. **Disiplin klaim:** tidak ada "tidak pernah terlewat", tidak ada "resmi" tanpa dasar, tidak ada serangan ke kompetitor tanpa bukti.
6. **Monetisasi:** paywall ditetapkan pemilik produk sebagai arah. Wedge tetap gratis; niat bayar divalidasi sebelum dibangun.
7. **Validasi lebih dulu:** wawancara, analisis ulasan, dan uji landing page berjalan paralel dengan spike teknis alarm, sebelum membangun besar.

---

## 1. Realitas Kompetitif

> Setiap angka diberi status verifikasi di Lampiran A. Angka toko berubah; periksa ulang sebelum dipakai di materi eksternal.

### 1.1 Muslim Pro adalah petahana yang harus digantikan

* Menurut `PRD-v2.md` (dicek 18 Desember 2026; **belum saya verifikasi ulang**): listing Google Play menunjukkan 100M+ unduhan, sekitar 1,9 juta ulasan, 4,4 bintang, dengan iklan dan pembelian dalam aplikasi.
* Cakupan jauh melampaui jadwal sholat: Quran dan audio, kiblat, kalender Hijriah, pelacak, doa dan dzikir, konten streaming, komunitas, donasi, panduan haji/umrah, pencarian halal. Pengalaman gratis ditopang iklan; Premium menghapus iklan dan membuka fitur tambahan.
* **Jejak privasi:** pada November 2020, investigasi Motherboard (Vice) menemukan data lokasi dari aplikasi ini mengalir ke X-Mode. Muslim Pro membantah menjual data ke militer AS dan menyatakan mengakhiri hubungan dengan mitra data.
* **Panduan komunikasi:** semua materi hanya menyatakan fakta yang dapat dibuktikan tentang **aplikasi kami sendiri**. Tidak ada tuduhan tak terverifikasi terhadap kompetitor.

### 1.2 "Bebas iklan dan privasi" bukan lagi pembeda

Dari listing toko (diverifikasi untuk iOS):
* **Pillars**: tanpa iklan, fokus privasi, widget, pelacak sholat, mazhab Asr, kiblat; monetisasi lewat langganan *Supporter* untuk fitur tambahan (tema dan sejenisnya).
* **Salam App**: bebas iklan dan fokus privasi, banyak metode hitung dan pemilihan mazhab, kalender 30 hari, widget, kiblat, Quran offline, dzikir dan doa.
* **Al-Islam | Islamic Pillars**: gratis, tanpa iklan, waktu sholat dihitung di perangkat, data tidak keluar perangkat.

**Konsekuensi:** hal berikut adalah *table stakes*, bukan moat: tanpa iklan, tanpa akun wajib, mode offline, waktu sholat dan kiblat, antarmuka bersih. **Kami tidak memosisikan diri sebagai "Pillars yang lebih privat" atau "Muslim Pro tanpa iklan".**

### 1.3 Peluang yang harus diuji

Ulasan publik memuat keluhan tentang iklan yang mengganggu, selisih waktu sholat, dan notifikasi tidak andal. Ini sinyal, bukan bukti permintaan pasar. Semuanya divalidasi lewat wawancara, analisis ulasan, dan beta terkendali (Bagian 16). Strategi tidak boleh dibangun di atas beberapa ulasan emosional.

### 1.4 Posisi yang ingin kami miliki

> **Pengalaman sholat yang paling transparan, paling dapat diverifikasi secara lokal, dan paling terukur keandalannya untuk pasar yang kami layani.**

Tidak ada fitur tunggal yang tak dapat ditiru. Pertahanan berasal dari akumulasi riwayat validasi, relasi sumber, cakupan uji perangkat, reputasi, dan distribusi.

---

## 2. Positioning, Janji Inti, dan Pagar Merek

**Pernyataan posisi:** Untuk Muslim yang mengatur ibadah hariannya lewat ponsel, ini adalah pendamping yang membuat waktu sholat dapat ditelusuri, pengiriman adzan transparan, dan data pribadi privat secara bawaan. Berbeda dengan aplikasi Islami serba-ada yang pengalamannya dibentuk iklan, umpan konten, atau akun cloud, alat ibadah inti kami tenang, dapat bekerja offline, dan dapat diverifikasi secara independen.

**Janji inti:** *Ketahui kenapa ini waktu sholatmu. Ketahui apakah adzanmu sudah siap. Ketahui apa yang dilakukan, dan tidak dilakukan, aplikasi ini terhadap datamu.*

**Headline uji (bukan klaim merek final):** *"Cek sumber waktu sholatmu. Uji kesiapan adzan di HP-mu. Ibadah tanpa iklan."*

**Pagar merek (wajib):**
* Jangan pernah mengklaim "100% akurat", "tidak pernah melewatkan sholat", atau "bekerja di semua perangkat Android".
* Jangan menyerang kompetitor dengan tuduhan tak terverifikasi.
* Jangan menyiratkan dukungan pemerintah, masjid, atau otoritas keagamaan tanpa izin tertulis.
* Jangan menyebut sebuah jadwal "resmi" kecuali otoritas terkait menetapkannya demikian. Jadwal hasil hitung **bukan** "resmi" dan **tidak** mendapat lencana "terverifikasi".
* Jangan menciptakan urgensi religius palsu untuk mendorong keterlibatan atau langganan.

---

## 3. Strategi: Fokus, Buktikan, Perluas

### 3.1 Tahap dan gerbang

| Tahap | Tujuan | Keluaran produk | Bukti yang dibutuhkan |
|---|---|---|---|
| **0. Penemuan dan kelayakan** (sekarang) | Memastikan masalahnya nyata, jalur data sah ada, alarm layak secara teknis | Wawancara, teardown, spike alarm, spike Billing, permohonan akses data, korpus fixture awal | **Gerbang G0** (lihat 3.2) |
| **1. Menangkan sholat** | Menjadi aplikasi tepercaya untuk jadwal dan adzan | MVP (Bagian 7) | Pengguna beralih alur sholat utamanya dan bertahan |
| **2. Menangkan ibadah harian** | Mengurangi kebutuhan aplikasi Islami kedua | Quran berlisensi, bookmark, fitur Ramadan/puasa lanjutan, doa dan dzikir | Pemakaian multifitur dan retensi lebih panjang |
| **3. Menangkan hubungan pendamping** | Menggantikan pemakaian Muslim Pro yang lebih luas | Utilitas terkurasi: iqamah masjid, mode bepergian, kalender, dsb. | Pemakaian berulang lintas kebutuhan tanpa merusak kepercayaan |
| **4. Menangkan ekosistem** | Standar dan infrastruktur kami bernilai bagi pihak lain | Registri sumber, paket data, suite uji, engine/SDK, integrasi institusi | ≥ 3 mitra desain eksternal berniat mengadopsi; idealnya ≥ 1 membayar atau menyalurkan distribusi |

Produk tidak boleh meluas hanya karena Muslim Pro memilikinya (lihat Bagian 20).

### 3.2 Gerbang G0 (sebelum implementasi penuh)

Semua berikut harus benar, diputuskan manusia:
1. Ada masalah berulang yang nyata (kriteria wawancara di Bagian 16).
2. Ada **jalur data lokal yang sah dan dapat dipelihara** untuk wilayah pilot, **atau** keputusan sadar untuk meluncurkan dengan jadwal hasil hitung berlabel jujur dan menerima konsekuensinya pada positioning.
3. Spike alarm menunjukkan keandalan layak dalam kondisi yang dinyatakan dan strategi izin dapat diterbitkan di Play (ADR-0002).
4. Spike Billing menghasilkan keputusan jalur privasi dan pembayaran (ADR-0003, ADR-0005).

### 3.3 Cara mengambil pengguna Muslim Pro

* **Beralih berisiko rendah:** pengguna menyimpan aplikasi lama selama beta, membandingkan berdampingan terhadap referensi lokal, lalu memutuskan.
* **Bukti sebelum kampanye:** laporan sumber, keandalan, dan privasi dipublikasikan sebelum kampanye besar.
* **Tidak mengklaim impor data aplikasi lain** kecuali ada mekanisme ekspor/impor resmi yang didukung.

---

## 4. Pasar dan Segmen

### 4.1 Beachhead

**Pengguna Android di Indonesia yang memeriksa waktu sholat setiap hari dan mengandalkan alarm ponsel, terutama yang membandingkan jadwal aplikasi dengan masjid atau jadwal resmi, atau yang pernah terganggu iklan atau kehilangan notifikasi.**

Indonesia dipilih karena Kemenag menyediakan layanan jadwal resmi dan Indonesia lebih dekat dengan pasar kami. **Akses data tidak dijamin** (Bagian 9). Malaysia berikutnya, memakai jadwal berbasis zona JAKIM setelah syarat penggunaan data dipastikan.

### 4.2 Segmen utama

* **A. Pengguna yang bergantung pada waktu sholat:** membuka aplikasi beberapa kali sehari atau mengandalkan notifikasi/widget; ingin jadwal sesuai otoritas atau masjid lokal; tidak mau berulang kali mengutak-atik pengaturan Android.
* **B. Pengganti yang peka kepercayaan:** terganggu iklan, akun wajib, atau praktik data tidak jelas; mau pindah jika **akurat dan andal**, bukan sekadar cantik; menginginkan bukti.
* **C. Minimalis praktis:** hanya jadwal, adzan, kiblat, mungkin Quran; tidak butuh umpan, streaming, gamifikasi.

### 4.3 Bukan target awal

Pengguna yang utamanya mencari video Islami, komunitas sosial, konten editorial luas, marketplace halal, jaringan perjalanan; pengguna yang butuh pendamping multi-platform lengkap hari pertama; institusi yang butuh sistem operasi masjid terkelola penuh.

---

## 5. Arsitektur Moat

**Lapisan 1: fondasi data sholat yang terverifikasi.** Registri sumber per negara/wilayah/jenis jadwal: otoritas, URL/API, cakupan, syarat penggunaan, tanggal terbit, periode berlaku, versi, checksum. Membedakan data resmi, data masjid, dan estimasi hasil hitung. Metodologi dan keterbatasan dipublikasikan.

**Lapisan 2: kecerdasan keandalan perangkat.** Suite uji Android berulang dan **matriks kompatibilitas perangkat fisik** (versi Android, produsen, model, skin OS, status izin, kondisi baterai, hasil). Hanya hasil agregat dan prosedur yang dapat direproduksi yang dipublikasikan. Ekspor diagnostik sukarela, tanpa telemetri diam-diam.

**Lapisan 3: verifikasi dan transparansi independen.** Instruksi verifikasi rilis, inventaris dependensi (SBOM), hasil audit jaringan, hasil fixture jadwal, daftar keterbatasan. Manifest rilis dan paket data bertanda tangan. Peninjau independen dapat mereproduksi pemeriksaan kunci.

**Lapisan 4: jaringan kepercayaan dan distribusi lokal.** Relasi dengan masjid, komunitas, organisasi Islam, dan pemegang data. Izin tertulis sebelum memakai nama, jadwal, atau logo institusi. Alur koreksi selisih jadwal. Pendukung lokal karena percaya prosesnya, bukan karena klaim yang tak bisa diperiksa.

**Lapisan 5: kepercayaan dan portabilitas pengguna.** Tanpa akun wajib, data lokal secara bawaan, ekspor/impor pengaturan, tanpa kunci vendor, riwayat publik koreksi dan insiden.

### 5.1 Apa yang moat dan apa yang bukan

| Kandidat | Status | Alasan |
|---|---|---|
| Tanpa iklan | *Table stakes* | Mudah ditiru |
| Mode offline | *Table stakes* | Berharga tetapi dapat direproduksi |
| UI bersih | Pembeda, bukan moat | Dapat disalin cepat |
| Algoritma waktu sholat | Kapabilitas yang diperlukan | Banyak pustaka dan aplikasi |
| Asal-usul sumber resmi | Calon moat | Butuh akses, pemetaan, validasi, pembaruan; **tidak eksklusif** bila otoritas memberi akses ke pihak lain |
| Riwayat uji OEM (matriks publik) | Calon moat | Menumpuk seiring waktu dan varian perangkat |
| Riwayat audit independen | Calon moat | Reputasi dan reproduksibilitas berakumulasi |
| Relasi institusional | Calon moat | Butuh kepercayaan berkelanjutan dan eksekusi lokal |
| Klaim "tanpa izin `INTERNET`" | **Bersyarat** | Sangat mudah diperiksa, tetapi hanya layak bila hasil Spike Billing dan ADR-0003 mengizinkan; jika tidak, klaim berpindah ke "nol lalu lintas pada alur inti" yang dibuktikan audit |
| Engine sebagai library terbuka | Opsi Stage 4 | Hanya bila ada permintaan eksternal nyata |

---

## 6. Prinsip Produk

1. **Otoritas sebelum kemudahan:** tampilkan asal dan jenis data waktu sholat; jangan diam-diam mengganti jadwal resmi dengan rumus.
2. **Kejujuran sebelum pemasaran:** bedakan terjadwal, diterima, dan terdengar; jelaskan apa yang bisa dan tidak bisa diketahui aplikasi.
3. **Privat secara bawaan:** tanpa SDK iklan, analitik perilaku, atribusi, lokasi latar belakang, atau akun wajib.
4. **Offline secara bawaan:** pengalaman sholat inti bekerja tanpa jaringan setelah data yang diperlukan terpasang.
5. **Kendali pengguna:** pilih lokasi manual, pilihan notifikasi eksplisit, penyesuaian terlihat, pengaturan dapat diekspor.
6. **Konten religius butuh asal-usul:** teks Quran, terjemahan, doa, hadis, dan konten edukasi wajib punya sumber terdokumentasi, pemilik tinjauan, dan hak penggunaan sebelum rilis.
7. **Antarmuka tenang:** tanpa konten pengganggu, pola gelap, rasa bersalah ber-gamifikasi, atau putaran keterlibatan.
8. **Ekspansi bertahap:** tidak ada fitur masuk roadmap hanya karena Muslim Pro memilikinya.

---

## 7. Ruang Lingkup MVP

### 7.1 Tujuan MVP

Membuktikan bahwa segmen pengguna Android tertentu akan **memindahkan alur jadwal sholat dan adzan utamanya** dari aplikasi yang ada, terutama Muslim Pro, karena pengalaman baru ini lebih tepercaya secara lokal, lebih transparan, dan lebih dapat diandalkan di perangkat mereka.

### 7.2 Yang MASUK

#### M1. Lokasi dan pemilihan sumber jadwal
* Pilih kota/wilayah manual **tanpa izin lokasi**; lokasi kasar sekali ambil bersifat opsional untuk menyarankan wilayah; tanpa lokasi latar belakang dan tanpa Google Play Services.
* Setiap wilayah dipetakan ke **sumber jadwal atau profil hitung yang jelas**. Bila wilayah tidak punya sumber tervalidasi, aplikasi menyatakannya dan menawarkan jadwal hitung **berlabel jelas** hanya bila pengguna menerima.
* **Kriteria penerimaan:** penyiapan selesai tanpa izin lokasi; wilayah, zona waktu, sumber, dan jenis jadwal terlihat di pengaturan; tidak ada lokasi yang dikirim ke server.

#### M2. Jadwal berbasis sumber
* Tampilkan Imsak, Subuh, Terbit, Dhuha, Dzuhur, Ashar, Maghrib, Isya; sholat berikutnya dan hitung mundur; tampilan harian dan bulanan.
* **Setiap jadwal menampilkan:** otoritas/penyedia, wilayah, versi dan periode berlaku, pembaruan lokal terakhir, dan **jenis**: *Resmi* (hanya bila ada izin dan data resmi), *Masjid* (bila ada izin), *Dihitung*, atau *Manual*.
* Opsi: mazhab Asr (Syafi'i/Hanafi), aturan lintang tinggi, *ihtiyati/offset* per waktu dengan label "penyesuaian manual" yang jelas dan tombol reset.
* Profil hitung (Kemenag, JAKIM, MWL, ISNA, Umm al-Qura, Karachi) berlabel **"Dihitung"**. Tidak ada lencana "Terverifikasi". Klaim hanya berbentuk "cocok dengan jadwal Kemenag di kota X" **dan hanya bila laporan fixture dipublikasikan**.
* **Kriteria penerimaan:**
  * Fixture sumber resmi cocok **persis** setelah normalisasi zona waktu/format (bila paket data resmi dipakai).
  * Fixture hitung memenuhi toleransi yang ditetapkan dalam spesifikasi kalkulasi. Hipotesis awal: ≤ 1 menit terhadap jadwal resmi pada kota uji; toleransi final ditetapkan setelah analisis.
  * Cakupan fixture: pilot 3 sampai 5 wilayah Indonesia sebelum beta; ≥ 10 kota Indonesia (WIB, WITA, WIT) sebelum 1.0; Malaysia ≥ 6 kota sebelum rilis Malaysia.
  * Mengubah kota, zona waktu, atau sumber memperbarui jadwal dan menjadwalkan ulang alarm secara konsisten.
  * Seluruh tes deterministik (zona waktu, tahun kabisat, pergantian tahun; DST bila relevan).

#### M3. Adzan dan notifikasi sholat
* Mode per sholat: adzan penuh, nada pendek, notifikasi saja, getar/senyap, mati.
* Penjadwalan lokal menggunakan jalur Android yang diizinkan (**strategi ditentukan ADR-0002**).
* Rekonsiliasi alarm setelah reboot, perubahan zona waktu/tanggal, pembaruan aplikasi, pembaruan data sumber, atau perubahan izin, sesuai event siklus hidup yang disediakan Android.
* **Model status (hanya tahap yang bisa diamati):**

| Status | Arti |
|---|---|
| `SCHEDULED` | Alarm terdaftar |
| `TRIGGER_RECEIVED` | Aplikasi menerima pemicu |
| `AUDIO_STARTED` | Pemutaran audio dimulai |
| `AUDIO_FAILED` | Audio gagal setelah pemicu; ada *fallback* notifikasi bila memungkinkan |
| `PERMISSION_BLOCKED` | Izin yang dibutuhkan tidak ada atau dicabut |
| `UNKNOWN_AFTER_OS_RESTRICTION` | Tidak ada bukti pemicu; kemungkinan pembatasan OS; penyebab tidak dapat dipastikan |

* Layanan latar depan **hanya** untuk pemutaran audio saat pemicu, **bukan** layanan persisten demi hitung mundur.
* **Kriteria penerimaan:** untuk perangkat uji yang didukung dengan izin lengkap, penerimaan pemicu dan awal pemutaran memenuhi ambang di Bagian 12; aplikasi **tidak pernah** melaporkan "adzan diputar" hanya karena alarm dijadwalkan dan **tidak pernah** mengklaim suara terdengar pengguna; status izin diperiksa ulang sebelum penjadwalan dan setelah callback sistem relevan; file audio hilang/korup memicu *fallback* tanpa *crash*.

#### M4. Diagnostik keandalan sholat
* Tampilkan status izin notifikasi, akses exact alarm (bila berlaku), dan pembatasan baterai (hanya bila dapat dikueri secara andal).
* Panduan per produsen **hanya** untuk kombinasi OS/perangkat yang telah diverifikasi, dengan tingkat keyakinan; tautan ke pengaturan sistem bila didukung, dengan panduan generik sebagai cadangan.
* Jelaskan keterbatasan: *force-stop*, izin dicabut pengguna, pembatasan produsen.
* Tombol "Uji adzan sekarang" dan **ekspor laporan diagnostik** lokal yang dapat dibagikan sukarela (tanpa lokasi dan tanpa pengenal perangkat).
* **Kriteria penerimaan:** setiap diagnostik punya sumber/API terdokumentasi dan tingkat keyakinan; **status tidak diketahui tidak pernah dilabeli "sehat"**; instruksi diberi versi dan diuji.

#### M5. Arah kiblat
* Bearing ke Ka'bah dari koordinat terpilih; bedakan arah sejati dan arah magnetik; panduan kalibrasi sensor; angka bearing dan kompas sederhana; mode arah statis bila tidak ada magnetometer.
* **Kriteria penerimaan:** tes unit pada koordinat referensi; fixture model magnetik terhadap data acuan dengan masa berlaku koefisien tercatat; keterbatasan sensor diungkapkan.

#### M6. Widget layar utama
* Minimal satu widget kecil "sholat berikutnya + sisa waktu"; varian jadwal harian ringkas bila stabil.
* Data lokal, diperbarui lewat mekanisme Android yang didukung; tanpa iklan, tanpa dorongan upgrade, tanpa permintaan akun.
* **Kriteria penerimaan:** widget menampilkan jadwal dan sumber yang sama dengan aplikasi dan diperbarui setelah perubahan sumber/lokasi/zona waktu dalam batas pembaruan platform.

#### M7. Trust Center (privasi dan verifikasi)
* Nyatakan data yang disimpan lokal; apakah ada koneksi jaringan dan untuk fungsi yang dimulai pengguna yang mana; versi aplikasi, tautan inventaris dependensi, versi dan checksum paket data; ringkasan privasi dan tautan kebijakan penuh; halaman "verifikasi rilis ini".
* **Kriteria penerimaan:** tidak ada SDK iklan, atribusi, analitik perilaku, atau pelaporan *crash* jarak jauh; alur inti tanpa lalu lintas eksternal; unduhan/pembaruan yang dimulai pengguna diungkap terpisah dan tidak mengirim lokasi atau pengenal persisten. Isi klaim izin mengikuti keputusan ADR-0003.

#### M8. Onboarding dan beralih dari aplikasi lain
* Setup di bawah dua menit: pilih negara dan wilayah, lihat sumber dan jenisnya, bandingkan jadwal hari ini, atur penyesuaian bila perlu, pilih preferensi adzan, pemeriksaan izin dengan penjelasan, lalu **pemeriksaan kesiapan** singkat.
* **Perbandingan berdampingan** dengan referensi resmi/lokal yang dipilih, dengan penjelasan penyebab selisih (sumber, lokasi, metode, zona waktu, penyesuaian).
* Daftar periksa mematikan notifikasi ganda di aplikasi lama **setelah** pengguna memverifikasi aplikasi baru.
* **Kriteria penerimaan:** ≥ 80% peserta uji dapat menyelesaikan setup tanpa bantuan (uji kegunaan).

#### M9. Mode Ramadan dasar dan Hijriah
* Alarm imsak/sahur dan hitung mundur iftar.
* Tanggal Hijriah mengikuti otoritas pilihan (mis. Kemenag/MABIMS, JAKIM, Umm al-Qura) dari data bertanda tangan; status penetapan ditampilkan ("perkiraan" vs "resmi"), karena otoritas dapat berbeda dalam menetapkan awal bulan.
* **Kriteria penerimaan:** data diverifikasi tanda tangannya sebelum dipakai; otoritas aktif dan status penetapan tampil jelas. *Wajib sebelum 1.0 publik (Ramadan 2028); boleh menyusul setelah alpha.*

#### M10. Cadangan pengaturan tanpa akun *(Should)*
* Ekspor/impor pengaturan sebagai berkas lokal lewat Storage Access Framework. Enkripsi ditunda.

### 7.3 Di LUAR MVP (ditunda, bukan ditolak selamanya)

Pembaca Quran lengkap, katalog audio, tafsir, hadis (kandidat prioritas Stage 2 setelah provenans, hak terjemahan, dan hak rekaman jelas; **ADR-0004**); pelacak sholat/streak, pelacak puasa lanjutan, doa dan tasbih; umpan sosial dan komunitas; video streaming, konten gaya hidup, jawaban agama berbasis AI; pencarian restoran halal, marketplace perjalanan, pembayaran zakat/sedekah; login wajib, profil cloud, sinkronisasi lintas perangkat; iOS, Wear OS, web, SDK, dasbor B2B; iklan dipersonalisasi, analitik perilaku, atribusi, lokasi latar belakang; jadwal masjid dan iqamah (Stage 3, dengan izin dan alur koreksi).

---

## 8. Perjalanan Pengguna

1. **Setup pertama (target < 2 menit):** lihat janji dan ringkasan privasi → pilih wilayah (atau lokasi sekali ambil opsional) → lihat sumber dan jenis jadwal → bandingkan hari ini → atur adzan → pemeriksaan izin dengan penjelasan → pemeriksaan kesiapan dan status jujur.
2. **Pemakaian harian:** dasbor sholat hari ini (sholat berikutnya, sisa waktu, semua waktu, asal sumber) → widget tanpa membuka aplikasi → notifikasi/adzan sesuai pilihan → bila belum terkonfigurasi, aplikasi menjelaskan penyebabnya, **bukan** menampilkan status hijau palsu.
3. **Beralih dari Muslim Pro:** jalankan berdampingan beberapa hari → bandingkan dengan referensi → selesaikan penyiapan adzan terpandu → matikan notifikasi ganda di aplikasi lama setelah yakin.

---

## 9. Strategi Data dan Sumber

### 9.1 Hierarki sumber (per yurisdiksi)

1. Jadwal/API resmi pemerintah atau otoritas keagamaan, **bila akses dan penggunaan yang diizinkan telah dipastikan**.
2. Jadwal resmi masjid/institusi, bila izin diberikan dan cakupan jelas.
3. Profil hitung lokal terdokumentasi, **berlabel "Dihitung"** dan bukan resmi.
4. Penyesuaian manual pengguna, berlabel milik pengguna.

**Aturan presedensi bila sumber berbeda:** aplikasi **tidak pernah mengganti sumber secara diam-diam**. Detailnya ditetapkan di ADR-0007.

### 9.2 Indonesia

Menurut `PRD-v2.md`, portal SIHAT Kemenag memerlukan pengajuan dan persetujuan sebelum token API diterbitkan (**belum terkonfirmasi oleh saya**). Terdapat pula API pihak ketiga yang mengaku bersumber dari Kemenag, tetapi **syarat hukumnya tidak jelas dan tidak boleh dijadikan dasar** klaim atau distribusi tanpa hak yang jelas.

**Gerbang:** jangan mengklaim "data resmi Kemenag" di produksi sebelum jalur akses resmi dan hak penggunaan (penyimpanan lokal, redistribusi dalam paket, atribusi, frekuensi pembaruan) terdokumentasi. Jika persetujuan tidak ada, jadwal berlabel "Dihitung" dan positioning disesuaikan.

### 9.3 Malaysia

JAKIM e-Solat menyajikan jadwal per zona. Sebelum rilis Malaysia: pastikan syarat pengambilan, penyimpanan, pembaruan, atribusi, dan redistribusi; jangan mengasumsikan situs publik berarti API atau lisensi data tak terbatas. Kebijakan pemetaan koordinat ke zona diputuskan dari fixture lintas kota.

### 9.4 Desain paket data

Setiap paket bertanda tangan memuat: identifier negara/wilayah, sumber dan jenis sumber, periode berlaku, tanggal terbit/pengambilan, zona waktu, catatan jadwal, URL/referensi sumber, versi dan hash isi, catatan lisensi dan atribusi, rujukan laporan validasi. Pembaruan harus **dimulai pengguna atau diungkap jelas**, bertanda tangan, dan dapat diverifikasi. Aplikasi tetap berfungsi dengan paket valid terakhir bila pembaruan tidak tersedia. Jalur pembaruan (impor berkas atau unduhan) mengikuti ADR-0003.

---

## 10. Persyaratan Teknis dan Platform

### 10.1 Strategi platform
* Android dulu. **Kotlin native dan Jetpack Compose** untuk rilis awal; KMP hanya bila uji kelayakan menunjukkan manfaat jelas. Keputusan final di **ADR-0006**.
* Logika domain sholat **murni dan terpisah dari Android** (tanpa `android.*`) agar dapat diekstrak ke KMP kelak.
* Tidak menanggung kompleksitas KMP demi kesetaraan iOS hipotetis sebelum ada bukti kecocokan pasar.
* Struktur modul diusulkan **minimal**: domain murni terpisah dari aplikasi; modul lain muncul bila ada kode nyata. Tidak ada modul kosong prematur.

### 10.2 Batas awal (usulan, dapat berubah setelah spike)
`prayer-domain` (tipe data, semantik sumber, kalkulasi, zona waktu), data lokal dan validasi paket bertanda tangan, verifikasi (hash, tanda tangan), keandalan (model status alarm dan klasifikasi diagnostik), lapisan platform Android (alarm, penerima, kanal notifikasi, audio; lokasi dan sensor), fitur (jadwal, kiblat, diagnostik), aplikasi (komposisi dan onboarding).

### 10.3 Kendala alarm Android
* Pilih `SCHEDULE_EXACT_ALARM` atau jalur lain yang diizinkan **hanya setelah** memeriksa persyaratan Android dan Google Play terkini untuk kasus penggunaan aktual. **Jangan mengasumsikan** `USE_EXACT_ALARM` otomatis diterima untuk aplikasi sholat. Keputusan di **ADR-0002**.
* Periksa izin sebelum penjadwalan dan tangani pencabutan; pencabutan `SCHEDULE_EXACT_ALARM` membatalkan alarm exact mendatang.
* Rekonsiliasi setelah event siklus hidup yang didukung.
* *Force-stop*, izin dicabut, notifikasi ditolak, perangkat mati, pembatasan produsen dapat menghalangi alert; aplikasi tidak menjanjikan penyembuhan diri selama OS menghalangi. Setelah *force-stop*, aplikasi mendeteksi dan melaporkan saat dibuka berikutnya.
* Tidak ada layanan latar depan persisten demi hitung mundur.

### 10.4 Jaringan dan offline
* Dasbor sholat, jadwal lokal, kalkulasi kiblat, data widget, diagnostik, dan pemutaran adzan **tidak boleh membutuhkan jaringan** setelah aset/data terpasang.
* **Nol lalu lintas eksternal pada alur inti** (dibuktikan packet capture pada instalasi bersih dan hangat).
* **Soal izin `INTERNET`:** keputusan ada di **ADR-0003**. Karena paywall direncanakan, *default* kerja adalah "tanpa lalu lintas pada alur inti, dibuktikan audit"; klaim tingkat izin hanya dipakai jika Spike Billing menunjukkan manifest tetap bersih.
* Tidak ada pelapor *crash* jarak jauh atau analitik perilaku di MVP; gunakan diagnostik yang diekspor pengguna dan data toko agregat.

### 10.5 Keamanan dan integritas
* Kunci versi dependensi dan verifikasi checksum/tanda tangan; inventaris dependensi (SBOM); inspeksi *merged manifest* dan blokir pengenal/library iklan dan analitik.
* Tanda tangani artefak rilis dan manifest paket data; validasi hash dan tanda tangan sebelum impor/pemakaian.
* Rahasia dan token API tidak berada di biner. Bila syarat sumber mengharuskan perantara, itu bertentangan dengan prinsip offline dan tanpa backend dan harus diputuskan eksplisit (ADR-0007).
* Build dapat direproduksi sebagai target menuju 1.0.

---

## 11. Persyaratan Privasi

* Tanpa akun wajib, tanpa SDK iklan atau penyajian iklan, tanpa analitik perilaku atau atribusi pihak ketiga, tanpa akses Advertising ID, tanpa izin lokasi latar belakang, tanpa unggah lokasi untuk kalkulasi biasa, tanpa penjualan atau monetisasi data pribadi.
* Pengaturan dan riwayat lokal tetap di perangkat kecuali pengguna mengekspornya.
* Program riset opt-in di masa depan harus terpisah dari klaim privasi inti, mati secara bawaan, minimal, terdokumentasi, dan dapat ditinjau independen. **Bukan bagian MVP.**
* **Penting:** "zero telemetry" tidak berarti dapat dibuktikan hanya dengan menyatakan tidak ada SDK. Verifikasi menggabungkan tinjauan sumber/dependensi, inspeksi *merged manifest*, packet capture runtime, dan prosedur uji terdokumentasi.

---

## 12. Persyaratan Non-Fungsional dan Gerbang Rilis

Ambang berikut adalah **target awal pilot**, bukan klaim tolok ukur industri; tinjau ulang setelah kohort uji pertama.

| Area | Target MVP | Metode ukur |
|---|---|---|
| Kecocokan jadwal resmi | 100% cocok persis dengan fixture acuan setelah normalisasi (bila paket resmi dipakai) | Fixture otomatis terhadap snapshot sumber yang disetujui |
| Kecocokan jadwal hitung | Dalam toleransi spesifik metode yang didokumentasikan (hipotesis ≤ 1 menit terhadap jadwal resmi pada kota uji) | Fixture astronomi deterministik dan pembanding independen |
| Operasi offline inti | Semua alur inti berjalan di mode pesawat setelah data/aset terpasang | Uji manual dan otomatis |
| Lalu lintas jaringan inti | 0 permintaan eksternal pada dasbor, kiblat, diagnostik, dan pemutaran adzan | Packet capture instalasi bersih dan hangat |
| Pendaftaran alarm | 100% benar pada uji terkendali dengan izin diberikan | Uji instrumented dan log lokal |
| Penerimaan pemicu alarm | **Gerbang publik: ≥ 98%** pada matriks perangkat yang dinyatakan; **target internal: ≥ 99,5%** pada uji soak lab | Pengulangan per perangkat/OS/profil izin; publikasikan penyebut dan kondisi |
| Awal pemutaran audio | **Gerbang publik: ≥ 98%**; target internal ≥ 99,5% | Instrumentasi status audio dan verifikasi perangkat fisik |
| Sesi bebas *crash* | ≥ 99,5% pada rilis pilot | Data toko agregat dan laporan bug yang dapat direproduksi |
| Onboarding | ≥ 80% peserta selesai tanpa bantuan | Uji kegunaan |
| Penggantian aplikasi utama | ≥ 40% pengguna pilot yang bertahan melaporkan memakai aplikasi ini sebagai aplikasi sholat/adzan utama pada hari ke-30 | Survei kohort sukarela |
| Retensi D30 | ≥ 25% pada kohort pilot | Panel studi sukarela/catatan riset opt-in, dengan keterbatasan dinyatakan |

### 12.1 Matriks uji
* **Awal (lab internal):** 5 perangkat fisik: referensi stok, plus 4 produsen agresif yang populer di pasar target (model dipilih dari data pasar lokal). Minimal 2 versi Android berbeda.
* **Pilot:** **10 sampai 12 perangkat** dipilih dari kohort beta aktual, mencakup beberapa versi Android dan keluarga OEM utama.
* **Per perangkat:** instalasi baru dan onboarding; izin diberikan, ditolak, lalu dicabut; kanal notifikasi dimatikan dan dihidupkan; penghemat baterai dan pembatasan latar belakang; reboot dan pembaruan aplikasi; perubahan zona waktu/tanggal; pembaruan dan rollback paket data; audio hilang/korup; proses dibunuh sistem; geser dari recents; *force-stop* (mendokumentasikan keterbatasan platform dan pemulihan setelah peluncuran berikutnya); mode pesawat selama periode uji.
* Uji soak: ≥ 14 hari berturut-turut pada perangkat lab.

### 12.2 Aturan rilis
Tidak ada rilis luas bila status sumber resmi ambigu, ada kegagalan notifikasi kritis tak terjelaskan, audit jaringan gagal, atau aplikasi melaporkan status sehat saat izin yang diperlukan tidak ada.

---

## 13. Metrik Keberhasilan

### 13.1 Metrik utama
* **Hasil (north star): Weekly Primary Prayer Companion Users (WPPCU)**, yaitu pengguna dalam kohort yang secara sukarela mengonfirmasi aplikasi ini sebagai aplikasi utama untuk jadwal dan adzan pada minggu itu. Diukur lewat panel sukarela dan survei berkala, **bukan** pelacakan diam-diam. Proksi bias sampel; wajib dilaporkan.
* **Indikator utama (mingguan, cepat): keandalan adzan** pada matriks lab (penerimaan pemicu dan awal pemutaran), dipantau sebagai metrik masukan.

### 13.2 Aktivasi
Penyelesaian setup; pemilihan sumber lokal tervalidasi; penyelesaian pemeriksaan kesiapan; mengaktifkan ≥ 1 notifikasi; menambahkan widget.

### 13.3 Kepercayaan dan kualitas
Laporan selisih jadwal per 1.000 pengguna pilot (diklasifikasikan per sumber/lokasi/metode); persen laporan yang diselesaikan dengan penjelasan/koreksi terdokumentasi; keberhasilan alarm per perangkat/OS/profil izin; persen status diagnostik terklasifikasi benar pada fixture; tingkat lulus audit privasi; skor kepercayaan yang dilaporkan pengguna.

### 13.4 Penggantian
Persen pengguna yang mengurangi atau berhenti mengandalkan Muslim Pro untuk jadwal/adzan; persen yang memakai aplikasi ini sebagai utama pada hari ke-30 dan ke-90; persen yang merekomendasikan; alasan paling umum tetap memakai Muslim Pro bersamaan.

### 13.5 Bisnis (wajib sebelum penskalaan, bukan gerbang pilot teknis)
Biaya per pengguna aktif per kanal; porsi instal organik; konversi rujukan; konversi premium dan kesediaan membayar (dari laporan penjualan toko dan eksperimen niat bayar); margin kontribusi; akuisisi dan retensi mitra institusi bila dijalankan.

---

## 14. Monetisasi

**Arah yang ditetapkan pemilik produk:** paywall akan dipakai. Detail ada di **ADR-0005**.

### 14.1 Prinsip
* Tanpa iklan. Jangan pernah menjual lokasi, kebiasaan ibadah, atau data pribadi.
* **Jangan memagari** jadwal inti, notifikasi adzan esensial, kiblat, diagnostik, Trust Center, dan akses Quran dasar (setelah Quran ada).
* Fitur berbayar harus menambah nilai, bukan mencabut hambatan buatan.
* Jangan mengasumsikan langganan berhasil hanya karena pengguna tidak suka iklan.

### 14.2 Kandidat aliran pendapatan (validasi sebelum dibangun)
1. **Dukungan sukarela atau pembelian sekali bayar ("Pro"):** kosmetik dan kenyamanan lanjutan (tema, gaya widget lanjutan, paket suara adzan berlisensi, banyak lokasi tersimpan, cadangan terenkripsi). Pillars memakai langganan *Supporter* untuk fitur serupa sebagai pembanding pasar.
2. **Layanan institusi:** distribusi jadwal terverifikasi, widget/layar masjid, dukungan; hanya setelah institusi memintanya.
3. **Infrastruktur pengembang:** SDK, registri sumber, suite uji; hanya setelah ada kesediaan adopsi dan bayar.
4. **Hibah** untuk audit dan perangkat uji (pendukung, bukan pendapatan utama).

### 14.3 Validasi niat bayar
Uji dengan **harga nyata** dan eksperimen *checkout* atau deposit yang berfungsi sebelum berkomitmen pada model. Harga disesuaikan daya beli regional.

### 14.4 Ketegangan yang harus diputuskan
* **Paywall vs sumber terbuka:** fitur premium dalam kode terbuka mudah dilewati; pilihan lisensi dan modul tertutup di ADR-0005.
* **Paywall vs klaim privasi tingkat izin:** Spike Billing menentukan (ADR-0003).

---

## 15. Go-to-Market

### 15.1 Peluncuran awal
* **Beta tertutup Android di beberapa wilayah Indonesia** tempat data sumber dapat divalidasi.
* Rekrut lewat jaringan pribadi, komunitas Muslim lokal, kontak masjid, dan komunitas Android/OEM.
* Minta peserta **tetap memakai aplikasi lama** pada awalnya; bandingkan jadwal dan alert dalam kondisi terkendali sebelum meminta mereka beralih.
* Halaman perbandingan transparan yang menjelaskan perbedaan sumber, wilayah, metode, dan pengaturan, **bukan** tuduhan tak terverifikasi.

### 15.2 Pesan akuisisi
Pimpin dengan **keterverifikasian dan keandalan**, bukan "tanpa iklan" saja. Gunakan "uji kesiapan" alih-alih menjanjikan pengiriman sempurna.

### 15.3 Aset distribusi
Direktori sumber sholat dan halaman asal-usul data; laporan kompatibilitas dan keterbatasan Android; penjelasan "Kenapa waktu sholatku berbeda?"; panduan "Apakah notifikasi adzanku sudah benar?" per merek (bersumber dari matriks OEM); paket pilot masjid/komunitas dengan validasi jadwal berizin; halaman perbandingan dengan bukti bertanggal.

### 15.4 Waktu
Ramadan 1448 diperkirakan mulai sekitar 8 Februari 2027 (penetapan resmi oleh otoritas masing-masing). Aplikasi tidak akan siap; gunakan periode ini untuk **menerbitkan panduan dan Matriks OEM v0, serta merekrut peserta beta**. Ramadan 1449 (sekitar akhir Januari 2028) adalah target kampanye utama.

---

## 16. Rencana Penemuan (Stage 0)

Berjalan **paralel** dengan spike teknis. Versi awal yang realistis untuk pengembang tunggal (perluas bila sinyal ambigu):

| Kegiatan | Awal | Perluasan |
|---|---|---|
| Wawancara terstruktur lintas ketiga segmen | ≥ 15 | 25 sampai 30 |
| Analisis ulasan kritis (Muslim Pro dan pesaing terdekat), dikode per tema dan wilayah | ≥ 200 | ≥ 500 |
| Teardown fitur dan onboarding pesaing di perangkat Android nyata | Muslim Pro, Pillars, Salam | + aplikasi lokal populer |
| Uji landing page atau prototipe klik pada janji inti | 1 putaran | Iterasi |
| Pengajuan akses data resmi dan konfirmasi syarat | Mulai segera | |
| Eksperimen niat bayar | Setelah prototipe | Harga nyata |

Catat untuk tiap partisipan: negara, keluarga perangkat, aplikasi saat ini, sumber yang dipakai untuk memverifikasi waktu sholat, kebiasaan alert, dan **peristiwa pasti yang membuat mereka beralih**. Sampel bersifat eksploratif, bukan representatif.

**Keluaran:** log keputusan dan input untuk G0.

---

## 17. Rencana Rilis (target, mengikuti gerbang)

| Waktu | Tonggak |
|---|---|
| Des 2026 sampai Feb 2027 | **Stage 0:** penemuan, spike alarm, Spike Billing, pengajuan akses data, korpus fixture awal → **G0** |
| Sekitar Ramadan 2027 | Publikasi panduan dan Matriks OEM v0; rekrutmen peserta beta. Alpha **hanya** bila G0 lulus dan engine siap; default: dilewati |
| Q2 2027 | Alpha tertutup Indonesia (3 sampai 5 wilayah, 50 sampai 200 peserta) |
| Q3 2027 | Beta terbuka dan laporan keandalan/sumber/privasi pertama |
| Q3 sampai Q4 2027 | **1.0 publik** setelah audit, build terverifikasi, dan gerbang rilis lulus |
| Q4 2027 | Stage 2 dimulai (Quran berlisensi bila ADR-0004 lolos) |
| Sekitar akhir Jan 2028 | **Ramadan 1449:** kampanye utama |

Tanggal bergeser mengikuti gerbang, bukan sebaliknya. Rincian fase teknis ada di `docs/ROADMAP.md`.

---

## 18. Risiko, Asumsi, dan Mitigasi

| Risiko / asumsi | Mengapa penting | Mitigasi / gerbang |
|---|---|---|
| Pengguna mengeluh iklan tetapi tidak beralih | Ketidakpuasan bukan niat beralih | Uji perilaku beralih nyata di beta, bukan sekadar sentimen wawancara |
| Pillars/Salam/Al-Islam sudah memenuhi kebutuhan yang sama | Posisi "tanpa iklan/privasi" bukan unik | Bedakan lewat asal-usul sumber lokal, bukti keandalan, dan distribusi lokal |
| Akses data resmi tidak tersedia atau dibatasi | Positioning sumber bergantung pada klaim jujur | Konfirmasi hak sebelum klaim "resmi"; persempit wilayah atau pakai "Dihitung" berlabel; moat bergeser ke keandalan dan verifikasi |
| Jadwal resmi berbeda dari hasil hitung | Kepercayaan religius bisa rusak oleh selisih diam-diam | Simpan jenis sumber, jelaskan perbedaan, jangan pernah mengganti diam-diam |
| Android/OEM memblokir alert latar belakang | Tidak bisa menjamin di semua kondisi | Diagnostik perangkat, keterbatasan eksplisit, matriks dukungan realistis, tanpa janji "tak terlewat" |
| Play menolak penggunaan exact-alarm | Distribusi bisa terhambat | Tinjau kebijakan terkini; jangan mengasumsikan `USE_EXACT_ALARM`; uji unggah lebih awal; alternatif di ADR-0002 |
| Paywall bertentangan dengan klaim tanpa izin `INTERNET` | Memengaruhi moat kepercayaan | Spike Billing; opsi di ADR-0003 |
| Pengguna mengharapkan Quran di aplikasi pengganti | MVP hanya sholat mungkin tidak menggantikan Muslim Pro | Posisikan Stage 1 jujur sebagai pengganti alur sholat; Quran prioritas Stage 2 |
| Masalah lisensi atau akurasi religius pada konten | Risiko kepercayaan dan hukum | Asal-usul, lisensi, pemilik tinjauan, proses perubahan sebelum rilis (ADR-0004) |
| Tanpa telemetri, analitik produk sulit | Visibilitas terbatas | Panel sukarela, data toko agregat, ekspor diagnostik eksplisit, keterbatasan dinyatakan |
| Kompetitor menyalin fitur yang terlihat | Pembeda fitur meluruh | Majemuk: asal-usul data, riwayat uji perangkat, jejak audit, kemitraan, distribusi |
| Perluasan menjadi aplikasi serba-ada terlalu dini | Menunda pembelajaran dan menaikkan biaya | Gerbang tahap dan kriteria penerimaan fitur |
| Kapasitas pengembang tunggal | Jadwal melar | Cakupan MVP kecil, gerbang ketat, validasi versi awal, alpha hanya bila siap |
| Satu bug kepercayaan | Merusak reputasi | Verifikasi otomatis di CI, audit, kejujuran saat insiden |

---

## 19. Kriteria Berhenti dan Berputar Haluan

Tujuan kriteria ini menghentikan pengeluaran pada tesis yang lemah, bukan merasionalisasi setiap hasil buruk.

**Hentikan atau putar haluan wedge saat ini bila salah satu berikut bertahan setelah satu iterasi terdefinisi:**

1. Kurang dari 20% narasumber berkualifikasi menggambarkan kepercayaan waktu sholat atau keandalan notifikasi sebagai masalah berulang yang berarti, dan tidak ada pekerjaan yang lebih kuat yang belum terlayani.
2. Kurang dari 20% pengguna beta yang aktif pada hari ke-30 menyatakan kini memakai produk sebagai aplikasi sholat/adzan utama.
3. Pengguna memuji kisah privasi tetapi tidak menyelesaikan setup, mengaktifkan notifikasi, atau kembali.
4. Tidak ada jalur data yang sah dan dapat dipelihara untuk proposisi berbasis sumber di wilayah peluncuran pertama (dan jadwal "Dihitung" berlabel tidak cukup membedakan).
5. Uji perangkat menunjukkan keunggulan keandalan atas alternatif tidak terukur atau tidak bisa dikomunikasikan dengan jujur, atau keandalan di OEM kunci di bawah 98% setelah semua strategi alternatif dicoba.
6. Strategi izin alarm tidak dapat diterbitkan di Play tanpa merusak keandalan.
7. Selisih sumber inti belum terselesaikan dan berisiko membuat pengguna mengikuti jadwal yang salah.

**Opsi berputar:** persempit ke segmen perangkat tertentu; menjadi utilitas jadwal terverifikasi dan diagnostik; bermitra dengan masjid atau institusi; ganti pasar awal. **Jangan** merespons retensi lemah dengan menambah fitur yang tak terkait.

---

## 20. Aturan Penerimaan Fitur Setelah MVP

Setiap fitur yang diusulkan harus menjawab "ya" pada setidaknya dua pertanyaan berikut dan tidak boleh melanggar prinsip produk:

* Apakah meningkatkan peluang pengguna memilih aplikasi ini sebagai pendamping Muslim utama?
* Apakah menyelesaikan pekerjaan pengguna yang sering dan penting?
* Apakah memperkuat kepercayaan, akurasi, keandalan, atau relevansi lokal?
* Apakah meningkatkan retensi atau distribusi organik berdasarkan bukti?
* Dapatkah dipelihara dengan kualitas sumber, lisensi, dan dukungan yang layak?

Tolak atau tunda fitur yang terutama menambah ukuran katalog, menit keterlibatan, atau tangkapan layar pemasaran tanpa memperbaiki pengalaman harian pengguna.

---

## 21. Keputusan Terbuka (sebelum persetujuan implementasi)

| # | Keputusan | Dicatat di |
|---|---|---|
| 1 | Negara peluncuran pertama dan 3 sampai 5 wilayah pilot | PRD / log keputusan |
| 2 | Jalur akses data resmi, caching/redistribusi yang diizinkan, jadwal pembaruan, atribusi | **ADR-0007** (baru) |
| 3 | Presedensi sumber saat resmi, masjid, dan hitung berbeda | **ADR-0007** |
| 4 | Stack: native-first vs KMP; struktur modul awal | **ADR-0006** (baru) |
| 5 | Strategi izin alarm dan perilaku audio | ADR-0002 |
| 6 | Izin `INTERNET` vs paywall dan jalur pembaruan data | ADR-0003 |
| 7 | Model bisnis, fitur premium, mekanisme pembelian, lisensi | ADR-0005 |
| 8 | Cakupan konten Quran dan pemilik tata kelola konten | ADR-0004 |
| 9 | Versi Android minimum berdasarkan kohort target dan hasil uji | Log keputusan |
| 10 | Pemilihan 10 sampai 12 perangkat uji dari distribusi pengguna nyata | Log keputusan |
| 11 | Apakah pengguna menginginkan audio adzan, notifikasi sederhana, atau keduanya, dan untuk sholat mana | Hasil penemuan |
| 12 | Apakah pengguna akan mendukung produk secara finansial tanpa iklan | Eksperimen niat bayar |
| 13 | Penggunaan *Android vitals* tingkat sistem (opt-in OS) dan cara pengungkapannya | Log keputusan |
| 14 | Nama produk final (setelah validasi positioning) | Log keputusan |

---

## 22. Definisi MVP Selesai

MVP siap untuk rilis publik terkendali hanya bila **semua** berikut benar:

* Wilayah peluncuran awal dan sumber jadwal terdokumentasi dan berizin sebagaimana mestinya.
* Aplikasi membedakan jadwal resmi, masjid, dihitung, dan disesuaikan manual.
* Fungsi jadwal dan kiblat lulus fixture deterministik.
* Perilaku notifikasi adzan lulus matriks perangkat yang dinyatakan; kegagalan dan keterbatasan diungkap.
* Diagnostik mengidentifikasi masalah izin/konfigurasi yang diketahui dan tidak menampilkan status "sehat" palsu.
* Fitur inti bekerja offline setelah data/aset yang diperlukan terpasang.
* Alur pengguna inti lulus audit nol-lalu-lintas-eksternal.
* Artefak verifikasi dependensi, manifest, integritas rilis, dan paket data tersedia.
* Tidak ada iklan, akun wajib, SDK analitik perilaku, SDK atribusi, atau pelacakan lokasi latar belakang.
* Pengguna pilot menunjukkan aktivasi, retensi, dan bukti peralihan aplikasi utama yang berarti.
* Halaman keterbatasan yang diketahui dan proses dukungan/koreksi telah aktif.

---

## Lampiran A: Status Bukti Kompetitif dan Faktual (per 18 Desember 2026)

| Klaim | Status verifikasi |
|---|---|
| Pillars: tanpa iklan, fokus privasi, widget, pelacak, mazhab Asr, kiblat; langganan Supporter untuk fitur tambahan | **Diverifikasi** (listing App Store iOS). Angka unduhan Android 500K+ dari `PRD-v2.md`, belum diverifikasi |
| Salam App: bebas iklan, fokus privasi, kalender 30 hari, widget, Quran offline | **Diverifikasi** (listing iOS menyebut 13 metode hitung; `PRD-v2.md` menyebut 24 metode untuk Android; perbedaan perlu dicek) |
| Al-Islam: gratis, tanpa iklan, hitung di perangkat | **Diverifikasi** (listing iOS) |
| Muslim Pro: 100M+ unduhan Play, ±1,9 juta ulasan, 4,4 bintang | Dari `PRD-v2.md`; **belum diverifikasi ulang**. Angka "170 juta" dari PRD 2.0 adalah klaim lintas platform dan **tidak dipakai lagi** |
| Insiden X-Mode 2020 dan bantahan Muslim Pro | **Diverifikasi** lewat laporan Vice dan Al Jazeera |
| Kemenag SIHAT memerlukan pengajuan/persetujuan token API | Dari `PRD-v2.md`; **tidak dapat saya konfirmasi** |
| API pihak ketiga yang mengaku bersumber dari Kemenag ada | **Ditemukan**; syarat hukum tidak jelas |
| JAKIM e-Solat menyajikan jadwal per zona | Dari `PRD-v2.md`; belum diverifikasi |
| Android 14: `SCHEDULE_EXACT_ALARM` ditolak secara default; `USE_EXACT_ALARM` dibatasi kebijakan Play | **Diverifikasi** (dokumentasi Android dan sumber terkait); kebijakan Play terbaru dari `PRD-v2.md`, perlu dicek |
| Play Billing hanya menambah `com.android.vending.BILLING` | **Belum konklusif**; perlu Spike Billing |
| Ramadan 1448 sekitar 8 Februari 2027 | Muhammadiyah menetapkan 8 Februari 2027; pemerintah menunggu Sidang Isbat |

## Lampiran B: Perubahan dari PRD 2.0 dan `PRD-v2.md`; Dokumen yang Perlu Disesuaikan

**Diambil dari `PRD-v2.md`:** peta kompetitor (Pillars, Salam, Al-Islam); hierarki sumber dan label jenis jadwal; model status adzan bertahap; pagar merek; Stage 0 penemuan dan uji niat bayar; kriteria berhenti berbasis pasar; aturan penerimaan fitur; Indonesia dulu; native-first; pemisahan penerimaan pemicu dan audio (98%).

**Dipertahankan dari PRD 2.0:** Imsak/Dhuha/mazhab Asr/lintang tinggi; Hijriah per otoritas; mode Ramadan; jadwal bertanggal dengan Ramadan 2027 dan 2028; matriks OEM publik; ADR dan gerbang eksekusi; target internal 99,5%.

**Dikoreksi dari PRD 2.0:** hapus lencana "Terverifikasi" untuk hasil hitung; hapus klaim "adzan tidak meleset"; ganti status `OK`/`FALLBACK_TONE`/`MISSED_OEM`; klaim "tanpa izin `INTERNET`" menjadi bersyarat; KMP tidak lagi terkunci; angka Muslim Pro disesuaikan.

**Dokumen yang tidak lagi sinkron dengan PRD 2.1 (belum diubah):**

| Dokumen | Bagian | Perlu disesuaikan |
|---|---|---|
| `AGENTS.md` | §1 stack terkunci KMP; G2 tanpa `INTERNET`; G3 modul | Native-first (ADR-0006); G2 bergantung ADR-0003; tambah aturan label jenis sumber dan larangan kata "resmi/terverifikasi" tanpa dasar |
| `docs/ARCHITECTURE.md` | §2 topologi modul; §4 kebijakan jaringan; §6 status alarm; §7 tabel | Struktur minimal; kebijakan jaringan bersyarat; model status baru; `AlarmLog` memakai status baru |
| `docs/ROADMAP.md` | Semua fase | Tambah Stage 0 penemuan paralel; Phase 1 tanpa kerangka modul kosong; target keandalan 98% publik; Indonesia dulu |
| `docs/adr/` | README, 0003, 0005 | Tambah ADR-0006 (stack) dan ADR-0007 (sumber data dan presedensi); sesuaikan indeks |
