package com.example.domain

import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToLong

enum class TransactionType(val label: String) {
  ISI_ULANG("Isi Ulang (Botol Sendiri)"),
  BOTOL_BARU("Botol Baru"),
}

enum class CalculatorMode(val label: String) {
  MODE_1_TAKARAN("Takaran"),
  MODE_2_ANGGARAN("Anggaran"),
  MODE_3_TABEL("Tabel Cepat"),
}

enum class Mode1Method(val label: String) {
  PRESET("Preset Kualitas"),
  RASIO("Rasio a : b"),
  PERSEN("Persentase %"),
}

enum class PresetQuality(
  val title: String,
  val ratioLabel: String,
  val subtitle: String,
) {
  LOW("Low", "1 : 2", "Ringan (~33%)"),
  MEDIUM("Medium", "1 : 1", "Seimbang (50%)"),
  HIGH("High", "2 : 1", "Pekat (Premium)"),
}

val PRICE_PILLS = listOf(2000L, 2500L, 3000L, 3500L, 5000L, 8000L)
val BOTTLE_PILLS = listOf(15.0, 20.0, 30.0, 50.0, 100.0)
val BUDGET_PILLS = listOf(15000L, 20000L, 30000L, 40000L, 50000L, 70000L)

val MATRIX_PRICES = listOf(
  2000L, 2500L, 3000L, 3500L, 4000L,
  5000L, 6000L, 7000L, 8000L, 20000L,
)

val MATRIX_AMOUNTS = listOf(
  10000L, 15000L, 20000L, 25000L, 30000L,
  35000L, 40000L, 45000L, 50000L, 60000L,
)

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

const val MAX_RUPIAH = 100_000_000L
const val MAX_ML = 1000.0

private val ID_LOCALE = Locale("id", "ID")

fun roundHalf(x: Double): Double = floor(x * 2.0 + 0.5) / 2.0

fun floorHalf(x: Double): Double = floor(x * 2.0 + 1e-9) / 2.0

fun roundRupiah(x: Double): Long = floor(x + 0.5).toLong()

fun gcd(a: Long, b: Long): Long {
  var x = abs(a)
  var y = abs(b)
  while (y != 0L) {
    val t = x % y
    x = y
    y = t
  }
  return if (x == 0L) 1L else x
}

fun formatRp(amount: Long): String {
  val fmt = NumberFormat.getIntegerInstance(ID_LOCALE)
  return "Rp${fmt.format(amount)}"
}

fun formatThousands(amount: Long): String {
  val fmt = NumberFormat.getIntegerInstance(ID_LOCALE)
  return fmt.format(amount)
}

fun formatMl(value: Double): String {
  val clean = if (abs(value) < 1e-9) 0.0 else value
  val symbols = DecimalFormatSymbols(ID_LOCALE)
  val df = DecimalFormat("0.##", symbols).apply {
    roundingMode = RoundingMode.HALF_UP
  }
  return df.format(clean)
}

fun formatPercent(value: Double): String {
  val clean = if (abs(value) < 1e-9) 0.0 else value
  val symbols = DecimalFormatSymbols(ID_LOCALE)
  val df = DecimalFormat("0.#", symbols).apply {
    roundingMode = RoundingMode.HALF_UP
  }
  return df.format(clean)
}

fun parseDecimalInput(raw: String): Double? {
  val normalized = raw.trim().replace(',', '.')
  if (normalized.isEmpty()) return null
  return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}

fun resolvePresetBibitMl(
  ukuranMl: Double,
  quality: PresetQuality,
  hargaBibitPerMl: Long,
): Double {
  val spec = PRESET_TABLE[ukuranMl]
  if (spec != null) {
    return when (quality) {
      PresetQuality.LOW -> spec.low
      PresetQuality.MEDIUM -> spec.medium
      PresetQuality.HIGH -> {
        if (spec.highOver3000 != null && hargaBibitPerMl > 3000L) {
          spec.highOver3000
        } else {
          spec.highNormal
        }
      }
    }
  }
  return when (quality) {
    PresetQuality.LOW -> roundHalf(ukuranMl / 3.0)
    PresetQuality.MEDIUM -> ukuranMl * 0.5
    PresetQuality.HIGH -> roundHalf(ukuranMl * 0.7)
  }
}

sealed class TelemetrySeverity {
  data object Valid : TelemetrySeverity()
  data object Warning : TelemetrySeverity()
  data object Error : TelemetrySeverity()
}

data class Mode1Input(
  val transactionType: TransactionType,
  val hargaBotol: Long?,
  val hargaBibitPerMl: Long?,
  val ukuranMl: Double?,
  val method: Mode1Method,
  val presetQuality: PresetQuality,
  val ratioBibit: Double?,
  val ratioPelarut: Double?,
  val persenBibit: Double?,
)

data class Mode1Result(
  val isValid: Boolean,
  val mlBibit: Double?,
  val mlAbsolut: Double?,
  val persentaseAktual: Double?,
  val hargaBibit: Long?,
  val hargaBotol: Long,
  val totalBayar: Long?,
  val ratioDisplay: String?,
  val kualitasLabel: String?,
  val verifiedMix: Boolean,
  val isHigh50SpecialRule: Boolean,
  val isHigh50HighTier: Boolean,
  val errorMessage: String? = null,
)

fun calcMode1(input: Mode1Input): Mode1Result {
  val effectiveBottlePrice =
    if (input.transactionType == TransactionType.ISI_ULANG) 0L else (input.hargaBotol ?: -1L)

  if (input.transactionType == TransactionType.BOTOL_BARU && effectiveBottlePrice < 0L) {
    return Mode1Result(
      isValid = false,
      mlBibit = null,
      mlAbsolut = null,
      persentaseAktual = null,
      hargaBibit = null,
      hargaBotol = 0L,
      totalBayar = null,
      ratioDisplay = null,
      kualitasLabel = null,
      verifiedMix = false,
      isHigh50SpecialRule = false,
      isHigh50HighTier = false,
      errorMessage = "Isi harga botol",
    )
  }

  val hargaBibitPerMl = input.hargaBibitPerMl
  if (hargaBibitPerMl == null || hargaBibitPerMl <= 0L) {
    return Mode1Result(
      isValid = false,
      mlBibit = null,
      mlAbsolut = null,
      persentaseAktual = null,
      hargaBibit = null,
      hargaBotol = effectiveBottlePrice,
      totalBayar = null,
      ratioDisplay = null,
      kualitasLabel = null,
      verifiedMix = false,
      isHigh50SpecialRule = false,
      isHigh50HighTier = false,
      errorMessage = "Isi harga bibit per ml",
    )
  }

  val ukuran = input.ukuranMl
  if (ukuran == null || ukuran <= 0.0 || ukuran > MAX_ML) {
    return Mode1Result(
      isValid = false,
      mlBibit = null,
      mlAbsolut = null,
      persentaseAktual = null,
      hargaBibit = null,
      hargaBotol = effectiveBottlePrice,
      totalBayar = null,
      ratioDisplay = null,
      kualitasLabel = null,
      verifiedMix = false,
      isHigh50SpecialRule = false,
      isHigh50HighTier = false,
      errorMessage = "Isi ukuran botol (1–1.000 ml)",
    )
  }

  val is50mlPreset = input.method == Mode1Method.PRESET && abs(ukuran - 50.0) < 1e-6

  val mlBibit: Double
  val kualitasLabel: String
  val ratioLabel: String?

  when (input.method) {
    Mode1Method.PRESET -> {
      mlBibit = resolvePresetBibitMl(ukuran, input.presetQuality, hargaBibitPerMl)
      kualitasLabel = "${input.presetQuality.title} (${input.presetQuality.ratioLabel})"
      ratioLabel = input.presetQuality.ratioLabel
    }

    Mode1Method.RASIO -> {
      val a = input.ratioBibit
      val b = input.ratioPelarut
      if (a == null || b == null || a < 0.0 || b < 0.0 || (a + b) <= 0.0) {
        return Mode1Result(
          isValid = false,
          mlBibit = null,
          mlAbsolut = null,
          persentaseAktual = null,
          hargaBibit = null,
          hargaBotol = effectiveBottlePrice,
          totalBayar = null,
          ratioDisplay = null,
          kualitasLabel = null,
          verifiedMix = false,
          isHigh50SpecialRule = false,
          isHigh50HighTier = false,
          errorMessage = "Isi rasio bibit & pelarut yang valid",
        )
      }
      mlBibit = (ukuran * a) / (a + b)
      val mlAbsTemp = ukuran - mlBibit
      val simplified = simplifyHalfRatio(mlBibit, mlAbsTemp)
      ratioLabel = simplified
      kualitasLabel = if (simplified != null) {
        "Manual $simplified"
      } else {
        "Manual ${formatMl(a)} : ${formatMl(b)}"
      }
    }

    Mode1Method.PERSEN -> {
      val p = input.persenBibit
      if (p == null || p < 0.0 || p > 100.0) {
        return Mode1Result(
          isValid = false,
          mlBibit = null,
          mlAbsolut = null,
          persentaseAktual = null,
          hargaBibit = null,
          hargaBotol = effectiveBottlePrice,
          totalBayar = null,
          ratioDisplay = null,
          kualitasLabel = null,
          verifiedMix = false,
          isHigh50SpecialRule = false,
          isHigh50HighTier = false,
          errorMessage = "Isi persentase 0–100%",
        )
      }
      mlBibit = (p * ukuran) / 100.0
      val mlAbsTemp = ukuran - mlBibit
      val simplified = simplifyHalfRatio(mlBibit, mlAbsTemp)
      ratioLabel = simplified
      kualitasLabel = "Manual ${formatPercent((mlBibit / ukuran) * 100.0)}%"
    }
  }

  val mlAbsolut = (ukuran - mlBibit).coerceAtLeast(0.0)
  val persentaseAktual = (mlBibit / ukuran) * 100.0
  val hargaBibit = roundRupiah(mlBibit * hargaBibitPerMl.toDouble())
  val totalBayar = hargaBibit + effectiveBottlePrice
  val verifiedMix = abs((mlBibit + mlAbsolut) - ukuran) <= 0.001

  return Mode1Result(
    isValid = true,
    mlBibit = mlBibit,
    mlAbsolut = mlAbsolut,
    persentaseAktual = persentaseAktual,
    hargaBibit = hargaBibit,
    hargaBotol = effectiveBottlePrice,
    totalBayar = totalBayar,
    ratioDisplay = ratioLabel,
    kualitasLabel = kualitasLabel,
    verifiedMix = verifiedMix,
    isHigh50SpecialRule = is50mlPreset && input.presetQuality == PresetQuality.HIGH,
    isHigh50HighTier = hargaBibitPerMl > 3000L,
    errorMessage = null,
  )
}

fun simplifyHalfRatio(mlBibit: Double, mlAbsolut: Double): String? {
  val doubledBibit = mlBibit * 2.0
  val doubledAbsolut = mlAbsolut * 2.0
  val roundedA = doubledBibit.roundToLong()
  val roundedB = doubledAbsolut.roundToLong()
  if (abs(doubledBibit - roundedA) > 1e-6 || abs(doubledAbsolut - roundedB) > 1e-6) {
    return null
  }
  if (roundedA == 0L && roundedB == 0L) return null
  if (roundedA == 0L) return "0 : 1"
  if (roundedB == 0L) return "1 : 0"
  val divisor = gcd(roundedA, roundedB)
  return "${roundedA / divisor} : ${roundedB / divisor}"
}

data class Mode2Input(
  val transactionType: TransactionType,
  val hargaBotol: Long?,
  val hargaBibitPerMl: Long?,
  val uangKonsumen: Long?,
  val checkBottle: Boolean,
  val ukuranMl: Double?,
)

data class Mode2Result(
  val canCopy: Boolean,
  val hasResult: Boolean,
  val mlBibitFinal: Double?,
  val mlAbsolut: Double?,
  val persentase: Double?,
  val estimasiKualitas: String?,
  val hargaBibit: Long?,
  val hargaBotol: Long,
  val totalBayar: Long?,
  val sisaUang: Long?,
  val uangKonsumen: Long?,
  val exceedsCapacity: Boolean,
  val fitsInBottle: Boolean,
  val verifiedMix: Boolean,
  val statusMessage: String? = null,
  val statusSeverity: TelemetrySeverity = TelemetrySeverity.Valid,
)

fun calcMode2(input: Mode2Input): Mode2Result {
  val effectiveBottlePrice =
    if (input.transactionType == TransactionType.ISI_ULANG) 0L else (input.hargaBotol ?: -1L)

  if (input.transactionType == TransactionType.BOTOL_BARU && effectiveBottlePrice < 0L) {
    return Mode2Result(
      canCopy = false,
      hasResult = false,
      mlBibitFinal = null,
      mlAbsolut = null,
      persentase = null,
      estimasiKualitas = null,
      hargaBibit = null,
      hargaBotol = 0L,
      totalBayar = null,
      sisaUang = null,
      uangKonsumen = input.uangKonsumen,
      exceedsCapacity = false,
      fitsInBottle = false,
      verifiedMix = false,
      statusMessage = "Isi harga botol",
      statusSeverity = TelemetrySeverity.Error,
    )
  }

  val hargaBibitPerMl = input.hargaBibitPerMl
  if (hargaBibitPerMl == null || hargaBibitPerMl <= 0L) {
    return Mode2Result(
      canCopy = false,
      hasResult = false,
      mlBibitFinal = null,
      mlAbsolut = null,
      persentase = null,
      estimasiKualitas = null,
      hargaBibit = null,
      hargaBotol = effectiveBottlePrice,
      totalBayar = null,
      sisaUang = null,
      uangKonsumen = input.uangKonsumen,
      exceedsCapacity = false,
      fitsInBottle = false,
      verifiedMix = false,
      statusMessage = "Isi harga bibit per ml",
      statusSeverity = TelemetrySeverity.Error,
    )
  }

  val uang = input.uangKonsumen
  if (uang == null || uang <= 0L) {
    return Mode2Result(
      canCopy = false,
      hasResult = false,
      mlBibitFinal = null,
      mlAbsolut = null,
      persentase = null,
      estimasiKualitas = null,
      hargaBibit = null,
      hargaBotol = effectiveBottlePrice,
      totalBayar = null,
      sisaUang = null,
      uangKonsumen = uang,
      exceedsCapacity = false,
      fitsInBottle = false,
      verifiedMix = false,
      statusMessage = "Isi uang pelanggan",
      statusSeverity = TelemetrySeverity.Error,
    )
  }

  val danaBibit = uang - effectiveBottlePrice
  if (danaBibit <= 0L) {
    val shortage = effectiveBottlePrice - uang
    return Mode2Result(
      canCopy = false,
      hasResult = false,
      mlBibitFinal = null,
      mlAbsolut = null,
      persentase = null,
      estimasiKualitas = null,
      hargaBibit = null,
      hargaBotol = effectiveBottlePrice,
      totalBayar = null,
      sisaUang = null,
      uangKonsumen = uang,
      exceedsCapacity = false,
      fitsInBottle = false,
      verifiedMix = false,
      statusMessage = "Uang belum mencukupi harga botol (kurang ${formatRp(shortage)})",
      statusSeverity = TelemetrySeverity.Error,
    )
  }

  val mlBibitRaw = danaBibit.toDouble() / hargaBibitPerMl.toDouble()
  val mlBibitFinal = floorHalf(mlBibitRaw)
  val hargaBibit = roundRupiah(mlBibitFinal * hargaBibitPerMl.toDouble())
  val totalBayar = hargaBibit + effectiveBottlePrice
  val sisaUang = uang - totalBayar

  if (mlBibitFinal <= 0.0) {
    val minTotal = effectiveBottlePrice + ceil(0.5 * hargaBibitPerMl.toDouble()).toLong()
    return Mode2Result(
      canCopy = false,
      hasResult = true,
      mlBibitFinal = 0.0,
      mlAbsolut = null,
      persentase = null,
      estimasiKualitas = null,
      hargaBibit = 0L,
      hargaBotol = effectiveBottlePrice,
      totalBayar = effectiveBottlePrice,
      sisaUang = sisaUang,
      uangKonsumen = uang,
      exceedsCapacity = false,
      fitsInBottle = false,
      verifiedMix = false,
      statusMessage = "Dana belum cukup untuk 0,5 ml bibit (minimal ${formatRp(minTotal)})",
      statusSeverity = TelemetrySeverity.Warning,
    )
  }

  if (!input.checkBottle) {
    return Mode2Result(
      canCopy = true,
      hasResult = true,
      mlBibitFinal = mlBibitFinal,
      mlAbsolut = null,
      persentase = null,
      estimasiKualitas = null,
      hargaBibit = hargaBibit,
      hargaBotol = effectiveBottlePrice,
      totalBayar = totalBayar,
      sisaUang = sisaUang,
      uangKonsumen = uang,
      exceedsCapacity = false,
      fitsInBottle = false,
      verifiedMix = false,
      statusMessage = null,
      statusSeverity = TelemetrySeverity.Valid,
    )
  }

  val ukuran = input.ukuranMl
  if (ukuran == null || ukuran <= 0.0 || ukuran > MAX_ML) {
    return Mode2Result(
      canCopy = false,
      hasResult = true,
      mlBibitFinal = mlBibitFinal,
      mlAbsolut = null,
      persentase = null,
      estimasiKualitas = null,
      hargaBibit = hargaBibit,
      hargaBotol = effectiveBottlePrice,
      totalBayar = totalBayar,
      sisaUang = sisaUang,
      uangKonsumen = uang,
      exceedsCapacity = false,
      fitsInBottle = false,
      verifiedMix = false,
      statusMessage = "Isi ukuran botol (1–1.000 ml)",
      statusSeverity = TelemetrySeverity.Error,
    )
  }

  if (mlBibitFinal > ukuran + 1e-9) {
    return Mode2Result(
      canCopy = false,
      hasResult = true,
      mlBibitFinal = mlBibitFinal,
      mlAbsolut = null,
      persentase = null,
      estimasiKualitas = null,
      hargaBibit = hargaBibit,
      hargaBotol = effectiveBottlePrice,
      totalBayar = totalBayar,
      sisaUang = sisaUang,
      uangKonsumen = uang,
      exceedsCapacity = true,
      fitsInBottle = false,
      verifiedMix = false,
      statusMessage = "Melebihi kapasitas botol!",
      statusSeverity = TelemetrySeverity.Error,
    )
  }

  val mlAbsolut = (ukuran - mlBibitFinal).coerceAtLeast(0.0)
  val persentase = (mlBibitFinal / ukuran) * 100.0
  val estimasi = when {
    persentase <= 41.66 + 1e-6 -> "Low"
    persentase <= 58.33 + 1e-6 -> "Medium"
    else -> "High"
  }
  val verifiedMix = abs((mlBibitFinal + mlAbsolut) - ukuran) <= 0.001

  return Mode2Result(
    canCopy = true,
    hasResult = true,
    mlBibitFinal = mlBibitFinal,
    mlAbsolut = mlAbsolut,
    persentase = persentase,
    estimasiKualitas = estimasi,
    hargaBibit = hargaBibit,
    hargaBotol = effectiveBottlePrice,
    totalBayar = totalBayar,
    sisaUang = sisaUang,
    uangKonsumen = uang,
    exceedsCapacity = false,
    fitsInBottle = true,
    verifiedMix = verifiedMix,
    statusMessage = "Muat di botol · Estimasi $estimasi (${formatPercent(persentase)}%)",
    statusSeverity = TelemetrySeverity.Valid,
  )
}

data class MatrixCell(
  val rowIndex: Int,
  val colIndex: Int,
  val hargaBibitPerMl: Long,
  val uangPelanggan: Long,
  val mlBibit: Double,
  val hargaBibit: Long,
  val sisaUang: Long,
)

fun buildMatrix(
  prices: List<Long> = MATRIX_PRICES,
  amounts: List<Long> = MATRIX_AMOUNTS,
): List<List<MatrixCell>> {
  return prices.mapIndexed { rIdx, price ->
    amounts.mapIndexed { cIdx, amount ->
      val ml = floorHalf(amount.toDouble() / price.toDouble())
      val harga = roundRupiah(ml * price.toDouble())
      val sisa = amount - harga
      MatrixCell(
        rowIndex = rIdx,
        colIndex = cIdx,
        hargaBibitPerMl = price,
        uangPelanggan = amount,
        mlBibit = ml,
        hargaBibit = harga,
        sisaUang = sisa,
      )
    }
  }
}

fun buildMode1CopyText(
  transactionType: TransactionType,
  ukuranMl: Double,
  hargaBibitPerMl: Long,
  result: Mode1Result,
): String {
  val mlBibit = result.mlBibit ?: return ""
  val mlAbsolut = result.mlAbsolut ?: return ""
  val pct = result.persentaseAktual ?: return ""
  val hargaBibit = result.hargaBibit ?: return ""
  val total = result.totalBayar ?: return ""
  val pctBibitStr = formatPercent(pct)
  val pctAbsStr = formatPercent(100.0 - pct)

  return buildString {
    appendLine("UCHI SCENT CALC — Rincian Racikan")
    appendLine("Transaksi : ${transactionType.label}")
    appendLine("Ukuran    : ${formatMl(ukuranMl)} ml")
    appendLine("Kualitas  : ${result.kualitasLabel ?: "—"}")
    appendLine("Bibit     : ${formatMl(mlBibit)} ml × ${formatRp(hargaBibitPerMl)} = ${formatRp(hargaBibit)}")
    appendLine("Absolut   : ${formatMl(mlAbsolut)} ml")
    appendLine("Komposisi : $pctBibitStr% bibit / $pctAbsStr% absolut")
    appendLine("Botol     : ${formatRp(result.hargaBotol)}")
    append("TOTAL     : ${formatRp(total)}")
  }
}

fun buildMode2CopyText(
  transactionType: TransactionType,
  checkBottle: Boolean,
  ukuranMl: Double?,
  hargaBibitPerMl: Long,
  result: Mode2Result,
): String {
  val mlBibit = result.mlBibitFinal ?: return ""
  val hargaBibit = result.hargaBibit ?: return ""
  val total = result.totalBayar ?: return ""
  val uang = result.uangKonsumen ?: return ""
  val sisa = result.sisaUang ?: 0L

  return buildString {
    appendLine("UCHI SCENT CALC — Rincian Racikan")
    appendLine("Transaksi : ${transactionType.label}")
    if (checkBottle && ukuranMl != null && result.mlAbsolut != null && result.persentase != null) {
      val pctBibitStr = formatPercent(result.persentase)
      val pctAbsStr = formatPercent(100.0 - result.persentase)
      appendLine("Ukuran    : ${formatMl(ukuranMl)} ml")
      appendLine("Kualitas  : Estimasi ${result.estimasiKualitas ?: "—"}")
      appendLine("Bibit     : ${formatMl(mlBibit)} ml × ${formatRp(hargaBibitPerMl)} = ${formatRp(hargaBibit)}")
      appendLine("Absolut   : ${formatMl(result.mlAbsolut)} ml")
      appendLine("Komposisi : $pctBibitStr% bibit / $pctAbsStr% absolut")
    } else {
      appendLine("Kualitas  : Mode Anggaran (Tanpa Cek Botol)")
      appendLine("Bibit     : ${formatMl(mlBibit)} ml × ${formatRp(hargaBibitPerMl)} = ${formatRp(hargaBibit)}")
    }
    appendLine("Uang Pelanggan : ${formatRp(uang)}")
    appendLine("Sisa      : ${formatRp(sisa)}")
    appendLine("Botol     : ${formatRp(result.hargaBotol)}")
    append("TOTAL     : ${formatRp(total)}")
  }
}

fun buildMode3CopyText(cell: MatrixCell): String {
  return buildString {
    appendLine("UCHI SCENT CALC — Rincian Racikan")
    appendLine("Transaksi : ${TransactionType.ISI_ULANG.label}")
    appendLine("Kualitas  : Tabel Cepat (Isi Ulang)")
    appendLine("Bibit     : ${formatMl(cell.mlBibit)} ml × ${formatRp(cell.hargaBibitPerMl)} = ${formatRp(cell.hargaBibit)}")
    appendLine("Uang Pelanggan : ${formatRp(cell.uangPelanggan)}")
    appendLine("Sisa      : ${formatRp(cell.sisaUang)}")
    appendLine("Botol     : Rp0")
    append("TOTAL     : ${formatRp(cell.hargaBibit)}")
  }
}
