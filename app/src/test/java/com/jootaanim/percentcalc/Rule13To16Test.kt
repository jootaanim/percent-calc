package com.jootaanim.percentcalc

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Rect
import android.net.Uri
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.ads.RequestConfiguration
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.File
import java.util.Locale

/**
 * v1.0.2 (가이드 13 · 14 · 15 · 16번) 검증.
 * - 14번: 더보기(설정) 탭 제일 위 첫 카드에 `앱 공유하기` · `개발자의 다른 앱 보기`
 *   - `앱 공유하기`: ACTION_SEND(text/plain) 시스템 공유 시트 — 앱 이름·소개·Play 스토어 링크
 *   - `개발자의 다른 앱 보기`: ACTION_VIEW — https://jootaanim.github.io/
 *   - 두 버튼 모두 ActivityNotFoundException 안전 처리
 * - 13번: MobileAds.initialize 직전 전역 RequestConfiguration(G 등급 상한)
 * - 15번: 모든 탭 헤더에는 제목만 두고 ⓘ(i)·문의 버튼이 없다
 * - 16번: 더보기 탭의 불필요한 회색 부제를 표시하지 않고 핵심 설명만 남긴다
 * - 10개 언어 문자열 + 금지 브랜드명 0건 + 인앱 결제/광고 제거 흔적 0건
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
class Rule13To16Test {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val banned = listOf("\ud1a0\uc2a4", "to" + "ss", "\ud53c\ud06c", "pic" + "kle")
    private val rule14Keys = listOf(
        "share_section_title", "settings_share_title", "settings_more_apps_title",
        "share_chooser_title", "share_app_desc", "share_app_message", "toast_share_failed",
    )
    private val storeUrl = "https://play.google.com/store/apps/details?id=com.jootaanim.percentcalc"
    private val developerUrl = "https://jootaanim.github.io/"

    // 화면에서 제거한 부제(리소스 키는 10개 언어 키 일치를 위해 유지)
    private val removedFromUi = listOf(
        R.string.more_subtitle,
        R.string.row_contact_sub,
        R.string.row_privacy_sub,
        R.string.info_subtitle,
    )
    // 화면에 남긴 설명 문구
    private val keptInUi = listOf(
        R.string.row_info_sub,
        R.string.info_local_notice,
        R.string.info_ad_notice,
    )

    @Before
    fun setUp() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    // ───────────── 도우미 ─────────────

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun launch(): MainActivity {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    private fun launchWith(tag: String): MainActivity {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE)
        if (tag.isEmpty()) prefs.edit().remove(CalcStore.KEY_LANGUAGE).commit()
        else prefs.edit().putString(CalcStore.KEY_LANGUAGE, tag).commit()
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    private fun findTag(root: View, tag: String): View? {
        if (root.tag == tag) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findTag(root.getChildAt(i), tag)?.let { return it }
            }
        }
        return null
    }

    private fun requireTag(act: MainActivity, tag: String): View =
        findTag(act.window.decorView, tag) ?: error("뷰를 찾을 수 없음: $tag")

    private fun clickTag(act: MainActivity, tag: String) {
        val v = requireTag(act, tag)
        assertTrue("clickable: $tag", v.isClickable)
        v.performClick()
        idle()
    }

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    private fun allTexts(act: MainActivity): List<String> {
        val out = ArrayList<String>()
        collectTexts(act.window.decorView, out)
        return out
    }

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun containsBanned(text: String): Boolean =
        banned.any { if (it[0].code < 128) text.contains(it, ignoreCase = true) else text.contains(it) }

    private fun projectRoot(): File {
        val cwd = File("").absoluteFile
        return if (File(cwd, "app/src/main").isDirectory) cwd else cwd.parentFile
    }

    private fun boundsIn(root: View, child: View): Rect {
        var x = 0
        var y = 0
        var p: View? = child
        while (p != null && p !== root) {
            x += p.left
            y += p.top
            p = p.parent as? View
        }
        return Rect(x, y, x + child.width, y + child.height)
    }

    private fun layoutAt(act: MainActivity, w: Int = 1080, h: Int = 1920) {
        idle()
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, w, h)
        idle()
    }

    // ───────────── 14번: 더보기 탭 제일 위 공유 카드 ─────────────

    @Test
    fun moreTab_shareCardIsTheVeryFirstCard() {
        val act = launch()
        clickTag(act, "tab_more")

        val screen = requireTag(act, "more_screen") as LinearLayout
        val tags = (0 until screen.childCount).map { (screen.getChildAt(it).tag as? String) ?: "" }
        val shareIndex = tags.indexOf("more_share_card")
        assertTrue("더보기 화면에 공유 카드가 있어야 한다: $tags", shareIndex >= 0)
        // 공유 카드 앞에는 제목(header_row)만 있고 다른 카드는 없다.
        for (i in 0 until shareIndex) {
            assertFalse("공유 카드 앞에 카드가 있으면 안 된다: ${tags[i]}", tags[i].endsWith("_card"))
        }
        for (later in listOf("more_language_card", "more_theme_card", "more_about_card")) {
            val idx = tags.indexOf(later)
            assertTrue("$later 카드가 공유 카드 뒤에 있어야 한다: $tags", idx > shareIndex)
        }

        // 한국어 버튼 라벨
        val texts = allTexts(act)
        assertTrue("앱 공유하기 라벨", texts.contains("앱 공유하기"))
        assertTrue("개발자의 다른 앱 보기 라벨", texts.contains("개발자의 다른 앱 보기"))
        assertNotNull(requireTag(act, "btn_share_app"))
        assertNotNull(requireTag(act, "btn_more_apps"))

        // 실제 레이아웃 좌표: 공유 카드가 헤더 바로 아래 첫 화면 맨 위에 보인다.
        layoutAt(act)
        val root = requireTag(act, "root_column")
        val headerRect = boundsIn(root, requireTag(act, "header_row"))
        val shareRect = boundsIn(root, requireTag(act, "more_share_card"))
        val languageRect = boundsIn(root, requireTag(act, "more_language_card"))
        val hostRect = boundsIn(root, requireTag(act, "page_host"))
        assertTrue(
            "공유 카드가 헤더 아래에 있다: header=${headerRect.bottom}, share=${shareRect.top}",
            shareRect.top >= headerRect.bottom - act.dp(2f),
        )
        assertTrue(
            "공유 카드가 언어 카드보다 위: share=${shareRect.top}, language=${languageRect.top}",
            shareRect.top < languageRect.top,
        )
        assertTrue(
            "공유 카드가 페이지 맨 위에서 시작: share=${shareRect.top}, host=${hostRect.top}",
            shareRect.top - hostRect.top < act.dp(120f),
        )
        assertTrue("공유 카드가 첫 화면 안에 보인다", shareRect.bottom <= hostRect.bottom)

        // 두 버튼 모두 카드 안에 위→아래 순서로 있고 클릭 가능한 한 줄 행이다
        val shareCard = requireTag(act, "more_share_card")
        val shareRow = requireTag(act, "btn_share_app")
        val moreRow = requireTag(act, "btn_more_apps")
        val shareRowRect = boundsIn(shareCard, shareRow)
        val moreRowRect = boundsIn(shareCard, moreRow)
        assertTrue("앱 공유하기가 위", shareRowRect.top < moreRowRect.top)
        assertTrue("앱 공유하기 높이", shareRowRect.height() > 0)
        assertTrue("다른 앱 보기 높이", moreRowRect.height() > 0)
        assertTrue("앱 공유하기 클릭 가능", shareRow.isClickable)
        assertTrue("다른 앱 보기 클릭 가능", moreRow.isClickable)
        assertEquals("두 행 높이 동일", shareRowRect.height(), moreRowRect.height())
    }

    // ───────────── 앱 공유하기 (ACTION_SEND) ─────────────

    @Test
    fun shareButton_emitsChooserWithActionSendTextAndExactStoreUrl() {
        val act = launch()
        clickTag(act, "tab_more")
        clickTag(act, "btn_share_app")

        val chooser = shadowOf(act).nextStartedActivity
        assertNotNull("공유 시트 인텐트가 시작되어야 한다", chooser)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertEquals("앱 공유하기", chooser.getStringExtra(Intent.EXTRA_TITLE))

        val inner = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull("ACTION_SEND 인텐트가 들어 있어야 한다", inner)
        assertEquals(Intent.ACTION_SEND, inner!!.action)
        assertEquals("text/plain", inner.type)
        assertEquals("초간단 퍼센트 계산기", inner.getStringExtra(Intent.EXTRA_SUBJECT))
        val text = inner.getStringExtra(Intent.EXTRA_TEXT)!!
        assertTrue("앱 이름 포함: $text", text.contains("초간단 퍼센트 계산기"))
        assertTrue("간단 소개 포함: $text", text.contains(act.getString(R.string.share_app_desc)))
        assertTrue("Play 스토어 링크 포함: $text", text.contains(storeUrl))
        assertTrue("링크는 메시지 끝: $text", text.endsWith(storeUrl))
        assertTrue("줄바꿈으로 소개와 링크 분리: $text", text.contains("\n"))
        assertEquals(storeUrl, act.getString(R.string.play_store_url))
        assertNull("공유는 ACTION_VIEW를 쓰지 않는다", shadowOf(act).nextStartedActivity)
    }

    // ───────────── 개발자의 다른 앱 보기 (ACTION_VIEW) ─────────────

    @Test
    fun moreAppsButton_emitsActionViewToDeveloperPage() {
        val act = launch()
        clickTag(act, "tab_more")
        clickTag(act, "btn_more_apps")

        val started = shadowOf(act).nextStartedActivity
        assertNotNull("브라우저 인텐트가 시작되어야 한다", started)
        assertEquals(Intent.ACTION_VIEW, started.action)
        assertEquals(Uri.parse(developerUrl), started.data)
        assertEquals(developerUrl, started.dataString)
        assertEquals(developerUrl, act.getString(R.string.developer_apps_url))
        assertNull(shadowOf(act).nextStartedActivity)
    }

    // ───────────── ActivityNotFoundException 안전 처리 ─────────────

    @Test
    fun shareAndMoreApps_whenNoActivityExists_showsToastWithoutCrash() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).checkActivities(true)
        try {
            val act = launch()
            clickTag(act, "tab_more")

            clickTag(act, "btn_share_app")
            assertEquals("공유할 앱을 찾을 수 없어요", ShadowToast.getTextOfLatestToast())

            clickTag(act, "btn_more_apps")
            assertEquals("브라우저를 열 수 없어요", ShadowToast.getTextOfLatestToast())
        } finally {
            shadowOf(app).checkActivities(false)
        }
    }

    // ───────────── 10개 언어 문자열 ─────────────

    @Test
    fun shareStrings_existInAllTenLocales_andFormatMessageWithExactUrl() {
        val en = localized("en")
        for (tag in locales) {
            val c = localized(tag)
            for (key in rule14Keys) {
                val id = c.resources.getIdentifier(key, "string", c.packageName)
                assertTrue("string id $key ($tag)", id != 0)
                assertTrue("non-blank $key ($tag)", c.getString(id).isNotBlank())
            }
            val appName = c.getString(R.string.app_name)
            val desc = c.getString(R.string.share_app_desc)
            val msg = c.getString(R.string.share_app_message, appName, desc, c.getString(R.string.play_store_url))
            assertTrue("$tag: 앱 이름", msg.contains(appName))
            assertTrue("$tag: 소개", msg.contains(desc))
            assertTrue("$tag: 스토어 링크", msg.endsWith(storeUrl))
            assertTrue("$tag: 줄바꿈", msg.contains("\n"))
            assertEquals("$tag: play_store_url", storeUrl, c.getString(R.string.play_store_url))
            assertEquals("$tag: developer_apps_url", developerUrl, c.getString(R.string.developer_apps_url))
            if (tag != "en") {
                for (id in listOf(
                    R.string.settings_share_title, R.string.settings_more_apps_title,
                    R.string.share_app_desc, R.string.toast_share_failed,
                )) {
                    assertTrue(
                        "translated $tag ${c.resources.getResourceEntryName(id)}",
                        c.getString(id) != en.getString(id),
                    )
                }
            }
        }
        val ko = localized("ko")
        assertEquals("앱 공유하기", ko.getString(R.string.settings_share_title))
        assertEquals("개발자의 다른 앱 보기", ko.getString(R.string.settings_more_apps_title))
        assertEquals("앱 공유하기", ko.getString(R.string.share_chooser_title))
    }

    // ───────────── 13번: 18세 이상 성인 광고 제외 (G 등급 상한) ─────────────

    @Test
    fun adRequestConfiguration_capsAdsAtGContentRating_andIsSetBeforeInitialize() {
        val act = launch()
        val config = act.adRequestConfiguration()
        assertEquals(RequestConfiguration.MAX_AD_CONTENT_RATING_G, config.maxAdContentRating)
        assertEquals("G", config.maxAdContentRating)

        // MainActivity 소스에서 setRequestConfiguration 이 MobileAds.initialize 보다 먼저 호출된다.
        val src = File(projectRoot(), "app/src/main/java/com/jootaanim/percentcalc/MainActivity.kt")
            .readText(Charsets.UTF_8)
        val setIdx = src.indexOf("MobileAds.setRequestConfiguration(")
        val initIdx = src.indexOf("MobileAds.initialize(")
        assertTrue("RequestConfiguration 호출이 있다", setIdx >= 0)
        assertTrue("MobileAds.initialize 호출이 있다", initIdx >= 0)
        assertTrue("setRequestConfiguration 이 initialize 직전에 호출된다", setIdx < initIdx)
        val between = src.substring(setIdx, initIdx)
        assertTrue("setRequestConfiguration → initialize 순서", between.contains("adRequestConfiguration()"))
        assertEquals(RequestConfiguration.MAX_AD_CONTENT_RATING_G, config.maxAdContentRating)
    }

    // ───────────── 15번: 헤더 ⓘ·문의 버튼 없음 ─────────────

    @Test
    fun everyTabHeader_hasTitleOnly_andNoInfoOrContactButton() {
        val act = launch()

        // 계산 탭
        assertHeaderTitleOnly(act, "calc_title", "초간단 퍼센트 계산기")

        // 기록 탭
        clickTag(act, "tab_history")
        assertHeaderTitleOnly(act, "history_title", "기록")

        // 더보기 탭
        clickTag(act, "tab_more")
        assertHeaderTitleOnly(act, "more_title", "더보기")

        // 어느 메인 화면에도 헤더 ⓘ 버튼·문의 버튼이 없다
        assertNull(findTag(act.window.decorView, "btn_info"))
        assertNull(findTag(act.window.decorView, "btn_contact"))
        val texts = allTexts(act)
        assertFalse(texts.contains("ⓘ"))
        assertFalse(texts.contains("i"))
        // 하위 화면(문의하기 · 앱 정보)은 더보기 행에서만 열고 뒤로 버튼으로 돌아온다
        clickTag(act, "btn_info_row")
        assertNotNull(findTag(act.window.decorView, "info_screen"))
        clickTag(act, "btn_info_back")
        assertNotNull(findTag(act.window.decorView, "more_screen"))
    }

    private fun assertHeaderTitleOnly(act: MainActivity, titleTag: String, expectedTitle: String) {
        val header = requireTag(act, "header_row") as ViewGroup
        assertEquals("헤더 자식은 제목 하나여야 한다(버튼 없음)", 1, header.childCount)
        val child = header.getChildAt(0)
        assertEquals("제목 태그", titleTag, child.tag)
        assertEquals("제목 텍스트", expectedTitle, (child as TextView).text.toString())
        assertFalse("헤더 자식은 클릭 버튼이 아니다", child.isClickable)
        val texts = ArrayList<String>()
        collectTexts(header, texts)
        assertEquals(listOf(expectedTitle), texts)
        assertTrue("헤더에 ⓘ 없음", texts.none { it.contains("ⓘ") || it == "i" })
        assertTrue("헤더에 문의 없음", texts.none { it.contains("문의") })
    }

    // ───────────── 16번: 더보기 탭 부제 정리 ─────────────

    @Test
    fun moreTab_hidesRedundantSubtitles_andKeepsEssentialDescriptions() {
        val act = launchWith("ko")
        clickTag(act, "tab_more")
        val texts = allTexts(act)

        // 화면에서 뺀 부제 4개 — 리소스에는 남아 있지만 화면에는 보이지 않는다.
        for (id in removedFromUi) {
            val name = act.resources.getResourceEntryName(id)
            val s = act.getString(id)
            assertTrue("리소스 유지: $name", s.isNotBlank())
            assertFalse("더보기 탭에 제거된 부제가 보이면 안 된다($name): $s", texts.contains(s))
        }

        // 남긴 설명 — 운영자 이메일 · 앱 버전 아래 안내 2문단
        for (id in keptInUi) {
            val s = act.getString(id)
            assertTrue("유지 설명(${act.resources.getResourceEntryName(id)}): $s", texts.contains(s))
        }
        assertTrue(texts.contains("운영자 psdus · psdus0331@gmail.com"))

        // 항목 제목·버전은 그대로 보인다.
        for (label in listOf(
            "공유 · 다른 앱", "앱 공유하기", "개발자의 다른 앱 보기",
            "언어", "화면 테마", "문의하기 · 앱 정보", "문의 페이지", "개인정보처리방침",
            "앱 버전", "v1.0.2",
        )) {
            assertTrue("텍스트 $label", texts.contains(label))
        }
        // 인앱 결제(광고 제거) 카드는 없다
        assertNull(findTag(act.window.decorView, "remove_ads_card"))
        assertTrue("광고 제거 문구 없음", texts.none { it.contains("광고 제거") })
    }

    @Test
    fun moreTab_spacingStaysCrisp_afterSubtitleRemoval() {
        val act = launchWith("ko")
        clickTag(act, "tab_more")
        layoutAt(act)
        val screen = requireTag(act, "more_screen")
        val header = requireTag(act, "header_row")
        val shareCard = requireTag(act, "more_share_card")
        val headerRect = boundsIn(screen, header)
        val shareRect = boundsIn(screen, shareCard)
        // 상단 부제가 빠진 자리만큼 공유 카드가 헤더 바로 아래에 자연스럽게 붙는다.
        val gap = shareRect.top - headerRect.bottom
        assertTrue("헤더 아래 공유 카드 간격: ${gap}px", gap in 0..act.dp(24f))
        // 부제 없는 공유 행 2개는 같은 높이의 한 줄 행이다.
        val shareRow = requireTag(act, "btn_share_app")
        val moreRow = requireTag(act, "btn_more_apps")
        assertEquals(shareRow.height, moreRow.height)
        assertTrue("부제 없는 행 높이: ${shareRow.height}px", shareRow.height <= act.dp(48f))
        // 문의 페이지·개인정보처리방침 행도 제목 한 줄 높이다.
        for (tag in listOf("btn_contact_row", "btn_privacy_row")) {
            val row = requireTag(act, tag)
            assertTrue("$tag 한 줄 행 높이: ${row.height}px", row.height <= act.dp(48f))
        }
        // 문의하기 행은 운영자 이메일 부제가 있어 두 줄 높이다.
        val infoRow = requireTag(act, "btn_info_row")
        assertTrue("문의하기 행은 이메일 부제 포함", infoRow.height > shareRow.height)
        // 공유 카드가 언어 카드보다 위에 있고 첫 화면 안에 들어온다
        val languageRect = boundsIn(screen, requireTag(act, "more_language_card"))
        assertTrue(shareRect.top < languageRect.top)
        assertTrue(shareRect.bottom <= boundsIn(screen, screen).bottom)
    }

    @Test
    fun allTenLanguages_hideRedundantSubtitles_andKeepEssentialOnes() {
        for (tag in locales) {
            val c = localized(tag)
            val act = launchWith(tag)
            try {
                clickTag(act, "tab_more")
                val texts = allTexts(act)
                assertTrue("$tag: 더보기 제목", texts.contains(c.getString(R.string.tab_more)))
                for (id in removedFromUi) {
                    val s = c.getString(id)
                    assertFalse("$tag: 제거 부제가 보이면 안 된다: $s", texts.contains(s))
                }
                for (id in keptInUi) {
                    val s = c.getString(id)
                    assertTrue("$tag: 유지 설명이 보여야 한다: $s", texts.contains(s))
                }
                for (id in listOf(
                    R.string.share_section_title, R.string.settings_share_title, R.string.settings_more_apps_title,
                    R.string.section_language, R.string.section_theme, R.string.section_about,
                    R.string.row_info, R.string.row_contact, R.string.row_privacy,
                    R.string.info_app_version,
                )) {
                    val s = c.getString(id)
                    assertTrue("$tag: 항목 제목 $s", texts.contains(s))
                }
                assertTrue("$tag: 버전", texts.contains("v1.0.2"))
            } finally {
                act.finish()
                idle()
            }
        }
    }

    // ───────────── 금지 브랜드명 0건 ─────────────

    @Test
    fun noBannedBranding_inAllLocaleStringsAndPublicFiles() {
        val ids = R.string::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .map { it.getInt(null) as Int }
        assertTrue(ids.size >= 120)
        val hits = ArrayList<String>()
        for (tag in locales) {
            val c = localized(tag)
            for (id in ids) {
                val value = runCatching { c.getString(id) }.getOrNull() ?: continue
                if (containsBanned(value)) hits.add("$tag: $value")
            }
        }
        val root = projectRoot()
        val xmlFiles = File(root, "app/src/main/res").walkTopDown().filter { it.isFile && it.extension == "xml" }.toList()
        val kotlinFiles = File(root, "app/src/main/java").walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        val publicFiles = listOf(
            File(root, "docs/index.html"), File(root, "docs/privacy-policy.html"),
            File(root, "docs/contact.html"), File(root, "README.md"),
        )
        for (f in xmlFiles + kotlinFiles + publicFiles) {
            if (f.isFile && containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        assertTrue("금지 브랜드명 흔적: $hits", hits.isEmpty())
    }

    // ───────────── 인앱 결제·광고 제거 흔적 0건 / 기존 기능 유지 ─────────────

    @Test
    fun noBillingOrRemoveAdsRemains_andAdMobIdsAndVersionIntact() {
        val root = projectRoot()
        val res = File(root, "app/src/main/res")

        // R.string 키에 remove_ads / billing 흔적 없음
        val names = R.string::class.java.declaredFields
            .filter { it.type == Int::class.javaPrimitiveType }
            .map { it.name }
        assertTrue("remove_ads 문자열 없음: ${names.filter { it.startsWith("remove_ads") }}", names.none { it.startsWith("remove_ads") })
        assertTrue("billing 문자열 없음", names.none { it.contains("billing", ignoreCase = true) })
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(0, ctx.resources.getIdentifier("remove_ads_title", "string", ctx.packageName))
        assertEquals(0, ctx.resources.getIdentifier("billing_enabled", "bool", ctx.packageName))

        // 결제 소스·리소스·빌드 파일 흔적 0건
        val files = File(res, "").walkTopDown().filter { it.isFile && it.extension == "xml" }.toList() +
            File(root, "app/src/main/java").walkTopDown().filter { it.isFile && it.extension == "kt" }.toList() +
            listOf(File(root, "app/build.gradle.kts"), File(root, "app/src/main/AndroidManifest.xml"))
        val markers = listOf(
            "remove_ads", "billing-ktx", "billingclient", "BILLING", "billing_enabled",
            "BillingManager", "AdFreeStore", "billing_prefs",
        )
        val hits = files.filter { f ->
            val t = f.readText(Charsets.UTF_8)
            markers.any { t.contains(it) }
        }.map { it.path }
        assertTrue("결제 흔적: $hits", hits.isEmpty())

        // 결제 파일 자체가 없다
        assertFalse(File(root, "app/src/main/java/com/jootaanim/percentcalc/BillingManager.kt").exists())
        assertFalse(File(root, "app/src/main/java/com/jootaanim/percentcalc/AdFreeStore.kt").exists())
        assertFalse(File(root, "app/src/main/res/values/bools.xml").exists())
        assertFalse(File(root, "app/src/test/java/com/jootaanim/percentcalc/BillingTest.kt").exists())

        // 버전 v1.0.2 (versionCode 3)
        assertEquals("1.0.2", BuildConfig.VERSION_NAME)
        assertEquals(3, BuildConfig.VERSION_CODE)
        assertEquals("v1.0.2", ctx.getString(R.string.app_version_label))

        // AdMob ID·패키지명 유지 (릴리스 광고 단위는 main 리소스에, debug 변형은 테스트 ID로 덮어쓴다)
        val mainStrings = File(root, "app/src/main/res/values/strings.xml").readText(Charsets.UTF_8)
        assertTrue(mainStrings.contains("ca-app-pub-4656291081553950/7344301104"))
        assertTrue(mainStrings.contains("name=\"admob_banner_unit_id\""))
        val runtimeBannerId = ctx.getString(R.string.admob_banner_unit_id)
        assertTrue(
            "banner id: $runtimeBannerId",
            runtimeBannerId == "ca-app-pub-4656291081553950/7344301104" ||
                runtimeBannerId == "ca-app-pub-3940256099942544/6300978111",
        )
        val gradle = File(root, "app/build.gradle.kts").readText(Charsets.UTF_8)
        assertTrue(gradle.contains("ca-app-pub-4656291081553950~1866732814"))
        assertTrue(gradle.contains("applicationId = \"com.jootaanim.percentcalc\""))
        val manifest = File(root, "app/src/main/AndroidManifest.xml").readText(Charsets.UTF_8)
        assertTrue(manifest.contains("com.google.android.gms.ads.APPLICATION_ID"))
        assertFalse(manifest.contains("BILLING"))
    }
}
