# BUG-004 - ARCore native abort di thread `MTC_mapping`

**Status:** Open - perlu reproduksi ulang di marker cetak
**Severity:** High - aplikasi mati total (proses `com.gemaar` hilang)
**Ditemukan:** 2026-12-18
**Device:** Samsung Galaxy A35 5G (`SM-A356E`, `RRCX6029LTB`), Android 16
**Fitur:** F-10 audit performa (T006) dan device test (T007)

## Gejala

Aplikasi **mati mendadak** (kembali ke launcher). Tidak ada exception Kotlin;
proses dibunuh oleh `SIGABRT` dari library native ARCore.

```
Fatal signal 6 (SIGABRT), code -1 (SI_QUEUE) in tid 13987 (MTC_mapping), pid 13744 (com.gemaar)
Abort message: 'F0000 00:00:1797585842.689784 13987 optimization_helpers.cc:517]
  Check failed: static_cast<size_t>(sparse_jacobian.cols()) ==
  kLandmarkDim * point_landmark_ids.size() (0 vs. 54)'
backtrace: libarcore_c.so (offset 0xda4000) ...
```

## Kejadian

| # | Waktu | Setup marker | Hasil |
|---|---|---|---|
| 1 | 2026-12-18 16:24 | Marker di layar laptop **berdiri** | SIGABRT `MTC_mapping` (0 vs. 54) |
| 2 | 2026-12-18 17:28 | Marker di layar **datar di meja** | SIGABRT `MTC_mapping` (0 vs. 105) |

Keduanya memakai **marker yang ditampilkan di layar**, bukan kertas cetak.
Orientasi marker tidak berpengaruh; yang sama adalah media tampilnya.

## Dugaan

Assertion ada di `optimization_helpers.cc` (bundle adjustment / MTC mapping),
kode internal ARCore. Pemicu paling mungkin adalah kualitas fitur marker dari
layar: piksel, moiré, dan pantulan menghasilkan titik fitur yang tidak stabil
sehingga estimasi landmark tidak konsisten. Simbol nada F-10 hanya menambah
node render dan tidak menyentuh data ARCore.

## Langkah berikut

1. Reproduksi dengan **marker kertas A4 21 cm** di perangkat yang sama.
2. Reproduksi di Tab S9 (device target) untuk melihat apakah device-specific.
3. Jika berulang di marker cetak, laporkan ke ARCore issue tracker dengan
   log di `docs/design/UI/exports/verification/F10-T006/T006-arcore-crash.txt`.
4. Sementara: **jangan** memakai marker di layar untuk pengujian AR.

## Dampak ke F-10

T007 tidak bisa diselesaikan dengan marker layar karena `SC-005` (20 ketukan
cepat tanpa crash) gagal akibat crash ini. T007 menunggu marker kertas.

