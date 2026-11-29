# Audio Notice — Saron Pelog

The seven Saron audio samples in `app/src/main/res/raw/saron_pelog_*.ogg`
are derived from the **CDM Gamelan Sample Library**.

## Source

- Repository: https://github.com/Digitopia/CDM-GAMELAN-SAMPLE-LIBRARY
- Collection: *Gamelão da Casa Da Música — Porto, Portugal*
- Instrument set: **Saron Barung Pelog**
- Original files used:
  - `SARON/SBPL1.wav`
  - `SARON/SBPL2.wav`
  - `SARON/SBPL3.wav`
  - `SARON/SBPL4.wav`
  - `SARON/SBPL5.wav`
  - `SARON/SBPL6.wav`
  - `SARON/SBPL7.wav`

## Copyright and license

> Copyright (c) 2014 Digitopia — Casa da Música
>
> Licensed under the Artistic License 2.0.
>
> The full license text is included in
> `app/src/main/assets/audio/LICENSE-ARTISTIC-2.0.txt`.

## Changes made

The original WAV recordings were modified for use in this application:

- trimmed to 2.5 seconds from the attack,
- mixed from stereo to mono,
- peak-normalized to −1 dBFS,
- given a 100 ms fade-out,
- encoded as OGG Vorbis (quality 4, 44.1 kHz, mono).

The derived files are:

```
app/src/main/res/raw/saron_pelog_1.ogg
app/src/main/res/raw/saron_pelog_2.ogg
app/src/main/res/raw/saron_pelog_3.ogg
app/src/main/res/raw/saron_pelog_4.ogg
app/src/main/res/raw/saron_pelog_5.ogg
app/src/main/res/raw/saron_pelog_6.ogg
app/src/main/res/raw/saron_pelog_7.ogg
```

The processing is reproducible with
`scripts/process_saron_audio.py`. Raw WAV files are not committed to this
repository.

## Naming

`SBPL1` is the lowest note and `SBPL7` the highest, matching the left-to-right
key order of the playable Saron model.

---

# F-04 — Instrument audio

The following samples are also derived from the same CDM collection, with the
same processing (2.5 s trim, mono, −1 dBFS, 100 ms fade, OGG Vorbis quality 4,
44.1 kHz).

| App files | Original CDM files | Instrument |
|---|---|---|
| `slenthem_1..7.ogg` | `GENDER/GSPL1..7.wav` | Gender Slenthem (Pelog) |
| `bonang_1..6.ogg` | `BONANG/BBPL1..6.wav` | Bonang barung (low row) |
| `bonang_1h..6h.ogg` | `BONANG/BBPL1h..6h.wav` | Bonang barung (high row) |
| `gender_1,2,3,5,6,7.ogg` | `GENDER/GBPL1,2,3,5,6,7.wav` | Gender Barung (low row) |
| `gender_1h,2h,3h,5h,6h,7h.ogg` | `GENDER/GBPL1h,2h,3h,5h,6h,7h.wav` | Gender Barung (high row) |
| `gong_ageng.ogg` | `GONG/GAf.wav` | Gong ageng |
| `kempul_1,2,3,5,6,7.ogg` | `GONG/GKPL1f,2f,3f,5f,6f,7f.wav` | Kempul |
| `suwukan.ogg` | `GONG/GSf.wav` | Gong suwukan |
| `kendang_dha.ogg` | `DRUMS/KENDHANG AGENG/DHA.wav` | Kendang ageng |
| `kendang_dlang,lung,tak,thung,tong.ogg` | `DRUMS/CIBLON_TAMBOR_MEDIO/*.wav` | Kendang ciblon |
| `kendang_dhung.ogg` | `DRUMS/KETIPUNG_TAMBOR PEQUENO/DHUNG.wav` | Kendang ketipung |

## Known sample limitation

CDM does not provide `GBPL4` (Gender Barung Pelog note 4). The app maps Gender
bar 4 to the note-3 sample (`gender_3` / `gender_3h`) as the nearest neighbor.
CDM also does not provide `GKPL4` (Kempul Pelog note 4). The app maps Kempul 4
to the Kempul-3 sample (`kempul_3`). Both are temporary limitations and are
documented in `docs/specs/F-04-instrument-audio/`.

Gong & Kempul uses nine model positions: Gong Ageng, Kempul 1–7, and Suwukan.

Kendang uses seven available strokes; it is not a complete two-head kendang
simulation.

Processing is reproducible with `scripts/process_instrument_audio.py`.


---

# F-08 — Angklung

The eight Angklung samples in `app/src/main/res/raw/angklung_*.ogg` are derived
from the **Internet Archive** item *Angklung Sound*:

- Source: https://archive.org/details/angklung_Sdo1
- Creator: Freddie I. Hofman (2005)
- License: **Public Domain Mark 1.0**
- Original files: `sound/sdo.ogg`, `sre.ogg`, `smi.ogg`, `sfa.ogg`,
  `ssol.ogg`, `sla.ogg`, `ssi.ogg`, `sdo1.ogg`

Processing: trimmed to 1.2 s, mono 44.1 kHz, peak-normalized to −1 dBFS,
100 ms fade-out, OGG Vorbis quality 4. Files:

```
app/src/main/res/raw/angklung_1.ogg   (do)
app/src/main/res/raw/angklung_2.ogg   (re)
app/src/main/res/raw/angklung_3.ogg   (mi)
app/src/main/res/raw/angklung_4.ogg   (fa)
app/src/main/res/raw/angklung_5.ogg   (sol)
app/src/main/res/raw/angklung_6.ogg   (la)
app/src/main/res/raw/angklung_7.ogg   (si)
app/src/main/res/raw/angklung_1h.ogg  (do tinggi)
```

Reproducible with `scripts/process_angklung_audio.py`.
