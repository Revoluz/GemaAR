# Spec: F-10 — Simbol Nada di Atas Bagian Alat yang Dimainkan

**Feature ID:** F-10
**Status:** approved
**Owner:** product + engineering

---

## Referensi aset & lisensi

| Berkas / sumber | Bagian yang dipakai |
|---|---|
| Sketchfab — **Musical Symbols / Notes** oleh **assetfactory** — `https://sketchfab.com/3d-models/musical-symbols-notes-21650103fd294ba8b84cf0e91a9c23e4` | Simbol nada 3D yang muncul di atas bagian alat yang dimainkan |
| Model Sketchfab: 18,9K triangle, 9,5K vertex, **10 mesh** (clef, not, balok, not berbalok), low-poly pack | Dipilih 3 simbol nada untuk runtime: ♪, ♫, ♬ |
| Lisensi: **Free Standard** (Sketchfab) | Boleh dipakai worldwide, semua media, komersial/non-komersial, dan karya turunan dengan syarat atribusi; pengunduhan memerlukan akun Sketchfab; catat di `CREDITS.md` dan overlay Kredit (F-09) |

### Format unduhan yang dipilih

Halaman Sketchfab menyediakan FBX, USDZ, glTF, dan GLB. **Pilih GLB**
(608 kB) — sudah berupa glTF 2.0 binary siap pakai untuk runtime aplikasi.
Tidak perlu konversi; glTF (230 kB) hanya perlu dikonversi bila memilih opsi
itu, sedangkan FBX/USDZ bukan format runtime.

- Sumber pack: `docs/design/assets/models/note_symbols.glb` (609 KB, 10 mesh).
- Aset runtime (dipisah, dipusatkan, dimensi terbesar 1,0; 1 mesh, 1 material
  emas, tanpa tekstur/animasi):
  - `app/src/main/assets/models/note_eighth.glb` — ♪ — 42 KB, 1.508 tris
  - `app/src/main/assets/models/note_beamed.glb` — ♫ — 51 KB, 1.816 tris
  - `app/src/main/assets/models/note_beamed_four.glb` — ♬ — 150 KB, 5.584 tris
- Preview: `docs/design/assets/preview/10_note_symbols.png`.
- Alat pisah: `scripts/split_note_symbols.py` (Blender headless).
- Batas aset: < 10 MB, tekstur ≤ 2048 px; free standard wajib atribusi.
- Jangan memakai format FBX/OBJ/USDZ sebagai aset runtime.

### Keputusan implementasi

- Tiga simbol dipakai **bergiliran tetap** sesuai urutan nada
  (`♪ → ♫ → ♬ → ulang`), **bukan random**.
- Simbol tampil **±1,5 detik**, muncul dengan pop, naik lebih tinggi, lalu
  memudar perlahan (fade mulai di pertengahan umur).
- Ukuran simbol `modelScale × 0,14`; jarak atas model `modelScale × 0,08`;
  kenaikan `symbolSize × 1,8`.
- Maksimal **8** simbol aktif; simbol tertua dibuang lebih dulu.
- Pemetaan sisi Kendang: `DHA/DLANG/LUNG → kiri`, `TAK → tengah`,
  `THUNG/TONG/DHUNG → kanan`.
- Aset simbol dioptimasi agar tidak menambah lag (lihat Anggaran performa).

## Problem

Pengguna yang mengetuk bagian alat (bilah, gong, sisi kendang) hanya mendengar
bunyi. Tidak ada penanda visual yang menunjukkan **bagian mana** yang baru saja
ditekan. Efek getar Angklung yang sebelumnya direncanakan tidak cukup
menjelaskan bagian yang ditekan dan sudah dihapus (lihat F-08 revisi).

## Why now

Fitur getar Angklung dihapus. Sebagai gantinya, aplikasi perlu umpan balik
visual yang langsung menjawab pertanyaan pengguna: “tadi saya menekan bagian
yang mana?” Simbol nada di atas bagian yang ditekan berguna untuk belajar
bagian alat musik dan tetap mudah dipahami anak-anak/pengunjung museum.

## User stories (prioritized)

### US1 — Simbol muncul di bagian yang ditekan (Priority: P1)

Pengguna mengetuk bagian alat atau tombol nada; sebuah simbol nada 3D muncul
sebentar di atas bagian yang dimainkan, lalu menghilang.

- **Why this priority:** ini inti fitur; tanpa ini tidak ada umpan balik visual.
- **Independent test:** pilih Saron, ketuk bilah 3 atau tombol nada 3; simbol
  muncul di atas bilah 3, bukan di atas bilah lain atau di tengah model.

**Acceptance scenarios:**

1. **Given** Saron/Slenthem/Gender Barung/Bonang aktif, **When** pengguna
   mengetuk salah satu bilah/pad di model, **Then** simbol nada muncul di atas
   bilah/pad yang ditekan.
2. **Given** alat berbilah aktif, **When** pengguna menekan tombol nada di
   bar bawah, **Then** simbol nada muncul di atas bilah yang mewakili nada itu.
3. **Given** Gong & Kempul aktif, **When** pengguna mengetuk salah satu gong/
   kempul atau tombol nadanya, **Then** simbol muncul di atas gong/kempul yang
   dimainkan (Gong Ageng, Kempul 1–7, atau Suwukan).
4. **Given** Kendang aktif, **When** pengguna mengetuk sisi kiri/kanan model
   atau tombol pad, **Then** simbol muncul di sisi yang dimainkan: pad DHA/
   DLANG/LUNG → kiri, TAK → tengah, THUNG/TONG/DHUNG → kanan.
5. **Given** Angklung aktif, **When** pengguna mengetuk model atau tombol nada,
   **Then** simbol muncul di atas model Angklung (tidak perlu per tabung).
6. **Given** Talempong aktif (belum ada audio), **When** pengguna mengetuk
   model, **Then** tidak muncul simbol nada dan aplikasi tidak berhenti.

### US2 — Beberapa simbol cepat tidak menumpuk (Priority: P2)

Pengguna memainkan beberapa nada berurutan cepat; simbol muncul bergantian/
tumpang tindih singkat tanpa membuat aplikasi lambat.

- **Why this priority:** pengguna alat musik sering mengetuk cepat.
- **Independent test:** ketuk 10 nada cepat; minimal simbol terakhir terlihat,
  tidak ada penumpukan simbol permanen, dan aplikasi tetap responsif.

**Acceptance scenarios:**

1. **Given** pengguna mengetuk 10 nada dalam 2 detik, **Then** simbol muncul
   untuk nada-nada itu dan hilang otomatis setelah ±1 detik.
2. **Given** simbol lama belum hilang, **When** simbol baru muncul, **Then**
   keduanya boleh tampil bersamaan sampai waktunya habis; jumlah aktif dibatasi
   agar tidak menumpuk tak terbatas.
3. **Given** marker/model hilang dari kamera, **Then** simbol ikut tersembunyi
   atau dihapus; tidak ada simbol yang melayang tanpa model.

### US3 — Aset dan atribusi tercatat (Priority: P2)

Simbol nada memakai aset legal dan sumbernya terlihat di aplikasi.

- **Why this priority:** kewajiban lisensi dan kredit aset.
- **Independent test:** buka Kredit & Lisensi; entri model simbol nada
  menampilkan pembuat, lisensi Free Standard, dan sumber Sketchfab.

**Acceptance scenarios:**

1. **Given** aset simbol nada dipakai, **Then** `CREDITS.md` dan overlay
   Kredit & Lisensi memuat “Musical Symbols / Notes — assetfactory — Free
   Standard — Sketchfab”.
2. **Given** aset tidak bisa diunduh/dilisensikan, **Then** tim memakai simbol
   nada 3D buatan sendiri dan mencatatnya di kredit (bukan memakai aset tanpa
   izin).

## Edge cases

- Mengetuk dua bilah bersamaan (multi-touch): simbol untuk tiap tap boleh
  muncul; tidak boleh crash.
- Volume musik 0%: simbol tetap muncul karena ini umpan balik visual.
- Audio gagal dimuat: tidak ada nada yang dimainkan; simbol tidak perlu muncul.
- Marker hilang saat simbol masih tampil: simbol disembunyikan bersama model.
- Talempong diketuk: tidak ada audio, tidak ada simbol.
- Model diganti saat simbol masih aktif: simbol lama dibersihkan.
- Simbol terlalu besar/menutupi model: skala simbol dibatasi terhadap model/
  marker.

## Functional requirements

- **FR-001**: Setiap nada yang berhasil dimainkan (dari tap model maupun tombol
  nada/pad) MUST memunculkan simbol nada di dekat bagian yang mewakili nada
  tersebut.
- **FR-002**: Penempatan simbol MUST mengikuti aturan per alat:
  - alat berbilah (Saron, Bonang, Gender Barung, Slenthem): di atas bilah/pad
    yang ditekan;
  - Gong & Kempul: di atas gong/kempul yang ditekan;
  - Kendang: di sisi yang dimainkan (pemetaan pad di US1.4);
  - Angklung: di atas model;
  - Talempong: tidak ada simbol.
- **FR-003**: Simbol MUST berupa model 3D simbol nada dari aset yang disetujui
  (Sketchfab “Musical Symbols / Notes” atau fallback buatan sendiri), terlihat
  jelas, dan tidak menutupi seluruh bagian alat.
- **FR-004**: Simbol MUST beranimasi muncul lalu menghilang otomatis dalam
  ±1,5 detik; animasi tidak boleh memblokir tap pada model/tombol.
- **FR-005**: Jumlah simbol aktif MUST dibatasi maksimal **8**; simbol
  tertua dihapus lebih dulu bila melebihi batas.
- **FR-006**: Simbol MUST mengikuti pose marker/model; saat model/marker tidak
  terlihat, simbol tidak boleh tertinggal di layar.
- **FR-007**: Efek getar Angklung MUST dihapus dari perilaku aplikasi; tidak
  ada rotasi/shake otomatis saat nada Angklung dimainkan.
- **FR-008**: Aset simbol nada MUST memenuhi anggaran ringan: total ketiga GLB
  < 2 MB, masing-masing 1 mesh + 1 material, tanpa tekstur/animasi, total
  < 10.000 triangle, dan tercatat di `CREDITS.md` + overlay Kredit (F-09).
- **FR-009**: Fitur MUST berjalan offline; aset dibundel di aplikasi; tidak ada
  kebutuhan jaringan saat runtime.
- **FR-010**: Fitur MUST NOT mengubah audio/nada, model alat, katalog, atau
  perilaku volume yang sudah ada.
- **FR-011**: Ketiga model simbol MUST dimuat **sekali** dan instance-nya
  dipakai ulang untuk semua ketukan; dilarang membuat/memuat instance baru per
  nada.
- **FR-012**: Simbol MUST tidak menambah light, shadow, post-processing, atau
  tekstur baru; node simbol hanya hidup selama animasi dan dihapus setelah
  selesai.
- **FR-013**: Animasi simbol MUST tidak menjalankan kerja/alokasi per frame
  saat tidak ada simbol aktif; perubahan state hanya untuk item yang tampil.

## Anggaran performa & optimasi

| Item | Anggaran |
|---|---|
| Total aset runtime | 243 KB (♪ 42 KB, ♫ 51 KB, ♬ 150 KB) |
| Triangle total | 8.908 (1.508 + 1.816 + 5.584) |
| Material/tekstur | 1 material emas per simbol; **0 tekstur** |
| Animasi bawaan | 0 clip; animasi pop/naik/fade dari aplikasi |
| Node aktif | maks. 8, hanya selama ±1,5 detik |
| Loading | 3 GLB dimuat sekali di controller; instance dipakai ulang |
| Lighting/post | tidak ada light/shadow/post-processing tambahan |

Optimasi wajib saat implementasi:

- Jangan memanggil loader model di dalam loop simbol/komposisi per nada.
- Jangan membuat `ModelInstance` baru tiap ketukan; pakai instance yang sudah
  `Ready`.
- Jangan menyalin `activeNoteSymbols` atau membuat koleksi baru tiap frame;
  update daftar hanya saat trigger/selesai.
- Hentikan animasi dan hapus node segera setelah 1,5 detik atau saat marker/
  model hilang.

## Key entities

- **NoteSymbol**: simbol nada 3D yang ditampilkan sementara; punya posisi,
  waktu muncul, dan animasi.
- **PartAnchor**: titik lokal pada model/marker untuk tiap bagian yang bisa
  dimainkan (bilah, gong, sisi kendang, atau titik tengah Angklung).
- **ActiveSymbol**: daftar simbol yang sedang tampil; dibatasi jumlahnya.

## Success criteria

- **SC-001**: Untuk Saron, Slenthem, Gender Barung, dan Bonang, simbol muncul
  di atas bilah/pad yang benar untuk minimal 3 nada berbeda yang diuji.
- **SC-002**: Untuk Gong & Kempul, simbol muncul di atas gong/kempul yang benar
  untuk minimal 3 bagian berbeda.
- **SC-003**: Untuk Kendang, simbol muncul di sisi kiri/tengah/kanan sesuai
  aturan; untuk Angklung, simbol muncul di atas model; untuk Talempong, tidak
  ada simbol.
- **SC-004**: Simbol muncul dalam < 200 ms setelah nada dipicu dan hilang
  seluruhnya dalam ≤ 2 detik.
- **SC-005**: 20 ketukan cepat berturut-turut tidak menyebabkan crash,
  penumpukan simbol permanen, atau penurunan FPS yang membuat aplikasi tidak
  responsif.
- **SC-006**: Kredit simbol nada tercantum di aplikasi dan `CREDITS.md`.
- **SC-007**: Tidak ada perilaku getar/shake Angklung yang tersisa.
- **SC-008**: Setelah 20 ketukan cepat di Tab S9/A25, FPS rata-rata tidak
  turun > 10% dibanding baseline tanpa simbol, jank tidak meningkat berarti,
  dan tidak ada kenaikan panas/CPU yang signifikan; ketiga GLB hanya dimuat
  sekali dan tidak ada node simbol tersisa setelah 2 detik.

## Non-goals

- Efek getar/shake Angklung (dihapus).
- Fisika tabung bambu atau getaran per tabung.
- Notasi balok/staff, MIDI, atau pelajaran musik terstruktur.
- Mengubah audio, jumlah nada, atau model alat yang sudah ada.
- Animasi simbol yang berbeda per jenis alat selain penempatan.
- Simbol untuk Talempong selama audio belum tersedia.
- Menambah light, shadow, post-processing, atau tekstur pada simbol nada.
- Backend/login/analitik.

## Assumptions

- Model Sketchfab “Musical Symbols / Notes” gratis dengan lisensi **Free
  Standard** (boleh dipakai worldwide, semua media, komersial/non-komersial,
  karya turunan; wajib atribusi) dan tersedia unduhan **GLB 608 kB**.
- Format runtime aplikasi adalah GLB; aset GLB Sketchfab dapat langsung
  dipakai tanpa konversi.
- Posisi bagian alat (bilah, gong, kendang, Angklung) sudah tersedia dari
  pemetaan tap yang ada; fitur ini memakai data itu, bukan membuat pemetaan
  baru dari nol.
- Simbol cukup berupa model 3D yang menghadap kamera (billboard) atau orientasi
  tetap yang terbaca; keputusan teknis ada di plan.

## Open questions

Tidak ada. Pemetaan sisi Kendang, durasi simbol, dan tiga simbol bergiliran
sudah diputuskan di bagian Keputusan implementasi.

---

## Checklist

- [x] Setiap acceptance scenario bisa diamati dari luar
- [x] Setiap FR punya cara verifikasi
- [x] Non-goals eksplisit
- [x] Tidak ada `[NEEDS CLARIFICATION]` tersisa
- [x] Tidak ada nama teknologi/library di FR (aspek teknis dipindah ke plan)
- [x] Tidak ada fitur spekulatif
