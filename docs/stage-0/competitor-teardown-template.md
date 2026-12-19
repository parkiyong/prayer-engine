# Templat Teardown Pesaing di Perangkat Android Nyata (Stage 0)

Acuan: `docs/PRD.md` (v2.1) §1 & §16.
Target awal: **Muslim Pro**, **Pillars**, **Salam App**, ditambah 1–2 aplikasi sholat populer di Indonesia.
**Aturan:** Semua pengamatan wajib berasal dari instalasi nyata di perangkat Android fisik oleh manusia (catat versi aplikasi, tanggal, dan perangkat). Jangan menuliskan tuduhan tak terverifikasi.

---

## 1. Metadata Pengujian
* **Nama aplikasi & package ID:**
* **Versi aplikasi:**
* **Tanggal diuji:** `YYYY-MM-DD`
* **Perangkat uji & versi Android / skin OS:**
* **Wilayah uji (kota/kabupaten):**

---

## 2. Daftar Periksa Teardown

| Aspek | Pertanyaan yang diamati | Temuan faktual | Bukti (tangkapan layar / log) |
|---|---|---|---|
| **Onboarding & waktu setup** | Berapa langkah & berapa detik dari buka pertama sampai jadwal + notifikasi aktif? Apakah dipaksa login/akun? | | |
| **Izin yang diminta** | Izin apa saja di Play Store & saat runtime (Lokasi, `INTERNET`, `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM`, Notifikasi, `AD_ID`)? | | |
| **Sumber waktu sholat** | Apakah aplikasi menampilkan asal sumber (Kemenag/rumus)? Bisakah dilihat jenisnya (resmi vs hitung)? | | |
| **Kecocokan terhadap referensi lokal** | Bandingkan 5 waktu sholat hari ini + Imsak terhadap jadwal resmi Kemenag kota uji. Catat selisih (menit) per waktu. | | |
| **Pengaturan adzan & diagnostik OEM** | Ada uji adzan? Ada panduan baterai/OEM? Apa yang terjadi jika izin alarm/notifikasi ditolak? | | |
| **Perilaku offline (Mode Pesawat)** | Apakah jadwal, kiblat, dan adzan tetap jalan saat mode pesawat setelah setup? | | |
| **Iklan & gangguan UX** | Di mana iklan muncul? Apakah mengganggu akses jadwal? Ada pop-up upgrade agresif? | | |
| **Monetisasi / Paywall** | Model harga di Indonesia (IDR, bulanan/tahunan/sekali bayar)? Fitur apa yang gratis vs berbayar? | | |
| **Widget** | Ukuran & tampilan widget? Apakah memuat iklan atau dorongan upgrade? | | |
| **Kelebihan yang wajib kita hormati** | Apa yang mereka lakukan dengan sangat baik (jangan meremehkan kompetitor)? | | |

---

## 3. Ringkasan Posisi Relatif (Diisi Manusia)
* **Celah nyata yang terlihat:**
* **Risiko jika kita hanya meniru:**
* **Implikasi untuk MVP `prayer-engine`:**
