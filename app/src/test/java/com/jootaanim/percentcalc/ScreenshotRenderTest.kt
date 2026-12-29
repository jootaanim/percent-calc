package com.jootaanim.percentcalc

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/**
 * Robolectric API 35 · 1080×1920(xxhdpi, 360×640dp) 환경에서 광고 없는 핵심 화면을 실제로 렌더해 PNG 로 저장한다.
 * v1.0.1: 광고 제거 카드(`remove_ads`)와 구매 후 화면(`ad_removed`)도 함께 렌더한다.
 * 저장 위치: downloads/percent-calc-store-v1.0.1/
 *   01_discount.png · 02_change_percent.png · 03_reverse_vat.png · 04_history.png · remove_ads.png · ad_removed.png
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotRenderTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    private val outDir: File
        get() {
            val env = System.getenv("SCREENSHOT_OUT_DIR")
            val candidates = listOfNotNull(
                env?.takeIf { it.isNotBlank() }?.let { File(it) },
                File("/workspace/downloads/percent-calc-store-v1.0.1")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots").apply { mkdirs() }
        }

    @Before
    fun setUp() {
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun idle(rounds: Int = 3) {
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

    private fun clickTag(act: MainActivity, tag: String) {
        val v = findTag(act.window.decorView, tag) ?: error("view not found: $tag")
        v.performClick()
        idle()
    }

    private fun typeInput(act: MainActivity, key: String, value: String) {
        val et = findTag(act.window.decorView, "input_$key") as EditText
        et.setText(value)
        idle()
    }

    private fun layoutFull(act: MainActivity) {
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1080, 1920)
        idle()
    }

    private fun captureBitmap(act: MainActivity): Bitmap {
        layoutFull(act)
        val decor = act.window.decorView
        val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(242, 244, 246))
        decor.draw(canvas)
        return bmp
    }

    /** ‘기록에 저장’ 스낵바가 스크린샷에 남지 않도록 시간을 흘려보낸다. */
    private fun dismissSnackbar() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(6))
        idle()
    }

    private fun save(bmp: Bitmap, name: String): File {
        val file = File(outDir, name)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        assertEquals(1080, bmp.width)
        assertEquals(1920, bmp.height)
        assertTrue(file.length() > 10_000)
        println("SCREENSHOT ${file.absolutePath} ${bmp.width}x${bmp.height} ${file.length()} bytes")
        return file
    }

    @Test
    fun renderCoreScreens() {
        val act = launch()
        idle()

        // 01 할인·세일: 59,000원 20% 할인 → 47,200원 (절약 11,800원)
        typeInput(act, FIELD_ORIGINAL, "59000")
        typeInput(act, FIELD_PERCENT, "20")
        val b1 = captureBitmap(act)
        save(b1, "01_discount.png")
        assertNotNull(findTag(act.window.decorView, "result_headline"))

        // 기록용으로 저장 — 다음 화면을 찍기 전에 스낵바가 사라지게 둔다
        clickTag(act, "btn_save")
        dismissSnackbar()

        // 02 증감률: 80,000 → 100,000 = +25% 상승
        clickTag(act, "mode_chip_2")
        typeInput(act, FIELD_A, "80000")
        typeInput(act, FIELD_B, "100000")
        save(captureBitmap(act), "02_change_percent.png")
        clickTag(act, "btn_save")
        dismissSnackbar()

        // 03 역산·원가(부가세 포함): 110,000 → 공급가 100,000 + 부가세 10,000
        clickTag(act, "mode_chip_4")
        typeInput(act, FIELD_FINAL, "110000")
        typeInput(act, FIELD_PERCENT, "10")
        save(captureBitmap(act), "03_reverse_vat.png")
        clickTag(act, "btn_save")
        dismissSnackbar()

        // 04 기록: 저장한 계산 3건
        clickTag(act, "tab_history")
        assertEquals("총 3건 · 최대 100건", (findTag(act.window.decorView, "history_count") as android.widget.TextView).text.toString())
        save(captureBitmap(act), "04_history.png")

        val files = listOf("01_discount.png", "02_change_percent.png", "03_reverse_vat.png", "04_history.png")
        for (f in files) {
            val file = File(outDir, f)
            assertTrue("screenshot exists: ${file.absolutePath}", file.isFile)
            assertTrue(file.length() > 10_000)
        }
    }

    // ───────────── v1.0.1 인앱 결제: 광고 제거 카드 ─────────────

    /** 더보기 화면을 아래로 스크롤해 `광고 제거` 카드가 화면에 들어오게 한다. */
    private fun scrollToRemoveAdsCard(act: MainActivity) {
        layoutFull(act)
        val scroll = act.pageScroll ?: return
        val card = findTag(act.window.decorView, "remove_ads_card") ?: return
        var top = 0
        var v: View? = card
        while (v != null && v !== scroll) {
            top += v.top
            v = v.parent as? View
        }
        scroll.scrollTo(0, (top - 120).coerceAtLeast(0))
        layoutFull(act)
    }

    @Test
    fun renderRemoveAdsScreens() {
        val act = launch()
        clickTag(act, "tab_more")
        // Play 연결·상품 조회가 끝난 보통 상태(광고 제거 · ₩2,900)
        act.billing.simulateConnectedForTest("₩2,900")
        idle()
        scrollToRemoveAdsCard(act)
        save(captureBitmap(act), "remove_ads.png")

        // 구매 완료 → `광고 제거 완료 ✓` 배지 · 즉시 배너 숨김
        val ok: BillingResult = BillingResult.newBuilder()
            .setResponseCode(BillingClient.BillingResponseCode.OK).build()
        val purchase = Purchase(
            """{"orderId":"GPA.1234-5678-1234-56789","packageName":"com.jootaanim.percentcalc",""" +
                """"productId":"remove_ads","purchaseTime":1767000000000,"purchaseState":0,""" +
                """"purchaseToken":"tok-screenshot-001","acknowledged":false}""",
            "sig"
        )
        act.billing.simulatePurchasesUpdatedForTest(ok, listOf(purchase))
        idle()
        scrollToRemoveAdsCard(act)
        assertEquals(View.GONE, findTag(act.window.decorView, "banner_slot")?.visibility)
        assertEquals(View.VISIBLE, findTag(act.window.decorView, "remove_ads_badge")?.visibility)
        save(captureBitmap(act), "ad_removed.png")
    }
}
