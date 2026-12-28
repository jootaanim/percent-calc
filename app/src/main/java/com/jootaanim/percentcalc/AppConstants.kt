package com.jootaanim.percentcalc

import android.view.ViewGroup

// 레이아웃 크기 상수
const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

// 하단 탭
const val TAB_CALC = 0
const val TAB_HISTORY = 1
const val TAB_MORE = 2

// 입력 칸 키
const val FIELD_ORIGINAL = "original"
const val FIELD_PERCENT = "percent"
const val FIELD_EXTRA = "extra"
const val FIELD_A = "a"
const val FIELD_B = "b"
const val FIELD_BASE = "base"
const val FIELD_FINAL = "final"
const val FIELD_LOSS = "loss"

internal const val KEY_EXTRA_ON = "__extra_on"
internal const val KEY_REVERSE_VAT = "__reverse_vat"

/** 빠른 선택 퍼센트 칩 */
val PRESETS = listOf("5", "10", "15", "20", "30", "50")

/** 본전 수익률 미니 예시 손실률(%) */
val BREAKEVEN_EXAMPLES = listOf(10, 20, 30, 50)

/** 언어 선택지 — "" 은 시스템 기본. */
val LANGUAGE_TAGS = listOf("", "ko", "en", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")

fun modeTitleRes(m: CalcMode): Int = when (m) {
    CalcMode.DISCOUNT -> R.string.mode_discount
    CalcMode.RATIO -> R.string.mode_ratio
    CalcMode.CHANGE -> R.string.mode_change
    CalcMode.X_OF_Y -> R.string.mode_x_of_y
    CalcMode.REVERSE -> R.string.mode_reverse
    CalcMode.BREAKEVEN -> R.string.mode_breakeven
}

fun modeDescRes(m: CalcMode): Int = when (m) {
    CalcMode.DISCOUNT -> R.string.desc_discount
    CalcMode.RATIO -> R.string.desc_ratio
    CalcMode.CHANGE -> R.string.desc_change
    CalcMode.X_OF_Y -> R.string.desc_x_of_y
    CalcMode.REVERSE -> R.string.desc_reverse
    CalcMode.BREAKEVEN -> R.string.desc_breakeven
}

fun errorRes(e: CalcError): Int = when (e) {
    CalcError.DIVISION_BY_ZERO -> R.string.err_division_zero
    CalcError.INVALID_NUMBER -> R.string.err_invalid_number
    CalcError.DISCOUNT_OVER_100 -> R.string.err_discount_over_100
    CalcError.VAT_RATE_MIN -> R.string.err_vat_min
    CalcError.BREAKEVEN_FULL -> R.string.err_breakeven_full
    CalcError.BREAKEVEN_NEGATIVE -> R.string.err_breakeven_negative
}
