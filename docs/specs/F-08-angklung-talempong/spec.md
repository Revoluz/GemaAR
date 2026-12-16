# Spec: F-08 — Angklung & Talempong

**Feature ID:** F-08
**Status:** approved
**Owner:** product + engineering

> **Revisi 2026-12-17:** animasi getar Angklung dihapus dari F-08. Umpan balik
> visual nada diganti fitur F-10 (simbol nada di atas bagian yang dimainkan).
> Ketuk nada/model Angklung tetap membunyikan sampel.

---

## Referensi desain & aset

| Berkas / sumber | Bagian yang dipakai |
|---|---|
| `docs/design/UI/exports/S2-katalog.png` | Katalog harus menampung 8 alat |
| `docs/design/UI/exports/S4-ar.png` | Model baru tampil di marker; kontrol nada/pad mengikuti pola S4 |
| `docs/design/UI/exports/S5-kartu-budaya.png` | Kartu Info untuk Angklung & Talempong |
| `docs/design/UI/exports/S6-alat-musik.png` | Koleksi 8 alat; badge status |
| `docs/design/SCREENS.md`, `DESIGN.md`, `COMPONENTS.md` | Aturan layar, token warna, komponen yang sudah ada |
| Model Talempong dari pembuat | 6 pencon dalam rangka kayu 2×3; belum berwarna |
| Model Angklung dari pembuat | Rak 3 unit angklung bambu; sudah berwarna dominan |
| Foto referensi Talempong (Wikimedia Commons) | Arah warna: pencon perunggu, rangka kayu gelap berukir emas |
| Tutorial YouTube **CGNTM** — `https://www.youtube.com/@cgntm6891` | Referensi teknik pembuatan model Angklung & Talempong; bukan pemegang hak model |

### Arah warna Talempong

Model Talempong **belum punya material/warna**. Pewarnaan mengikuti referensi
talempong duduak Minangkabau:

| Bagian | Warna usulan | Sifat |
|---|---|---|
| Pencon (6 buah) | perunggu tua `#A66B2B`, highlight `#D9A441`, bayangan `#5C3A1E` | metalik, roughness sedang |
| Rangka utama | kayu gelap `#3E2A1C` | kasar, hangat |
| Papan ukir ujung | kayu sedang `#6B4A2E` + aksen emas `#C99A3E` | kontras dengan pencon |
| Kaki / alas | cokelat sangat gelap `#2B1C12` | netral |
| Aksen opsional | merah Minangkabau `#7A2E2A` pada ukiran | dipakai hemat |

Referensi visual:
- Foto talempong dengan rangka ukir gelap dan pencon perunggu:
  `https://commons.wikimedia.org/wiki/File:Talempong_-_Sumatra_Barat.jpg`
  (CC BY-SA 4.0, Wilma Prima).
- Foto talempong diatonis dengan pencon perunggu:
  `https://commons.wikimedia.org/wiki/File:Talempong_diatonis_2.jpg`
  (Public Domain, Pemerintah DKI Jakarta).

Foto hanya dipakai sebagai **acuan warna**, tidak dimasukkan ke aplikasi.

## Problem

Katalog baru berisi enam alat Jawa, dan teks aplikasi masih menyebut
“gamelan” sebagai cakupan utama. Angklung (Sunda) dan Talempong (Minangkabau)
belum bisa dipilih, dimainkan, atau dibaca informasinya. Model Talempong sudah
dibuat tetapi masih putih tanpa material, dan Angklung belum punya sumber suara
serta mekanik main yang cocok untuk layar sentuh.

## Why now

Kedua model sudah dibuat tim. Sumber suara Angklung berlisensi bebas sudah
ditemukan, dan F-04/F-05/F-06 memberi pola yang bisa dipakai ulang untuk audio,
kartu budaya, dan koleksi. Menambah dua alat ini membuat aplikasi mewakili tiga
tradisi (Jawa, Sunda, Minangkabau), sehingga teks cakupan aplikasi harus menjadi
**alat musik tradisional Indonesia**, bukan “gamelan”.

## User stories

### US1 — Memilih Angklung dan Talempong (Priority: P1)

Pengguna membuka katalog, melihat delapan alat, lalu memilih Angklung atau
Talempong; model muncul di marker.

- **Why this priority:** tanpa ini kedua alat tidak bisa diakses.
- **Independent test:** buka katalog, pilih Angklung; model Angklung muncul di
  marker. Ulangi untuk Talempong.

**Acceptance scenarios:**

1. **Given** katalog terbuka, **Then** tampil **delapan** kartu alat, termasuk
   Angklung dan Talempong.
2. **Given** pengguna memilih Angklung, **Then** model Angklung tampil di marker
   dan judul AR berubah.
3. **Given** pengguna memilih Talempong, **Then** model Talempong yang **sudah
   berwarna** tampil di marker dan judul AR berubah.
4. **Given** katalog dibuka, **Then** kartu ditampilkan **3×2 per halaman**;
   tombol **next/previous** membuka halaman berikutnya/sebelumnya hingga
   kedelapan alat terjangkau. Katalog tidak memakai scroll.
5. **Given** pengguna memilih alat yang sama, **Then** katalog tertutup tanpa
   memuat ulang model.

### US2 — Memainkan Angklung (Priority: P1)

Pengguna memainkan Angklung lewat delapan nada; setiap ketukan memutar sampel
nada yang sesuai.

- **Why this priority:** Angklung adalah alat bernada; tanpa kontrol nada ia
  hanya model.
- **Independent test:** pilih Angklung, ketuk nada 1 dan nada 1 tinggi; dengar
  dua nada berbeda.

**Acceptance scenarios:**

1. **Given** Angklung aktif, **Then** muncul kontrol **delapan nada**:
   `1 2 3 4 5 6 7 1'` (do rendah sampai do tinggi).
2. **Given** pengguna mengetuk salah satu nada, **Then** sampel nada itu
   berbunyi.
3. **Given** pengguna mengetuk model Angklung, **Then** nada yang sedang dipilih
   atau nada pertama berbunyi.
4. **Given** pengguna mengetuk beberapa nada cepat, **Then** bunyi boleh
   tumpang tindih dan aplikasi tidak berhenti.
5. **Given** volume musik diubah di Pengaturan, **Then** bunyi Angklung
   mengikuti volume itu.
6. **Given** sampel Angklung gagal dimuat, **Then** muncul pesan yang jelas,
   kontrol nada nonaktif, dan model tetap tampil.

### US3 — Melihat Talempong tanpa audio (Priority: P1)

Pengguna memilih Talempong, melihat model berwarna di marker, dan mendapat
penjelasan bahwa audionya belum tersedia.

- **Why this priority:** Talempong tetap harus bisa dikenali walau belum ada
  sampel suara.
- **Independent test:** pilih Talempong; model berwarna muncul; pesan “Audio
  belum tersedia” tampil; tidak ada kontrol nada.

**Acceptance scenarios:**

1. **Given** Talempong aktif, **Then** model Talempong tampil dengan pencon
   perunggu dan rangka kayu berwarna, bukan putih.
2. **Given** Talempong aktif, **Then** tidak ada note bar/pad yang bisa
   dibunyikan.
3. **Given** Talempong aktif, **Then** muncul pesan singkat **“Audio Talempong
   belum tersedia”**.
4. **Given** pengguna mengetuk model Talempong, **Then** tidak ada crash dan
   tidak ada suara; pesan yang sama boleh muncul lagi.
5. **Given** kartu Info Talempong dibuka, **Then** pengguna tetap mendapat
   penjelasan budaya dan cara main.

### US4 — Koleksi delapan alat (Priority: P2)

Layar Alat Musik menampilkan delapan kartu dan status yang sesuai.

- **Why this priority:** F-06 sudah ada; koleksi harus mencakup alat baru.
- **Independent test:** mainkan Angklung, lihat badge; tampilkan Talempong,
  lihat badge “Sudah dilihat”.

**Acceptance scenarios:**

1. **Given** layar Alat Musik dibuka, **Then** tampil delapan kartu, termasuk
   Angklung dan Talempong.
2. **Given** pengguna memainkan satu nada Angklung, **Then** kartu Angklung
   berubah **Sudah dimainkan** dan status bertahan setelah aplikasi ditutup.
3. **Given** pengguna baru menampilkan model Talempong di AR, **Then** kartu
   Talempong berubah **Sudah dilihat** (bukan “Sudah dimainkan”).
4. **Given** Talempong belum pernah ditampilkan, **Then** kartunya **Belum
   dilihat**.
5. **Given** layar pendek, **Then** delapan kartu bisa digulir.

### US5 — Kartu budaya Angklung & Talempong (Priority: P2)

Pengguna membuka Info dan membaca asal, bentuk/bahan, cara main, dan peran kedua
alat.

- **Why this priority:** melengkapi pola F-05 untuk alat baru.
- **Independent test:** buka Info Angklung dan Talempong; empat topik wajib ada.

**Acceptance scenarios:**

1. **Given** Angklung aktif, **When** Info dibuka, **Then** kartu memuat asal
   Sunda/Jawa Barat, bambu, cara menggoyang, dan peran ansambel.
2. **Given** Talempong aktif, **When** Info dibuka, **Then** kartu memuat asal
   Minangkabau/Sumatera Barat, pencon kuningan, cara memukul dengan pemukul
   kayu, dan peran ansambel.
3. **Given** kartu terbuka, **Then** kredit sumber singkat tampil.

### US6 — Teks cakupan aplikasi yang netral (Priority: P2)

Pengguna melihat teks yang menyebut aplikasi sebagai kumpulan **alat musik
tradisional Indonesia**, bukan hanya gamelan.

- **Why this priority:** aplikasi kini memuat alat Sunda dan Minangkabau yang
  bukan bagian gamelan Jawa.
- **Independent test:** buka layar Alat Musik; subjudul menyebut “alat musik
  tradisional”, bukan “gamelan”.

**Acceptance scenarios:**

1. **Given** layar Alat Musik terbuka, **Then** subjudul berbunyi **“Delapan
   alat musik tradisional — badge hijau berarti sudah kamu mainkan di AR”**,
   bukan “Enam alat gamelan”.
2. **Given** teks pengantar/deskripsi aplikasi, **Then** memakai **“alat musik
   tradisional Indonesia”** dan boleh menyebut Jawa, Sunda, Minangkabau.
3. **Given** kartu budaya alat Jawa, **Then** istilah **gamelan** tetap boleh
   muncul karena menjelaskan konteks alat itu.
4. **Given** pencarian teks di aplikasi, **Then** tidak ada teks yang
   menyatakan aplikasi hanya untuk gamelan.

---

## Edge cases

- Model Angklung tinggi dan tipis; jika terpotong di layar, skala/posisi harus
  disesuaikan tanpa mengubah marker.
- Talempong tidak punya audio: jangan menampilkan note bar kosong.
- Angklung 8 nada di HP: tombol boleh mengecil, bukan dipecah dua baris.
- Sampel Angklung 8 nada gagal dimuat sebagian → kontrol nonaktif + pesan.
- Katalog 8 kartu → halaman 3×2 + tombol next/previous; koleksi 8 kartu → scroll.
- Talempong ditampilkan lalu aplikasi ditutup → status “Sudah dilihat” tetap.
- Angklung dimainkan lalu ganti alat → audio lama berhenti (pola F-04).
- Model Talempong tanpa material sama sekali → tidak boleh tampil putih polos.
- Model Angklung masih berisi material putih → rapikan sebelum rilis.
- Nama “Angklung”/“Talempong” panjang di kartu koleksi → tetap terbaca.
- Mengetuk Talempong tidak boleh menandai “Sudah dimainkan”.

## Functional requirements

- **FR-001**: Katalog MUST berisi delapan alat: enam alat lama + Angklung +
  Talempong.
- **FR-002**: Angklung MUST punya kontrol delapan nada `1–7` dan `1'`.
- **FR-003**: Setiap nada Angklung MUST memakai sampel yang berbeda dan sah
  lisensinya.
- **FR-004**: Mengetuk nada atau model Angklung MUST membunyikan sampel nada
  yang sesuai.
- **FR-005**: Talempong MUST tampil dengan warna/material, bukan model putih.
- **FR-006**: Talempong MUST NOT menampilkan kontrol nada selama audio belum
  tersedia.
- **FR-007**: Talempong MUST menampilkan pesan “Audio Talempong belum tersedia”.
- **FR-008**: Kedua model MUST tampil pada skala dan posisi yang wajar di marker,
  tanpa mengubah marker.
- **FR-009**: Katalog MUST menampilkan **3×2 kartu per halaman** dengan tombol
  **next/previous**; koleksi dan Info MUST menangani delapan alat.
- **FR-010**: Koleksi MUST menandai Angklung “Sudah dimainkan” setelah satu nada
  dan Talempong “Sudah dilihat” setelah model tampil.
- **FR-011**: Status koleksi kedua alat MUST bertahan setelah aplikasi ditutup.
- **FR-012**: Info Angklung & Talempong MUST memuat empat topik wajib dan kredit
  sumber.
- **FR-013**: Talempong MUST diberi warna sesuai arah warna di atas (pencon
  perunggu, rangka kayu gelap, aksen emas).
- **FR-014**: Aset baru MUST memenuhi batas: model < 10 MB, tekstur ≤ 2048 px,
  satu sampel < 300 KB.
- **FR-015**: F-08 MUST NOT mengubah perilaku enam alat lama, katalog, koleksi,
  atau volume.
- **FR-016**: Semua aset baru MUST tercatat untuk overlay Kredit & Lisensi
  (F-09).
- **FR-017**: Teks cakupan aplikasi (koleksi, pengantar, deskripsi) MUST memakai
  **“alat musik tradisional Indonesia”**, bukan “gamelan”.
- **FR-018**: Istilah **gamelan** MUST hanya dipakai untuk konteks alat yang
  memang bagian gamelan (mis. Saron, Bonang, Gender, Slenthem, Gong/Kempul),
  bukan sebagai nama cakupan seluruh aplikasi.

## Key entities

- **Instrument**: alat katalog; bertambah `angklung` dan `talempong`.
- **AngklungNote**: delapan nada diatonis dari do rendah ke do tinggi; tiap nada
  punya sampel.
- **TalempongModel**: model 3D berwarna tanpa audio pada MVP.
- **CollectionStatus**: `dimainkan` untuk alat berbunyi; `dilihat` untuk alat
  model-only.
- **CultureCard**: kartu Info Angklung/Talempong (pola F-05).

## Content requirements (fakta yang wajib benar)

### Angklung

- Alat musik bambu dari masyarakat **Sunda, Jawa Barat**; terdiri atas dua
  sampai empat tabung bambu dalam rangka bambu, diikat tali rotan.
- Dimainkan dengan **menggoyang** rangka; setiap unit menghasilkan satu nada
  atau akor, sehingga melodi dimainkan bersama-sama.
- Angklung tradisional memakai tangga **pentatonis**; pada 1938 **Daeng
  Soetigna** memperkenalkan **angklung padaeng** dengan tangga **diatonis**.
- **Angklung sarinande** versi kecil berisi **8 angklung** (do rendah sampai do
  tinggi).
- UNESCO menetapkan Indonesian Angklung sebagai Warisan Budaya Takbenda pada
  **2010**.

### Talempong

- Alat musik **Minangkabau, Sumatera Barat**; pencon gong kecil berbentuk
  lingkaran, diameter sekitar **15–17,5 cm**, dengan tonjolan di tengah untuk
  dipukul.
- Dimainkan dengan **sepasang pemukul kayu**; bunyinya membentuk tekstur ritme
  yang saling mengisi.
- Jenis antara lain **talempong pacik** (dipegang) dan **talempong duduak**
  (duduk); ada juga talempong kreasi dan talempong goyang.
- Talempong Unggan dan Talempong Pacik ditetapkan sebagai Warisan Budaya
  Takbenda Indonesia (2019/2021); gamelan, yang mencakup talempong, diakui
  UNESCO pada 2021.
- Model aplikasi menampilkan **enam pencon** dalam rangka kayu 2×3.
- Model diorientasikan dengan **panjang di sumbu X** dan **lebar di sumbu Y**,
  seperti alat lain; model sumber dirotasi 90° sebelum ekspor.

## Sumber suara Angklung

- **Internet Archive — “Angklung Sound”** oleh Freddie I. Hofman (2005),
  lisensi **Public Domain Mark 1.0**:
  `https://archive.org/details/angklung_Sdo1`
- Delapan berkas: `sdo`, `sre`, `smi`, `sfa`, `ssol`, `sla`, `ssi`, `sdo1`
  (do rendah → do tinggi), mono/stereo 44,1 kHz, durasi ±0,75–1,02 detik.
- Pemrosesan mengikuti pola F-04: potong, mono 44,1 kHz, normalisasi, fade-out,
  OGG < 300 KB. Atribusi dicatat di `NOTICE.md`, `CREDITS.md`, dan overlay
  Kredit & Lisensi (F-09).
- Alternatif sintesis: **AngklungFM** oleh Joshua J. Damanik (MIT) dapat dipakai
  sebagai cadangan bila sampel tidak memadai; bukan sumber utama.
- **AngklungBeats** tidak punya berkas lisensi dan sampelnya tidak disertakan;
  jangan memakai asetnya. Repo itu hanya acuan ide, bukan sumber legal.

## Success criteria

- **SC-001**: Katalog menampilkan 8 alat; kedua alat baru bisa dipilih.
- **SC-002**: Angklung memainkan 8 nada berbeda; tap nada/model berbunyi.
- **SC-003**: Talempong tampil berwarna dan menunjukkan pesan audio belum
  tersedia; tidak ada crash.
- **SC-004**: Koleksi 8 alat menampilkan badge yang benar; Angklung
  “dimainkan”, Talempong “dilihat”.
- **SC-005**: Status koleksi bertahan setelah aplikasi ditutup.
- **SC-006**: Info kedua alat memuat empat topik dan kredit sumber.
- **SC-007**: Di Tab S9 dan HP landscape, katalog 3×2 + next/previous
  menjangkau 8 alat; koleksi 8 alat bisa digulir tanpa kartu terpotong.
- **SC-008**: Enam alat lama tetap berfungsi (audio, kontrol, Info, volume).
- **SC-009**: Aset baru memenuhi batas ukuran dan lisensinya tercatat.
- **SC-010**: Tidak ada teks aplikasi yang menyebut cakupan “gamelan”; layar
  koleksi menyebut “delapan alat musik tradisional”.

## Non-goals

- Audio Talempong pada MVP (ditunda sampai sampel ditemukan).
- Simulasi fisika tabung bambu atau getaran real-time.
- Deteksi goyangan perangkat (akselerometer) sebagai kontrol utama.
- Remodel Angklung menjadi 8 unit fisik; model 3 unit + note bar 8 nada dipilih.
- Ansambel multiplayer atau Angklung interaktif antarperangkat.
- Menambah tangga nada/oktaf baru.
- Menghapus istilah “gamelan” dari kartu budaya alat Jawa; istilah itu tetap
  benar sebagai konteks.
- Mengubah model enam alat lama.
- Animasi pukulan Talempong dari animasi bawaan berkas model.

## Assumptions

- Model Angklung tetap 3 unit; kontrol 8 nada menjadi representasi musikal.
- Talempong dianggap “sudah dilihat” saat model berhasil tampil di marker,
  bukan saat diketuk.
- Label nada Angklung memakai angka `1–7` dan `1'` agar konsisten dengan alat
  lain; kartu Info menjelaskan do–re–mi.
- Warna Talempong memakai palet perunggu + kayu gelap + aksen emas.
- Skala Angklung 0,5 m; **Talempong 0,3 m** (sama seperti Slenthem/Kendang)
  karena 0,5 m terasa terlalu besar di layar HP.
- Model dibuat **dari nol** oleh tim: **Talempong — Ahmad Fadhil Fanani**,
  **Angklung — Muhamad Ardyan Yulianto**. Keduanya dirilis dengan lisensi
  **CC BY 4.0**. Tutorial YouTube **CGNTM**
  (`https://www.youtube.com/@cgntm6891`) hanya referensi teknik, bukan pemegang
  hak model; tidak ada berkas tutorial yang dipakai langsung.
- Berkas `.blend1` adalah cadangan; saat implementasi gunakan berkas `.blend`
  asli bila tersedia.
- “Alat musik tradisional” adalah istilah payung; “gamelan” tetap dipakai di
  kartu budaya alat Jawa.

## Open questions

- Tidak ada; channel referensi sudah dicatat (CGNTM).
- Apakah Talempong akan diberi audio pada iterasi berikutnya; jika ya, sumber
  sampel perlu dicari terpisah.

## Checklist

- [x] Tidak ada nama teknologi/library di acceptance criteria
- [x] Setiap acceptance scenario bisa diamati dari luar
- [x] Setiap FR punya cara verifikasi
- [x] Non-goals eksplisit
- [x] Sumber suara dan lisensi tercatat
- [x] Arah warna Talempong dan referensi tercatat
- [x] Keputusan model Angklung vs 8 nada tercatat
