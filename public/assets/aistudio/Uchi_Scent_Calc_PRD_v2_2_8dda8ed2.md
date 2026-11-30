# Uchi Scent Calc — PRD v2.2 (Siap Tempel ke Google AI Studio)

*Kalkulator Racik & Harga Parfum · Mobile-first React PWA · Revisi dari PRD v2.1: Mix bibit dengan harga berbeda, pelarut Alkohol atau Absolut (tanpa Campuran), UI satu layar yang lebih padat dan profesional*

**PERINTAH UTAMA UNTUK AI:** Bangun aplikasi web mobile-first interaktif bernama **Uchi Scent Calc — Kalkulator Racik & Harga Parfum** sebagai **satu file React** (`App.tsx`, default export) dengan TypeScript, Tailwind CSS, `motion/react`, dan `lucide-react`. Tulis kode lengkap dan siap jalan: tanpa placeholder, tanpa TODO, tanpa bagian yang dipotong. Semua angka harus berasal dari fungsi murni pada bagian 6–9; jangan membuat rumus sendiri dan jangan mengubah aturan pembulatan. **Aplikasi harus pas satu layar HP, tanpa scroll sama sekali, tanpa area kosong yang menumpuk, dan tetap nyaman dipakai satu tangan (bagian 4).**

## 0. Ringkasan Perubahan dari v2.1

| # | Perubahan | Dampak pada PRD |
| --- | --- | --- |
| 1 | **Mix bibit.** Satu racikan boleh berisi sampai **3 bibit (A, B, C)**, masing-masing dengan **harga per ml sendiri** dan **bagian** (rasio antar-bibit). Contoh: A Rp3.500 : B Rp5.000 = 1 : 1. | Bagian 1, 5, 6, 7, 8, 10, 13 |
| 2 | **Pelarut = Alkohol atau Absolut, dipilih salah satu.** Alkohol tidak bisa dicampur dengan Absolut, jadi opsi **Campuran** dan **Porsi Absolut** dihapus. Default **Alkohol**. | Bagian 1, 5, 6, 10, 13 |
| 3 | **UI lebih padat dan profesional.** Satu panel kaca dengan pemisah tipis, label di dalam atau di kiri kontrol (tanpa baris caption), sisa tinggi layar dibagi rata antar-baris, Rasio dan Persen mendapat pills cepat. Tidak ada lagi ruang kosong besar di tengah panel. | Bagian 3, 4 |
| 4 | **Mesin hitung** menerima daftar bibit, membagi ml bibit ke tiap bibit dalam kelipatan 0,5 ml, lalu menyesuaikan total ml bibit agar pembulatan sekecil mungkin. Untuk bibit tunggal hasilnya identik dengan v2.1. | Bagian 6 |
| 5 | Tabel Cepat tetap **bibit tunggal**; Mix tidak ikut dihitung di tabel. | Bagian 9 |
| 6 | Uji penerimaan ditulis ulang (35 kasus, semua angka sudah diverifikasi dengan kode). | Bagian 13 |

**Tidak berubah:** harga akhir selalu kelipatan Rp5.000; semua ml kelipatan 0,5; Pembulatan ditampilkan apa adanya; tiga tab Takaran · Anggaran · Tabel Cepat; Harga Bahan (Absolut Rp700/ml, Alkohol Rp0/ml, bisa diubah).

## 1. Ringkasan Produk

- **Masalah:** peracik/kasir toko parfum isi ulang menghitung takaran bibit, pelarut, dan harga secara manual di tengah antrean pelanggan, sehingga lambat, rawan salah hitung, dan sering menghasilkan harga “tanggung”. Pesanan **mix beberapa bibit dengan harga berbeda** makin menyulitkan hitungan manual.
- **Solusi:** kalkulator real-time (tanpa tombol Hitung, tanpa reload) dengan 3 mode: takaran standar/rasio/persen, anggaran uang pelanggan, dan tabel cepat. Harga akhir selalu bulat.
- **Pengguna utama:** kasir/peracik yang bekerja satu tangan di konter. Semua kontrol harus nyaman di jempol.
- **Platform:** web mobile-first dan PWA-ready untuk Chrome Android. Di HP, aplikasi memenuhi seluruh layar (`100dvh`) dan **tidak pernah di-scroll**. Di desktop, tampilkan frame ponsel (lebar maks. 430 px, tinggi `min(100dvh, 900px)`, sudut membulat, bayangan lembut) di tengah layar.
- **Bahasa & format:** UI Bahasa Indonesia. Rupiah memakai `Intl.NumberFormat('id-ID')` (contoh `Rp105.000`); ml memakai koma desimal (contoh `11,5 ml`), maksimal 2 desimal, tanpa nol berlebih; persentase 1 desimal (contoh `31,7%`, `30%`).
- **Di luar lingkup:** backend, login, stok, riwayat transaksi, pembayaran, bahasa lain, **nama/aroma bibit** (bibit hanya dibedakan lewat huruf A, B, C).

**Istilah:**
- *Bibit* = konsentrat parfum, dihargai per ml. Satu racikan punya 1–3 bibit (slot **A**, **B**, **C**).
- *Bagian* = bobot tiap bibit di dalam campuran bibit (bilangan bulat 1–99). Bibit A bagian 1 dan B bagian 1 berarti 1 : 1.
- *Harga rata-rata bibit* = Σ(harga × bagian) ÷ Σ(bagian). Dipakai untuk menaksir total ml bibit.
- *Pelarut* = **Alkohol atau Absolut** (pilih salah satu). Absolut default **Rp700/ml**, Alkohol default **Rp0/ml**, keduanya bisa diubah.
- *Rasio a : b* = bibit (total) : pelarut.
- *Harga akhir* = harga bulat yang ditagih ke pelanggan.
- *Pembulatan* = selisih antara harga akhir dan nilai bahan; bisa plus atau minus.

## 2. Aturan Teknis

- **Dependensi hanya:** `react`, `motion` (`import { motion, AnimatePresence, LayoutGroup, useReducedMotion } from 'motion/react'`), dan `lucide-react`. Tailwind untuk styling; CSS khusus (keyframes, variabel) boleh di tag `<style>` dalam komponen. **Lenis tidak dipakai** karena tidak ada scroll.
- **Arsitektur:** semua perhitungan berupa fungsi murni di bagian atas file (`roundHalf`, `snapBibit`, `snapHarga`, `floorHarga`, `hargaRata`, `bagiBibit`, `hargaMinimal`, `rakit`, `selesaikan`, `calcMode1`, `calcMode2`, `targetPreset`, `buildMatrix`, `estimasiKualitas`, `formatRp`, `formatMl`), terpisah dari UI. Hasil diturunkan dengan `useMemo` dari input; jangan menyimpan hasil ganda di state.
- **Motion:** kartu masuk berurutan dengan spring `stiffness: 320, damping: 28` (jeda 0,06 dtk); `layoutId` untuk garis tab aktif dan pill terpilih; `whileTap={{ scale: 0.97 }}`. Pergantian tab memakai crossfade 150 ms. Slot bibit B/C berganti antara baris kosong (ghost) dan baris aktif dengan crossfade 150 ms. **Animasi tidak boleh mengubah tinggi elemen** (tidak ada layout shift). Hormati `useReducedMotion`.
- **Viewport:** `<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover, interactive-widget=resizes-visual">` agar tata letak tidak menyusut saat keyboard muncul. `html, body, #root { height: 100%; overflow: hidden; overscroll-behavior: none; }`, `touch-action: manipulation`, `-webkit-tap-highlight-color: transparent`, `theme-color` `#060B19`.
- **Font:** Google Fonts dengan fallback sistem — Plus Jakarta Sans (UI) dan JetBrains Mono (angka). Seluruh angka memakai `font-variant-numeric: tabular-nums`.
- **Clipboard:** `navigator.clipboard.writeText` dengan fallback `textarea` + `document.execCommand('copy')`, karena pratinjau AI Studio berjalan di dalam iframe dan izin clipboard dapat ditolak.
- **Penyimpanan opsional:** simpan input terakhir (termasuk slot bibit dan pelarut) dan Harga Bahan ke `localStorage` di dalam try/catch; aplikasi tetap harus jalan jika penyimpanan ditolak.

## 3. Arah Desain — Tactile Dark-Glass Telemetry (Anti-Slop)

Hindari kalkulator generik. Hierarki dibangun dari ukuran angka, kontras, dan ruang yang terbagi rata, bukan dari dekorasi. Dilarang: gradien ungu, kotak abu datar, ikon dekoratif berlebihan, bayangan tebal, ruang kosong besar.

| Token | Nilai |
| --- | --- |
| Canvas | `#060B19` → `#0A1128`, radial glow cyan 8–12% di kiri atas |
| Kartu / panel | `rgba(16,26,52,0.72)`, `backdrop-blur-xl`, border 1 px `rgba(56,189,248,0.18)`, inner top highlight `inset 0 1px 0 rgba(255,255,255,0.06)` |
| Permukaan input | `rgba(6,11,25,0.55)`, border 1 px `rgba(56,189,248,0.16)`; fokus: ring cyan 1,5 px |
| Pemisah antar-bagian | garis 1 px `rgba(56,189,248,0.10)` |
| Aksen | gradasi `#00D2FF` → `#0066FF` (tab aktif, pill terpilih, angka utama, tombol) |
| Bibit A · B · C | **A** `#00D2FF` (cyan) · **B** `#2DD4BF` (teal) · **C** `#E8C170` (champagne). Warna dipakai untuk titik, lencana huruf, dan segmen gauge; huruf A/B/C selalu ikut tampil agar tidak bergantung pada warna |
| Pelarut | Absolut `#4F78B8` · Alkohol `#9DB8D9` pada opasitas 0,6 |
| Semantik | Emerald `#10B981` valid · Amber `#F59E0B` peringatan ringan · Rose `#F43F5E` error |
| Teks | primer `#E6EDF7` · sekunder `#8FA3C4` · redup `#5C7099` |
| Radius | panel 20 px · kontrol 12 px · pill penuh |
| Skala huruf | judul app 16/600 · label kecil 10 px kapital, letter-spacing 0,08em, warna redup · teks kontrol 13–14 px · input 16 px (mono) · stat 12 px (mono) · angka Total `clamp(26px, 4.2dvh, 40px)` |
| Grid jarak | kelipatan 4 px |

**Prinsip tampilan profesional:**
1. Satu panel kaca dengan **pemisah garis tipis** antar-bagian, bukan kartu yang ditumpuk.
2. **Label kecil di kiri baris** atau di dalam kotak (floating), bukan baris caption terpisah.
3. Semua angka mono dan rata kanan/tengah; satu aksen cyan; warna lain hanya untuk makna (bibit, pelarut, status).
4. Kepadatan merata: tinggi kontrol seragam, jarak antar-baris seragam.

**Gradient Shift Button:** background gradasi dengan `background-size: 200% 200%`; `background-position` bergeser mulus (500 ms) saat hover dan saat ditekan, `whileTap` scale 0.97, glow lembut cyan. Tombol sekunder berupa outline kaca dengan perilaku sama.

**Kartu:** muncul berurutan (stagger), efek border luminosity + subtle lift saat hover/sentuh (tanpa mengubah tinggi).

## 4. Layout Satu Layar Tanpa Scroll (WAJIB)

### 4.1 Aturan keras

- **Tidak ada gulir vertikal maupun horizontal di mana pun**: halaman, panel, tabel, maupun sheet. Dilarang memakai `overflow: auto` atau `overflow: scroll` pada elemen apa pun; root memakai `overflow: hidden`.
- Tinggi root `100dvh` (fallback `100vh`), lebar penuh layar HP (maks. 430 px pada frame desktop), padding `env(safe-area-inset-*)`.
- **Semua ukuran vertikal diturunkan dari tinggi layar nyata** (`dvh`, `clamp()`, `fr`), bukan angka tetap per perangkat, sehingga otomatis menyesuaikan semua tipe HP (contoh 320×568, 360×640, 360×780, 390×844, 412×915, 430×932). Dua variabel dasar: `--r: clamp(32px, 4.6dvh, 44px)` (tinggi kontrol) dan `--g: clamp(4px, 0.9dvh, 10px)` (jarak antar-baris, minimum).
- Konten yang tidak muat **tidak boleh dipotong atau digulir**; aplikasi memakai tier kepadatan (4.3).
- Tidak ada baris yang muncul atau hilang yang menggeser tata letak. Yang tetap menempati ruangnya saat nonaktif: slot bibit B dan C (tampil sebagai baris kosong redup), Harga Botol saat Isi Ulang, stepper Bagian saat bibit tunggal, area rincian harga (selalu setinggi 2 baris). Jumlah kotak stat di Result Card boleh berubah, tetapi tingginya tetap.

### 4.2 Kerangka

```
Root (grid, tinggi 100dvh):  auto  |  auto  |  minmax(0, 1fr)  |  auto
 ├─ Header      : nama app · ikon Harga Bahan · ikon Reset
 ├─ Result Card : hasil langsung (bagian 10), selalu terlihat
 ├─ Panel Input : satu panel kaca, isi sesuai tab aktif (4.4), overflow hidden
 └─ Tab Bar     : Takaran · Anggaran · Tabel Cepat (bottom navigation, ramah jempol)
```

Sketsa tab Takaran pada tier L (Mix 2 bibit aktif):

```
┌────────────────────────────────────────────┐
│ ◉ Uchi Scent Calc                  [⚙] [↻] │  Header
├────────────────────────────────────────────┤
│ (gauge)  TOTAL BAYAR                       │
│  31%     Rp100.000                         │
│ BIBIT    [●A 8 ml][●B 7,5 ml][●Abs 34,5 ml]│  Result Card
│ Bibit Rp65.500 · Absolut Rp24.150 · Botol  │
│ Rp10.000 · Pembulatan +Rp350               │
│ ✓ Muat di botol · Estimasi Low (31%)       │
│ [        Salin Rincian Racikan           ] │
├────────────────────────────────────────────┤
│ [Isi Ulang | Botol Baru]  [Harga Botol   ] │ R1
│ (A) [Rp 3.500 /ml    ]  [−][ 1 ][+]  50%   │ R2  slot bibit
│ (B) [Rp 5.000 /ml    ]  [−][ 1 ][+]  50% ×│ R3
│ (+) Tambah Bibit C (mix)                   │ R4  baris kosong
│ [2rb][2,5rb][3rb][3,5rb][5rb][8rb]         │ R5  pills harga
│ UKURAN  [15][20][30][50][100][Manual]      │ R6
│ PELARUT [Alkohol·Rp0/ml | Absolut·Rp700/ml]✎│ R7
│ [        Preset | Rasio | %              ] │ R8
│ [   Low   ][  Medium  ][   High   ]        │ R9  area metode
├────────────────────────────────────────────┤
│   Takaran        Anggaran     Tabel Cepat  │  Tab Bar
└────────────────────────────────────────────┘
```

### 4.3 Tier kepadatan (berdasarkan tinggi viewport nyata, bukan tinggi layar fisik)

| Tier | Tinggi | Contoh | Header | Result Card | Tinggi kontrol dan slot bibit | Tombol Salin |
| --- | --- | --- | --- | --- | --- | --- |
| XS | ≤ 600 px | 320×568 | 32 px, tanpa subjudul | gauge diganti bar segmen setebal 8 px | 32 px | ikon kompak di baris status |
| S | 601–700 px | 360×640 | 36 px, tanpa subjudul | gauge 64 px | 34 px | tombol kompak di baris status |
| M | 701–820 px | 360×760, 375×812, 360×780 | 44 px | gauge 80–88 px | 36–40 px | tombol penuh lebar, tinggi 40 px |
| L | > 820 px | 390×844, 412×915, 430×932 | 48 px | gauge 96–112 px | 40–44 px | tombol penuh lebar, tinggi 44 px |

Di dalam satu tier, ukuran tetap lentur lewat `--r` dan `--g` (4.1). Tinggi visual kontrol boleh 32–40 px pada XS–M asalkan **area sentuh tetap ≥ 44 px** bila tidak bertumpuk dengan kontrol tetangga (perluas dengan padding transparan atau pseudo-element); pada slot bibit dan pills yang berdempetan vertikal, area sentuh boleh sama dengan tinggi visual (minimal 32 px). Tabel Cepat boleh 40 px per sel pada tier XS.

### 4.4 Isi Panel Input per tab (urutan baris dari atas)

Panel adalah satu kolom flex `justify-content: space-between` (4.7). Label kecil memakai pola **label kiri** (teks 10 px kapital, lebar tetap 44 px) atau **floating label** di dalam kotak.

**Tab Takaran (Mode 1)**
1. `[Jenis Transaksi]` (≈55%) + `[Harga Botol]` (≈45%).
2. Slot Bibit A (anatomi baris di bagian 5, butir 2).
3. Slot Bibit B (aktif, atau baris kosong “+ Tambah Bibit B (mix)”).
4. Slot Bibit C (aktif, atau baris kosong; baris kosong C tidak bisa ditambah sebelum B aktif).
5. Pills Harga Bibit (mengisi harga slot terpilih).
6. Label `UKURAN` + pills `15 · 20 · 30 · 50 · 100 · Manual`.
7. Label `PELARUT` + segmented `Alkohol · Rp0/ml | Absolut · Rp700/ml` + tombol ✎ (membuka Harga Bahan).
8. Segmented Metode `Preset | Rasio | %` (penuh lebar).
9. Area metode (mengisi sisa tinggi, `flex: 1`): Preset → 3 kartu Low/Medium/High yang meregang; Rasio → dua input `Bibit : Pelarut` + pills cepat; Persen → satu input % + pills cepat.

**Tab Anggaran (Mode 2)**
1. `[Jenis Transaksi]` + `[Harga Botol]`.
2–4. Slot Bibit A, B, C (sama seperti Takaran).
5. Pills Harga Bibit.
6. Input **Uang Pelanggan** (penuh lebar, angka besar mono).
7. Pills Uang Pelanggan.
8. `UKURAN` + pills.
9. `PELARUT` + segmented + ✎.

**Tab Tabel Cepat (Mode 3)**
1. Chip ringkasan pengaturan (read-only, mis. `Isi Ulang · 30 ml · Alkohol · Bibit tunggal`); mengetuknya membuka tab Anggaran. Bila Mix aktif, chip kedua berwarna amber: `Mix tidak dipakai di tabel`.
2. Tabel 7 × 7 (1 baris header + 6 baris harga bibit; 1 kolom header + 6 kolom uang) yang mengisi sisa tinggi panel (`grid-template-rows: auto repeat(7, minmax(0, 1fr))`).

**Pills cepat pada area metode (Tab Takaran):**
- Rasio: `1 : 4 · 1 : 2 · 1 : 1 · 2 : 1 · 3 : 7 · 7 : 3` (bibit : pelarut). Input dan pill saling sinkron.
- Persen: `20% · 30% · 40% · 50% · 60% · 70%`.

### 4.5 Result Card kompak

Grid dua kolom. Kiri: gauge (bar segmen pada tier XS). Kanan: label `TOTAL BAYAR`, angka besar, dan **satu baris kotak stat** (titik warna + ml): satu kotak untuk **setiap bibit aktif** dan satu kotak **Pelarut** (berlabel `Absolut` atau `Alkohol`). Bibit tunggal: kotak `Bibit` + kotak pelarut. Mix: `Bibit A`, `Bibit B`, (`Bibit C`), lalu pelarut. Kotak berbagi lebar sama rata; bibit yang kebagian 0 ml tampil redup. Di bawahnya **rincian harga** setinggi tetap 2 baris (11–12 px): `Bibit Rp… · Absolut Rp… · Botol Rp… · Pembulatan ±Rp…`. Label pelarut mengikuti pilihan (`Absolut Rp…` selalu tampil; `Alkohol Rp…` hanya bila harga Alkohol > 0); tambah `Kembalian Rp…` di Mode 2 bila > 0. Lalu **satu baris status** (bagian 10) dan tombol Salin sesuai tier (4.3). Detail lain dihapus, bukan digulir.

### 4.6 Self-check layout (mode dev)

Setelah render dan setiap `resize`, jalankan `console.warn` bila ada elemen root, panel, atau tabel yang `scrollHeight > clientHeight + 1` atau `scrollWidth > clientWidth + 1`.

### 4.7 Distribusi ruang (anti-ruang-kosong)

- Panel Input memakai `display: flex; flex-direction: column; justify-content: space-between`. Sisa tinggi layar dibagi rata sebagai jarak antar-baris (maksimum `clamp(8px, 3.2dvh, 28px)` per jarak), bukan menumpuk di satu tempat.
- Jika masih ada sisa setelah jarak maksimum, Area Metode (Takaran), Input Uang (Anggaran), atau tabel (Tabel Cepat) yang meregang, dengan isinya diposisikan di tengah.
- Pemisah garis 1 px muncul di antara kelompok: (R1) · (slot + pills harga) · (ukuran + pelarut) · (metode). Tidak ada bingkai tambahan.
- Pada tier XS–S, jarak antar-baris turun ke `var(--g)` dan pemisah garis disembunyikan.

## 5. Input Global (Tersedia di Tab Takaran dan Anggaran)

1. **Jenis Transaksi** (segmented toggle dengan `layoutId`): `Isi Ulang` → `hargaBotol = 0` dan field Harga Botol nonaktif menampilkan `Rp 0`; `Botol Baru` → field aktif, default `10000`, bebas diketik.

2. **Bibit (1–3 slot, tiap bibit harga sendiri).**
   - Slot **A** selalu aktif dan tidak bisa dihapus. Slot **B** dan **C** awalnya baris kosong bertuliskan `+ Tambah Bibit B (mix)` / `+ Tambah Bibit C (mix)`. Mengetuknya mengaktifkan slot dengan **harga = harga slot A** dan **bagian = 1**, lalu slot itu menjadi slot terpilih. Slot C baru bisa ditambah setelah B aktif.
   - **Anatomi baris slot aktif** (satu baris, tinggi `--r`): `[lencana huruf A/B/C berwarna]` · `[input Harga/ml]` · `[stepper Bagian: − angka +]` · `[persen dari bibit]` · `[× hapus]` (hanya B dan C). Contoh: `(B) [Rp 5.000 /ml] [−][ 1 ][+]  50%  ×`.
   - **Harga/ml:** input Rupiah (default slot A `3000`). Mengetuk lencana atau mengetik di input menjadikan slot itu **slot terpilih** (border cyan, lencana terisi).
   - **Bagian:** bilangan bulat 1–99, tombol − dan + serta angka tengah yang bisa diketik. Kosong dianggap 1. Persen yang tampil = `bagian ÷ Σbagian × 100` (1 desimal).
   - **Bibit tunggal (hanya A aktif):** stepper Bagian tampil redup dan nonaktif, persen tampil `100%`.
   - **Hapus slot:** tombol × pada B atau C. Bila B dihapus saat C aktif, C pindah menjadi B (lengkap dengan harga dan bagiannya) dan slot terpilih menyesuaikan.
   - **Pills Harga Bibit** (`2rb · 2,5rb · 3rb · 3,5rb · 5rb · 8rb`, nilai 2.000 · 2.500 · 3.000 · 3.500 · 5.000 · 8.000) mengisi **harga slot terpilih**; pill yang nilainya sama dengan harga slot terpilih tampil terpilih.
   - **Maksimum 3 bibit** (konstanta `MAKS_BIBIT`).

3. **Ukuran Botol (ml):** pills `15 · 20 · 30 · 50 · 100 · Manual`. Default `30`. Pill **Manual** berubah menjadi input ml inline di tempat yang sama (tanpa menambah baris). Nilai manual dibulatkan ke kelipatan 0,5 dengan `roundHalf`; rentang 0,5–1.000.

4. **Pelarut (pilih salah satu):** segmented dua opsi `Alkohol | Absolut`, default **Alkohol**. Tiap opsi menampilkan harga aktifnya di dalam segmen (`Alkohol · Rp0/ml`, `Absolut · Rp700/ml`). **Tidak ada opsi Campuran dan tidak ada porsi**: seluruh pelarut dalam racikan memakai satu jenis. Harga pelarut yang dipakai mesin: `hPelarut = jenis === 'absolut' ? hargaAbsolut : hargaAlkohol`. Tombol ✎ di ujung baris membuka Harga Bahan.

5. **Harga Bahan (bottom sheet):** dibuka dari tombol ✎ pada baris Pelarut atau ikon di header. Berisi dua input — **Harga Absolut per ml** (default `700`) dan **Harga Alkohol per ml** (default `0`) — tombol `Selesai`, dan tautan `Kembalikan default`. Sheet menutupi layar sebagian (tinggi ≤ 45dvh), tanpa scroll, bisa ditutup dengan ketuk latar atau Esc. Nilai disimpan ke `localStorage` dan **tidak ikut direset** oleh tombol Reset.

**Perilaku input:** input Rupiah hanya menerima digit dan menampilkan pemisah ribuan titik saat mengetik (`10.000`); input ml menerima koma atau titik sebagai desimal. Kosong dianggap belum diisi (bukan `NaN`). Batas: Rupiah ≤ 100.000.000, ml ≤ 1.000. Pill yang nilainya sama dengan input aktif tampil terpilih; mengetik nilai lain melepas pilihan pill. Gunakan `inputMode` numerik/desimal dan ukuran font input minimal 16 px.

## 6. Mesin Hitung & Aturan Pembulatan (Inti Aplikasi)

### 6.1 Prinsip

1. **Harga akhir selalu kelipatan Rp5.000.** Tidak ada harga tanggung.
2. **Yang disesuaikan hanya ml bibit.** Total ml bibit selalu kelipatan 0,5 ml. Pelarut mengisi sisa ukuran botol, sehingga `Σbibit + pelarut = ukuran botol`.
3. **Mix:** total ml bibit dibagi ke tiap bibit menurut **bagian**, tiap bibit kelipatan 0,5 ml, dengan metode **sisa terbesar** (`bagiBibit`). Jumlahnya selalu persis sama dengan total ml bibit.
4. **Taksiran awal** total ml bibit dihitung dari **harga rata-rata bibit**. Karena pembagian per bibit dibulatkan ke 0,5 ml, mesin menguji juga total ml bibit di sekitar taksiran (±0,5 dan ±1 ml) dan memilih yang **selisih harganya (Pembulatan) paling kecil**. Untuk **bibit tunggal** hasilnya selalu sama dengan taksiran terdekat (identik dengan v2.1).
5. Selisih antara harga akhir dan nilai bahan ditampilkan apa adanya sebagai **Pembulatan** (plus atau minus). Tidak pernah disembunyikan.
6. Contoh acuan: botol Rp10.000, bibit Rp3.500/ml, uang Rp50.000, pelarut Alkohol. Dana bibit Rp40.000 ÷ Rp3.500 = 11,43 ml → **11,5 ml**. Total tetap **Rp50.000** (bukan Rp48.500), pembulatan −Rp250.

### 6.2 Konfigurasi & helper (salin persis)

```ts
// ===== KONFIGURASI: satu-satunya tempat mengubah aturan =====
const KELIPATAN_HARGA = 5000;                       // harga akhir selalu kelipatan ini
const ARAH: 'terdekat' | 'atas' = 'terdekat';       // arah pembulatan harga (Mode 1) dan ml bibit
const STEP_ML = 0.5;                                // semua ml selalu kelipatan ini
const MAKS_BIBIT = 3;                               // slot bibit A, B, C
const MAKS_BAGIAN = 99;
const HARGA_BAHAN_DEFAULT = { absolut: 700, alkohol: 0 }; // Rp per ml
const EPS = 1e-9;

const roundHalf  = (x: number) => Math.round(x * 2 + EPS) / 2;   // terdekat, kelipatan 0,5
const snap = (x: number, step: number) =>
  (ARAH === 'atas' ? Math.ceil(x / step - EPS) : Math.round(x / step + EPS)) * step;
const snapBibit  = (x: number) => snap(x, STEP_ML);
const snapHarga  = (x: number) => snap(x, KELIPATAN_HARGA);
const floorHarga = (x: number) => Math.floor(x / KELIPATAN_HARGA + EPS) * KELIPATAN_HARGA;
```

### 6.3 Fungsi inti `selesaikan` (dipakai semua mode)

```ts
type Bibit = { harga: number; bagian: number };   // harga Rp/ml; bagian 1..MAKS_BAGIAN
type Ctx = {
  botol: number;     // 0 bila Isi Ulang
  bibit: Bibit[];    // 1..MAKS_BIBIT slot aktif, urut A, B, C
  hPelarut: number;  // Rp per ml pelarut terpilih (Absolut atau Alkohol)
  ukuran: number;    // ml, kelipatan 0,5
};

type Gagal = 'input' | 'harga_pelarut' | 'kurang' | 'nol' | 'penuh';
type Hasil =
  | { ok: false; kode: Gagal; minimal?: number; slot?: number }  // slot = indeks bibit yang harganya kosong
  | { ok: true; bibit: number; perBibit: { ml: number; rp: number }[]; pelarut: number; persen: number;
      rpBibit: number; rpPelarut: number; rpBotol: number; pembulatan: number; total: number };

const hargaRata = (b: Bibit[]) =>
  b.reduce((s, k) => s + k.harga * k.bagian, 0) / b.reduce((s, k) => s + k.bagian, 0);

// Bagi total ml bibit x ke tiap bibit menurut bagian; tiap hasil kelipatan STEP_ML, jumlah = x persis.
// Metode sisa terbesar; seri → bagian lebih besar dulu, lalu urutan slot (A, B, C).
function bagiBibit(x: number, bibit: Bibit[]): number[] {
  const unit = Math.round(x / STEP_ML);                       // jumlah satuan 0,5 ml (bilangan bulat)
  const W = bibit.reduce((s, b) => s + b.bagian, 0);
  const lantai = bibit.map(b => Math.floor((unit * b.bagian) / W));
  const pecahan = bibit.map(b => (unit * b.bagian) % W);      // sisa pecahan, bilangan bulat
  let sisa = unit - lantai.reduce((a, b) => a + b, 0);
  const urut = bibit.map((_, i) => i).sort((i, j) =>
    pecahan[j] - pecahan[i] || bibit[j].bagian - bibit[i].bagian || i - j);
  for (let k = 0; sisa > 0; k++, sisa--) lantai[urut[k]]++;
  return lantai.map(u => u * STEP_ML);
}

// Harga bulat terkecil (kelipatan KELIPATAN_HARGA) yang menghasilkan >= 0,5 ml bibit
function hargaMinimal(c: Ctx): number {
  const hr = hargaRata(c.bibit);
  let P = Math.max(KELIPATAN_HARGA,
    Math.ceil((c.botol + c.ukuran * c.hPelarut) / KELIPATAN_HARGA - EPS) * KELIPATAN_HARGA);
  while (snapBibit((P - c.botol - c.ukuran * c.hPelarut) / (hr - c.hPelarut)) < STEP_ML && P < 1e8)
    P += KELIPATAN_HARGA;
  return P;
}

// Susun hasil lengkap untuk total ml bibit x dan harga akhir P
function rakit(x: number, P: number, c: Ctx): Extract<Hasil, { ok: true }> {
  const ml = bagiBibit(x, c.bibit);
  const rp = ml.map((m, i) => Math.round(m * c.bibit[i].harga));
  const rpBibit = rp.reduce((a, b) => a + b, 0);
  const pelarut = c.ukuran - x;
  const rpPelarut = Math.round(pelarut * c.hPelarut);
  return {
    ok: true, bibit: x, perBibit: ml.map((m, i) => ({ ml: m, rp: rp[i] })), pelarut,
    persen: (x / c.ukuran) * 100, rpBibit, rpPelarut, rpBotol: c.botol,
    pembulatan: P - (c.botol + rpBibit + rpPelarut), total: P,
  };
}

// P = harga akhir (sudah kelipatan KELIPATAN_HARGA). jepit = true hanya untuk Mode 1.
function selesaikan(P: number, c: Ctx, jepit = false): Hasil {
  if (!(c.ukuran > 0)) return { ok: false, kode: 'input' };
  const kosong = c.bibit.findIndex(b => !(b.harga > 0));
  if (kosong >= 0) return { ok: false, kode: 'input', slot: kosong };
  const hr = hargaRata(c.bibit);
  if (hr <= c.hPelarut) return { ok: false, kode: 'harga_pelarut' };

  const dana = P - c.botol - c.ukuran * c.hPelarut;   // dana untuk bibit setelah botol + pelarut penuh
  let x0 = snapBibit(dana / (hr - c.hPelarut));       // taksiran: tiap 1 ml bibit menggantikan 1 ml pelarut
  if (jepit) x0 = Math.min(c.ukuran, Math.max(0, x0));
  else {
    if (x0 > c.ukuran) return { ok: false, kode: 'penuh' };
    if (x0 <= 0) return { ok: false, kode: dana < 0 ? 'kurang' : 'nol', minimal: hargaMinimal(c) };
  }

  // Penyesuaian: uji taksiran dan tetangganya, pilih |Pembulatan| terkecil (seri → urutan uji)
  const bawah = jepit ? 0 : STEP_ML;
  let terbaik: Extract<Hasil, { ok: true }> | null = null;
  for (const d of [0, 0.5, -0.5, 1, -1]) {
    const x = x0 + d;
    if (x < bawah - EPS || x > c.ukuran + EPS) continue;
    const r = rakit(x, P, c);
    if (!terbaik || Math.abs(r.pembulatan) < Math.abs(terbaik.pembulatan)) terbaik = r;
  }
  return terbaik!;
}
```

### 6.4 Estimasi kualitas (Mode 2, 3, dan label bantu)

`persen` (total semua bibit ÷ ukuran) `≤ 41,66` → **Low**; `41,67–58,33` → **Medium**; `> 58,33` → **High**. Selalu beri label “estimasi”, bukan standar baku.

## 7. MODE 1 — Takaran Standar, Rasio, Persentase (Ukuran Botol → Harga)

Sub-pilihan metode (segmented): **Preset · Rasio · %**. Metode hanya menentukan **target total ml bibit** (`target`); hasil akhir selalu melalui `calcMode1`. Pada Mix, target adalah **jumlah semua bibit**, lalu dibagi ke tiap bibit menurut Bagian.

```ts
function calcMode1(c: Ctx, target: number): Hasil {
  // nilai bahan menurut takaran target (memakai harga rata-rata bibit), lalu harga dibulatkan;
  // total ml bibit disesuaikan ke harga bulat itu
  const mentah = c.botol + target * hargaRata(c.bibit) + (c.ukuran - target) * c.hPelarut;
  return selesaikan(snapHarga(mentah), c, true);
}
```

**A. Preset Kualitas.** Simpan dalam satu objek konfigurasi `PRESET_TABLE`. Tiap kartu preset menampilkan pratinjau langsung dari `calcMode1` (total ml bibit akhir dan harga akhir), contoh `Low · 10,5 ml · Rp45.000`.

| Ukuran | Low (1 : 2 · 33,3%) | Medium (1 : 1 · 50%) | High (2 : 1 · Premium) |
| --- | --- | --- | --- |
| 15 ml | 5 | 7,5 | 10,5 † |
| 20 ml | 6,5 | 10 | 15 |
| 30 ml | 10 | 15 | 20 |
| 50 ml | 16,5 | 25 | **35 atau 30 (aturan khusus)** |
| 100 ml | 33,5 | 50 | 70 |
| Manual `u` | `roundHalf(u / 3)` | `u × 0,5` | `roundHalf(u × 0,7)` † |

Angka tabel adalah **target total ml bibit**. † Nilai yang tidak tercantum di PRD v1.0 memakai fallback ini (High ≈ 70%). Jangan diubah tanpa diminta.

**Aturan Khusus High 50 ml (otomatis):** `hargaBibitPerMl` di sini adalah **harga rata-rata bibit**. Jika `≤ 3000` → target 35 ml; jika `> 3000` → target 30 ml. Tampilkan badge amber: *“Aturan High 50ml: Bibit ≤ Rp3.000 = 35ml | ≥ Rp3.500 = 30ml”* dan tandai aturan mana yang aktif. Ini adalah target; ml akhir bisa bergeser sekitar 1 ml karena pembulatan harga.

```ts
function targetPreset(ukuran: number, k: 'low' | 'medium' | 'high', hRata: number): number {
  const i = { low: 0, medium: 1, high: 2 }[k];
  const T: Record<number, (number | null)[]> = {
    15: [5, 7.5, 10.5], 20: [6.5, 10, 15], 30: [10, 15, 20], 50: [16.5, 25, null], 100: [33.5, 50, 70],
  };
  if (T[ukuran]) return k === 'high' && ukuran === 50 ? (hRata <= 3000 ? 35 : 30) : T[ukuran][i]!;
  return [roundHalf(ukuran / 3), ukuran * 0.5, roundHalf(ukuran * 0.7)][i];
}
```

**B. Rasio a : b** (bibit total : pelarut). Dua input berlabel `Bibit` dan `Pelarut`, plus pills cepat (4.4); syarat `a ≥ 0`, `b ≥ 0`, `a + b > 0`. `target = (ukuran × a) / (a + b)`.

**C. Persentase.** Input persen (0–100) plus pills cepat (4.4). `target = (persen × ukuran) / 100`.

**Tampilan:** status menampilkan target, sedangkan gauge menampilkan persentase **aktual** (setelah pembulatan). Contoh: `Preset Low (target 33,3%)` dengan gauge 35%; `Manual 3 : 7`; `Manual 30%`. Rasio antar-bibit (A : B) tidak termasuk di sini; itu diatur lewat Bagian di slot bibit.

## 8. MODE 2 — Dari Uang Pelanggan (Anggaran Rp → ml Bibit)

**Input:** `uangKonsumen` (Rp, + pills `15.000 · 20.000 · 30.000 · 40.000 · 50.000 · 70.000`) serta `hargaBotol`, slot bibit, ukuran botol, dan pelarut dari Input Global. Ukuran botol selalu dipakai (tidak ada toggle).

```ts
function calcMode2(uang: number, c: Ctx) {
  const dibayar = floorHarga(uang);                 // uang tidak boleh ditagih lebih dari yang dimiliki
  return { hasil: selesaikan(dibayar, c), uang, dibayar, kembalian: uang - dibayar };
}
```

**Alur:** uang dibulatkan ke bawah ke kelipatan Rp5.000 (`Rp47.000 → Rp45.000`, kembalian Rp2.000); total ml bibit dihitung agar nilai bahan paling dekat ke harga bulat itu dalam kelipatan 0,5 ml, lalu dibagi ke tiap bibit. Hasil: `total = dibayar`, tanpa “Sisa Uang”.

**Kondisi khusus:**

- Ukuran kosong → pesan rose “Isi ukuran botol”; hasil `—`.
- `kode = 'input'` dengan `slot` → rose “Isi harga Bibit {A/B/C}”; hasil `—`.
- `kode = 'harga_pelarut'` → rose “Harga rata-rata bibit harus lebih tinggi dari harga pelarut”.
- `kode = 'kurang'` → rose “Uang belum cukup untuk botol + pelarut. Minimal Rp{minimal}”; hasil `—`.
- `kode = 'nol'` → amber “Dana belum cukup untuk 0,5 ml bibit (minimal Rp{minimal})”; hasil `—`.
- `kode = 'penuh'` → banner rose **“Melebihi kapasitas botol!”** dengan saran singkat “Pilih botol lebih besar atau kurangi uang”; Salin nonaktif.
- Hasil valid → badge emerald “Muat di botol” beserta estimasi kualitas dan persentasenya. Bila ada bibit yang kebagian 0 ml → amber (bagian 10).

## 9. MODE 3 — Tabel Cepat Interaktif (Isi Ulang, Tanpa Botol, Bibit Tunggal)

- **Baris:** harga bibit per ml `2.000 · 2.500 · 3.000 · 3.500 · 5.000 · 8.000`. **Kolom:** uang pelanggan `15.000 · 20.000 · 30.000 · 40.000 · 50.000 · 70.000`. Total 36 sel, semuanya terlihat tanpa scroll.
- **Isi sel:** ml bibit dari `selesaikan(uang, { botol: 0, bibit: [{ harga: baris, bagian: 1 }], hPelarut, ukuran })`, memakai **Ukuran Botol dan Pelarut dari pengaturan global** sehingga angkanya identik dengan Mode 2 untuk Isi Ulang dengan bibit tunggal. Tabel selalu Isi Ulang dan **selalu bibit tunggal**; toggle transaksi dan slot Mix tidak berpengaruh (chip ringkasan menjelaskan hal ini).
- **Sel khusus:** hasil `kurang` atau `nol` tampil `—` (redup); `penuh` tampil `Penuh` (amber).
- **Layout:** header kolom dan kolom pertama tetap terlihat; tinggi sel mengisi ruang panel (≥ 44 px, ≥ 40 px pada tier XS); font angka 12–14 px; heatmap cyan sangat halus berdasarkan `ml ÷ ukuran`.
- **Interaksi:** mengetuk sel menyorot baris dan kolomnya (crosshair) dan menampilkan hasilnya di Result Card. Pada Mode 3, baris aksi Result Card berisi dua tombol: `Salin` dan **`Gunakan di Anggaran`**. Tombol itu mengisi Mode 2 (uang, transaksi = Isi Ulang, dan **bibit menjadi tunggal** dengan harga baris terpilih; slot B dan C dinonaktifkan), berpindah ke tab Anggaran, dan mempertahankan ukuran serta pelarut. Mengetuk sel yang sama lagi membatalkan sorotan.

## 10. Result Card & Aksi

- **SVG Radial Arc Gauge** (±270°): track redup; segmen berurutan **bibit** lalu **pelarut**, beranimasi halus saat nilai berubah; di tengah tampil persentase total bibit. **Bibit tunggal:** satu segmen Bibit (gradasi cyan → cobalt). **Mix:** satu segmen per bibit memakai warna slot (A cyan, B teal, C champagne) menurut ml masing-masing. Segmen pelarut: Absolut `#4F78B8` atau Alkohol `#9DB8D9` (opasitas 0,6). Pada tier XS gauge diganti bar segmen. Mode 3 tanpa sel terpilih: arc kosong dengan teks “Ketuk sel”.
- **Angka besar (tabular-nums):** Total Bayar (gradasi aksen, terbesar) dan baris kotak stat (4.5). Animasi hitung maks. 250 ms dan harus selalu berakhir tepat di nilai akurat.
- **Rincian harga** (4.5): Bibit, Pelarut (Absolut, atau Alkohol bila harganya > 0), Botol, Pembulatan (+ Kembalian di Mode 2 bila > 0). Pembulatan ditulis `+Rp650`, `-Rp600`, atau `Rp0`.
- **Satu baris status** (prioritas rose > amber > emerald): contoh emerald `✓ Muat di botol · Estimasi Low (31,7%)`. Peringatan amber tambahan untuk Mix: `Bibit C kebagian 0 ml` atau `Bibit B dan C kebagian 0 ml` (bibit terlalu sedikit untuk dibagi; naikkan Bagian atau ml bibit). Rose bila harga bibit kosong: `Isi harga Bibit B`. Verifikasi internal tetap berjalan: `Σbibit + pelarut = ukuran` (toleransi 0,001 ml), `Σ perBibit.ml = bibit`, dan `rpBibit + rpPelarut + rpBotol + pembulatan = total`; jika salah satunya gagal, status menjadi rose “Perhitungan tidak cocok”. Info pembulatan uang (Mode 2) juga masuk baris ini bila relevan, mis. `Dibulatkan Rp45.000`.
- **Mode 3:** kartu menampilkan hasil sel terpilih; jika belum ada, tampilkan empty state “Ketuk sel pada tabel”.
- **Salin Rincian Racikan** (tombol gradient): menyalin teks berikut lalu menampilkan toast animasi (“Rincian disalin”, hilang 2,2 dtk, `aria-live` polite). Nonaktif bila hasil tidak valid. Contoh (Mode 2, Botol Baru, uang Rp100.000, 50 ml, Absolut, Mix A Rp3.500 : B Rp5.000 = 1 : 1):

```
UCHI SCENT CALC — Rincian Racikan
Transaksi  : Botol Baru
Ukuran     : 50 ml
Pelarut    : Absolut
Kualitas   : Estimasi Low (31%)
Mix Bibit  : A 1 : B 1 (rata-rata Rp4.250/ml)
Bibit A    : 8 ml × Rp3.500 = Rp28.000
Bibit B    : 7,5 ml × Rp5.000 = Rp37.500
Absolut    : 34,5 ml × Rp700 = Rp24.150
Komposisi  : 31% bibit / 69% absolut
Botol      : Rp10.000
Pembulatan : +Rp350
Uang       : Rp100.000
TOTAL      : Rp100.000
```

Aturan teks: pada **bibit tunggal** baris `Mix Bibit` dihilangkan dan baris bibit tampil `Bibit      : 11,5 ml × Rp3.500 = Rp40.250`; pada Mix tiap bibit aktif mendapat satu baris (`Bibit A`, `Bibit B`, `Bibit C`) dan bibit yang 0 ml ditulis `0 ml`. Baris `Alkohol` memakai `× Rp… = Rp…` hanya bila harga Alkohol > 0 (bila 0, cukup `Alkohol    : 18,5 ml`); baris pelarut selalu satu saja (Absolut atau Alkohol). Baris `Komposisi` menulis persen bibit dan persen pelarut. Baris `Kualitas` mengikuti metode (Preset → nama preset; Rasio → `Manual 3 : 7`; Persen → `Manual 30%`; Mode 2/3 → `Estimasi …`); `Uang` dan `Kembalian` (bila > 0) hanya di Mode 2.

- **Reset** (ikon di header): mengembalikan input ke default — Isi Ulang, Harga Botol 10.000, **bibit tunggal Rp3.000 (slot B dan C nonaktif, Bagian 1)**, ukuran 30 ml, **Pelarut Alkohol**, tab Takaran Mode 1 Preset Medium, uang 40.000 — lalu menampilkan toast “Dikembalikan ke default”. **Harga Bahan (Absolut/Alkohol) tidak ikut direset.**

## 11. Validasi & Edge Case

- Jangan pernah menampilkan `NaN`, `Infinity`, atau angka negatif (kecuali Pembulatan); gunakan `—` dan pesan yang jelas.
- Rose untuk input kurang/invalid, amber untuk info/peringatan ringan, emerald untuk validasi lolos.
- `ukuran <= 0`, harga salah satu bibit aktif `<= 0`, harga rata-rata bibit `<= harga pelarut`, atau rasio/persen tidak valid → hasil `—` dan Salin nonaktif. Tidak ada validasi per bibit terhadap harga pelarut; yang diuji hanya harga rata-rata.
- Semua uang dihitung sebagai bilangan bulat Rupiah (`Math.round` pada tiap baris harga di `rakit`). Semua ml (tiap bibit, total bibit, pelarut) selalu kelipatan 0,5.
- Perubahan input langsung memperbarui hasil (real-time); tidak ada tombol Hitung.
- Mode 1 memakai `jepit = true`: total bibit dijepit ke 0–ukuran dan nilai 0 diperbolehkan (mis. rasio `0 : 1`); tidak ada banner “Melebihi kapasitas”.
- Bibit yang kebagian 0 ml tetap sah (hasil valid) tetapi memunculkan status amber (bagian 10) dan kotak stat redup.
- Menghapus slot tidak pernah mengubah harga dan bagian slot lain, kecuali pergeseran C → B (bagian 5, butir 2).

## 12. Aksesibilitas

Area sentuh sesuai 4.3; pills dan segmented toggle memakai peran radiogroup atau `aria-pressed`; stepper Bagian memakai tombol dengan `aria-label` (“Kurangi bagian Bibit B”, “Tambah bagian Bibit B”); tiap baris slot berperan `group` dengan `aria-label` “Bibit A”, “Bibit B”, “Bibit C”; baris kosong slot berupa `button` “Tambah Bibit B”; tombol × berlabel “Hapus Bibit B”; fokus keyboard terlihat (ring cyan); kontras teks ≥ 4,5 : 1; area hasil dibungkus `aria-live` polite; ikon dekoratif `aria-hidden`; bottom sheet Harga Bahan memakai `role="dialog"` dengan fokus terkunci dan Esc untuk menutup.

## 13. Uji Penerimaan (Wajib Lolos)

Jalankan sebagai `console.assert` self-test saat aplikasi dimuat (mode dev) terhadap fungsi murni. Konfigurasi uji: `KELIPATAN_HARGA = 5000`, `ARAH = 'terdekat'`, Absolut Rp700/ml (`hPelarut = 700`), Alkohol Rp0/ml (`hPelarut = 0`). Singkatan: Alk = Alkohol, Abs = Absolut. Pada Mix, tanda `(a / b / c)` memuat nilai bibit A / B / C. Notasi Mix `A 3.000 : B 5.000 (1 : 1)` berarti harga A Rp3.000, harga B Rp5.000, Bagian 1 dan 1.

**Mode 1** (`calcMode1`; ml dan Rp)

| # | Skenario | Bibit | Pelarut | Rp Bibit | Rp Pelarut | Rp Botol | Pembulatan | Total |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Isi ulang · 30 ml · Low · Rp3.000 · Alk | 10 | 20 | 30.000 | 0 | 0 | 0 | 30.000 |
| 2 | Isi ulang · 30 ml · Low · Rp3.000 · Abs | 10,5 | 19,5 | 31.500 | 13.650 | 0 | −150 | 45.000 |
| 3 | Botol baru Rp10.000 · 30 ml · Medium · Rp3.000 · Abs | 15 | 15 | 45.000 | 10.500 | 10.000 | −500 | 65.000 |
| 4 | Botol baru Rp10.000 · 30 ml · Medium · Rp3.000 · Alk | 15 | 15 | 45.000 | 0 | 10.000 | 0 | 55.000 |
| 5 | Isi ulang · 50 ml · High · Rp3.000 · Alk (target 35) | 35 | 15 | 105.000 | 0 | 0 | 0 | 105.000 |
| 6 | Isi ulang · 50 ml · High · Rp3.500 · Abs (target 30) | 30,5 | 19,5 | 106.750 | 13.650 | 0 | −400 | 120.000 |
| 7 | Isi ulang · 50 ml · High · Rp3.500 · Alk (target 30) | 30 | 20 | 105.000 | 0 | 0 | 0 | 105.000 |
| 8 | Isi ulang · 20 ml · Low · Rp3.000 · Alk | 6,5 | 13,5 | 19.500 | 0 | 0 | +500 | 20.000 |
| 9 | Isi ulang · 30 ml · Rasio 3 : 7 · Rp3.000 · Alk | 8,5 | 21,5 | 25.500 | 0 | 0 | −500 | 25.000 |
| 10 | Isi ulang · 30 ml · Rasio 3 : 7 · Rp3.000 · Abs | 8,5 | 21,5 | 25.500 | 15.050 | 0 | −550 | 40.000 |
| 11 | Isi ulang · 50 ml · 30% · Rp3.000 · Alk | 15 | 35 | 45.000 | 0 | 0 | 0 | 45.000 |
| 12 | Isi ulang · 20 ml · Rasio 2 : 1 · Rp3.000 · Abs | 13,5 | 6,5 | 40.500 | 4.550 | 0 | −50 | 45.000 |
| 13 | Isi ulang · 100 ml · High · Rp2.500 · Abs | 69,5 | 30,5 | 173.750 | 21.350 | 0 | −100 | 195.000 |
| 14 | Isi ulang · 100 ml · 70% · Rp3.500 · Abs | 69,5 | 30,5 | 243.250 | 21.350 | 0 | +400 | 265.000 |
| 15 | **Mix** · Isi ulang · 30 ml · Medium · A 3.000 : B 5.000 (1 : 1) · Alk | 15 (7,5 / 7,5) | 15 | 60.000 (22.500 / 37.500) | 0 | 0 | 0 | 60.000 |
| 16 | **Mix** · Isi ulang · 30 ml · Medium · A 3.500 : B 5.000 (2 : 1) · Abs | 15 (10 / 5) | 15 | 60.000 (35.000 / 25.000) | 10.500 | 0 | −500 | 70.000 |
| 17 | **Mix 3** · Botol baru Rp10.000 · 50 ml · target 25 · A 3.000 : B 5.000 : C 8.000 (1 : 1 : 1) · Abs | 25 (8,5 / 8,5 / 8) | 25 | 132.000 (25.500 / 42.500 / 64.000) | 17.500 | 10.000 | +500 | 160.000 |
| 18 | **Mix, bibit 0 ml** · Isi ulang · 30 ml · 5% (target 1,5) · A 3.000 (9) : B 3.500 (1) : C 5.000 (1) · Alk | 1,5 (1,5 / 0 / 0) | 28,5 | 4.500 (4.500 / 0 / 0) | 0 | 0 | +500 | 5.000 · status amber “Bibit B dan C kebagian 0 ml” |
| 19 | **Mix 7 : 3** · Isi ulang · 30 ml · 30% (target 9) · A 2.500 (7) : B 8.000 (3) · Alk | 8,5 (6 / 2,5) | 21,5 | 35.000 (15.000 / 20.000) | 0 | 0 | 0 | 35.000 |

**Mode 2** (`calcMode2`)

| # | Skenario | Hasil |
| --- | --- | --- |
| 20 | **Contoh acuan:** botol baru Rp10.000 · uang Rp50.000 · Rp3.500/ml · 30 ml · Alk | bibit **11,5 ml** (bukan 11) · alkohol 18,5 · Rp bibit 40.250 · pembulatan −250 · total **Rp50.000** · Estimasi Low (38,3%) |
| 21 | Kasus yang sama · Abs | bibit 7 · absolut 23 · Rp 24.500 / 16.100 / 10.000 · pembulatan −600 · total Rp50.000 · Estimasi Low (23,3%) |
| 22 | Isi ulang · Rp40.000 · Rp2.800/ml · 30 ml · Alk | bibit 14,5 · alkohol 15,5 · Rp bibit 40.600 · pembulatan −600 · total Rp40.000 · Estimasi Medium (48,3%) |
| 23 | Isi ulang · Rp35.000 · Rp3.000/ml · 30 ml · Abs | bibit 6 · absolut 24 · Rp 18.000 / 16.800 · pembulatan +200 · total Rp35.000 · Estimasi Low (20%) |
| 24 | Botol baru Rp10.000 · Rp70.000 · Rp3.000/ml · 30 ml · Abs | bibit 17 · absolut 13 · Rp 51.000 / 9.100 / 10.000 · pembulatan −100 · total Rp70.000 · Estimasi Medium (56,7%) |
| 25 | Isi ulang · uang Rp47.000 · Rp3.000/ml · 30 ml · Alk | dibayar **Rp45.000** · bibit 15 · alkohol 15 · kembalian Rp2.000 |
| 26 | Botol baru Rp10.000 · uang Rp8.000 · Rp3.000/ml · 30 ml · Abs | rose “Uang belum cukup untuk botol + pelarut. Minimal Rp35.000”, hasil — |
| 27 | Botol baru Rp10.000 · uang Rp10.000 · Rp3.000/ml · 30 ml · Alk | amber “Dana belum cukup untuk 0,5 ml bibit (minimal Rp15.000)”, hasil — |
| 28 | Isi ulang · Rp100.000 · Rp3.000/ml · 20 ml · Alk | banner rose **“Melebihi kapasitas botol!”** |
| 29 | **Mix 3** · botol baru Rp10.000 · uang Rp100.000 · 50 ml · Alk · A 3.000 : B 5.000 : C 8.000 (2 : 1 : 1) | bibit 19 (9,5 / 5 / 4,5) · alkohol 31 · Rp 28.500 / 25.000 / 36.000 · botol 10.000 · pembulatan +500 · total Rp100.000 · Estimasi Low (38%) |
| 30 | **Mix** · botol baru Rp10.000 · uang Rp100.000 · 50 ml · Abs · A 3.500 : B 5.000 (1 : 1) | bibit 15,5 (8 / 7,5) · absolut 34,5 · Rp 28.000 / 37.500 · absolut 24.150 · botol 10.000 · pembulatan +350 · total Rp100.000 · Estimasi Low (31%) |
| 31 | **Mix** · botol baru Rp10.000 · uang Rp50.000 · 30 ml · Alk · A 3.500 : B 5.000 (1 : 1) | bibit 9,5 (5 / 4,5) · alkohol 20,5 · Rp 17.500 / 22.500 · botol 10.000 · pembulatan 0 · total Rp50.000 · Estimasi Low (31,7%) |
| 32 | **Mix 3** · isi ulang · uang Rp20.000 · 30 ml · Alk · A 3.000 : B 3.500 : C 5.000 (1 : 1 : 1) | bibit 5,5 (2 / 2 / 1,5) · alkohol 24,5 · Rp 6.000 / 7.000 / 7.500 · pembulatan −500 · total Rp20.000 · Estimasi Low (18,3%) |
| 33 | **Mix, penyesuaian:** isi ulang · uang Rp30.000 · 30 ml · Abs · A 3.000 : B 5.000 (1 : 1) | bibit **3** (1,5 / 1,5) · absolut 27 · Rp 4.500 / 7.500 · absolut 18.900 · pembulatan −900 · total Rp30.000 · Estimasi Low (10%). Taksiran rata-rata 2,5 ml ditolak karena pembulatannya +Rp1.250 |
| 34 | Isi ulang · uang Rp50.000 · 30 ml · Alk · A 3.000 : B (harga kosong) | rose “Isi harga Bibit B”, hasil — |
| 35 | Isi ulang · uang Rp35.000 · 30 ml · Abs · A 800 : B 600 (1 : 1) | rose “Harga rata-rata bibit harus lebih tinggi dari harga pelarut” (rata-rata Rp700 = harga Absolut), hasil — |

**Pembagian bibit** (`bagiBibit`): `10 ml, 1:1:1 → 3,5 / 3,5 / 3` · `15 ml, 3:7 → 4,5 / 10,5` · `0,5 ml, 1:1:1 → 0,5 / 0 / 0` · `14,5 ml, 1:1 → 7,5 / 7` · `9 ml, 1:1:1 → 3 / 3 / 3`.

**Mode 3 (isi sel)** dengan Ukuran 30 ml dan **Alk**: `3.000 × 40.000 = 13,5` · `3.500 × 50.000 = 14,5` · `2.500 × 20.000 = 8` · `8.000 × 15.000 = 2` · `5.000 × 70.000 = 14` · `2.000 × 70.000 = Penuh`. Dengan Ukuran 30 ml dan **Abs**: `3.000 × 20.000 = —` · `3.000 × 30.000 = 4` · `3.500 × 40.000 = 7` · `8.000 × 15.000 = —` · `2.000 × 70.000 = Penuh`. Angka ini sama persis walau slot Mix sedang aktif.

**Invarian untuk setiap hasil valid:** `Σ perBibit.ml = bibit`; `bibit + pelarut = ukuran`; setiap `perBibit.ml`, `bibit`, dan `pelarut` kelipatan 0,5 dan ≥ 0; `Σ perBibit.rp = rpBibit`; `total % 5000 = 0`; `rpBibit + rpPelarut + rpBotol + pembulatan = total`. Untuk bibit tunggal, `bibit` sama dengan `snapBibit(dana ÷ (harga − hPelarut))`.

## 14. Definition of Done

- Satu file `App.tsx` lengkap, berjalan tanpa error di AI Studio Build; tidak ada import di luar daftar pada bagian 2 (tanpa `lenis`).
- Seluruh 35 uji penerimaan, uji pembagian bibit, 11 sel Mode 3, dan semua invarian menghasilkan nilai persis seperti bagian 13.
- **Tidak ada scroll** (vertikal maupun horizontal) pada semua tab dan semua ukuran uji: 320×568, 360×640, 360×780, 390×844, 412×915, 430×932, serta frame ponsel di desktop, **termasuk saat 3 bibit aktif**. Self-check 4.6 tidak menghasilkan peringatan.
- **Tidak ada ruang kosong besar** di Panel Input pada ukuran 412×915 dan 390×844 untuk ketiga tab (4.7).
- Mix 1–3 bibit bekerja di Mode 1, Mode 2, Result Card, gauge, dan teks salin; Tabel Cepat tetap bibit tunggal.
- Pelarut hanya Alkohol atau Absolut (tidak ada Campuran, tidak ada porsi), dan Harga Bahan (Absolut Rp700, Alkohol Rp0) bekerja di semua mode, tabel, dan teks salin.
- Harga akhir selalu kelipatan Rp5.000 dan ml selalu kelipatan 0,5 pada semua mode.
- Hanya Bahasa Indonesia; tidak ada teks lorem atau placeholder; tidak ada tombol yang tidak berfungsi.
