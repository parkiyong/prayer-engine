# Matriks Kompatibilitas OEM v0 — Hasil Uji Fisik Spike A (Templat)

| | |
|---|---|
| **Status** | **BELUM DIISI** — menunggu hasil uji perangkat fisik dari manusia |
| **Acuan** | `spikes/alarm-spike/SCENARIOS-AND-SHEET.md`, `docs/PRD.md` §12 & §15.4, `docs/adr/0002-exact-alarm-strategy.md` |
| **Tujuan** | Menjadi dasar keputusan `ADR-0002` (G0) dan draf panduan publik *"Apakah notifikasi adzanku sudah benar?"* per merek menjelang Ramadan 1448 |

---

## 1. Ringkasan Per Perangkat & Varian (Soak ≥ 7 Hari)

| Produsen & Model | Skin OS | Versi Android (API) | Varian Diuji (`V1`/`V2`/`V3`/`V4`) | Pengaturan Baterai / Vendor | Terjadwal (N) | `TRIGGER_RECEIVED` (%) | `AUDIO_STARTED` (%) | Median / P95 `delta_ms` | `UNKNOWN_AFTER_OS_RESTRICTION` | Catatan Keterbatasan |
|---|---|---|---|---|---|---|---|---|---|---|
| *(contoh: Xiaomi Redmi ...)* | *HyperOS ...* | *14 (API 34)* | *isi* | *Default / Tanpa batasan* | *isi* | *isi* | *isi* | *isi* | *isi* | *isi* |

---

## 2. Pengaturan Vendor yang Terverifikasi Perlu Diubah Pengguna

Catat hanya langkah yang **benar-benar ada dan diuji** di perangkat tersebut (untuk dipakai sebagai panduan di `PRD.md` M4 & M8):

| Merek / Skin OS | Nama Pengaturan Aktual di UI | Langkah Tepat (Menu → Submenu) | Estimasi Waktu Setup | Tingkat Keyakinan |
|---|---|---|---|---|
| Xiaomi (HyperOS / MIUI) | *isi* | *isi* | *isi* | *Tinggi / Sedang / Perlu cek ulang* |
| Samsung (One UI) | *isi* | *isi* | *isi* | *isi* |
| Oppo / Realme (ColorOS / Realme UI) | *isi* | *isi* | *isi* | *isi* |
| Vivo / Infinix / Tecno | *isi* | *isi* | *isi* | *isi* |

---

## 3. Catatan Perilaku Khusus Platform (Android 14 / 15+)
* **Pemulaian `ForegroundService` dari `AlarmReceiver`:** *(isi hasil uji)*
* **Perilaku `BOOT_COMPLETED` (Android 15+):** *(isi hasil uji)*
* **Deteksi pasca-*force-stop*:** *(isi hasil uji)*
* **Uji unggah Play Console (V1 vs V2 vs V3):** *(isi hasil uji)*
