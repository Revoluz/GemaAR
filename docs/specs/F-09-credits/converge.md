# Converge: F-09 — Kredit & Lisensi

**Status:** PASS
**Tanggal:** 2026-11-30
**Device target:** Samsung Galaxy A25 5G (SM-A256E)
**Catatan:** Tab S9 tidak tersedia saat uji; BUG-001 A25 tetap diketahui.

## Acceptance (spec)

| Ref | Skenario | Hasil | Bukti |
|---|---|---|---|
| US1.1 | Tombol Kredit & Lisensi di Pengaturan | PASS | `F09-Pengaturan.png` |
| US1.2 | Menekan tombol membuka overlay | PASS | `F09-Kredit.png` |
| US1.3 | Tutup kredit → Pengaturan | PASS | device test |
| US1.4 | Back menutup kredit dulu | PASS | device test; Pengaturan tetap |
| US2.1 | Kelompok Model 3D dan Audio | PASS | `F09-Kredit.png` |
| US2.2 | Nama, pembuat, lisensi per entri | PASS | `F09-Kredit.png` |
| US2.3 | Sumber/tautan teks | PASS | `F09-Kredit.png` |
| US2.4 | Body scroll + scrollbar | PASS | `F09-Kredit-scroll.png` |
| US2.5 | Angklung & Talempong tercantum | PASS | `F09-Kredit.png` (atas), scroll |
| US2.6 | Lisensi kosong → “Lisensi belum dicatat” | PASS (code path) | `CreditsPanel` fallback |
| US3.1 | Tersedia tanpa internet | PASS (code path) | data statis |
| US3.2 | Konsisten dengan CREDITS/NOTICE | PASS | review |
| US3.3 | Satu sumber data | PASS | `CreditCatalog` |
| US3.4 | Buka-tutup berulang tanpa crash | PASS | device test |

## Functional requirements

| FR | Hasil | Catatan |
|---|---|---|
| FR-001 pintu masuk di Pengaturan | PASS | tombol sekunder |
| FR-002 overlay + plakat | PASS | screenshot |
| FR-003 kelompok Model/Audio | PASS | screenshot |
| FR-004 nama/pembuat/lisensi | PASS | screenshot |
| FR-005 semua model & audio | PASS | `CreditCatalogTest` |
| FR-006 sumber luar | PASS | `CreditCatalogTest` |
| FR-007 fallback lisensi | PASS (code path) | `ifBlank` |
| FR-008 scroll + tutup tetap | PASS | screenshot |
| FR-009 tutup/Back berlapis | PASS | device test |
| FR-010 tanpa internet | PASS (code path) | data statis |
| FR-011 tidak mengubah aset | PASS | read-only |
| FR-012 tautan teks | PASS | screenshot |
| FR-013 gaya S7/S5 | PASS | screenshot |
| FR-014 aset baru masuk daftar | PASS | Angklung/Talempong ada |
| FR-015 scrollbar terlihat | PASS | `F09-Kredit-scroll.png`, `F09-Koleksi-scrollbar.png` |

## Success criteria

| SC | Hasil | Bukti |
|---|---|---|
| SC-001 buka dari Pengaturan 5/5 | PASS | device test |
| SC-002 semua model/audio punya entri | PASS | unit test |
| SC-003 field lengkap | PASS | unit test + screenshot |
| SC-004 scrollbar + tombol tutup | PASS | screenshot |
| SC-005 <1 detik & offline | PASS | data statis |
| SC-006 tutup/Back ke Pengaturan | PASS | device test |
| SC-007 10× tanpa crash | PASS | device test berulang |
| SC-008 konsisten S7/S5 | PASS | screenshot |
| SC-009 scrollbar di area scroll | PASS | Kredit + Koleksi |

## Kesesuaian desain

| Elemen | Implementasi | Hasil |
|---|---|---|
| Panel modal + plakat | `CreditsPanel` | PASS |
| Dua kelompok | Model 3D, Audio | PASS |
| Entri nama/pembuat/lisensi/sumber | `CreditRow` | PASS |
| Tombol X dalam panel | 48dp | PASS |
| Motion 180ms | `SettingsEnterTransition` | PASS |
| Scrollbar | 4dp, track redup, thumb emas | PASS |
| Catatan aset AI | teks di bawah daftar | PASS |

## Verifikasi

```bash
export JAVA_HOME=/usr/lib/jvm/temurin-25-jdk-amd64
./gradlew assembleDebug          # OK
./gradlew testDebugUnitTest      # OK, 66 test
./gradlew lintDebug              # OK, 0 error (3 info versi dependency)
bash init.sh --check             # OK
bash scripts/verify-docs.sh      # OK
```

Bukti: `F09-Pengaturan.png`, `F09-Kredit.png`, `F09-Kredit-scroll.png`,
`F09-Koleksi-scrollbar.png`.

## Catatan

- Kredit hanya memuat **Model 3D** dan **Audio** sesuai keputusan produk.
  Font, ilustrasi AI, dan pustaka perangkat lunak tidak ditampilkan; lisensinya
  tetap di `CREDITS.md`/`NOTICE.md`.
- Ikon dan ilustrasi AI dicatat sebagai aset tim, bukan entri lisensi.
- Tautan ditampilkan sebagai teks; membuka peramban bukan bagian MVP.
- Scrollbar juga dipasang di Koleksi dan Info karena keduanya dapat digulir.
- Tab S9 belum diuji untuk F-09.

## Deviasi dari plan

1. **Scrollbar kustom** ditambahkan (Compose Android tidak menyediakan
   `VerticalScrollbar` bawaan). Dipasang di Kredit, Koleksi, dan Info.
2. **Tombol kredit** diletakkan di panel Pengaturan, bukan Beranda.
3. **Font/software/AI** tidak masuk overlay sesuai keputusan pengguna; repo
   tetap menyimpan lisensinya.

## Kesimpulan

F-09 memenuhi acceptance pada Galaxy A25: overlay kredit dapat dibuka dari
Pengaturan, berisi model 3D dan audio dengan pembuat/lisensi/sumber, scrollbar
terlihat, dan navigasi berlapis bekerja. `passes: true` didukung 66 unit test,
lint 0 error, dan bukti device.
