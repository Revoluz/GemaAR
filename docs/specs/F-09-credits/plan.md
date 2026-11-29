# Plan: F-09 — Kredit & Lisensi

**Input:** `spec.md`
**Status:** approved
**Scope:** overlay kredit dari Pengaturan; hanya model 3D dan audio

## Prinsip

- **Dua kelompok saja**: Model 3D dan Audio. Font, ilustrasi AI, dan pustaka
  perangkat lunak tidak ditampilkan (lisensinya tetap di repo).
- **Statis & luring**: daftar dibaca dari data yang dibundel; tidak ada jaringan.
- **Satu sumber data**: entri kredit hidup di satu katalog data; UI hanya
  merender.
- **Tidak mengubah aset/lisensi**: panel hanya membaca.

## Arsitektur

```
data/
├── CreditEntry.kt       # nama, pembuat, lisensi, sumber, kategori
└── CreditCatalog.kt     # daftar model 3D + audio
ui/
├── components/
│   ├── CreditsPanel.kt  # overlay daftar berkelompok + scroll + X
│   └── SettingsPanel.kt # tambah tombol “Kredit & Lisensi”
└── ...
MainActivity.kt          # state creditsVisible + BackHandler berlapis
```

## Data kredit

`CreditEntry`:
- `name`
- `creator`
- `license`
- `source` (teks URL; boleh kosong)
- `category` (`MODEL_3D`, `AUDIO`)

`CreditCatalog.entries` minimum:

**Model 3D**
- GAMELAN JAWA — eventdesignws — CC BY 4.0 —
  `https://skfb.ly/pzsLX`
- Angklung — Muhamad Ardyan Yulianto — CC BY 4.0 —
  referensi tutorial CGNTM `https://www.youtube.com/@cgntm6891`
- Talempong — Ahmad Fadhil Fanani — CC BY 4.0 —
  referensi tutorial CGNTM `https://www.youtube.com/@cgntm6891`
- Marker AR GemaAR — tim GemaAR — aset proyek

**Audio**
- CDM Gamelan Sample Library — Digitopia / Casa da Música —
  Artistic License 2.0 —
  `https://github.com/Digitopia/CDM-GAMELAN-SAMPLE-LIBRARY`
- Angklung Sound — Freddie I. Hofman — Public Domain Mark 1.0 —
  `https://archive.org/details/angklung_Sdo1`

Catatan kecil di bawah daftar (bukan entri lisensi): “Ikon dan ilustrasi dibuat
dengan AI untuk tim GemaAR.” Font/pustaka tidak dicantumkan.

## Panel kredit

Mengikuti gaya S7/S5:

- Overlay penuh dengan scrim; panel modal tengah maks 720dp, tinggi ±84%.
- Plakat **Kredit & Lisensi** di atas panel.
- Body dapat digulir; judul kelompok **Model 3D** dan **Audio**.
- Scrollbar vertikal 4dp: track `Border` redup, thumb `Primary`; tampil hanya
  saat konten melebihi viewport.
- Tiap entri: nama (tebal), “oleh …”, lisensi, sumber/tautan teks.
- Entri tanpa lisensi → “Lisensi belum dicatat”.
- Tombol tutup X di dalam panel, kanan atas (≥48dp).
- Motion 180ms.
- Teks rata kiri; tautan tidak wajib bisa diklik.

## Pintu masuk & navigasi

- `SettingsPanel` mendapat parameter `onOpenCredits`; tombol sekunder
  **Kredit & Lisensi** di bawah pill “tersimpan otomatis”.
- `MainActivity`:
  - `settingsVisible` (sudah ada) + `creditsVisible` baru.
  - `CreditsPanel` dirender setelah `SettingsPanel` agar berada di atasnya.
  - `onClose` kredit → `creditsVisible = false` (Pengaturan tetap terbuka).
  - `onClose` Pengaturan → `settingsVisible = false; creditsVisible = false`.
  - `BackHandler` kredit → tutup kredit; `BackHandler` Pengaturan → tutup
    Pengaturan.
- Tidak ada tombol kredit di Beranda.

## File yang disentuh

```
app/src/main/java/com/gemaar/data/CreditEntry.kt
app/src/main/java/com/gemaar/data/CreditCatalog.kt
app/src/main/java/com/gemaar/ui/components/CreditsPanel.kt
app/src/main/java/com/gemaar/ui/components/SettingsPanel.kt
app/src/main/java/com/gemaar/MainActivity.kt
app/src/test/java/com/gemaar/data/CreditCatalogTest.kt
CREDITS.md
app/src/main/assets/audio/NOTICE.md
docs/specs/F-09-credits/tasks.md
docs/specs/F-09-credits/converge.md
feature_list.json
progress.md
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

1. Beranda → Pengaturan → tombol **Kredit & Lisensi**.
2. Panel kredit terbuka; dua kelompok; semua entri terbaca.
3. Scroll daftar; X tetap terlihat.
4. X → kembali ke Pengaturan; Back → kembali ke Pengaturan.
5. Tutup Pengaturan → kembali ke layar asal (Beranda/AR).
6. Buka-tutup 10× tanpa crash.
7. Mode pesawat → panel tetap tampil.
8. Bandingkan dengan `CREDITS.md`/`NOTICE.md`: tidak ada model/audio yang
   terlewat.

## Risiko

- Daftar panjang di HP; body scroll dan X fixed.
- Nama/URL panjang; teks membungkus, jangan terpotong.
- Overlay bertumpuk (Pengaturan + Kredit); pastikan Back menutup yang teratas.
- Jangan menampilkan font/software/AI sebagai entri lisensi (sesuai keputusan);
  jangan hapus lisensi mereka dari repo.
- Data kredit harus diperbarui saat aset baru masuk; tambahkan test yang
  memeriksa entri wajib.
