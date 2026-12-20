# progress.md

> Sumber: Anthropic *Effective Harnesses for Long-Running Agents*.
> File ini adalah **memori antar sesi**. Chat boleh hilang; file ini tidak.
>
> Aturan:
> - **Append-only.** Jangan hapus entri lama.
> - Setiap sesi menulis satu entri + satu handoff card.
> - Maksimal 8 baris per entri. Kalau lebih, itu bukan progress — itu cerita.

---

## Format

```markdown
## YYYY-MM-DD HH:MM — <area> — <fitur/task>
- Done: <apa yang selesai> (<commit>)
- Contract: <berubah? apa?> | no
- Docs: <file yang di-update>
- Next: <langkah berikutnya>
- Blocked: <kalau ada>
```

## Handoff card (dipakai saat pindah area atau menutup sesi)

> Jangan mengulang isi artefak lain. Sebut path-nya saja.
> Tujuannya: agent berikutnya bisa lanjut tanpa membaca seluruh riwayat chat.

```markdown
## Handoff — HH:MM, BE → FE
- Selesai: register + login endpoint (commit a1b2c3)
- Kontrak: berubah, sudah regenerate
- Belum: logout (T4)
- Boleh mulai: halaman login, pakai client terbaru
- Jebakan: cookie httpOnly, jangan localStorage
- Baca: docs/specs/F-02-login/spec.md, tasks.md
- Fokus sesi berikutnya: Phase 3 (UI)
```

---

## Log

## 2026-12-20 — docs — pindahkan gambar referensi visual
- `image.png` + `image-1.png` s.d. `image-5.png` → `docs/design/UI/reference/`
- Path di `DESIGN.md`, `SCREENS.md`, `ui.pen` diperbarui
- Tidak ada perubahan kode

## 2026-12-18 - AR - F-10 T007 PASS (marker layar datar)
- Semua alat teruji di SM-A356E: Saron, Slenthem, Gender, Bonang, Gong & Kempul, Kendang, Angklung, Talempong
- Simbol muncul di atas bagian alat; 20 ketukan cepat tanpa crash; simbol bersih setelah 2 dtk; kredit tampil
- BUG-004 muncul 2x (marker di layar) lalu sesi dilanjutkan setelah restart; dicatat sebagai bug terpisah
- `feature_list.json` F-10 -> passes true; converge.md PASS; bukti di `verification/F10-T007/`
- Verify: 92 unit test, lint 0, assembleDebug OK, verify-docs OK

## 2026-12-18 - AR - F-10 T007 sebagian (marker layar datar)
- Marker datar (perangkat kedua di meja): Saron PASS, Slenthem PASS, Bonang PASS (model terlihat dari belakang)
- Penempatan simbol terbukti BENAR pada marker datar; percobaan marker tegak sebelumnya tidak valid
- BUG-004 terulang dengan marker datar → pemicunya marker di layar, bukan orientasi; sesi berhenti di Gender Barung
- Bukti: `verification/F10-T007/` (saron, slenthem, bonang, crash log); converge.md diisi sebagian
- F-10 tetap `passes: false`; T007 lanjut dengan marker kertas

## 2026-12-18 - AR - F-10 T007 dicoba di marker layar (tidak valid)
- Percobaan T007 di SM-A356E dengan marker di layar laptop (vertikal)
- Temuan: pose marker ARCore memakai +Y = normal bidang; pada marker vertikal simbol bergeser ke arah kamera, bukan ke atas
- Kesimpulan: penempatan simbol BUKAN bug; hanya valid untuk marker datar. T007 harus pakai marker kertas di meja
- Kode: `targetFor` menerima `modelTopY` opsional dari bounding box node (fallback rasio tetap); debug log dibersihkan
- Converge.md: prasyarat marker datar + tabel temuan; F-10 tetap `passes: false`
- Verify: 92 unit test, lint 0, assembleDebug OK

## 2026-12-18 - AR - F-10 T007 diserahkan (handoff)
- Marker kertas A4 ada di partner; sesi ini hanya punya marker di layar (memicu BUG-004)
- Dibuat `docs/specs/F-10-note-symbols/converge.md` sebagai checklist + panduan T007 (status PENDING)
- F-10 tetap `passes: false`; T006 sudah [x] dengan bukti di `verification/F10-T006/`
- Next: partner jalankan T007 pakai marker cetak (Tab S9/A25 atau A35), isi converge.md
- Blocked: butuh marker kertas A4 21 cm + perangkat ARCore

## 2026-12-18 - AR - F-10 T006 audit performa (perangkat)
- Ukur SM-A356E (A35, Android 16): FPS SurfaceFlinger, CPU, suhu, memori; 20 nada via `adb input tap`
- Temuan: sebelum optimasi FPS burst -11,7% (59,0 → 52,1); animasi dipindah ke `node.scale`/`node.position` tanpa state Compose → +4,7% (49,2 → 51,5)
- Tidak ada node simbol tersisa setelah 3 dtk; CPU/suhu stabil (thermal status 3)
- BUG-004 baru: ARCore `SIGABRT` thread `MTC_mapping` (marker di layar, HP panas) - bukan kode F-10
- Bukti: `docs/design/UI/exports/verification/F10-T006/`; T006 [x]; next T007

## 2026-12-18 - AR - F-10 T006 audit performa (statis)
- `ar/NoteSymbolQueue.kt`: antrean simbol aktif dipisah dari controller (push/remove, batas 8, giliran 3)
- `ArController`: pakai antrean; entri tanpa node (model gagal dimuat) langsung dibuang
- Tes `NoteSymbolQueueTest`: 20 nada → 8 aktif, id tertua dibuang, siklus model 0-1-2, remove
- Audit statis FR-011/012/013 + SC-008 dicatat di `plan.md`; FPS/jank/panas perangkat BELUM (tidak ada device) → T007
- Verify: unit test 92 OK

## 2026-12-18 - AR - F-10 T002 Angklung (T002 selesai)
- `InstrumentTapMap`: cabang `angklung` → `PartCenter(0,0)` untuk 8 nada, di luar itu null
- Rasio tinggi diverifikasi dari mesh: tinggi = dimensi terbesar → `ANGKLUNG_HEIGHT_RATIO` 1,000
- Tes: 8 nada di titik sama + out-of-range; Talempong tetap null; tasks.md Angklung [x]
- T002 tuntas: 7 alat ber-audio terpetakan, Talempong tanpa simbol
- Verify: unit test 87 OK; next T006 audit performa

## 2026-12-18 - AR - F-10 T002 Kendang
- `InstrumentTapMap.kendangCenter`: pad 0–2 kiri, 3 tengah, 4–6 kanan; x = -0,25/0/+0,25 × modelScale, z=0
- Rasio tinggi diverifikasi dari mesh: 0,2829/0,3584 = 0,7893 → `KENDANG_HEIGHT_RATIO` 0,789
- Tes: 3 sisi + semua pad per sisi + out-of-range; tasks.md Kendang [x]; sisa Angklung
- Verify: unit test 84 OK

## 2026-12-18 - AR - F-10 T002 Gong & Kempul
- `InstrumentTapMap.markerLocalCenter` cabang `gong_kempul` dari `GONG_CENTERS` (9 gong, lebar 2,5320467, z=0)
- Rasio tinggi diverifikasi dari mesh: 1,4601/2,5320 = 0,5767 → `GONG_HEIGHT_RATIO` 0,577
- Tes: 9 gong kiri→kanan + out-of-range; tasks.md Gong & Kempul [x]; sisa Kendang, Angklung
- Verify: unit test 81 OK

## 2026-12-18 - AR - F-10 T002 Bonang
- `InstrumentTapMap`: `PartCenter(x,z)` + `markerLocalCenter`; pusat pencon Bonang diukur dari mesh (lebar 1,7906)
- Baris belakang `z=-0,1106`, depan `z=+0,1238`; `NoteSymbolPlacement` pakai z dari pusat bagian, tinggi 0,307
- Tes: 12 pencon (x/z per baris) + out-of-range; tasks.md Bonang [x]; sisa Gong, Kendang, Angklung
- Verify: unit test 78 OK

## 2026-12-18 - AR - F-10 T002 Gender Barung
- `InstrumentTapMap.markerLocalCenterX` cabang `gender_barung` dari `GENDER_CENTERS` (14 bilah, lebar 1,444458)
- `NoteSymbolPlacement.targetFor` cabang Gender Barung (rasio tinggi 0,398, z=0); sisa 4 alat handoff
- Tes: `NoteSymbolPlacementTest` + `InstrumentTapMapTest` (14 bilah + out-of-range); tasks.md Gender Barung [x]
- Verify: unit/lint/assemble/verify-docs OK

## 2026-12-18 - AR - F-10 T002 Slenthem
- `InstrumentTapMap.markerLocalCenterX` ekspos `SLENTHEM_CENTERS` (lebar 0,8447165) + null di luar jangkauan
- `NoteSymbolPlacement.targetFor` cabang Slenthem (rasio tinggi 0,680, z=0); sisa 5 alat handoff
- Tes: `NoteSymbolPlacementTest` + `InstrumentTapMapTest`; tasks.md Slenthem [x]
- Verify: unit test ar OK, lint 0 issue, assembleDebug OK; verify-docs setelah commit

## 2026-12-17 - AR - tuning simbol nada Saron
- Ukuran simbol 0,22 → **0,14**; margin atas 0,02 → **0,08**; naik 0,35 → **1,8×**
- Durasi 1000 → **1500 ms**; fade 28% → **50% akhir** (±750 ms)
- Docs spec/plan/tasks disesuaikan; hanya pilot Saron
- Next: uji visual A25, lalu lanjut T006/T007

## 2026-12-17 — AR — F-10 pilot Saron + kredit simbol nada
- `NoteIndex.markerLocalCenterX`, `NoteSymbolPlacement` (hanya Saron; alat lain null/handoff)
- `ArScreen` → `NotePlayEvent`; `ArController` memuat 3 GLB sekali + animasi pop/naik/fade, maks 8
- `CreditCatalog` + tes: Musical Symbols / Notes — assetfactory — Free Standard — Sketchfab
- Tasks: TODO per alat (Saron selesai; 6 alat handoff; Talempong tidak)
- Verify: unit/lint/assemble/verify-docs OK; device test T006/T007 belum

## 2026-12-17 — docs — F-10 optimasi simbol nada
- Urutan simbol tetap bergiliran (`♪→♫→♬→ulang`), bukan random
- Spec/plan/tasks: anggaran performa 243 KB, 8.9K tris, 0 tekstur, maks 8 node, load sekali
- Tambah SC-008 + task T006 audit performa (anti-lag); device test jadi T007
- Belum ada kode; next implementasi T002 setelah plan/tasks disetujui

## 2026-12-17 — AR — F-10 plan & tasks disiapkan
- Spec F-10 dikunci (approved): pemetaan Kendang, 3 simbol bergiliran, ±1 dtk, maks 8
- Plan + tasks dibuat di `docs/specs/F-10-note-symbols/`; hanya T001 aset yang selesai
- Belum ada kode implementasi F-10; kode WIP sebelumnya sudah di-revert
- Next: mulai T002 setelah plan/tasks disetujui

## 2026-12-17 — AR — F-10 aset & spec (belum coding)
- GLB Sketchfab `musical_symbols__notes.glb` (609 KB, 10 mesh) diunduh; dipilih 3 simbol: ♪ ♫ ♬
- Runtime dipisah/dipusatkan/dinormalisasi via `scripts/split_note_symbols.py`; validasi gltf-transform OK
- Aset: `note_eighth.glb`, `note_beamed.glb`, `note_beamed_four.glb`; source pack di `docs/design/assets/models/`; preview `10_note_symbols.png`
- CREDITS + `docs/design/assets/README.md` diperbarui; spec F-10 draft dirapikan
- Kode implementasi WIP di-revert; plan/tasks belum dibuat
- Next: konfirmasi pemetaan Kendang + durasi/simbol, lalu plan/tasks

## 2026-12-17 — AR — F-10 simbol nada; hapus shake Angklung
- `feature_list.json`: F-10 “Simbol nada di atas bagian alat yang dimainkan” (passes false)
- Spec draft: `docs/specs/F-10-note-symbols/spec.md`; aset Sketchfab Musical Symbols / Notes (Free Standard, glTF/GLB)
- Hapus shake Angklung dari `ArController`/`ArScreen`; revisi F-08 spec/plan/tasks/converge
- Next: jawab open questions F-10, lalu plan/tasks; unduh & konversi aset ke GLB

## 2026-12-13 — docs — rencana panas AR (ADR 0004)
- ADR proposed: `docs/decisions/0004-ar-heat-and-frame-budget.md`
- Ukur release tanpa charger → cache trackable → 720p low-end → optimasi aset
- Belum ada perubahan kode; tidak urgent
- Next: kerjakan saat diprioritaskan

## 2026-12-13 — AR — merge revisi skala ke main
- Merge fast-forward `tune/model-scale-revision` (`620dd81`, `a823948`)
- Saron/Bonang/Gong & Kempul/Gender Barung 0,1932 m; alat lain 0,168 m
- Verify: unit/lint/assemble/verify-docs OK
- Next: push origin/main

## 2026-12-13 — AR — revisi skala 4 alat +10% lalu +5%
- Saron/Bonang/Gong & Kempul/Gender Barung: pengali 1,15 → 0,1932 m; alat lain 0,168 m
- `ModelScale.arTargetMeters()` + `ModelScaleTest`
- Docs: converge F-03; tanpa version bump
- Next: uji A25, lalu merge bila setuju

## 2026-12-13 — AR — merge `tune/model-scale` ke main
- Merge fast-forward `tune/model-scale` (`b4d4ec3`) → `main`
- Skala seragam 0,168 m (fit-to-marker 0,21 × 0,8); tap-map ikut
- Fix PAUSED/LAST_KNOWN_POSE tetap utuh
- Verify: unit/lint/assemble/verify-docs OK
- Next: uji final perangkat; push origin/main

## 2026-12-13 — AR — tuning skala `tune/model-scale`
- Branch dari `main`; skala seragam fit-to-marker × 0,8 = 0,168 m
- `ModelScale.MODEL_SCALE_MULTIPLIER` satu tombol untuk 20% lebih kecil/besar
- Tap-map ikut skala; fix PAUSED/LAST_KNOWN_POSE tidak berubah
- Docs: converge F-03; tanpa version bump
- Next: uji visual A25, lalu setel pengali bila perlu

## 2026-12-13 — AR — merge fix `PAUSED` ke main
- Merge fast-forward `fix/ar-paused-flicker` → `main` (`846afb7`, `841cfc5`)
- Isi: node world-space tahan pose saat PAUSED + grace 1000 ms; LAST_KNOWN_POSE minimal; badge `MarkerOutOfView`
- Tidak membawa fit-to-marker / eksperimen skala / ADR versi
- Verify: unit/lint/compile/assemble/verify-docs OK
- Next: push `origin/main` bila disetujui; uji final perangkat

## 2026-12-13 — AR — branch bersih BUG-003 `PAUSED`
- Branch `fix/ar-paused-flicker` dari `main`; hanya fix PAUSED, tanpa fit/scale/LKG
- `ArController`: `Node` world-space, pose hanya FULL_TRACKING, grace 1000 ms
- `ArUiState.MarkerOutOfView` + badge "Marker tidak terlihat"
- Docs: BUG-003, README bug, converge F-03; tanpa version bump/ADR
- Tambahan hasil uji A25: `LAST_KNOWN_POSE` tetap dianggap tracked (fixed image), badge FULL_TRACKING
- Verify: unit/lint/compile/assemble/verify-docs; device A25 sudah tampil normal
- Next: uji transisi PAUSED/keluar marker, lalu merge ke main

## 2026-11-30 02:30 — F-09 — kredit & lisensi selesai
- Overlay Kredit & Lisensi dari Pengaturan; hanya Model 3D + Audio
- Data: GAMELAN JAWA/eventdesignws, Angklung/Muhamad Ardyan Yulianto, Talempong/Ahmad Fadhil Fanani, marker, CDM, Angklung Sound
- Scrollbar vertikal terlihat di Kredit + Koleksi; X/Back berlapis
- Verify: 66 unit test, lint 0 error (3 info versi), assembleDebug, init --check, verify-docs; A25
- Next: MVP F-00..F-09 selesai; tinggal uji Tab S9/QA

## 2026-11-30 02:15 — F-08 — skala Talempong
- Talempong terlalu besar di 0,5 m; `modelScale` diturunkan ke **0,3 m** (seperti Slenthem/Kendang)
- Unit test skala diperbarui; build/test OK; log device `scale=0.3`
- Screenshot final 0,3 m belum ada karena marker hilang

## 2026-11-30 02:05 — F-08 — selesai
- Katalog 3×2 + next/previous; 8 alat; halaman awal mengikuti alat terpilih
- Angklung 8 nada PD, audio log, kontrol 8 tombol; Talempong berwarna, tanpa audio, rotasi 90°
- Koleksi: Angklung "Sudah dimainkan", Talempong "Sudah dilihat"; Info Angklung; copy "alat musik tradisional"
- Verify: 60 unit test, lint 0 (3 info versi), assembleDebug, init --check, verify-docs; device A25
- Catatan: BUG-001 A25; Tab S9 belum diuji; screenshot app setelah rotasi belum ada
- Next: F-09 Kredit & Lisensi

## 2026-11-30 01:55 — F-08 — Talempong rotasi 90°
- Model Talempong dirotasi agar panjang X / lebar Y (6,15 × 4,19 m model)
- GLB diekspor ulang 5,0 MB; ikon diperbarui; material tetap
- Catatan: screenshot F08-Talempong perlu diperbarui bila marker terlihat

## 2026-11-30 01:50 — F-08 — katalog 3×2 + next/previous
- Perubahan produk: katalog tetap 3×2 per halaman; tombol next/previous; tanpa scroll
- Halaman awal mengikuti alat terpilih; halaman 2 berisi Angklung/Talempong
- Update spec/plan/tasks + `SCREENS.md`

## 2026-11-30 01:45 — F-08 — teks cakupan
- Tambahan: aplikasi tidak khusus gamelan; teks cakupan memakai “alat musik tradisional Indonesia”
- Spec: US6 + FR-017/018 + SC-010; plan/tasks T007 copy pass (CollectionScreen, PRODUCT.md, GLOSSARY.md)
- Kartu budaya alat Jawa tetap boleh menyebut gamelan sebagai konteks
- Next: implementasi, mulai T001 aset

## 2026-11-30 01:35 — F-08/F-09 — plan + tasks
- F-08 plan/tasks: T001 aset (warna Talempong + export Angklung), T002 audio 8 nada PD, T003 katalog 8 + pesan Talempong, T004 Angklung 8 nada + getar, T005 koleksi viewed, T006 Info, T007 device, T008 converge
- F-09 plan/tasks: T001 CreditCatalog, T002 CreditsPanel, T003 entry dari Pengaturan + Back berlapis, T004 device, T005 converge
- Kredit: hanya Model 3D + Audio; model CC BY 4.0 (nama + CGNTM), audio CDM + Angklung PD
- Next: implementasi T001 F-08 (aset) atau T001 F-09 (data)
- Blocked: butuh berkas `.blend` asli (bukan `.blend1`) untuk ekspor bersih

## 2026-11-30 01:15 — F-08/F-09 — referensi tutorial
- Channel referensi: CGNTM — https://www.youtube.com/@cgntm6891
- Dicatat di F-08 dan daftar kredit F-09 sebagai “Referensi tutorial”, bukan pemegang hak model
- Lisensi model tetap CC BY 4.0 (Angklung: Muhamad Ardyan Yulianto; Talempong: Ahmad Fadhil Fanani)

## 2026-11-30 01:10 — F-08/F-09 — lisensi model final
- Model dibuat dari nol; lisensi **CC BY 4.0**
- Angklung: Muhamad Ardyan Yulianto; Talempong: Ahmad Fadhil Fanani
- Kredit panel: hanya Model 3D + Audio; aset AI tidak perlu entri
- Sisa opsional: URL/nama channel tutorial untuk baris referensi
- Next: plan/tasks F-08/F-09 bila disetujui

## 2026-11-30 01:00 — F-08/F-09 — nama pembuat model
- Talempong: Ahmad Fadhil Fanani; Angklung: Muhamad Ardyan Yulianto
- Kredit dibatasi model 3D + audio; aset AI tidak perlu entri lisensi
- Sisa keputusan: lisensi model (CC BY 4.0 / all rights reserved / aset proyek) dan apakah ada aset tutorial yang dipakai langsung
- Next: tunggu keputusan lisensi, lalu plan/tasks F-08/F-09

## 2026-11-30 00:45 — F-08/F-09 — spec alat baru + kredit
- F-08 spec: Angklung (model 3 unit + 8 nada, sampel PD Internet Archive), Talempong (model berwarna, tanpa audio), katalog/koleksi/info 8 alat
- Talempong: palet perunggu + kayu gelap + aksen emas; referensi Wikimedia Commons; "sudah dilihat" saat model tampil
- F-09 spec: overlay Kredit & Lisensi dari Pengaturan, daftar Model/Audio/Font/Ilustrasi/Perangkat Lunak
- Sumber audio Angklung: archive.org `angklung_Sdo1` (Public Domain Mark 1.0); AngklungFM MIT sebagai cadangan; AngklungBeats tanpa lisensi (tidak dipakai)
- Next: review spec F-08/F-09, lalu plan/tasks
- Blocked: lisensi/nama pembuat model baru + sumber ilustrasi latar perlu konfirmasi

## 2026-11-27 21:05 — F-07 — selaraskan matriks state S7
- Done: `SCREENS.md` baris S7 "gagal menyimpan → toast" jadi "pesan singkat di dalam panel + nilai kembali"; `converge.md` + `tasks.md` catatan T007 ikut disesuaikan
- Alasan: `spec.md` FR-012 hanya mewajibkan "pesan singkat"; `SCREENS.md` menyatakan dirinya bukan sumber acceptance criteria, jadi baris itu deskripsi basi
- Unchanged: `spec.md`, `plan.md` (tidak ada acceptance criteria yang diubah)
- Contract: no
- Docs: docs/design/SCREENS.md, docs/specs/F-07-volume/{converge.md,tasks.md}
- Next: commit + push F-07
- Blocked: none

## 2026-11-27 20:55 — F-07 — T007 converge
- Done: `converge.md` (Spec + Standards PASS); `feature_list.json` F-07 `passes: true` + evidence; path spec diperbaiki ke `F-07-volume`; `SCREENS.md` S7 `draft` → `built`; `exports/README.md` tambah 4 baris F07
- Verified: 56 unit test 0 gagal, lint OK, `init.sh --check` OK, `verify-docs` OK
- Open decision: matriks state S7 menulis "toast", implementasi pesan teks di panel — dokumen tidak diubah, menunggu keputusan produk
- Contract: no
- Docs: docs/specs/F-07-volume/{converge.md,tasks.md}, feature_list.json, docs/design/SCREENS.md, docs/design/UI/exports/README.md
- Next: F-07 selesai; lanjut fitur berikutnya di `feature_list.json`
- Blocked: none

## 2026-11-27 20:43 — F-07 — T006 uji device + screenshot
- Done: uji di SM-A356E, bukan Tab S9 (deviasi device): 100/40/0 mengubah bunyi, persist 40 setelah app ditutup total, A/B alat lain beda jelas, geser cepat ±20× final 31% tersimpan tanpa crash, 150 → tampil 100%
- Evidence: `docs/design/UI/exports/verification/F07-{100,40,0,AR}.png`
- Catatan: latar panel hitam hanya di screenshot (di HP frame beku normal); prefs menyimpan 150 sampai slider dilepas walau UI 100%
- Contract: no
- Docs: docs/specs/F-07-volume/tasks.md (T006 dicentang + catatan)
- Next: T007 converge (`converge.md`, `SCREENS.md`, `exports/README.md`, `feature_list.json`)
- Blocked: none

## 2026-11-27 19:56 — F-07 — T005 pause AR saat panel dari AR
- Done: `ArController(paused)` memegang `LifecycleRegistry` sendiri dan meneruskannya ke `ARSceneView(lifecycle = ...)`; ditahan di STARTED selama panel terbuka; `ArScreen(paused)`; `MainActivity` mengirim `paused = settingsVisible`
- Contract: no — `ar/` tetap tidak membaca state UI, nilai masuk lewat parameter; kontrak di `plan.md` "Pause AR" sudah sesuai
- Docs: docs/specs/F-07-volume/tasks.md (T005 dicentang + catatan bukti)
- Next: T006 uji device + screenshot `F07-*.png` (butuh marker fisik di depan kamera)
- Blocked: none

## 2026-11-27 19:35 — F-07 — T004 wiring Beranda + gear AR + state global
- Done: `MainActivity` memegang `settingsVisible`/`volumePercent` + overlay `AnimatedVisibility` (motion 180ms) + `BackHandler` + simpan saat commit (gagal → nilai kembali + pesan); `HomeScreen(onOpenSettings)`; `ArScreen(onOpenSettings, volumePercent)` + `notePlayer.setVolume(percent/100f)`
- Bug saat uji: slider melawan jari (mirror `percent` di tengah drag) dan thumb kuning tidak bergeser (nilai tidak ditulis balik ke `SliderState`) — keduanya diperbaiki di `SettingsPanel.kt`
- Uji A35: panel dari Beranda & gear AR; log audio volume 0.0 / 0.55 / 0.99 mengikuti slider; X & Back menutup; restart mempertahankan nilai; dari AR "Marker terdeteksi" tetap (tanpa scan ulang)
- Contract: no
- Docs: `tasks.md` T002/T003/T004 dicentang + catatan (opsi 1); file tambahan `ui/theme/Tokens.kt`, `strings.xml`
- Verify: `assembleDebug`, `testDebugUnitTest` (56), `lintDebug` (2 info lama), `init.sh --check` OK
- Next: T005 pause AR saat panel dibuka dari AR
- Blocked: bukti screenshot 100%/40%/0%/AR menunggu T006

## 2026-11-27 18:47 — F-07 — T003 panel Pengaturan (S7)
- Done: `ui/components/SettingsPanel.kt` (panel 720dp/92%, plakat, satu baris Musik, slider emas 0–100, persen tabular, pill autosave, X 48dp di dalam panel, `SliderRow` publik + varian `enabled`, transisi masuk/keluar 180ms); `ui/theme/Tokens.kt` (token ukuran dari design-tokens.json); 5 string ke `strings.xml`
- Contract: no
- Docs: progress.md; `tasks.md` ditambah `catatan` di T003 (belum dicentang — opsi 1: centang setelah T004 + bukti T006)
- Verify: `assembleDebug`, `testDebugUnitTest` (56 test), `lintDebug` (2 info lama) hijau; `init.sh --check` OK
- Next: T004 wiring Beranda + gear AR + state global + pemasangan motion
- Blocked: motion 180ms baru tersedia, belum terpasang; bukti visual di T006

## 2026-11-27 18:25 — F-07 — T002 volume di pemutar audio
- Done: `NotePlayer.setVolume(0f..1f)` + `SoundPoolNotePlayer` menyimpan volume dengan clamp dan memakainya di `play()` untuk kanal kiri & kanan; konstanta `VOLUME` dihapus
- Contract: ya — `NotePlayer` bertambah `setVolume`; sudah tercantum di `plan.md` (dokumen tidak diubah)
- Docs: progress.md; `tasks.md` ditambah `catatan` di T002 (belum dicentang: bukti 0% senyap / 100% penuh butuh pemanggil T004 dan uji device T006)
- Verify: `assembleDebug`, `testDebugUnitTest` (56 test), `lintDebug` (2 info lama) hijau
- Next: T003 panel (motion baru terbukti di T004), lalu T004 wiring

## 2026-11-27 17:35 — F-07 — T001 nilai & penyimpanan volume
- Done: `MusicVolume` (clamp 0–100, default 100, `fraction`, `isMuted`) + `AudioSettingsStore` (key `music_volume`, data rusak → 100, `saveVolume()` → Boolean untuk FR-012) + `MusicVolumeTest` 6 test
- Contract: no (belum dipakai `audio/` atau `ui/`)
- Docs: docs/specs/F-07-volume/tasks.md (T001)
- Next: T002 volume di `NotePlayer`/`SoundPoolNotePlayer`, T003 `SettingsPanel`
- Blocked: none

## 2026-11-25 13:40 — F-07 — plan + tasks
- Done: `plan.md` (MusicVolume, AudioSettingsStore, NotePlayer volume, SettingsPanel, global overlay, pause AR) dan `tasks.md` T001–T007
- Spec: status `approved`; design S7; satu slider Musik; auto-save; X dalam panel
- Next: T001 nilai + penyimpanan
- Blocked: belum ada eksekusi kode sesuai permintaan

## 2026-11-25 13:30 — F-07 — spec volume
- Done: `docs/specs/F-07-volume/spec.md` — problem, 3 user story, FR, edge case, SC, non-goals
- Design: `S7-pengaturan.png`, `SCREENS.md`, `DESIGN.md`, `COMPONENTS.md`; satu baris Musik, X di dalam panel
- Keputusan: volume = semua bunyi alat; default 100%; auto-save; AR pause saat panel dari S4
- Next: review spec, lalu `plan.md` + `tasks.md`
- Blocked: butuh approval sebelum implementasi

## 2026-11-25 13:10 — F-06 — converge
- Done: `CollectionProgress` + `InstrumentStore.playedInstrumentIds/markPlayed`, `CollectionScreen` S6, navigasi Home↔S6, tandai di `playNote`
- Design: latar Beranda, panel 720dp, plakat, grid 3×2, badge hijau/terang, tanpa aksi kartu
- Verify: 50 unit test, lint 0, assembleDebug OK, init.sh --check OK, verify-docs OK; Tab S9 kosong/sebagian/semua + persistence read
- Device: jalur tulis terkonfirmasi (main Slenthem → prefs played_instruments=slenthem → badge hijau)
- UI: tombol tutup X dipindah ke dalam panel, pojok kanan atas
- Docs: `converge.md`, `tasks.md` T001–T006, `feature_list.json` F-06 `passes: true`
- Next: F-07 (pengaturan volume)
- Blocked: none

## 2026-11-25 12:45 — F-05 — converge
- Done: `CultureCard`/`CultureCardMap` 6 alat, `InfoPanel` S5, tombol Info aktif, BackHandler
- Design: plakat Info, judul Caveat (font ditambahkan), body rata kanan + scroll, badge, tanpa chip laras
- Verify: 45 unit test, lint 0, assembleDebug OK, init.sh --check OK, verify-docs OK; Tab S9 Bonang/Gong/Kendang
- Docs: `converge.md`, `tasks.md` T001–T005, `feature_list.json` F-05 `passes: true`
- Next: F-06 (progres koleksi alat)
- Blocked: none

## 2026-11-25 12:25 — F-05 — plan + tasks
- Done: `plan.md` (arsitektur `CultureCard`/`CultureCardMap`, panel `InfoPanel`, wiring `ArScreen`) dan `tasks.md` T001–T005
- Spec: status `approved`; design acuan S5, tanpa chip Pelog/Slendro
- Next: T001 model data + naskah 6 alat + unit test
- Blocked: none

## 2026-11-25 12:10 — F-05 — spec kartu budaya
- Done: `docs/specs/F-05-culture-card/spec.md` — problem, 3 user story, FR, edge case, content brief 6 alat, success criteria
- Sumber daring: UNESCO Gamelan 01607, Wikipedia Saron/Bonang/Slenthem/Gendèr/Gong ageng/Kempul/Kendang
- Design: mengikuti `S5-kartu-budaya.png`, `SCREENS.md`, `DESIGN.md`, `COMPONENTS.md`; chip Pelog/Slendro dikecualikan
- Next: review spec, lalu `plan.md` + `tasks.md`
- Blocked: butuh approval owner sebelum implementasi

## 2026-11-25 11:50 — F-04 — converge
- Done: user-confirmed tap Slenthem, Gong 9 nada, Gender 1h–7h, Bonang 1h–6h di atas
- Verify: 41 unit test, lint 0, assembleDebug OK, verify-docs OK; screenshot F04-*
- Docs: `converge.md`, `tasks.md` T008/T009, `feature_list.json` F-04 `passes: true`
- Known: Gender nada 4 & Kempul 4 memakai sample nada 3; BUG-001 A25 deferred
- Next: F-05 (Info alat) sesuai prioritas
- Blocked: none

## 2026-11-25 11:40 — F-04 — Bonang 1h–6h di atas
- Done: tukar urutan baris kontrol Bonang jadi 1h–6h atas, 1–6 bawah
- Tap 3D tetap: +Z (baris depan) = nada bawah, -Z (belakang) = nada atas
- Verify: test label baris + tap mapping; build/lint (menyusul device)
- Next: pasang ke Tab S9, cek visual 2 baris Bonang
- Blocked: none

## 2026-11-25 11:30 — F-04 — koreksi bar Gender 1h–7h
- Bug: pusat Gender memakai `-0.535 … 0.688`; bilah 1 terlewat dan `0.688` ornamen ujung, jadi 1h–7h bergeser dan 7h di luar logam
- Fix: 14 pusat `-0.629 … 0.594`; tambah test regresi 1h = bilah 8 dan 7h = bilah 14
- Verify: unit test + build/lint (menyusul device)
- Next: pasang ke Tab S9 dan minta user cek 1h–7h
- Blocked: none

## 2026-11-25 11:20 — F-04 — koreksi tap Slenthem/Gong/Gender
- Done: pusat bilah/gong diukur dari GLB (ray-cast 0,002 m); tap pakai pusat terdekat, bukan lebar rata
- Slenthem: 7 pusat `-0.322 … 0.310`; tap bilah 5 tidak lagi jatuh ke 4
- Gong: 9 nada (Gong, K1–K7, Suwukan); K4 memakai sample K3 karena `GKPL4` tidak ada
- Gender: satu deret 14 bilah; kontrol 1×14 menyesuaikan lebar layar, bukan 2×7
- Verify: 40 unit test, lint 0, build OK; log gong 9 sample + semua pad; screenshot F04-Gong/Gender/Slenthem
- Next: minta user cek tap 3D ketiga alat, lalu T008/T009 converge
- Blocked: sebagian bilah/gong di luar layar karena jarak kamera; perlu cek user

## 2026-11-25 11:40 — F-04 — implementasi inti
- Done: `Note` String id, `InstrumentAudio` Rows/Pads, `InstrumentAudioMap`, `InstrumentControls`, `InstrumentTapMap`, player per alat, 45 OGG baru
- Alat: Slenthem 7, Bonang 12 (2×6), Gender 14 (bar 4 sample 3/3h), Gong 7 pad, Kendang 7 pad
- Verify: 35 unit test, lint 0, build OK; log sample loaded 7/12/14/7/7; screenshot F04-*
- Next: T008 uji tap 3D + marker semua alat, lalu converge
- Blocked: tap 3D 2 baris perlu validasi device

## 2026-11-25 11:20 — F-04 — grill selesai
- Keputusan: urutan Slenthem→Bonang→Gender→Gong→Kendang; Bonang 6+6; Gender 14 bilah (nada 4 pakai sample 3/3h); Kendang 7 pad; tap 3D + kontrol
- Catatan: CDM GENDER tidak punya GBPL4; sudah diverifikasi dari file dan PDF; Gender Barung Pelog memakai subset pathet
- Docs: `docs/specs/F-04-instrument-audio/spec.md`, `plan.md`, `tasks.md`
- Next: implement T001
- Blocked: none

## 2026-11-25 11:05 — F-03 — skala Kendang/Slenthem 0,3
- Done: Kendang + Slenthem modelScale 0,3 m; alat lain 0,5 m
- Verify: build/test/lint OK
- Next: cek visual di device
- Blocked: none

## 2026-11-25 11:00 — F-03 — skala Kendang/Slenthem 0,2
- Done: Kendang + Slenthem modelScale 0,2 m; alat lain 0,5 m
- Verify: build/test/lint OK
- Next: cek visual di device
- Blocked: none

## 2026-11-25 10:45 — F-03 — skala Kendang/Slenthem 0,25
- Done: Kendang + Slenthem modelScale 0,25 m; alat lain 0,5 m
- Verify: build/test/lint OK
- Next: cek visual di device
- Blocked: none

## 2026-11-25 10:35 — F-03 — skala Slenthem
- Done: `slenthem` modelScale 0,3 m; Kendang 0,3 m; alat lain 0,5 m
- Verify: build/test/lint OK; 24 unit test
- Next: cek visual Slenthem di device
- Blocked: none

## 2026-11-25 10:25 — F-03 — skala Kendang
- Done: `Instrument.modelScale`; default 0,5 m; Kendang 0,3 m; `ArScreen` memakai skala per alat
- Docs: F-03 plan/converge, ARCHITECTURE, assets README, BUG-001
- Verify: 24 unit test, lint 0, build OK
- Next: uji visual Kendang di device
- Blocked: none

## 2026-11-25 10:10 — F-03 — selesai
- Done: katalog 6 alat, pilih model tanpa rescan, last instrument, first-run, non-Saron message, compact catalog HP
- Keputusan: skala model seragam **0,5 m** tablet+HP; kamera AR 1080p; grace marker 500 ms
- Bug: BUG-001 A25 flicker dicatat `docs/bugs/BUG-001-a25-ar-flicker.md` (fix nanti; Tab S9 stabil)
- Verify: build OK, 23 unit test, lint 0, init --check, verify-docs; F-03 `passes: true`
- Next: F-04 audio semua alat selain Saron
- Blocked: BUG-001 (device-specific, deferred)

## Handoff — F-03 → F-04
- Selesai: F-03 `passes: true`; Catalog 6 alat, InstrumentStore, CatalogOverlay
- Kontrak: `Catalog.instruments`, `Instrument.audioAvailable`, `InstrumentStore`
- Belum: audio Bonang/Gender/Slenthem/Gong/Kendang (F-04)
- Baca: `docs/specs/F-04-instrument-audio/spec.md`, `plan.md`, `tasks.md`
- Jebakan: Gender `GBPL4` tidak ada; Kendang subset pukulan; skala model 0,5 m
- Fokus sesi berikutnya: F-04

## 2026-11-25 09:35 — F-03 — review B + flicker
- Done: compact catalog untuk HP, first-run via `LaunchedEffect(arStarted)`, grace marker 500 ms, `CatalogTest`
- Verify: 23 unit test, lint 0, build OK; katalog 6 alat di HP landscape; Tab S9 stabil
- Temuan: A25 (SM-A256E) flicker pada model; Tab S9 tidak. Perlu diagnosis jarak/device
- Next: R3 device test Tab S9 + keputusan flicker A25
- Blocked: A25 flicker (device-specific)

## 2026-11-24 14:53 — F-03 — B selesai (3 alat + persistence)
- Done: ikon `ikon_gender_barung`/`ikon_gong_kempul`/`ikon_kendang`; `Catalog` 6 alat; `InstrumentStore`; `ArScreen` restore alat terakhir + simpan pilihan + katalog first-run sekali; warning UseKtx dibersihkan
- Uji device SM-A356E: 6 kartu, tiap alat dipilih tanpa scan ulang marker, non-Saron pesan audio + note bar hilang, kembali ke Saron audio hidup, marker hilang/muncul, Back, alat terakhir pulih, first-run sekali setelah reset data (user-confirmed)
- Contract: no
- Docs: docs/specs/F-03-catalog/tasks.md (B1–B6)
- Next: R1–R4 review, build/lint, uji device, converge F-03
- Blocked: none

## 2026-11-24 10:32 — setup — environment Windows
- Done: install Temurin JDK 21.0.13.1 (winget); set `JAVA_HOME`, `ANDROID_HOME`, `ANDROID_SDK_ROOT` + Path user; `assembleDebug` OK, `testDebugUnitTest` OK, `lintDebug` OK (1 info versi SceneView), `init.sh --check` OK
- Contract: no
- Docs: docs/onboarding/05-setup-windows.md (dibaca, tidak diubah)
- Next: hubungkan HP ARCore via USB (04-hubungkan-hp.md) lalu `installDebug`
- Blocked: belum ada HP terhubung (`adb devices` kosong)

## 2026-11-23 01:35 — F-03 — A selesai + review
- Done: A1–A7 (Saron/Bonang/Slenthem, CatalogOverlay, ArController instrument, wiring)
- Review agent: fix `catalogVisible` default, stop audio saat pilih, import `android.R`, `Catalog.instruments`, error model generik; hapus daemon JVM generated
- Verify: `assembleDebug`, `testDebugUnitTest`, `lintDebug` hijau; katalog 3 kartu + pilih Bonang (judul berubah) di Tab S9
- Next: B1–B6 (3 alat, ikon, InstrumentStore, first-run)
- Blocked: none

## Handoff — A → B, F-03
- Selesai: fondasi `Instrument`, `Catalog` 3 alat, `CatalogOverlay`, `ArController(instrument)`, wiring katalog
- Kontrak: `Catalog.instruments`, `Catalog.byId`, `Catalog.saron`; `Instrument.audioAvailable`
- Belum: 3 alat (Gender/Gong/Kendang), ikon, `InstrumentStore`, first-run, last-instrument
- File: `data/Instrument.kt`, `data/Catalog.kt`, `ui/ar/CatalogOverlay.kt`, `ui/ar/ArScreen.kt`, `ar/ArController.kt`
- Catatan: `catalogVisible` masih state sementara; B mengganti dengan store + first-run
- Baca: `docs/specs/F-03-catalog/team-guide.md`, `tasks.md`

## 2026-11-22 18:40 — docs — onboarding tim
- Done: folder `docs/onboarding/`; struktur Kotlin, Android Studio, VS Code/CLI, koneksi HP, setup Windows, troubleshooting, Git workflow
- Docs: `docs/onboarding/README.md` + 7 panduan; root `README.md` dan `AGENTS.md` diperbarui
- Next: A mulai F-03 A1 (ikon) sesuai `docs/specs/F-03-catalog/team-guide.md`
- Blocked: none

## 2026-11-22 18:20 — F-03 — disederhanakan + pembagian tim
- Done: F-03 tanpa JSON/parser; `Catalog.kt` statis + ikon PNG; panduan A/B di `team-guide.md`
- Pembagian: A = overlay + Saron/Bonang/Slenthem; B = Gender/Gong/Kendang + InstrumentStore + first-run
- Docs: `docs/specs/F-03-catalog/spec.md`, `plan.md`, `tasks.md`, `team-guide.md`, `SCREENS.md`, `COMPONENTS.md`, `ARCHITECTURE.md`
- Next: A mulai A1 (ikon) lalu A2–A7; handoff ke B
- Blocked: none

## 2026-11-22 18:00 — F-03/F-04 — spec
- Done: F-03 katalog (model swap, last instrument, first-run, audio Saron saja); F-04 audio semua alat selain Saron (menggantikan scale/oktaf)
- Contract: `catalog.json` v1, `Instrument`, `InstrumentStore`, `InstrumentAudio`, `InstrumentControls`
- Docs: `docs/specs/F-03-catalog/`, `docs/specs/F-04-instrument-audio/`, `SCREENS.md`, `COMPONENTS.md`, `ARCHITECTURE.md`, `PRODUCT.md`, `ROADMAP.md`, `feature_list.json`
- Catatan: Slenthem ada di CDM sebagai `GENDER/GSPL*`; Kendang memakai 7 pukulan subset
- Next: implement F-03 T001 (`catalog.json` + repository)
- Blocked: none

## 2026-11-22 17:20 — F-02 — selesai
- Done: T001a–T009; 7 sampel audio, NoteMap, NotePlayer, tap mapping pusat bilah, note bar, feedback, lifecycle
- Contract: `NotePlayer` + `NoteIndex`; mapping bug bilah 1→2 / 7→6 diperbaiki
- Docs: `docs/specs/F-02-play-note/converge.md`, `tasks.md`, `feature_list.json`, `ROADMAP.md`, `CREDITS.md`, `assets/audio/`, `verification/T006–T008*`
- Verify: 18 unit test, lint 0, `init.sh --check`, `verify-docs.sh`; device Tab S9
- Next: F-03 katalog + pilih alat
- Blocked: none

## Handoff — 17:20, F-02 → F-03
- Selesai: F-02 `passes: true`; audio Saron 7 nada, tap + note bar jalan
- Kontrak: `NotePlayer`, `NoteIndex`, `SaronNoteMap`; pindahkan note map ke `catalog.json` di F-03
- Belum: katalog 6 alat, pilih/ganti model
- Boleh mulai: grill + spec F-03 (folder belum ada)
- Jebakan: lisensi audio Artistic 2.0; tabuh sudah dihapus; mapping pakai pusat bilah, bukan lebar model
- Baca: `docs/specs/F-02-play-note/converge.md`, `app/src/main/assets/audio/NOTICE.md`
- Fokus sesi berikutnya: F-03

## 2026-11-22 16:45 — F-02 — T001a selesai
- Done: tabuh (`Object_109` + `Object_112`) dihapus; `saron.glb` 463 KB, 5.058 tris; preview diperbarui
- Contract: model F-02 tanpa tabuh; bbox X/Y tetap, tinggi 0,3205 m
- Docs: `docs/specs/F-02-play-note/tasks.md`, `docs/design/assets/README.md`, `verification/T001a-saron-tanpa-tabuh.png`
- Verify: Blender render 7 bilah bersih; gltf-transform inspect OK; app load tanpa ModelError
- Next: T001 sampel audio
- Blocked: none

## 2026-11-22 16:40 — F-02 — tabuh dihapus
- Done: setuju hapus tabuh; tambah FR-013/SC-008 dan task T001a
- Contract: model Saron F-02 tanpa `Object_109` + `Object_112`
- Docs: `docs/specs/F-02-play-note/spec.md`, `plan.md`, `tasks.md`
- Next: T001a ekspor ulang model tanpa tabuh
- Blocked: none

## 2026-11-22 16:25 — F-02 — spec/plan/tasks
- Done: grill F-02; Saron-only, Pelog 7 (SBPL1–7), tap model→nada terdekat, note bar 1–7, overlap, highlight+label
- Contract: `NotePlayer`, `NoteMap`, `onModelTap(normalizedX)`
- Docs: `docs/specs/F-02-play-note/{spec,plan,tasks}.md`, `docs/decisions/0003-gamelan-audio-samples.md`, `docs/PRODUCT.md`
- Next: T001 sampel audio + lisensi
- Blocked: none


## 2026-11-22 11:58 — F-01 — selesai
- Done: S3 Petunjuk, S4 AR, marker A4 21 cm, Saron menempel, hilang/muncul 4×, izin kamera, gate ARCore, share marker, konfirmasi keluar
- Contract: ya — deteksi wajib `FULL_TRACKING`; gate `ArCoreApk.awaitAvailability`; update `plan.md`
- Docs: `docs/specs/F-01-ar-placement/converge.md`, `tasks.md`, `plan.md`, `feature_list.json`, `ROADMAP.md`, `docs/design/UI/exports/verification/`
- Verify: 7 unit test, lint 0 issue, `init.sh --check`, `verify-docs.sh`
- Next: F-02 ketuk alat → nada
- Blocked: none

## Handoff — 11:58, F-01 → F-02
- Selesai: F-01 `passes: true`, semua task `[x]`
- Kontrak: `ArController` membungkus SceneView/ARCore; UI hanya lihat `ArUiState`
- Belum: audio, tap bilah, note bar
- Boleh mulai: baca `docs/specs/F-02-play-note/spec.md`
- Jebakan: `LAST_KNOWN_POSE` bukan marker terlihat; marker 21 cm; model 0,5 m
- Baca: `docs/specs/F-01-ar-placement/converge.md`
- Fokus sesi berikutnya: F-02


## 2026-11-22 10:35 — F-01 — T001 S1 Beranda
- Done: S1 mengikuti `S1-beranda.png`; font Alfa Slab One/Nunito; background export Pen; Mulai → AR placeholder; Alat Musik/Pengaturan nonaktif
- Contract: no
- Docs: docs/specs/F-01-ar-placement/tasks.md, docs/design/UI/exports/verification/
- Next: T002 S3 Petunjuk
- Blocked: none

## 2026-11-22 10:25 — design — export Pen ke repo
- Done: S1–S7 + state board + aset bersih diexport ke `docs/design/UI/exports/`
- Contract: no
- Docs: docs/design/UI/exports/README.md, SCREENS.md, F-01 plan/tasks
- Next: implement T001 mengikuti S1-beranda.png
- Blocked: marker artwork final (placeholder)

## 2026-11-22 10:05 — F-01 — grill selesai, spec/plan/tasks
- Done: Saron default, marker A4 21 cm, model hide saat marker hilang, note bar/scale ditunda, Unduh Marker share PNG
- Contract: `ArUiState`, `ArController`, `PetunjukStore`
- Docs: docs/specs/F-01-ar-placement/spec.md, plan.md, tasks.md
- Next: review spec → implement T001
- Blocked: marker artwork final (placeholder dipakai)

## 2026-11-22 09:35 — docs — rename F-01
- Done: F-01 jadi "Tempatkan satu alat musik di marker"; referensi SCREENS/ROADMAP disesuaikan
- Contract: no (spec F-01 belum dibuat)
- Docs: feature_list.json, docs/design/SCREENS.md, ROADMAP.md
- Next: F-01 grill + spec
- Blocked: ARCore package di tablet belum dicek

## 2026-11-22 09:25 — design — Alat Musik tanpa navigasi ke AR
- Done: S6 Alat Musik hanya daftar + status; tidak ada tombol ke AR; F-03 hanya S2
- Contract: no (belum ada kode AR)
- Docs: docs/design/SCREENS.md
- Next: F-01 grill + spec
- Blocked: ARCore package di tablet belum dicek

## 2026-11-22 09:20 — design — Koleksi Alat Musik + status
- Done: S6 jadi "Koleksi Alat Musik", daftar 6 alat + badge sudah/belum dimainkan
- Contract: no (belum ada kode AR)
- Docs: docs/design/SCREENS.md
- Next: F-01 grill + spec
- Blocked: ARCore package di tablet belum dicek

## 2026-11-22 09:10 — design — revisi alur: overlay + Alat Musik
- Done: S2/S3 jadi overlay S4; S6 jadi Alat Musik (daftar + status sudah/belum dimainkan)
- Contract: no (belum ada kode AR)
- Docs: docs/design/SCREENS.md, docs/design/COMPONENTS.md
- Next: F-01 grill + spec
- Blocked: ARCore package di tablet belum dicek

## 2026-11-21 16:30 — F-00 — setup + scaffold selesai
- Done: Gradle 9.9.2/AGP 9.5.2, 3D viewer, build/test/init hijau, install di Galaxy Tab S9
- Contract: `ModelScale.factorFor`; asset `models/*.glb`
- Docs: spec/plan/tasks/converge F-00, ADR 0002, README, AGENTS, ROADMAP
- Next: F-01 grill + spec (marker + penempatan)
- Blocked: ARCore package di tablet belum dicek

## 2026-11-21 16:02 — docs — fase setup environment + scaffold
- Done: ROADMAP: Fase 0 setup environment, Fase 1 scaffold project; fase lain digeser
- Contract: no (belum ada kode)
- Docs: ROADMAP.md, README.md
- Next: isi checklist Fase 0
- Blocked: none

## 2026-11-21 15:55 — assets — keputusan skala MVP
- Done: model tetap skala sekarang; tampilan pakai `scaleToUnits = 0.5f` (marker A4)
- Contract: no (belum ada kode)
- Docs: docs/design/assets/README.md
- Next: scaffold app + salin model ke `app/src/main/assets/models/`
- Blocked: none

## 2026-11-21 15:48 — assets — masukkan model 3D + preview
- Done: 6 GLB final + 7 preview masuk `docs/design/assets/`; tambah `CREDITS.md`
- Contract: no (belum ada kode)
- Docs: README, AGENTS, ARCHITECTURE, docs/design/assets/README.md, CREDITS.md
- Next: scaffold app, lalu salin model ke `app/src/main/assets/models/`
- Blocked: none

## 2026-11-21 14:32 — docs — tambah F-07 Pengaturan volume musik
- Done: F-07 masuk feature_list; S7 aktif di SCREENS; SettingsPanel + SliderRow masuk COMPONENTS
- Contract: no (belum ada kode)
- Docs: feature_list.json, docs/design/SCREENS.md, docs/design/COMPONENTS.md, docs/design/DESIGN.md, ROADMAP.md
- Next: tulis spec F-01 (marker + swap model)
- Blocked: none

## 2026-11-21 14:26 — docs — selaraskan file lain dengan DESIGN.md
- Done: hapus font mono dari token, rename CulturePanel → InfoPanel, referensi desain di AGENTS/ARCHITECTURE/README/ROADMAP
- Contract: no (belum ada kode)
- Docs: AGENTS.md, README.md, ROADMAP.md, docs/ARCHITECTURE.md, docs/design/*
- Next: tulis spec F-01
- Blocked: F-07 belum ada di feature_list.json

## 2026-11-21 14:20 — docs — satu marker untuk semua alat
- Done: tegaskan marker tunggal; alat dipilih/diganti dari katalog, model swap tanpa scan ulang
- Contract: no (belum ada kode)
- Docs: AGENTS, README, ROADMAP, PRODUCT, ARCHITECTURE, GLOSSARY, ADR 0001, docs/design/SCREENS
- Next: tulis spec F-01 (satu marker + swap model)
- Blocked: none

## 2026-11-21 14:12 — docs — keputusan desain: alat, marker, pengaturan, font
- Done: alat ikut GLOSSARY; AR marker (bukan plane); pengaturan hanya musik; 3 font dikunci
- Contract: no (belum ada kode)
- Docs: AGENTS, README, ROADMAP, PRODUCT, ARCHITECTURE, GLOSSARY, ADR 0001, docs/design/*
- Next: tambah F-07 (manusia) + tulis spec F-01 untuk marker
- Blocked: F-07 belum ada di feature_list.json

## 2026-11-21 14:05 — design — dokumentasi desain dari referensi UI
- Done: isi DESIGN, design-tokens, SCREENS, COMPONENTS; petakan S1–S6 ke F-01…F-06; panel Info sisi kanan
- Contract: no (belum ada kode)
- Docs: docs/design/*
- Next: konfirmasi font/palet + keputusan marker vs plane di spec F-01
- Blocked: none

## 2026-11-21 13:52 — docs — sinkron struktur kit terbaru
- Done: salin `docs/design/` (DESIGN, SCREENS, COMPONENTS, design-tokens.json) + update referensi
- Contract: no (belum ada kode)
- Docs: AGENTS.md, README.md, ROADMAP.md, docs/design/*
- Next: isi docs/design saat masuk Fase 2
- Blocked: none

## 2026-11-21 12:20 — docs — Gong & Kempul satu instrument
- Done: gabung Gong dan Kempul jadi satu entri karena satu object/rak model 3D
- Contract: no (belum ada kode)
- Docs: docs/GLOSSARY.md
- Next: jawab grill F-01 (nada, sumber model, interaksi, HP uji)
- Blocked: none

## 2026-11-21 12:15 — docs — alat pertama F-01
- Done: tetapkan Saron sebagai instrument pertama F-01/F-02
- Contract: no (belum ada kode)
- Docs: docs/PRODUCT.md (Q1 closed)
- Next: grill F-01 (nada, interaksi, sumber model) → spec
- Blocked: none

## 2026-11-21 12:05 — docs — revisi daftar alat ke gamelan
- Done: ganti daftar alat MVP: Gong, Kempul, Bonang, Saron, Gender Barung (14 bilah), Slenthem (7 bilah), Kendang
- Contract: no (belum ada kode)
- Docs: docs/GLOSSARY.md, docs/PRODUCT.md, ROADMAP.md
- Next: tentukan alat pertama untuk F-01, lalu grill
- Blocked: Q1 masih open

## 2026-11-21 11:30 — setup — bootstrap repo GemaAR
- Done: copy Agent Project Kit, isi AGENTS/README/PRODUCT/ARCHITECTURE/GLOSSARY, feature_list 6 fitur, ADR stack
- Contract: no (belum ada kode)
- Docs: AGENTS.md, README.md, ROADMAP.md, docs/*, docs/decisions/0001-native-ar-android.md
- Next: grill F-01, lalu scaffold Gradle + ARSceneView
- Blocked: none

---

<!-- Tambahkan entri baru di ATAS bagian Log, tepat setelah heading "## Log". -->
