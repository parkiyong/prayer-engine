# PRD 2.0 — "Adzan Kokoh": Verified Zero-Telemetry Prayer & Qibla Engine

| | |
|---|---|
| **Versi** | 2.0 (menggantikan PRD 1.0) |
| **Tanggal** | 18 Desember 2026 |
| **Status** | Draft untuk keputusan manusia |
| **Platform MVP** | Android (KMP untuk `core`, Compose untuk UI) |
| **Dokumen terkait** | `AGENTS.md`, `docs/ARCHITECTURE.md`, `docs/ROADMAP.md` (perlu disesuaikan), `docs/adr/` |

---

## 0. Ringkasan Eksekutif

**Ambisi:** menggantikan Muslim Pro sebagai aplikasi sholat yang dipercaya dan dipakai Muslim, dimulai dari Indonesia dan Malaysia.

**Realitas yang harus diterima:** Muslim Pro mengklaim lebih dari 170 juta unduhan di 190+ pasar. Aplikasi baru **tidak akan menang lewat paritas fitur**. Menang berarti menciptakan alasan memilih yang **secara struktural tidak bisa ditiru** oleh model bisnis mereka, lalu memperluasnya langkah demi langkah.

**Thesis dalam lima baris:**

1. Pengguna tidak berpindah aplikasi demi fitur baru. Mereka berpindah karena **kegagalan pada hal yang paling mereka butuhkan**: adzan yang tidak berbunyi, dan kepercayaan yang retak.
2. Kami membangun satu hal yang paling penting dengan kualitas yang tidak ada duanya: **adzan yang tidak meleset di HP yang paling agresif membunuh aplikasi**, dengan jadwal yang terbukti cocok dengan otoritas resmi.
3. Kami menjadikan privasi **bukti, bukan janji**: aplikasi **tanpa izin `INTERNET`**, yang bisa dicek siapa pun di halaman izin Play Store dalam satu detik.
4. Kami membangun aset yang tumbuh seiring waktu dan sulit disalin: **matriks keandalan OEM publik**, **suite regresi akurasi**, dan **dukungan institusi**.
5. MVP sengaja **lebih kecil**: kami membuang apa pun yang tidak memperkuat empat poin di atas (mushaf, murottal, cache, fitur sosial) sampai wedge terbukti.

---

## 1. Konteks Pasar & Kompetitor

> Data di bagian ini dikumpulkan Desember 2026 dari sumber publik. Verifikasi ulang sebelum dipakai di materi eksternal.

### 1.1 Muslim Pro (Bitsmedia Pte Ltd, Singapura)

* **Skala:** klaim lebih dari 170 juta unduhan di 190+ pasar (siaran pers 2025). Tersedia dalam Bahasa Indonesia dan Bahasa Melayu.
* **Model:** *freemium*. Paket Premium menawarkan pengalaman bebas iklan, bacaan dan audio offline, widget sholat yang dapat diatur, dan pelajaran interaktif. Harga bervariasi menurut negara dan sumber; kisaran puluhan dolar AS per tahun di AS.
* **Ekspansi portofolio:** Qalbox (konten streaming), Academy, misi bergamifikasi (*Quests*), Ramadan Companion, Halal Finder, layanan Umrah. Arah produknya adalah *lifestyle super-app*, bukan utilitas ibadah yang minimal.
* **Jejak privasi:** pada November 2020, investigasi Motherboard (Vice) menemukan aplikasi ini mengirim data lokasi granular ke X-Mode, pialang data yang menjual data ke kontraktor pertahanan AS. Muslim Pro menyebut tuduhan menjual data ke militer AS **tidak benar**, mengakui berbagi data anonim dengan X-Mode, dan menyatakan mengakhiri hubungan dengan seluruh mitra data. Apple dan Google kemudian melarang SDK X-Mode.

**Panduan komunikasi:** semua materi kami hanya boleh menyatakan fakta yang bisa dibuktikan tentang **aplikasi kami sendiri**. Kami **tidak** menyatakan hal yang tidak terbukti tentang kompetitor dan tidak menyerang nama mereka. Kami cukup memperlihatkan bukti (daftar izin, hasil pindaian, build yang dapat direproduksi) dan membiarkan pengguna membandingkan.

### 1.2 Mengapa celah ini struktural

Model bisnis Muslim Pro (iklan, langganan, streaming, komunitas, Halal Finder, layanan) **membutuhkan jaringan dan data**. Mereka tidak bisa menghapus izin `INTERNET` tanpa menghancurkan bisnisnya. Kami bisa, karena produk kami memang tidak bergantung padanya. Inilah wedge yang tidak bisa ditiru hanya dengan "menambahkan fitur privasi".

### 1.3 Titik nyeri pengguna yang kami kejar

| Nyeri | Bukti | Respons produk |
|---|---|---|
| Adzan tidak berbunyi atau terpotong di Xiaomi, Oppo, Vivo, Samsung, dll. | Dokumentasi platform (exact alarm dibatasi) dan perilaku OEM | **FR-2, FR-3**: adzan kokoh + diagnostik + matriks OEM |
| Ketidakpercayaan terhadap privasi lokasi | Insiden 2020 dan sikap diaspora | **FR-4**: Trust Center, tanpa `INTERNET`, build terverifikasi |
| Jadwal berbeda dari otoritas resmi (Kemenag/JAKIM) | Keluhan umum aplikasi sholat global | **FR-1**: kecocokan resmi yang terbukti dan dipublikasikan |
| Iklan dan *paywall* untuk fungsi dasar | Model freemium kompetitor | Inti **gratis dan bebas iklan selamanya** (lihat §8) |
| Tanggal Ramadan/Syawal berbeda antar-otoritas | Perbedaan kriteria (Kemenag/MABIMS, KHGT, Umm al-Qura) | **FR-7**: kalender Hijriah resmi per otoritas |

---

## 2. Positioning & Wedge

**Pernyataan posisi:**
> Untuk Muslim di Indonesia dan Malaysia yang adzannya pernah gagal berbunyi dan yang peduli ke mana data lokasinya pergi, **Adzan Kokoh** adalah aplikasi sholat yang adzannya tidak meleset, jadwalnya terbukti cocok dengan Kemenag dan JAKIM, dan **tidak punya izin internet sama sekali**. Berbeda dengan aplikasi serba-ada, kami hanya melakukan hal terpenting dan membuktikannya.

**Tiga janji yang bisa diuji publik:**
1. **Tepat waktu:** adzan berbunyi sesuai jadwal pada perangkat OEM agresif, dengan angka keandalan yang dipublikasikan.
2. **Cocok resmi:** setiap kota uji cocok dengan jadwal resmi dalam toleransi yang dipublikasikan.
3. **Tertutup rapat:** tanpa izin `INTERNET`, tanpa iklan, tanpa akun.

*Nama kerja "Adzan Kokoh" adalah placeholder; nama final diputuskan terpisah.*

---

## 3. Strategi "Mengalahkan Muslim Pro" dan Definisi Menang

Menang dicapai bertahap. Setiap tingkat harus lulus sebelum investasi besar ke tingkat berikutnya.

| Horizon | Sasaran | Bukti menang (hipotesis awal) |
|---|---|---|
| **H1 — Wedge** (MVP → 12 bulan setelah rilis publik) | Menjadi pilihan default untuk "adzan yang andal" di komunitas pengguna OEM bermasalah | Rating ≥ 4,7 dengan ≥ 1.000 ulasan; ulasan menyebut "adzan tepat" dan "tanpa izin internet"; matriks OEM jadi rujukan yang dikutip komunitas |
| **H2 — Beachhead** | Dominasi pencarian utilitas di Indonesia dan Malaysia | Peringkat organik 1 sampai 3 untuk pencarian jadwal sholat/adzan di Play Store ID dan MY; dukungan tertulis dari institusi (masjid besar, lembaga) |
| **H3 — Paritas esensial** | Menutup alasan "tapi aku butuh fitur X" | Mushaf teks berlisensi, iqamah masjid, Wear OS, mode masjid |
| **H4 — Platform & ekspansi** | Memperluas di luar beachhead | Engine dipakai pihak lain, iOS (PRD terpisah), pasar diaspora |

**Cara mengambil pengguna:**
* **Switcher onboarding (FR-8):** pindah dari aplikasi lama dalam kurang dari 60 detik, termasuk memadankan metode hitung agar jadwal terasa familiar dan mengingatkan mematikan notifikasi aplikasi lama agar tidak ada adzan ganda.
* **Bukti dulu, kampanye kemudian:** rilis laporan keandalan dan akurasi publik sebelum kampanye besar.
* **Kampanye "Cek izin aplikasi sholatmu":** mengajak pengguna melihat sendiri daftar izin aplikasi apa pun, bukan menyerang nama tertentu.

---

## 4. Target Pengguna & Job-to-be-Done

**Primer: "Pengguna yang pernah dikhianati adzannya"**
Pengguna Android di Indonesia dan Malaysia, banyak memakai perangkat OEM agresif, yang pernah terlewat adzan Subuh karena aplikasi terbunuh sistem. *JTBD:* "Ketika waktu sholat tiba, aku ingin adzan berbunyi tepat waktu, setiap hari, tanpa harus mengutak-atik pengaturan HP."

**Primer 2: "Pengguna sadar privasi"**
Orang yang melihat daftar izin sebelum memasang aplikasi, termasuk diaspora Muslim di Eropa dan AS (sekunder pada MVP). *JTBD:* "Aku ingin aplikasi sholat yang jelas tidak bisa mengirim lokasiku ke mana pun."

**Pengguna kuat (influencer):** pengurus masjid, ustaz komunitas, dan administrator grup OEM/Android. Mereka menjadi kanal distribusi dan kontributor matriks OEM.

---

## 5. Rencana Moat

| Moat | Mekanisme | Mengapa sulit ditiru | Metrik |
|---|---|---|---|
| **M1. Kepercayaan yang dapat diperiksa** | Tanpa izin `INTERNET`; build dapat direproduksi; sumber terbuka; SBOM; pindaian tracker publik; audit independen; Trust Center di dalam aplikasi | Kompetitor bermodel jaringan tidak bisa menghapus izin; klaim lain bisa disalin tetapi bukti yang konsisten tidak | Izin `INTERNET` = tidak ada di setiap rilis; 100% rilis disertai SBOM + checksum; 1 audit independen sebelum 1.0 |
| **M2. Data keandalan OEM** | Matriks kompatibilitas publik (`docs/oem-matrix/`) berisi perilaku per vendor/versi OS dan langkah perbaikan terverifikasi; kontribusi lewat paket diagnostik yang diekspor pengguna | Butuh waktu, perangkat fisik, dan komunitas; makin lama makin bernilai | Jumlah kombinasi perangkat/OS tercakup; jumlah kontributor; berapa kali dikutip |
| **M3. Akurasi resmi + endorsement** | Suite regresi golden fixture publik terhadap jadwal Kemenag/JAKIM; data Hijriah resmi per otoritas; dukungan institusi | Reputasi dan hubungan institusional tidak bisa disalin dengan kode | Kecocokan dalam toleransi di semua kota uji; jumlah institusi pendukung |
| **M4. Engine sebagai library** | `core:domain` + `core:contracts` dirilis sumber terbuka berlisensi permisif (keputusan lisensi di ADR) | Jika engine kami jadi acuan, kami menjadi bagian dari ekosistem | Jumlah proyek/aplikasi/layar masjid yang memakai engine |

**Prinsip:** setiap fitur MVP harus memperkuat setidaknya satu moat. Yang tidak, ditunda.

---

## 6. Ruang Lingkup MVP

### 6.1 Yang MASUK

#### FR-1: Mesin Waktu Sholat Terverifikasi
* Kalkulasi 100% lokal di `core:domain` (Pure Kotlin).
* Waktu: **Imsak, Subuh, Terbit, Dhuha, Dzuhur, Ashar, Maghrib, Isya**.
* Preset: **Kemenag RI** dan **JAKIM** sebagai preset **terverifikasi** (dengan fixture resmi dan lencana "Terverifikasi"); MWL, ISNA, Umm al-Qura, Karachi sebagai preset parameter standar berlabel "Standar" sampai fixture-nya ada.
* Opsi: mazhab Asr (Syafi'i/Hanafi), aturan lintang tinggi (berbasis sudut, 1/7 malam, tengah malam), *ihtiyati/offset* per waktu.
* Lokasi: pilih kota/koordinat manual, atau lokasi kasar sekali ambil (tanpa pelacakan latar belakang, tanpa Google Play Services).
* **Kriteria penerimaan:**
  * Fixture resmi untuk **≥ 10 kota di Indonesia** (mencakup WIB, WITA, WIT) dan **≥ 6 kota di Malaysia** (mencakup Semenanjung dan Borneo), lintas bulan dan tahun kabisat; selisih ≤ 1 menit terhadap jadwal resmi.
  * Kebijakan pemetaan koordinat ke zona JAKIM diputuskan berdasarkan hasil fixture dan didokumentasikan.
  * Suite regresi dan laporan akurasi dipublikasikan.
  * Seluruh tes deterministik di `commonTest` (zona waktu, DST, pergantian tahun).

#### FR-2: Adzan Kokoh (inti produk)
* Penjadwalan alarm, `ForegroundService` pemutar adzan, *Audio Focus*, dan *fallback tone* + notifikasi persisten bila audio gagal.
* Mode per waktu sholat: adzan penuh, nada pendek, notifikasi saja, mati.
* Penjadwalan hanya pada jendela dekat ke depan dan dihitung ulang dari mesin saat boot, perubahan zona waktu/jam, perubahan status izin, dan saat aplikasi dibuka.
* Log pemicuan lokal (`OK`, `FALLBACK_TONE`, `MISSED_OEM`) agar pengguna bisa mengaudit sendiri.
* Strategi izin alarm ditetapkan oleh **ADR-002** setelah Phase 0 spike.
* **Kriteria penerimaan:**
  * ≥ **99,5%** adzan terpicu dalam ±5 detik dari jadwal pada **uji soak 14 hari** di perangkat lab (≥ 4 perangkat OEM agresif berbeda), mencakup reboot, mode Doze, dan **geser dari recents**.
  * *Force-stop* sejati oleh pengguna secara desain membatalkan alarm Android; sistem wajib **mendeteksi kejadian itu saat aplikasi dibuka berikutnya**, mencatat `MISSED_OEM`, dan memberi panduan (diverifikasi di spike).
  * File audio korup memicu fallback tanpa *crash*.

#### FR-3: Diagnostik & Kesehatan Adzan
* Layar "Kesehatan Adzan": status izin alarm, notifikasi, *battery optimization*, dan kondisi spesifik vendor.
* Panduan perbaikan per vendor (Xiaomi/HyperOS, Samsung One UI, Oppo/ColorOS, Vivo, dll.) berikut *deep link* ke pengaturan sistem, bersumber dari matriks OEM publik.
* Tombol "Uji adzan sekarang".
* **Ekspor paket diagnostik** ke berkas lokal (model, versi OS, status izin, ringkasan log alarm; tanpa lokasi, tanpa identitas) yang dikirim sendiri oleh pengguna bila bersedia.
* **Kriteria penerimaan:** wizard penyiapan selesai dalam ≤ 3 menit pada tiap vendor yang tercakup; paket diagnostik tidak berisi lokasi atau pengenal perangkat.

#### FR-4: Trust Center
* Layar "Privasi & Bukti": daftar izin yang diminta aplikasi (tanpa jaringan), versi dan *checksum* build, cara memverifikasi build, tautan SBOM dan laporan pindaian.
* Tanpa izin `INTERNET`, `ACCESS_NETWORK_STATE`, atau `AD_ID` di *merged manifest*.
* **Kriteria penerimaan:** tugas verifikasi (`verifyNoInternetPermission`, dll.) lulus di setiap rilis dan hasilnya diterbitkan.

#### FR-5: Kompas Kiblat Lokal
* Arah kiblat dari koordinat; deklinasi magnetik dari WMM yang diimplementasikan sendiri; indikator kalibrasi sensor; mode arah statis bila tidak ada magnetometer.
* **Kriteria penerimaan:** fixture sudut kiblat untuk kota-kota uji dan fixture WMM terhadap data referensi; masa berlaku koefisien tercatat.

#### FR-6: Widget & Mode Ramadan
* Widget layar utama "sholat berikutnya", notifikasi persisten opsional.
* Mode Ramadan: alarm sahur dan imsak, hitung mundur iftar.
* **Kriteria penerimaan:** widget dan notifikasi memperbarui diri tanpa jaringan dan tanpa layanan latar belakang berlebihan.

#### FR-7: Kalender Hijriah Resmi per Otoritas
* Tanggal Hijriah mengikuti otoritas pilihan (mis. Kemenag/MABIMS, JAKIM, Umm al-Qura) dari data resmi bertanda tangan yang diimpor atau dibundel; *offset* manual sebagai penyesuaian terakhir.
* Pengingat awal Ramadan dan Syawal dengan catatan bila otoritas berbeda atau belum menetapkan.
* **Kriteria penerimaan:** data diverifikasi tanda tangan sebelum dipakai; antarmuka menyatakan jelas otoritas yang aktif dan status penetapan (perkiraan vs resmi).

#### FR-8: Onboarding "Pindah dalam 60 Detik"
* Tanpa akun: pilih negara → kota → selesai (≤ 2 ketukan untuk kasus umum).
* Default cerdas per negara (Kemenag di Indonesia, JAKIM di Malaysia) dengan penjelasan satu kalimat.
* Daftar periksa pindahan: samakan metode hitung, matikan adzan di aplikasi lama untuk menghindari adzan ganda, selesaikan penyiapan OEM sekali.
* **Kriteria penerimaan:** pengguna baru mencapai "adzan terjadwal dan sehat" dalam ≤ 3 menit termasuk penyiapan OEM.

#### FR-9: Cadangan Tanpa Akun
* Ekspor/impor pengaturan sebagai berkas JSON lokal melalui Storage Access Framework. Enkripsi opsional ditunda ke setelah MVP.

### 6.2 Yang KELUAR dari MVP (dan syarat membukanya)

| Ditunda | Alasan | Syarat dibuka |
|---|---|---|
| Pembaca mushaf dan terjemahan | Risiko lisensi dan reputasi besar; bukan wedge | ADR-004: sumber teks berlisensi jelas, checksum, tinjauan ahli. Target **v1.1** (teks saja) |
| Paket murottal | Hak cipta dan biaya distribusi | Sumber berlisensi; distribusi via impor berkas |
| Iqamah / jadwal jamaah masjid; Mode Masjid | Fitur kuat tetapi butuh data lokal | Setelah 1.0; menjadi sarana B2B dan endorsement institusi (H3) |
| Wear OS | Menambah permukaan pengujian | Setelah keandalan inti terbukti |
| iOS | Model alarm dan notifikasi iOS berbeda; PRD terpisah | Setelah H2 |
| Cache jadwal 30 hari di SQLite | Mubazir; jadwal dihitung deterministik (ADR-001) | Hanya bila ada bukti performa yang membutuhkannya |
| Ekspor terenkripsi, bookmark | Bergantung pada mushaf | Bersama mushaf |
| Halal finder, komunitas, konten gaya hidup, gamifikasi, fitur AI | Bertentangan dengan wedge dan prinsip jaringan | Tidak direncanakan |

---

## 7. Kebutuhan Non-Fungsional

* **Tanpa jaringan secara struktural:** tidak ada `INTERNET`/`ACCESS_NETWORK_STATE` di manifest mana pun; tidak ada API jaringan di kode (`verifyNoNetworkApis`). Packet capture adalah bukti tambahan, bukan satu-satunya.
* **Keandalan:** target di FR-2; jadwal dan adzan berjalan penuh dalam mode pesawat berkat kalkulasi lokal.
* **Auditabilitas:** dependensi minimal dan dikunci (`verification-metadata.xml`), build dapat direproduksi, SBOM, daftar alasan dependensi (`docs/DEPENDENCIES.md`).
* **Lokalisasi:** Bahasa Indonesia, Bahasa Melayu, dan Inggris sejak hari pertama.
* **Aksesibilitas:** dukungan skala font, kontras, dan TalkBack pada layar inti.
* **Efisiensi:** tanpa layanan latar belakang permanen di luar yang diperlukan alarm; konsumsi baterai tidak lebih dari wajar untuk aplikasi utilitas.
* **Konten sakral:** teks Al-Qur'an (bila nanti ada) hanya dari sumber berlisensi dengan checksum; tidak pernah diedit manual.

---

## 8. Model Bisnis (keputusan di ADR-005)

**Prinsip yang mengikat:** *fungsi inti gratis dan bebas iklan selamanya*. Bila kami memagari fitur utama, kami menyerahkan keunggulan terbesar atas kompetitor.

**Kendala nyata:** tanpa izin `INTERNET` dan tanpa akun, jalur pendapatan biasa terbatas. Perlu diverifikasi apakah Play Billing selaras dengan "tanpa izin internet" (dan dengan aturan G1 di `AGENTS.md`). Opsi yang perlu dievaluasi:

1. **Dukungan sukarela** lewat tautan atau kode QR yang membuka peramban (tidak butuh izin internet di aplikasi).
2. **Lisensi institusi** (Mode Masjid, layar jadwal, engine) untuk masjid dan lembaga; juga menjadi jalur endorsement.
3. **Edisi pendukung berbayar di listing terpisah** (kosmetik/tema), bila secara kebijakan dan operasional masuk akal.
4. **Hibah atau dukungan lembaga** untuk audit dan perangkat uji.

**Kebutuhan biaya yang perlu dianggarkan:** laboratorium perangkat fisik, audit independen, domain dan hosting statis untuk matriks OEM dan laporan.

---

## 9. Distribusi & Go-to-Market

* **Kanal teknis dahulu:** F-Droid/IzzyOnDroid, GitHub, dan komunitas Android/OEM (grup Telegram/WhatsApp/Facebook pengguna Xiaomi, Oppo, Samsung, dan sejenisnya) untuk beta awal.
* **Kanal institusi:** masjid, pesantren, lembaga; menyediakan "Mode Masjid" dan materi edukasi.
* **Kanal konten:** panduan "Adzan mati di HP kamu? Ini cara memperbaikinya per merek" yang bersumber dari matriks OEM (berfungsi sebagai SEO dan sumber kepercayaan).
* **Kanal bukti:** laporan keandalan dan akurasi publik per rilis; pindaian tracker dan SBOM.
* **Kanal Play Store:** setelah ulasan dan bukti terkumpul; halaman Data Safety yang jujur dan sederhana.
* **Disiplin pesan:** hanya fakta tentang aplikasi kami (lihat §1.1).

---

## 10. Metrik, Gerbang, dan Kriteria Berhenti

### 10.1 Metrik utama (tanpa telemetri dalam aplikasi)

Kami tidak mengirim data otomatis. Sumber metrik:
* **Lab soak:** hasil uji perangkat fisik terjadwal (sumber utama keandalan).
* **Kohort beta sukarela:** formulir dan paket diagnostik yang dikirim pengguna sendiri.
* **Sinyal toko:** instal, retensi, pencopotan, rating, dan ulasan dari Play Console dan sumber publik.
* **Keputusan terbuka:** apakah *Android vitals* tingkat sistem (opt-in pengguna di level OS, bukan SDK) boleh dipakai dan diungkap; perlu keputusan eksplisit.

| Metrik | Target awal (hipotesis) |
|---|---|
| **North Star: Adzan On-Time Rate** (lab soak) | ≥ 99,5% pada ≥ 4 OEM agresif |
| Kecocokan jadwal resmi | 100% kota uji dalam ≤ 1 menit |
| Penyelesaian onboarding hingga "sehat" | ≥ 90% kohort beta dalam ≤ 3 menit |
| Retensi hari-30 (Play Console) | Target ditetapkan setelah baseline beta |
| Rating Play Store | ≥ 4,7 |
| Cakupan matriks OEM | ≥ 30 kombinasi perangkat/OS pada 1.0 |
| Kontributor matriks | ≥ 20 sebelum 1.0 |

### 10.2 Gerbang

* **Gerbang GO/NO-GO Phase 0 (spike alarm):** (a) strategi izin alarm diterima oleh Play Console; (b) ≥ 99% keandalan 7 hari pada ≥ 3 perangkat OEM agresif; (c) pemulaian layanan audio dari alarm berfungsi di versi Android terbaru yang diuji. **Jika gagal:** kembali ke strategi alternatif di ADR-002 atau tinjau ulang cakupan sebelum menulis modul lain.
* **Gerbang rilis beta:** FR-1 sampai FR-4 lulus kriteria penerimaan; hasil lab dipublikasikan.
* **Gerbang rilis 1.0:** audit independen, build dapat direproduksi, pindaian tracker bersih, matriks OEM ≥ target.

### 10.3 Kriteria berhenti atau berputar haluan

* Keandalan di bawah 99% pada OEM kunci walau strategi alternatif sudah dicoba → wedge tidak terbukti; tinjau ulang.
* Play menolak strategi izin alarm yang bisa diterapkan tanpa merusak keandalan → ubah posisi produk (mis. fokus distribusi luar Play) atau hentikan.
* Retensi dan rekomendasi beta sangat rendah dibanding ekspektasi walau keandalan terbukti → masalah ada pada nilai produk atau distribusi, bukan teknis.

---

## 11. Rencana Rilis (target, mengikuti gerbang)

Perkiraan Ramadan 1448 dimulai sekitar **8 Februari 2027** (ditentukan oleh otoritas masing-masing negara). Ramadan 1449 diperkirakan sekitar akhir Januari 2028.

| Waktu (target) | Tonggak |
|---|---|
| Des 2026 sampai Jan 2027 | **Phase 0 spike** + keputusan ADR-002 (GO/NO-GO) |
| Sekitar Ramadan 2027 | **Alpha tertutup** hanya jika gerbang lulus: adzan + jadwal untuk 50 sampai 200 pengguna dari komunitas OEM. Jika belum siap, **jangan dipaksakan**; lewati Ramadan ini |
| Q2 2027 | Beta terbuka (F-Droid/IzzyOnDroid + uji terbuka Play) |
| Q3 2027 | **1.0 publik** + audit + build terverifikasi + laporan keandalan dan akurasi |
| Q4 2027 | 1.1: mushaf teks berlisensi (bila ADR-004 lolos), iqamah masjid; persiapan Ramadan 2028 |
| Sekitar Jan 2028 | **Ramadan 1449**: kampanye utama |

---

## 12. Risiko Utama

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Kebijakan Play untuk izin alarm tepat waktu | Menentukan arsitektur FR-2 | Spike lebih awal; opsi alternatif di ADR-002; uji unggah ke Play Console di Phase 0 |
| Variasi OEM tak terduga | Keandalan turun | Lab perangkat fisik; matriks OEM; wizard per vendor; log lokal |
| Kapasitas pengembang tunggal | Jadwal melar | Scope MVP kecil; gerbang ketat; rilis alpha hanya bila siap |
| Lisensi konten (mushaf, audio, font) | Hukum dan reputasi | Tunda; ADR-004; sumber tercatat di `docs/SOURCES.md` |
| Perbedaan otoritas Hijriah | Kebingungan pengguna | Pilih otoritas eksplisit; label perkiraan vs resmi; data bertanda tangan |
| Respons kompetitor | Mereka menambah fitur privasi atau bebas iklan | Moat bersifat bukti struktural (tanpa `INTERNET`), bukan fitur |
| Satu bug kepercayaan | Merusak reputasi "terverifikasi" | Verifikasi otomatis di CI; audit; kejujuran saat insiden |
| Klaim pemasaran berlebihan | Reputasi dan hukum | Hanya fakta tentang aplikasi sendiri (§1.1) |
| Tidak adanya telemetri menghambat belajar | Keputusan buta | Lab soak, kohort beta, ekspor diagnostik sukarela, sinyal toko |

---

## 13. Keputusan Terbuka (butuh manusia)

1. **ADR-002:** strategi izin alarm, stream audio, perilaku DND (hasil spike).
2. **ADR-003:** pengesahan kebijakan tanpa `INTERNET` dan alur impor aset.
3. **ADR-004:** cakupan konten mushaf dan sumber berlisensi.
4. **ADR-005:** model bisnis dan kecocokan Play Billing dengan "tanpa izin internet".
5. Lisensi sumber terbuka untuk `core` (M4) dan tata kelola proyek.
6. Penggunaan *Android vitals* tingkat sistem (diperbolehkan atau tidak, dan bagaimana diungkapkan).
7. Nama produk final dan identitas merek.
8. Jadwal laboratorium perangkat dan anggaran audit independen.

---

## 14. Perubahan dari PRD 1.0

| Aspek | PRD 1.0 | PRD 2.0 | Alasan |
|---|---|---|---|
| Wedge | "Verified zero-telemetry" sebagai fitur | **Adzan andal + bukti privasi** sebagai posisi, dengan 4 moat terukur | Fitur privasi saja mudah disalin |
| Jaringan | "No implicit network", unduhan on-demand | **Tanpa izin `INTERNET`**; impor berkas | Bukti satu detik yang tidak bisa ditiru kompetitor |
| Cache 30 hari | Wajib (FR-2) | **Dihapus** (ADR-001) | Jadwal dihitung deterministik; cache hanya menambah bug |
| Mushaf, murottal | Di MVP | **Ditunda** ke v1.1 dengan syarat lisensi | Risiko tinggi, bukan wedge |
| Waktu sholat | 5 waktu | + Imsak, Terbit, Dhuha, mazhab Asr, lintang tinggi | Kebutuhan dasar Indonesia/Malaysia dan diaspora |
| Hijriah | *Offset* manual | **Kalender resmi per otoritas** bertanda tangan | Perbedaan penetapan Ramadan/Syawal |
| Widget | Tidak ada | **Masuk** | Fitur wajib yang paling sering dilihat |
| Force-stop | "Lulus uji force-stop" | **Dideteksi dan dilaporkan**, bukan dijamin | Force-stop sejati membatalkan alarm Android |
| Uji OEM | ≥ 3 skin | **Lab soak ≥ 4 OEM, 14 hari, ≥ 99,5%** + matriks publik | Keandalan adalah produknya |
| Metrik | Hanya gerbang engineering | **North Star + metrik pasar + kriteria berhenti** | Tanpa metrik pasar, tidak ada pembelajaran |
| Monetisasi | Tidak ada | **Prinsip dan opsi** (ADR-005) | Keberlanjutan |
| Distribusi | Tidak ada | **Rencana GTM bertahap** | Utilitas hidup dari distribusi |
| Telemetri | Dilarang total | Dilarang otomatis; **belajar lewat ekspor sukarela dan lab** | Menghindari kebutaan tanpa melanggar janji |
