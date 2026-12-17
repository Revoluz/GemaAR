# Plan: F-10 — Simbol Nada di Atas Bagian Alat

**Input:** `spec.md`
**Status:** approved (rencana; belum implementasi)
**Scope:** simbol nada 3D muncul di atas bagian alat yang dimainkan; tanpa
shake Angklung

## Prinsip

- **Satu pemicu**: setiap nada yang berhasil dimainkan (tap model atau tombol
  nada/pad) memunculkan satu simbol.
- **Posisi mengikuti bagian**: memakai pusat bagian yang sudah dipakai
  `InstrumentTapMap` / `NoteIndex`; tidak membuat pemetaan baru dari nol.
- **Aset ringan**: tiga simbol hasil pemisahan pack Sketchfab, total ± 243 KB,
  tanpa tekstur.
- **Tanpa shake**: getar Angklung sudah dihapus di revisi F-08.
- **Offline**: ketiga GLB dibundel di `assets/models/`; tidak ada jaringan.

## Arsitektur

```
assets/models/
├── note_eighth.glb       # ♪  (sudah ada)
├── note_beamed.glb       # ♫  (sudah ada)
└── note_beamed_four.glb  # ♬  (sudah ada)
ar/
├── NoteSymbolPlacement.kt  # NotePlayEvent + target posisi per alat (baru)
├── InstrumentTapMap.kt     # markerLocalCenter(x, z) per bagian (ubah)
├── NoteIndex.kt            # markerLocalCenterX untuk Saron (ubah)
└── ArController.kt         # muat 3 GLB, daftar aktif, animasi (ubah)
ui/ar/ArScreen.kt           # kirim NotePlayEvent saat playNote (ubah)
data/CreditCatalog.kt       # entri kredit model simbol nada (ubah)
```

## Aset

- Sumber pack: `docs/design/assets/models/note_symbols.glb` (609 KB, 10 mesh).
- Runtime sudah dirapikan:
  - `note_eighth.glb` — 42 KB, 1.508 tris
  - `note_beamed.glb` — 51 KB, 1.816 tris
  - `note_beamed_four.glb` — 150 KB, 5.584 tris
- Semua: 1 mesh, 1 material emas, tanpa tekstur/animasi, pusat di origin,
  dimensi terbesar 1,0.
- Skrip: `scripts/split_note_symbols.py`.
- Kredit: `CREDITS.md`, `docs/design/assets/README.md`,
  `docs/design/assets/preview/10_note_symbols.png`.

## Penempatan

`NoteSymbolPlacement.targetFor(instrumentId, noteIndex, modelScale)`:

- **Saron/Slenthem/Gender/Bonang**: x/z pusat bilah/pad dari pemetaan yang
  ada; y = tinggi model (`heightRatio * modelScale`) + setengah tinggi simbol
  + margin.
- **Gong & Kempul**: x pusat gong (`GONG_CENTERS`), z = 0.
- **Kendang**: x kiri/tengah/kanan sesuai pad (`0–2` kiri, `3` tengah,
  `4–6` kanan).
- **Angklung**: x = z = 0 (di atas model).
- **Talempong**: `null` (tidak ada audio/simbol).
- Rasio tinggi dari bounding box model: Angklung 1,000; Bonang 0,307;
  Gender 0,398; Gong 0,577; Kendang 0,789; Saron 0,343; Slenthem 0,680.
- Ukuran simbol: `modelScale × 0,22`; margin atas `modelScale × 0,02`.

## Animasi

- `NoteSymbolNode` (composable di dalam node marker):
  - `progress` 0..1 selama 1000 ms.
  - Skala: pop `0,45 → 1,0` pada 20% awal; fade `1 → 0` pada 28% akhir.
  - Posisi naik `riseDistance` (`modelScale × 0,22 × 0,35`) selama hidup.
- Simbol menjadi child node marker; ikut pose marker dan hilang saat model
  hilang / ganti alat.
- Maksimal 8 simbol aktif; `takeLast(8)`.

## Pemicu

- `ArScreen.playNote(note)` menghitung indeks nada di `allNotes`, menaikkan
  `notePlayEvent.token`, dan mengirim `NotePlayEvent(token, noteIndex)` ke
  `ArController`.
- Tap model 3D dan tombol nada sama-sama lewat `playNote`.

## File yang disentuh

| File | Perubahan |
|---|---|
| `ar/NoteSymbolPlacement.kt` | Baru: `NotePlayEvent`, `NoteSymbolTarget`, `NoteSymbolPlacement` |
| `ar/InstrumentTapMap.kt` | Tambah `markerLocalCenter` per alat |
| `ar/NoteIndex.kt` | Tambah `markerLocalCenterX` |
| `ar/ArController.kt` | Muat 3 GLB, `activeNoteSymbols`, `NoteSymbolNode` |
| `ui/ar/ArScreen.kt` | `notePlayEvent`, kirim ke `ArController` |
| `data/CreditCatalog.kt` | Entri Musical Symbols / Notes |
| `app/src/test/.../NoteSymbolPlacementTest.kt` | Baru: tes penempatan |
| `app/src/test/.../CreditCatalogTest.kt` | Tambah nama aset baru |
| `docs/specs/F-10-note-symbols/converge.md` | Bukti setelah uji |
| `feature_list.json` | `passes`/`evidence` F-10 setelah converge |

## Verifikasi

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
bash scripts/verify-docs.sh
```

Manual di Tab S9/A25:

1. Saron: tap bilah 3 / tombol 3 → simbol di atas bilah 3.
2. Gong & Kempul: tap K1 / Suwukan → simbol di atas gong yang benar.
3. Kendang: tap kiri/tengah/kanan → simbol di sisi yang sesuai.
4. Angklung: tap nada → simbol di atas model; tidak ada shake.
5. Talempong: tap model → tidak ada simbol, tidak crash.
6. 10 nada cepat → simbol muncul/hilang, tanpa penumpukan/crash.
7. Kredit & Lisensi menampilkan Musical Symbols / Notes.

## Risiko & mitigasi

- **Model belum selesai dimuat**: simbol dilewati sampai `Ready`; tidak crash.
- **Simbol menumpuk**: batasi 8 aktif dan hapus tertua.
- **Posisi meleset di Bonang/Kendang**: verifikasi visual; konstanta pusat
  mudah disetel di `InstrumentTapMap`.
- **Performa**: 3 GLB kecil; animasi hanya saat ada nada; maks 8 node.

## Non-goals

Mengikuti `spec.md`: tanpa shake, tanpa fisika tabung, tanpa notasi balok,
tanpa perubahan audio/model alat, tanpa simbol untuk Talempong.
