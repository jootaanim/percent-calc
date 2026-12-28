package com.jootaanim.percentcalc

import android.content.Context
import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.util.Locale

/**
 * 10개 언어 리소스 · 금지 브랜드 표기 0건 · locales_config · 문의/개인정보 링크 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BrandingAndLocaleTest {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val banned = listOf("\uD1A0\uC2A4", "to" + "ss", "\uD53C\uD06C", "pic" + "kle")

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun resDir(): File {
        val candidates = listOf(File("src/main/res"), File("app/src/main/res"))
        return candidates.firstOrNull { it.isDirectory } ?: error("res dir not found")
    }

    private fun projectDir(): File {
        val candidates = listOf(File("."), File(".."), File("../.."))
        return candidates.map { it.absoluteFile }.first { File(it, "app/src/main").isDirectory || File(it, "docs").isDirectory }
    }

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    private fun containsBanned(text: String): Boolean {
        val low = text.lowercase()
        return banned.any { low.contains(it) }
    }

    // ───────────── 금지 브랜드 표기 0건 ─────────────

    @Test
    fun noBannedBranding_inAnyLocaleStringResource() {
        val stringFields = R.string::class.java.declaredFields.map { it.getInt(null) as Int }
        assertTrue("문자열 리소스가 충분히 많다", stringFields.size >= 120)
        val hits = ArrayList<String>()
        for (tag in locales) {
            val c = localized(tag)
            for (id in stringFields) {
                val value = runCatching { c.getString(id) }.getOrNull() ?: continue
                if (containsBanned(value)) hits.add("$tag: $value")
            }
        }
        assertTrue("금지 브랜드 표기 흔적: $hits", hits.isEmpty())
    }

    @Test
    fun noBannedBranding_inResXmlDocsReadmeAndStoreTexts() {
        val hits = ArrayList<String>()
        val res = resDir()
        res.walkTopDown().filter { it.isFile && it.extension == "xml" }.forEach { f ->
            if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        val root = projectDir()
        val extras = listOf(
            File(root, "docs/index.html"),
            File(root, "docs/contact.html"),
            File(root, "docs/privacy-policy.html"),
            File(root, "README.md"),
            File(root, "tools/playstore_listings_10lang.py"),
            File("/workspace/downloads/percent-calc-store-v1.0.0/playstore_listings_10lang.json"),
            File("/workspace/downloads/percent-calc-store-v1.0.0/playstore_listings_10lang.md"),
            File("/workspace/downloads/percent-calc-store-v1.0.0/NOTES.md"),
        )
        for (f in extras) {
            if (f.isFile && containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        assertTrue("금지 브랜드 표기 흔적: $hits", hits.isEmpty())
    }

    // ───────────── 10개 언어 ─────────────

    @Test
    fun allTenLocales_appNameAndCoreStringsTranslated() {
        val expectedNames = mapOf(
            "en" to "Simple Percentage Calculator",
            "ko" to "초간단 퍼센트 계산기",
            "ja" to "シンプルパーセント計算機",
            "zh-TW" to "簡易百分比計算機",
            "es" to "Calculadora de Porcentajes",
            "pt-BR" to "Calculadora de Porcentagem",
            "de" to "Einfacher Prozentrechner",
            "fr" to "Calculateur de Pourcentage",
            "id" to "Kalkulator Persen Sederhana",
            "vi" to "Máy tính Phần trăm Đơn giản",
        )
        val en = localized("en")
        val ko = localized("ko")
        for ((tag, expected) in expectedNames) {
            val c = localized(tag)
            assertEquals("app_name $tag", expected, c.getString(R.string.app_name))
            assertTrue("app_name <= 30자 $tag", c.getString(R.string.app_name).length <= 30)
            for (id in listOf(
                R.string.tab_calc, R.string.tab_history, R.string.tab_more,
                R.string.mode_discount, R.string.mode_ratio, R.string.mode_change,
                R.string.mode_x_of_y, R.string.mode_reverse, R.string.mode_breakeven,
                R.string.desc_discount, R.string.desc_ratio, R.string.desc_change,
                R.string.desc_x_of_y, R.string.desc_reverse, R.string.desc_breakeven,
                R.string.btn_copy, R.string.btn_save, R.string.btn_info_desc,
                R.string.history_empty_title, R.string.result_empty_title,
                R.string.info_local_notice, R.string.info_ad_notice,
                R.string.row_info, R.string.row_contact, R.string.row_privacy,
                R.string.dialog_language_title, R.string.theme_dark,
            )) {
                assertTrue("non-blank $tag/$id", c.getString(id).isNotBlank())
            }
            assertEquals("v1.0.0", c.getString(R.string.app_version_label))
            assertEquals("psdus", c.getString(R.string.info_operator_value))
            assertEquals("psdus0331@gmail.com", c.getString(R.string.info_email_value))
            if (tag != "en") {
                assertFalse("tab_calc translated $tag", c.getString(R.string.tab_calc) == "Calculate")
                assertFalse("tab_more translated $tag", c.getString(R.string.tab_more) == "More")
                assertFalse("app_name differs from en $tag", c.getString(R.string.app_name) == en.getString(R.string.app_name))
                assertFalse("mode_discount translated $tag", c.getString(R.string.mode_discount) == "Discount")
            }
            assertFalse("app_name differs from ko $tag", c.getString(R.string.app_name) == ko.getString(R.string.app_name) && tag != "ko")
        }
        // 형식 문자열 검증
        assertEquals("50,000의 20%", ko.getString(R.string.x_of_y_label, "50,000", "20"))
        assertEquals("20% of 50,000", en.getString(R.string.x_of_y_label, "50,000", "20"))
        assertTrue(ko.getString(R.string.break_plus_fmt, "20").contains("+20%"))
        assertTrue(en.getString(R.string.break_minus_fmt, "20").contains("-20%"))
        assertEquals("20% → +25%", ko.getString(R.string.example_fmt, "20", "25"))
        assertTrue(ko.getString(R.string.dialog_clear_history_msg, 3).contains("3건"))
        assertTrue(en.getString(R.string.history_count_fmt, 4).contains("4"))
    }

    @Test
    fun localeXmlFiles_coverSameKeysAsDefault() {
        val res = resDir()
        val untranslated = setOf(
            "privacy_policy_url", "contact_url", "admob_banner_unit_id",
            "app_version_label", "info_operator_value", "info_email_value",
        )
        val defaultKeys = stringKeys(File(res, "values/strings.xml"))
        assertTrue("default keys >= 120", defaultKeys.size >= 120)
        assertEquals(120, (defaultKeys - untranslated).size)
        val dirs = listOf(
            "values-ko", "values-ja", "values-zh-rTW", "values-es", "values-pt-rBR",
            "values-de", "values-fr", "values-in", "values-vi",
        )
        for (d in dirs) {
            val f = File(res, "$d/strings.xml")
            assertTrue("$d exists", f.isFile)
            assertEquals("$d has same keys", defaultKeys - untranslated, stringKeys(f))
            // 번역 파일에 untranslated 키가 없어야 한다
            assertTrue("$d no untranslated keys", stringKeys(f).intersect(untranslated).isEmpty())
        }
        // 기본 파일의 필수 값들
        val ctx = localized("en")
        assertEquals(
            "https://jootaanim.github.io/percent-calc/privacy-policy.html",
            ctx.getString(R.string.privacy_policy_url),
        )
        assertEquals(
            "https://jootaanim.github.io/percent-calc/contact.html",
            ctx.getString(R.string.contact_url),
        )
    }

    private fun stringKeys(file: File): Set<String> {
        val out = HashSet<String>()
        val p = android.util.Xml.newPullParser()
        file.inputStream().use { input ->
            p.setInput(input, "utf-8")
            var ev = p.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && p.name == "string") {
                    p.getAttributeValue(null, "name")?.let { out.add(it) }
                }
                ev = p.next()
            }
        }
        return out
    }

    @Test
    fun localesConfig_listsAllTenSupportedLanguages() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val parser = ctx.resources.getXml(R.xml.locales_config)
        val tags = ArrayList<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "locale") {
                parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")?.let { tags.add(it) }
            }
            event = parser.next()
        }
        assertEquals(10, tags.size)
        assertTrue(tags.containsAll(locales))
    }

    // ───────────── 기기/앱 언어별 화면 ─────────────

    private fun launchWith(tag: String): MainActivity {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        if (tag.isEmpty()) ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().remove(CalcStore.KEY_LANGUAGE).commit()
        else ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().putString(CalcStore.KEY_LANGUAGE, tag).commit()
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun inAppLanguage_japanese_showsJapaneseUi() {
        val act = launchWith("ja")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("シンプルパーセント計算機"))
        assertTrue(texts.contains("計算"))
        assertTrue(texts.contains("履歴"))
        assertTrue(texts.contains("その他"))
        assertTrue(texts.contains("割引・セール"))
        assertTrue(texts.contains("値を入力するとすぐに計算します"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun inAppLanguage_vietnameseAndTraditionalChinese() {
        val vi = launchWith("vi")
        val viTexts = ArrayList<String>()
        collectTexts(vi.window.decorView, viTexts)
        assertTrue(viTexts.contains("Máy tính Phần trăm Đơn giản"))
        assertTrue(viTexts.contains("Tính"))
        assertTrue(viTexts.contains("Giảm giá"))

        val zh = launchWith("zh-TW")
        val zhTexts = ArrayList<String>()
        collectTexts(zh.window.decorView, zhTexts)
        assertTrue(zhTexts.contains("簡易百分比計算機"))
        assertTrue(zhTexts.contains("計算"))
        assertTrue(zhTexts.contains("折扣・特價"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "en-rUS")
    fun deviceEnglish_showsEnglishByDefault() {
        val act = launchWith("")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("Simple Percentage Calculator"))
        assertTrue(texts.contains("Calculate"))
        assertTrue(texts.contains("History"))
        assertTrue(texts.contains("More"))
        assertTrue(texts.contains("Discount"))
        assertTrue(texts.contains("Enter a number to calculate right away"))
    }
}
