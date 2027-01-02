package com.jootaanim.percentcalc

import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

/** ‘더보기’ 화면 — 앱 공유, 언어, 화면 테마, 문의하기 · 앱 정보, 개인정보처리방침. */
internal fun MainActivity.buildMoreScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "more_screen"
        setPadding(dp(16f), dp(8f), dp(16f), dp(24f))
    }
    col.addView(buildHeader(getString(R.string.tab_more), "more_title"), matchWrap())
    // 가이드 14번 — `앱 공유하기` · `개발자의 다른 앱 보기` 카드를 더보기(설정) 탭 제일 위(헤더 바로 아래 첫 카드)에 둔다.
    // 가이드 16번 — 제목만 봐도 아는 항목(상단 부제·공유·문의/개인정보 행)에는 회색 설명 문구를 넣지 않는다.
    col.addView(buildShareCard(), matchWrap().apply { topMargin = dp(12f) })
    col.addView(languageCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(themeCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(aboutCard(), matchWrap().apply { topMargin = dp(10f) })
    return col
}

// ───────────────────────── 앱 공유 · 개발자의 다른 앱 보기 (가이드 14번) ─────────────────────────

private fun MainActivity.buildShareCard(): View {
    val card = sectionCard(getString(R.string.share_section_title), "more_share_card")
    card.addView(
        linkRow(getString(R.string.settings_share_title), null, "btn_share_app") { shareApp() },
        matchWrap(),
    )
    card.addView(cardDivider())
    card.addView(
        linkRow(getString(R.string.settings_more_apps_title), null, "btn_more_apps") { openDeveloperApps() },
        matchWrap(),
    )
    return card
}

private fun MainActivity.sectionCard(title: String, tag: String): LinearLayout {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(20f)
        setPadding(dp(16f), dp(16f), dp(16f), dp(16f))
        this.tag = tag
    }
    card.addView(
        styledText(title, 15.5f, col(R.color.text_primary), bold = true).apply {
            setPadding(0, 0, 0, dp(2f))
        }
    )
    return card
}

private fun MainActivity.hintText(text: String, tag: String? = null): TextView =
    styledText(text, 11.5f, col(R.color.text_muted)).apply {
        setLineSpacing(0f, 1.25f)
        if (tag != null) this.tag = tag
    }

private fun MainActivity.cardDivider(): View = View(this).apply {
    setBackgroundColor(col(R.color.divider))
    layoutParams = LinearLayout.LayoutParams(MATCH, dp(1f)).apply {
        topMargin = dp(10f)
        bottomMargin = dp(10f)
    }
}

private fun MainActivity.linkRow(
    title: String,
    sub: String?,
    tag: String,
    onClick: () -> Unit,
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        isClickable = true
        isFocusable = true
        this.tag = tag
        background = rippleBg(col(R.color.card), 12f)
        setOnClickListener { onClick() }
    }
    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }
    texts.addView(styledText(title, 14.5f, col(R.color.text_primary), bold = true))
    // 가이드 16번 — 부제가 없는 단순 링크 행은 제목 한 줄만 둔다.
    if (!sub.isNullOrBlank()) {
        texts.addView(
            styledText(sub, 11.5f, col(R.color.text_muted)).apply {
                setPadding(0, dp(3f), 0, 0)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }
        )
    }
    row.addView(texts, LinearLayout.LayoutParams(0, WRAP, 1f))
    row.addView(
        styledText("›", 18f, col(R.color.text_muted), bold = true),
        LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(8f) },
    )
    return row
}

private fun MainActivity.languageCard(): View {
    val card = sectionCard(getString(R.string.section_language), "more_language_card")
    val body = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(8f), 0, 0)
    }
    body.addView(
        styledText(getString(R.string.language_label), 14.5f, col(R.color.text_primary), bold = true),
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    body.addView(
        styledText(languageDisplayName(), 13.5f, col(R.color.accent), bold = true).apply {
            tag = "language_value"
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        },
        LinearLayout.LayoutParams(WRAP, WRAP).apply { rightMargin = dp(8f) },
    )
    val change = pillButton(
        text = getString(R.string.btn_change),
        textColor = col(R.color.accent),
        bg = col(R.color.accent_soft),
        tag = "btn_language",
        heightDp = 30f,
        radiusDp = 9f,
        sizeSp = 12f,
        hPadDp = 10f,
    )
    change.setOnClickListener { showLanguageDialog() }
    body.addView(change)
    card.addView(body, matchWrap())
    return card
}

/** 현재 언어 설정의 표시 이름. */
internal fun MainActivity.languageDisplayName(): String = when (currentLanguageTag()) {
    "" -> getString(R.string.language_system)
    "ko" -> "한국어"
    "en" -> "English"
    "ja" -> "日本語"
    "zh-TW" -> "繁體中文"
    "es" -> "Español"
    "pt-BR" -> "Português (Brasil)"
    "de" -> "Deutsch"
    "fr" -> "Français"
    "id" -> "Bahasa Indonesia"
    "vi" -> "Tiếng Việt"
    else -> getString(R.string.language_system)
}

private fun MainActivity.themeCard(): View {
    val card = sectionCard(getString(R.string.section_theme), "more_theme_card")
    val flow = FlowLayout(this, 6f, 8f).apply {
        tag = "theme_options"
        setPadding(0, dp(10f), 0, 0)
    }
    val current = store.themeMode
    val options = listOf(
        Triple(CalcStore.THEME_SYSTEM, R.string.theme_system, "theme_system"),
        Triple(CalcStore.THEME_LIGHT, R.string.theme_light, "theme_light"),
        Triple(CalcStore.THEME_DARK, R.string.theme_dark, "theme_dark"),
    )
    for (opt in options) {
        val selected = opt.first == current
        val chip = pillButton(
            text = getString(opt.second),
            textColor = col(if (selected) R.color.white else R.color.text_secondary),
            bg = col(if (selected) R.color.accent else R.color.fill),
            tag = opt.third,
            heightDp = 38f,
            radiusDp = 12f,
            sizeSp = 13.5f,
            hPadDp = 16f,
        )
        chip.setOnClickListener { applyThemeChoice(opt.first) }
        flow.addView(chip, ViewGroup.LayoutParams(WRAP, WRAP))
    }
    card.addView(flow, matchWrap())
    return card
}

private fun MainActivity.aboutCard(): View {
    val card = sectionCard(getString(R.string.section_about), "more_about_card")
    card.addView(
        linkRow(getString(R.string.row_info), getString(R.string.row_info_sub), "btn_info_row") { openInfo() },
        matchWrap().apply { topMargin = dp(8f) },
    )
    card.addView(cardDivider())
    card.addView(
        linkRow(getString(R.string.row_contact), null, "btn_contact_row") { openContactPage() },
        matchWrap(),
    )
    card.addView(cardDivider())
    card.addView(
        linkRow(getString(R.string.row_privacy), null, "btn_privacy_row") { openPrivacyPolicy() },
        matchWrap(),
    )
    card.addView(cardDivider())
    val versionRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    versionRow.addView(
        styledText(getString(R.string.info_app_version), 14.5f, col(R.color.text_primary), bold = true),
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    versionRow.addView(
        styledText(getString(R.string.app_version_label), 14f, col(R.color.text_secondary), bold = true).apply {
            tag = "app_version"
        },
    )
    card.addView(versionRow, matchWrap())
    card.addView(cardDivider())
    card.addView(hintText(getString(R.string.info_local_notice), "local_only_notice"))
    card.addView(
        hintText(getString(R.string.info_ad_notice), "admob_notice").apply {
            setPadding(0, dp(8f), 0, 0)
        },
    )
    return card
}

/** ‘문의하기 · 앱 정보’ 화면 — 운영자 psdus, 이메일 열기/복사, 문의 페이지·개인정보처리방침 링크. */
internal fun MainActivity.buildInfoScreen(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        tag = "info_screen"
        setPadding(dp(16f), dp(8f), dp(16f), dp(24f))
    }
    col.addView(buildHeader(getString(R.string.section_about), "info_title", showBack = true), matchWrap())

    // 문의하기 카드
    val contact = sectionCard(getString(R.string.info_section_contact), "info_contact_card")
    contact.addView(kvRow(getString(R.string.info_operator), getString(R.string.info_operator_value), "info_operator"), matchWrap().apply { topMargin = dp(8f) })
    contact.addView(cardDivider())
    contact.addView(kvRow(getString(R.string.info_email), getString(R.string.info_email_value), "info_email"), matchWrap())

    val btnRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(14f), 0, 0)
    }
    val mail = pillButton(
        text = getString(R.string.btn_send_email),
        textColor = col(R.color.white),
        bg = col(R.color.accent),
        tag = "btn_email_open",
        heightDp = 44f,
        radiusDp = 13f,
        sizeSp = 14f,
    )
    mail.setOnClickListener { openEmail() }
    val copy = pillButton(
        text = getString(R.string.btn_copy_email),
        textColor = col(R.color.text_primary),
        bg = col(R.color.fill),
        tag = "btn_email_copy",
        heightDp = 44f,
        radiusDp = 13f,
        sizeSp = 14f,
    )
    copy.setOnClickListener { copyEmail() }
    btnRow.addView(mail, LinearLayout.LayoutParams(0, dp(44f), 1f).apply { rightMargin = dp(8f) })
    btnRow.addView(copy, LinearLayout.LayoutParams(0, dp(44f), 1f))
    contact.addView(btnRow, matchWrap())

    contact.addView(cardDivider())
    contact.addView(
        linkRow(getString(R.string.row_contact), null, "btn_contact_open") { openContactPage() },
        matchWrap(),
    )
    col.addView(contact, matchWrap().apply { topMargin = dp(12f) })

    // 앱 정보 카드
    val about = sectionCard(getString(R.string.info_section_app), "info_app_card")
    about.addView(kvRow(getString(R.string.info_app_version), getString(R.string.app_version_label), "app_version"), matchWrap().apply { topMargin = dp(8f) })
    about.addView(cardDivider())
    about.addView(
        linkRow(getString(R.string.row_privacy), null, "btn_privacy_open") { openPrivacyPolicy() },
        matchWrap(),
    )
    about.addView(cardDivider())
    about.addView(hintText(getString(R.string.info_local_notice), "local_only_notice"))
    about.addView(
        hintText(getString(R.string.info_ad_notice), "admob_notice").apply {
            setPadding(0, dp(8f), 0, 0)
        },
    )
    col.addView(about, matchWrap().apply { topMargin = dp(10f) })
    return col
}

private fun MainActivity.kvRow(label: String, value: String, valueTag: String): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    row.addView(
        styledText(label, 14f, col(R.color.text_secondary), medium = true),
        LinearLayout.LayoutParams(WRAP, WRAP).apply { rightMargin = dp(12f) },
    )
    row.addView(
        styledText(value, 14.5f, col(R.color.text_primary), bold = true).apply {
            tag = valueTag
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        },
        LinearLayout.LayoutParams(0, WRAP, 1f),
    )
    return row
}
