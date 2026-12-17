# Credits

## 3D model

> "GAMELAN JAWA" (https://skfb.ly/pzsLX) by eventdesignws is licensed under
> Creative Commons Attribution (http://creativecommons.org/licenses/by/4.0/).
>
> Changes were made: model split into individual instruments, duplicate
> instruments removed, stray geometry removed, and hierarchy cleaned up.

Model dipakai di `docs/design/assets/models/` dan nantinya di
`app/src/main/assets/models/`.

## Preview

Render preview di `docs/design/assets/preview/` dibuat dari model yang sama.

## Audio — Saron Pelog

Sampel Saron di `app/src/main/res/raw/saron_pelog_*.ogg` berasal dari
**CDM Gamelan Sample Library**:

> Copyright (c) 2014 Digitopia — Casa da Música
> https://github.com/Digitopia/CDM-GAMELAN-SAMPLE-LIBRARY
> Licensed under the Artistic License 2.0.

Perubahan: dipotong 2,5 detik, mono, normalisasi, fade-out, OGG Vorbis.
Teks lisensi lengkap dan daftar file ada di
`app/src/main/assets/audio/NOTICE.md` dan
`app/src/main/assets/audio/LICENSE-ARTISTIC-2.0.txt`.

## Audio — F-04 instruments

Sample Slenthem, Bonang, Gender Barung, Gong/Kempul, dan Kendang juga berasal
dari **CDM Gamelan Sample Library** (Copyright © 2014 Digitopia — Casa da
Música, Artistic License 2.0). Perubahan: dipotong 2,5 detik, mono, normalisasi,
fade-out, OGG Vorbis. Daftar file dan keterbatasan Gender nada 4 ada di
`app/src/main/assets/audio/NOTICE.md`.

## Fonts

Aplikasi membundel font dari Google Fonts di `app/src/main/res/font/`, semuanya
di bawah SIL Open Font License 1.1:

- **Alfa Slab One** — display/plakat.
- **Nunito** — body.
- **Caveat** — nama alat di Kartu Budaya (F-05).


## 3D models — F-08

- **Angklung** — Muhamad Ardyan Yulianto — CC BY 4.0.
  Dibuat dari nol dengan referensi tutorial CGNTM
  (https://www.youtube.com/@cgntm6891).
- **Talempong** — Ahmad Fadhil Fanani — CC BY 4.0.
  Dibuat dari nol dengan referensi tutorial CGNTM
  (https://www.youtube.com/@cgntm6891).

## 3D model — F-10 (simbol nada)

- **Musical Symbols / Notes** — assetfactory — **Free Standard** (Sketchfab) —
  https://sketchfab.com/3d-models/musical-symbols-notes-21650103fd294ba8b84cf0e91a9c23e4
  Perubahan: pack dipisah menjadi tiga simbol nada (♪, ♫, ♬), dipusatkan,
  dinormalisasi ke 1 unit, lalu diekspor ulang sebagai GLB untuk aplikasi.
  Sumber pack: `docs/design/assets/models/note_symbols.glb`; aset runtime:
  `app/src/main/assets/models/note_eighth.glb`,
  `note_beamed.glb`, `note_beamed_four.glb`.

## Audio — Angklung (F-08)

Delapan sampel Angklung di `app/src/main/res/raw/angklung_*.ogg` berasal dari
**Internet Archive — “Angklung Sound”** oleh Freddie I. Hofman (2005),
lisensi **Public Domain Mark 1.0**:
https://archive.org/details/angklung_Sdo1. Perubahan: potong 1,2 detik, mono
44,1 kHz, normalisasi, fade-out, OGG Vorbis. Detail di
`app/src/main/assets/audio/NOTICE.md`.
