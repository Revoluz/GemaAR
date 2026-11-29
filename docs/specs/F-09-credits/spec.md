# Spec: F-09 — Kredit & Lisensi

**Feature ID:** F-09
**Status:** approved
**Owner:** product + engineering

---

## Referensi desain

F-09 memakai bahasa visual panel yang sudah ada. Tidak ada layar baru.

| Berkas | Bagian yang dipakai |
|---|---|
| `docs/design/UI/exports/S7-pengaturan.png` | Gaya panel modal, plakat, tombol tutup X di dalam panel, latar ilustrasi |
| `docs/design/UI/exports/S5-kartu-budaya.png` | Gaya panel samping/isi yang dapat digulir |
| `docs/design/SCREENS.md` | S7 sebagai pintu masuk Pengaturan; overlay tidak memutus layar asal |
| `docs/design/DESIGN.md` | Panel maks 720dp, token warna, tipografi, radius, shadow |
| `docs/design/COMPONENTS.md` | `SettingsPanel`, `PlaqueTitle`, `IconButton` close |

### Elemen layar

| Elemen | Isi | Gaya acuan |
|---|---|---|
| Pintu masuk | baris/tombol **Kredit & Lisensi** di panel Pengaturan | tombol sekunder `Wood` |
| Panel | modal di atas Pengaturan, maks 720dp, tinggi ±84% | `SettingsPanel` |
| Plakat | **Kredit & Lisensi** di atas panel | `PlaqueTitle` |
| Body | daftar berkelompok, dapat digulir | teks body, rata kiri |
| Kelompok | Model 3D, Audio, Font, Ilustrasi, Perangkat Lunak | subjudul |
| Entri | nama aset, pembuat/sumber, lisensi, tautan teks | body + caption |
| Tombol tutup | X di dalam panel, kanan atas | `IconButton`, ≥48dp |

## Problem

Lisensi aset tersebar di `CREDITS.md`, `app/src/main/assets/audio/NOTICE.md`,
dan dokumentasi lain. Pengguna, guru, atau pengulas tidak bisa melihat dari
dalam aplikasi aset apa saja yang dipakai dan dengan lisensi apa. Setelah
menambah Angklung, Talempong, dan sampel baru, kewajiban atribusi makin banyak
dan rawan terlewat.

## Why now

F-08 menambah model dan audio baru dengan lisensi berbeda-beda. F-09
mengumpulkan semuanya di satu tempat sebelum aplikasi dibagikan lebih luas.

## User stories

### US1 — Membuka daftar kredit dari Pengaturan (Priority: P1)

Pengguna membuka **Pengaturan**, menekan **Kredit & Lisensi**, lalu melihat
daftar aset.

- **Why this priority:** tanpa pintu masuk, daftar tidak bisa diakses.
- **Independent test:** dari Beranda buka Pengaturan; tekan Kredit & Lisensi;
  panel kredit muncul.

**Acceptance scenarios:**

1. **Given** panel Pengaturan terbuka, **Then** tampil tombol/baris **Kredit &
   Lisensi**.
2. **Given** pengguna menekan tombol itu, **Then** panel **Kredit & Lisensi**
   terbuka di atas Pengaturan.
3. **Given** panel kredit terbuka, **When** pengguna menutupnya, **Then**
   kembali ke Pengaturan, bukan ke Beranda.
4. **Given** panel kredit terbuka, **When** pengguna menekan tombol kembali
   sistem, **Then** panel kredit tertutup lebih dulu.

### US2 — Membaca aset dan lisensinya (Priority: P1)

Pengguna melihat daftar aset yang dikelompokkan, lengkap dengan pembuat,
sumber, dan lisensi.

- **Why this priority:** inti fitur; daftar harus bisa dipercaya.
- **Independent test:** buka panel; periksa kelompok Model 3D, Audio, Font,
  Ilustrasi, dan Perangkat Lunak.

**Acceptance scenarios:**

1. **Given** panel kredit terbuka, **Then** daftar dikelompokkan menjadi
   **Model 3D** dan **Audio**.
2. **Given** satu entri, **Then** menampilkan nama aset, pembuat/sumber, dan
   nama lisensi.
3. **Given** aset berasal dari sumber luar, **Then** tautan/sumber teks
   tercantum.
4. **Given** daftar lebih panjang dari panel, **When** pengguna menggulir,
   **Then** semua entri terbaca, **scrollbar vertikal terlihat dan bergerak**,
   dan tombol tutup tetap terjangkau.
5. **Given** Angklung dan Talempong sudah ditambahkan, **Then** model dan audio
   keduanya tercantum.
6. **Given** satu entri belum punya lisensi, **Then** tampil **“Lisensi belum
   dicatat”**, bukan baris kosong.

### US3 — Kredit yang akurat dan tersedia luring (Priority: P2)

Daftar dapat dibuka tanpa internet dan isinya konsisten dengan dokumen lisensi
resmi.

- **Why this priority:** panel kredit sering dibuka di lingkungan tanpa jaringan.
- **Independent test:** matikan jaringan, buka panel; daftar tetap tampil.

**Acceptance scenarios:**

1. **Given** perangkat tanpa koneksi internet, **When** panel kredit dibuka,
   **Then** seluruh teks tampil.
2. **Given** isi panel dibandingkan dengan `CREDITS.md` dan `NOTICE.md`,
   **Then** tidak ada aset yang dipakai aplikasi tetapi tidak tercantum.
3. **Given** lisensi berubah, **Then** hanya satu sumber teks yang perlu
   diperbarui dan panel menampilkan versi terbaru.
4. **Given** panel dibuka-tutup 10 kali, **Then** tidak ada panel ganda atau
   crash.

---

## Edge cases

- Panel kredit dibuka dari Pengaturan, bukan langsung dari Beranda.
- Menutup kredit → Pengaturan; menutup Pengaturan → layar asal (Beranda/AR).
- Daftar sangat panjang → body digulir, plakat dan tombol tutup tetap.
- Nama aset/pembuat panjang → teks membungkus, tidak terpotong.
- Entri tanpa tautan → tetap tampil tanpa tautan.
- Entri tanpa lisensi → “Lisensi belum dicatat”.
- Tautan tidak bisa diklik → pengguna tetap bisa membaca alamatnya.
- Rotasi layar → panel tetap terbaca.
- Tidak ada aset → pesan “Belum ada kredit” (seharusnya tidak terjadi).

## Functional requirements

- **FR-001**: Panel Pengaturan MUST punya pintu masuk **Kredit & Lisensi**.
- **FR-002**: Panel kredit MUST terbuka di atas Pengaturan dan menampilkan
  plakat **Kredit & Lisensi**.
- **FR-003**: Daftar MUST dikelompokkan: Model 3D dan Audio.
- **FR-004**: Setiap entri MUST memuat nama aset, pembuat/sumber, dan lisensi.
- **FR-005**: Daftar MUST mencakup semua model 3D dan audio yang dipakai
  aplikasi, termasuk Angklung/Talempong.
- **FR-006**: Setiap entri sumber luar MUST mencantumkan sumber/tautan teks.
- **FR-007**: Entri tanpa lisensi MUST menampilkan “Lisensi belum dicatat”.
- **FR-008**: Body MUST dapat digulir; tombol tutup MUST tetap terlihat.
- **FR-009**: Tombol tutup dan tombol kembali sistem MUST menutup panel kredit
  lebih dulu.
- **FR-010**: Panel MUST dapat dibuka tanpa koneksi internet.
- **FR-011**: Panel MUST NOT mengubah aset, lisensi, atau pengaturan lain.
- **FR-012**: Tautan boleh berupa teks; membuka peramban tidak wajib.
- **FR-013**: Tampilan MUST mengikuti gaya panel S7/S5 yang sudah ada.
- **FR-014**: Setiap aset baru yang ditambahkan ke aplikasi MUST ditambahkan ke
  daftar kredit pada perubahan yang sama.
- **FR-015**: Area yang dapat digulir MUST menampilkan scrollbar vertikal yang
  terlihat saat konten melebihi tinggi panel.

## Key entities

- **CreditEntry**: satu aset atau pustaka.
  - `name` — nama aset/pustaka.
  - `creator` — pembuat/lembaga.
  - `license` — nama lisensi.
  - `source` — URL/teks sumber.
  - `category` — Model 3D atau Audio.
- **CreditGroup**: kumpulan entri untuk satu kategori.

## Daftar minimum (isi awal)

### Model 3D

- **GAMELAN JAWA** — eventdesignws — CC BY 4.0 —
  `https://skfb.ly/pzsLX`.
- **Angklung** — Muhamad Ardyan Yulianto — CC BY 4.0.
  Referensi tutorial: CGNTM — `https://www.youtube.com/@cgntm6891`.
- **Talempong** — Ahmad Fadhil Fanani — CC BY 4.0.
  Referensi tutorial: CGNTM — `https://www.youtube.com/@cgntm6891`.
- **Marker AR GemaAR** — tim GemaAR — aset proyek.

### Audio

- **CDM Gamelan Sample Library** (Saron, Bonang, Gender, Slenthem, Gong,
  Kempul, Kendang) — Digitopia / Casa da Música — Artistic License 2.0 —
  `https://github.com/Digitopia/CDM-GAMELAN-SAMPLE-LIBRARY`.
- **Angklung Sound** — Freddie I. Hofman — Public Domain Mark 1.0 —
  `https://archive.org/details/angklung_Sdo1`.

### Catatan aset non-lisensi

- Ikon alat, ilustrasi latar, dan gambar lain dibuat dengan **AI** untuk tim;
  tidak ada atribusi pihak ketiga yang perlu ditampilkan di panel kredit.
  Tetap pastikan penggunaannya sesuai ketentuan alat AI yang dipakai.
- Font dan pustaka perangkat lunak **tidak ditampilkan** di panel kredit sesuai
  keputusan produk. Lisensi font dan pustaka tetap hidup di `CREDITS.md`,
  `NOTICE.md`, dan berkas lisensi repo; itu sumber hukumnya.

> Daftar ini adalah **minimum**. Model/audio baru wajib ditambahkan; aset AI
> tidak perlu entri lisensi.

## Success criteria

- **SC-001**: Panel kredit terbuka dari Pengaturan pada 5 dari 5 percobaan.
- **SC-002**: Semua model 3D dan audio yang dipakai aplikasi punya entri;
  tidak ada model/audio utama yang terlewat.
- **SC-003**: Setiap entri menampilkan nama, pembuat/sumber, dan lisensi.
- **SC-004**: Daftar dapat digulir; tombol tutup tetap terlihat.
- **SC-005**: Panel terbuka < 1 detik dan tetap tampil tanpa internet.
- **SC-006**: Tutup/Back mengembalikan ke Pengaturan pada 5 dari 5 percobaan.
- **SC-007**: Tidak ada crash saat panel dibuka-tutup 10 kali.
- **SC-008**: Tampilan konsisten dengan panel S7/S5.
- **SC-009**: Scrollbar terlihat dan bergerak pada daftar kredit dan area
  scroll lain (koleksi/Info) saat konten melebihi panel.

## Non-goals

- Menampilkan teks lengkap setiap lisensi di dalam aplikasi (tautan/berkas
  lisensi di repo tetap menjadi sumber resmi).
- Menampilkan daftar font, ilustrasi AI, atau pustaka perangkat lunak di panel
  kredit.
- Mengambil daftar lisensi dari server saat runtime.
- Pencarian, filter, atau pengurutan kredit.
- Menyalin/mengekspor daftar dari dalam aplikasi.
- Mengubah lisensi atau metadata aset dari dalam aplikasi.
- Pemilih bahasa untuk panel kredit.
- Halaman kredit terpisah di Beranda (cukup dari Pengaturan).

## Assumptions

- Pintu masuk kredit ada di panel Pengaturan, bukan tombol baru di Beranda.
- Daftar disimpan bersama aplikasi; tidak perlu jaringan.
- Tautan ditampilkan sebagai teks; membuka peramban opsional.
- Nama dan lisensi model sudah final: Angklung — Muhamad Ardyan Yulianto —
  CC BY 4.0; Talempong — Ahmad Fadhil Fanani — CC BY 4.0. Keduanya dibuat dari
  nol; channel tutorial CGNTM dicatat sebagai referensi.
- Ilustrasi latar perlu diverifikasi sumbernya; jika tidak diketahui, dicatat
  sebagai aset tim.
- Panel kredit hanya memuat **model 3D dan audio**; font, ilustrasi AI, dan
  pustaka perangkat lunak tidak ditampilkan.
- Ikon/ilustrasi AI dianggap aset tim; tidak perlu atribusi pihak ketiga.
- `CREDITS.md` dan `NOTICE.md` tetap menjadi sumber hukum untuk lisensi lain;
  panel kredit adalah ringkasan model/audio yang harus konsisten dengannya.

## Open questions

- Apakah tautan (termasuk channel tutorial) perlu bisa diklik ke peramban
  pada MVP (tidak wajib).

## Checklist

- [x] Tidak ada nama teknologi/library di acceptance criteria
- [x] Setiap acceptance scenario bisa diamati dari luar
- [x] Setiap FR punya cara verifikasi
- [x] Non-goals eksplisit
- [x] Daftar minimum aset dan lisensi tercatat
- [x] Referensi desain S7/S5 tercatat
