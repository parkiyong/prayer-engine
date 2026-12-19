# Lembar Kode Tema Ulasan Pengguna (Stage 0)

Acuan: `docs/PRD.md` (v2.1) §1.3 & §16.
Target awal: **≥ 200 ulasan kritis** (perluas ke ≥ 500 bila sinyal ambigu) dari Muslim Pro dan pesaing terdekat (Pillars, Salam App, aplikasi lokal populer).

> **Aturan kepatuhan:** Ikuti ketentuan layanan Google Play / toko aplikasi. **Jangan melakukan scraping agresif atau otomatis yang melanggar ToS.** Gunakan ekspor manual, pencatatan langsung dari tampilan toko, atau jalur resmi yang diizinkan.

---

## 1. Taksonomi Kode Tema (Codebook)

| Kode | Tema | Definisi / Contoh |
|---|---|---|
| `T-ADZAN-MISS` | Adzan/notifikasi tidak berbunyi atau terlambat | Tidak bunyi saat layar mati, setelah reboot, atau setelah pembaruan OS/aplikasi |
| `T-ADZAN-OEM` | Masalah baterai / izin OEM | Menyebut Xiaomi/Redmi/Samsung/Oppo/Vivo, autostart, optimasi baterai |
| `T-TIME-DIFF` | Selisih waktu sholat | Berbeda dari masjid lokal / Kemenag / JAKIM; kebingungan metode hitung |
| `T-ADS-INTRUSIVE` | Iklan mengganggu | Iklan layar penuh, iklan suara/video, iklan tidak pantas, menghalangi melihat jadwal |
| `T-PRIVACY-TRUST` | Kekhawatiran privasi / pelacakan | Isu data lokasi, izin berlebihan, permintaan akun wajib |
| `T-PAYWALL-FRICTION` | Keluhan paywall / langganan | Fitur dasar dipagari, harga langganan terlalu mahal, agresif mendorong upgrade |
| `T-BLOAT` | Aplikasi terasa berat / penuh fitur tak perlu | Umpan konten, video, notifikasi promosi, ukuran besar |
| `T-QIBLA` | Masalah kompas / kiblat | Arah tidak konsisten, kalibrasi gagal |
| `T-QURAN-NEED` | Kebutuhan Quran / fitur pendamping | Alasan bertahan di aplikasi lama karena mushaf/audio/tracker |
| `T-SWITCH-TRIGGER` | Pemicu eksplisit beralih / uninstall | Menyatakan secara jelas "pindah ke X karena..." atau "uninstall setelah..." |

---

## 2. Templat Tabel Pencatatan (Salin ke CSV / Spreadsheet)

```csv
review_id,tanggal_ulasan,aplikasi,rating_bintang,negara_bahasa,perangkat_bila_disebut,versi_android_bila_disebut,kode_tema_utama,kode_tema_sekunder,pemicu_peralihan,ringkasan_fakta,catatan_sumber
R001,YYYY-MM-DD,Muslim Pro,1,ID,, ,T-ADZAN-MISS,T-ADS-INTRUSIVE,"Uninstall karena adzan Subuh 3 hari tidak bunyi","[ringkasan netral, tanpa salin data pribadi pengulas]",Play Store manual
```

---

## 3. Ringkasan Agregat (Diisi Manusia Setelah Pengkodean)

| Aplikasi | Jumlah ulasan dikode | Top 3 tema | Persen menyebut `T-ADZAN-*` | Persen menyebut `T-TIME-DIFF` | Persen menyebut `T-ADS-*` / `T-PRIVACY-*` |
|---|---|---|---|---|---|
| Muslim Pro | *isi* | *isi* | *isi* | *isi* | *isi* |
| Pillars | *isi* | *isi* | *isi* | *isi* | *isi* |
| Salam App | *isi* | *isi* | *isi* | *isi* | *isi* |
| Aplikasi lokal (sebutkan) | *isi* | *isi* | *isi* | *isi* | *isi* |
