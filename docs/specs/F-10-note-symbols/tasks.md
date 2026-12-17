# Tasks: F-10 — Simbol Nada di Atas Bagian Alat

**Input:** `spec.md`, `plan.md`

## Keputusan

- Tiga simbol: ♪ (`note_eighth.glb`), ♫ (`note_beamed.glb`), ♬
  (`note_beamed_four.glb`), dipakai bergiliran.
- Simbol tampil 1000 ms, pop + naik + fade; maksimal 8 aktif.
- Kendang: pad 0–2 kiri, 3 tengah, 4–6 kanan.
- Talempong tidak punya simbol (tidak ada audio).
- Shake Angklung sudah dihapus (F-08 revisi).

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

- [ ] **T002** Pemetaan posisi bagian + unit test
      blocked by: T001
      files: `ar/InstrumentTapMap.kt`, `ar/NoteIndex.kt`,
             `ar/NoteSymbolPlacement.kt`,
             `app/src/test/java/com/gemaar/ar/NoteSymbolPlacementTest.kt`
      verify: bilah/gong/kendang/angklung punya target; Talempong/indeks
              di luar jangkauan null; unit test lulus

## Phase 3: AR & animasi

- [ ] **T003** Pemicu nada di `ArScreen` → `ArController`
      blocked by: T002
      files: `ui/ar/ArScreen.kt`, `ar/ArController.kt` (parameter event)
      verify: tap model dan tombol nada sama-sama menaikkan token dan
              mengirim `noteIndex` yang benar

- [ ] **T004** Render 3 GLB simbol + animasi pop/naik/fade
      blocked by: T003
      files: `ar/ArController.kt`
      verify: simbol muncul di atas bagian, animasi 1 dtk, maks 8 aktif,
              hilang saat marker/model hilang, ganti alat membersihkan simbol

## Phase 4: Kredit & verifikasi

- [ ] **T005** Entri kredit aplikasi + tes
      blocked by: T001
      files: `data/CreditCatalog.kt`,
             `app/src/test/java/com/gemaar/data/CreditCatalogTest.kt`
      verify: Kredit & Lisensi menampilkan Musical Symbols / Notes —
              assetfactory — Free Standard — Sketchfab; tes lulus

- [ ] **T006** Device test Tab S9/A25 + converge
      blocked by: T004, T005
      files: `docs/specs/F-10-note-symbols/converge.md`,
             `feature_list.json`, `progress.md`
      verify: skenario spec untuk Saron/Gong/Kendang/Angklung/Talempong;
              10 nada cepat tanpa crash; Kredit tampil; unit/lint/build/
              verify-docs OK
