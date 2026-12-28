package com.jootaanim.percentcalc

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/** 계산 모드 6가지. */
enum class CalcMode(val key: String) {
    DISCOUNT("discount"),
    RATIO("ratio"),
    CHANGE("change"),
    X_OF_Y("x_of_y"),
    REVERSE("reverse"),
    BREAKEVEN("breakeven");

    companion object {
        fun fromKey(key: String?): CalcMode = values().firstOrNull { it.key == key } ?: DISCOUNT
    }
}

/** 입력 검증 오류 종류. */
enum class CalcError {
    DIVISION_BY_ZERO,
    INVALID_NUMBER,
    DISCOUNT_OVER_100,
    VAT_RATE_MIN,
    BREAKEVEN_FULL,
    BREAKEVEN_NEGATIVE,
}

/** 문자열 파싱 결과. */
sealed class Parsed {
    object Blank : Parsed()
    object Bad : Parsed()
    data class Ok(val value: Double) : Parsed()
}

/** 계산 결과 — 모드별로 검증된 숫자만 담는다. 표시 문구 변환은 화면이 맡는다. */
sealed class CalcOutcome {
    /** 값이 아직 비어 있어 결과가 없는 상태. */
    object Empty : CalcOutcome()

    /** 계산할 수 없는 입력. */
    data class Fail(val error: CalcError) : CalcOutcome()

    /** 할인·세일 — 원가 × (1 - 할인%) × (1 - 추가 할인%). */
    data class Discount(
        val original: Double,
        val percent: Double,
        val extraPercent: Double?,
        val finalPrice: Double,
        val saved: Double,
    ) : CalcOutcome()

    /** 비율(%) — A는 B의 몇 %인가. */
    data class Ratio(val a: Double, val b: Double, val percent: Double) : CalcOutcome()

    /** 증감률 — A에서 B로 몇 % 올랐거나 내렸는가. */
    data class Change(val a: Double, val b: Double, val percent: Double, val diff: Double) : CalcOutcome() {
        val direction: Int get() = when {
            diff > 0.0 -> 1
            diff < 0.0 -> -1
            else -> 0
        }
    }

    /** X의 Y% — 기준값의 퍼센트 금액과 +·− 결과. */
    data class XOfY(val percent: Double, val base: Double, val value: Double) : CalcOutcome() {
        val plus: Double get() = base + value
        val minus: Double get() = base - value
    }

    /** 역산·원가 — 할인/부가세가 포함된 최종가에서 원래 가격을 거꾸로 계산. */
    data class Reverse(
        val finalPrice: Double,
        val percent: Double,
        val isVat: Boolean,
        val original: Double,
        val part: Double,
    ) : CalcOutcome()

    /** 본전 수익률 — −X% 손실을 회복하려면 +?%가 필요한가. */
    data class Breakeven(val loss: Double, val needed: Double) : CalcOutcome()

    val isOk: Boolean get() = this !is Empty && this !is Fail
}

object PercentLogic {

    /** 화면에서 고를 수 있는 소수점 자릿수. */
    val DECIMAL_OPTIONS = listOf(0, 1, 2, 4)
    const val DEFAULT_DECIMALS = 1

    private val UNSET = Parsed.Blank

    /**
     * 사용자가 입력한 문자열을 숫자로 읽는다.
     * - 빈 칸·"-"·"."만 있으면 Blank(아직 입력 전)
     * - 숫자로 읽을 수 없거나 무한대·NaN이면 Bad
     * - 천 단위 콤마·공백·유니코드 마이너스(−)는 허용한다.
     */
    fun parse(raw: String?): Parsed {
        val cleaned = (raw ?: "")
            .trim()
            .replace(",", "")
            .replace(" ", "")
            .replace("\u00A0", "")
            .replace("−", "-")
            .replace("–", "-")
            .replace("‐", "-")
        if (cleaned.isEmpty() || cleaned == "-" || cleaned == "." || cleaned == "-." || cleaned == "+") return UNSET
        val v = cleaned.toDoubleOrNull() ?: return Parsed.Bad
        if (v.isNaN() || v.isInfinite()) return Parsed.Bad
        return Parsed.Ok(v)
    }

    // ───────────── 6가지 계산 ─────────────

    fun discount(originalRaw: String?, percentRaw: String?, extraRaw: String?): CalcOutcome {
        val orig = when (val p = parse(originalRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val pct = when (val p = parse(percentRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val extra: Double? = when (val p = parse(extraRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> null
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val finalPrice = orig * (1.0 - pct / 100.0) * (1.0 - (extra ?: 0.0) / 100.0)
        val saved = orig - finalPrice
        if (!finalPrice.isFinite() || !saved.isFinite()) return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        return CalcOutcome.Discount(orig, pct, extra, finalPrice, saved)
    }

    /** A가 B의 몇 %인가. B가 0이면 나눌 수 없다. */
    fun ratio(aRaw: String?, bRaw: String?): CalcOutcome {
        val a = when (val p = parse(aRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val b = when (val p = parse(bRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        if (b == 0.0) return CalcOutcome.Fail(CalcError.DIVISION_BY_ZERO)
        val percent = a / b * 100.0
        if (!percent.isFinite()) return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        return CalcOutcome.Ratio(a, b, percent)
    }

    /** A에서 B로의 증감률 (%) = (B - A) ÷ |A| × 100. A가 0이면 나눌 수 없다. */
    fun change(aRaw: String?, bRaw: String?): CalcOutcome {
        val a = when (val p = parse(aRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val b = when (val p = parse(bRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        if (a == 0.0) return CalcOutcome.Fail(CalcError.DIVISION_BY_ZERO)
        val percent = (b - a) / abs(a) * 100.0
        val diff = b - a
        if (!percent.isFinite() || !diff.isFinite()) return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        return CalcOutcome.Change(a, b, percent, diff)
    }

    /** 기준값 B의 퍼센트 A% = B × A ÷ 100. */
    fun xOfY(percentRaw: String?, baseRaw: String?): CalcOutcome {
        val pct = when (val p = parse(percentRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val base = when (val p = parse(baseRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val value = base * pct / 100.0
        if (!value.isFinite()) return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        return CalcOutcome.XOfY(pct, base, value)
    }

    /**
     * 최종 가격에서 원래 가격을 거꾸로 계산한다.
     * - 부가세 포함: 원래 가격 = 최종가 ÷ (1 + 세율/100), 부가세 = 최종가 − 원래 가격
     * - 할인 후:     원래 가격 = 최종가 ÷ (1 − 할인율/100), 할인액 = 원래 가격 − 최종가
     */
    fun reverse(finalRaw: String?, percentRaw: String?, isVat: Boolean): CalcOutcome {
        val finalPrice = when (val p = parse(finalRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val pct = when (val p = parse(percentRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        val denom: Double
        if (isVat) {
            denom = 1.0 + pct / 100.0
            if (denom <= 0.0) return CalcOutcome.Fail(CalcError.VAT_RATE_MIN)
        } else {
            denom = 1.0 - pct / 100.0
            if (denom <= 0.0) return CalcOutcome.Fail(CalcError.DISCOUNT_OVER_100)
        }
        val original = finalPrice / denom
        val part = if (isVat) finalPrice - original else original - finalPrice
        if (!original.isFinite() || !part.isFinite()) return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        return CalcOutcome.Reverse(finalPrice, pct, isVat, original, part)
    }

    /** −X% 손실을 회복하려면 필요한 상승률 = X ÷ (100 − X) × 100. */
    fun breakeven(lossRaw: String?): CalcOutcome {
        val loss = when (val p = parse(lossRaw)) {
            is Parsed.Ok -> p.value
            Parsed.Blank -> return CalcOutcome.Empty
            Parsed.Bad -> return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        }
        if (loss < 0.0) return CalcOutcome.Fail(CalcError.BREAKEVEN_NEGATIVE)
        if (loss >= 100.0) return CalcOutcome.Fail(CalcError.BREAKEVEN_FULL)
        val needed = loss / (100.0 - loss) * 100.0
        if (!needed.isFinite()) return CalcOutcome.Fail(CalcError.INVALID_NUMBER)
        return CalcOutcome.Breakeven(loss, needed)
    }

    // ───────────── 숫자 표시 형식 ─────────────

    /**
     * 결과 숫자를 천 단위 콤마와 최대 [decimals]자리 소수로 표시한다.
     * 소수 끝의 0은 지우고, 반올림은 HALF_UP, -0은 "0"으로 정규화한다.
     */
    fun formatNumber(value: Double, decimals: Int): String {
        if (!value.isFinite()) return "—"
        val scale = decimals.coerceIn(0, 6)
        val rounded = BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP)
        if (rounded.compareTo(BigDecimal.ZERO) == 0) return "0"
        val stripped = rounded.stripTrailingZeros()
        val bd = if (stripped.scale() < 0) stripped.setScale(0) else stripped
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("#,##0.######", symbols)
        df.roundingMode = RoundingMode.HALF_UP
        df.maximumFractionDigits = scale
        df.minimumFractionDigits = 0
        df.isGroupingUsed = true
        return df.format(bd)
    }

    /** 소수점 자릿수 설정을 적용한 퍼센트 문자열(예: "12.5%"). */
    fun formatPercent(value: Double, decimals: Int): String = formatNumber(value, decimals) + "%"

    /** 양수에 + 부호를 붙이는 부호 있는 숫자(예: "+20,000" / "-5,000" / "0"). */
    fun formatSignedNumber(value: Double, decimals: Int): String {
        val s = formatNumber(value, decimals)
        return if (value > 0.0 && !s.startsWith("-") && s != "0") "+$s" else s
    }

    /** 양수에 + 부호를 붙이는 퍼센트(예: "+25%" / "-20%"). */
    fun formatSignedPercent(value: Double, decimals: Int): String = formatSignedNumber(value, decimals) + "%"

    /** 계산식에 쓰는 짧은 숫자 — 고정 자릿수 안에서 자연스럽게(예: 원가 50,000, 할인 20). */
    fun formatCompact(value: Double): String = formatNumber(value, 4)
}
