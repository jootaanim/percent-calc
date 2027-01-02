package com.jootaanim.percentcalc

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.test.core.app.ApplicationProvider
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
import org.robolectric.shadows.ShadowDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
class MainActivityTest {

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

    private fun hasTag(act: MainActivity, tag: String): Boolean = findTag(act.window.decorView, tag) != null

    private fun clickTag(act: MainActivity, tag: String) {
        val v = requireTag(act, tag)
        assertTrue("clickable: $tag", v.isClickable)
        v.performClick()
        idle()
    }

    private fun textOf(act: MainActivity, tag: String): String =
        (requireTag(act, tag) as TextView).text.toString()

    private fun typeInput(act: MainActivity, key: String, value: String) {
        val et = requireTag(act, "input_$key") as EditText
        et.setText(value)
        idle()
    }

    /** 입력 칸 머리말(라벨) 텍스트. */
    private fun fieldLabel(act: MainActivity, key: String): String {
        val field = requireTag(act, "field_$key") as LinearLayout
        val labelRow = field.getChildAt(0) as LinearLayout
        return (labelRow.getChildAt(0) as TextView).text.toString()
    }

    private fun clipboardText(act: MainActivity): String? {
        val cm = act.getSystemService(ClipboardManager::class.java)
        return cm?.primaryClip?.getItemAt(0)?.text?.toString()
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
        val ws = View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY)
        val hs = View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
        decor.measure(ws, hs)
        decor.layout(0, 0, w, h)
        idle()
        if (decor.width != w || decor.height != h) {
            decor.measure(ws, hs)
            decor.layout(0, 0, w, h)
        }
    }

    private fun modeChip(act: MainActivity, m: CalcMode): String =
        "mode_chip_${m.ordinal}"

    // ───────────── 첫 화면 ─────────────

    @Test
    fun launch_showsTitleSixModeChipsTabsAndEmptyResult() {
        val act = launch()
        val texts = allTexts(act)
        assertTrue(texts.contains("초간단 퍼센트 계산기"))
        assertEquals(
            listOf("할인·세일", "비율(%)", "증감률", "X의 Y%", "역산·원가", "본전 수익률"),
            (0..5).map { textOf(act, "mode_chip_$it") },
        )
        assertEquals(listOf("계산", "기록", "더보기"), listOf("tab_calc", "tab_history", "tab_more").map { textOf(act, it) })
        assertEquals("값을 입력하면 바로 계산돼요", textOf(act, "result_empty"))
        assertEquals("할인 후 최종 가격과 절약액을 계산해요.", textOf(act, "result_empty_sub"))
        // 기본 모드: 할인·세일 입력 칸과 소수점 자릿수 선택
        assertNotNull(findTag(act.window.decorView, "input_original"))
        assertNotNull(findTag(act.window.decorView, "input_percent"))
        for (d in listOf(0, 1, 2, 4)) assertNotNull("dec_$d", findTag(act.window.decorView, "dec_$d"))
        // 가이드 15번 — 헤더에는 제목만 두고 정보(ⓘ) 버튼은 없다.
        assertNull(findTag(act.window.decorView, "btn_info"))
        val header = requireTag(act, "header_row") as ViewGroup
        assertEquals(1, header.childCount)
        assertEquals("calc_title", header.getChildAt(0).tag)
    }

    // ───────────── 할인·세일 ─────────────

    @Test
    fun discount_liveCalculation_showsHeadlineSavedAndFormula() {
        val act = launch()
        typeInput(act, FIELD_ORIGINAL, "59000")
        assertEquals("값을 입력하면 바로 계산돼요", textOf(act, "result_empty"))
        typeInput(act, FIELD_PERCENT, "20")
        assertEquals("최종 가격", textOf(act, "result_label"))
        assertEquals("47,200", textOf(act, "result_headline"))
        assertEquals("절약액", (requireTag(act, "result_row_0").parent as LinearLayout).getChildAt(0).let { (it as TextView).text.toString() })
        assertEquals("11,800", textOf(act, "result_row_0"))
        assertEquals("59,000 × (1 - 20%) = 47,200", textOf(act, "result_formula"))
        assertNotNull(findTag(act.window.decorView, "btn_copy"))
        assertNotNull(findTag(act.window.decorView, "btn_save"))

        // 타이핑을 바꾸면 즉시 다시 계산된다
        typeInput(act, FIELD_PERCENT, "15")
        assertEquals("50,150", textOf(act, "result_headline"))
        assertEquals("8,850", textOf(act, "result_row_0"))
        // 잘못된 숫자는 오류 메시지
        typeInput(act, FIELD_ORIGINAL, "abc")
        assertEquals("숫자를 다시 확인해 주세요", textOf(act, "result_error"))
        assertNull(findTag(act.window.decorView, "btn_save"))
    }

    @Test
    fun discount_extraDiscountToggle_addsSecondDiscount() {
        val act = launch()
        typeInput(act, FIELD_ORIGINAL, "59000")
        typeInput(act, FIELD_PERCENT, "20")
        assertNull(findTag(act.window.decorView, "input_extra"))

        clickTag(act, "switch_extra")
        assertNotNull("추가 할인 입력 칸", findTag(act.window.decorView, "input_extra"))
        assertEquals("47,200", textOf(act, "result_headline"))
        typeInput(act, FIELD_EXTRA, "10")
        assertEquals("42,480", textOf(act, "result_headline"))
        assertEquals("16,520", textOf(act, "result_row_0"))
        assertEquals("59,000 × (1 - 20%) × (1 - 10%) = 42,480", textOf(act, "result_formula"))

        // 토글을 다시 끄면 추가 할인 무시
        clickTag(act, "switch_extra")
        assertNull(findTag(act.window.decorView, "input_extra"))
        assertEquals("47,200", textOf(act, "result_headline"))
    }

    @Test
    fun presets_fillPercentInputWithOneTap() {
        val act = launch()
        typeInput(act, FIELD_ORIGINAL, "20000")
        clickTag(act, "preset_15")
        assertEquals("15", (requireTag(act, "input_percent") as EditText).text.toString())
        assertEquals("17,000", textOf(act, "result_headline"))
        clickTag(act, "preset_50")
        assertEquals("50", (requireTag(act, "input_percent") as EditText).text.toString())
        assertEquals("10,000", textOf(act, "result_headline"))
    }

    // ───────────── 모드 전환·비율 ─────────────

    @Test
    fun modeSwitch_keepsEachModesOwnInputs() {
        val act = launch()
        typeInput(act, FIELD_ORIGINAL, "50000")
        typeInput(act, FIELD_PERCENT, "20")
        assertEquals("40,000", textOf(act, "result_headline"))

        clickTag(act, modeChip(act, CalcMode.RATIO))
        assertEquals("값을 입력하면 바로 계산돼요", textOf(act, "result_empty"))
        assertEquals("A가 B의 몇 %인지 알려드려요.", textOf(act, "result_empty_sub"))
        typeInput(act, FIELD_A, "25")
        typeInput(act, FIELD_B, "200")
        assertEquals("비율", textOf(act, "result_label"))
        assertEquals("12.5%", textOf(act, "result_headline"))
        assertEquals("25 ÷ 200 × 100 = 12.5%", textOf(act, "result_formula"))
        assertNotNull("시각적 프로그레스 바", findTag(act.window.decorView, "ratio_bar"))
        assertNotNull(findTag(act.window.decorView, "ratio_fill"))

        // 할인 모드로 돌아오면 입력값이 그대로 남아 있다
        clickTag(act, modeChip(act, CalcMode.DISCOUNT))
        assertEquals("50000", (requireTag(act, "input_original") as EditText).text.toString())
        assertEquals("20", (requireTag(act, "input_percent") as EditText).text.toString())
        assertEquals("40,000", textOf(act, "result_headline"))

        // 비율 모드로 다시 가도 남아 있다
        clickTag(act, modeChip(act, CalcMode.RATIO))
        assertEquals("12.5%", textOf(act, "result_headline"))
    }

    @Test
    fun ratio_divideByZeroShowsError_andRecovers() {
        val act = launch()
        clickTag(act, modeChip(act, CalcMode.RATIO))
        typeInput(act, FIELD_A, "25")
        typeInput(act, FIELD_B, "0")
        assertEquals("0으로 나눌 수 없어요", textOf(act, "result_error"))
        assertNull(findTag(act.window.decorView, "ratio_bar"))
        typeInput(act, FIELD_B, "100")
        assertEquals("25%", textOf(act, "result_headline"))
        // 100%가 넘으면 150%
        typeInput(act, FIELD_A, "150")
        assertEquals("150%", textOf(act, "result_headline"))
    }

    // ───────────── 증감률 ─────────────

    @Test
    fun changeMode_badgeDifferenceAndErrors() {
        val act = launch()
        clickTag(act, modeChip(act, CalcMode.CHANGE))
        typeInput(act, FIELD_A, "80000")
        typeInput(act, FIELD_B, "100000")
        assertEquals("증감률", textOf(act, "result_label"))
        assertEquals("상승", textOf(act, "result_badge"))
        assertEquals("+25%", textOf(act, "result_headline"))
        assertEquals("차이", (requireTag(act, "result_row_0").parent as LinearLayout).getChildAt(0).let { (it as TextView).text.toString() })
        assertEquals("+20,000", textOf(act, "result_row_0"))
        assertEquals("(100,000 - 80,000) ÷ |80,000| × 100 = +25%", textOf(act, "result_formula"))
        // 상승은 빨간 계열
        assertEquals(act.getColor(R.color.up), (requireTag(act, "result_headline") as TextView).currentTextColor)

        typeInput(act, FIELD_B, "64000")
        assertEquals("하락", textOf(act, "result_badge"))
        assertEquals("-20%", textOf(act, "result_headline"))
        assertEquals("-16,000", textOf(act, "result_row_0"))
        assertEquals(act.getColor(R.color.down), (requireTag(act, "result_headline") as TextView).currentTextColor)

        typeInput(act, FIELD_B, "80000")
        assertEquals("변동 없음", textOf(act, "result_badge"))
        assertEquals("0%", textOf(act, "result_headline"))
        assertEquals("0", textOf(act, "result_row_0"))
        assertEquals(act.getColor(R.color.text_primary), (requireTag(act, "result_headline") as TextView).currentTextColor)

        // A가 0이면 나눌 수 없다
        typeInput(act, FIELD_A, "0")
        assertEquals("0으로 나눌 수 없어요", textOf(act, "result_error"))
    }

    // ───────────── X의 Y% ─────────────

    @Test
    fun xOfYMode_showsValuePlusAndMinus() {
        val act = launch()
        clickTag(act, modeChip(act, CalcMode.X_OF_Y))
        typeInput(act, FIELD_BASE, "50000")
        typeInput(act, FIELD_PERCENT, "20")
        assertEquals("50,000의 20%", textOf(act, "result_label"))
        assertEquals("10,000", textOf(act, "result_headline"))
        assertEquals("+20% 증가 후 금액", (requireTag(act, "result_row_0").parent as LinearLayout).getChildAt(0).let { (it as TextView).text.toString() })
        assertEquals("60,000", textOf(act, "result_row_0"))
        assertEquals("40,000", textOf(act, "result_row_1"))
        assertEquals("50,000 × 20% = 10,000", textOf(act, "result_formula"))

        // 음수 퍼센트도 계산된다
        typeInput(act, FIELD_PERCENT, "-10")
        assertEquals("-5,000", textOf(act, "result_headline"))
        assertEquals("45,000", textOf(act, "result_row_0"))
        assertEquals("55,000", textOf(act, "result_row_1"))

        // 프리셋도 동작
        clickTag(act, "preset_30")
        assertEquals("15,000", textOf(act, "result_headline"))
        assertEquals("65,000", textOf(act, "result_row_0"))
    }

    // ───────────── 역산·원가 ─────────────

    @Test
    fun reverseMode_vatIncludedAndDiscountToggle() {
        val act = launch()
        clickTag(act, modeChip(act, CalcMode.REVERSE))
        // 기본: 부가세 포함
        assertEquals("부가세 포함", textOf(act, "rev_vat"))
        assertEquals("부가세율 (%)", fieldLabel(act, "percent"))
        typeInput(act, FIELD_FINAL, "110000")
        typeInput(act, FIELD_PERCENT, "10")
        assertEquals("공급가 (원래 가격)", textOf(act, "result_label"))
        assertEquals("100,000", textOf(act, "result_headline"))
        assertEquals("부가세", (requireTag(act, "result_row_0").parent as LinearLayout).getChildAt(0).let { (it as TextView).text.toString() })
        assertEquals("10,000", textOf(act, "result_row_0"))
        assertNull("합계 행은 두지 않는다(최종 가격은 입력 칸에 있다)", findTag(act.window.decorView, "result_row_1"))
        assertEquals("110,000 ÷ 1.1 = 100,000", textOf(act, "result_formula"))

        // 할인 후 역산으로 전환 — 입력값 유지
        clickTag(act, "rev_discount")
        assertEquals("원래 가격 (정가)", textOf(act, "result_label"))
        assertEquals("할인율 (%)", fieldLabel(act, "percent"))
        assertEquals("122,222.2", textOf(act, "result_headline"))
        assertEquals("12,222.2", textOf(act, "result_row_0"))

        typeInput(act, FIELD_FINAL, "90000")
        assertEquals("100,000", textOf(act, "result_headline"))
        assertEquals("10,000", textOf(act, "result_row_0"))
        assertEquals("90,000 ÷ 0.9 = 100,000", textOf(act, "result_formula"))

        // 할인율 100%는 나눌 수 없다
        typeInput(act, FIELD_PERCENT, "100")
        assertEquals("할인율은 100% 미만이어야 해요", textOf(act, "result_error"))

        // 부가세 포함으로 돌아가 -100% 이하는 오류
        clickTag(act, "rev_vat")
        typeInput(act, FIELD_PERCENT, "-100")
        assertEquals("부가세율은 -100%보다 커야 해요", textOf(act, "result_error"))
    }

    // ───────────── 본전 수익률 ─────────────

    @Test
    fun breakevenMode_resultGuideExamplesAndErrors() {
        val act = launch()
        clickTag(act, modeChip(act, CalcMode.BREAKEVEN))
        typeInput(act, FIELD_LOSS, "20")
        assertEquals("원금 회복에 필요한 상승률", textOf(act, "result_label"))
        assertEquals("+25%", textOf(act, "result_headline"))
        assertEquals("20%", textOf(act, "result_row_0"))
        assertEquals("80%", textOf(act, "result_row_1"))
        assertEquals("20 ÷ (100 - 20) × 100 = 25%", textOf(act, "result_formula"))
        assertNotNull("미니 안내", findTag(act.window.decorView, "breakeven_hint"))
        // 미니 예시 칩 4개: 10% / 20% / 30% / 50%
        for (x in listOf(10, 20, 30, 50)) assertNotNull("be_example_$x", findTag(act.window.decorView, "be_example_$x"))
        val chip20 = requireTag(act, "be_example_20") as TextView
        assertEquals("20% → +25%", chip20.text.toString())

        // 예시 칩을 누르면 손실률 입력이 바뀌고 결과가 갱신된다
        clickTag(act, "be_example_50")
        assertEquals("50", (requireTag(act, "input_loss") as EditText).text.toString())
        assertEquals("+100%", textOf(act, "result_headline"))
        assertEquals("10% → +11.1%", (requireTag(act, "be_example_10") as TextView).text.toString())

        // 100% 이상 손실
        typeInput(act, FIELD_LOSS, "100")
        assertEquals("손실률이 100% 이상이면 회복할 수 없어요", textOf(act, "result_error"))
        typeInput(act, FIELD_LOSS, "120")
        assertEquals("손실률이 100% 이상이면 회복할 수 없어요", textOf(act, "result_error"))
        // 음수 손실률
        typeInput(act, FIELD_LOSS, "-5")
        assertEquals("손실률은 0% 이상이어야 해요", textOf(act, "result_error"))
        // 0%는 0%
        typeInput(act, FIELD_LOSS, "0")
        assertEquals("+0%", textOf(act, "result_headline"))
    }

    // ───────────── 소수점 자릿수 ─────────────

    @Test
    fun decimalsSetting_changesAllResultsAndPersists() {
        val act = launch()
        clickTag(act, modeChip(act, CalcMode.RATIO))
        typeInput(act, FIELD_A, "1")
        typeInput(act, FIELD_B, "3")
        assertEquals("33.3%", textOf(act, "result_headline")) // 기본 1자리

        clickTag(act, "dec_0")
        assertEquals("33%", textOf(act, "result_headline"))
        assertEquals(0, act.store.decimals)

        clickTag(act, "dec_2")
        assertEquals("33.33%", textOf(act, "result_headline"))
        clickTag(act, "dec_4")
        assertEquals("33.3333%", textOf(act, "result_headline"))
        assertEquals(4, act.store.decimals)

        // 설정은 새 Activity 에도 유지된다
        val again = launch()
        assertEquals(4, again.decimals)
        clickTag(again, modeChip(again, CalcMode.RATIO))
        typeInput(again, FIELD_A, "1")
        typeInput(again, FIELD_B, "3")
        assertEquals("33.3333%", textOf(again, "result_headline"))
    }

    // ───────────── 복사 · 기록 저장 ─────────────

    @Test
    fun copyButton_copiesFullResultToClipboard() {
        val act = launch()
        typeInput(act, FIELD_ORIGINAL, "50000")
        typeInput(act, FIELD_PERCENT, "20")
        clickTag(act, "btn_copy")
        assertEquals("최종 가격: 40,000\n절약액: 10,000", clipboardText(act))
    }

    @Test
    fun saveToHistory_appearsInHistoryReloadsAndDeletes() {
        val act = launch()
        typeInput(act, FIELD_ORIGINAL, "50000")
        typeInput(act, FIELD_PERCENT, "20")
        clickTag(act, "btn_save")

        assertEquals(1, act.history.size)
        val saved = act.history[0]
        assertEquals(CalcMode.DISCOUNT.key, saved.mode)
        assertEquals("50000", saved.fields[FIELD_ORIGINAL])
        assertEquals("20", saved.fields[FIELD_PERCENT])
        assertEquals("할인·세일", saved.title)
        assertEquals("50,000 × (1 - 20%)", saved.expression)
        assertEquals("40,000", saved.result)
        assertEquals("절약액 10,000", saved.note)

        // 기록 탭
        clickTag(act, "tab_history")
        assertNotNull(findTag(act.window.decorView, "history_screen"))
        assertEquals("총 1건 · 최대 100건", textOf(act, "history_count"))
        assertNotNull(findTag(act.window.decorView, "history_item_0"))
        assertEquals("할인·세일", textOf(act, "history_mode_0"))
        assertEquals("50,000 × (1 - 20%)", textOf(act, "history_expr_0"))
        assertEquals("40,000", textOf(act, "history_result_0"))
        assertEquals("절약액 10,000", textOf(act, "history_note_0"))

        // 다시 불러오기: 다른 모드·값을 바꿔 둔 뒤 기록 카드를 누르면 그 계산이 돌아온다
        clickTag(act, "tab_calc")
        clickTag(act, modeChip(act, CalcMode.BREAKEVEN))
        typeInput(act, FIELD_LOSS, "30")
        assertEquals("+42.9%", textOf(act, "result_headline"))
        clickTag(act, "tab_history")
        clickTag(act, "history_item_0")
        assertNotNull(act.findTag(act.window.decorView, "calc_screen"))
        assertEquals(CalcMode.DISCOUNT, act.mode)
        assertEquals("50000", (requireTag(act, "input_original") as EditText).text.toString())
        assertEquals("20", (requireTag(act, "input_percent") as EditText).text.toString())
        assertEquals("40,000", textOf(act, "result_headline"))

        // 개별 삭제
        clickTag(act, "tab_history")
        clickTag(act, "history_delete_0")
        assertTrue(act.history.isEmpty())
        assertNotNull(findTag(act.window.decorView, "history_empty"))
        assertEquals("아직 저장한 계산이 없어요", textOf(act, "history_empty_title"))
    }

    @Test
    fun history_clearAllAsksConfirm_thenEmptiesList() {
        val act = launch()
        // 할인 저장
        typeInput(act, FIELD_ORIGINAL, "50000")
        typeInput(act, FIELD_PERCENT, "20")
        clickTag(act, "btn_save")
        // 증감률 저장
        clickTag(act, modeChip(act, CalcMode.CHANGE))
        typeInput(act, FIELD_A, "80000")
        typeInput(act, FIELD_B, "100000")
        clickTag(act, "btn_save")
        assertEquals(2, act.history.size)
        assertEquals("+25%", act.history[0].result)
        assertEquals("증감률", act.history[0].title)
        assertEquals("80,000 → 100,000", act.history[0].expression)
        assertEquals("차이 +20,000", act.history[0].note)

        clickTag(act, "tab_history")
        assertEquals("총 2건 · 최대 100건", textOf(act, "history_count"))
        clickTag(act, "btn_clear_history")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertNotNull(dialog)
        assertTrue(dialog.isShowing)
        val dialogTexts = ArrayList<String>()
        collectTexts(dialog.window!!.decorView, dialogTexts)
        assertTrue(dialogTexts.contains("기록을 모두 삭제할까요?"))
        assertTrue(dialogTexts.any { it.contains("2건") })
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        idle()
        assertTrue(act.history.isEmpty())
        assertTrue(act.store.history().isEmpty())
        assertNotNull(findTag(act.window.decorView, "history_empty"))
    }

    @Test
    fun historyTab_withNoRecordsShowsEmptyCard() {
        val act = launch()
        clickTag(act, "tab_history")
        assertNotNull(findTag(act.window.decorView, "history_empty"))
        assertEquals("아직 저장한 계산이 없어요", textOf(act, "history_empty_title"))
        assertNull(findTag(act.window.decorView, "btn_clear_history"))
        assertNull(findTag(act.window.decorView, "history_count"))
    }

    // ───────────── 문의하기 · 앱 정보 ─────────────

    @Test
    fun infoScreen_opensFromMoreTabRow_showsContactAndReturns() {
        val act = launch()
        clickTag(act, "tab_more")
        clickTag(act, "btn_info_row")
        assertNotNull(findTag(act.window.decorView, "info_screen"))
        assertEquals("문의하기 · 앱 정보", textOf(act, "info_title"))
        assertEquals("운영자", (requireTag(act, "info_operator").parent as LinearLayout).getChildAt(0).let { (it as TextView).text.toString() })
        assertEquals("psdus", textOf(act, "info_operator"))
        assertEquals("psdus0331@gmail.com", textOf(act, "info_email"))
        assertEquals("v1.0.2", textOf(act, "app_version"))

        // 이메일 복사
        clickTag(act, "btn_email_copy")
        assertEquals("psdus0331@gmail.com", clipboardText(act))

        // 메일 보내기 → mailto 인텐트
        clickTag(act, "btn_email_open")
        val mail = shadowOf(act).nextStartedActivity
        assertNotNull("메일 인텐트", mail)
        assertEquals(Intent.ACTION_SENDTO, mail.action)
        assertEquals("mailto:psdus0331@gmail.com", mail.dataString)

        // 문의 페이지 링크 → 브라우저 인텐트(contact.html)
        clickTag(act, "btn_contact_open")
        val contact = shadowOf(act).nextStartedActivity
        assertNotNull(contact)
        assertEquals("https://jootaanim.github.io/percent-calc/contact.html", contact.dataString)

        // 개인정보처리방침 링크
        clickTag(act, "btn_privacy_open")
        val privacy = shadowOf(act).nextStartedActivity
        assertNotNull(privacy)
        assertEquals("https://jootaanim.github.io/percent-calc/privacy-policy.html", privacy.dataString)

        // 뒤로 버튼 → 더보기 화면으로 복귀
        clickTag(act, "btn_info_back")
        assertNotNull(findTag(act.window.decorView, "more_screen"))
        assertFalse(act.infoOpen)
    }

    @Test
    fun infoScreen_onlyFromMoreTabRows_andHardwareBackClosesIt() {
        val act = launch()
        // 가이드 15번 — 어느 메인 탭에도 헤더 ⓘ 버튼이 없다.
        for (tabTag in listOf("tab_calc", "tab_history", "tab_more")) {
            clickTag(act, tabTag)
            assertNull("$tabTag 헤더에 ⓘ 없음", findTag(act.window.decorView, "btn_info"))
        }
        // 더보기의 문의하기 행·개인정보처리방침 행 동작
        clickTag(act, "tab_more")
        clickTag(act, "btn_info_row")
        assertNotNull(findTag(act.window.decorView, "info_screen"))
        act.onBackPressedDispatcher.onBackPressed()
        idle()
        assertFalse(act.infoOpen)
        assertTrue(hasTag(act, "tab_more"))
        clickTag(act, "btn_info_row")
        clickTag(act, "btn_privacy_open")
        val started = shadowOf(act).nextStartedActivity
        assertNotNull(started)
        assertEquals("https://jootaanim.github.io/percent-calc/privacy-policy.html", started.dataString)
        clickTag(act, "btn_contact_open")
        val contact = shadowOf(act).nextStartedActivity
        assertNotNull(contact)
        assertEquals("https://jootaanim.github.io/percent-calc/contact.html", contact.dataString)
        clickTag(act, "btn_info_back")
        clickTag(act, "btn_privacy_row")
        val rowPrivacy = shadowOf(act).nextStartedActivity
        assertNotNull(rowPrivacy)
        assertEquals("https://jootaanim.github.io/percent-calc/privacy-policy.html", rowPrivacy.dataString)
        clickTag(act, "btn_contact_row")
        val rowContact = shadowOf(act).nextStartedActivity
        assertNotNull(rowContact)
        assertEquals("https://jootaanim.github.io/percent-calc/contact.html", rowContact.dataString)
    }

    // ───────────── 더보기: 언어 · 테마 ─────────────

    @Test
    fun moreTab_languageDialogAndThemeSwitch() {
        val act = launch()
        clickTag(act, "tab_more")
        assertNotNull(findTag(act.window.decorView, "more_screen"))
        assertEquals("시스템 기본", textOf(act, "language_value"))
        assertEquals("v1.0.2", textOf(act, "app_version"))
        assertTrue((requireTag(act, "local_only_notice") as TextView).text.contains("이 기기에만 저장"))
        assertTrue((requireTag(act, "admob_notice") as TextView).text.contains("Google AdMob"))

        // 언어 선택 다이얼로그 — 시스템 기본 + 10개 언어
        clickTag(act, "btn_language")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        val list = dialog.listView
        assertNotNull(list)
        assertEquals(11, list.adapter.count)
        assertEquals("시스템 기본", list.adapter.getItem(0).toString())
        val labels = (0 until list.adapter.count).map { list.adapter.getItem(it).toString() }
        assertTrue(labels.containsAll(listOf("한국어", "English", "日本語", "繁體中文", "Español", "Português (Brasil)", "Deutsch", "Français", "Bahasa Indonesia", "Tiếng Việt")))
        // 일본어 선택 (인덱스 3 = "ja")
        list.performItemClick(list.getChildAt(0), 3, list.adapter.getItemId(3))
        idle()
        assertEquals("ja", act.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).getString(CalcStore.KEY_LANGUAGE, ""))
        assertFalse(dialog.isShowing)

        // 언어 설정을 켠 채 새 Activity 를 열면 일본어 화면
        val jaAct = launch()
        val jaTexts = allTexts(jaAct)
        assertTrue(jaTexts.contains("シンプルパーセント計算機"))
        assertTrue(jaTexts.contains("計算"))
        clickTag(jaAct, "tab_more")
        assertEquals("日本語", textOf(jaAct, "language_value"))

        // 테마: 다크로 바꾸면 설정이 저장되고 야간 모드로 적용된다
        clickTag(jaAct, "theme_dark")
        assertEquals(CalcStore.THEME_DARK, jaAct.store.themeMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, AppCompatDelegate.getDefaultNightMode())
        clickTag(jaAct, "theme_light")
        assertEquals(CalcStore.THEME_LIGHT, jaAct.store.themeMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_NO, AppCompatDelegate.getDefaultNightMode())
        clickTag(jaAct, "theme_system")
        assertEquals(CalcStore.THEME_SYSTEM, jaAct.store.themeMode)
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppCompatDelegate.getDefaultNightMode())
    }

    // ───────────── 광고 배너 3단 비겹침 ─────────────

    @Test
    fun layout_threeTier_bannerNeverCoversContentOrTabBar() {
        val act = launch()
        layoutAt(act)
        val root = requireTag(act, "root_column") as LinearLayout
        val pageHost = requireTag(act, "page_host")
        val bannerSlot = requireTag(act, "banner_slot")
        val tabBar = requireTag(act, "tab_bar")
        val density = act.resources.displayMetrics.density

        // 1) 배너 없음(기본 GONE) → 높이 0, 본문이 탭바 위까지 꽉 찬다
        assertEquals(View.GONE, bannerSlot.visibility)
        val page0 = boundsIn(root, pageHost)
        val tab0 = boundsIn(root, tabBar)
        val slot0 = boundsIn(root, bannerSlot)
        assertEquals(0, slot0.height())
        assertTrue("본문이 탭바 위에서 끝난다", page0.bottom <= tab0.top)
        assertTrue("본문이 남는 높이 전부 차지", page0.height() > 1920 - tab0.height() - 40)
        assertTrue(tab0.bottom >= 1920 - 40 * density.toInt())

        // 2) 배너가 떴을 때(모의 60dp 배너) → 슬롯이 전용 줄을 차지하고 본문만 그만큼 줄어든다
        val bannerH = (60 * density).toInt()
        act.bannerAdContainer.addView(View(act), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, bannerH))
        bannerSlot.visibility = View.VISIBLE
        layoutAt(act)

        val page1 = boundsIn(root, pageHost)
        val tab1 = boundsIn(root, tabBar)
        val slot1 = boundsIn(root, bannerSlot)
        assertTrue("배너 슬롯이 실제로 높이를 가진다", slot1.height() >= bannerH)
        assertTrue("본문이 배너 위에서 끝난다", page1.bottom <= slot1.top)
        assertTrue("배너가 탭바를 가리지 않는다", slot1.bottom <= tab1.top)
        assertEquals("탭바는 배너 유무와 무관하게 하단 고정", tab0.top.toDouble(), tab1.top.toDouble(), 1.0)
        assertEquals("본문이 슬롯 높이만큼 정확히 줄어든다", (page0.height() - slot1.height()).toDouble(), page1.height().toDouble(), 2.0)
        // 본문 안의 결과 카드가 본문(스크롤 영역) 안에 있다 — 배너 슬롯에 가려지지 않는다
        val resultCard = requireTag(act, "result_card")
        val cardBounds = boundsIn(root, resultCard)
        assertTrue("결과 카드가 본문 안에 있다", cardBounds.top >= 0 && cardBounds.left >= 0)
        val scroll = requireTag(act, "page_scroll")
        val scrollBounds = boundsIn(root, scroll)
        assertTrue("스크롤 본문이 배너 위에서 끝난다", scrollBounds.bottom <= slot1.top)
        // 배너가 없는 상태(테스트)에서는 실제 AdView 를 만들지 않는다
        assertNull(act.bannerAdView)

        // 3) 배너가 다시 닫히면(GONE) 원래대로
        bannerSlot.visibility = View.GONE
        layoutAt(act)
        val page2 = boundsIn(root, pageHost)
        assertEquals(page0.height(), page2.height())

        // 4) 다른 탭(기록·더보기)에서도 같은 3단 구조가 유지된다
        clickTag(act, "tab_history")
        layoutAt(act)
        assertTrue(boundsIn(root, pageHost).bottom <= boundsIn(root, tabBar).top)
        clickTag(act, "tab_more")
        layoutAt(act)
        assertTrue(boundsIn(root, pageHost).bottom <= boundsIn(root, tabBar).top)
    }

    @Test
    fun rotationLikeSaveRestore_keepsTabModeAndInputs() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        val act = controller.get()
        typeInput(act, FIELD_ORIGINAL, "50000")
        typeInput(act, FIELD_PERCENT, "20")
        clickTag(act, modeChip(act, CalcMode.RATIO))
        typeInput(act, FIELD_A, "25")
        typeInput(act, FIELD_B, "200")

        val out = android.os.Bundle()
        controller.saveInstanceState(out)
        controller.pause().stop().destroy()

        val controller2 = Robolectric.buildActivity(MainActivity::class.java).setup(out)
        idle()
        val act2 = controller2.get()
        assertEquals(CalcMode.RATIO, act2.mode)
        assertEquals("12.5%", textOf(act2, "result_headline"))
        clickTag(act2, modeChip(act2, CalcMode.DISCOUNT))
        assertEquals("50000", (requireTag(act2, "input_original") as EditText).text.toString())
        assertEquals("40,000", textOf(act2, "result_headline"))
    }
}
