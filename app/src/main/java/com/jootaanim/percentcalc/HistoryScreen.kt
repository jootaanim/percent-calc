package com.jootaanim.percentcalc

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** ‘기록’ 화면 — 저장한 계산(최대 100건) 목록·다시 불러오기·개별/전체 삭제. */
internal fun MainActivity.buildHistoryScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "history_screen"
        setPadding(dp(16f), dp(8f), dp(16f), dp(24f))
    }
    col.addView(buildHeader(getString(R.string.tab_history), "history_title"), matchWrap())
    col.addView(
        styledText(getString(R.string.history_subtitle), 12.5f, col(R.color.text_secondary)).apply {
            tag = "history_subtitle"
            setPadding(dp(2f), dp(6f), 0, 0)
        },
        matchWrap(),
    )

    if (history.isEmpty()) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBackground(22f)
            setPadding(dp(20f), dp(30f), dp(20f), dp(30f))
            gravity = Gravity.CENTER_HORIZONTAL
            tag = "history_empty"
        }
        val badge = TextView(this).apply {
            text = "%"
            gravity = Gravity.CENTER
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 22f)
            setTextColor(col(R.color.accent))
            typeface = boldTypeface()
            includeFontPadding = false
            background = circleDrawable(col(R.color.accent_soft))
        }
        card.addView(badge, LinearLayout.LayoutParams(dp(52f), dp(52f)))
        card.addView(
            styledText(getString(R.string.history_empty_title), 16f, col(R.color.text_primary), bold = true).apply {
                tag = "history_empty_title"
                gravity = Gravity.CENTER
                setPadding(0, dp(14f), 0, 0)
            },
            matchWrap(),
        )
        card.addView(
            styledText(getString(R.string.history_empty_sub), 12.5f, col(R.color.text_muted)).apply {
                tag = "history_empty_sub"
                gravity = Gravity.CENTER
                setLineSpacing(0f, 1.3f)
                setPadding(0, dp(6f), 0, 0)
            },
            matchWrap(),
        )
        col.addView(card, matchWrap().apply { topMargin = dp(14f) })
        return col
    }

    val topRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    topRow.addView(
        styledText(getString(R.string.history_count_fmt, history.size), 13f, col(R.color.text_muted)).apply {
            tag = "history_count"
        },
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    val clear = pillButton(
        text = getString(R.string.btn_clear_all),
        textColor = col(R.color.up),
        bg = col(R.color.up_soft),
        tag = "btn_clear_history",
        heightDp = 32f,
        radiusDp = 10f,
        sizeSp = 12.5f,
    )
    clear.setOnClickListener { confirmClearHistory() }
    topRow.addView(clear)
    col.addView(topRow, matchWrap().apply { topMargin = dp(14f) })

    for ((i, item) in history.withIndex()) {
        col.addView(historyCard(i, item), matchWrap().apply { topMargin = dp(10f) })
    }
    return col
}

private fun MainActivity.historyCard(index: Int, item: HistoryItem): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rippleBg(col(R.color.card), 20f, strokeWidthDp = 1f, strokeColor = col(R.color.card_stroke))
        setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
        tag = "history_item_$index"
        isClickable = true
        isFocusable = true
        setOnClickListener { loadHistoryItem(item) }
    }

    val top = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val pill = pillButton(
        text = item.title,
        textColor = col(R.color.accent),
        bg = col(R.color.accent_soft),
        tag = "history_mode_$index",
        heightDp = 24f,
        radiusDp = 8f,
        sizeSp = 11.5f,
        hPadDp = 8f,
    )
    pill.isClickable = false
    pill.isFocusable = false
    top.addView(pill)
    top.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
    top.addView(
        styledText(formatHistoryTime(item.createdAt), 11.5f, col(R.color.text_muted)).apply {
            tag = "history_time_$index"
        },
        LinearLayout.LayoutParams(WRAP, WRAP).apply { rightMargin = dp(8f) },
    )
    val del = TextView(this).apply {
        text = "×"
        gravity = Gravity.CENTER
        setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18f)
        setTextColor(col(R.color.text_muted))
        typeface = boldTypeface()
        includeFontPadding = false
        contentDescription = getString(R.string.history_delete_desc)
        tag = "history_delete_$index"
        isClickable = true
        isFocusable = true
        background = rippleBg(col(R.color.fill), 14f)
        setOnClickListener { deleteHistoryAt(index) }
    }
    top.addView(del, LinearLayout.LayoutParams(dp(28f), dp(28f)))
    card.addView(top, matchWrap())

    card.addView(
        styledText(item.expression, 14f, col(R.color.text_secondary)).apply {
            tag = "history_expr_$index"
            setPadding(0, dp(10f), 0, 0)
        },
        matchWrap(),
    )

    val resRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.BOTTOM
        setPadding(0, dp(4f), 0, 0)
    }
    resRow.addView(
        styledText(item.result, 22f, col(R.color.text_primary), bold = true).apply {
            tag = "history_result_$index"
        },
        LinearLayout.LayoutParams(WRAP, WRAP),
    )
    if (item.note.isNotBlank()) {
        resRow.addView(
            styledText(item.note, 12.5f, col(R.color.text_muted)).apply {
                tag = "history_note_$index"
                setPadding(dp(8f), 0, 0, dp(3f))
            },
            LinearLayout.LayoutParams(WRAP, WRAP),
        )
    }
    card.addView(resRow, matchWrap())
    return card
}

internal fun formatHistoryTime(millis: Long): String =
    SimpleDateFormat("MM.dd HH:mm", Locale.US).format(Date(millis))
