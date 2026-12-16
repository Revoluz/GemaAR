# Converge: F-08 — Angklung & Talempong

**Status:** PASS (dengan catatan device & bukti visual Angklung)
**Tanggal:** 2026-11-30
**Device target:** Samsung Galaxy A25 5G (SM-A256E) — bukan Tab S9
**Catatan:** BUG-001 (flicker A25) masih berlaku; Tab S9 tidak tersedia saat uji.

## Acceptance (spec)

| Ref | Skenario | Hasil | Bukti |
|---|---|---|---|
| US1.1 | Katalog berisi 8 alat | PASS | `F08-Katalog-1.png`, `F08-Katalog-2.png` |
| US1.2 | Pilih Angklung → model/judul | PASS | prefs `selected_instrument=angklung`; log `ready: 8` |
| US1.3 | Pilih Talempong → model berwarna | PASS | `F08-Talempong.png` |
| US1.4 | Katalog 3×2 + next/previous | PASS | `F08-Katalog-1.png` (1/2), `F08-Katalog-2.png` (2/2) |
| US1.5 | Pilih alat sama → tanpa reload | PASS (code path) | `key(instrument.id)` |
| US2.1 | Angklung 8 nada `1–7, 1'` | PASS | uiautomator dump 8 tombol; 8 sample loaded |
| US2.2 | Ketuk nada → sampel berbunyi | PASS | log `play note=angklung_1/6` |
| US2.3 | Ketuk model → nada | PASS (code path) | `InstrumentTapMap` → 0; audio log |
| US2.4 | Ketuk cepat → tumpang tindih | PASS | beberapa stream berurutan di log |
| US2.5 | Volume F-07 berlaku | PASS (code path) | `SoundPoolNotePlayer.setVolume` global |
| US2.6 | Sampel gagal → pesan/nonaktif | PASS (code path) | `NotePlayerState.Failed` |
| US3.1 | Talempong berwarna | PASS | `F08-Talempong.png` (perunggu/kayu) |
| US3.2 | Tanpa note bar | PASS | `F08-Talempong.png` |
| US3.3 | Pesan “Audio Talempong belum tersedia” | PASS | `F08-Talempong.png` |
| US3.4 | Tap model tidak crash | PASS (code path) | tidak ada audio/aksi |
| US3.5 | Info Talempong tetap ada | PASS | unit test kartu; pola F-05 |
| US4.1 | Koleksi 8 kartu | PASS | `F08-Koleksi-1.png`, `F08-Koleksi-2.png` |
| US4.2 | Angklung “Sudah dimainkan” | PASS | badge + prefs `played_instruments=angklung` |
| US4.3 | Talempong “Sudah dilihat” | PASS | badge + prefs `viewed_instruments=talempong` |
| US4.4 | Talempong belum dilihat | PASS | kondisi awal koleksi |
| US4.5 | 8 kartu bisa digulir | PASS | `F08-Koleksi-2.png` |
| US5.1 | Info Angklung 4 topik | PASS | `F08-Info-Angklung.png` |
| US5.2 | Info Talempong 4 topik | PASS | unit test + data |
| US6 | Teks cakupan “alat musik tradisional” | PASS | subtitle koleksi `F08-Koleksi-1.png` |

## Functional requirements

| FR | Hasil | Catatan |
|---|---|---|
| FR-001 katalog 8 alat | PASS | `Catalog.instruments` 8 |
| FR-002 Angklung 8 nada | PASS | `Rows` 1×8 |
| FR-003 sampel berbeda + lisensi | PASS | 8 OGG PD Mark 1.0 |
| FR-004 tap nada/model | PASS | audio log |
| FR-005 Talempong berwarna | PASS | material perunggu/kayu/emas |
| FR-006 tanpa kontrol nada Talempong | PASS | `selectedAudio == null` |
| FR-007 pesan Talempong | PASS | teks khusus |
| FR-008 skala/posisi wajar | PASS | Angklung 0,5 m; Talempong **0,3 m** (log `scale=0.3`) |
| FR-009 katalog 3×2 + next/prev | PASS | halaman 1/2 |
| FR-010 status koleksi | PASS | played/viewed |
| FR-011 persist | PASS | prefs setelah restart |
| FR-012 Info 4 topik + sumber | PASS | `CultureCardMapTest`; screenshot |
| FR-013 warna Talempong | PASS | material dibuat |
| FR-014 batas aset | PASS | Talempong 4,8 MB; Angklung 3,5 MB; OGG <14 KB |
| FR-015 enam alat lama utuh | PASS | 60 unit test; F-04/F-05/F-06 tetap |
| FR-016 aset untuk kredit | PASS | `CREDITS.md`/`NOTICE.md` |
| FR-017 teks cakupan | PASS | subtitle koleksi |
| FR-018 gamelan hanya konteks | PASS | kartu budaya alat Jawa; teks aplikasi netral |

## Success criteria

| SC | Hasil | Bukti |
|---|---|---|
| SC-001 8 alat dipilih | PASS | katalog 1/2, 2/2 |
| SC-002 Angklung 8 nada berbunyi | PASS | 8 sample loaded; log play |
| SC-003 Talempong berwarna + pesan | PASS | screenshot |
| SC-004 badge koleksi benar | PASS | Angklung hijau; Talempong emas |
| SC-005 persist | PASS | prefs setelah restart |
| SC-006 Info 4 topik | PASS | unit + screenshot |
| SC-007 katalog 3×2 + next/prev; koleksi scroll | PASS | screenshot |
| SC-008 enam alat lama | PASS | test suite |
| SC-009 batas aset + lisensi | PASS | 4,8/3,5 MB; NOTICE/CREDITS |
| SC-010 teks cakupan netral | PASS | subtitle “Delapan alat musik tradisional” |

## Kesesuaian desain

| Elemen | Implementasi | Hasil |
|---|---|---|
| Katalog 3×2 | 6 kartu/halaman, 2 halaman | PASS |
| Tombol next/previous | panah + indikator `1/2`, `2/2` | PASS |
| Halaman awal = alat terpilih | Angklung → halaman 2 | PASS |
| Talempong perunggu/kayu/emas | material 6 material; rotasi 90°; skala 0,3 m | PASS (preview + log) |
| Ikon alat | render model 256×191 | PASS (ukuran visual kecil untuk Angklung) |
| Koleksi 8 + badge | hijau dimainkan, emas dilihat | PASS |
| Teks cakupan | “alat musik tradisional” | PASS |

## Verifikasi

```bash
export JAVA_HOME=/usr/lib/jvm/temurin-25-jdk-amd64
./gradlew assembleDebug          # OK
./gradlew testDebugUnitTest      # OK, 60 test
./gradlew lintDebug              # OK, 0 error (3 info versi dependency)
bash init.sh --check             # OK
bash scripts/verify-docs.sh      # OK
```

Bukti: `docs/design/UI/exports/verification/F08-Katalog-1.png`,
`F08-Katalog-2.png`, `F08-Talempong.png`, `F08-Koleksi-1.png`,
`F08-Koleksi-2.png`, `F08-Info-Angklung.png`.

## Catatan bukti

- Angklung: 8 sampel termuat, 8 tombol terdeteksi, audio `angklung_1/6`
  berbunyi. Screenshot model/note bar tidak tertangkap karena marker hilang
  saat pengujian; kontrol dan audio diverifikasi lewat uiautomator + log.
- Getar model Angklung (rotasi 3° 250 ms) belum terlihat di device karena marker
  hilang; jalur kode sudah terpasang.
- Talempong: model berwarna tampil, pesan audio, dan status “Sudah dilihat”
  terverifikasi.
- Katalog 3×2 + next/previous terverifikasi pada halaman 1↔2.
- Ikon Angklung tampak kecil karena modelnya tinggi/kurus; dapat diperbesar
  pada iterasi UI berikutnya.
- A25 memiliki BUG-001 (flicker); Tab S9 belum diuji untuk fitur ini.
- Talempong pada 0,5 m terasa terlalu besar di A25; skala diturunkan ke **0,3 m**
  (sama seperti Slenthem/Kendang). Log device menunjukkan `instrument=talempong
  scale=0.3`; screenshot final 0,3 m belum tertangkap karena marker hilang.
- Screenshot `F08-Talempong.png` diambil sebelum rotasi 90°; bukti model
  terbaru ada di `F08-Talempong-model.png`. Marker hilang saat percobaan
  tangkap ulang, jadi screenshot app setelah rotasi belum ada.

## Deviasi dari plan

1. **Katalog 3×2 per halaman + next/previous**, bukan scroll. Ini permintaan
   produk saat implementasi; spec/plan/tasks sudah disesuaikan.
2. **Skrip audio Angklung terpisah** (`process_angklung_audio.py`) karena
   sumbernya OGG Internet Archive, bukan WAV CDM.
3. **Ikon dirender dari model**, bukan dibuat dengan AI; tidak perlu atribusi
   pihak ketiga.
4. **Talempong tanpa audio** sesuai keputusan; status koleksi “Sudah dilihat”.
5. **Model sumber** disimpan sebagai `talempong_colored.blend` dan
   `angklung_clean.blend`; subdivisi dihapus agar GLB <10 MB.
6. **Talempong dirotasi 90°** agar panjang di X dan lebar di Y seperti alat
   lain; ukuran GLB 5,0 MB.

## Revisi 2026-12-17 — getar Angklung dihapus

Animasi getar Angklung dihapus dari F-08; umpan balik visual nada diganti
fitur F-10 (simbol nada di atas bagian yang dimainkan). Ketuk nada/model
Angklung tetap membunyikan sampel. Tidak ada perilaku getar/shake tersisa di
kode.

## Kesimpulan

F-08 memenuhi acceptance pada Galaxy A25: delapan alat, Angklung 8 nada dengan
audio PD, Talempong berwarna tanpa audio, katalog 3×2 dengan navigasi halaman,
koleksi 8 dengan status dimainkan/dilihat, Info, dan teks cakupan “alat musik
tradisional”. `passes: true` didukung 60 unit test, lint 0, dan bukti device;
catatan keterbatasan visual Angklung/Tab S9 dicantumkan di atas.
