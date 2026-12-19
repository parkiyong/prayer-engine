# ADR-0001: Tidak ada cache jadwal sholat; hitung saat dibutuhkan

| | |
|---|---|
| **Status** | **Accepted** (2026-12-19) |
| **Tanggal** | 2026-12-18 (diterima 2026-12-19) |
| **Pemutus** | Pemilik produk (manusia) |
| **Terkait** | PRD M2, §9.4; Arsitektur §1.3, §3, §7; AGENTS G7; `ADR-0007` |

## Konteks

PRD 1.0 mewajibkan cache SQLite berisi jadwal sholat 30 hari ke depan, lengkap dengan *pre-warm* satu transaksi, *eviction* (`today - 7`), dan isi ulang otomatis saat sisa kurang dari 14 hari.

Waktu sholat hasil rumus adalah fungsi deterministik dari (koordinat, tanggal, zona waktu, preset, mazhab Asr, aturan lintang tinggi, offset). Mesin kalkulasinya hidup di domain (`prayer-domain`, Pure Kotlin) dan sudah harus lulus tes deterministik. Biaya menghitung ulang satu bulan jadwal diperkirakan sangat kecil dibanding biaya ketidakkonsistenan data.

Cache menambah: skema dan migrasi, logika *eviction* dan *refill*, kelas bug "cache basi" (mis. preset diganti tetapi baris lama tersisa), serta permukaan uji yang lebih besar. Kriteria "30 hari mode pesawat" sudah terpenuhi otomatis karena kalkulasi lokal.

## Opsi yang dipertimbangkan

| Opsi | Kelebihan | Kekurangan |
|---|---|---|
| **A. Cache SQLite 30 hari** (PRD 1.0) | Pembacaan murah; terasa "offline-first" | Kompleksitas, bug cache basi, migrasi, tidak menambah keandalan |
| **B. Hitung saat dibutuhkan** (diterima) | Satu sumber kebenaran; tanpa migrasi data jadwal; tes lebih sederhana | Perlu bukti kinerja di perangkat lemah; widget dan alarm menghitung berulang |
| **C. Hibrida: pra-hitung di memori** untuk jendela dekat | Kinerja baik tanpa persistensi | Kompleksitas menengah; hanya perlu bila B terbukti lambat |

## Keputusan

Pilih **B**. Domain menghitung jadwal hasil rumus langsung dari parameter. SQLite tidak menyimpan cache hasil perhitungan rumus. Tabel yang disimpan hanya `Settings`, `AlarmState`, `AlarmLog`, dan `UserSnapshot` (Arsitektur §7).

Pengecualian yang **bukan cache** dan tetap diperbolehkan: data masukan otoritatif yang dibundel atau diimpor secara resmi dan bertanda tangan (mis. **paket data jadwal resmi/masjid bertanda tangan** di `ADR-0007`, tabel pemetaan zona JAKIM jika dibutuhkan, dan data kalender Hijriah resmi bertanda tangan). Data ini adalah sumber data primer, bukan cache hasil turunan.

Jika alarm perlu dijadwalkan ulang setelah reboot, jadwal dihitung ulang dari `Settings`, bukan dibaca dari cache.

## Konsekuensi

* Phase 2 dan 3 menyusut: tidak ada `PrayerDayCache.sq`, logika *pre-warm*, *eviction*, dan *refill*.
* Kebenaran jadwal sepenuhnya bergantung pada kualitas fixture di `commonTest`.
* Widget, alarm, dan layar menghitung secara independen. Perlu disiplin agar semuanya memanggil mesin yang sama dengan parameter yang sama.
* Tidak ada cache berarti tidak ada risiko cache basi setelah perubahan preset atau zona waktu.

## Cara memverifikasi

* Tolok ukur di perangkat lab terlemah: menghitung 30 hari penuh (semua waktu sholat) harus memenuhi anggaran kinerja yang ditetapkan sebelum implementasi (hipotesis awal: ≤ 50 ms; ukur dan tetapkan angka final di Phase 2).
* Uji bahwa widget dan penjadwalan alarm menggunakan mesin dan parameter yang sama (tes integrasi).
* Uji perubahan preset/lokasi/zona waktu: hasil langsung konsisten tanpa langkah invalidasi.

## Pemicu tinjau ulang

* Tolok ukur menunjukkan kalkulasi melebihi anggaran pada perangkat target, atau berdampak terukur pada baterai pada widget yang sering diperbarui.
* Preset baru memerlukan data pencarian besar yang tidak bisa dihitung murah.

## Pertanyaan terbuka

* Apakah ada preset yang secara resmi didefinisikan sebagai tabel (bukan rumus) sehingga paritas kalkulasi dan tabel resmi perlu didokumentasikan?
* Anggaran kinerja final per perangkat.
