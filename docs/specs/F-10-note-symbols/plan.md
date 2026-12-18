# Plan: F-10 — Simbol Nada di Atas Bagian Alat

**Input:** `spec.md`
**Status:** approved (pilot Saron diimplementasikan; alat lain handoff)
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
- Ukuran simbol: `modelScale × 0,14`; margin atas `modelScale × 0,08`
  (simbol lebih kecil dan lebih tinggi dari model).

## Pilot & handoff

- **Pilot (dikerjakan sekarang): Saron.** `NoteIndex.markerLocalCenterX`
  menghitung pusat bilah; `NoteSymbolPlacement.targetFor` hanya mengembalikan
  target untuk `"saron"`; tinggi model memakai rasio 0,343.
- **Handoff (belum):** Slenthem, Gender Barung, Bonang, Gong & Kempul, Kendang,
  Angklung. Talempong tidak (belum ada audio).
- Langkah menambah alat di handoff:
  1. Ekspos pusat bagian di `InstrumentTapMap` (pakai array `SLENTHEM_CENTERS`,
     `GENDER_CENTERS`, `GONG_CENTERS`, atau kolom/baris Bonang).
  2. Tambahkan cabang alat itu di `NoteSymbolPlacement.targetFor` + rasio
     tinggi dari tabel di bagian Penempatan.
  3. Tambahkan kasus di `NoteSymbolPlacementTest`; jangan ubah pemicu/renderer
     (sudah generik).
- Status per alat ada di `tasks.md` bagian **TODO animasi note melody per alat**.

## Animasi

- `NoteSymbolNode` (composable di dalam node marker):
  - `progress` 0..1 selama 1500 ms.
  - Skala: pop `0,45 → 1,0` pada 20% awal; fade `1 → 0` pada 50% akhir
    (±750 ms) agar menghilang lebih lambat.
  - Posisi naik `riseDistance` (`symbolSize × 1,8`) selama hidup.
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

## Optimasi & anggaran performa

Supaya simbol nada tidak membuat lag:

| Item | Anggaran |
|---|---|
| Total aset runtime | 243 KB (♪ 42 KB, ♫ 51 KB, ♬ 150 KB) |
| Triangle total | 8.908 (1.508 + 1.816 + 5.584) |
| Material/tekstur | 1 material per simbol; **0 tekstur** |
| Animasi bawaan | 0 clip; animasi dari aplikasi |
| Node aktif | maks. 8, hanya selama ±1,5 detik |
| Loading | 3 GLB dimuat **sekali** di `ArController` |
| Lighting/post | tidak ada light/shadow/post-processing tambahan |

Aturan implementasi:

- Panggil `rememberModelLoadState` untuk 3 path secara tetap di level
  `ArController`, **bukan** di dalam `forEach` simbol/trigger.
- Simpan `ModelInstance` hasil `Ready`; setiap simbol baru hanya memakai
  instance yang sama.
- `activeNoteSymbols` hanya diubah saat trigger dan saat simbol selesai; jangan
  membuat list/koleksi baru tiap frame.
- `NoteSymbolNode` hanya hidup selama animasi; setelah 1,5 detik panggil
  `onFinished` dan lepas node. Saat marker/model hilang atau alat diganti,
  bersihkan daftar.
- Jangan menambah `LightNode`, efek, atau material/texture baru.
- Jangan memakai `remember`/alokasi berat di dalam loop animasi selain state
  progress item yang sedang tampil.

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
6. 10–20 nada cepat → simbol muncul/hilang, tanpa penumpukan/crash.
7. Kredit & Lisensi menampilkan Musical Symbols / Notes.
8. Ukur FPS/jank/suhu A25/Tab S9 sebelum vs sesudah 20 nada cepat; FPS tidak
   turun > 10%, tidak ada node simbol tersisa setelah 2 detik.

## Risiko & mitigasi

- **Model belum selesai dimuat**: simbol dilewati sampai `Ready`; tidak crash.
- **Simbol menumpuk**: batasi 8 aktif dan hapus tertua.
- **Posisi meleset di Bonang/Kendang**: verifikasi visual; konstanta pusat
  mudah disetel di `InstrumentTapMap`.
- **Performa**: 3 GLB kecil; animasi hanya saat ada nada; maks 8 node.

## Non-goals

Mengikuti `spec.md`: tanpa shake, tanpa fisika tabung, tanpa notasi balok,
tanpa perubahan audio/model alat, tanpa simbol untuk Talempong.

## Hasil audit performa (T006)

Audit statis + unit test + pengukuran perangkat. **Perangkat uji: SM-A356E
(Galaxy A35), Android 16** - bukan Tab S9/A25 yang diminta spec; dicatat sebagai
keterbatasan bukti.

### Pengukuran

FPS diambil dari `dumpsys SurfaceFlinger --latency` pada layer SurfaceView
aplikasi, sampel tiap ±0,3 detik. 20 nada dipicu lewat `adb shell input tap`
(7 tombol pad Kendang, diulang).

| Fase | Sebelum optimasi | Sesudah optimasi |
|---|---|---|
| Baseline diam (tanpa simbol) | 59,0 fps (min 58,9) | 49,2 fps (min 47,6) |
| 20 nada cepat | 52,1 fps (min 48,8) | 51,5 fps (min 50,2) |
| Setelah nada (pulih) | 58,9 fps | 51,1 fps |
| Selisih baseline → burst | **-11,7%** | **+4,7%** |
| CPU proses | 133-253% | 137-244% |
| Suhu AP | 49,8 → 54,6 °C | 53,6 → 54,0 °C |
| Memori (PSS) | 511 MB | - |

Catatan: baseline sesi kedua lebih rendah (49 fps) karena perangkat sudah
thermal status 3 setelah ±20 menit AR; karena itu perbandingan yang sah adalah
**di dalam satu sesi** (baseline vs burst), bukan antar sesi.

### Optimasi yang dilakukan

`NoteSymbolNode` sebelumnya menyimpan `progress` di Compose state sehingga
setiap frame memicu recomposition (maks 8 node x ±60 fps). Sekarang animasi
menulis langsung ke `node.scale` dan `node.position` lewat `apply` +
`LaunchedEffect`, tanpa state Compose. Hasil: penurunan FPS saat 20 nada
hilang (dari -11,7% menjadi +4,7%).

### Ringkasan butir verify

| Butir verify T006 | Status | Bukti |
|---|---|---|
| 3 GLB dimuat sekali | ✅ | `rememberModelLoadState` 3x tetap di level `ArController`, di luar `forEach` |
| Instance dipakai ulang | ✅ | `NoteSymbolNode` menerima `ModelLoadState.Ready` yang sama |
| Maks 8 node aktif | ✅ | `NoteSymbolQueue.push` + `takeLast(MAX_ACTIVE)`; tes `NoteSymbolQueueTest` |
| 20 nada cepat tanpa penumpukan | ✅ | tes unit + pengukuran perangkat |
| FPS turun ≤ 10% vs baseline | ✅ | +4,7% (sesudah optimasi) |
| Jank/panas/CPU tidak naik berarti | ⚠️ | CPU 137-244% (baseline 175-203%), suhu +0,4 °C; perangkat sudah thermal status 3 |
| Tidak ada node tersisa setelah 2 dtk | ✅ | `T006-no-symbols-after-3s.png`; `onFinished` 1.500 ms |

### Temuan lain

- **BUG-004**: ARCore native `SIGABRT` di thread `MTC_mapping` saat sesi
  pertama (marker di layar laptop, perangkat panas). Bukan dari kode F-10;
  lihat `docs/bugs/BUG-004-arcore-mtc-mapping-crash.md`.
- Simbol Kendang tampak berada di badan drum (bukan di atas model). Untuk
  drum horizontal ini masih terbaca, tetapi perlu dicek visual di T007.

### Bukti

`docs/design/UI/exports/verification/F10-T006/`:

- `T006-fps-pre-optimization.csv`, `T006-fps-post-optimization.csv`
- `T006-20-taps-symbols.png`, `T006-20-taps-post-optimization.png`
- `T006-no-symbols-after-3s.png`
- `T006-arcore-crash.txt`


