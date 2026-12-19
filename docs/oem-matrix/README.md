# Matriks Kompatibilitas OEM (`docs/oem-matrix/`)

Direktori ini menyimpan hasil pengujian keandalan alarm/adzan pada **perangkat Android fisik** (diisi oleh manusia, bukan oleh agen).

## Aturan Pengisian
1. **Hanya data nyata dari perangkat fisik.** Agen tidak memiliki perangkat fisik dan dilarang mengarang atau menyatakan hasil uji lulus (`AGENTS.md` §0 #3 & §3 #2).
2. **Pemisahan metrik wajib (`PRD.md` §12):** Catat `TRIGGER_RECEIVED` dan `AUDIO_STARTED` secara terpisah beserta penyebut `SCHEDULED` (N) dan kondisi pengujiannya.
3. **Status tidak diketahui tidak pernah dilabeli sehat:** Cantumkan keterbatasan OS/OEM secara jujur (mis. efek *force-stop*, pencabutan `SCHEDULE_EXACT_ALARM`, pembatasan latar belakang vendor).
4. **Klasifikasi gerbang:**
   * Gerbang publik: **≥ 98%** penerimaan pemicu dan awal pemutaran audio pada matriks perangkat yang dinyatakan.
   * Target internal lab: **≥ 99,5%**.

## Berkas di Direktori Ini
* `oem-matrix-v0-template.md` — templat Matriks OEM v0 untuk diisi dari hasil **Spike A** (`spikes/alarm-spike/SCENARIOS-AND-SHEET.md`) menjelang Gerbang G0 dan publikasi panduan Ramadan 1448.
