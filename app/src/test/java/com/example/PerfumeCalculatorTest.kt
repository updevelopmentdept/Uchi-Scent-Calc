package com.example

import com.example.domain.Mode1Input
import com.example.domain.Mode1Method
import com.example.domain.Mode2Input
import com.example.domain.PresetQuality
import com.example.domain.TelemetrySeverity
import com.example.domain.TransactionType
import com.example.domain.buildMatrix
import com.example.domain.calcMode1
import com.example.domain.calcMode2
import com.example.domain.formatMl
import com.example.domain.formatPercent
import com.example.domain.formatRp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerfumeCalculatorTest {

  @Test
  fun `mode 1 acceptance tests 1 to 10 match PRD exactly`() {
    // 1. Isi ulang · 30 ml · Low · Rp3.000
    val t1 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3000L,
        ukuranMl = 30.0,
        method = Mode1Method.PRESET,
        presetQuality = PresetQuality.LOW,
        ratioBibit = null,
        ratioPelarut = null,
        persenBibit = null,
      ),
    )
    assertTrue(t1.isValid)
    assertEquals("10", formatMl(t1.mlBibit!!))
    assertEquals("20", formatMl(t1.mlAbsolut!!))
    assertEquals("33,3", formatPercent(t1.persentaseAktual!!))
    assertEquals(30_000L, t1.hargaBibit)
    assertEquals(30_000L, t1.totalBayar)

    // 2. Isi ulang · 20 ml · Low · Rp3.000
    val t2 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3000L,
        ukuranMl = 20.0,
        method = Mode1Method.PRESET,
        presetQuality = PresetQuality.LOW,
        ratioBibit = null,
        ratioPelarut = null,
        persenBibit = null,
      ),
    )
    assertEquals("6,5", formatMl(t2.mlBibit!!))
    assertEquals("13,5", formatMl(t2.mlAbsolut!!))
    assertEquals("32,5", formatPercent(t2.persentaseAktual!!))
    assertEquals(19_500L, t2.hargaBibit)
    assertEquals(19_500L, t2.totalBayar)

    // 3. Botol baru Rp10.000 · 30 ml · Medium · Rp3.000
    val t3 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.BOTOL_BARU,
        hargaBotol = 10_000L,
        hargaBibitPerMl = 3000L,
        ukuranMl = 30.0,
        method = Mode1Method.PRESET,
        presetQuality = PresetQuality.MEDIUM,
        ratioBibit = null,
        ratioPelarut = null,
        persenBibit = null,
      ),
    )
    assertEquals("15", formatMl(t3.mlBibit!!))
    assertEquals("15", formatMl(t3.mlAbsolut!!))
    assertEquals("50", formatPercent(t3.persentaseAktual!!))
    assertEquals(45_000L, t3.hargaBibit)
    assertEquals(55_000L, t3.totalBayar)

    // 4. Isi ulang · 50 ml · High · Rp3.000
    val t4 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3000L,
        ukuranMl = 50.0,
        method = Mode1Method.PRESET,
        presetQuality = PresetQuality.HIGH,
        ratioBibit = null,
        ratioPelarut = null,
        persenBibit = null,
      ),
    )
    assertEquals("35", formatMl(t4.mlBibit!!))
    assertEquals("15", formatMl(t4.mlAbsolut!!))
    assertEquals("70", formatPercent(t4.persentaseAktual!!))
    assertEquals(105_000L, t4.hargaBibit)
    assertEquals(105_000L, t4.totalBayar)

    // 5. Isi ulang · 50 ml · High · Rp3.500
    val t5 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3500L,
        ukuranMl = 50.0,
        method = Mode1Method.PRESET,
        presetQuality = PresetQuality.HIGH,
        ratioBibit = null,
        ratioPelarut = null,
        persenBibit = null,
      ),
    )
    assertEquals("30", formatMl(t5.mlBibit!!))
    assertEquals("20", formatMl(t5.mlAbsolut!!))
    assertEquals("60", formatPercent(t5.persentaseAktual!!))
    assertEquals(105_000L, t5.hargaBibit)
    assertEquals(105_000L, t5.totalBayar)

    // 6. Isi ulang · 50 ml · High · Rp3.250
    val t6 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3250L,
        ukuranMl = 50.0,
        method = Mode1Method.PRESET,
        presetQuality = PresetQuality.HIGH,
        ratioBibit = null,
        ratioPelarut = null,
        persenBibit = null,
      ),
    )
    assertEquals("30", formatMl(t6.mlBibit!!))
    assertEquals("20", formatMl(t6.mlAbsolut!!))
    assertEquals("60", formatPercent(t6.persentaseAktual!!))
    assertEquals(97_500L, t6.hargaBibit)
    assertEquals(97_500L, t6.totalBayar)

    // 7. Isi ulang · 100 ml · High · Rp2.500
    val t7 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 2500L,
        ukuranMl = 100.0,
        method = Mode1Method.PRESET,
        presetQuality = PresetQuality.HIGH,
        ratioBibit = null,
        ratioPelarut = null,
        persenBibit = null,
      ),
    )
    assertEquals("70", formatMl(t7.mlBibit!!))
    assertEquals("30", formatMl(t7.mlAbsolut!!))
    assertEquals("70", formatPercent(t7.persentaseAktual!!))
    assertEquals(175_000L, t7.hargaBibit)
    assertEquals(175_000L, t7.totalBayar)

    // 8. Isi ulang · 30 ml · Rasio 3 : 7 · Rp3.000
    val t8 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3000L,
        ukuranMl = 30.0,
        method = Mode1Method.RASIO,
        presetQuality = PresetQuality.MEDIUM,
        ratioBibit = 3.0,
        ratioPelarut = 7.0,
        persenBibit = null,
      ),
    )
    assertEquals("9", formatMl(t8.mlBibit!!))
    assertEquals("21", formatMl(t8.mlAbsolut!!))
    assertEquals("30", formatPercent(t8.persentaseAktual!!))
    assertEquals("3 : 7", t8.ratioDisplay)
    assertEquals(27_000L, t8.hargaBibit)
    assertEquals(27_000L, t8.totalBayar)

    // 9. Isi ulang · 50 ml · 30% · Rp3.000
    val t9 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3000L,
        ukuranMl = 50.0,
        method = Mode1Method.PERSEN,
        presetQuality = PresetQuality.MEDIUM,
        ratioBibit = null,
        ratioPelarut = null,
        persenBibit = 30.0,
      ),
    )
    assertEquals("15", formatMl(t9.mlBibit!!))
    assertEquals("35", formatMl(t9.mlAbsolut!!))
    assertEquals("30", formatPercent(t9.persentaseAktual!!))
    assertEquals(45_000L, t9.hargaBibit)
    assertEquals(45_000L, t9.totalBayar)

    // 10. Isi ulang · 20 ml · Rasio 2 : 1 · Rp3.000
    val t10 = calcMode1(
      Mode1Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3000L,
        ukuranMl = 20.0,
        method = Mode1Method.RASIO,
        presetQuality = PresetQuality.MEDIUM,
        ratioBibit = 2.0,
        ratioPelarut = 1.0,
        persenBibit = null,
      ),
    )
    assertEquals("13,33", formatMl(t10.mlBibit!!))
    assertEquals("6,67", formatMl(t10.mlAbsolut!!))
    assertEquals("66,7", formatPercent(t10.persentaseAktual!!))
    assertNull(t10.ratioDisplay) // non-0.5 multiple displays percentage only
    assertEquals(40_000L, t10.hargaBibit)
    assertEquals(40_000L, t10.totalBayar)
  }

  @Test
  fun `mode 2 acceptance tests 11 to 16 match PRD exactly`() {
    // 11. Rp40.000 · isi ulang · Rp2.800/ml
    val t11 = calcMode2(
      Mode2Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 2800L,
        uangKonsumen = 40_000L,
        checkBottle = false,
        ukuranMl = 30.0,
      ),
    )
    assertTrue(t11.canCopy)
    assertEquals("14", formatMl(t11.mlBibitFinal!!))
    assertEquals(39_200L, t11.hargaBibit)
    assertEquals(800L, t11.sisaUang)

    // 12. Rp35.000 · isi ulang · Rp3.000/ml
    val t12 = calcMode2(
      Mode2Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3000L,
        uangKonsumen = 35_000L,
        checkBottle = false,
        ukuranMl = 30.0,
      ),
    )
    assertEquals("11,5", formatMl(t12.mlBibitFinal!!))
    assertEquals(34_500L, t12.hargaBibit)
    assertEquals(500L, t12.sisaUang)

    // 13. Rp25.000 · isi ulang · Rp4.000/ml
    val t13 = calcMode2(
      Mode2Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 4000L,
        uangKonsumen = 25_000L,
        checkBottle = false,
        ukuranMl = 30.0,
      ),
    )
    assertEquals("6", formatMl(t13.mlBibitFinal!!))
    assertEquals(24_000L, t13.hargaBibit)
    assertEquals(1_000L, t13.sisaUang)

    // 14. Rp70.000 · botol baru Rp10.000 · Rp3.000/ml · ukuran 30 ml
    val t14 = calcMode2(
      Mode2Input(
        transactionType = TransactionType.BOTOL_BARU,
        hargaBotol = 10_000L,
        hargaBibitPerMl = 3000L,
        uangKonsumen = 70_000L,
        checkBottle = true,
        ukuranMl = 30.0,
      ),
    )
    assertTrue(t14.canCopy)
    assertTrue(t14.fitsInBottle)
    assertEquals("20", formatMl(t14.mlBibitFinal!!))
    assertEquals("10", formatMl(t14.mlAbsolut!!))
    assertEquals("66,7", formatPercent(t14.persentase!!))
    assertEquals("High", t14.estimasiKualitas)
    assertEquals(0L, t14.sisaUang)

    // 15. Rp8.000 · botol baru Rp10.000
    val t15 = calcMode2(
      Mode2Input(
        transactionType = TransactionType.BOTOL_BARU,
        hargaBotol = 10_000L,
        hargaBibitPerMl = 3000L,
        uangKonsumen = 8_000L,
        checkBottle = true,
        ukuranMl = 30.0,
      ),
    )
    assertFalse(t15.canCopy)
    assertFalse(t15.hasResult)
    assertEquals(TelemetrySeverity.Error, t15.statusSeverity)
    assertTrue(t15.statusMessage!!.contains("kurang Rp2.000"))

    // 16. Rp100.000 · isi ulang · Rp3.000/ml · ukuran 20 ml
    val t16 = calcMode2(
      Mode2Input(
        transactionType = TransactionType.ISI_ULANG,
        hargaBotol = 0L,
        hargaBibitPerMl = 3000L,
        uangKonsumen = 100_000L,
        checkBottle = true,
        ukuranMl = 20.0,
      ),
    )
    assertFalse(t16.canCopy)
    assertTrue(t16.exceedsCapacity)
    assertEquals("33", formatMl(t16.mlBibitFinal!!))
    assertNull(t16.mlAbsolut)
    assertEquals("Melebihi kapasitas botol!", t16.statusMessage)
  }

  @Test
  fun `mode 3 matrix cells match all 6 PRD spot checks`() {
    val matrix = buildMatrix()
    fun cellMl(price: Long, amount: Long): String {
      val cell = matrix.flatten().first { it.hargaBibitPerMl == price && it.uangPelanggan == amount }
      return formatMl(cell.mlBibit)
    }

    assertEquals("5", cellMl(2000L, 10_000L))
    assertEquals("0,5", cellMl(20_000L, 10_000L))
    assertEquals("13", cellMl(3000L, 40_000L))
    assertEquals("14", cellMl(3500L, 50_000L))
    assertEquals("6", cellMl(7000L, 45_000L))
    assertEquals("12", cellMl(5000L, 60_000L))
  }

  @Test
  fun `rupiah formatting matches Indonesian locale`() {
    assertEquals("Rp0", formatRp(0L))
    assertEquals("Rp105.000", formatRp(105_000L))
    assertEquals("Rp3.000", formatRp(3_000L))
  }
}
