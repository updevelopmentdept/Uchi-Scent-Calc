# Uchi Scent Calc — PRD v2.1 (Siap Tempel ke Google AI Studio)

*Kalkulator Racik & Harga Parfum · Mobile-first React PWA · Revisi dari PRD v2.0: pelarut Alkohol + Absolut, satu layar tanpa scroll, harga selalu bulat*

**PERINTAH UTAMA UNTUK AI:** Bangun aplikasi web mobile-first interaktif bernama **Uchi Scent Calc — Kalkulator Racik & Harga Parfum** sebagai **satu file React** (`App.tsx`, default export) dengan TypeScript, Tailwind CSS, `motion/react`, dan `lucide-react`. Tulis kode lengkap dan siap jalan: tanpa placeholder, tanpa TODO, tanpa bagian yang dipotong. Semua angka harus berasal dari fungsi murni pada bagian 6–9; jangan membuat rumus sendiri dan jangan mengubah aturan pembulatan. **Aplikasi harus pas satu layar HP dan tidak boleh ada scroll sama sekali (bagian 4).**

## 0. Ringkasan Perubahan dari v2.0

| # | Perubahan | Dampak pada PRD |
| --- | --- | --- |
| 1 | **Pelarut = Alkohol + Absolut.** Pilihan: Alkohol saja · Campuran · Absolut saja. **Absolut Rp700/ml**; Alkohol default Rp0/ml (bisa diubah). Harga pelarut ikut masuk total. | Bagian 1, 5, 6, 8, 10 |
| 2 | **Satu layar HP, tanpa scroll**, menyesuaikan tinggi/lebar tiap tipe HP. Lenis, Compact Sticky Bar, dan scroll horizontal dihapus. Tabel Cepat menjadi 6 × 6. | Bagian 2, 4, 9 |
| 3 | **Tidak ada harga tanggung.** Harga akhir selalu kelipatan Rp5.000; yang disesuaikan hanya **ml bibit** dalam kelipatan 0,5 ml. “Sisa Uang” diganti “Kembalian” dan “Pembulatan”. | Bagian 6, 7, 8, 9, 13 |
| 4 | Toggle “Cek ke ukuran botol” dihapus (selalu aktif). Tampilan rasio GCD dihapus; diganti target vs aktual. | Bagian 7, 8 |

## 1. Ringkasan Produk

- **Masalah:** peracik/kasir toko parfum isi ulang menghitung takaran bibit, pelarut, dan harga secara manual di tengah antrean pelanggan, sehingga lambat, rawan salah hitung, dan sering menghasilkan harga “tanggung” (mis. Rp48.500).
- **Solusi:** kalkulator real-time (tanpa tombol Hitung, tanpa reload) dengan 3 mode: takaran standar/rasio/persen, anggaran uang pelanggan, dan tabel cepat. Harga akhir selalu bulat.
- **Pengguna utama:** kasir/peracik yang bekerja satu tangan di konter. Semua kontrol harus nyaman di jempol.
- **Platform:** web mobile-first dan PWA-ready untuk Chrome Android. Di HP, aplikasi memenuhi seluruh layar (`100dvh`) dan **tidak pernah di-scroll**. Di desktop, tampilkan frame ponsel (lebar maks. 430 px, tinggi `min(100dvh, 900px)`, sudut membulat, bayangan lembut) di tengah layar.
- **Bahasa & format:** UI Bahasa Indonesia. Rupiah memakai `Intl.NumberFormat('id-ID')` (contoh `Rp105.000`); ml memakai koma desimal (contoh `11,5 ml`), maksimal 2 desimal, tanpa nol berlebih; persentase 1 desimal (contoh `31,7%`, `30%`).
- **Di luar lingkup:** backend, login, stok, riwayat transaksi, pembayaran, bahasa lain.

**Istilah:**
- *Bibit* = konsentrat parfum, dihargai per ml.
- *Absolut* = pelarut pengencer, **Rp700/ml** (default, bisa diubah).
- *Alkohol* = pelarut pengencer, default **Rp0/ml** (bisa diubah).
- *Pelarut* = Absolut + Alkohol (semua isi botol selain bibit).
- *Rasio a : b* = bibit : pelarut.
- *Harga akhir* = harga bulat yang ditagih ke pelanggan.
- *Pembulatan* = selisih antara harga akhir dan nilai bahan; bisa plus atau minus.

## 2. Aturan Teknis

- **Dependensi hanya:** `react`, `motion` (`import { motion, AnimatePresence, LayoutGroup, useReducedMotion } from 'motion/react'`), dan `lucide-react`. Tailwind untuk styling; CSS khusus (keyframes, variabel) boleh di tag `<style>` dalam komponen. **Lenis tidak dipakai** karena tidak ada scroll.
- **Arsitektur:** semua perhitungan berupa fungsi murni di bagian atas file (`roundHalf`, `snapBibit`, `snapHarga`, `floorHarga`, `hargaPelarut`, `selesaikan`, `hargaMinimal`, `calcMode1`, `calcMode2`, `buildMatrix`, `estimasiKualitas`, `formatRp`, `formatMl`), terpisah dari UI. Hasil diturunkan dengan `useMemo` dari input; jangan menyimpan hasil ganda di state.
- **Motion:** kartu masuk berurutan dengan spring `stiffness: 320, damping: 28` (jeda 0,06 dtk); `layoutId` untuk garis tab aktif dan pill terpilih; `whileTap={{ scale: 0.97 }}`. Pergantian tab memakai crossfade 150 ms. **Animasi tidak boleh mengubah tinggi elemen** (tidak ada layout shift). Hormati `useReducedMotion`.
- **Viewport:** `<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover, interactive-widget=resizes-visual">` agar tata letak tidak menyusut saat keyboard muncul. `html, body, #root { height: 100%; overflow: hidden; overscroll-behavior: none; }`, `touch-action: manipulation`, `-webkit-tap-highlight-color: transparent`, `theme-color` `#060B19`.
- **Font:** Google Fonts dengan fallback sistem — Plus Jakarta Sans (UI) dan JetBrains Mono (angka besar). Seluruh angka memakai `font-variant-numeric: tabular-nums`.
- **Clipboard:** `navigator.clipboard.writeText` dengan fallback `textarea` + `document.execCommand('copy')`, karena pratinjau AI Studio berjalan di dalam iframe dan izin clipboard dapat ditolak.
- **Penyimpanan opsional:** simpan input terakhir dan Harga Bahan ke `localStorage` di dalam try/catch; aplikasi tetap harus jalan jika penyimpanan ditolak.

## 3. Arah Desain — Tactile Dark-Glass Telemetry (Anti-Slop)

Hindari kalkulator generik. Hierarki dibangun dari ukuran angka, kontras, dan ruang kosong — bukan dari dekorasi. Dilarang: gradien ungu, kotak abu datar, ikon dekoratif berlebihan, bayangan tebal.

| Token | Nilai |
| --- | --- |
| Canvas | `#060B19` → `#0A1128`, radial glow cyan 8–12% di kiri atas |
| Kartu | `rgba(16,26,52,0.72)`, `backdrop-blur-xl`, border 1 px `rgba(56,189,248,0.18)`, inner top highlight `inset 0 1px 0 rgba(255,255,255,0.06)` |
| Aksen | gradasi `#00D2FF` → `#0066FF` (segmen Bibit, tab aktif, angka utama, tombol) |
| Segmen Absolut | `#4F78B8` |
| Segmen Alkohol | `#9DB8D9` pada opasitas 0,6 |
| Semantik | Emerald `#10B981` valid · Amber `#F59E0B` aturan khusus/peringatan ringan · Rose `#F43F5E` error |
| Teks | primer `#E6EDF7` · sekunder `#8FA3C4` · redup `#5C7099` |
| Radius | kartu 24 px · kontrol 14 px · pill penuh |

**Gradient Shift Button:** background gradasi dengan `background-size: 200% 200%`; `background-position` bergeser mulus (500 ms) saat hover dan saat ditekan, `whileTap` scale 0.97, glow lembut cyan. Tombol sekunder berupa outline kaca dengan perilaku sama.

**Kartu:** muncul berurutan (stagger), efek border luminosity + subtle lift saat hover/sentuh (tanpa mengubah tinggi).

## 4. Layout Satu Layar Tanpa Scroll (WAJIB)

### 4.1 Aturan keras

- **Tidak ada gulir vertikal maupun horizontal di mana pun**: halaman, panel, tabel, maupun sheet. Dilarang memakai `overflow: auto` atau `overflow: scroll` pada elemen apa pun; root memakai `overflow: hidden`.
- Tinggi root `100dvh` (fallback `100vh`), lebar penuh layar HP (maks. 430 px pada frame desktop), padding `env(safe-area-inset-*)`.
- **Semua ukuran vertikal diturunkan dari tinggi layar nyata** (`dvh`, `clamp()`, `fr`), bukan angka tetap per perangkat, sehingga otomatis menyesuaikan semua tipe HP (contoh 320×568, 360×640, 360×780, 390×844, 412×915, 430×932).
- Konten yang tidak muat **tidak boleh dipotong atau digulir**; aplikasi memakai tier kepadatan (4.3).
- Tidak ada baris yang muncul atau hilang yang menggeser tata letak. Baris kondisional (Harga Botol saat Isi Ulang, porsi Absolut saat bukan Campuran) tetap menempati ruangnya dalam keadaan nonaktif/redup.

### 4.2 Kerangka

```
Root (grid, tinggi 100dvh):  auto  |  auto  |  minmax(0, 1fr)  |  auto
 ├─ Header      : nama app · ikon Harga Bahan · ikon Reset
 ├─ Result Card : hasil langsung (bagian 10), selalu terlihat
 ├─ Panel Input : isi sesuai tab aktif (4.4), overflow hidden
 └─ Tab Bar     : Takaran · Anggaran · Tabel Cepat (bottom navigation, ramah jempol)
```

### 4.3 Tier kepadatan (berdasarkan tinggi viewport nyata, bukan tinggi layar fisik)

| Tier | Tinggi | Contoh | Header | Result Card | Baris kontrol | Tombol Salin |
| --- | --- | --- | --- | --- | --- | --- |
| XS | ≤ 600 px | 320×568 | 32 px, tanpa subjudul | gauge diganti bar 3 segmen setebal 8 px | 34 px | ikon kompak di baris status |
| S | 601–700 px | 360×640 | 36 px, tanpa subjudul | gauge 64 px | 34–36 px | tombol kompak di baris status |
| M | 701–820 px | 360×760, 375×812 | 44 px | gauge 88 px | 40 px | tombol penuh lebar, tinggi 40 px |
| L | > 820 px | 390×844, 412×915, 430×932 | 48 px | gauge 104–120 px | 44 px | tombol penuh lebar, tinggi 44 px |

Di dalam satu tier, ukuran tetap lentur: tinggi baris kontrol `clamp(34px, 5.2dvh, 44px)`, angka total `clamp(26px, 4.2dvh, 40px)`, jarak antar-baris `clamp(4px, 0.8dvh, 10px)`. Pada tier XS–M, tinggi visual kontrol boleh 34–40 px asalkan **area sentuh tetap ≥ 44 px** (diperluas dengan padding transparan atau pseudo-element tanpa menambah tinggi tata letak). Tabel Cepat boleh 40 px per sel pada tier XS.

### 4.4 Isi Panel Input per tab (urutan baris dari atas)

**Tab Takaran (Mode 1)**
1. `[Jenis Transaksi]` (≈55%) + `[Harga Botol]` (≈45%) dalam satu baris.
2. `[Harga Bibit/ml]` (≈40%) + segmented Metode `Preset | Rasio | %` (≈60%).
3. Pills Harga Bibit.
4. Caption “Ukuran botol” + pills ukuran.
5. Caption “Pelarut” + segmented `Alkohol | Campuran | Absolut`.
6. Pills Porsi Absolut (`25% · 50% · 75% · Manual`).
7. Area metode (tinggi ≈ 1,3 baris): Preset → 3 kartu Low/Medium/High; Rasio → dua input `a : b`; Persen → satu input %.

**Tab Anggaran (Mode 2)**
1. `[Jenis Transaksi]` + `[Harga Botol]`.
2. `[Harga Bibit/ml]` + `[Uang Pelanggan]` (dua input berdampingan).
3. Pills Harga Bibit.
4. Pills Uang Pelanggan.
5. Caption “Ukuran botol” + pills ukuran.
6. Caption “Pelarut” + segmented `Alkohol | Campuran | Absolut`.
7. Pills Porsi Absolut.

**Tab Tabel Cepat (Mode 3)**
1. Chip ringkasan pengaturan (read-only, mis. `Isi Ulang · 30 ml · Campuran 50%`); mengetuknya membuka tab Anggaran.
2. Tabel 7 × 7 (1 baris header + 6 baris harga bibit; 1 kolom header + 6 kolom uang) yang mengisi sisa tinggi panel (`grid-template-rows: auto repeat(7, minmax(0, 1fr))`).

Input memakai label mengambang kecil di dalam kotak (bukan baris label terpisah). Pills tidak berlabel sendiri karena menempel di bawah input yang dikendalikannya; hanya “Ukuran botol” dan “Pelarut” yang memakai caption 10–11 px.

### 4.5 Result Card kompak

Grid dua kolom. Kiri: gauge (bar 3 segmen pada tier XS). Kanan: label `TOTAL BAYAR`, angka besar, dan di bawahnya **tiga kotak stat kecil Bibit · Absolut · Alkohol** (titik warna sesuai segmen + ml; yang bernilai 0 tampil redup). Di bawahnya satu baris rincian harga yang boleh membungkus maksimal 2 baris (11–12 px): `Bibit Rp… · Absolut Rp… · Botol Rp… · Pembulatan ±Rp…` (tambah `Alkohol Rp…` hanya bila harganya > 0; tambah `Kembalian Rp…` di Mode 2 bila > 0). Lalu **satu baris status** (bagian 10) dan tombol Salin sesuai tier (4.3). Detail lain dihapus, bukan digulir.

### 4.6 Self-check layout (mode dev)

Setelah render dan setiap `resize`, jalankan `console.warn` bila ada elemen root, panel, atau tabel yang `scrollHeight > clientHeight + 1` atau `scrollWidth > clientWidth + 1`.

## 5. Input Global (Tersedia di Tab Takaran dan Anggaran)

1. **Jenis Transaksi** (segmented toggle dengan `layoutId`): `Isi Ulang (Botol Sendiri)` → `hargaBotol = 0` dan field Harga Botol nonaktif menampilkan `Rp 0`; `Botol Baru` → field aktif, default `10000`, bebas diketik.
2. **Harga Bibit per ml (Rp):** input numerik (default `3000`) + pills `2.000 · 2.500 · 3.000 · 3.500 · 5.000 · 8.000`.
3. **Ukuran Botol (ml):** pills `15 · 20 · 30 · 50 · 100 · Manual`. Default `30`. Pill **Manual** berubah menjadi input ml inline di tempat yang sama (tanpa menambah baris). Nilai manual dibulatkan ke kelipatan 0,5 dengan `roundHalf`; rentang 0,5–1.000.
4. **Pelarut (pilihan campuran):** segmented `Alkohol | Campuran | Absolut`, default **Campuran**.
   - **Porsi Absolut** (pills `25% · 50% · 75% · Manual`, default 50%) aktif hanya saat Campuran. Manual berubah menjadi input inline bilangan bulat 1–99. Pada Alkohol/Absolut saja, pills nonaktif dan redup.
   - `porsiAbsolut` efektif: Alkohol saja = 0, Absolut saja = 1, Campuran = porsi ÷ 100. Porsi menyatakan bagian Absolut dari total pelarut; sisanya Alkohol.
   - Caption Pelarut menampilkan harga aktif dan dapat diketuk: `Pelarut · Absolut Rp700/ml · Alkohol Rp0/ml ✎`.
5. **Harga Bahan (bottom sheet):** dibuka dari caption Pelarut atau ikon di header. Berisi dua input — **Harga Absolut per ml** (default `700`) dan **Harga Alkohol per ml** (default `0`) — tombol `Selesai`, dan tautan `Kembalikan default`. Sheet menutupi layar sebagian (tinggi ≤ 45dvh), tanpa scroll, bisa ditutup dengan ketuk latar atau Esc. Nilai disimpan ke `localStorage` dan **tidak ikut direset** oleh tombol Reset.

**Perilaku input:** input Rupiah hanya menerima digit dan menampilkan pemisah ribuan titik saat mengetik (`10.000`); input ml menerima koma atau titik sebagai desimal. Kosong dianggap belum diisi (bukan `NaN`). Batas: Rupiah ≤ 100.000.000, ml ≤ 1.000. Pill yang nilainya sama dengan input aktif tampil terpilih; mengetik nilai lain melepas pilihan pill. Gunakan `inputMode` numerik/desimal dan ukuran font input minimal 16 px.

## 6. Mesin Hitung & Aturan Pembulatan (Inti Aplikasi)

### 6.1 Prinsip

1. **Harga akhir selalu kelipatan Rp5.000.** Tidak ada harga tanggung.
2. **Yang disesuaikan hanya ml bibit**, selalu kelipatan 0,5 ml. Pelarut mengisi sisa ukuran botol, sehingga `bibit + absolut + alkohol = ukuran botol`.
3. Selisih antara harga akhir dan nilai bahan ditampilkan apa adanya sebagai **Pembulatan** (plus atau minus). Tidak pernah disembunyikan.
4. Contoh acuan: botol Rp10.000, bibit Rp3.500/ml, uang Rp50.000, pelarut Alkohol saja. Dana bibit Rp40.000 ÷ Rp3.500 = 11,43 ml → **11,5 ml** (bibit ditambah 0,5 ml dari 11 ml). Total tetap **Rp50.000** (bukan Rp48.500), pembulatan −Rp250.

### 6.2 Konfigurasi & helper (salin persis)

```ts
// ===== KONFIGURASI: satu-satunya tempat mengubah aturan =====
const KELIPATAN_HARGA = 5000;                       // harga akhir selalu kelipatan ini
const ARAH: 'terdekat' | 'atas' = 'terdekat';       // arah pembulatan harga (Mode 1) dan ml bibit
const STEP_ML = 0.5;                                // bibit, absolut, alkohol selalu kelipatan ini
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
type Ctx = {
  botol: number;        // 0 bila Isi Ulang
  hBibit: number;       // Rp per ml
  hAbsolut: number;     // Rp per ml (default 700)
  hAlkohol: number;     // Rp per ml (default 0)
  ukuran: number;       // ml, kelipatan 0,5
  porsiAbsolut: number; // 0..1  (Alkohol saja = 0, Absolut saja = 1)
};
const hargaPelarut = (c: Ctx) => c.porsiAbsolut * c.hAbsolut + (1 - c.porsiAbsolut) * c.hAlkohol;

type Gagal = 'input' | 'harga_pelarut' | 'kurang' | 'nol' | 'penuh';
type Hasil =
  | { ok: false; kode: Gagal; minimal?: number }
  | { ok: true; bibit: number; absolut: number; alkohol: number; persen: number;
      rpBibit: number; rpAbsolut: number; rpAlkohol: number; rpBotol: number;
      pembulatan: number; total: number };

// Harga bulat terkecil (kelipatan KELIPATAN_HARGA) yang menghasilkan >= 0,5 ml bibit
function hargaMinimal(c: Ctx): number {
  const hp = hargaPelarut(c);
  let P = Math.max(KELIPATAN_HARGA,
    Math.ceil((c.botol + c.ukuran * hp) / KELIPATAN_HARGA - EPS) * KELIPATAN_HARGA);
  while (snapBibit((P - c.botol - c.ukuran * hp) / (c.hBibit - hp)) < STEP_ML && P < 1e8)
    P += KELIPATAN_HARGA;
  return P;
}

// P = harga akhir (sudah kelipatan KELIPATAN_HARGA). jepit = true hanya untuk Mode 1.
function selesaikan(P: number, c: Ctx, jepit = false): Hasil {
  if (!(c.ukuran > 0) || !(c.hBibit > 0)) return { ok: false, kode: 'input' };
  const hp = hargaPelarut(c);
  if (c.hBibit <= hp) return { ok: false, kode: 'harga_pelarut' };

  const dana = P - c.botol - c.ukuran * hp;      // dana untuk bibit setelah botol + pelarut penuh
  let x = snapBibit(dana / (c.hBibit - hp));     // tiap 1 ml bibit menggantikan 1 ml pelarut
  if (jepit) x = Math.min(c.ukuran, Math.max(0, x));
  else {
    if (x > c.ukuran) return { ok: false, kode: 'penuh' };
    if (x <= 0) return { ok: false, kode: dana < 0 ? 'kurang' : 'nol', minimal: hargaMinimal(c) };
  }

  const pelarut = c.ukuran - x;
  const absolut = roundHalf(pelarut * c.porsiAbsolut);
  const alkohol = pelarut - absolut;
  const rpBibit = Math.round(x * c.hBibit);
  const rpAbsolut = Math.round(absolut * c.hAbsolut);
  const rpAlkohol = Math.round(alkohol * c.hAlkohol);
  return {
    ok: true, bibit: x, absolut, alkohol, persen: (x / c.ukuran) * 100,
    rpBibit, rpAbsolut, rpAlkohol, rpBotol: c.botol,
    pembulatan: P - (c.botol + rpBibit + rpAbsolut + rpAlkohol),
    total: P,
  };
}
```

### 6.4 Estimasi kualitas (Mode 2, 3, dan label bantu)

`persen ≤ 41,66` → **Low**; `41,67–58,33` → **Medium**; `> 58,33` → **High**. Selalu beri label “estimasi”, bukan standar baku.

## 7. MODE 1 — Takaran Standar, Rasio, Persentase (Ukuran Botol → Harga)

Sub-pilihan metode (segmented): **Preset · Rasio · %**. Metode hanya menentukan **target ml bibit** (`target`); hasil akhir selalu melalui `calcMode1`:

```ts
function calcMode1(c: Ctx, target: number): Hasil {
  // nilai bahan menurut takaran target, lalu harga dibulatkan; bibit disesuaikan ke harga bulat itu
  const mentah = c.botol + target * c.hBibit + (c.ukuran - target) * hargaPelarut(c);
  return selesaikan(snapHarga(mentah), c, true);
}
```

**A. Preset Kualitas.** Simpan dalam satu objek konfigurasi `PRESET_TABLE`. Tiap kartu preset menampilkan pratinjau langsung dari `calcMode1` (ml bibit akhir dan harga akhir), contoh `Low · 10,5 ml · Rp45.000`.

| Ukuran | Low (1 : 2 · 33,3%) | Medium (1 : 1 · 50%) | High (2 : 1 · Premium) |
| --- | --- | --- | --- |
| 15 ml | 5 | 7,5 | 10,5 † |
| 20 ml | 6,5 | 10 | 15 |
| 30 ml | 10 | 15 | 20 |
| 50 ml | 16,5 | 25 | **35 atau 30 (aturan khusus)** |
| 100 ml | 33,5 | 50 | 70 |
| Manual `u` | `roundHalf(u / 3)` | `u × 0,5` | `roundHalf(u × 0,7)` † |

Angka tabel adalah **target ml bibit**. † Nilai yang tidak tercantum di PRD v1.0 memakai fallback ini (High ≈ 70%). Jangan diubah tanpa diminta.

**Aturan Khusus High 50 ml (otomatis):** jika `hargaBibitPerMl <= 3000` → target 35 ml; jika `> 3000` → target 30 ml. Tampilkan badge amber: *“Aturan High 50ml: Bibit ≤ Rp3.000 = 35ml | ≥ Rp3.500 = 30ml”* dan tandai aturan mana yang aktif. Ini adalah target; ml akhir bisa bergeser maksimal sekitar 1 ml karena pembulatan harga.

**B. Rasio a : b** (bibit : pelarut). Dua input angka; syarat `a ≥ 0`, `b ≥ 0`, `a + b > 0`. `target = (ukuran × a) / (a + b)`.

**C. Persentase.** Input persen (0–100). `target = (persen × ukuran) / 100`.

**Tampilan:** status menampilkan target, sedangkan gauge menampilkan persentase **aktual** (setelah pembulatan). Contoh: `Preset Low (target 33,3%)` dengan gauge 35%; `Manual 3 : 7`; `Manual 30%`.

## 8. MODE 2 — Dari Uang Pelanggan (Anggaran Rp → ml Bibit)

**Input:** `uangKonsumen` (Rp, + pills `15.000 · 20.000 · 30.000 · 40.000 · 50.000 · 70.000`) serta `hargaBotol`, `hargaBibitPerMl`, ukuran botol, dan pelarut dari Input Global. Ukuran botol selalu dipakai (tidak ada toggle).

```ts
function calcMode2(uang: number, c: Ctx) {
  const dibayar = floorHarga(uang);                 // uang tidak boleh ditagih lebih dari yang dimiliki
  return { hasil: selesaikan(dibayar, c), uang, dibayar, kembalian: uang - dibayar };
}
```

**Alur:** uang dibulatkan ke bawah ke kelipatan Rp5.000 (`Rp47.000 → Rp45.000`, kembalian Rp2.000); bibit dihitung agar nilai bahan paling dekat ke harga bulat itu dalam kelipatan 0,5 ml. Hasil: `total = dibayar`, tanpa “Sisa Uang”.

**Kondisi khusus:**

- `hargaBibitPerMl <= 0` atau ukuran kosong → pesan rose “Isi harga bibit per ml dan ukuran botol”; hasil `—`.
- `kode = 'harga_pelarut'` → rose “Harga bibit harus lebih tinggi dari harga pelarut”.
- `kode = 'kurang'` → rose “Uang belum cukup untuk botol + pelarut. Minimal Rp{minimal}”; hasil `—`.
- `kode = 'nol'` → amber “Dana belum cukup untuk 0,5 ml bibit (minimal Rp{minimal})”; hasil `—`.
- `kode = 'penuh'` → banner rose **“Melebihi kapasitas botol!”** dengan saran singkat “Pilih botol lebih besar atau kurangi uang”; Salin nonaktif.
- Hasil valid → badge emerald “Muat di botol” beserta estimasi kualitas dan persentasenya.

## 9. MODE 3 — Tabel Cepat Interaktif (Isi Ulang, Tanpa Botol)

- **Baris:** harga bibit per ml `2.000 · 2.500 · 3.000 · 3.500 · 5.000 · 8.000`. **Kolom:** uang pelanggan `15.000 · 20.000 · 30.000 · 40.000 · 50.000 · 70.000`. Total 36 sel, semuanya terlihat tanpa scroll.
- **Isi sel:** ml bibit dari `selesaikan(uang, { ...c, botol: 0, hBibit: baris })`, memakai **Ukuran Botol dan Pelarut dari pengaturan global** sehingga angkanya identik dengan Mode 2 untuk Isi Ulang. Tabel selalu Isi Ulang dan tidak terpengaruh toggle transaksi (chip ringkasan menjelaskan hal ini).
- **Sel khusus:** hasil `kurang` atau `nol` tampil `—` (redup); `penuh` tampil `Penuh` (amber).
- **Layout:** header kolom dan kolom pertama tetap terlihat; tinggi sel mengisi ruang panel (≥ 44 px, ≥ 40 px pada tier XS); font angka 12–14 px; heatmap cyan sangat halus berdasarkan `ml ÷ ukuran`.
- **Interaksi:** mengetuk sel menyorot baris dan kolomnya (crosshair) dan menampilkan hasilnya di Result Card. Pada Mode 3, baris aksi Result Card berisi dua tombol: `Salin` dan **`Gunakan di Anggaran`**. Tombol itu mengisi Mode 2 (uang, harga bibit, transaksi = Isi Ulang), berpindah ke tab Anggaran, dan mempertahankan ukuran serta pelarut. Mengetuk sel yang sama lagi membatalkan sorotan.

## 10. Result Card & Aksi

- **SVG Radial Arc Gauge** (±270°): track redup; **tiga segmen** — Bibit (gradasi cyan → cobalt), Absolut (`#4F78B8`), Alkohol (`#9DB8D9`, opasitas 0,6) — beranimasi halus saat nilai berubah; di tengah tampil persentase bibit. Pada tier XS gauge diganti bar 3 segmen. Mode 3 tanpa sel terpilih: arc kosong dengan teks “Ketuk sel”.
- **Angka besar (tabular-nums):** Total Bayar (gradasi aksen, terbesar), tiga stat Bibit · Absolut · Alkohol (ml). Animasi hitung maks. 250 ms dan harus selalu berakhir tepat di nilai akurat.
- **Rincian harga satu baris** (4.5): Bibit, Absolut, Botol, Pembulatan (+ Alkohol bila harganya > 0, + Kembalian di Mode 2 bila > 0). Pembulatan ditulis `+Rp650`, `-Rp600`, atau `Rp0`.
- **Satu baris status** (prioritas rose > amber > emerald): contoh emerald `✓ Muat di botol · Estimasi Low (31,7%)`. Verifikasi internal tetap berjalan: `bibit + absolut + alkohol = ukuran` (toleransi 0,001 ml) dan `rpBibit + rpAbsolut + rpAlkohol + rpBotol + pembulatan = total`; jika salah satunya gagal, status menjadi rose “Perhitungan tidak cocok”. Info pembulatan uang (Mode 2) juga masuk baris ini bila relevan, mis. `Dibulatkan Rp45.000`.
- **Mode 3:** kartu menampilkan hasil sel terpilih; jika belum ada, tampilkan empty state “Ketuk sel pada tabel”.
- **Salin Rincian Racikan** (tombol gradient): menyalin teks berikut lalu menampilkan toast animasi (“Rincian disalin”, hilang 2,2 dtk, `aria-live` polite). Nonaktif bila hasil tidak valid. Contoh (Mode 2, Botol Baru, uang Rp50.000, bibit Rp3.500/ml, 30 ml, Campuran 50%):

```
UCHI SCENT CALC — Rincian Racikan
Transaksi  : Botol Baru
Ukuran     : 30 ml
Pelarut    : Campuran (50% absolut)
Kualitas   : Estimasi Low (31,7%)
Bibit      : 9,5 ml × Rp3.500 = Rp33.250
Absolut    : 10,5 ml × Rp700 = Rp7.350
Alkohol    : 10 ml
Komposisi  : 31,7% bibit / 35% absolut / 33,3% alkohol
Botol      : Rp10.000
Pembulatan : -Rp600
Uang       : Rp50.000
TOTAL      : Rp50.000
```

Aturan teks: baris `Absolut` atau `Alkohol` dihilangkan bila 0 ml; baris `Alkohol` memakai `× Rp… = Rp…` hanya bila harganya > 0; baris `Kualitas` mengikuti metode (Preset → nama preset; Rasio → `Manual 3 : 7`; Persen → `Manual 30%`; Mode 2/3 → `Estimasi …`); `Uang` dan `Kembalian` (bila > 0) hanya di Mode 2.

- **Reset** (ikon di header): mengembalikan input ke default — Isi Ulang, Harga Botol 10.000, bibit 3.000, ukuran 30 ml, Pelarut Campuran 50%, tab Takaran Mode 1 Preset Medium, uang 40.000 — lalu menampilkan toast “Dikembalikan ke default”. **Harga Bahan (Absolut/Alkohol) tidak ikut direset.**

## 11. Validasi & Edge Case

- Jangan pernah menampilkan `NaN`, `Infinity`, atau angka negatif (kecuali Pembulatan); gunakan `—` dan pesan yang jelas.
- Rose untuk input kurang/invalid, amber untuk info/peringatan ringan, emerald untuk validasi lolos.
- `ukuran <= 0`, `hargaBibitPerMl <= 0`, `hargaBibit <= harga pelarut`, atau rasio/persen tidak valid → hasil `—` dan Salin nonaktif.
- Semua uang dihitung sebagai bilangan bulat Rupiah (`Math.round` pada tiap baris harga di `selesaikan`). Semua ml (bibit, absolut, alkohol) selalu kelipatan 0,5.
- Perubahan input langsung memperbarui hasil (real-time); tidak ada tombol Hitung.
- Mode 1 memakai `jepit = true`: bibit dijepit ke 0–ukuran dan nilai 0 diperbolehkan (mis. rasio `0 : 1`); tidak ada banner “Melebihi kapasitas”.

## 12. Aksesibilitas

Area sentuh ≥ 44 px (4.3); pills dan segmented toggle memakai peran radiogroup atau `aria-pressed`; fokus keyboard terlihat (ring cyan); kontras teks ≥ 4,5 : 1; area hasil dibungkus `aria-live` polite; ikon dekoratif `aria-hidden`; bottom sheet Harga Bahan memakai `role="dialog"` dengan fokus terkunci dan Esc untuk menutup.

## 13. Uji Penerimaan (Wajib Lolos)

Jalankan sebagai `console.assert` self-test saat aplikasi dimuat (mode dev) terhadap fungsi murni. Konfigurasi uji: `KELIPATAN_HARGA = 5000`, `ARAH = 'terdekat'`, Absolut Rp700/ml, Alkohol Rp0/ml. Singkatan: Alk = Alkohol, Abs = Absolut, Camp = Campuran.

**Mode 1** (`calcMode1`; ml dan Rp)

| # | Skenario | Bibit | Abs | Alk | Rp Bibit | Rp Abs | Rp Botol | Pembulatan | Total |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Isi ulang · 30 ml · Low · Rp3.000 · Alk saja | 10 | 0 | 20 | 30.000 | 0 | 0 | 0 | 30.000 |
| 2 | Isi ulang · 30 ml · Low · Rp3.000 · Abs saja | 10,5 | 19,5 | 0 | 31.500 | 13.650 | 0 | −150 | 45.000 |
| 3 | Botol baru Rp10.000 · 30 ml · Medium · Rp3.000 · Camp 50% | 15 | 7,5 | 7,5 | 45.000 | 5.250 | 10.000 | −250 | 60.000 |
| 4 | Isi ulang · 50 ml · High · Rp3.000 · Camp 50% (target 35) | 35 | 7,5 | 7,5 | 105.000 | 5.250 | 0 | −250 | 110.000 |
| 5 | Isi ulang · 50 ml · High · Rp3.500 · Camp 50% (target 30) | 29,5 | 10,5 | 10 | 103.250 | 7.350 | 0 | −600 | 110.000 |
| 6 | Isi ulang · 20 ml · Low · Rp3.000 · Alk saja | 6,5 | 0 | 13,5 | 19.500 | 0 | 0 | +500 | 20.000 |
| 7 | Isi ulang · 30 ml · Rasio 3 : 7 · Rp3.000 · Camp 50% | 9 | 10,5 | 10,5 | 27.000 | 7.350 | 0 | +650 | 35.000 |
| 8 | Isi ulang · 50 ml · 30% · Rp3.000 · Alk saja | 15 | 0 | 35 | 45.000 | 0 | 0 | 0 | 45.000 |
| 9 | Isi ulang · 20 ml · Rasio 2 : 1 · Rp3.000 · Abs saja | 13,5 | 6,5 | 0 | 40.500 | 4.550 | 0 | −50 | 45.000 |
| 10 | Isi ulang · 100 ml · High · Rp2.500 · Abs saja | 69,5 | 30,5 | 0 | 173.750 | 21.350 | 0 | −100 | 195.000 |

**Mode 2** (`calcMode2`)

| # | Skenario | Hasil |
| --- | --- | --- |
| 11 | **Contoh dari revisi:** botol baru Rp10.000 · uang Rp50.000 · Rp3.500/ml · 30 ml · Alk saja | bibit **11,5 ml** (bukan 11) · alkohol 18,5 · Rp bibit 40.250 · pembulatan −250 · total **Rp50.000** · Estimasi Low (38,3%) |
| 12 | Kasus yang sama · Camp 50% | bibit 9,5 · abs 10,5 · alk 10 · Rp 33.250 / 7.350 / 10.000 · pembulatan −600 · total Rp50.000 · Estimasi Low (31,7%) |
| 13 | Kasus yang sama · Abs saja | bibit 7 · abs 23 · alk 0 · Rp 24.500 / 16.100 / 10.000 · pembulatan −600 · total Rp50.000 · Estimasi Low (23,3%) |
| 14 | Isi ulang · Rp40.000 · Rp2.800/ml · 30 ml · Alk saja | bibit 14,5 · alk 15,5 · Rp bibit 40.600 · pembulatan −600 · total Rp40.000 · Estimasi Medium (48,3%) |
| 15 | Isi ulang · Rp35.000 · Rp3.000/ml · 30 ml · Camp 50% | bibit 9 · abs 10,5 · alk 10,5 · Rp 27.000 / 7.350 · pembulatan +650 · total Rp35.000 · Estimasi Low (30%) |
| 16 | Botol baru Rp10.000 · Rp70.000 · Rp3.000/ml · 30 ml · Camp 25% | bibit 19,5 · abs 2,5 · alk 8 · Rp 58.500 / 1.750 / 10.000 · pembulatan −250 · total Rp70.000 · Estimasi High (65%) |
| 17 | Isi ulang · uang Rp47.000 · Rp3.000/ml · 30 ml · Alk saja | dibayar **Rp45.000** · bibit 15 · alk 15 · kembalian Rp2.000 |
| 18 | Botol baru Rp10.000 · uang Rp8.000 · Rp3.000/ml · 30 ml · Abs saja | rose “Uang belum cukup untuk botol + pelarut. Minimal Rp35.000”, hasil — |
| 19 | Botol baru Rp10.000 · uang Rp10.000 · Rp3.000/ml · 30 ml · Alk saja | amber “Dana belum cukup untuk 0,5 ml bibit (minimal Rp15.000)”, hasil — |
| 20 | Isi ulang · Rp100.000 · Rp3.000/ml · 20 ml · Alk saja | banner rose **“Melebihi kapasitas botol!”** |

**Mode 3 (isi sel)** dengan Ukuran 30 ml dan Camp 50%: `3.000 × 40.000 = 11` · `3.500 × 50.000 = 12,5` · `2.500 × 20.000 = 4,5` · `8.000 × 15.000 = 0,5` · `5.000 × 70.000 = 13` · `2.000 × 70.000 = Penuh`. Dengan Ukuran 30 ml dan Abs saja: `3.000 × 20.000 = —` · `3.000 × 30.000 = 4`. Dengan Ukuran 30 ml dan Alk saja: `3.500 × 40.000 = 11,5`.

**Invarian untuk setiap hasil valid:** `bibit + absolut + alkohol = ukuran`; bibit, absolut, alkohol kelipatan 0,5; `total % 5000 = 0`; `rpBibit + rpAbsolut + rpAlkohol + rpBotol + pembulatan = total`.

## 14. Definition of Done

- Satu file `App.tsx` lengkap, berjalan tanpa error di AI Studio Build; tidak ada import di luar daftar pada bagian 2 (tanpa `lenis`).
- Seluruh 20 uji penerimaan, 9 sel Mode 3, dan semua invarian menghasilkan nilai persis seperti bagian 13.
- **Tidak ada scroll** (vertikal maupun horizontal) pada semua tab dan semua ukuran uji: 320×568, 360×640, 360×780, 390×844, 412×915, 430×932, serta frame ponsel di desktop. Self-check 4.6 tidak menghasilkan peringatan.
- Pilihan Pelarut (Alkohol / Campuran / Absolut) dan Harga Bahan (Absolut Rp700, Alkohol Rp0) bekerja di semua mode, tabel, dan teks salin.
- Harga akhir selalu kelipatan Rp5.000 dan ml selalu kelipatan 0,5 pada semua mode.
- Hanya Bahasa Indonesia; tidak ada teks lorem atau placeholder; tidak ada tombol yang tidak berfungsi.
