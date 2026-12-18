# Converge: F-10 - Simbol Nada di Atas Bagian Alat

**Status:** PENDING - belum diuji di perangkat
**Tanggal dibuat:** 2026-12-18
**Device target:** Tab S9 / A25 (sesuai `spec.md`). Alternatif: SM-A356E (A35)
**Penguji:** _isi nama_

> Berkas ini adalah **checklist + panduan** T007. Isi kolom Hasil/Bukti
> setelah pengujian, lalu ubah Status menjadi PASS atau FAIL.
>
> Dua sumbu: **Spec** (apa yang diminta) dan **Standards** (aturan repo).
> Dinilai terpisah; nilai dulu, perbaiki kemudian.

---

## Prasyarat

1. **Marker kertas A4 21 cm** - cetak `docs/design/UI/exports/marker-A4-21cm.pdf`
   pada kertas A4 tanpa "fit to page" (skala 100%).
   Jangan memakai marker di layar: sudah memicu crash ARCore (BUG-004).
2. HP dengan ARCore, kamera belakang bersih.
3. APK debug terpasang: `./gradlew installDebug`.
4. Ruangan cukup terang, marker di permukaan datar.

> **PENTING - marker harus TERGELETAK DATAR di meja.**
> Pose marker ARCore memakai sumbu **+Y sebagai normal bidang marker**
> (menembus keluar dari kertas). Simbol nada ditempatkan di `+Y`, jadi hanya
> benar kalau marker datar. Kalau marker ditempel di layar yang berdiri
> (vertikal), simbol akan bergeser **ke arah kamera** dan tampak menempel di
> badan alat. Ini sudah dibuktikan pada sesi 2026-12-18 di SM-A356E.

## Langkah singkat

```bash
./gradlew installDebug
# buka app -> Mulai -> izinkan kamera -> arahkan ke marker
```

Ganti alat lewat tombol katalog (ikon daftar) di sisi kiri layar AR.
Untuk tiap alat: ketuk bagian 3D **dan** tombol nada/pad di bar bawah.

---

## Axis 1 - Spec

### Acceptance (US1 - simbol muncul di bagian yang ditekan)

| Ref | Skenario | Hasil | Bukti |
|---|---|---|---|
| US1.1a | Saron: tap bilah 1, 4, 7 -> simbol di atas bilah yang benar | _PENDING_ | |
| US1.1b | Slenthem: tap bilah 1, 4, 7 -> simbol di atas bilah yang benar | _PENDING_ | |
| US1.1c | Gender Barung: tap bilah 1, 8, 14 -> simbol di atas bilah yang benar | _PENDING_ | |
| US1.1d | Bonang: tap 1h (belakang) dan 1 (depan) -> simbol di baris yang benar | _PENDING_ | |
| US1.2 | Tombol nada di bar bawah -> simbol di bagian yang mewakili nada itu | _PENDING_ | |
| US1.3 | Gong & Kempul: tap Gong Ageng, K4, Suwukan -> simbol di gong yang benar | _PENDING_ | |
| US1.4 | Kendang: tap kiri (DHA), tengah (TAK), kanan (DHUNG) -> simbol di sisi sesuai | _PENDING_ | |
| US1.5 | Angklung: tap nada -> simbol di atas model | _PENDING_ | |
| US1.6 | Talempong: tap model -> tidak ada simbol, app tidak berhenti | _PENDING_ | |

### Acceptance (US2 - beberapa simbol cepat tidak menumpuk)

| Ref | Skenario | Hasil | Bukti |
|---|---|---|---|
| US2.1 | 10 nada dalam 2 dtk -> simbol muncul, hilang otomatis <= 1,5 dtk | _PENDING_ | |
| US2.2 | Simbol lama + baru boleh tampil bersamaan, jumlah dibatasi 8 | _PENDING_ | |
| US2.3 | Marker hilang dari kamera -> simbol ikut hilang, tidak melayang | _PENDING_ | |

### Acceptance (US3 - aset & atribusi)

| Ref | Skenario | Hasil | Bukti |
|---|---|---|---|
| US3.1 | Kredit & Lisensi memuat "Musical Symbols / Notes - assetfactory - Free Standard - Sketchfab" | _PENDING_ | |

### Functional requirements

| FR | Hasil | Catatan |
|---|---|---|
| FR-001 Setiap nada (tap model / tombol) memunculkan simbol | _PENDING_ | |
| FR-002 Penempatan per alat sesuai aturan spec | _PENDING_ | |
| FR-003 Simbol 3D dari aset disetujui, tidak menutupi seluruh alat | _PENDING_ | |
| FR-004 Animasi muncul-hilang <= 1,5 dtk, tidak memblokir tap | _PENDING_ | |
| FR-005 Maks 8 simbol aktif, tertua dibuang | _PENDING_ | |
| FR-006 Simbol mengikuti pose marker, tidak tertinggal | _PENDING_ | |
| FR-007 Tidak ada shake Angklung | _PENDING_ | |
| FR-008 Aset ringan (< 2 MB, 1 mesh + 1 material, < 10.000 tris) | _PENDING_ | |
| FR-009 Offline, aset dibundel | _PENDING_ | |
| FR-010 Tidak mengubah audio/nada/model/katalog/volume | _PENDING_ | |
| FR-011 3 GLB dimuat sekali, instance dipakai ulang | _PENDING_ | |
| FR-012 Tanpa light/shadow/post-processing/tekstur baru | _PENDING_ | |
| FR-013 Tanpa kerja per frame saat tidak ada simbol | _PENDING_ | |

### Success criteria

| SC | Hasil | Bukti |
|---|---|---|
| SC-001 Saron/Slenthem/Gender/Bonang: minimal 3 nada berbeda benar | _PENDING_ | |
| SC-002 Gong & Kempul: minimal 3 gong berbeda benar | _PENDING_ | |
| SC-003 Kendang 3 sisi; Angklung di atas model; Talempong tanpa simbol | _PENDING_ | |
| SC-004 Simbol muncul < 200 ms, hilang total <= 2 dtk | _PENDING_ | |
| SC-005 20 ketukan cepat: tidak crash, tidak menumpuk, tidak lag | _PENDING_ | |
| SC-006 Kredit tampil di app dan `CREDITS.md` | _PENDING_ | |
| SC-007 Tidak ada shake Angklung | _PENDING_ | |
| SC-008 FPS turun <= 10%, jank/panas/CPU wajar, tidak ada node tersisa | _PENDING_ | lihat T006 |

---

## Axis 2 - Standards (aturan repo)

| Butir | Hasil | Catatan |
|---|---|---|
| Tidak ada perubahan di luar scope F-10 | _PENDING_ | |
| `ui/` tidak memanggil ARCore/SceneView langsung | _PENDING_ | |
| `ar/` dan `audio/` tidak saling bergantung | _PENDING_ | |
| `./gradlew testDebugUnitTest` | _PENDING_ | |
| `./gradlew lintDebug` | _PENDING_ | |
| `./gradlew assembleDebug` | _PENDING_ | |
| `bash scripts/verify-docs.sh` | _PENDING_ | |
| `feature_list.json` hanya diubah setelah converge PASS | _PENDING_ | |
| `progress.md` di-append | _PENDING_ | |

---

## Bukti yang harus disimpan

Simpan di `docs/design/UI/exports/verification/F10-T007/`:

- `F10-saron.png`, `F10-slenthem.png`, `F10-gender.png`, `F10-bonang.png`
- `F10-gong-kempul.png`, `F10-kendang-kiri.png`, `F10-kendang-tengah.png`,
  `F10-kendang-kanan.png`
- `F10-angklung.png`, `F10-talempong-tanpa-simbol.png`
- `F10-20-taps.png` (beberapa simbol tampil bersamaan)
- `F10-kredit.png`
- Logcat bila ada crash: `adb logcat -d -b crash > crash.txt`

---

## Catatan risiko (dari T006)

1. **BUG-004** - ARCore native `SIGABRT` di thread `MTC_mapping` saat marker
   ditampilkan di layar laptop + HP panas. **Wajib pakai marker kertas.**
   Lihat `docs/bugs/BUG-004-arcore-mtc-mapping-crash.md`.
2. **Posisi simbol Kendang** - pada uji A35 simbol tampak di badan drum, bukan
   di atas model. Putuskan: diterima (drum horizontal) atau perlu dinaikkan.
3. **Perangkat** - T006 diukur di SM-A356E (A35), bukan Tab S9/A25. Jika T007
   juga di A35, catat sebagai keterbatasan bukti seperti F-07.

## Temuan sesi 2026-12-18 (percobaan di marker layar)

Percobaan T007 memakai marker di layar laptop (vertikal) **tidak bisa dipakai
untuk menilai penempatan**. Hasil pengamatan:

| Pengamatan | Penjelasan |
|---|---|
| Simbol muncul di badan bilah/drum, bukan di atasnya | Sumbu `+Y` pose marker = normal bidang marker. Pada marker vertikal, `+Y` mengarah ke kamera, jadi simbol bergeser ke arah penonton. |
| Memperbesar margin membuat simbol makin jauh ke bawah-kanan | Sama: offset ditambahkan sepanjang normal, bukan ke atas layar. |
| `modelTopY` dari bounding box node = 0,0663 (Saron), 0,168 (Angklung) | Sesuai rasio tinggi; tidak ada bug pada perhitungan tinggi. |

Kesimpulan: **penempatan simbol tidak cacat**, tetapi hanya valid untuk marker
datar. T007 harus dijalankan dengan marker kertas tergeletak di meja.

Perubahan kode yang tetap dipakai dari sesi ini: `NoteSymbolPlacement.targetFor`
menerima `modelTopY` opsional dari bounding box node model (lebih akurat bila
`centerOrigin` menggeser model); nilai fallback rasio tetap sama.

---

## Kesimpulan

**Status:** _PENDING_

Setelah semua baris terisi dan tidak ada FAIL, ubah Status menjadi **PASS**,
lalu:

1. `feature_list.json`: F-10 -> `passes: true` + isi `evidence`.
2. `progress.md`: append entri sesi.
3. Commit + push.
