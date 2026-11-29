# Plan: F-08 — Angklung & Talempong

**Input:** `spec.md`
**Status:** approved
**Scope:** dua alat baru (model, audio Angklung, warna Talempong), katalog 8,
koleksi 8, kartu Info, tanpa audio Talempong

## Prinsip

- **Angklung**: model 3 unit yang ada + kontrol 8 nada; tap membuat model
  bergetar dan memutar sampel. Tidak remodel.
- **Talempong**: model 6 pencon diberi warna; tanpa audio; status koleksi
  “sudah dilihat”.
- **Tanpa dependency baru.** Memakai pola audio, kontrol, koleksi, dan Info
  yang sudah ada.
- **Aset legal.** Model CC BY 4.0; audio Angklung Public Domain Mark 1.0.

## Arsitektur

```
assets/models/
├── angklung.glb
└── talempong.glb
data/
├── Catalog.kt                 # 8 alat, origin, audioAvailable, modelScale
├── InstrumentAudioMap.kt      # Angklung 8 nada; Talempong tidak punya audio
├── CultureCardMap.kt          # Angklung + Talempong
├── CollectionProgress.kt      # playedIds + viewedIds
└── InstrumentStore.kt         # persist played/viewed
ar/
├── ArController.kt            # shakeToken untuk Angklung
└── InstrumentTapMap.kt        # tap model Angklung → nada default
ui/
├── ar/ArScreen.kt             # pesan Talempong, markViewed, shake
├── ar/CatalogOverlay.kt       # 8 kartu + scroll
├── CollectionScreen.kt        # 8 kartu + badge dilihat
└── components/...             # NoteBar 8 tombol (sudah adaptif)
res/
├── raw/angklung_*.ogg
└── drawable-nodpi/ikon_angklung.png, ikon_talempong.png
```

## Aset 3D

### Talempong — pewarnaan

Berkas sumber: `talempong.blend` (6 pencon, rangka 2×3, belum bermaterial).
Warna mengikuti spec:

| Grup objek | Material |
|---|---|
| `Cylinder*` (pencon + tutup) | perunggu: base `#A66B2B`, highlight `#D9A441`, shadow `#5C3A1E`; metallic, roughness sedang |
| `Cube` rangka utama | kayu gelap `#3E2A1C` |
| `Cube.008/.010/.011/.012/.013/.014` papan ukir | kayu `#6B4A2E` + aksen emas `#C99A3E` |
| `Sphere*` finial | emas `#C99A3E` |
| `Plane` alas | cokelat sangat gelap `#2B1C12` |

- Model dirotasi **90°** agar panjang di X dan lebar di Y (sama seperti alat
  lain), lalu simpan/ekspor.
- Animasi pukulan bawaan tidak diekspor; model statis.
- Render preview 3/4 untuk bukti warna.
- Ekspor ke `angklung.glb`/`talempong.glb` (nama sesuai alat), ukuran <10 MB,
  tanpa tekstur >2048.
- Simpan sumber di `docs/design/assets/models/`, salin ke
  `app/src/main/assets/models/`.
- Gunakan berkas `.blend` asli bila ada; `.blend1` hanya cadangan.

### Angklung

- Rapikan material yang masih putih; pertahankan bambu keemasan, ring krem,
  rangka cokelat.
- Model 3 unit, tinggi; orientasi tegak.
- Ekspor GLB, <10 MB.
- Ikon: `ikon_angklung.png`, `ikon_talempong.png` 512×512, gaya yang sama
  dengan ikon alat lain (latar krem); dibuat dengan AI/ render, tanpa atribusi
  pihak ketiga.

## Audio Angklung

Sumber: Internet Archive `angklung_Sdo1` (Public Domain Mark 1.0), 8 berkas:

| Sumber | Resource | Label | Feedback |
|---|---|---|---|
| `sdo` | `angklung_1` | `1` | Nada 1 |
| `sre` | `angklung_2` | `2` | Nada 2 |
| `smi` | `angklung_3` | `3` | Nada 3 |
| `sfa` | `angklung_4` | `4` | Nada 4 |
| `ssol` | `angklung_5` | `5` | Nada 5 |
| `sla` | `angklung_6` | `6` | Nada 6 |
| `ssi` | `angklung_7` | `7` | Nada 7 |
| `sdo1` | `angklung_1h` | `1'` | Nada 1 tinggi |

- Proses: mono 44,1 kHz, potong ±1,2 s, normalisasi, fade-out, OGG <300 KB.
- Perluas `scripts/process_instrument_audio.py` dengan manifest URL + nama.
- `InstrumentAudioMap`: Angklung `Rows` 1×8. Talempong tidak punya entry.
- `CREDITS.md` + `NOTICE.md`: Freddie I. Hofman, Public Domain Mark 1.0.

## Katalog & AR

- `Catalog`: tambah `angklung` (Jawa Barat, audio true, scale 0.5) dan
  `talempong` (Sumatera Barat, audio false, scale 0.5).
- `CatalogOverlay`: **3×2 per halaman** (6 kartu), tombol next/previous;
  halaman awal mengikuti alat terpilih; tanpa scroll.
- `ArScreen`:
  - Talempong: pesan **“Audio Talempong belum tersedia”**; tidak ada note bar.
  - Talempong: saat `ArUiState.Placed`, `markViewed("talempong")`.
  - Angklung: tap model memutar `angklung_1` (nada default) + `shakeToken`.
  - `ArController(shakeToken)`: rotasi/geser kecil 250ms pada ModelNode.
- `InstrumentTapMap`: Angklung → index 0 (nada 1); Talempong tidak dipakai.
- Volume F-07 tetap berlaku.

## Copy & cakupan aplikasi

- Ganti teks cakupan dari “gamelan” ke **“alat musik tradisional Indonesia”**.
- `CollectionScreen`: subjudul menjadi **“Delapan alat musik tradisional —
  badge hijau berarti sudah kamu mainkan di AR”**.
- `PRODUCT.md`: cakupan menjadi alat musik tradisional Indonesia (Jawa, Sunda,
  Minangkabau).
- `GLOSSARY.md`: judul bagian menjadi “Instrument MVP (alat musik tradisional)”;
  tambahkan Angklung & Talempong saat implementasi.
- `PetunjukOverlay`, `HomeScreen`, dan katalog: audit teks; tidak boleh ada
  klaim “aplikasi khusus gamelan”.
- `DESIGN.md` metafora visual “gamelan” boleh tetap; itu identitas visual,
  bukan cakupan produk.
- Kartu budaya alat Jawa tetap boleh menyebut gamelan.

## Koleksi

- `CollectionProgress`: `playedIds` + `viewedIds`; `markViewed` idempoten.
- `InstrumentStore`: simpan `viewed_instruments`.
- `CollectionScreen`:
  - alat audio: “Sudah dimainkan” / “Belum dimainkan”;
  - Talempong: “Sudah dilihat” / “Belum dilihat”.
- 8 kartu, 3 kolom, scroll; tidak ada aksi kartu.

## Info

- `CultureCardMap`: Angklung (Sunda, bambu, goyang, UNESCO 2010, Daeng
  Soetigna) dan Talempong (Minangkabau, pencon, pemukul kayu, WBTB).
- Sumber: UNESCO Angklung 00393; Wikipedia Angklung/Talempong; WBTB.
- Kredit sumber singkat seperti F-05.

## File yang disentuh (tambahan copy)

```
app/src/main/java/com/gemaar/ui/CollectionScreen.kt
docs/PRODUCT.md
docs/GLOSSARY.md
```

## File yang disentuh

```
app/src/main/java/com/gemaar/data/Catalog.kt
app/src/main/java/com/gemaar/data/InstrumentAudioMap.kt
app/src/main/java/com/gemaar/data/CultureCardMap.kt
app/src/main/java/com/gemaar/data/CollectionProgress.kt
app/src/main/java/com/gemaar/data/InstrumentStore.kt
app/src/main/java/com/gemaar/ar/ArController.kt
app/src/main/java/com/gemaar/ar/InstrumentTapMap.kt
app/src/main/java/com/gemaar/ui/ar/ArScreen.kt
app/src/main/java/com/gemaar/ui/ar/CatalogOverlay.kt
app/src/main/java/com/gemaar/ui/CollectionScreen.kt
app/src/main/res/raw/angklung_*.ogg
app/src/main/res/drawable-nodpi/ikon_angklung.png
app/src/main/res/drawable-nodpi/ikon_talempong.png
app/src/main/assets/models/angklung.glb
app/src/main/assets/models/talempong.glb
scripts/process_instrument_audio.py
CREDITS.md
app/src/main/assets/audio/NOTICE.md
docs/GLOSSARY.md
```

## Verifikasi

```bash
export JAVA_HOME=/usr/lib/jvm/temurin-25-jdk-amd64
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew installDebug
bash init.sh --check
bash scripts/verify-docs.sh
```

Manual di Tab S9:

1. Katalog 8 alat; Angklung/Talempong bisa dipilih.
2. Angklung: 8 nada, tap tiap nada berbunyi; tap model berbunyi + bergetar.
3. Talempong: model berwarna, pesan audio belum tersedia, tidak ada note bar.
4. Volume 0/100 memengaruhi Angklung.
5. Koleksi: Angklung “Sudah dimainkan”; Talempong “Sudah dilihat” setelah
   model tampil; persist setelah restart.
6. Info kedua alat 4 topik + sumber.
7. HP landscape: katalog 3×2 + next/previous; koleksi 8 kartu bisa digulir.
8. Enam alat lama tetap berfungsi.
9. Layar koleksi menyebut “delapan alat musik tradisional”, bukan “gamelan”;
   kartu budaya alat Jawa masih boleh menyebut gamelan.

## Risiko

- Angklung tinggi/tipis; skala 0,5 bisa terlihat jangkung. Uji dan sesuaikan.
- Talempong tanpa tekstur: material harus terlihat jelas di bawah cahaya AR.
- Model `.blend1` cadangan; minta `.blend` asli untuk ekspor bersih.
- 8 tombol nada di HP; NoteBar adaptif sudah ada, cek teks `1'`.
- `viewedIds` menambah state koleksi; jangan merusak badge lama.
- Sampel PD Mark 1.0: tetap cantumkan atribusi.
- Talempong tanpa audio jangan sampai menandai “dimainkan”.
- Katalog 8 kartu bisa overflow; tambah scroll, jangan mengecilkan tanpa batas.
