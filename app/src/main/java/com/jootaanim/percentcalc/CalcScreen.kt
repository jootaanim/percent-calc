package com.jootaanim.percentcalc

import android.content.res.ColorStateList
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat

// ───────────────────────── 공통 헤더 ─────────────────────────

/** 화면 맨 위 제목 줄 — 오른쪽 i 버튼으로 어디서나 ‘문의하기 · 앱 정보’를 연다. */
internal fun MainActivity.buildHeader(title: String, titleTag: String, showBack: Boolean = false): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "header_row"
    }
    if (showBack) {
        val back = TextView(this).apply {
            text = "←"
            gravity = Gravity.CENTER
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 19f)
            setTextColor(col(R.color.text_primary))
            typeface = boldTypeface()
            includeFontPadding = false
            background = rippleBg(col(R.color.fill), 18f)
            tag = "btn_info_back"
            contentDescription = getString(R.string.back_desc)
            isClickable = true
            isFocusable = true
            setOnClickListener { closeInfo() }
        }
        row.addView(back, LinearLayout.LayoutParams(dp(36f), dp(36f)).apply { rightMargin = dp(8f) })
    }
    val tv = styledText(title, 19f, col(R.color.text_primary), bold = true).apply {
        tag = titleTag
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }
    row.addView(tv, LinearLayout.LayoutParams(0, dp(36f), 1f).apply { gravity = Gravity.CENTER_VERTICAL })
    if (!showBack) {
        val info = TextView(this).apply {
            text = "i"
            gravity = Gravity.CENTER
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(col(R.color.text_secondary))
            typeface = boldTypeface()
            includeFontPadding = false
            background = rippleBg(col(R.color.card), 18f, strokeWidthDp = 1f, strokeColor = col(R.color.card_stroke))
            tag = "btn_info"
            contentDescription = getString(R.string.btn_info_desc)
            isClickable = true
            isFocusable = true
            setOnClickListener { openInfo() }
        }
        row.addView(info, LinearLayout.LayoutParams(dp(36f), dp(36f)).apply { leftMargin = dp(8f) })
    }
    return row
}

// ───────────────────────── 계산 화면 ─────────────────────────

internal fun MainActivity.buildCalcScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "calc_screen"
        setPadding(dp(16f), dp(4f), dp(16f), dp(8f))
    }
    col.addView(buildHeader(getString(R.string.app_name), "calc_title"), matchWrap())

    // 모드 칩 — 누르는 즉시 전환(가로로 흐르며 줄바꿈)
    val chipFlow = FlowLayout(this, 5f, 5f).apply {
        tag = "mode_chips"
        setPadding(0, dp(4f), 0, 0)
    }
    for ((i, m) in CalcMode.values().withIndex()) {
        val selected = m == mode
        val chip = pillButton(
            text = getString(modeTitleRes(m)),
            textColor = col(if (selected) R.color.white else R.color.text_secondary),
            bg = col(if (selected) R.color.accent else R.color.card),
            strokeColor = if (selected) 0 else col(R.color.card_stroke),
            tag = "mode_chip_$i",
            heightDp = 30f,
            radiusDp = 15f,
            sizeSp = 12.5f,
            hPadDp = 10f,
        )
        chip.setOnClickListener { selectMode(m) }
        chipFlow.addView(chip, ViewGroup.LayoutParams(WRAP, WRAP))
    }
    col.addView(chipFlow, matchWrap())

    // 소수점 자릿수 — 어느 모드에서나 바로 바꿀 수 있게 맨 위에 둔다
    col.addView(decimalsRow(), matchWrap().apply { topMargin = dp(4f) })

    // 입력 카드
    col.addView(buildInputCard(), matchWrap().apply { topMargin = dp(6f) })

    // 결과 카드
    val resultCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(22f)
        setPadding(dp(16f), dp(12f), dp(16f), dp(10f))
        tag = "result_card"
    }
    val rc = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "result_container"
    }
    resultCard.addView(rc, matchWrap())
    col.addView(resultCard, matchWrap().apply { topMargin = dp(6f) })
    resultContainer = rc
    lastOutcome = computeOutcome()
    fillResultCard(rc, lastOutcome)
    return col
}

private fun MainActivity.buildInputCard(): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(22f)
        setPadding(dp(14f), dp(10f), dp(14f), dp(8f))
        tag = "input_card"
    }
    val st = stateOf(mode)
    when (mode) {
        CalcMode.DISCOUNT -> {
            addField(card, FIELD_ORIGINAL, getString(R.string.label_original_price), getString(R.string.hint_amount), 0f)
            addField(
                card, FIELD_PERCENT, getString(R.string.label_discount_percent), getString(R.string.hint_percent), 6f,
                trailing = extraToggle(st.extraOn),
            )
            card.addView(presetBlock(), matchWrap().apply { topMargin = dp(5f) })
            if (st.extraOn) {
                addField(card, FIELD_EXTRA, getString(R.string.label_extra_discount_percent), getString(R.string.hint_percent), 6f)
            }
        }
        CalcMode.RATIO -> {
            addField(card, FIELD_A, getString(R.string.label_ratio_a), getString(R.string.hint_value), 0f)
            addField(card, FIELD_B, getString(R.string.label_ratio_b), getString(R.string.hint_value), 6f)
        }
        CalcMode.CHANGE -> {
            addField(card, FIELD_A, getString(R.string.label_change_a), getString(R.string.hint_value), 0f)
            addField(card, FIELD_B, getString(R.string.label_change_b), getString(R.string.hint_value), 6f)
        }
        CalcMode.X_OF_Y -> {
            addField(card, FIELD_BASE, getString(R.string.label_base_value), getString(R.string.hint_value), 0f)
            addField(card, FIELD_PERCENT, getString(R.string.label_percent), getString(R.string.hint_percent), 6f)
            card.addView(presetBlock(), matchWrap().apply { topMargin = dp(5f) })
        }
        CalcMode.REVERSE -> {
            addField(card, FIELD_FINAL, getString(R.string.label_final_price), getString(R.string.hint_amount), 0f)
            val pctLabel = if (st.reverseVat) getString(R.string.label_vat_percent) else getString(R.string.label_discount_percent)
            addField(
                card, FIELD_PERCENT, pctLabel, getString(R.string.hint_percent), 6f,
                trailing = reverseTypeToggle(st.reverseVat),
            )
            card.addView(presetBlock(), matchWrap().apply { topMargin = dp(5f) })
        }
        CalcMode.BREAKEVEN -> {
            addField(card, FIELD_LOSS, getString(R.string.label_loss_percent), getString(R.string.hint_loss), 0f)
            card.addView(presetBlock(), matchWrap().apply { topMargin = dp(5f) })
        }
    }
    return card
}

private fun MainActivity.addField(
    card: LinearLayout,
    key: String,
    label: String,
    hint: String,
    topDp: Float,
    trailing: View? = null,
) {
    card.addView(inputField(key, label, hint, field(mode, key), trailing), matchWrap().apply { topMargin = dp(topDp) })
}

private fun MainActivity.inputField(
    key: String,
    label: String,
    hint: String,
    value: String,
    trailing: View? = null,
): View {
    val wrap = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "field_$key"
    }
    val labelRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(2f), 0, 0, dp(3f))
    }
    labelRow.addView(
        styledText(label, 12.5f, col(R.color.text_secondary), medium = true),
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    if (trailing != null) labelRow.addView(trailing, LinearLayout.LayoutParams(WRAP, WRAP))
    wrap.addView(labelRow, matchWrap())

    val et = EditText(this).apply {
        this.hint = hint
        if (value.isNotEmpty()) setText(value)
        setSelection(text.length)
        textSize = 18f
        typeface = boldTypeface()
        setTextColor(col(R.color.text_primary))
        setHintTextColor(col(R.color.text_faint))
        setBackground(rounded(col(R.color.fill), 12f))
        setPadding(dp(12f), dp(8f), dp(12f), dp(8f))
        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
        imeOptions = EditorInfo.IME_ACTION_DONE
        tag = "input_$key"
        isSaveEnabled = false
    }
    et.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            if (suppressWatchers) return
            setField(mode, key, s?.toString() ?: "")
        }
    })
    wrap.addView(et, matchWrap())
    return wrap
}

private fun MainActivity.presetBlock(): View {
    val flow = FlowLayout(this, 5f, 6f).apply {
        tag = "preset_row"
    }
    for (p in PRESETS) {
        val chip = pillButton(
            text = "$p%",
            textColor = col(R.color.accent),
            bg = col(R.color.accent_soft),
            strokeColor = col(R.color.accent_border),
            tag = "preset_$p",
            heightDp = 26f,
            radiusDp = 13f,
            sizeSp = 12f,
            hPadDp = 9f,
        )
        chip.setOnClickListener { applyPreset(p) }
        flow.addView(chip, ViewGroup.LayoutParams(WRAP, WRAP))
    }
    return flow
}

/** ‘할인율’ 라벨 줄 오른쪽에 붙는 컴팩트한 추가 할인 토글. */
private fun MainActivity.extraToggle(checked: Boolean): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "extra_row"
    }
    row.addView(
        styledText(getString(R.string.label_extra_discount), 12f, col(R.color.text_secondary), medium = true),
        LinearLayout.LayoutParams(WRAP, WRAP).apply { rightMargin = dp(4f) },
    )
    val sw = SwitchCompat(this).apply {
        isChecked = checked
        tag = "switch_extra"
        trackTintList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
            intArrayOf(col(R.color.accent), col(R.color.fill_strong)),
        )
        thumbTintList = ColorStateList.valueOf(col(R.color.white))
        setOnCheckedChangeListener { _, isChecked -> setExtraDiscount(isChecked) }
    }
    row.addView(sw, LinearLayout.LayoutParams(WRAP, WRAP))
    return row
}

/** ‘부가세율/할인율’ 라벨 줄 오른쪽에 붙는 부가세 포함 / 할인 후 전환 칩. */
private fun MainActivity.reverseTypeToggle(isVat: Boolean): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        tag = "reverse_type_row"
    }
    val options = listOf(true to R.string.reverse_vat, false to R.string.reverse_discount)
    for ((i, opt) in options.withIndex()) {
        val selected = opt.first == isVat
        val chip = pillButton(
            text = getString(opt.second),
            textColor = col(if (selected) R.color.white else R.color.text_secondary),
            bg = if (selected) col(R.color.accent) else col(R.color.fill),
            tag = if (opt.first) "rev_vat" else "rev_discount",
            heightDp = 26f,
            radiusDp = 9f,
            sizeSp = 11.5f,
            hPadDp = 8f,
        )
        chip.setOnClickListener { selectReverseType(opt.first) }
        row.addView(chip, LinearLayout.LayoutParams(WRAP, WRAP).apply { if (i == 0) rightMargin = dp(4f) })
    }
    return row
}

private fun MainActivity.decimalsRow(): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "decimals_row"
    }
    row.addView(
        styledText(getString(R.string.decimals_label), 12f, col(R.color.text_secondary), medium = true),
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    for (d in PercentLogic.DECIMAL_OPTIONS) {
        val selected = d == decimals
        val chip = pillButton(
            text = d.toString(),
            textColor = col(if (selected) R.color.white else R.color.text_secondary),
            bg = col(if (selected) R.color.accent else R.color.fill),
            tag = "dec_$d",
            heightDp = 26f,
            radiusDp = 9f,
            sizeSp = 12f,
            hPadDp = 0f,
        )
        chip.setOnClickListener { selectDecimals(d) }
        row.addView(chip, LinearLayout.LayoutParams(dp(32f), dp(26f)).apply { leftMargin = dp(4f) })
    }
    return row
}

internal fun MainActivity.dividerView(topDp: Float = 12f): View = View(this).apply {
    background = null
    setBackgroundColor(col(R.color.divider))
    layoutParams = LinearLayout.LayoutParams(MATCH, dp(1f)).apply { topMargin = dp(topDp) }
}

// ───────────────────────── 결과 카드 ─────────────────────────

internal fun MainActivity.fillResultCard(container: LinearLayout, outcome: CalcOutcome) {
    container.removeAllViews()
    when (outcome) {
        is CalcOutcome.Empty -> {
            container.addView(
                styledText(getString(R.string.result_empty_title), 15f, col(R.color.text_primary), bold = true).apply {
                    tag = "result_empty"
                },
                matchWrap(),
            )
            container.addView(
                styledText(getString(modeDescRes(mode)), 12f, col(R.color.text_muted)).apply {
                    tag = "result_empty_sub"
                    setLineSpacing(0f, 1.25f)
                    setPadding(0, dp(5f), 0, 0)
                },
                matchWrap(),
            )
            return
        }
        is CalcOutcome.Fail -> {
            container.addView(
                styledText(getString(errorRes(outcome.error)), 15f, col(R.color.up), bold = true).apply {
                    tag = "result_error"
                },
                matchWrap(),
            )
            return
        }
        else -> {}
    }

    // 라벨 줄 (+ 증감 배지)
    val labelRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    labelRow.addView(
        styledText(headlineLabel(outcome), 13f, col(R.color.text_secondary), medium = true).apply {
            tag = "result_label"
            setLineSpacing(0f, 1.15f)
        },
        LinearLayout.LayoutParams(WRAP, WRAP),
    )
    if (outcome is CalcOutcome.Change) {
        val textRes: Int
        val fgRes: Int
        val bgRes: Int
        when (outcome.direction) {
            1 -> { textRes = R.string.result_up; fgRes = R.color.up; bgRes = R.color.up_soft }
            -1 -> { textRes = R.string.result_down; fgRes = R.color.down; bgRes = R.color.down_soft }
            else -> { textRes = R.string.result_no_change; fgRes = R.color.text_secondary; bgRes = R.color.fill }
        }
        val badge = pillButton(
            text = getString(textRes),
            textColor = col(fgRes),
            bg = col(bgRes),
            tag = "result_badge",
            heightDp = 22f,
            radiusDp = 7f,
            sizeSp = 11f,
            hPadDp = 8f,
        )
        labelRow.addView(badge, LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(6f) })
    }
    container.addView(labelRow, matchWrap())

    // 큰 결과 숫자
    val headColor = when {
        outcome is CalcOutcome.Change && outcome.direction > 0 -> col(R.color.up)
        outcome is CalcOutcome.Change && outcome.direction < 0 -> col(R.color.down)
        else -> col(R.color.text_primary)
    }
    container.addView(
        styledText(headlineText(outcome), 32f, headColor, bold = true).apply {
            tag = "result_headline"
            setPadding(0, dp(3f), 0, 0)
            setLineSpacing(0f, 1.05f)
        },
        matchWrap(),
    )

    // 비율 프로그레스 바
    if (outcome is CalcOutcome.Ratio) {
        val bar = ratioBar(outcome.percent)
        container.addView(bar, LinearLayout.LayoutParams(MATCH, dp(10f)).apply { topMargin = dp(10f) })
    }

    // 세부 행
    val rows = resultRows(outcome)
    if (rows.isNotEmpty()) {
        container.addView(dividerView(8f))
        for ((i, r) in rows.withIndex()) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            row.addView(
                styledText(r.first, 13f, col(R.color.text_secondary)).apply { setLineSpacing(0f, 1.15f) },
                LinearLayout.LayoutParams(0, WRAP, 1f),
            )
            row.addView(
                styledText(r.second, 15f, col(R.color.text_primary), bold = true).apply {
                    tag = "result_row_$i"
                },
                LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(8f) },
            )
            container.addView(row, matchWrap().apply { topMargin = if (i == 0) dp(6f) else dp(5f) })
        }
    }

    // 계산식
    container.addView(
        styledText(formulaText(outcome), 11.5f, col(R.color.text_muted)).apply {
            tag = "result_formula"
            setPadding(0, dp(6f), 0, 0)
        },
        matchWrap(),
    )

    // 본전 수익률 미니 안내 + 예시 칩
    if (outcome is CalcOutcome.Breakeven) {
        container.addView(
            styledText(getString(R.string.breakeven_hint), 11.5f, col(R.color.text_secondary)).apply {
                tag = "breakeven_hint"
                setLineSpacing(0f, 1.25f)
                setPadding(0, dp(6f), 0, 0)
            },
            matchWrap(),
        )
        val exRow = FlowLayout(this, 5f, 6f).apply {
            tag = "breakeven_examples"
            setPadding(0, dp(6f), 0, 0)
        }
        for (x in BREAKEVEN_EXAMPLES) {
            val needed = x / (100.0 - x) * 100.0
            val chip = pillButton(
                text = getString(R.string.example_fmt, PercentLogic.formatCompact(x.toDouble()), PercentLogic.formatNumber(needed, 1)),
                textColor = col(R.color.accent),
                bg = col(R.color.accent_soft),
                strokeColor = col(R.color.accent_border),
                tag = "be_example_$x",
                heightDp = 28f,
                radiusDp = 14f,
                sizeSp = 11.5f,
                hPadDp = 9f,
            )
            chip.setOnClickListener { setInputViaUi(FIELD_LOSS, x.toString()) }
            exRow.addView(chip, ViewGroup.LayoutParams(WRAP, WRAP))
        }
        container.addView(exRow, matchWrap())
    }

    // 복사 · 기록에 저장
    val btnRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
    val copy = pillButton(
        text = getString(R.string.btn_copy),
        textColor = col(R.color.text_primary),
        bg = col(R.color.fill),
        tag = "btn_copy",
        heightDp = 42f,
        radiusDp = 13f,
        sizeSp = 14.5f,
    )
    copy.setOnClickListener { copyCurrentResult() }
    val save = pillButton(
        text = getString(R.string.btn_save),
        textColor = col(R.color.white),
        bg = col(R.color.accent),
        tag = "btn_save",
        heightDp = 42f,
        radiusDp = 13f,
        sizeSp = 14.5f,
    )
    save.setOnClickListener { saveCurrentToHistory() }
    btnRow.addView(copy, LinearLayout.LayoutParams(0, dp(42f), 1f).apply { rightMargin = dp(8f) })
    btnRow.addView(save, LinearLayout.LayoutParams(0, dp(42f), 1.25f))
    container.addView(btnRow, matchWrap().apply { topMargin = dp(10f) })
}

private fun MainActivity.ratioBar(percent: Double): View {
    val fraction = (percent / 100.0).coerceIn(0.0, 1.0)
    val track = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = rounded(col(R.color.accent_track), 5f)
        clipToOutline = true
        tag = "ratio_bar"
        contentDescription = PercentLogic.formatPercent(percent, decimals)
    }
    val fill = View(this).apply {
        background = rounded(col(R.color.accent), 5f)
        tag = "ratio_fill"
    }
    val rest = View(this)
    when {
        fraction >= 1.0 -> track.addView(fill, LinearLayout.LayoutParams(0, MATCH, 1f))
        fraction <= 0.0 -> track.addView(rest, LinearLayout.LayoutParams(0, MATCH, 1f))
        else -> {
            track.addView(fill, LinearLayout.LayoutParams(0, MATCH, fraction.toFloat()))
            track.addView(rest, LinearLayout.LayoutParams(0, MATCH, (1.0 - fraction).toFloat()))
        }
    }
    return track
}

// ───────────────────────── 결과 문구 계산 ─────────────────────────

internal fun MainActivity.headlineLabel(o: CalcOutcome): String = when (o) {
    is CalcOutcome.Discount -> getString(R.string.result_final_price)
    is CalcOutcome.Ratio -> getString(R.string.result_ratio)
    is CalcOutcome.Change -> getString(R.string.result_change)
    is CalcOutcome.XOfY -> getString(
        R.string.x_of_y_label,
        PercentLogic.formatNumber(o.base, decimals),
        PercentLogic.formatCompact(o.percent),
    )
    is CalcOutcome.Reverse -> getString(if (o.isVat) R.string.label_supply_price else R.string.label_original_from_discount)
    is CalcOutcome.Breakeven -> getString(R.string.result_breakeven)
    else -> ""
}

internal fun MainActivity.headlineText(o: CalcOutcome): String = when (o) {
    is CalcOutcome.Discount -> PercentLogic.formatNumber(o.finalPrice, decimals)
    is CalcOutcome.Ratio -> PercentLogic.formatPercent(o.percent, decimals)
    is CalcOutcome.Change -> PercentLogic.formatSignedPercent(o.percent, decimals)
    is CalcOutcome.XOfY -> PercentLogic.formatNumber(o.value, decimals)
    is CalcOutcome.Reverse -> PercentLogic.formatNumber(o.original, decimals)
    is CalcOutcome.Breakeven -> "+" + PercentLogic.formatPercent(o.needed, decimals)
    else -> ""
}

internal fun MainActivity.resultRows(o: CalcOutcome): List<Pair<String, String>> = when (o) {
    is CalcOutcome.Discount -> listOf(
        getString(R.string.result_saved) to PercentLogic.formatNumber(o.saved, decimals)
    )
    is CalcOutcome.Ratio -> emptyList()
    is CalcOutcome.Change -> listOf(
        getString(R.string.result_difference) to PercentLogic.formatSignedNumber(o.diff, decimals)
    )
    is CalcOutcome.XOfY -> {
        val p = PercentLogic.formatCompact(o.percent)
        listOf(
            getString(R.string.break_plus_fmt, p) to PercentLogic.formatNumber(o.plus, decimals),
            getString(R.string.break_minus_fmt, p) to PercentLogic.formatNumber(o.minus, decimals),
        )
    }
    is CalcOutcome.Reverse -> listOf(
        (if (o.isVat) getString(R.string.row_vat_amount) else getString(R.string.row_discount_amount)) to
            PercentLogic.formatNumber(o.part, decimals)
    )
    is CalcOutcome.Breakeven -> listOf(
        getString(R.string.row_loss_rate) to PercentLogic.formatPercent(o.loss, decimals),
        getString(R.string.row_remaining) to PercentLogic.formatPercent(100.0 - o.loss, decimals),
    )
    else -> emptyList()
}

internal fun MainActivity.formulaText(o: CalcOutcome): String = when (o) {
    is CalcOutcome.Discount -> {
        val sb = StringBuilder()
        sb.append(PercentLogic.formatCompact(o.original))
        sb.append(" × (1 - ").append(PercentLogic.formatCompact(o.percent)).append("%)")
        if (o.extraPercent != null) {
            sb.append(" × (1 - ").append(PercentLogic.formatCompact(o.extraPercent)).append("%)")
        }
        sb.append(" = ").append(PercentLogic.formatNumber(o.finalPrice, decimals))
        sb.toString()
    }
    is CalcOutcome.Ratio ->
        PercentLogic.formatCompact(o.a) + " ÷ " + PercentLogic.formatCompact(o.b) + " × 100 = " +
            PercentLogic.formatPercent(o.percent, decimals)
    is CalcOutcome.Change ->
        "(" + PercentLogic.formatCompact(o.b) + " - " + PercentLogic.formatCompact(o.a) + ") ÷ |" +
            PercentLogic.formatCompact(o.a) + "| × 100 = " + PercentLogic.formatSignedPercent(o.percent, decimals)
    is CalcOutcome.XOfY ->
        PercentLogic.formatCompact(o.base) + " × " + PercentLogic.formatCompact(o.percent) + "% = " +
            PercentLogic.formatNumber(o.value, decimals)
    is CalcOutcome.Reverse -> {
        val factor = if (o.isVat) 1.0 + o.percent / 100.0 else 1.0 - o.percent / 100.0
        PercentLogic.formatCompact(o.finalPrice) + " ÷ " + PercentLogic.formatNumber(factor, 4) + " = " +
            PercentLogic.formatNumber(o.original, decimals)
    }
    is CalcOutcome.Breakeven ->
        PercentLogic.formatCompact(o.loss) + " ÷ (100 - " + PercentLogic.formatCompact(o.loss) + ") × 100 = " +
            PercentLogic.formatPercent(o.needed, decimals)
    else -> ""
}

/** 기록 카드의 계산식(언어와 무관한 짧은 수식). */
internal fun MainActivity.expressionText(o: CalcOutcome): String = when (o) {
    is CalcOutcome.Discount -> {
        val sb = StringBuilder()
        sb.append(PercentLogic.formatCompact(o.original))
        sb.append(" × (1 - ").append(PercentLogic.formatCompact(o.percent)).append("%)")
        if (o.extraPercent != null) {
            sb.append(" × (1 - ").append(PercentLogic.formatCompact(o.extraPercent)).append("%)")
        }
        sb.toString()
    }
    is CalcOutcome.Ratio ->
        PercentLogic.formatCompact(o.a) + " ÷ " + PercentLogic.formatCompact(o.b) + " × 100"
    is CalcOutcome.Change -> PercentLogic.formatCompact(o.a) + " → " + PercentLogic.formatCompact(o.b)
    is CalcOutcome.XOfY -> PercentLogic.formatCompact(o.base) + " × " + PercentLogic.formatCompact(o.percent) + "%"
    is CalcOutcome.Reverse -> {
        val sign = if (o.isVat) "+" else "-"
        PercentLogic.formatCompact(o.finalPrice) + " ÷ (1 " + sign + " " + PercentLogic.formatCompact(o.percent) + "%)"
    }
    is CalcOutcome.Breakeven -> "-" + PercentLogic.formatCompact(o.loss) + "%"
    else -> ""
}

/** 기록 카드 결과 아래 짧은 보조 설명. */
internal fun MainActivity.noteText(o: CalcOutcome): String = when (o) {
    is CalcOutcome.Discount -> getString(R.string.result_saved) + " " + PercentLogic.formatNumber(o.saved, decimals)
    is CalcOutcome.Ratio -> getString(R.string.result_ratio) + " " + PercentLogic.formatPercent(o.percent, decimals)
    is CalcOutcome.Change -> getString(R.string.result_difference) + " " + PercentLogic.formatSignedNumber(o.diff, decimals)
    is CalcOutcome.XOfY -> getString(R.string.break_plus_fmt, PercentLogic.formatCompact(o.percent)) + " " +
        PercentLogic.formatNumber(o.plus, decimals)
    is CalcOutcome.Reverse -> if (o.isVat) {
        getString(R.string.row_vat_amount) + " " + PercentLogic.formatNumber(o.part, decimals)
    } else {
        getString(R.string.row_discount_amount) + " " + PercentLogic.formatNumber(o.part, decimals)
    }
    is CalcOutcome.Breakeven -> getString(R.string.row_loss_rate) + " " + PercentLogic.formatPercent(o.loss, decimals)
    else -> ""
}

/** 원탭 복사할 결과 전문. */
internal fun MainActivity.copyTextOf(o: CalcOutcome): String {
    val sb = StringBuilder()
    sb.append(headlineLabel(o)).append(": ").append(headlineText(o))
    for ((label, value) in resultRows(o)) {
        sb.append("\n").append(label).append(": ").append(value)
    }
    return sb.toString()
}
