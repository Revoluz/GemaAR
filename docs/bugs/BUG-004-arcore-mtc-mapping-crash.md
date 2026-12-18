# BUG-004 - ARCore native abort di thread `MTC_mapping`

**Status:** Open - perlu reproduksi ulang di marker cetak
**Severity:** High - aplikasi mati total (proses `com.gemaar` hilang)
**Ditemukan:** 2026-12-18
**Device:** Samsung Galaxy A35 5G (`SM-A356E`, `RRCX6029LTB`), Android 16
**Fitur:** F-10 audit performa (T006) - sesi AR dengan Kendang

## Gejala

Aplikasi **mati mendadak** (kembali ke launcher) sekitar 8 detik setelah 20
ketukan nada cepat. Tidak ada exception Kotlin; proses dibunuh oleh `SIGABRT`
dari library native ARCore.

```
Fatal signal 6 (SIGABRT), code -1 (SI_QUEUE) in tid 13987 (MTC_mapping), pid 13744 (com.gemaar)
Abort message: 'F0000 00:00:1797585842.689784 13987 optimization_helpers.cc:517]
  Check failed: static_cast<size_t>(sparse_jacobian.cols()) ==
  kLandmarkDim * point_landmark_ids.size() (0 vs. 54)'
backtrace: libarcore_c.so (offset 0xda4000) ...
```

## Konteks saat kejadian

- Marker **ditampilkan di layar laptop** (bukan kertas cetak), sehingga
  permukaan memantul dan bisa menimbulkan moiré.
- Perangkat sudah panas: thermal status **3 (SEVERE)**, suhu AP 49-54 °C.
- Sebelum crash, FPS turun dari 60 ke 45-50 dan bertahan (indikasi thread
  mapping ARCore kewalahan).

## Dugaan

Assertion ada di `optimization_helpers.cc` (bundle adjustment / MTC mapping).
Ini kode internal ARCore, bukan kode aplikasi. Pemicu paling mungkin adalah
kualitas fitur marker yang buruk (marker di layar + pantulan) sehingga
estimasi landmark tidak konsisten. Simbol nada F-10 hanya menambah node
render dan tidak menyentuh data ARCore.

## Langkah berikut

1. Reproduksi dengan **marker kertas A4 21 cm** di perangkat yang sama.
2. Reproduksi di Tab S9 (device target) untuk melihat apakah device-specific.
3. Jika berulang di marker cetak, laporkan ke ARCore issue tracker dengan
   log di `docs/design/UI/exports/verification/F10-T006/T006-arcore-crash.txt`.
4. Sementara: hindari pengujian AR memakai marker di layar.

## Bukti

- `docs/design/UI/exports/verification/F10-T006/T006-arcore-crash.txt`
