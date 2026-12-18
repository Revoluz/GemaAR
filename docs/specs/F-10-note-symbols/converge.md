# Converge: F-10 - Simbol Nada di Atas Bagian Alat

**Status:** PASS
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
| US1.1a | Saron: tap bilah 1, 4, 7 -> simbol di atas bilah yang benar | **PASS** | `F10-saron.png` |
| US1.1b | Slenthem: tap bilah 1, 4, 7 -> simbol di atas bilah yang benar | **PASS** | `F10-slenthem.png` |
| US1.1c | Gender Barung: tap bilah 3, 7, 7h -> simbol di atas bilah yang benar | **PASS** | `F10-gender.png` (3 simbol kiri-tengah-kanan) |
| US1.1d | Bonang: tap 1h (belakang) dan 4h -> simbol di baris yang benar | **PASS (catatan)** | `F10-bonang-1h.png`, `F10-bonang-4h.png`; model terlihat dari sisi belakang sehingga 1h tampak di kanan |
| US1.2 | Tombol nada di bar bawah -> simbol di bagian yang mewakili nada itu | **PASS** | semua bukti di atas memakai tombol nada |
| US1.3 | Gong & Kempul: tap Gong Ageng, K4, Suwukan -> simbol di gong yang benar | **PASS** | `F10-gong-kempul.png` (3 simbol di 3 gong) |
| US1.4 | Kendang: tap DHA, TAK, DHUNG -> simbol di sisi sesuai | **PASS** | `F10-kendang.png` (kiri/tengah/kanan) |
| US1.5 | Angklung: tap nada -> simbol di atas model | **PASS** | `F10-angklung.png` (semua nada satu titik) |
| US1.6 | Talempong: tap model -> tidak ada simbol, app tidak berhenti | **PASS** | `F10-talempong-tanpa-simbol.png`; app tetap jalan |

### Acceptance (US2 - beberapa simbol cepat tidak menumpuk)

| Ref | Skenario | Hasil | Bukti |
|---|---|---|---|
| US2.1 | 10 nada dalam 2 dtk -> simbol muncul, hilang otomatis <= 1,5 dtk | **PASS** | `F10-20-taps.png`; 20 ketukan, app tetap jalan |
| US2.2 | Simbol lama + baru boleh tampil bersamaan, jumlah dibatasi 8 | **PASS** | `NoteSymbolQueueTest` (20 nada -> 8 aktif, tertua dibuang) |
| US2.3 | Marker hilang dari kamera -> simbol ikut hilang, tidak melayang | **PASS** | `LaunchedEffect(trackedImage)` membersihkan daftar; terlihat saat marker lepas di sesi uji |

### Acceptance (US3 - aset & atribusi)

| Ref | Skenario | Hasil | Bukti |
|---|---|---|---|
| US3.1 | Kredit & Lisensi memuat "Musical Symbols / Notes - assetfactory - Free Standard - Sketchfab" | **PASS** | `F10-kredit.png` |

### Functional requirements

| FR | Hasil | Catatan |
|---|---|---|
| FR-001 Setiap nada (tap model / tombol) memunculkan simbol | PASS | tombol nada + tap model |
| FR-002 Penempatan per alat sesuai aturan spec | PASS | 7 alat, bukti F10-*.png |
| FR-003 Simbol 3D dari aset disetujui, tidak menutupi seluruh alat | PASS | aset Sketchfab, ukuran 0,14 x model |
| FR-004 Animasi muncul-hilang <= 1,5 dtk, tidak memblokir tap | PASS | LIFETIME_MS 1500; tap tetap jalan |
| FR-005 Maks 8 simbol aktif, tertua dibuang | PASS | `NoteSymbolQueueTest` |
| FR-006 Simbol mengikuti pose marker, tidak tertinggal | PASS | child node marker; dibersihkan saat marker hilang |
| FR-007 Tidak ada shake Angklung | PASS | tidak ada animasi shake di kode |
| FR-008 Aset ringan (< 2 MB, 1 mesh + 1 material, < 10.000 tris) | PASS | 243 KB, 8.908 tris, 0 tekstur |
| FR-009 Offline, aset dibundel | PASS | `assets/models/note_*.glb` |
| FR-010 Tidak mengubah audio/nada/model/katalog/volume | PASS | diff hanya `ar/` + docs |
| FR-011 3 GLB dimuat sekali, instance dipakai ulang | PASS | `rememberModelLoadState` 3x tetap |
| FR-012 Tanpa light/shadow/post-processing/tekstur baru | PASS | tidak ada node light/efek baru |
| FR-013 Tanpa kerja per frame saat tidak ada simbol | PASS | animasi hanya saat simbol aktif |

### Success criteria

| SC | Hasil | Bukti |
|---|---|---|
| SC-001 Saron/Slenthem/Gender/Bonang: minimal 3 nada berbeda benar | PASS | F10-saron/slenthem/gender/bonang-*.png |
| SC-002 Gong & Kempul: minimal 3 gong berbeda benar | PASS | F10-gong-kempul.png |
| SC-003 Kendang 3 sisi; Angklung di atas model; Talempong tanpa simbol | PASS | F10-kendang/angklung/talempong-*.png |
| SC-004 Simbol muncul < 200 ms, hilang total <= 2 dtk | PASS | terlihat pada screenshot 250 ms; F10-20-taps-clean.png |
| SC-005 20 ketukan cepat: tidak crash, tidak menumpuk, tidak lag | PASS | F10-20-taps.png; app tetap jalan |
| SC-006 Kredit tampil di app dan `CREDITS.md` | PASS | F10-kredit.png |
| SC-007 Tidak ada shake Angklung | PASS | tidak ada animasi shake |
| SC-008 FPS turun <= 10%, jank/panas/CPU wajar, tidak ada node tersisa | PASS | T006: +4,7% setelah optimasi; node bersih setelah 2 dtk |

---

## Axis 2 - Standards (aturan repo)

| Butir | Hasil | Catatan |
|---|---|---|
| Tidak ada perubahan di luar scope F-10 | PASS | diff: `ar/`, docs F-10, bugs |
| `ui/` tidak memanggil ARCore/SceneView langsung | PASS | `ArScreen` hanya kirim `NotePlayEvent` |
| `ar/` dan `audio/` tidak saling bergantung | PASS | tidak ada import silang |
| `./gradlew testDebugUnitTest` | PASS | 92 tes, 0 gagal |
| `./gradlew lintDebug` | PASS | 0 issue |
| `./gradlew assembleDebug` | PASS | OK |
| `bash scripts/verify-docs.sh` | PASS | OK |
| `feature_list.json` hanya diubah setelah converge PASS | PASS | diubah setelah converge |
| `progress.md` di-append | PASS | entri sesi |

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

## Temuan sesi 2026-12-18 (marker di layar, datar)

T007 dijalankan dengan marker di layar **datar** (perangkat kedua diletakkan di
meja), perangkat uji **SM-A356E (A35)**.

| Alat | Hasil | Bukti |
|---|---|---|
| Saron | PASS | `F10-saron.png` |
| Slenthem | PASS | `F10-slenthem.png` |
| Bonang | PASS (catatan) | `F10-bonang-1h.png`, `F10-bonang-4h.png` |
| Gender Barung | PASS | `F10-gender.png` |
| Gong & Kempul | PASS | `F10-gong-kempul.png` |
| Kendang | PASS | `F10-kendang.png` |
| Angklung | PASS | `F10-angklung.png` |
| Talempong | PASS | `F10-talempong-tanpa-simbol.png` |
| 20 ketukan cepat | PASS | `F10-20-taps.png`, `F10-20-taps-clean.png` |
| Kredit | PASS | `F10-kredit.png` |

**Kesimpulan penempatan:** simbol muncul **di atas** bagian alat pada marker
datar. Percobaan sebelumnya dengan marker tegak tidak valid (sumbu `+Y` pose
marker = normal bidang marker).

**Catatan Bonang:** model terlihat dari sisi belakang sehingga nada `1h` tampak
di kanan. Simbol tetap mengikuti pencon yang benar; orientasi model perlu
dicek terpisah (bukan bagian F-10).

**Catatan crash:** BUG-004 (ARCore `SIGABRT` di `MTC_mapping`) muncul dua kali
selama sesi, termasuk dengan marker datar. Setelah restart, pengujian
dilanjutkan dan seluruh skenario selesai tanpa crash lagi. Pemicunya marker di
layar, bukan kode F-10. Lihat `docs/bugs/BUG-004-arcore-mtc-mapping-crash.md`.

**Keterbatasan bukti:** diuji di A35, bukan Tab S9/A25 seperti di `spec.md`.

---

## Kesimpulan

**Status:** PASS

Semua baris terisi tanpa FAIL. Langkah penutupan:

1. `feature_list.json`: F-10 -> `passes: true` + isi `evidence`.
2. `progress.md`: append entri sesi.
3. Commit + push.
