# 0004 — Panas dan anggaran frame AR di perangkat low/mid-end

**Status:** proposed (belum dikerjakan; tidak urgent)
**Date:** 2026-12-13
**Deciders:** engineering

---

## Context

Pengguna melaporkan HP cepat panas saat memakai GemaAR. Pengukuran di
Samsung Galaxy A25 5G (`SM-A256E`, Exynos 1280) saat aplikasi AR berjalan:

| Metrik | Nilai |
|---|---|
| Suhu AP (SoC) | 54,6 °C |
| Suhu skin | 46,5 °C |
| Status thermal sistem | 4 (throttling) |
| Baterai | 42,8 °C, sedang di-charge via USB |
| CPU `com.gemaar` | ~326% (≈3 core) |
| Kamera AR | 1920×1080 @ 30 FPS |
| Frame | 50th 32 ms, 90th 48 ms, janky 11,7% |
| Build terpasang | `DEBUGGABLE` (APK debug) |

Penyebab yang teramati:

1. Beban AR terus-menerus: kamera 1080p30 + ARCore tracking + Filament PBR.
2. Build debug (tanpa optimasi rilis) menambah CPU/GC.
3. Pengisian daya USB saat pengujian menambah panas baterai/SoC.
4. `onSessionUpdated` memanggil `getAllTrackables()` tiap frame dan membuat
   objek pose.
5. Kompleksitas aset: Angklung 137K triangle, Talempong 286K, Slenthem 65
   material/draw call; semua material `doubleSided=true`.
6. Layar menyala + sesi panjang.

AR memang tidak bisa idle seperti tampilan 3D biasa: kamera dan tracking harus
terus berjalan. Karena itu targetnya bukan “tidak panas sama sekali”, tetapi
menurunkan beban sampai perangkat tidak cepat throttle.

## Problem

Di A25, sistem sudah masuk thermal status 4. Dampaknya bisa berupa turun FPS,
jank, dan memperbesar peluang tracking `PAUSED`. Perlu rencana optimasi yang
terukur tanpa mengorbankan akurasi marker.

## Options considered

| Opsi | Usaha | Risiko | Perkiraan dampak |
|---|---|---|---|
| Uji build release, tanpa charger | Rendah | Rendah | Mengukur kontribusi overhead debug + charging |
| Cache trackable; hindari `getAllTrackables()` per frame | Rendah | Rendah | Mengurangi JNI, alokasi, dan GC tiap frame |
| Kamera 720p30 untuk perangkat low-end | Sedang | Sedang (akurasi marker) | Mengurangi bandwidth ISP/GPU dan panas |
| Optimasi aset (merge material, single-sided, decimate) | Tinggi | Sedang (tampilan) | Mengurangi draw call dan fill rate |
| Turunkan render quality / frame rate | Sedang | Sedang | Mengurangi GPU, tetapi API ARSceneView terbatas |
| Degradasi sadar suhu (device tier) | Tinggi | Tinggi | Adaptif, tetapi kompleks |

## Recommendation (proposed)

Urutan yang disarankan:

1. **Ukur dulu**: build release bertanda tangan debug, cabut charger, pakai
   5–10 menit, catat suhu/CPU/FPS. Ini memisahkan overhead debug + charging
   dari beban AR murni.
2. **Optimasi kecil**: cache `AugmentedImage` yang sedang tracking dan hanya
   panggil `getAllTrackables()` saat perlu (mis. saat `trackedImage` null
   atau tidak `TRACKING`).
3. **Kamera 720p30 di perangkat low-end** (mis. RAM ≤ 6 GB atau GPU lemah),
   lalu uji ulang akurasi marker 21 cm.
4. **Optimasi aset** menyusul: merge material/mesh, rapikan normal lalu
   `doubleSided=false`, dan decimate model >100K triangle.
5. Baru pertimbangkan degradasi sadar suhu bila langkah 1–3 belum cukup.

## Consequences

### Positive
- Beban CPU/GPU dan panas turun tanpa mengubah alur produk.
- Marker tetap 21 cm dan model tetap tampil di marker.
- Perubahan kecil (langkah 2) aman dan mudah diuji.

### Negative
- 720p dapat mengurangi jarak/akurasi tracking di kondisi sulit.
- Optimasi aset butuh waktu dan berisiko mengubah tampilan.
- Panas tidak akan hilang total; AR tetap lebih berat daripada layar biasa.

### Follow-ups
- [ ] Ukur build release tanpa charger di A25.
- [ ] Buat branch `perf/ar-heat` untuk cache trackable + 720p low-end.
- [ ] Catat hasil sebelum/sesudah di `docs/bugs/` atau progress.
- [ ] Tinjau ulang bila ada laporan panas dari perangkat lain.

## Catatan

Dokumen ini belum menjadi keputusan final dan tidak mengubah kode. Fix
`PAUSED`/`LAST_KNOWN_POSE` dan skala model saat ini tidak diubah.
