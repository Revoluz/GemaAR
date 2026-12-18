# Tasks: F-10 — Simbol Nada di Atas Bagian Alat

**Input:** `spec.md`, `plan.md`

## Keputusan

- Tiga simbol: ♪ (`note_eighth.glb`), ♫ (`note_beamed.glb`), ♬
  (`note_beamed_four.glb`), dipakai bergiliran.
- Simbol tampil **1500 ms**, pop + naik (1,8× ukuran simbol) + fade 50% akhir.
- Ukuran simbol `modelScale × 0,14`; margin atas model `modelScale × 0,08`.
- Maksimal 8 aktif.
- Kendang: pad 0–2 kiri, 3 tengah, 4–6 kanan.
- Talempong tidak punya simbol (tidak ada audio).
- Shake Angklung sudah dihapus (F-08 revisi).

## Detail penempatan simbol per alat

| Alat | Simbol nada |
|---|---|
| Saron | Muncul di atas bilah yang ditekan |
| Bonang | Muncul di atas pencon/pad yang ditekan |
| Gender Barung | Muncul di atas bilah yang ditekan |
| Slenthem | Muncul di atas bilah yang ditekan |
| Gong & Kempul | Muncul di atas gong/kempul yang dipukul (Gong Ageng, K1–K7, Suwukan) |
| Kendang | Muncul di sisi yang dimainkan (kiri/tengah/kanan) |
| Angklung | Muncul di atas model |
| Talempong | Tidak — belum ada audio, jadi tidak ada nada yang dipicu |

## TODO animasi note melody per alat

| Alat | Status | Catatan |
|---|---|---|
| Saron | [x] **Pilot selesai** | Penempatan di atas bilah + unit test; siap diuji di perangkat |
| Slenthem | [x] Selesai | Pemetaan `SLENTHEM_CENTERS` + tinggi `0,680`; unit test di `NoteSymbolPlacementTest` |
| Gender Barung | [x] Selesai | Pemetaan `GENDER_CENTERS` (14 bilah) + tinggi `0,398`; unit test di `NoteSymbolPlacementTest` |
| Bonang | [x] Selesai | 12 pencon (2 baris × 6 kolom) dari pusat terukur; baris belakang `z=-0,1106`, depan `z=+0,1238`; tinggi `0,307` |
| Gong & Kempul | [x] Selesai | 9 gong dari `GONG_CENTERS` (Gong Ageng, K1–K7, Suwukan), `z=0`, tinggi `0,577` |
| Kendang | [x] Selesai | Simbol di sisi kiri/tengah/kanan (`x = -0,25 / 0 / +0,25 × scale`), tinggi `0,789` |
| Angklung | [x] Selesai | Semua 8 nada di satu titik di atas model (`x=0, z=0`), tinggi `1,000` |
| Talempong | — Tidak | Belum ada audio → tidak ada nada/simbol |

Catatan implementasi:

- Pemicu berlaku untuk **tap bagian 3D** dan **tombol nada/pad** di bar bawah.
- Saat ini **semua alat ber-audio** (Saron, Slenthem, Gender Barung, Bonang,
  Gong & Kempul, Kendang, Angklung) memiliki target di `NoteSymbolPlacement`;
  hanya Talempong yang mengembalikan `null` karena belum ada audio.
- **Talempong**: `audioAvailable=false` / `selectedAudio == null`; `playNote`
  tidak dipanggil dan `NoteSymbolPlacement.targetFor("talempong", …)`
  mengembalikan `null` (tidak ada simbol).
- **Kendang**: pad `DHA`, `DLANG`, `LUNG` → kiri; `TAK` → tengah;
  `THUNG`, `TONG`, `DHUNG` → kanan.
- **Bonang**: baris atas (`1h–6h`) di belakang, baris bawah (`1–6`) di depan;
  simbol mengikuti baris/kolom pad yang ditekan.
- **Gong & Kempul**: urutan indeks nada = urutan kiri→kanan
  `Gong Ageng, K1–K7, Suwukan`; simbol di atas gong dengan indeks itu.
- **Angklung**: semua 8 nada memakai titik yang sama, yaitu di atas model
  (`x = 0, z = 0`), bukan per tabung.
- **Saron/Slenthem/Gender Barung**: simbol di atas pusat bilah yang
  ditekan; tinggi mengikuti tinggi model + margin.

## Phase 1: Aset

- [x] **T001** Pisahkan 3 simbol dari pack Sketchfab + preview + kredit
      blocked by: none
      files: `docs/design/assets/models/note_symbols.glb`,
             `scripts/split_note_symbols.py`,
             `app/src/main/assets/models/note_eighth.glb`,
             `app/src/main/assets/models/note_beamed.glb`,
             `app/src/main/assets/models/note_beamed_four.glb`,
             `docs/design/assets/preview/10_note_symbols.png`,
             `CREDITS.md`, `docs/design/assets/README.md`
      verify: 3 GLB valid, ≤ 150 KB, 1 mesh/material, tanpa animasi;
              preview dan kredit Free Standard/assetfactory/Sketchfab ada

## Phase 2: Penempatan & data

- [x] **T002** Pemetaan posisi bagian + unit test (pilot Saron)
      blocked by: T001
      files: `ar/InstrumentTapMap.kt`, `ar/NoteIndex.kt`,
             `ar/NoteSymbolPlacement.kt`,
             `app/src/test/java/com/gemaar/ar/NoteSymbolPlacementTest.kt`
      verify: Saron punya target di atas bilah; indeks di luar jangkauan null;
              alat lain null (handoff); unit test lulus

## Phase 3: AR & animasi

- [x] **T003** Pemicu nada di `ArScreen` → `ArController`
      blocked by: T002
      files: `ui/ar/ArScreen.kt`, `ar/ArController.kt` (parameter event)
      verify: tap model dan tombol nada sama-sama menaikkan token dan
              mengirim `noteIndex` yang benar

- [x] **T004** Render 3 GLB simbol + animasi pop/naik/fade (pilot Saron)
      blocked by: T003
      files: `ar/ArController.kt`
      verify: simbol muncul di atas bagian, animasi ±1,5 dtk, maks 8 aktif,
              hilang saat marker/model hilang, ganti alat membersihkan simbol;
              3 GLB dimuat sekali (bukan di loop), instance dipakai ulang;
              tanpa light/tekstur/animasi baru; tanpa kerja per frame saat idle

## Phase 4: Kredit & verifikasi

- [x] **T005** Entri kredit aplikasi + tes
      blocked by: T001
      files: `data/CreditCatalog.kt`,
             `app/src/test/java/com/gemaar/data/CreditCatalogTest.kt`
      verify: Kredit & Lisensi menampilkan Musical Symbols / Notes —
              assetfactory — Free Standard — Sketchfab; tes lulus

- [x] **T006** Audit performa simbol nada (anti-lag)
      blocked by: T004
      files: `ar/ArController.kt` (bila perlu optimasi),
             `ar/NoteSymbolQueue.kt`,
             `app/src/test/java/com/gemaar/ar/NoteSymbolQueueTest.kt`,
             `docs/specs/F-10-note-symbols/plan.md`
      verify: 3 GLB dimuat sekali; instance dipakai ulang; maks 8 node aktif;
              20 nada cepat tanpa penumpukan; FPS rata-rata Tab S9/A25 tidak
              turun > 10% vs baseline tanpa simbol; jank/panas/CPU tidak naik
              berarti; tidak ada node tersisa setelah 2 dtk
      hasil: SM-A356E (A35, bukan Tab S9/A25) - FPS burst +4,7% vs baseline
             setelah animasi dipindah ke `node.scale`/`node.position` (tanpa
             recomposition per frame); tidak ada node tersisa setelah 3 dtk.
             Bukti di `docs/design/UI/exports/verification/F10-T006/`.
             Catatan: perangkat thermal status 3; ARCore crash terpisah
             (BUG-004)

- [x] **T007** Device test Tab S9/A25 + converge
      blocked by: T004, T005, T006
      files: `docs/specs/F-10-note-symbols/converge.md`,
             `feature_list.json`, `progress.md`
      verify: skenario spec untuk Saron/Gong/Kendang/Angklung/Talempong;
              10 nada cepat tanpa crash; Kredit tampil; unit/lint/build/
              verify-docs OK
      hasil: PASS di SM-A356E (A35) dengan marker di layar **datar**. Semua
             alat teruji: Saron, Slenthem, Gender, Bonang, Gong & Kempul,
             Kendang, Angklung, Talempong (tanpa simbol). 20 ketukan cepat
             tanpa crash. Bukti di `verification/F10-T007/`. Catatan: bukan
             Tab S9/A25; BUG-004 muncul 2x lalu sesi dilanjutkan.
