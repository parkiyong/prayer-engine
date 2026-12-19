# DEPENDENCIES.md — Registri Dependensi Produksi (`AGENTS.md` G5)

Acuan: `AGENTS.md` G1, G5, dan `docs/adr/0003-no-internet-permission.md` (Opsi D).

> **Status pra-G0:** Kode produksi (**T4**) belum dimulai. Belum ada dependensi produksi yang terdaftar.
>
> **Aturan G5:** Setiap penambahan library produksi di `gradle/libs.versions.toml` wajib:
> 1. Minimal dan *open-source*;
> 2. Bebas dari *transitive telemetry/ad/attribution SDK*;
> 3. Dicatat di tabel di bawah ini (nama, versi, alasan, alternatif yang ditolak, hasil audit dependensi transitif);
> 4. Diiringi pembaruan `gradle/verification-metadata.xml` dalam commit yang sama.

---

## 1. Daftar Dependensi Produksi

| Artefak (`group:name`) | Versi | Modul Pemakai | Lisensi | Alasan Dipilih | Alternatif yang Ditolak | Catatan Transitif & Audit |
|---|---|---|---|---|---|---|
| *(belum ada — menunggu Gerbang G0)* | | | | | | |

---

## 2. Catatan Audit dari Fase Spike (Bukan Dependensi Produksi)

| Artefak | Versi Diuji | Lokasi Spike | Temuan Audit Terverifikasi | Implikasi untuk Produksi |
|---|---|---|---|---|
| `com.android.billingclient:billing-ktx` | `9.2.1` | `spikes/billing-manifest/` | Menarik transitif `com.google.android.datatransport:transport-backend-cct:3.1.8` (menyuntikkan `INTERNET` & `ACCESS_NETWORK_STATE`) dan `com.google.android.gms:play-services-location:19.0.0`. Lihat `spikes/billing-manifest/REPORT.md`. | **Dilarang** masuk produksi sebelum `ADR-0005` *Accepted*. Jika dipakai pasca-ADR-0005, wajib audit *packet capture* runtime untuk membuktikan 0 lalu lintas telemetri di alur inti (`ADR-0003` Opsi D). |
