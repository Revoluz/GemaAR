# Tasks: F-09 — Kredit & Lisensi

**Input:** `spec.md`, `plan.md`

## Keputusan

- Panel kredit hanya berisi **Model 3D** dan **Audio**.
- Pintu masuk: tombol **Kredit & Lisensi** di panel Pengaturan.
- Font, ilustrasi AI, dan pustaka perangkat lunak tidak tampil di panel;
  lisensinya tetap di `CREDITS.md`/`NOTICE.md`.
- Model: CC BY 4.0 (Angklung — Muhamad Ardyan Yulianto, Talempong — Ahmad
  Fadhil Fanani); audio Angklung PD Mark 1.0.

## Phase 1: Data

- [x] **T001** `CreditEntry` + `CreditCatalog` + test
      blocked by: none
      files: `data/CreditEntry.kt`, `data/CreditCatalog.kt`,
             `app/src/test/java/com/gemaar/data/CreditCatalogTest.kt`
      verify: dua kategori; entri wajib ada; field tidak kosong; tidak ada
              duplikat; lisensi/nama sesuai spec; unit test lulus

## Phase 2: UI & navigasi

- [x] **T002** `CreditsPanel` sesuai gaya S7/S5
      blocked by: T001
      files: `ui/components/CreditsPanel.kt`
      verify: panel modal maks 720dp; plakat; dua kelompok; body scroll +
              scrollbar terlihat; X di dalam panel ≥48dp; entri
              nama/pembuat/lisensi/sumber; fallback “Lisensi belum dicatat”;
              motion 180ms

- [x] **T003** Pintu masuk dari Pengaturan + state berlapis
      blocked by: T002
      files: `ui/components/SettingsPanel.kt`, `MainActivity.kt`
      verify: tombol Kredit & Lisensi di Pengaturan; panel kredit di atas
              Pengaturan; X/Back menutup kredit dulu; tutup Pengaturan
              menutup keduanya; kembali ke layar asal; buka-tutup 10× tanpa
              crash

## Phase 3: Bukti & converge

- [x] **T004** Uji device + screenshot
      blocked by: T003
      verify: Tab S9 — buka dari Beranda dan AR (lewat Pengaturan); scroll; X;
              Back berlapis; mode pesawat; bandingkan dengan CREDITS/NOTICE;
              screenshot `F09-kredit.png`, `F09-scroll.png`

- [ ] **T005** Update docs + converge
      blocked by: T004
      files: `converge.md`, `tasks.md`, `feature_list.json`, `progress.md`,
             `CREDITS.md`, `app/src/main/assets/audio/NOTICE.md`,
             `docs/design/UI/exports/README.md`
      verify: 66 unit test; lint 0 error; `init.sh --check`; `verify-docs`;
              F-09 `passes: true`

## Rules

- Hanya Model 3D dan Audio di panel kredit.
- Jangan menampilkan font, ilustrasi AI, atau pustaka perangkat lunak sebagai
  entri lisensi.
- Jangan menghapus lisensi font/pustaka dari repo.
- Data kredit statis; tidak ada jaringan.
- Tautan boleh teks; membuka peramban tidak wajib.
- Setiap model/audio baru wajib menambah entri.
- Verifikasi gagal → perbaiki, jangan lanjut.
