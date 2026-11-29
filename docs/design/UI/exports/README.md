# Pen.dev Exports — GemaAR

Hasil export dari `docs/design/UI/ui.pen` (frame 1912×862, scale 1x).

> **Ini referensi visual.** Implementasi Android tetap Compose; jangan memakai
> screenshot layar sebagai background penuh. Gunakan aset bersih di `assets/`.

## Layar

| File | Frame Pen | Dipakai di |
|---|---|---|
| `S1-beranda.png` | S1 Beranda | F-01 (Mulai) |
| `S2-katalog.png` | S2 Katalog | F-03 |
| `S3-petunjuk.png` | S3 Petunjuk | F-01 |
| `S4-ar.png` | S4 AR | F-01/F-02/F-04 |
| `S5-kartu-budaya.png` | S5 Kartu Budaya | F-05 |
| `S6-alat-musik.png` | S6 Alat Musik | F-03/F-06 |
| `S7-pengaturan.png` | S7 Pengaturan | F-07 |
| `states-S1-S7.png` | Papan State S1–S7 | semua state |

## Aset bersih

| File | Isi |
|---|---|
| `assets/ilustrasi-latar.png` | background ilustrasi tanpa teks/tombol |
| `assets/alat-gong-kempul.png` | ilustrasi alat |
| `assets/alat-bonang.png` | ilustrasi alat |
| `assets/alat-saron.png` | ilustrasi alat |
| `assets/alat-gender-barung.png` | ilustrasi alat |
| `assets/alat-slenthem.png` | ilustrasi alat |
| `assets/alat-kendang.png` | ilustrasi alat |

## Marker cetak

| File | Isi |
|---|---|
| `marker-A4-21cm.pdf` | marker A4, lebar area 21 cm, siap cetak 100% |
| `marker-A4-21cm.png` | preview/alternatif tampil di layar |

## Verifikasi

| File | Isi |
|---|---|
| `verification/T001-S1-implemented.png` | S1 Beranda hasil implementasi di Tab S9 |
| `verification/T001-mulai-AR.png` | hasil tap Mulai → AR |
| `verification/T001a-saron-tanpa-tabuh.png` | model Saron F-02 tanpa tabuh |
| `verification/T002-petunjuk-overlay.png` | S3 Petunjuk tampil otomatis pertama kali |
| `verification/T002-petunjuk-dibuka-lagi.png` | “?” membuka Petunjuk dari AR |
| `verification/T003-unduh-marker-share.png` | share sheet PNG marker |
| `verification/T004-ar-scanning.png` | S4 AR, hint + status “Mencari marker” |
| `verification/T004-konfirmasi-keluar-ar.png` | konfirmasi keluar dari AR |
| `verification/T005-izin-kamera-ditolak.png` | error izin kamera + Buka Pengaturan |
| `verification/T005-buka-pengaturan.png` | tombol membuka Info aplikasi |
| `verification/T005-arcore-tidak-tersedia.png` | gate ARCore di emulator tanpa ARCore |
| `verification/T006-marker-terdeteksi.png` | Saron tampil di marker |
| `verification/T007-marker-hilang.png` | Saron hilang + hint + status “Marker hilang” |
| `verification/T007-log-siklus.txt` | log 4 siklus deteksi/hilang |
| `verification/T006-note-bar.png` | note bar 1–7 F-02 |
| `verification/T007-note-feedback.png` | tombol 4 menyala + label “Nada 4” |
| `verification/T008-saron-tanpa-tabuh-ar.png` | Saron tanpa tabuh di AR |
| `verification/T008-marker-hilang-notebar.png` | marker hilang → note bar hilang |
| `verification/T008-audio-play-log.txt` | log nada 1/4/7 dan tap beruntun |
| `verification/F03-A-catalog-3-alat.png` | katalog 3 alat bagian A |
| `verification/F03-A-pilih-bonang.png` | pilih Bonang → judul berubah |
| `verification/F03-B-catalog-phone-6-alat.png` | katalog 6 alat compact di HP |
| `verification/F03-B-pilih-alat-phone.png` | pilih alat non-Saron → pesan audio |
| `verification/F04-Slenthem.png` | Slenthem + note bar 1–7 |
| `verification/F04-Bonang.png` | Bonang + note bar 2×6 (atas 1h–6h, bawah 1–6) |
| `verification/F04-Gender.png` | Gender Barung + note bar 1×14 (1–7, 1h–7h) |
| `verification/F04-Gong.png` | Gong & Kempul + 9 pad (Gong, K1–K7, Suwukan) |
| `verification/F04-Kendang-pads.png` | Kendang + 7 pad pukulan |
| `verification/F05-Bonang.png` | Kartu Budaya Bonang (panel kanan) |
| `verification/F05-Gong.png` | Kartu Budaya Gong & Kempul |
| `verification/F05-Kendang.png` | Kartu Budaya Kendang; panel tetap terbuka saat marker hilang |
| `verification/F06-belum.png` | S6 Alat Musik — semua belum dimainkan |
| `verification/F06-sebagian.png` | S6 — Saron sudah dimainkan |
| `verification/F06-semua.png` | S6 — keenam alat sudah dimainkan |
| `verification/F08-Katalog-1.png` | Katalog 3×2 halaman 1 + tombol next |
| `verification/F08-Katalog-2.png` | Katalog halaman 2 — Angklung & Talempong |
| `verification/F08-Talempong.png` | Talempong berwarna + pesan audio (skala 0,5 & sebelum rotasi; bukti lama) |
| `verification/F08-Talempong-model.png` | Model Talempong setelah rotasi 90° (panjang X) |
| `verification/F08-Koleksi-1.png` | Koleksi 8 alat — baris atas |
| `verification/F08-Koleksi-2.png` | Koleksi — Angklung “dimainkan”, Talempong “dilihat” |
| `verification/F08-Info-Angklung.png` | Kartu Info Angklung |
| `verification/F09-Pengaturan.png` | Pengaturan + tombol Kredit & Lisensi |
| `verification/F09-Kredit.png` | Overlay Kredit & Lisensi + scrollbar |
| `verification/F09-Kredit-scroll.png` | Kredit setelah scroll; scrollbar bergerak |
| `verification/F09-Koleksi-scrollbar.png` | Koleksi 8 alat + scrollbar |
| `verification/F07-100.png` | S7 Pengaturan — volume 100% (dari AR) |
| `verification/F07-40.png` | S7 — volume 40% |
| `verification/F07-0.png` | S7 — volume 0% (thumb di ujung kiri) |
| `verification/F07-AR.png` | S7 dibuka dari AR, panel di atas sesi AR yang dijeda |

## Catatan implementasi

- **S3 Petunjuk:** kartu marker di Pen masih kosong. Di aplikasi, tampilkan
  `app/src/main/assets/markers/marker_placeholder.png` (atau marker final).
- **S4 AR:** frame Pen memakai Bonang sebagai contoh. F-01 memakai **Saron**;
  NoteBar sudah ada di F-02. Pemilih Pelog/Slendro dan oktaf **dihapus dari
  MVP**; F-04 berfokus pada audio semua alat selain Saron.
- **S6 Alat Musik:** badge “Sudah/Belum dimainkan” adalah bagian dari desain.
- **S2/S3** adalah overlay di atas S4, bukan layar penuh terpisah.
- Jangan mengubah layout, warna, font, atau ukuran dari export tanpa update
  `docs/design/*` dan screenshot baru.
