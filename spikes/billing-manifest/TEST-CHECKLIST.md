# TEST-CHECKLIST.md — Daftar Periksa Uji Perangkat Fisik (Spike B: Play Billing)

Dokumen ini dijalankan oleh **manusia** pada perangkat Android fisik melalui jalur uji internal Google Play Console. Hasilnya diisikan ke bagian "Hasil Uji Perangkat Fisik" pada `REPORT.md` sebagai masukan untuk **ADR-0003** dan **ADR-0005**.

---

## Prasyarat
1. Akun Google Play Console aktif dengan aplikasi uji internal (applicationId disesuaikan atau buat listing uji internal khusus).
2. Buat satu produk sekali bayar (*one-time product / in-app product*) di Play Console, lalu cocokkan `TEST_PRODUCT_ID` di `BillingSpikeActivity.kt` (default: `pro_supporter_once_test`).
3. Tambahkan akun Google perangkat uji ke daftar **License Testers** di Play Console.
4. Bangun APK/AAB rilis yang ditandatangani dengan keystore uji, unggah ke jalur **Internal Testing**, dan instal pada perangkat fisik dari tautan opt-in Play Store.
5. Pastikan *merged manifest* rilis yang diunggah **tidak** diubah untuk menambah `INTERNET` atau `ACCESS_NETWORK_STATE` secara manual.

---

## Skenario Uji

| # | Skenario | Langkah | Pengamatan yang dicatat | Status (Manusia) |
|---|---|---|---|---|
| B1 | **Daftar izin di Play Store** | Buka halaman detail aplikasi uji di Play Store → "Tentang aplikasi ini" → "Izin aplikasi" (dan cek `adb shell dumpsys package <pkg>`) | Apakah `INTERNET` / "memiliki akses jaringan penuh" muncul? Izin apa saja yang tampil? | `[ ] Belum diuji` |
| B2 | **Koneksi & Query Produk (Online)** | Buka aplikasi → tekan **1. Connect** → **2. Query Product** | Catat `responseCode` dan apakah detail produk tampil tanpa `INTERNET` di manifest aplikasi | `[ ] Belum diuji` |
| B3 | **Alur Beli Uji Lisensi** | Tekan **3. Launch Billing Flow** → selesaikan pembelian dengan kartu uji (*Test card, always approves*) | Catat `responseCode`, apakah `onPurchasesUpdated` menerima `PURCHASED`, dan apakah `acknowledgePurchase` berhasil | `[ ] Belum diuji` |
| B4 | **Query Pembelian (Online)** | Tutup paksa aplikasi → buka lagi → **Connect** → **4. Query Purchases** | Apakah pembelian muncul dengan `state=1 (PURCHASED)` dan `acknowledged=true`? | `[ ] Belum diuji` |
| B5 | **Query Pembelian (Offline / Mode Pesawat)** | Aktifkan **Mode Pesawat** (Wi-Fi & seluler mati) → tutup paksa aplikasi → buka lagi → **Connect** → **4. Query Purchases** | Apakah cache lokal Play Store tetap mengembalikan pembelian? Catat `responseCode` dan jumlah pembelian | `[ ] Belum diuji` |
| B6 | **Offline setelah Reboot** | Masih dalam **Mode Pesawat** → **Reboot** perangkat → buka aplikasi → **Connect** → **4. Query Purchases** | Apakah hak akses tetap terbaca setelah reboot tanpa jaringan? | `[ ] Belum diuji` |
| B7 | **Pemulihan setelah Instal Ulang** | Hapus instalasi aplikasi → aktifkan jaringan → instal ulang dari jalur uji internal → **Connect** → **4. Query Purchases** | Apakah pembelian otomatis terpulihkan tanpa akun/backend aplikasi? | `[ ] Belum diuji` |
| B8 | **Refund / Pembatalan Uji** | Batalkan/refund pesanan uji di Play Console → buka aplikasi (online, lalu offline) → **4. Query Purchases** | Berapa lama sampai hak akses hilang? Bagaimana perilakunya? | `[ ] Belum diuji` |
| B9 | **Pengecekan Kebijakan Play (Opsi B / Donasi)** | Periksa kebijakan Play terkini untuk: (a) aplikasi kunci berbayar terpisah (Opsi B ADR-0003), (b) tautan donasi eksternal (M5 ADR-0005) | Catat tautan resmi dan ringkasan kepatuhan | `[ ] Belum diuji` |

---

## Catatan Pengisian
* Lampirkan salinan log dari layar `BillingSpikeActivity` dan keluaran `adb shell dumpsys package <pkg> | grep -A 30 "requested permissions:"`.
* Jangan menyimpulkan "lolos" sebelum B1–B7 dicoba pada minimal 1 perangkat Android fisik.
