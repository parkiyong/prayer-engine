# Templat Korpus Fixture Jadwal Sholat (Stage 0)

Acuan: `docs/PRD.md` (v2.1) M2, §9, §12; `docs/adr/0007-prayer-data-sources-and-precedence.md`.

> **PERINGATAN KERAS:** Berkas ini hanya berisi **format/skema**. Agen dilarang mengisi angka jadwal karangan atau mengambil data dari API/scraper pihak ketiga tanpa hak penggunaan yang jelas. **Data fixture diperoleh manusia** dari sumber resmi yang syarat penggunaannya terdokumentasi dan dicatat di `docs/SOURCES.md`.

---

## 1. Cakupan Minimum per Tahap

| Tahap | Cakupan | Tanggal wajib dicakup |
|---|---|---|
| **Pra-beta (Pilot Indonesia)** | 3 sampai 5 wilayah pilot Indonesia | Minimal 1 bulan penuh + pergantian bulan; sertakan tanggal ekuinoks/solstis bila tersedia |
| **Pra-1.0 (Indonesia)** | ≥ 10 kota mencakup WIB, WITA, WIT | Lintas bulan, tahun kabisat (mis. 29 Feb 2028), pergantian tahun (31 Des – 1 Jan) |
| **Pra-rilis Malaysia** | ≥ 6 kota (Semenanjung & Borneo) | Sama + pemetaan zona resmi JAKIM |

---

## 2. Format Berkas Fixture (JSON)

Simpan setiap fixture di direktori terpisah (setelah sumber & hak penggunaan tercatat di `docs/SOURCES.md`) dengan nama `<country>-<region_id>-<year>.fixture.json`:

```json
{
  "schemaVersion": 1,
  "metadata": {
    "country": "ID",
    "regionId": "id-dki-jakarta-pusat",
    "regionName": "Kota Jakarta Pusat",
    "timezone": "Asia/Jakarta",
    "coordinates": {
      "latitude": 0.0,
      "longitude": 0.0,
      "elevationMeters": 0
    },
    "sourceType": "RESMI",
    "authorityName": "Kementerian Agama RI (SIHAT/Bimas Islam)",
    "sourceUrl": "https://...",
    "licenseOrPermissionRef": "docs/SOURCES.md#kemenag-sihat",
    "retrievedAt": "YYYY-MM-DD",
    "validFrom": "YYYY-MM-DD",
    "validTo": "YYYY-MM-DD",
    "rawSourceSha256": "<sha256-berkas-mentah-asli>",
    "reviewedBy": "<nama-manusia>"
  },
  "days": [
    {
      "date": "YYYY-MM-DD",
      "imsak": "HH:mm",
      "subuh": "HH:mm",
      "terbit": "HH:mm",
      "dhuha": "HH:mm",
      "dzuhur": "HH:mm",
      "ashar": "HH:mm",
      "maghrib": "HH:mm",
      "isya": "HH:mm"
    }
  ]
}
```

---

## 3. Daftar Periksa Penerimaan Fixture (Manusia)
- [ ] Sumber resmi & syarat penggunaan (penyimpanan, redistribusi, atribusi) tercatat di `docs/SOURCES.md`.
- [ ] Berkas mentah asli dihitung `sha256sum`-nya dan dicocokkan pada `rawSourceSha256`.
- [ ] Format waktu ternormalisasi ke `HH:mm` 24-jam pada zona waktu IANA eksplisit (`Asia/Jakarta`, `Asia/Makassar`, `Asia/Jayapura`, `Asia/Kuala_Lumpur`).
- [ ] Toleransi uji **tidak pernah dilonggarkan** demi meluluskan tes.
