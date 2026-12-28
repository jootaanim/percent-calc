package com.jootaanim.percentcalc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 6가지 계산 모드 수학·엣지 케이스(0으로 나누기, 소수점, 큰 수, 음수)와 숫자 표시 형식 검증. */
class PercentLogicTest {

    private fun ok(o: CalcOutcome): CalcOutcome {
        assertTrue("기대: 성공, 실제: $o", o.isOk)
        return o
    }

    private fun eps(actual: Double, expected: Double, delta: Double = 1e-6) {
        assertEquals(expected, actual, delta)
    }

    // ───────────── 할인·세일 ─────────────

    @Test
    fun discount_basic_andSavedAmount() {
        val o = ok(PercentLogic.discount("50000", "20", null)) as CalcOutcome.Discount
        eps(o.original, 50000.0)
        eps(o.percent, 20.0)
        eps(o.finalPrice, 40000.0)
        eps(o.saved, 10000.0)
        assertEquals(null, o.extraPercent)
    }

    @Test
    fun discount_withExtraDiscount_appliesSequentially() {
        val o = ok(PercentLogic.discount("50000", "20", "10")) as CalcOutcome.Discount
        eps(o.finalPrice, 36000.0) // 50,000 × 0.8 × 0.9
        eps(o.saved, 14000.0)
        eps(o.extraPercent ?: -1.0, 10.0)
    }

    @Test
    fun discount_decimalsCommasAndBlankExtra() {
        val o = ok(PercentLogic.discount(" 12,500.5 ", "12.5", "")) as CalcOutcome.Discount
        eps(o.original, 12500.5)
        eps(o.finalPrice, 12500.5 * 0.875)
        eps(o.saved, 12500.5 * 0.125)
        assertEquals(null, o.extraPercent)
    }

    @Test
    fun discount_zeroPercent_andHundredPercent() {
        eps((ok(PercentLogic.discount("1000", "0", null)) as CalcOutcome.Discount).finalPrice, 1000.0)
        val hundred = ok(PercentLogic.discount("1000", "100", null)) as CalcOutcome.Discount
        eps(hundred.finalPrice, 0.0)
        eps(hundred.saved, 1000.0)
    }

    @Test
    fun discount_negativePercent_increasesPrice() {
        // 음수 할인율(−10%)은 10% 인상으로 계산된다
        val o = ok(PercentLogic.discount("10000", "-10", null)) as CalcOutcome.Discount
        eps(o.finalPrice, 11000.0)
        eps(o.saved, -1000.0)
    }

    @Test
    fun discount_largeNumbers() {
        val o = ok(PercentLogic.discount("1000000000000", "15.5", null)) as CalcOutcome.Discount
        eps(o.finalPrice, 845000000000.0)
        eps(o.saved, 155000000000.0)
    }

    @Test
    fun discount_blankOrInvalidInputs() {
        assertTrue(PercentLogic.discount("", "20", null) is CalcOutcome.Empty)
        assertTrue(PercentLogic.discount("50000", "", null) is CalcOutcome.Empty)
        assertTrue(PercentLogic.discount("50000", "20", "abc") is CalcOutcome.Fail)
        assertTrue(PercentLogic.discount("abc", "20", null) is CalcOutcome.Fail)
        assertEquals(
            CalcError.INVALID_NUMBER,
            (PercentLogic.discount("abc", "20", null) as CalcOutcome.Fail).error,
        )
        // 넘침(overflow)도 숫자 오류로 처리
        assertTrue(PercentLogic.discount("1e308", "-100", null) is CalcOutcome.Fail)
    }

    // ───────────── 비율(%) ─────────────

    @Test
    fun ratio_basicAndDecimal() {
        eps((ok(PercentLogic.ratio("25", "200")) as CalcOutcome.Ratio).percent, 12.5)
        eps((ok(PercentLogic.ratio("1", "3")) as CalcOutcome.Ratio).percent, 33.3333333333, 1e-6)
        eps((ok(PercentLogic.ratio("0", "50")) as CalcOutcome.Ratio).percent, 0.0)
        eps((ok(PercentLogic.ratio("200", "200")) as CalcOutcome.Ratio).percent, 100.0)
    }

    @Test
    fun ratio_negativeAndLargeNumbers() {
        eps((ok(PercentLogic.ratio("-50", "100")) as CalcOutcome.Ratio).percent, -50.0)
        eps((ok(PercentLogic.ratio("5e9", "1e10")) as CalcOutcome.Ratio).percent, 50.0)
        eps((ok(PercentLogic.ratio("150", "100")) as CalcOutcome.Ratio).percent, 150.0)
    }

    @Test
    fun ratio_divideByZero_fails() {
        val o = PercentLogic.ratio("25", "0")
        assertTrue(o is CalcOutcome.Fail)
        assertEquals(CalcError.DIVISION_BY_ZERO, (o as CalcOutcome.Fail).error)
        // -0.0 도 0으로 나누기
        assertTrue(PercentLogic.ratio("25", "-0") is CalcOutcome.Fail)
    }

    @Test
    fun ratio_blankOrInvalid() {
        assertTrue(PercentLogic.ratio("", "200") is CalcOutcome.Empty)
        assertTrue(PercentLogic.ratio("25", " ") is CalcOutcome.Empty)
        assertTrue(PercentLogic.ratio("x", "200") is CalcOutcome.Fail)
    }

    // ───────────── 증감률 ─────────────

    @Test
    fun change_increaseDecreaseAndZero() {
        val up = ok(PercentLogic.change("80000", "100000")) as CalcOutcome.Change
        eps(up.percent, 25.0)
        eps(up.diff, 20000.0)
        assertEquals(1, up.direction)

        val down = ok(PercentLogic.change("100000", "80000")) as CalcOutcome.Change
        eps(down.percent, -20.0)
        eps(down.diff, -20000.0)
        assertEquals(-1, down.direction)

        val same = ok(PercentLogic.change("500", "500")) as CalcOutcome.Change
        eps(same.percent, 0.0)
        eps(same.diff, 0.0)
        assertEquals(0, same.direction)
    }

    @Test
    fun change_negativeBase_usesAbsoluteValue() {
        // -100 → -50: |−100| 기준이므로 +50%
        val o = ok(PercentLogic.change("-100", "-50")) as CalcOutcome.Change
        eps(o.percent, 50.0)
        eps(o.diff, 50.0)
        // -100 → -200: -100%
        eps((ok(PercentLogic.change("-100", "-200")) as CalcOutcome.Change).percent, -100.0)
    }

    @Test
    fun change_zeroBase_fails() {
        val o = PercentLogic.change("0", "100")
        assertTrue(o is CalcOutcome.Fail)
        assertEquals(CalcError.DIVISION_BY_ZERO, (o as CalcOutcome.Fail).error)
    }

    @Test
    fun change_decimalsAndLargeNumbers() {
        eps((ok(PercentLogic.change("3", "4")) as CalcOutcome.Change).percent, 33.3333333333, 1e-6)
        eps((ok(PercentLogic.change("1000000000", "2500000000")) as CalcOutcome.Change).percent, 150.0)
        assertTrue(PercentLogic.change("", "100") is CalcOutcome.Empty)
        assertTrue(PercentLogic.change("100", "bad") is CalcOutcome.Fail)
    }

    // ───────────── X의 Y% ─────────────

    @Test
    fun xOfY_valuePlusAndMinus() {
        val o = ok(PercentLogic.xOfY("20", "50000")) as CalcOutcome.XOfY
        eps(o.value, 10000.0)
        eps(o.plus, 60000.0)
        eps(o.minus, 40000.0)
    }

    @Test
    fun xOfY_zeroAndNegativePercent() {
        val zero = ok(PercentLogic.xOfY("0", "50000")) as CalcOutcome.XOfY
        eps(zero.value, 0.0)
        eps(zero.plus, 50000.0)
        eps(zero.minus, 50000.0)

        val neg = ok(PercentLogic.xOfY("-10", "1000")) as CalcOutcome.XOfY
        eps(neg.value, -100.0)
        eps(neg.plus, 900.0)
        eps(neg.minus, 1100.0)
    }

    @Test
    fun xOfY_decimalsAndLargeNumbers() {
        val o = ok(PercentLogic.xOfY("12.5", "12500")) as CalcOutcome.XOfY
        eps(o.value, 1562.5)
        eps(o.plus, 14062.5)
        eps(o.minus, 10937.5)

        val big = ok(PercentLogic.xOfY("2.5", "1e12")) as CalcOutcome.XOfY
        eps(big.value, 2.5e10)
    }

    @Test
    fun xOfY_blankOrInvalid() {
        assertTrue(PercentLogic.xOfY("", "50000") is CalcOutcome.Empty)
        assertTrue(PercentLogic.xOfY("20", "") is CalcOutcome.Empty)
        assertTrue(PercentLogic.xOfY("20", "abc") is CalcOutcome.Fail)
    }

    // ───────────── 역산·원가 ─────────────

    @Test
    fun reverse_vat_included_supplyAndTax() {
        val o = ok(PercentLogic.reverse("110000", "10", true)) as CalcOutcome.Reverse
        assertTrue(o.isVat)
        eps(o.original, 100000.0)
        eps(o.part, 10000.0)
    }

    @Test
    fun reverse_discountAfter() {
        val o = ok(PercentLogic.reverse("90000", "10", false)) as CalcOutcome.Reverse
        eps(o.original, 100000.0)
        eps(o.part, 10000.0)
    }

    @Test
    fun reverse_decimalsAndZeroPercent() {
        val o = ok(PercentLogic.reverse("121000", "10", true)) as CalcOutcome.Reverse
        eps(o.original, 110000.0)
        eps(o.part, 11000.0)

        val zeroVat = ok(PercentLogic.reverse("50000", "0", true)) as CalcOutcome.Reverse
        eps(zeroVat.original, 50000.0)
        eps(zeroVat.part, 0.0)

        val zeroDiscount = ok(PercentLogic.reverse("50000", "0", false)) as CalcOutcome.Reverse
        eps(zeroDiscount.original, 50000.0)
        eps(zeroDiscount.part, 0.0)
    }

    @Test
    fun reverse_negativeVat_rateOrDiscountOver100_fails() {
        val d = PercentLogic.reverse("90000", "100", false)
        assertTrue(d is CalcOutcome.Fail)
        assertEquals(CalcError.DISCOUNT_OVER_100, (d as CalcOutcome.Fail).error)
        assertTrue(PercentLogic.reverse("90000", "150", false) is CalcOutcome.Fail)

        val v = PercentLogic.reverse("90000", "-100", true)
        assertTrue(v is CalcOutcome.Fail)
        assertEquals(CalcError.VAT_RATE_MIN, (v as CalcOutcome.Fail).error)
        assertTrue(PercentLogic.reverse("90000", "-150", true) is CalcOutcome.Fail)
    }

    @Test
    fun reverse_blankOrInvalid() {
        assertTrue(PercentLogic.reverse("", "10", true) is CalcOutcome.Empty)
        assertTrue(PercentLogic.reverse("110000", "", true) is CalcOutcome.Empty)
        assertTrue(PercentLogic.reverse("110000", "ten", true) is CalcOutcome.Fail)
    }

    // ───────────── 본전 수익률 ─────────────

    @Test
    fun breakeven_knownValues() {
        eps((ok(PercentLogic.breakeven("20")) as CalcOutcome.Breakeven).needed, 25.0)
        eps((ok(PercentLogic.breakeven("10")) as CalcOutcome.Breakeven).needed, 11.1111111111, 1e-6)
        eps((ok(PercentLogic.breakeven("30")) as CalcOutcome.Breakeven).needed, 42.8571428571, 1e-6)
        eps((ok(PercentLogic.breakeven("50")) as CalcOutcome.Breakeven).needed, 100.0)
        val zero = ok(PercentLogic.breakeven("0")) as CalcOutcome.Breakeven
        eps(zero.needed, 0.0)
        eps(zero.loss, 0.0)
    }

    @Test
    fun breakeven_loss100OrMore_fails() {
        val o = PercentLogic.breakeven("100")
        assertTrue(o is CalcOutcome.Fail)
        assertEquals(CalcError.BREAKEVEN_FULL, (o as CalcOutcome.Fail).error)
        assertTrue(PercentLogic.breakeven("120") is CalcOutcome.Fail)
        eps((ok(PercentLogic.breakeven("99")) as CalcOutcome.Breakeven).needed, 9900.0)
    }

    @Test
    fun breakeven_negativeOrBlank() {
        val n = PercentLogic.breakeven("-5")
        assertTrue(n is CalcOutcome.Fail)
        assertEquals(CalcError.BREAKEVEN_NEGATIVE, (n as CalcOutcome.Fail).error)
        assertTrue(PercentLogic.breakeven("") is CalcOutcome.Empty)
        assertTrue(PercentLogic.breakeven("abc") is CalcOutcome.Fail)
    }

    // ───────────── 파싱 ─────────────

    @Test
    fun parse_handlesCommasSpacesUnicodeMinusAndBlanks() {
        assertEquals(Parsed.Ok(50000.0), PercentLogic.parse("50,000"))
        assertEquals(Parsed.Ok(12.5), PercentLogic.parse(" 12.5 "))
        assertEquals(Parsed.Ok(-20.0), PercentLogic.parse("\u221220"))
        assertEquals(Parsed.Ok(-0.5), PercentLogic.parse("-0.5"))
        assertTrue(PercentLogic.parse("") is Parsed.Blank)
        assertTrue(PercentLogic.parse(null) is Parsed.Blank)
        assertTrue(PercentLogic.parse("   ") is Parsed.Blank)
        assertTrue(PercentLogic.parse("-") is Parsed.Blank)
        assertTrue(PercentLogic.parse(".") is Parsed.Blank)
        assertTrue(PercentLogic.parse("abc") is Parsed.Bad)
        assertTrue(PercentLogic.parse("12.3.4") is Parsed.Bad)
        assertTrue(PercentLogic.parse("1e999") is Parsed.Bad)
        assertTrue(PercentLogic.parse("NaN") is Parsed.Bad)
    }

    // ───────────── 숫자 표시 형식 ─────────────

    @Test
    fun formatNumber_commaGroupingAndDecimalPlaces() {
        assertEquals("1,234,568", PercentLogic.formatNumber(1234567.891, 0)) // HALF_UP
        assertEquals("1,235", PercentLogic.formatNumber(1234.6, 0))
        assertEquals("1,234.5", PercentLogic.formatNumber(1234.5, 1))
        assertEquals("1,234.5", PercentLogic.formatNumber(1234.5, 2)) // 끝의 0은 지운다
        assertEquals("1,234.57", PercentLogic.formatNumber(1234.565, 2))
        assertEquals("1,234.5678", PercentLogic.formatNumber(1234.5678, 4))
        assertEquals("1,234.5679", PercentLogic.formatNumber(1234.56789, 4))
        assertEquals("33.3", PercentLogic.formatNumber(100.0 / 3.0, 1))
        assertEquals("33", PercentLogic.formatNumber(100.0 / 3.0, 0))
        assertEquals("33.33", PercentLogic.formatNumber(100.0 / 3.0, 2))
        assertEquals("33.3333", PercentLogic.formatNumber(100.0 / 3.0, 4))
        assertEquals("25", PercentLogic.formatNumber(25.0, 1))
        assertEquals("0", PercentLogic.formatNumber(0.0, 2))
    }

    @Test
    fun formatNumber_negativeAndNegativeZeroAndLargeNumbers() {
        assertEquals("-1,234.5", PercentLogic.formatNumber(-1234.5, 1))
        assertEquals("0", PercentLogic.formatNumber(-0.0001, 1)) // -0 이 되지 않는다
        assertEquals("0", PercentLogic.formatNumber(-0.0, 2))
        assertEquals("1,000,000,000,000", PercentLogic.formatNumber(1e12, 0))
        assertEquals("10,000,000,000,000", PercentLogic.formatNumber(9999999999999.9, 0))
        assertEquals("2,500,000,000,000.5", PercentLogic.formatNumber(2500000000000.5, 2))
        assertEquals("0.0001", PercentLogic.formatNumber(0.0001, 4))
        assertEquals("1.5", PercentLogic.formatNumber(1.4999999, 4))
    }

    @Test
    fun formatPercentAndSigned() {
        assertEquals("12.5%", PercentLogic.formatPercent(12.5, 1))
        assertEquals("12.5%", PercentLogic.formatPercent(12.5, 2))
        assertEquals("13%", PercentLogic.formatPercent(12.5, 0))
        assertEquals("+25%", PercentLogic.formatSignedPercent(25.0, 1))
        assertEquals("-20%", PercentLogic.formatSignedPercent(-20.0, 1))
        assertEquals("0%", PercentLogic.formatSignedPercent(0.0, 1))
        assertEquals("+20,000", PercentLogic.formatSignedNumber(20000.0, 0))
        assertEquals("-5,000.5", PercentLogic.formatSignedNumber(-5000.5, 1))
        assertEquals("0", PercentLogic.formatSignedNumber(0.0, 0))
        assertEquals("50,000", PercentLogic.formatCompact(50000.0))
        assertEquals("20.5", PercentLogic.formatCompact(20.5))
        assertEquals("—", PercentLogic.formatNumber(Double.NaN, 2))
    }

    @Test
    fun decimalOptions_cover0_1_2_4() {
        assertEquals(listOf(0, 1, 2, 4), PercentLogic.DECIMAL_OPTIONS)
        assertEquals(1, PercentLogic.DEFAULT_DECIMALS)
    }
}
