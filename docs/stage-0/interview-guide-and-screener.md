# Panduan Wawancara & Penyaring Peserta (Stage 0)

Acuan: `docs/PRD.md` (v2.1) §4.2 (Segmen Utama), §16 (Rencana Penemuan), §19 (Kriteria Berhenti #1).
Target awal: **≥ 15 wawancara terstruktur** lintas tiga segmen (perluas ke 25–30 bila sinyal ambigu). Sampel bersifat eksploratif, bukan representatif statistik.

---

## 1. Penyaring Peserta (Screener)

Gunakan 5 pertanyaan singkat ini sebelum menjadwalkan sesi (target durasi wawancara: 20–30 menit):

1. **Perangkat utama:** Apakah HP utama Anda saat ini Android? (Catat merek & model, mis. Xiaomi/Redmi/POCO, Samsung seri A, Oppo/Realme, Vivo, Infinix/Tecno, Pixel).
2. **Negara & kota:** Anda tinggal di kota/kabupaten mana saat ini? (Prioritas pilot: Indonesia, 3–5 wilayah terpilih).
3. **Frekuensi pemakaian:** Dalam 7 hari terakhir, seberapa sering Anda memeriksa jadwal sholat atau mengandalkan alarm/notifikasi adzan di HP? *(Lolos bila ≥ beberapa kali per minggu).*
4. **Aplikasi saat ini:** Aplikasi jadwal sholat/adzan apa yang Anda pakai sekarang? *(Catat: Muslim Pro, Pillars, Salam App, aplikasi lokal, situs web, kalender masjid, dll.)*
5. **Klasifikasi segmen (berdasarkan jawaban awal):**
   * **Segmen A (Bergantung waktu sholat):** membuka aplikasi beberapa kali sehari / mengandalkan widget & alarm; membandingkan dengan masjid/jadwal resmi; terganggu pengaturan baterai OEM.
   * **Segmen B (Pengganti peka kepercayaan):** terganggu iklan, akun wajib, atau isu privasi; menuntut bukti keandalan & akurasi, bukan sekadar desain bersih.
   * **Segmen C (Minimalis praktis):** hanya ingin jadwal, adzan, kiblat (dan mungkin Quran nanti); tidak memakai umpan sosial/video/gamifikasi.

---

## 2. Profil Catatan Wajib per Partisipan

| Kolom | Isi |
|---|---|
| ID Partisipan | `P01`, `P02`, ... (anonim) |
| Tanggal | `YYYY-MM-DD` |
| Segmen | `A` / `B` / `C` |
| Negara & Kota/Kabupaten | |
| Merek, Model, & Versi Android | |
| Aplikasi sholat saat ini (utama & cadangan) | |
| Sumber referensi untuk memverifikasi waktu sholat | *(mis. suara masjid dekat rumah, jadwal Kemenag, kalender dinding, aplikasi lain)* |
| Kebiasaan alert (adzan penuh / nada pendek / notifikasi / getar / untuk sholat mana) | |
| **Peristiwa pasti yang pernah membuat mereka beralih / mempertimbangkan beralih** | |

---

## 3. Skrip Pertanyaan Terstruktur (Hindari Pertanyaan Mengarahkan)

> **Aturan wawancara:** Jangan menjual ide produk di 15 menit pertama. Tanyakan **peristiwa nyata** dalam 30 hari terakhir, bukan pendapat hipotetis ("Apakah Anda mau...").

### Bagian A — Kebiasaan harian (5 menit)
1. Ceritakan terakhir kali Anda mengecek waktu sholat di HP. Aplikasi apa yang dibuka, lewat widget atau ikon aplikasi?
2. Untuk 5 waktu sholat (dan imsak/sahur saat Ramadan), waktu mana saja yang notifikasi/adzannya benar-benar Anda aktifkan? Pakai suara adzan penuh, nada pendek, atau notifikasi biasa?

### Bagian B — Masalah akurasi & sumber jadwal (7 menit)
3. Pernahkah jadwal di aplikasi Anda berbeda dengan suara adzan masjid sekitar atau jadwal resmi (mis. Kemenag)? Kapan terakhir kali terjadi dan berapa menit bedanya?
4. Ketika beda, apa yang Anda lakukan saat itu? Bagaimana Anda tahu mana yang benar?
5. Apakah Anda tahu saat ini aplikasi Anda memakai metode hitung atau sumber jadwal apa?

### Bagian C — Masalah keandalan adzan & OEM (7 menit)
6. Dalam 30 hari terakhir, pernahkah alarm/adzan di HP tidak berbunyi atau terlambat padahal seharusnya menyala? Ceritakan kejadiannya (layar mati, setelah restart, mode hemat baterai, dsb.).
7. Apa yang Anda lakukan untuk memperbaikinya? Berapa lama dan apakah berhasil permanen?

### Bagian D — Iklan, privasi, & pemicu peralihan (6 menit)
8. Apa hal yang paling mengganggu dari aplikasi sholat yang Anda pakai sekarang?
9. Pernahkah Anda mencoba pindah ke aplikasi sholat lain? Kenapa akhirnya jadi pindah atau kembali ke aplikasi lama?
10. **Pemicu pasti:** Peristiwa apa yang membuat Anda benar-benar mematikan notifikasi aplikasi lama dan pindah sepenuhnya?
11. Jika sebuah aplikasi baru tidak punya iklan dan lebih andal untuk jadwal/adzan, tetapi **belum punya pembaca Al-Qur'an di versi awal**, apakah Anda tetap mau memakainya khusus untuk jadwal/adzan?

### Bagian E — Niat bayar (5 menit, tanpa memaksa)
12. Pernahkah Anda membayar (sekali bayar atau langganan) untuk aplikasi Islami atau utilitas Android? Berapa dan untuk fitur apa?
13. Jika fitur inti (jadwal, adzan, kiblat, diagnostik) gratis tanpa iklan, fitur tambahan apa — jika ada — yang menurut Anda pantas dibayar sekali bayar (mis. tema, widget lanjutan, paket suara adzan, cadangan terenkripsi)?

---

## 4. Kriteria Evaluasi Menuju Gerbang G0 (`PRD 2.1 §19 #1`)

* Hitung persentase narasumber berkualifikasi yang **secara spontan atau berbasis peristiwa nyata** melaporkan masalah berulang pada kepercayaan waktu sholat atau keandalan notifikasi/adzan.
* **Sinyal berhenti / putar haluan:** jika **< 20%** narasumber berkualifikasi menggambarkan kedua hal tersebut sebagai masalah berulang yang berarti, dan tidak ditemukan pekerjaan pengguna yang lebih kuat yang belum terlayani.
