package com.example.domain

import java.lang.Math
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

// ===== KONFIGURASI: satu-satunya tempat mengubah aturan =====
const val KELIPATAN_HARGA = 5000L
const val ARAH_TERDEKAT = true // 'terdekat' = true, 'atas' = false
const val STEP_ML = 0.5
const val MAKS_BIBIT = 3
const val MAKS_BAGIAN = 99
const val HARGA_ABSOLUT_DEFAULT = 700L
const val HARGA_ALKOHOL_DEFAULT = 0L
const val EPS = 1e-9

const val MAX_RUPIAH = 100_000_000L
const val MAX_ML = 1000.0

enum class TransactionType(val label: String) {
  ISI_ULANG("Isi Ulang"),
  BOTOL_BARU("Botol Baru"),
}

enum class CalculatorMode(val label: String) {
  MODE_1_TAKARAN("Takaran"),
  MODE_2_ANGGARAN("Anggaran"),
  MODE_3_TABEL("Tabel Cepat"),
}

enum class Mode1Method(val label: String) {
  PRESET("Preset"),
  RASIO("Rasio"),
  PERSEN("%"),
}

enum class PresetQuality(
  val title: String,
  val ratioLabel: String,
) {
  LOW("Low", "1 : 2"),
  MEDIUM("Medium", "1 : 1"),
  HIGH("High", "2 : 1"),
}

enum class SolventType(val label: String) {
  ALKOHOL("Alkohol"),
  ABSOLUT("Absolut"),
}

val PRICE_PILLS = listOf(2000L, 2500L, 3000L, 3500L, 5000L, 8000L)
val BOTTLE_PILLS = listOf(15.0, 20.0, 30.0, 50.0, 100.0)
val BUDGET_PILLS = listOf(15000L, 20000L, 30000L, 40000L, 50000L, 70000L)
val RASIO_PILLS = listOf(
  1.0 to 4.0,
  1.0 to 2.0,
  1.0 to 1.0,
  2.0 to 1.0,
  3.0 to 7.0,
  7.0 to 3.0,
)
val PERSEN_PILLS = listOf(20, 30, 40, 50, 60, 70)

val MATRIX_PRICES = listOf(2000L, 2500L, 3000L, 3500L, 5000L, 8000L)
val MATRIX_AMOUNTS = listOf(15000L, 20000L, 30000L, 40000L, 50000L, 70000L)

data class PresetBottleSpec(
  val low: Double,
  val medium: Double,
  val highNormal: Double,
  val highOver3000: Double? = null,
)

val PRESET_TABLE: Map<Double, PresetBottleSpec> = mapOf(
  15.0 to PresetBottleSpec(low = 5.0, medium = 7.5, highNormal = 10.5),
  20.0 to PresetBottleSpec(low = 6.5, medium = 10.0, highNormal = 15.0),
  30.0 to PresetBottleSpec(low = 10.0, medium = 15.0, highNormal = 20.0),
  50.0 to PresetBottleSpec(low = 16.5, medium = 25.0, highNormal = 35.0, highOver3000 = 30.0),
  100.0 to PresetBottleSpec(low = 33.5, medium = 50.0, highNormal = 70.0),
)

private val ID_LOCALE = Locale.forLanguageTag("id-ID")

// ===== HELPER PEMBULATAN =====
fun roundHalf(x: Double): Double = Math.round(x * 2.0 + EPS) / 2.0

fun snap(x: Double, step: Double): Double {
  val snappedCount = if (ARAH_TERDEKAT) {
    Math.round(x / step + EPS)
  } else {
    ceil(x / step - EPS).toLong()
  }
  return snappedCount * step
}

fun snapBibit(x: Double): Double = snap(x, STEP_ML)

fun snapHarga(x: Double): Long = snap(x, KELIPATAN_HARGA.toDouble()).toLong()

fun floorHarga(x: Long): Long = floor(x.toDouble() / KELIPATAN_HARGA + EPS).toLong() * KELIPATAN_HARGA

// ===== FORMATTER =====
fun formatRp(amount: Long): String {
  val fmt = NumberFormat.getIntegerInstance(ID_LOCALE)
  return if (amount < 0L) {
    "-Rp${fmt.format(abs(amount))}"
  } else {
    "Rp${fmt.format(amount)}"
  }
}

fun formatSignedRp(amount: Long): String {
  val fmt = NumberFormat.getIntegerInstance(ID_LOCALE)
  return when {
    amount > 0L -> "+Rp${fmt.format(amount)}"
    amount < 0L -> "-Rp${fmt.format(abs(amount))}"
    else -> "Rp0"
  }
}

fun formatCompactK(amount: Long): String {
  val k = amount / 1000.0
  return if (k % 1.0 == 0.0) "${k.toLong()}rb" else "${formatMl(k)}rb"
}

fun formatMl(value: Double): String {
  val clean = if (abs(value) < 1e-9) 0.0 else value
  val symbols = DecimalFormatSymbols(ID_LOCALE)
  val df = DecimalFormat("0.##", symbols).apply { roundingMode = RoundingMode.HALF_UP }
  return df.format(clean)
}

fun formatPercent(value: Double): String {
  val clean = if (abs(value) < 1e-9) 0.0 else value
  val symbols = DecimalFormatSymbols(ID_LOCALE)
  val df = DecimalFormat("0.#", symbols).apply { roundingMode = RoundingMode.HALF_UP }
  return df.format(clean)
}

fun parseDecimalInput(raw: String): Double? {
  val normalized = raw.trim().replace(',', '.')
  if (normalized.isEmpty()) return null
  return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}

fun bibitLetter(index: Int): Char = ('A'.code + index).toChar()

// ===== KONTEKS & HASIL INTI =====
data class Bibit(
  val harga: Long,
  val bagian: Int = 1,
)

data class BibitAllocation(
  val ml: Double,
  val rp: Long,
)

data class Ctx(
  val botol: Long,
  val bibit: List<Bibit>,
  val hPelarut: Long,
  val ukuran: Double,
)

fun hargaRata(bibit: List<Bibit>): Double {
  val totalBagian = bibit.sumOf { it.bagian }.toDouble()
  if (totalBagian <= 0.0) return 0.0
  val totalNilai = bibit.sumOf { it.harga.toDouble() * it.bagian }
  return totalNilai / totalBagian
}

// Bagi total ml bibit x ke tiap bibit menurut bagian; tiap hasil kelipatan STEP_ML, jumlah = x persis.
// Metode sisa terbesar; seri -> bagian lebih besar dulu, lalu urutan slot (A, B, C).
fun bagiBibit(x: Double, bibit: List<Bibit>): List<Double> {
  if (bibit.isEmpty()) return emptyList()
  val unit = Math.round(x / STEP_ML)
  val totalBagian = bibit.sumOf { it.bagian }.toLong().coerceAtLeast(1L)
  val lantai = IntArray(bibit.size) { i -> ((unit * bibit[i].bagian) / totalBagian).toInt() }
  val pecahan = LongArray(bibit.size) { i -> (unit * bibit[i].bagian) % totalBagian }
  var sisa = (unit - lantai.sum()).toInt()
  val urut = bibit.indices.sortedWith(
    compareByDescending<Int> { pecahan[it] }
      .thenByDescending { bibit[it].bagian }
      .thenBy { it },
  )
  var k = 0
  while (sisa > 0 && k < urut.size) {
    lantai[urut[k]]++
    k++
    sisa--
  }
  return lantai.map { it * STEP_ML }
}

enum class GagalKode {
  INPUT,
  HARGA_PELARUT,
  KURANG,
  NOL,
  PENUH,
}

sealed class Hasil {
  data class Gagal(
    val kode: GagalKode,
    val minimal: Long? = null,
    val slot: Int? = null,
  ) : Hasil()

  data class Sukses(
    val bibit: Double,
    val perBibit: List<BibitAllocation>,
    val pelarut: Double,
    val persen: Double,
    val rpBibit: Long,
    val rpPelarut: Long,
    val rpBotol: Long,
    val pembulatan: Long,
    val total: Long,
  ) : Hasil() {
    fun checkInvariants(ukuran: Double): Boolean {
      val sumMl = abs((bibit + pelarut) - ukuran) <= 0.001
      val sumPerBibitMl = abs(perBibit.sumOf { it.ml } - bibit) <= 0.001
      val allHalfStep = perBibit.all { it.ml >= -EPS && abs(roundHalf(it.ml) - it.ml) <= 1e-6 }
      val bibitHalfStep = bibit >= -EPS && abs(roundHalf(bibit) - bibit) <= 1e-6
      val pelarutHalfStep = pelarut >= -EPS && abs(roundHalf(pelarut) - pelarut) <= 1e-6
      val sumPerBibitRp = perBibit.sumOf { it.rp } == rpBibit
      val mod5000 = total % KELIPATAN_HARGA == 0L
      val sumRp = (rpBibit + rpPelarut + rpBotol + pembulatan) == total
      return sumMl && sumPerBibitMl && allHalfStep && bibitHalfStep && pelarutHalfStep &&
        sumPerBibitRp && mod5000 && sumRp
    }
  }
}

fun estimasiKualitas(persen: Double): String = when {
  persen <= 41.66 + 1e-6 -> "Low"
  persen <= 58.33 + 1e-6 -> "Medium"
  else -> "High"
}

fun hargaMinimal(c: Ctx): Long {
  val hr = hargaRata(c.bibit)
  var p = maxOf(
    KELIPATAN_HARGA,
    ceil((c.botol + c.ukuran * c.hPelarut) / KELIPATAN_HARGA.toDouble() - EPS).toLong() * KELIPATAN_HARGA,
  )
  while (snapBibit((p - c.botol - c.ukuran * c.hPelarut) / (hr - c.hPelarut)) < STEP_ML && p < MAX_RUPIAH) {
    p += KELIPATAN_HARGA
  }
  return p
}

fun rakit(x: Double, p: Long, c: Ctx): Hasil.Sukses {
  val mlList = bagiBibit(x, c.bibit)
  val rpList = mlList.mapIndexed { i, m -> Math.round(m * c.bibit[i].harga.toDouble()) }
  val rpBibit = rpList.sum()
  val pelarut = (c.ukuran - x).coerceAtLeast(0.0)
  val rpPelarut = Math.round(pelarut * c.hPelarut.toDouble())
  return Hasil.Sukses(
    bibit = x,
    perBibit = mlList.mapIndexed { i, m -> BibitAllocation(ml = m, rp = rpList[i]) },
    pelarut = pelarut,
    persen = (x / c.ukuran) * 100.0,
    rpBibit = rpBibit,
    rpPelarut = rpPelarut,
    rpBotol = c.botol,
    pembulatan = p - (c.botol + rpBibit + rpPelarut),
    total = p,
  )
}

fun selesaikan(p: Long, c: Ctx, jepit: Boolean = false): Hasil {
  if (!(c.ukuran > 0.0) || c.botol < 0L || c.bibit.isEmpty()) {
    return Hasil.Gagal(GagalKode.INPUT)
  }
  val kosong = c.bibit.indexOfFirst { !(it.harga > 0L) }
  if (kosong >= 0) {
    return Hasil.Gagal(GagalKode.INPUT, slot = kosong)
  }
  val hr = hargaRata(c.bibit)
  if (hr <= c.hPelarut.toDouble()) {
    return Hasil.Gagal(GagalKode.HARGA_PELARUT)
  }

  val dana = p.toDouble() - c.botol.toDouble() - c.ukuran * c.hPelarut.toDouble()
  var x0 = snapBibit(dana / (hr - c.hPelarut.toDouble()))
  if (jepit) {
    x0 = x0.coerceIn(0.0, c.ukuran)
  } else {
    if (x0 > c.ukuran + EPS) return Hasil.Gagal(GagalKode.PENUH)
    if (x0 <= 0.0 + EPS) {
      return Hasil.Gagal(
        kode = if (dana < 0.0) GagalKode.KURANG else GagalKode.NOL,
        minimal = hargaMinimal(c),
      )
    }
  }

  val bawah = if (jepit) 0.0 else STEP_ML
  var terbaik: Hasil.Sukses? = null
  for (d in doubleArrayOf(0.0, 0.5, -0.5, 1.0, -1.0)) {
    val x = x0 + d
    if (x < bawah - EPS || x > c.ukuran + EPS) continue
    val r = rakit(x, p, c)
    if (terbaik == null || abs(r.pembulatan) < abs(terbaik.pembulatan)) {
      terbaik = r
    }
  }
  return terbaik ?: rakit(x0.coerceIn(bawah, c.ukuran), p, c)
}

fun resolvePresetTargetMl(
  ukuranMl: Double,
  quality: PresetQuality,
  hargaRataBibit: Double,
): Double {
  val spec = PRESET_TABLE[ukuranMl]
  if (spec != null) {
    return when (quality) {
      PresetQuality.LOW -> spec.low
      PresetQuality.MEDIUM -> spec.medium
      PresetQuality.HIGH -> {
        if (spec.highOver3000 != null && hargaRataBibit > 3000.0) {
          spec.highOver3000
        } else {
          spec.highNormal
        }
      }
    }
  }
  return when (quality) {
    PresetQuality.LOW -> roundHalf(ukuranMl / 3.0)
    PresetQuality.MEDIUM -> roundHalf(ukuranMl * 0.5)
    PresetQuality.HIGH -> roundHalf(ukuranMl * 0.7)
  }
}

fun calcMode1(c: Ctx, target: Double): Hasil {
  if (!(c.ukuran > 0.0) || c.botol < 0L || c.bibit.isEmpty() || !target.isFinite() || target < 0.0) {
    return Hasil.Gagal(GagalKode.INPUT)
  }
  val kosong = c.bibit.indexOfFirst { !(it.harga > 0L) }
  if (kosong >= 0) {
    return Hasil.Gagal(GagalKode.INPUT, slot = kosong)
  }
  val hr = hargaRata(c.bibit)
  if (hr <= c.hPelarut.toDouble()) {
    return Hasil.Gagal(GagalKode.HARGA_PELARUT)
  }
  val mentah = c.botol.toDouble() + target * hr + (c.ukuran - target) * c.hPelarut.toDouble()
  return selesaikan(snapHarga(mentah), c, jepit = true)
}

data class Mode2Output(
  val hasil: Hasil,
  val uang: Long,
  val dibayar: Long,
  val kembalian: Long,
)

fun calcMode2(uang: Long, c: Ctx): Mode2Output {
  if (!(c.ukuran > 0.0) || c.botol < 0L || c.bibit.isEmpty()) {
    return Mode2Output(
      hasil = Hasil.Gagal(GagalKode.INPUT),
      uang = uang,
      dibayar = 0L,
      kembalian = 0L,
    )
  }
  val kosong = c.bibit.indexOfFirst { !(it.harga > 0L) }
  if (kosong >= 0) {
    return Mode2Output(
      hasil = Hasil.Gagal(GagalKode.INPUT, slot = kosong),
      uang = uang,
      dibayar = 0L,
      kembalian = 0L,
    )
  }
  if (uang <= 0L) {
    return Mode2Output(
      hasil = Hasil.Gagal(GagalKode.INPUT),
      uang = uang,
      dibayar = 0L,
      kembalian = 0L,
    )
  }
  val dibayar = floorHarga(uang)
  return Mode2Output(
    hasil = selesaikan(dibayar, c, jepit = false),
    uang = uang,
    dibayar = dibayar,
    kembalian = uang - dibayar,
  )
}

data class MatrixCell(
  val rowIndex: Int,
  val colIndex: Int,
  val hargaBibitPerMl: Long,
  val uangPelanggan: Long,
  val hasil: Hasil,
)

fun buildMatrix(
  ukuran: Double,
  hPelarut: Long,
  prices: List<Long> = MATRIX_PRICES,
  amounts: List<Long> = MATRIX_AMOUNTS,
): List<List<MatrixCell>> {
  return prices.mapIndexed { rIdx, price ->
    amounts.mapIndexed { cIdx, amount ->
      val cellCtx = Ctx(
        botol = 0L,
        bibit = listOf(Bibit(harga = price, bagian = 1)),
        hPelarut = hPelarut,
        ukuran = ukuran,
      )
      MatrixCell(
        rowIndex = rIdx,
        colIndex = cIdx,
        hargaBibitPerMl = price,
        uangPelanggan = amount,
        hasil = selesaikan(amount, cellCtx, jepit = false),
      )
    }
  }
}

enum class TelemetrySeverity {
  Valid,
  Warning,
  Error,
}

fun buildZeroBibitWarning(perBibit: List<BibitAllocation>): String? {
  if (perBibit.size <= 1) return null
  val zeroLetters = perBibit.mapIndexedNotNull { idx, alloc ->
    if (alloc.ml <= EPS) bibitLetter(idx).toString() else null
  }
  if (zeroLetters.isEmpty()) return null
  val joined = when (zeroLetters.size) {
    1 -> zeroLetters[0]
    else -> zeroLetters.dropLast(1).joinToString(", ") + " dan " + zeroLetters.last()
  }
  return "Bibit $joined kebagian 0 ml"
}

fun buildCopyText(
  transactionType: TransactionType,
  ukuranMl: Double,
  solventType: SolventType,
  kualitasLabel: String,
  bibitList: List<Bibit>,
  hPelarut: Long,
  hasil: Hasil.Sukses,
  uangMode2: Long? = null,
  kembalianMode2: Long? = null,
): String {
  val pctBibit = formatPercent(hasil.persen)
  val pctPelarut = formatPercent((hasil.pelarut / ukuranMl) * 100.0)
  val solventNameLower = solventType.label.lowercase()

  return buildString {
    appendLine("UCHI SCENT CALC — Rincian Racikan")
    appendLine("Transaksi  : ${transactionType.label}")
    appendLine("Ukuran     : ${formatMl(ukuranMl)} ml")
    appendLine("Pelarut    : ${solventType.label}")
    appendLine("Kualitas   : $kualitasLabel")
    if (bibitList.size > 1) {
      val ratioPart = bibitList.mapIndexed { idx, b -> "${bibitLetter(idx)} ${b.bagian}" }.joinToString(" : ")
      val avgRounded = Math.round(hargaRata(bibitList))
      appendLine("Mix Bibit  : $ratioPart (rata-rata ${formatRp(avgRounded)}/ml)")
      hasil.perBibit.forEachIndexed { idx, alloc ->
        val letter = bibitLetter(idx)
        val price = bibitList[idx].harga
        if (alloc.ml <= EPS) {
          appendLine("Bibit $letter    : 0 ml")
        } else {
          appendLine("Bibit $letter    : ${formatMl(alloc.ml)} ml × ${formatRp(price)} = ${formatRp(alloc.rp)}")
        }
      }
    } else {
      val price = bibitList.firstOrNull()?.harga ?: 0L
      appendLine("Bibit      : ${formatMl(hasil.bibit)} ml × ${formatRp(price)} = ${formatRp(hasil.rpBibit)}")
    }
    val pelarutLineLabel = solventType.label.padEnd(11, ' ')
    if (hPelarut > 0L) {
      appendLine("$pelarutLineLabel: ${formatMl(hasil.pelarut)} ml × ${formatRp(hPelarut)} = ${formatRp(hasil.rpPelarut)}")
    } else {
      appendLine("$pelarutLineLabel: ${formatMl(hasil.pelarut)} ml")
    }
    appendLine("Komposisi  : $pctBibit% bibit / $pctPelarut% $solventNameLower")
    appendLine("Botol      : ${formatRp(hasil.rpBotol)}")
    appendLine("Pembulatan : ${formatSignedRp(hasil.pembulatan)}")
    if (uangMode2 != null) {
      appendLine("Uang       : ${formatRp(uangMode2)}")
      if (kembalianMode2 != null && kembalianMode2 > 0L) {
        appendLine("Kembalian  : ${formatRp(kembalianMode2)}")
      }
    }
    append("TOTAL      : ${formatRp(hasil.total)}")
  }
}
