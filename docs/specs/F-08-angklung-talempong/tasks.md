# Tasks: F-08 — Angklung & Talempong

**Input:** `spec.md`, `plan.md`

> **Revisi 2026-12-17:** getar Angklung dihapus; umpan balik visual pindah ke
> F-10.

## Keputusan

- Angklung: model 3 unit + **note bar 8 nada** (`1–7`, `1'`); tap = bunyi.
- Talempong: model 6 pencon **berwarna**, tanpa audio; koleksi **“Sudah dilihat”**.
- Lisensi model: **CC BY 4.0**; Angklung — Muhamad Ardyan Yulianto, Talempong —
  Ahmad Fadhil Fanani; referensi tutorial CGNTM.
- Audio Angklung: Internet Archive `angklung_Sdo1`, Public Domain Mark 1.0.

## Phase 1: Aset

- [x] **T001** Warnai & ekspor model Talempong, rapikan & ekspor Angklung
      blocked by: none
      files: `docs/design/assets/models/talempong.blend`,
             `docs/design/assets/models/angklung.blend`,
             `app/src/main/assets/models/talempong.glb`,
             `app/src/main/assets/models/angklung.glb`,
             `app/src/main/res/drawable-nodpi/ikon_talempong.png`,
             `app/src/main/res/drawable-nodpi/ikon_angklung.png`
      verify: Talempong berwarna (perunggu/kayu/emas), bukan putih; dirotasi
              90° (panjang X, lebar Y); Angklung material rapi; GLB <10 MB;
              ikon 256×191 gaya sama; render preview

- [x] **T002** Proses 8 sampel Angklung + lisensi
      blocked by: none
      files: `scripts/process_instrument_audio.py`,
             `app/src/main/res/raw/angklung_*.ogg`,
             `CREDITS.md`, `app/src/main/assets/audio/NOTICE.md`
      verify: 8 OGG mono 44,1 kHz, ±1,2 s, <300 KB; mapping do–do tinggi;
              atribusi Freddie I. Hofman/PD Mark 1.0 tercatat

## Phase 2: Data & AR

- [x] **T003** Katalog 8 alat + pesan Talempong
      blocked by: T001
      files: `data/Catalog.kt`, `ui/ar/CatalogOverlay.kt`, `ui/ar/ArScreen.kt`
      verify: 8 kartu dalam halaman 3×2; tombol next/previous berfungsi;
              halaman 2 berisi Angklung/Talempong; Angklung audio true,
              Talempong audio false; pesan “Audio Talempong belum tersedia”;
              tanpa scroll; skala model wajar

- [x] **T004** Angklung: 8 nada + volume
      blocked by: T002, T003
      files: `data/InstrumentAudioMap.kt`, `ar/InstrumentTapMap.kt`,
             `ar/ArController.kt`, `ui/ar/ArScreen.kt`
      verify: 8 sampel loaded; 8 tombol `1–7, 1'`; tap nada/model berbunyi;
              volume F-07 berlaku; tap cepat tidak crash

## Phase 3: Koleksi & Info

- [x] **T005** Status “sudah dilihat” + koleksi 8 alat
      blocked by: T003
      files: `data/CollectionProgress.kt`, `data/InstrumentStore.kt`,
             `ui/CollectionScreen.kt`, `ui/ar/ArScreen.kt`
      verify: `playedIds` + `viewedIds`; Talempong ditandai saat Placed;
              badge “Sudah dilihat”/“Belum dilihat”; Angklung “Sudah dimainkan”
              setelah nada; persist setelah restart; 8 kartu scroll

- [x] **T006** Kartu Info Angklung & Talempong
      blocked by: none
      files: `data/CultureCardMap.kt`
      verify: 2 kartu, 4 topik, kredit sumber; unit test semua id katalog
              punya kartu; teks sesuai spec

## Phase 4: Copy, bukti & converge

- [x] **T007** Copy pass: cakupan “alat musik tradisional”
      blocked by: none
      files: `ui/CollectionScreen.kt`, `docs/PRODUCT.md`, `docs/GLOSSARY.md`
      verify: subjudul koleksi “Delapan alat musik tradisional…” (bukan
              “gamelan”); pengantar/deskripsi memakai istilah itu; kartu budaya
              alat Jawa tetap boleh menyebut gamelan; audit teks lain

- [x] **T008** Uji device + screenshot
      blocked by: T004, T005, T006, T007
      verify: Galaxy A25 — katalog 3×2 + next/prev; Angklung 8 sample loaded,
              8 tombol, audio play; Talempong berwarna + pesan; koleksi
              Angklung “dimainkan”, Talempong “dilihat”; Info; teks cakupan;
              screenshot `F08-*` (model Angklung tidak tertangkap karena marker
              hilang; audio/control diverifikasi via log/uiautomator)

- [x] **T009** Update docs + converge
      blocked by: T008
      files: `converge.md`, `tasks.md`, `feature_list.json`, `progress.md`,
             `docs/GLOSSARY.md`, `docs/design/SCREENS.md`,
             `docs/design/UI/exports/README.md`
      verify: 60 unit test; lint 0; `init.sh --check`; `verify-docs`;
              F-08 `passes: true`

## Rules

- Talempong **tidak** punya audio di F-08; jangan pakai sampel alat lain.
- Talempong tidak boleh menandai “Sudah dimainkan”.
- Angklung memakai 8 sampel PD; jangan menambah sampel tanpa lisensi.
- Model baru CC BY 4.0; kredit nama + CGNTM.
- Jangan mengubah perilaku enam alat lama.
- Teks cakupan aplikasi = “alat musik tradisional”; “gamelan” hanya konteks
  alat Jawa di kartu budaya.
- Model <10 MB; tekstur ≤2048; sampel <300 KB.
- Verifikasi gagal → perbaiki, jangan lanjut.
