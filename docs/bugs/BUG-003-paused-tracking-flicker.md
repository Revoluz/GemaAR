# BUG-003 — Model hilang-muncul saat ARCore `PAUSED`

**Status:** Fix di branch `fix/ar-paused-flicker` (menunggu uji perangkat)
**Severity:** Medium — seluruh model berkedip saat marker sesaat lepas
**Ditemukan:** 2026-12-13
**Device:** Samsung Galaxy A25 5G (`SM-A256E`, `RRCX207JYBA`)
**Fitur:** F-01/F-03 tampilan model AR di atas marker

## Gejala

Model 3D **hilang utuh lalu muncul utuh** saat marker sesaat blur/tertutup,
tetapi badge masih **“Marker terdeteksi”**. Tidak ada permukaan yang shimmer
(bukan z-fighting). Sering terjadi saat kamera didekatkan ke marker.

## Akar masalah

ARCore punya status trackable:

| Status | Arti | Model di SceneView |
|---|---|---|
| `TRACKING` + `FULL_TRACKING` | Marker terlihat kamera | Tampil |
| `TRACKING` + `LAST_KNOWN_POSE` | Pose terakhir masih dipakai | Tampil |
| `PAUSED` | Pose sementara tidak tersedia | **Langsung disembunyikan** |
| `STOPPED` | Marker tidak dilacak lagi | Hilang |

`AugmentedImageNode` SceneView menyembunyikan node pada frame pertama
`PAUSED`. Grace 500 ms di aplikasi hanya menunda `trackedImage = null`; tidak
bisa menahan hide di dalam node. Jika `PAUSED` < 500 ms, badge belum berubah
tetapi model sudah hilang → terlihat berkedip.

Log A25: **3× `PAUSED` dalam 60 detik**, **1× model benar-benar hilang**
(sekitar 0,6 detik) lalu muncul lagi.

## Perbaikan

`ArController.kt`:

- Ganti `AugmentedImageNode` dengan **`Node` world-space** + `ModelNode`.
- Pose model diperbarui **hanya saat `FULL_TRACKING`** dari
  `image.centerPose`.
- Saat `PAUSED`/`LAST_KNOWN_POSE`, pose terakhir **dibekukan**; model tidak
  hilang dan tidak tertarik ke kamera.
- `MARKER_LOST_GRACE_MS` dinaikkan ke **1000 ms**; model baru dihapus kalau
  marker tidak kembali dalam 1 detik.
- Tap-map memakai pose beku yang sama.

`ArUiState.MarkerOutOfView` + badge:

- `FULL_TRACKING` → **“Marker terdeteksi”** (hijau).
- Marker tidak terlihat tetapi model ditahan → **“Marker tidak terlihat”**
  (biru).
- Setelah grace → **“Marker hilang”** (merah), model dihapus.

## `LAST_KNOWN_POSE` ikut diperbaiki (minimal)

Uji A25 menunjukkan kasus kedua: marker terlihat, tetapi ARCore melaporkan
`TRACKING` + `LAST_KNOWN_POSE`. Dengan syarat lama (`FULL_TRACKING`), model
disembunyikan setelah grace dan badge berubah **“Marker hilang”** padahal
marker masih di depan kamera.

Perbaikannya satu baris: `isMarkerVisible` menerima
`TrackingState == TRACKING` (fixed image), sesuai panduan ARCore. Badge tetap
memakai `markerInView = FULL_TRACKING`, jadi saat pose terakhir dipakai badge
menunjukkan **“Marker tidak terlihat”**, bukan “terdeteksi” palsu.

## Yang tidak termasuk

- Fit-to-marker / perubahan skala model (eksperimen terpisah).
- Format model: GLB sudah benar; bukan penyebab `PAUSED`.

## Verifikasi

- Unit test, lint, compile, assemble, `verify-docs`.
- A25: arahkan ke marker, tutup/geser < 1 detik → model tidak berkedip;
  geser > 1 detik → badge “Marker tidak terlihat” lalu “Marker hilang”;
  arahkan kamera ke atas → model tidak membesar.
