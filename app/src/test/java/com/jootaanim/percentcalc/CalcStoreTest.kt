package com.jootaanim.percentcalc

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 기록(최대 100건) 저장·삭제·JSON 왕복, 언어·테마·소수점 설정 검증. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CalcStoreTest {

    private lateinit var ctx: Context
    private lateinit var store: CalcStore

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        store = CalcStore(ctx)
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun item(id: Long, mode: CalcMode = CalcMode.DISCOUNT, result: String = "$id"): HistoryItem = HistoryItem(
        id = id,
        mode = mode.key,
        fields = linkedMapOf("original" to "50000", "percent" to "20"),
        extraOn = false,
        reverseVat = true,
        title = "할인·세일",
        expression = "50,000 × (1 - 20%)",
        result = result,
        note = "절약액 10,000",
        createdAt = 1_700_000_000_000L + id,
    )

    @Test
    fun addHistory_keepsNewestFirst_andRoundTripsAllFields() {
        store.addHistory(item(1, CalcMode.DISCOUNT, "40,000"))
        store.addHistory(item(2, CalcMode.REVERSE, "100,000"))
        val list = store.history()
        assertEquals(2, list.size)
        assertEquals(2L, list[0].id)
        assertEquals(CalcMode.REVERSE.key, list[0].mode)
        assertEquals(1L, list[1].id)

        // 새 인스턴스로 다시 읽어도 JSON 왕복이 유지된다
        val again = CalcStore(ctx).history()
        val second = again[1]
        assertEquals("40,000", second.result)
        assertEquals("50,000 × (1 - 20%)", second.expression)
        assertEquals("절약액 10,000", second.note)
        assertEquals("할인·세일", second.title)
        assertEquals("50000", second.fields["original"])
        assertEquals("20", second.fields["percent"])
        assertFalse(second.extraOn)
        assertTrue(second.reverseVat)
        assertEquals(1_700_000_000_001L, second.createdAt)
    }

    @Test
    fun addHistory_capsAt100_andDropsOldest() {
        for (i in 1..105) store.addHistory(item(i.toLong()))
        val list = store.history()
        assertEquals(100, list.size)
        assertEquals(105L, list.first().id)
        assertEquals(6L, list.last().id) // 1~5 는 밀려남
        assertTrue(list.none { it.id <= 5L })
    }

    @Test
    fun addHistory_sameIdReplacesInsteadOfDuplicating() {
        store.addHistory(item(7, result = "40,000"))
        store.addHistory(item(7, result = "41,000"))
        val list = store.history()
        assertEquals(1, list.size)
        assertEquals("41,000", list[0].result)
    }

    @Test
    fun removeHistory_deletesOnlyThatItem() {
        store.addHistory(item(1))
        store.addHistory(item(2))
        store.addHistory(item(3))
        val left = store.removeHistory(2)
        assertEquals(listOf(3L, 1L), left.map { it.id })
        assertEquals(listOf(3L, 1L), store.history().map { it.id })
        // 없는 id 삭제는 아무 것도 바꾸지 않는다
        assertEquals(listOf(3L, 1L), store.removeHistory(99).map { it.id })
    }

    @Test
    fun clearHistory_emptiesEverything() {
        store.addHistory(item(1))
        store.addHistory(item(2))
        store.clearHistory()
        assertTrue(store.history().isEmpty())
    }

    @Test
    fun corruptOrMissingJson_returnsEmptyList() {
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(CalcStore.KEY_HISTORY, "{not json").commit()
        assertTrue(CalcStore(ctx).history().isEmpty())
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().remove(CalcStore.KEY_HISTORY).commit()
        assertTrue(CalcStore(ctx).history().isEmpty())
    }

    @Test
    fun settings_decimalsLanguageTheme_persistWithValidation() {
        assertEquals(1, store.decimals)
        for (d in listOf(0, 1, 2, 4)) {
            store.decimals = d
            assertEquals(d, store.decimals)
        }
        store.decimals = 3 // 허용되지 않는 값은 기본값(1)으로
        assertEquals(1, store.decimals)
        assertEquals(1, CalcStore(ctx).decimals)

        assertEquals("", store.languageTag)
        store.languageTag = "ja"
        assertEquals("ja", CalcStore(ctx).languageTag)
        store.languageTag = ""
        assertEquals("", CalcStore(ctx).languageTag)

        assertEquals(CalcStore.THEME_SYSTEM, store.themeMode)
        store.themeMode = CalcStore.THEME_DARK
        assertEquals(CalcStore.THEME_DARK, CalcStore(ctx).themeMode)
        store.themeMode = CalcStore.THEME_LIGHT
        assertEquals(CalcStore.THEME_LIGHT, store.themeMode)
        store.themeMode = "bogus"
        assertEquals(CalcStore.THEME_SYSTEM, store.themeMode)
    }

    @Test
    fun toJsonFromJson_ignoreBlankBrokenRows() {
        val raw = "[{\"id\":1,\"mode\":\"ratio\",\"fields\":{\"a\":\"25\",\"b\":\"200\"},\"result\":\"12.5%\",\"expression\":\"25 ÷ 200 × 100\"},{\"id\":2}]"
        val list = CalcStore.fromJson(raw)
        assertEquals(1, list.size)
        assertEquals("ratio", list[0].mode)
        assertEquals("25", list[0].fields["a"])
        assertTrue(list[0].reverseVat) // 기본값 유지
        assertTrue(CalcStore.fromJson("[]").isEmpty())
    }
}
