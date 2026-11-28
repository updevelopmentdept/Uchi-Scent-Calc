# Uchi Scent Calc — PRD v2.0 (Siap Tempel ke Google AI Studio)

*Kalkulator Racik & Harga Parfum · Mobile-first React PWA · Penyempurnaan dari PRD v1.0*

**PERINTAH UTAMA UNTUK AI:** Bangun aplikasi web mobile-first interaktif bernama **Uchi Scent Calc — Kalkulator Racik & Harga Parfum** sebagai **satu file React** (`App.tsx`, default export) dengan TypeScript, Tailwind CSS, `motion/react`, `lenis`, dan `lucide-react`. Tulis kode lengkap dan siap jalan: tanpa placeholder, tanpa TODO, tanpa bagian yang dipotong. Semua angka harus berasal dari fungsi murni pada bagian 4–7; jangan membuat rumus sendiri dan jangan mengubah aturan pembulatan.

## 1. Ringkasan Produk

- **Masalah:** peracik/kasir toko parfum isi ulang menghitung takaran bibit, absolut, dan harga secara manual di tengah antrean pelanggan, sehingga lambat dan rawan salah hitung.
- **Solusi:** kalkulator real-time (tanpa tombol Hitung, tanpa reload) dengan 3 mode: takaran standar/rasio/persen, anggaran uang pelanggan, dan tabel cepat.
- **Pengguna utama:** kasir/peracik yang bekerja satu tangan di konter. Semua kontrol harus nyaman di jempol (target sentuh minimal 44 px).
- **Platform:** web mobile-first dan PWA-ready untuk Chrome Android; viewport optimal 360–430 px. Di desktop, tampilkan frame ponsel (maks. 430 px, sudut membulat, bayangan lembut) di tengah layar.
- **Bahasa & format:** UI Bahasa Indonesia. Rupiah memakai `Intl.NumberFormat('id-ID')` (contoh `Rp105.000`); ml memakai koma desimal (contoh `11,5 ml`), maksimal 2 desimal, tanpa nol berlebih.
- **Di luar lingkup:** backend, login, stok, riwayat transaksi, pembayaran, bahasa lain.

**Istilah:** *Bibit* = konsentrat parfum (dihargai per ml). *Absolut* = pelarut pengencer (tidak dihargai terpisah). *Rasio a : b* = bibit : pelarut.

## 2. Aturan Teknis

- **Dependensi hanya:** `react`, `motion` (`import { motion, AnimatePresence, LayoutGroup, useReducedMotion } from 'motion/react'`), `lenis` (`import Lenis from 'lenis'`), dan `lucide-react`. Tailwind untuk styling; CSS khusus (keyframes, variabel) boleh di tag `<style>` dalam komponen.
- **Arsitektur:** semua perhitungan berupa fungsi murni di bagian atas file (`calcMode1`, `calcMode2`, `buildMatrix`, `formatRp`, `formatMl`), terpisah dari UI. Hasil diturunkan dengan `useMemo` dari input; jangan menyimpan hasil ganda di state.
- **Lenis:** pasang pada kontainer gulir utama memakai opsi `wrapper` dan `content` (bukan `window`) agar bekerja di dalam frame ponsel. Jalankan lewat `requestAnimationFrame`, panggil `lenis.destroy()` saat unmount, dan beri atribut `data-lenis-prevent` pada area gulir horizontal (tabel Mode 3). Nonaktifkan bila `prefers-reduced-motion: reduce`.
- **Motion:** kartu masuk berurutan dengan spring `stiffness: 320, damping: 28` (jeda antar kartu 0,06 dtk); `layoutId` untuk garis tab aktif dan pill terpilih; `whileTap={{ scale: 0.97 }}`; hover/sentuh mengangkat kartu `y: -2` dengan border lebih terang. Hormati `useReducedMotion`.
- **Viewport:** `viewport-fit=cover`, tinggi `100dvh`, padding `env(safe-area-inset-*)`, `overscroll-behavior: contain`, `-webkit-tap-highlight-color: transparent`, `theme-color` `#060B19`.
- **Font:** Google Fonts dengan fallback sistem — Plus Jakarta Sans (UI) dan JetBrains Mono (angka besar). Seluruh angka memakai `font-variant-numeric: tabular-nums`.
- **Clipboard:** `navigator.clipboard.writeText` dengan fallback `textarea` + `document.execCommand('copy')`, karena pratinjau AI Studio berjalan di dalam iframe dan izin clipboard dapat ditolak.
- **Penyimpanan opsional:** simpan input terakhir ke `localStorage` di dalam try/catch; aplikasi tetap harus jalan jika penyimpanan ditolak.

## 3. Arah Desain — Tactile Dark-Glass Telemetry (Anti-Slop)

Hindari kalkulator generik. Hierarki dibangun dari ukuran angka, kontras, dan ruang kosong — bukan dari dekorasi. Dilarang: gradien ungu, kotak abu datar, ikon dekoratif berlebihan, bayangan tebal.

| Token | Nilai |
| --- | --- |
| Canvas | `#060B19` → `#0A1128`, radial glow cyan 8–12% di kiri atas |
| Kartu | `rgba(16,26,52,0.72)`, `backdrop-blur-xl`, border 1 px `rgba(56,189,248,0.18)`, inner top highlight `inset 0 1px 0 rgba(255,255,255,0.06)` |
| Aksen | gradasi `#00D2FF` → `#0066FF` (arc gauge, tab aktif, angka utama, tombol) |
| Semantik | Emerald `#10B981` valid · Amber `#F59E0B` aturan khusus · Rose `#F43F5E` peringatan/error |
| Teks | primer `#E6EDF7` · sekunder `#8FA3C4` · redup `#5C7099` |
| Radius | kartu 24 px · kontrol 14 px · pill penuh |

**Gradient Shift Button:** background gradasi dengan `background-size: 200% 200%`; `background-position` bergeser mulus (transisi 500 ms) saat hover dan saat ditekan, `whileTap` scale 0.97, glow lembut berwarna cyan. Tombol sekunder (Reset) berupa outline kaca dengan perilaku sama.

**Kartu:** muncul berurutan (stagger) dan memiliki efek border luminosity + subtle lift saat hover/sentuh.

**Urutan layout (atas ke bawah):** Header (nama app + tombol Reset ikon) → Live Telemetry Result Card → Input Global → Tab Mode → Panel mode aktif → catatan kaki kecil. Saat Result Card keluar dari layar (IntersectionObserver dengan root = kontainer gulir), tampilkan *Compact Sticky Bar* di atas yang memuat Total Harga dan ml Bibit agar hasil selalu terlihat saat mengetik.

## 4. Input Global (Selalu Tersedia)

1. **Jenis Transaksi** (segmented toggle dengan `layoutId`): `Isi Ulang (Botol Sendiri)` → `hargaBotol = 0`; `Botol Baru` → munculkan input **Harga Botol (Rp)**, default `10000`, bebas diketik.
2. **Harga Bibit per ml (Rp):** input numerik (default `3000`) + pills `2.000 · 2.500 · 3.000 · 3.500 · 5.000 · 8.000`.
3. **Ukuran Botol (ml):** pills `15 · 20 · 30 · 50 · 100` + pill **Manual** yang membuka input ml (contoh `60`). Default `30`.

**Perilaku input:** input Rupiah hanya menerima digit dan menampilkan pemisah ribuan titik saat mengetik (`10.000`); input ml menerima koma atau titik sebagai desimal. Kosong dianggap belum diisi (bukan `NaN`). Batas: Rupiah ≤ 100.000.000, ml ≤ 1.000. Pill yang nilainya sama dengan input aktif tampil terpilih; mengetik nilai lain melepas pilihan pill. Gunakan `inputMode` numerik/desimal dan ukuran font input minimal 16 px.

## 5. MODE 1 — Takaran Standar, Rasio, Persentase (Ukuran Botol → Harga)

Sub-pilihan metode (segmented): **Preset Kualitas · Rasio a : b · Persentase %**.

**Helper pembulatan:**

```ts
const roundHalf = (x: number) => Math.round(x * 2) / 2;         // terdekat, kelipatan 0,5
const floorHalf = (x: number) => Math.floor(x * 2 + 1e-9) / 2;  // ke bawah, kelipatan 0,5
```

**A. Preset Kualitas.** Simpan dalam satu objek konfigurasi `PRESET_TABLE` agar mudah diubah. Tiap kartu preset menampilkan pratinjau langsung ml bibit dan total harga untuk ukuran botol terpilih.

| Ukuran | Low (1 : 2 · 33,3%) | Medium (1 : 1 · 50%) | High (2 : 1 · Premium) |
| --- | --- | --- | --- |
| 15 ml | 5 | 7,5 | 10,5 † |
| 20 ml | 6,5 | 10 | 15 |
| 30 ml | 10 | 15 | 20 |
| 50 ml | 16,5 | 25 | **35 atau 30 (aturan khusus)** |
| 100 ml | 33,5 | 50 | 70 |
| Manual `u` | `roundHalf(u / 3)` | `u × 0,5` | `roundHalf(u × 0,7)` † |

† Nilai yang tidak tercantum di PRD v1.0 memakai fallback ini (High ≈ 70%). Jangan diubah tanpa diminta.

**Aturan Khusus High 50 ml (otomatis):** jika `hargaBibitPerMl <= 3000` → `ml_bibit = 35` (absolut 15); jika `> 3000` → `ml_bibit = 30` (absolut 20). Tampilkan badge amber: *“Aturan High 50ml: Bibit ≤ Rp3.000 = 35ml | ≥ Rp3.500 = 30ml”* dan tandai aturan mana yang sedang aktif.

**B. Rasio a : b.** Dua input angka (bibit `a`, pelarut `b`); syarat `a ≥ 0`, `b ≥ 0`, `a + b > 0`. `ml_bibit = (ukuran × a) / (a + b)`. Tanpa pembulatan.

**C. Persentase.** Input persen (0–100). `ml_bibit = (persen × ukuran) / 100`. Tanpa pembulatan.

**Output Mode 1:**

```
ml_absolut        = ukuran - ml_bibit
persentase_aktual = (ml_bibit / ukuran) * 100
harga_bibit       = Math.round(ml_bibit * hargaBibitPerMl)
total_bayar       = harga_bibit + hargaBotol
```

**Rasio tampil:** untuk preset tampilkan label (1 : 2, 1 : 1, 2 : 1) beserta persentase aktual; untuk metode lain tampilkan rasio sederhana via GCD dari `(ml × 2)` jika bibit dan absolut kelipatan 0,5 (contoh 9 : 21 → 3 : 7), selain itu tampilkan persentase saja.

## 6. MODE 2 — Dari Uang Pelanggan (Anggaran Rp → ml Bibit)

**Input:** `uangKonsumen` (Rp, + pills `15.000 · 20.000 · 30.000 · 40.000 · 50.000 · 70.000`), `hargaBotol` (0 jika Isi Ulang), `hargaBibitPerMl`, dan toggle **“Cek ke ukuran botol”** (default aktif, memakai Ukuran Botol global).

**Rumus (wajib persis):**

```
dana_bibit     = uangKonsumen - hargaBotol
ml_bibit_raw   = dana_bibit / hargaBibitPerMl
ml_bibit_final = Math.floor(ml_bibit_raw * 2) / 2    // 14,29→14 · 11,67→11,5 · 6,25→6
harga_bibit    = ml_bibit_final * hargaBibitPerMl
total_bayar    = harga_bibit + hargaBotol
sisa_uang      = uangKonsumen - total_bayar           // selisih pembulatan, tidak terpakai
```

Jika toggle cek aktif: `ml_absolut = ukuran - ml_bibit_final`, `persentase = ml_bibit_final / ukuran × 100`, lalu tampilkan estimasi kualitas: `≤ 41,66%` **Low**, `41,67–58,33%` **Medium**, `> 58,33%` **High** (beri label “estimasi”, bukan standar baku).

**Kondisi khusus:**

- `hargaBibitPerMl <= 0` → pesan rose “Isi harga bibit per ml”; hasil `—`.
- `dana_bibit <= 0` → peringatan rose: “Uang belum mencukupi harga botol (kurang Rp X)”; hasil `—`.
- `ml_bibit_final = 0` → peringatan amber: “Dana belum cukup untuk 0,5 ml bibit (minimal Rp X)”.
- `ml_bibit_final > ukuran` (toggle aktif) → banner rose **“Melebihi kapasitas botol!”**; `ml_absolut` tidak ditampilkan dan tombol Salin dinonaktifkan.
- `ml_bibit_final ≤ ukuran` (toggle aktif) → badge emerald “Muat di botol” beserta estimasi kualitas dan persentasenya.

## 7. MODE 3 — Tabel Cepat Interaktif (Isi Ulang, Tanpa Botol)

- **Baris:** harga bibit per ml `2.000 · 2.500 · 3.000 · 3.500 · 4.000 · 5.000 · 6.000 · 7.000 · 8.000 · 20.000`. **Kolom:** uang pelanggan `10.000 · 15.000 · 20.000 · 25.000 · 30.000 · 35.000 · 40.000 · 45.000 · 50.000 · 60.000`.
- **Isi sel:** `floorHalf(uang / hargaBibit)` dalam ml (contoh `13`, `11,5`). Tabel ini selalu isi ulang dan tidak terpengaruh toggle transaksi (beri label yang jelas).
- **Layout:** area gulir horizontal (`data-lenis-prevent`) dengan header kolom dan kolom pertama *sticky*; tinggi sel minimal 44 px; heatmap cyan sangat halus berdasarkan nilai ml.
- **Interaksi:** mengetuk sel menyorot baris dan kolomnya (efek crosshair) dan memunculkan kartu konfirmasi: “Uang Rp40.000 · Bibit Rp3.000/ml → 13 ml · Sisa Rp1.000” dengan tombol gradient **“Gunakan Nilai Ini”**. Tombol itu mengisi Mode 2 (uang, harga bibit, transaksi = Isi Ulang), berpindah ke tab Mode 2, dan menggulir mulus ke atas (`lenis.scrollTo(0)`). Mengetuk sel yang sama lagi membatalkan sorotan.

## 8. Live Telemetry Result Card & Aksi

- **SVG Radial Arc Gauge** (±270°): track redup, segmen Bibit (gradasi cyan → cobalt) dan segmen Absolut (biru-slate redup) beranimasi halus saat nilai berubah; di tengah tampil persentase bibit besar. Mode 2 tanpa ukuran botol: arc kosong dengan teks “Pilih ukuran botol”.
- **Angka besar (tabular-nums):** Total Harga (Rp, ukuran terbesar, gradasi aksen), Bibit (ml), Absolut (ml), Persentase/Rasio. Di bawahnya, rincian: Harga Bibit, Harga Botol, Total; Mode 2 menambah Sisa Uang. Animasi hitung (maks. 250 ms) harus selalu berakhir tepat di nilai akurat.
- **Verifikasi:** badge emerald “✓ Terverifikasi: Bibit + Absolut = Ukuran Botol” (toleransi 0,001 ml); badge rose bila tidak sama.
- **Mode 3:** kartu menampilkan hasil sel terpilih; jika belum ada, tampilkan empty state “Ketuk sel pada tabel”.
- **Salin Rincian Racikan** (tombol gradient utama): menyalin teks berikut lalu menampilkan toast animasi (“Rincian disalin”, otomatis hilang 2,2 dtk, atribut `aria-live` polite). Nonaktif bila hasil tidak valid.

```
UCHI SCENT CALC — Rincian Racikan
Transaksi : Isi Ulang (Botol Sendiri)
Ukuran    : 50 ml
Kualitas  : High (2 : 1)
Bibit     : 35 ml × Rp3.000 = Rp105.000
Absolut   : 15 ml
Komposisi : 70% bibit / 30% absolut
Botol     : Rp0
TOTAL     : Rp105.000
```

Baris `Kualitas` mengikuti metode: Preset → nama preset; Rasio → `Manual 3 : 7`; Persen → `Manual 30%`; Mode 2 → `Estimasi High`. Mode 2 menambahkan baris `Uang Pelanggan` dan `Sisa`.

- **Reset:** mengembalikan semua input ke default (Isi Ulang, bibit 3.000, ukuran 30 ml, Mode 1 Preset Medium, uang 40.000) dan menampilkan toast “Dikembalikan ke default”.

## 9. Validasi & Edge Case

- Jangan pernah menampilkan `NaN`, `Infinity`, atau angka negatif; gunakan `—` dan pesan yang jelas.
- Rose untuk input kurang/invalid, amber untuk info aturan khusus, emerald untuk validasi lolos.
- `ukuran <= 0`, `hargaBibitPerMl <= 0`, atau rasio/persen tidak valid → hasil `—` dan Salin nonaktif.
- Semua uang dihitung sebagai bilangan bulat Rupiah (`Math.round` hanya pada `harga_bibit` Mode 1).
- Perubahan input langsung memperbarui hasil (real-time); tidak ada tombol Hitung.

## 10. Aksesibilitas

Target sentuh ≥ 44 px; pills dan segmented toggle memakai peran radiogroup atau `aria-pressed`; fokus keyboard terlihat (ring cyan); kontras teks ≥ 4,5 : 1; area hasil dibungkus `aria-live` polite; ikon dekoratif `aria-hidden`.

## 11. Uji Penerimaan (Wajib Lolos)

Jalankan sebagai `console.assert` self-test saat aplikasi dimuat (mode dev) terhadap fungsi murni.

**Mode 1**

| # | Skenario | Bibit (ml) | Absolut (ml) | % | Harga Bibit | Total |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Isi ulang · 30 ml · Low · Rp3.000 | 10 | 20 | 33,3 | 30.000 | 30.000 |
| 2 | Isi ulang · 20 ml · Low · Rp3.000 | 6,5 | 13,5 | 32,5 | 19.500 | 19.500 |
| 3 | Botol baru Rp10.000 · 30 ml · Medium · Rp3.000 | 15 | 15 | 50 | 45.000 | 55.000 |
| 4 | Isi ulang · 50 ml · High · Rp3.000 | 35 | 15 | 70 | 105.000 | 105.000 |
| 5 | Isi ulang · 50 ml · High · Rp3.500 | 30 | 20 | 60 | 105.000 | 105.000 |
| 6 | Isi ulang · 50 ml · High · Rp3.250 | 30 | 20 | 60 | 97.500 | 97.500 |
| 7 | Isi ulang · 100 ml · High · Rp2.500 | 70 | 30 | 70 | 175.000 | 175.000 |
| 8 | Isi ulang · 30 ml · Rasio 3 : 7 · Rp3.000 | 9 | 21 | 30 | 27.000 | 27.000 |
| 9 | Isi ulang · 50 ml · 30% · Rp3.000 | 15 | 35 | 30 | 45.000 | 45.000 |
| 10 | Isi ulang · 20 ml · Rasio 2 : 1 · Rp3.000 | 13,33 | 6,67 | 66,7 | 40.000 | 40.000 |

**Mode 2**

| # | Skenario | Hasil |
| --- | --- | --- |
| 11 | Rp40.000 · isi ulang · Rp2.800/ml | 14 ml · harga bibit Rp39.200 · sisa Rp800 |
| 12 | Rp35.000 · isi ulang · Rp3.000/ml | 11,5 ml · harga bibit Rp34.500 · sisa Rp500 |
| 13 | Rp25.000 · isi ulang · Rp4.000/ml | 6 ml · harga bibit Rp24.000 · sisa Rp1.000 |
| 14 | Rp70.000 · botol baru Rp10.000 · Rp3.000/ml · ukuran 30 ml | 20 ml · absolut 10 ml · 66,7% · estimasi High · sisa Rp0 |
| 15 | Rp8.000 · botol baru Rp10.000 | peringatan “kurang Rp2.000”, hasil — |
| 16 | Rp100.000 · isi ulang · Rp3.000/ml · ukuran 20 ml | 33 ml → banner “Melebihi kapasitas botol!” |

**Mode 3 (isi sel):** `2.000 × 10.000 = 5` · `20.000 × 10.000 = 0,5` · `3.000 × 40.000 = 13` · `3.500 × 50.000 = 14` · `7.000 × 45.000 = 6` · `5.000 × 60.000 = 12`.

## 12. Definition of Done

- Satu file `App.tsx` lengkap, berjalan tanpa error di AI Studio Build; tidak ada import di luar daftar pada bagian 2.
- Seluruh 16 uji penerimaan dan 6 sel Mode 3 menghasilkan nilai persis seperti tabel.
- Lenis aktif pada kontainer gulir utama dan tidak mengganggu gulir horizontal tabel.
- Hanya Bahasa Indonesia; tidak ada teks lorem atau placeholder; tidak ada tombol yang tidak berfungsi.
- Tampil rapi pada 360, 390, dan 430 px, serta pada desktop (frame ponsel).
