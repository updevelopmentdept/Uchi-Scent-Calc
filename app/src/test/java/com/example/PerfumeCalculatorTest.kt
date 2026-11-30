package com.example

import com.example.domain.Bibit
import com.example.domain.Ctx
import com.example.domain.GagalKode
import com.example.domain.HARGA_ABSOLUT_DEFAULT
import com.example.domain.HARGA_ALKOHOL_DEFAULT
import com.example.domain.Hasil
import com.example.domain.PresetQuality
import com.example.domain.SolventType
import com.example.domain.TransactionType
import com.example.domain.bagiBibit
import com.example.domain.buildCopyText
import com.example.domain.buildMatrix
import com.example.domain.buildZeroBibitWarning
import com.example.domain.calcMode1
import com.example.domain.calcMode2
import com.example.domain.estimasiKualitas
import com.example.domain.formatMl
import com.example.domain.formatPercent
import com.example.domain.formatRp
import com.example.domain.hargaRata
import com.example.domain.resolvePresetTargetMl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PerfumeCalculatorTest {

  private fun assertMode1Case(
    ctx: Ctx,
    target: Double,
    expBibit: String,
    expPerBibitMl: List<String>,
    expPelarut: String,
    expRpBibit: Long,
    expPerBibitRp: List<Long>,
    expRpPelarut: Long,
    expRpBotol: Long,
    expPembulatan: Long,
    expTotal: Long,
  ) {
    val res = calcMode1(ctx, target)
    assertTrue("Expected Hasil.Sukses but got $res", res is Hasil.Sukses)
    val s = res as Hasil.Sukses
    assertTrue("Invariants failed for $s", s.checkInvariants(ctx.ukuran))
    assertEquals("bibit", expBibit, formatMl(s.bibit))
    assertEquals("perBibitMl", expPerBibitMl, s.perBibit.map { formatMl(it.ml) })
    assertEquals("pelarut", expPelarut, formatMl(s.pelarut))
    assertEquals("rpBibit", expRpBibit, s.rpBibit)
    assertEquals("perBibitRp", expPerBibitRp, s.perBibit.map { it.rp })
    assertEquals("rpPelarut", expRpPelarut, s.rpPelarut)
    assertEquals("rpBotol", expRpBotol, s.rpBotol)
    assertEquals("pembulatan", expPembulatan, s.pembulatan)
    assertEquals("total", expTotal, s.total)
  }

  @Test
  fun `mode 1 acceptance tests 1 to 19 match PRD v2_2 exactly`() {
    val alk = HARGA_ALKOHOL_DEFAULT
    val abs = HARGA_ABSOLUT_DEFAULT

    // 1. Isi ulang · 30 ml · Low · Rp3.000 · Alk
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3000L, 1)), alk, 30.0),
      target = resolvePresetTargetMl(30.0, PresetQuality.LOW, 3000.0),
      expBibit = "10", expPerBibitMl = listOf("10"), expPelarut = "20",
      expRpBibit = 30_000L, expPerBibitRp = listOf(30_000L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = 0L, expTotal = 30_000L,
    )

    // 2. Isi ulang · 30 ml · Low · Rp3.000 · Abs
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3000L, 1)), abs, 30.0),
      target = resolvePresetTargetMl(30.0, PresetQuality.LOW, 3000.0),
      expBibit = "10,5", expPerBibitMl = listOf("10,5"), expPelarut = "19,5",
      expRpBibit = 31_500L, expPerBibitRp = listOf(31_500L),
      expRpPelarut = 13_650L, expRpBotol = 0L, expPembulatan = -150L, expTotal = 45_000L,
    )

    // 3. Botol baru Rp10.000 · 30 ml · Medium · Rp3.000 · Abs
    assertMode1Case(
      ctx = Ctx(10_000L, listOf(Bibit(3000L, 1)), abs, 30.0),
      target = resolvePresetTargetMl(30.0, PresetQuality.MEDIUM, 3000.0),
      expBibit = "15", expPerBibitMl = listOf("15"), expPelarut = "15",
      expRpBibit = 45_000L, expPerBibitRp = listOf(45_000L),
      expRpPelarut = 10_500L, expRpBotol = 10_000L, expPembulatan = -500L, expTotal = 65_000L,
    )

    // 4. Botol baru Rp10.000 · 30 ml · Medium · Rp3.000 · Alk
    assertMode1Case(
      ctx = Ctx(10_000L, listOf(Bibit(3000L, 1)), alk, 30.0),
      target = resolvePresetTargetMl(30.0, PresetQuality.MEDIUM, 3000.0),
      expBibit = "15", expPerBibitMl = listOf("15"), expPelarut = "15",
      expRpBibit = 45_000L, expPerBibitRp = listOf(45_000L),
      expRpPelarut = 0L, expRpBotol = 10_000L, expPembulatan = 0L, expTotal = 55_000L,
    )

    // 5. Isi ulang · 50 ml · High · Rp3.000 · Alk (target 35)
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3000L, 1)), alk, 50.0),
      target = resolvePresetTargetMl(50.0, PresetQuality.HIGH, 3000.0),
      expBibit = "35", expPerBibitMl = listOf("35"), expPelarut = "15",
      expRpBibit = 105_000L, expPerBibitRp = listOf(105_000L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = 0L, expTotal = 105_000L,
    )

    // 6. Isi ulang · 50 ml · High · Rp3.500 · Abs (target 30)
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3500L, 1)), abs, 50.0),
      target = resolvePresetTargetMl(50.0, PresetQuality.HIGH, 3500.0),
      expBibit = "30,5", expPerBibitMl = listOf("30,5"), expPelarut = "19,5",
      expRpBibit = 106_750L, expPerBibitRp = listOf(106_750L),
      expRpPelarut = 13_650L, expRpBotol = 0L, expPembulatan = -400L, expTotal = 120_000L,
    )

    // 7. Isi ulang · 50 ml · High · Rp3.500 · Alk (target 30)
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3500L, 1)), alk, 50.0),
      target = resolvePresetTargetMl(50.0, PresetQuality.HIGH, 3500.0),
      expBibit = "30", expPerBibitMl = listOf("30"), expPelarut = "20",
      expRpBibit = 105_000L, expPerBibitRp = listOf(105_000L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = 0L, expTotal = 105_000L,
    )

    // 8. Isi ulang · 20 ml · Low · Rp3.000 · Alk
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3000L, 1)), alk, 20.0),
      target = resolvePresetTargetMl(20.0, PresetQuality.LOW, 3000.0),
      expBibit = "6,5", expPerBibitMl = listOf("6,5"), expPelarut = "13,5",
      expRpBibit = 19_500L, expPerBibitRp = listOf(19_500L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = 500L, expTotal = 20_000L,
    )

    // 9. Isi ulang · 30 ml · Rasio 3 : 7 · Rp3.000 · Alk
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3000L, 1)), alk, 30.0),
      target = (30.0 * 3.0) / 10.0,
      expBibit = "8,5", expPerBibitMl = listOf("8,5"), expPelarut = "21,5",
      expRpBibit = 25_500L, expPerBibitRp = listOf(25_500L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = -500L, expTotal = 25_000L,
    )

    // 10. Isi ulang · 30 ml · Rasio 3 : 7 · Rp3.000 · Abs
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3000L, 1)), abs, 30.0),
      target = (30.0 * 3.0) / 10.0,
      expBibit = "8,5", expPerBibitMl = listOf("8,5"), expPelarut = "21,5",
      expRpBibit = 25_500L, expPerBibitRp = listOf(25_500L),
      expRpPelarut = 15_050L, expRpBotol = 0L, expPembulatan = -550L, expTotal = 40_000L,
    )

    // 11. Isi ulang · 50 ml · 30% · Rp3.000 · Alk
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3000L, 1)), alk, 50.0),
      target = (30.0 * 50.0) / 100.0,
      expBibit = "15", expPerBibitMl = listOf("15"), expPelarut = "35",
      expRpBibit = 45_000L, expPerBibitRp = listOf(45_000L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = 0L, expTotal = 45_000L,
    )

    // 12. Isi ulang · 20 ml · Rasio 2 : 1 · Rp3.000 · Abs
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3000L, 1)), abs, 20.0),
      target = (20.0 * 2.0) / 3.0,
      expBibit = "13,5", expPerBibitMl = listOf("13,5"), expPelarut = "6,5",
      expRpBibit = 40_500L, expPerBibitRp = listOf(40_500L),
      expRpPelarut = 4_550L, expRpBotol = 0L, expPembulatan = -50L, expTotal = 45_000L,
    )

    // 13. Isi ulang · 100 ml · High · Rp2.500 · Abs
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(2500L, 1)), abs, 100.0),
      target = resolvePresetTargetMl(100.0, PresetQuality.HIGH, 2500.0),
      expBibit = "69,5", expPerBibitMl = listOf("69,5"), expPelarut = "30,5",
      expRpBibit = 173_750L, expPerBibitRp = listOf(173_750L),
      expRpPelarut = 21_350L, expRpBotol = 0L, expPembulatan = -100L, expTotal = 195_000L,
    )

    // 14. Isi ulang · 100 ml · 70% · Rp3.500 · Abs
    assertMode1Case(
      ctx = Ctx(0L, listOf(Bibit(3500L, 1)), abs, 100.0),
      target = (70.0 * 100.0) / 100.0,
      expBibit = "69,5", expPerBibitMl = listOf("69,5"), expPelarut = "30,5",
      expRpBibit = 243_250L, expPerBibitRp = listOf(243_250L),
      expRpPelarut = 21_350L, expRpBotol = 0L, expPembulatan = 400L, expTotal = 265_000L,
    )

    // 15. Mix · Isi ulang · 30 ml · Medium · A 3.000 : B 5.000 (1 : 1) · Alk
    val b15 = listOf(Bibit(3000L, 1), Bibit(5000L, 1))
    assertMode1Case(
      ctx = Ctx(0L, b15, alk, 30.0),
      target = resolvePresetTargetMl(30.0, PresetQuality.MEDIUM, hargaRata(b15)),
      expBibit = "15", expPerBibitMl = listOf("7,5", "7,5"), expPelarut = "15",
      expRpBibit = 60_000L, expPerBibitRp = listOf(22_500L, 37_500L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = 0L, expTotal = 60_000L,
    )

    // 16. Mix · Isi ulang · 30 ml · Medium · A 3.500 : B 5.000 (2 : 1) · Abs
    val b16 = listOf(Bibit(3500L, 2), Bibit(5000L, 1))
    assertMode1Case(
      ctx = Ctx(0L, b16, abs, 30.0),
      target = resolvePresetTargetMl(30.0, PresetQuality.MEDIUM, hargaRata(b16)),
      expBibit = "15", expPerBibitMl = listOf("10", "5"), expPelarut = "15",
      expRpBibit = 60_000L, expPerBibitRp = listOf(35_000L, 25_000L),
      expRpPelarut = 10_500L, expRpBotol = 0L, expPembulatan = -500L, expTotal = 70_000L,
    )

    // 17. Mix 3 · Botol baru Rp10.000 · 50 ml · target 25 · A 3.000 : B 5.000 : C 8.000 (1 : 1 : 1) · Abs
    val b17 = listOf(Bibit(3000L, 1), Bibit(5000L, 1), Bibit(8000L, 1))
    assertMode1Case(
      ctx = Ctx(10_000L, b17, abs, 50.0),
      target = 25.0,
      expBibit = "25", expPerBibitMl = listOf("8,5", "8,5", "8"), expPelarut = "25",
      expRpBibit = 132_000L, expPerBibitRp = listOf(25_500L, 42_500L, 64_000L),
      expRpPelarut = 17_500L, expRpBotol = 10_000L, expPembulatan = 500L, expTotal = 160_000L,
    )

    // 18. Mix, bibit 0 ml · Isi ulang · 30 ml · 5% (target 1,5) · A 3.000 (9) : B 3.500 (1) : C 5.000 (1) · Alk
    val b18 = listOf(Bibit(3000L, 9), Bibit(3500L, 1), Bibit(5000L, 1))
    assertMode1Case(
      ctx = Ctx(0L, b18, alk, 30.0),
      target = 1.5,
      expBibit = "1,5", expPerBibitMl = listOf("1,5", "0", "0"), expPelarut = "28,5",
      expRpBibit = 4_500L, expPerBibitRp = listOf(4_500L, 0L, 0L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = 500L, expTotal = 5_000L,
    )
    val res18 = calcMode1(Ctx(0L, b18, alk, 30.0), 1.5) as Hasil.Sukses
    assertEquals("Bibit B dan C kebagian 0 ml", buildZeroBibitWarning(res18.perBibit))

    // 19. Mix 7 : 3 · Isi ulang · 30 ml · 30% (target 9) · A 2.500 (7) : B 8.000 (3) · Alk
    val b19 = listOf(Bibit(2500L, 7), Bibit(8000L, 3))
    assertMode1Case(
      ctx = Ctx(0L, b19, alk, 30.0),
      target = 9.0,
      expBibit = "8,5", expPerBibitMl = listOf("6", "2,5"), expPelarut = "21,5",
      expRpBibit = 35_000L, expPerBibitRp = listOf(15_000L, 20_000L),
      expRpPelarut = 0L, expRpBotol = 0L, expPembulatan = 0L, expTotal = 35_000L,
    )
  }

  @Test
  fun `mode 2 acceptance tests 20 to 35 match PRD v2_2 exactly`() {
    val alk = HARGA_ALKOHOL_DEFAULT
    val abs = HARGA_ABSOLUT_DEFAULT

    // 20. Contoh acuan: botol baru Rp10.000 · uang Rp50.000 · Rp3.500/ml · 30 ml · Alk
    val o20 = calcMode2(50_000L, Ctx(10_000L, listOf(Bibit(3500L, 1)), alk, 30.0))
    val h20 = o20.hasil as Hasil.Sukses
    assertTrue(h20.checkInvariants(30.0))
    assertEquals("11,5", formatMl(h20.bibit))
    assertEquals("18,5", formatMl(h20.pelarut))
    assertEquals(40_250L, h20.rpBibit)
    assertEquals(-250L, h20.pembulatan)
    assertEquals(50_000L, h20.total)
    assertEquals("Low", estimasiKualitas(h20.persen))
    assertEquals("38,3", formatPercent(h20.persen))

    // 21. Kasus yang sama · Abs
    val o21 = calcMode2(50_000L, Ctx(10_000L, listOf(Bibit(3500L, 1)), abs, 30.0))
    val h21 = o21.hasil as Hasil.Sukses
    assertTrue(h21.checkInvariants(30.0))
    assertEquals("7", formatMl(h21.bibit))
    assertEquals("23", formatMl(h21.pelarut))
    assertEquals(24_500L, h21.rpBibit)
    assertEquals(16_100L, h21.rpPelarut)
    assertEquals(10_000L, h21.rpBotol)
    assertEquals(-600L, h21.pembulatan)
    assertEquals(50_000L, h21.total)
    assertEquals("Low", estimasiKualitas(h21.persen))
    assertEquals("23,3", formatPercent(h21.persen))

    // 22. Isi ulang · Rp40.000 · Rp2.800/ml · 30 ml · Alk
    val o22 = calcMode2(40_000L, Ctx(0L, listOf(Bibit(2800L, 1)), alk, 30.0))
    val h22 = o22.hasil as Hasil.Sukses
    assertTrue(h22.checkInvariants(30.0))
    assertEquals("14,5", formatMl(h22.bibit))
    assertEquals("15,5", formatMl(h22.pelarut))
    assertEquals(40_600L, h22.rpBibit)
    assertEquals(-600L, h22.pembulatan)
    assertEquals(40_000L, h22.total)
    assertEquals("Medium", estimasiKualitas(h22.persen))
    assertEquals("48,3", formatPercent(h22.persen))

    // 23. Isi ulang · Rp35.000 · Rp3.000/ml · 30 ml · Abs
    val o23 = calcMode2(35_000L, Ctx(0L, listOf(Bibit(3000L, 1)), abs, 30.0))
    val h23 = o23.hasil as Hasil.Sukses
    assertTrue(h23.checkInvariants(30.0))
    assertEquals("6", formatMl(h23.bibit))
    assertEquals("24", formatMl(h23.pelarut))
    assertEquals(18_000L, h23.rpBibit)
    assertEquals(16_800L, h23.rpPelarut)
    assertEquals(200L, h23.pembulatan)
    assertEquals(35_000L, h23.total)
    assertEquals("Low", estimasiKualitas(h23.persen))
    assertEquals("20", formatPercent(h23.persen))

    // 24. Botol baru Rp10.000 · Rp70.000 · Rp3.000/ml · 30 ml · Abs
    val o24 = calcMode2(70_000L, Ctx(10_000L, listOf(Bibit(3000L, 1)), abs, 30.0))
    val h24 = o24.hasil as Hasil.Sukses
    assertTrue(h24.checkInvariants(30.0))
    assertEquals("17", formatMl(h24.bibit))
    assertEquals("13", formatMl(h24.pelarut))
    assertEquals(51_000L, h24.rpBibit)
    assertEquals(9_100L, h24.rpPelarut)
    assertEquals(10_000L, h24.rpBotol)
    assertEquals(-100L, h24.pembulatan)
    assertEquals(70_000L, h24.total)
    assertEquals("Medium", estimasiKualitas(h24.persen))
    assertEquals("56,7", formatPercent(h24.persen))

    // 25. Isi ulang · uang Rp47.000 · Rp3.000/ml · 30 ml · Alk
    val o25 = calcMode2(47_000L, Ctx(0L, listOf(Bibit(3000L, 1)), alk, 30.0))
    val h25 = o25.hasil as Hasil.Sukses
    assertTrue(h25.checkInvariants(30.0))
    assertEquals(45_000L, o25.dibayar)
    assertEquals(2_000L, o25.kembalian)
    assertEquals("15", formatMl(h25.bibit))
    assertEquals("15", formatMl(h25.pelarut))

    // 26. Botol baru Rp10.000 · uang Rp8.000 · Rp3.000/ml · 30 ml · Abs
    val o26 = calcMode2(8_000L, Ctx(10_000L, listOf(Bibit(3000L, 1)), abs, 30.0))
    val h26 = o26.hasil as Hasil.Gagal
    assertEquals(GagalKode.KURANG, h26.kode)
    assertEquals(35_000L, h26.minimal)

    // 27. Botol baru Rp10.000 · uang Rp10.000 · Rp3.000/ml · 30 ml · Alk
    val o27 = calcMode2(10_000L, Ctx(10_000L, listOf(Bibit(3000L, 1)), alk, 30.0))
    val h27 = o27.hasil as Hasil.Gagal
    assertEquals(GagalKode.NOL, h27.kode)
    assertEquals(15_000L, h27.minimal)

    // 28. Isi ulang · Rp100.000 · Rp3.000/ml · 20 ml · Alk
    val o28 = calcMode2(100_000L, Ctx(0L, listOf(Bibit(3000L, 1)), alk, 20.0))
    val h28 = o28.hasil as Hasil.Gagal
    assertEquals(GagalKode.PENUH, h28.kode)

    // 29. Mix 3 · botol baru Rp10.000 · uang Rp100.000 · 50 ml · Alk · A 3.000 : B 5.000 : C 8.000 (2 : 1 : 1)
    val o29 = calcMode2(
      100_000L,
      Ctx(10_000L, listOf(Bibit(3000L, 2), Bibit(5000L, 1), Bibit(8000L, 1)), alk, 50.0),
    )
    val h29 = o29.hasil as Hasil.Sukses
    assertTrue(h29.checkInvariants(50.0))
    assertEquals("19", formatMl(h29.bibit))
    assertEquals(listOf("9,5", "5", "4,5"), h29.perBibit.map { formatMl(it.ml) })
    assertEquals("31", formatMl(h29.pelarut))
    assertEquals(listOf(28_500L, 25_000L, 36_000L), h29.perBibit.map { it.rp })
    assertEquals(10_000L, h29.rpBotol)
    assertEquals(500L, h29.pembulatan)
    assertEquals(100_000L, h29.total)
    assertEquals("Low", estimasiKualitas(h29.persen))
    assertEquals("38", formatPercent(h29.persen))

    // 30. Mix · botol baru Rp10.000 · uang Rp100.000 · 50 ml · Abs · A 3.500 : B 5.000 (1 : 1)
    val o30 = calcMode2(
      100_000L,
      Ctx(10_000L, listOf(Bibit(3500L, 1), Bibit(5000L, 1)), abs, 50.0),
    )
    val h30 = o30.hasil as Hasil.Sukses
    assertTrue(h30.checkInvariants(50.0))
    assertEquals("15,5", formatMl(h30.bibit))
    assertEquals(listOf("8", "7,5"), h30.perBibit.map { formatMl(it.ml) })
    assertEquals("34,5", formatMl(h30.pelarut))
    assertEquals(listOf(28_000L, 37_500L), h30.perBibit.map { it.rp })
    assertEquals(24_150L, h30.rpPelarut)
    assertEquals(10_000L, h30.rpBotol)
    assertEquals(350L, h30.pembulatan)
    assertEquals(100_000L, h30.total)
    assertEquals("Low", estimasiKualitas(h30.persen))
    assertEquals("31", formatPercent(h30.persen))

    // 31. Mix · botol baru Rp10.000 · uang Rp50.000 · 30 ml · Alk · A 3.500 : B 5.000 (1 : 1)
    val o31 = calcMode2(
      50_000L,
      Ctx(10_000L, listOf(Bibit(3500L, 1), Bibit(5000L, 1)), alk, 30.0),
    )
    val h31 = o31.hasil as Hasil.Sukses
    assertTrue(h31.checkInvariants(30.0))
    assertEquals("9,5", formatMl(h31.bibit))
    assertEquals(listOf("5", "4,5"), h31.perBibit.map { formatMl(it.ml) })
    assertEquals("20,5", formatMl(h31.pelarut))
    assertEquals(listOf(17_500L, 22_500L), h31.perBibit.map { it.rp })
    assertEquals(10_000L, h31.rpBotol)
    assertEquals(0L, h31.pembulatan)
    assertEquals(50_000L, h31.total)
    assertEquals("Low", estimasiKualitas(h31.persen))
    assertEquals("31,7", formatPercent(h31.persen))

    // 32. Mix 3 · isi ulang · uang Rp20.000 · 30 ml · Alk · A 3.000 : B 3.500 : C 5.000 (1 : 1 : 1)
    val o32 = calcMode2(
      20_000L,
      Ctx(0L, listOf(Bibit(3000L, 1), Bibit(3500L, 1), Bibit(5000L, 1)), alk, 30.0),
    )
    val h32 = o32.hasil as Hasil.Sukses
    assertTrue(h32.checkInvariants(30.0))
    assertEquals("5,5", formatMl(h32.bibit))
    assertEquals(listOf("2", "2", "1,5"), h32.perBibit.map { formatMl(it.ml) })
    assertEquals("24,5", formatMl(h32.pelarut))
    assertEquals(listOf(6_000L, 7_000L, 7_500L), h32.perBibit.map { it.rp })
    assertEquals(-500L, h32.pembulatan)
    assertEquals(20_000L, h32.total)
    assertEquals("Low", estimasiKualitas(h32.persen))
    assertEquals("18,3", formatPercent(h32.persen))

    // 33. Mix, penyesuaian: isi ulang · uang Rp30.000 · 30 ml · Abs · A 3.000 : B 5.000 (1 : 1)
    val o33 = calcMode2(
      30_000L,
      Ctx(0L, listOf(Bibit(3000L, 1), Bibit(5000L, 1)), abs, 30.0),
    )
    val h33 = o33.hasil as Hasil.Sukses
    assertTrue(h33.checkInvariants(30.0))
    assertEquals("3", formatMl(h33.bibit))
    assertEquals(listOf("1,5", "1,5"), h33.perBibit.map { formatMl(it.ml) })
    assertEquals("27", formatMl(h33.pelarut))
    assertEquals(listOf(4_500L, 7_500L), h33.perBibit.map { it.rp })
    assertEquals(18_900L, h33.rpPelarut)
    assertEquals(-900L, h33.pembulatan)
    assertEquals(30_000L, h33.total)
    assertEquals("Low", estimasiKualitas(h33.persen))
    assertEquals("10", formatPercent(h33.persen))

    // 34. Isi ulang · uang Rp50.000 · 30 ml · Alk · A 3.000 : B (harga kosong)
    val o34 = calcMode2(
      50_000L,
      Ctx(0L, listOf(Bibit(3000L, 1), Bibit(0L, 1)), alk, 30.0),
    )
    val h34 = o34.hasil as Hasil.Gagal
    assertEquals(GagalKode.INPUT, h34.kode)
    assertEquals(1, h34.slot)

    // 35. Isi ulang · uang Rp35.000 · 30 ml · Abs · A 800 : B 600 (1 : 1)
    val o35 = calcMode2(
      35_000L,
      Ctx(0L, listOf(Bibit(800L, 1), Bibit(600L, 1)), abs, 30.0),
    )
    val h35 = o35.hasil as Hasil.Gagal
    assertEquals(GagalKode.HARGA_PELARUT, h35.kode)
  }

  @Test
  fun `bagiBibit matches all 5 PRD v2_2 allocation cases`() {
    assertEquals(
      listOf("3,5", "3,5", "3"),
      bagiBibit(10.0, listOf(Bibit(1, 1), Bibit(1, 1), Bibit(1, 1))).map(::formatMl),
    )
    assertEquals(
      listOf("4,5", "10,5"),
      bagiBibit(15.0, listOf(Bibit(1, 3), Bibit(1, 7))).map(::formatMl),
    )
    assertEquals(
      listOf("0,5", "0", "0"),
      bagiBibit(0.5, listOf(Bibit(1, 1), Bibit(1, 1), Bibit(1, 1))).map(::formatMl),
    )
    assertEquals(
      listOf("7,5", "7"),
      bagiBibit(14.5, listOf(Bibit(1, 1), Bibit(1, 1))).map(::formatMl),
    )
    assertEquals(
      listOf("3", "3", "3"),
      bagiBibit(9.0, listOf(Bibit(1, 1), Bibit(1, 1), Bibit(1, 1))).map(::formatMl),
    )
  }

  @Test
  fun `mode 3 matrix cells match all 11 PRD v2_2 spot checks`() {
    fun cellLabel(ukuran: Double, hPelarut: Long, price: Long, amount: Long): String {
      val matrix = buildMatrix(ukuran = ukuran, hPelarut = hPelarut)
      val cell = matrix.flatten().first { it.hargaBibitPerMl == price && it.uangPelanggan == amount }
      return when (val h = cell.hasil) {
        is Hasil.Sukses -> formatMl(h.bibit)
        is Hasil.Gagal -> if (h.kode == GagalKode.PENUH) "Penuh" else "—"
      }
    }

    // Ukuran 30 ml & Alk
    assertEquals("13,5", cellLabel(30.0, HARGA_ALKOHOL_DEFAULT, 3000L, 40_000L))
    assertEquals("14,5", cellLabel(30.0, HARGA_ALKOHOL_DEFAULT, 3500L, 50_000L))
    assertEquals("8", cellLabel(30.0, HARGA_ALKOHOL_DEFAULT, 2500L, 20_000L))
    assertEquals("2", cellLabel(30.0, HARGA_ALKOHOL_DEFAULT, 8000L, 15_000L))
    assertEquals("14", cellLabel(30.0, HARGA_ALKOHOL_DEFAULT, 5000L, 70_000L))
    assertEquals("Penuh", cellLabel(30.0, HARGA_ALKOHOL_DEFAULT, 2000L, 70_000L))

    // Ukuran 30 ml & Abs
    assertEquals("—", cellLabel(30.0, HARGA_ABSOLUT_DEFAULT, 3000L, 20_000L))
    assertEquals("4", cellLabel(30.0, HARGA_ABSOLUT_DEFAULT, 3000L, 30_000L))
    assertEquals("7", cellLabel(30.0, HARGA_ABSOLUT_DEFAULT, 3500L, 40_000L))
    assertEquals("—", cellLabel(30.0, HARGA_ABSOLUT_DEFAULT, 8000L, 15_000L))
    assertEquals("Penuh", cellLabel(30.0, HARGA_ABSOLUT_DEFAULT, 2000L, 70_000L))
  }

  @Test
  fun `copy text format matches PRD v2_2 Mix and single bibit examples`() {
    val bibitMix = listOf(Bibit(3500L, 1), Bibit(5000L, 1))
    val o30 = calcMode2(100_000L, Ctx(10_000L, bibitMix, HARGA_ABSOLUT_DEFAULT, 50.0))
    val h30 = o30.hasil as Hasil.Sukses
    val mixText = buildCopyText(
      transactionType = TransactionType.BOTOL_BARU,
      ukuranMl = 50.0,
      solventType = SolventType.ABSOLUT,
      kualitasLabel = "Estimasi Low (${formatPercent(h30.persen)}%)",
      bibitList = bibitMix,
      hPelarut = HARGA_ABSOLUT_DEFAULT,
      hasil = h30,
      uangMode2 = 100_000L,
      kembalianMode2 = 0L,
    )
    assertTrue(mixText.contains("Pelarut    : Absolut"))
    assertTrue(mixText.contains("Mix Bibit  : A 1 : B 1 (rata-rata Rp4.250/ml)"))
    assertTrue(mixText.contains("Bibit A    : 8 ml × Rp3.500 = Rp28.000"))
    assertTrue(mixText.contains("Bibit B    : 7,5 ml × Rp5.000 = Rp37.500"))
    assertTrue(mixText.contains("Absolut    : 34,5 ml × Rp700 = Rp24.150"))
    assertTrue(mixText.contains("Komposisi  : 31% bibit / 69% absolut"))
    assertTrue(mixText.contains("Pembulatan : +Rp350"))
    assertTrue(mixText.contains("TOTAL      : Rp100.000"))

    val bibitSingle = listOf(Bibit(3500L, 1))
    val o20 = calcMode2(50_000L, Ctx(10_000L, bibitSingle, HARGA_ALKOHOL_DEFAULT, 30.0))
    val h20 = o20.hasil as Hasil.Sukses
    val singleText = buildCopyText(
      transactionType = TransactionType.BOTOL_BARU,
      ukuranMl = 30.0,
      solventType = SolventType.ALKOHOL,
      kualitasLabel = "Estimasi Low (${formatPercent(h20.persen)}%)",
      bibitList = bibitSingle,
      hPelarut = HARGA_ALKOHOL_DEFAULT,
      hasil = h20,
      uangMode2 = 50_000L,
      kembalianMode2 = 0L,
    )
    assertTrue(!singleText.contains("Mix Bibit"))
    assertTrue(singleText.contains("Bibit      : 11,5 ml × Rp3.500 = Rp40.250"))
    assertTrue(singleText.contains("Alkohol    : 18,5 ml\n"))
    assertTrue(singleText.contains("Pembulatan : -Rp250"))
    assertTrue(singleText.contains("TOTAL      : Rp50.000"))
  }

  @Test
  fun `rupiah formatting handles positive zero and negative values`() {
    assertEquals("Rp0", formatRp(0L))
    assertEquals("Rp105.000", formatRp(105_000L))
    assertEquals("-Rp600", formatRp(-600L))
  }
}
