package com.jootaanim.percentcalc

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.util.Locale

/** 한 계산 모드에 들어 있는 입력값과 옵션 상태. */
class InputState(
    val fields: MutableMap<String, String> = LinkedHashMap(),
    var extraOn: Boolean = false,
    var reverseVat: Boolean = true,
)

class MainActivity : AppCompatActivity() {

    internal lateinit var store: CalcStore

    /** 0 계산 · 1 기록 · 2 더보기 */
    internal var tab: Int = TAB_CALC

    /** 문의하기 · 앱 정보 화면이 열려 있는지 */
    internal var infoOpen: Boolean = false

    internal var mode: CalcMode = CalcMode.DISCOUNT
    internal val modeStates = LinkedHashMap<CalcMode, InputState>()
    internal var decimals: Int = PercentLogic.DEFAULT_DECIMALS
    internal var history: MutableList<HistoryItem> = mutableListOf()
    internal var lastOutcome: CalcOutcome = CalcOutcome.Empty

    internal lateinit var root: LinearLayout
    internal lateinit var pageHost: FrameLayout
    internal lateinit var bannerSlot: FrameLayout
    internal lateinit var bannerAdContainer: FrameLayout
    internal lateinit var tabBar: LinearLayout
    internal var bannerAdView: AdView? = null
    internal val tabViews = ArrayList<TextView>()
    internal var resultContainer: LinearLayout? = null
    internal var pageScroll: ScrollView? = null

    // 인앱 결제: 광고 제거 (remove_ads, 1회성 영구 · v1.0.1)
    internal lateinit var billing: BillingManager
    internal var adsRemoved = false
    internal var removeAdsCard: LinearLayout? = null
    internal var removeAdsBadge: TextView? = null
    internal var removeAdsSub: TextView? = null
    internal var removeAdsPriceBtn: TextView? = null
    internal var removeAdsRestoreBtn: TextView? = null
    internal var removeAdsPlayNote: TextView? = null
    internal var removeAdsStatus: TextView? = null

    /** 상태 복원 중 TextWatcher 가 값을 덮어쓰지 않도록 잠그는 깃발. */
    internal var suppressWatchers: Boolean = false

    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            if (infoOpen) {
                closeInfo()
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    /** 앱 언어 설정을 attachBaseContext 단계에서 바로 적용한다. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(wrapLanguage(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // 저장된 테마 설정을 화면을 만들기 전에 적용한다.
        applySavedTheme()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        store = CalcStore(this)
        adsRemoved = AdFreeStore.isAdFree(this)
        billing = BillingManager(this, object : BillingManager.Listener {
            override fun onBillingStateChanged(state: BillingManager.State) {
                this@MainActivity.onBillingStateChanged(state)
            }
        })
        decimals = store.decimals
        history = store.history()

        savedInstanceState?.let { st ->
            tab = st.getInt("tab", TAB_CALC).coerceIn(TAB_CALC, TAB_MORE)
            infoOpen = st.getBoolean("infoOpen", false)
            mode = CalcMode.fromKey(st.getString("mode"))
            st.getBundle("states")?.let { b ->
                for (cm in CalcMode.values()) {
                    val sb = b.getBundle(cm.key) ?: continue
                    val input = InputState()
                    for (k in sb.keySet()) {
                        if (k == KEY_EXTRA_ON || k == KEY_REVERSE_VAT) continue
                        input.fields[k] = sb.getString(k) ?: ""
                    }
                    input.extraOn = sb.getBoolean(KEY_EXTRA_ON, false)
                    input.reverseVat = sb.getBoolean(KEY_REVERSE_VAT, true)
                    modeStates[cm] = input
                }
            }
        }

        setContentView(buildRoot())
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            root.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isNight()
            isAppearanceLightNavigationBars = !isNight()
        }
        onBackPressedDispatcher.addCallback(this, backCallback)

        render()
        setupBanner()
        if (billingEnabled()) billing.start()
    }

    /** 스토어용 빌드는 true, 광고 없는 개인용 빌드는 false로 두어 결제 UI를 분리한다. */
    internal fun billingEnabled(): Boolean = resources.getBoolean(R.bool.billing_enabled)

    override fun onResume() {
        super.onResume()
        bannerAdView?.resume()
        // 앱으로 돌아올 때마다 Play 구매 내역을 다시 확인해 기기 변경·재설치 구매를 자동 복원한다.
        if (::billing.isInitialized && billingEnabled()) billing.onResume()
    }

    override fun onPause() {
        bannerAdView?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        bannerAdView?.destroy()
        bannerAdView = null
        if (::billing.isInitialized) billing.destroy()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tab", tab)
        outState.putBoolean("infoOpen", infoOpen)
        outState.putString("mode", mode.key)
        val states = Bundle()
        for ((cm, st) in modeStates) {
            val b = Bundle()
            for ((k, v) in st.fields) b.putString(k, v)
            b.putBoolean(KEY_EXTRA_ON, st.extraOn)
            b.putBoolean(KEY_REVERSE_VAT, st.reverseVat)
            states.putBundle(cm.key, b)
        }
        outState.putBundle("states", states)
    }

    // ───────────────────────── 상태·화면 갱신 ─────────────────────────

    internal fun stateOf(m: CalcMode): InputState = modeStates.getOrPut(m) { InputState() }

    internal fun field(m: CalcMode, key: String): String = stateOf(m).fields[key] ?: ""

    internal fun setField(m: CalcMode, key: String, value: String) {
        stateOf(m).fields[key] = value
        if (m == mode) recalculate()
    }

    internal fun computeOutcome(): CalcOutcome {
        val st = stateOf(mode)
        return when (mode) {
            CalcMode.DISCOUNT -> PercentLogic.discount(
                field(mode, FIELD_ORIGINAL),
                field(mode, FIELD_PERCENT),
                if (st.extraOn) field(mode, FIELD_EXTRA) else null,
            )
            CalcMode.RATIO -> PercentLogic.ratio(field(mode, FIELD_A), field(mode, FIELD_B))
            CalcMode.CHANGE -> PercentLogic.change(field(mode, FIELD_A), field(mode, FIELD_B))
            CalcMode.X_OF_Y -> PercentLogic.xOfY(field(mode, FIELD_PERCENT), field(mode, FIELD_BASE))
            CalcMode.REVERSE -> PercentLogic.reverse(field(mode, FIELD_FINAL), field(mode, FIELD_PERCENT), st.reverseVat)
            CalcMode.BREAKEVEN -> PercentLogic.breakeven(field(mode, FIELD_LOSS))
        }
    }

    /** 입력이 바뀔 때마다 결과 카드만 다시 그린다(포커스 유지). */
    internal fun recalculate() {
        lastOutcome = computeOutcome()
        val container = resultContainer ?: return
        fillResultCard(container, lastOutcome)
    }

    internal fun render() {
        if (!::pageHost.isInitialized) return
        resultContainer = null
        removeAdsCard = null
        removeAdsBadge = null
        removeAdsSub = null
        removeAdsPriceBtn = null
        removeAdsRestoreBtn = null
        removeAdsPlayNote = null
        removeAdsStatus = null
        pageHost.removeAllViews()
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            tag = "page_scroll"
            setPadding(0, 0, 0, dp(8f))
        }
        val content: View = when {
            infoOpen -> buildInfoScreen()
            tab == TAB_CALC -> buildCalcScreen()
            tab == TAB_HISTORY -> buildHistoryScreen()
            else -> buildMoreScreen()
        }
        scroll.addView(content, FrameLayout.LayoutParams(MATCH, WRAP))
        pageHost.addView(scroll, FrameLayout.LayoutParams(MATCH, MATCH))
        pageScroll = scroll
        updateTabBar()
        backCallback.isEnabled = infoOpen
    }

    private fun updateTabBar() {
        for ((i, v) in tabViews.withIndex()) {
            val selected = !infoOpen && i == tab
            v.setTextColor(col(if (selected) R.color.accent else R.color.text_secondary))
            v.background = rounded(col(if (selected) R.color.accent_soft else R.color.card), 15f)
        }
    }

    internal fun selectTab(index: Int) {
        val target = index.coerceIn(TAB_CALC, TAB_MORE)
        val changed = tab != target || infoOpen
        tab = target
        infoOpen = false
        if (!changed) return
        if (target == TAB_HISTORY) history = store.history()
        render()
        pageScroll?.scrollTo(0, 0)
    }

    internal fun selectMode(m: CalcMode) {
        if (mode == m) return
        mode = m
        render()
        pageScroll?.scrollTo(0, 0)
    }

    internal fun selectDecimals(d: Int) {
        if (decimals == d || d !in PercentLogic.DECIMAL_OPTIONS) return
        decimals = d
        store.decimals = d
        render()
    }

    internal fun selectReverseType(isVat: Boolean) {
        val st = stateOf(CalcMode.REVERSE)
        if (st.reverseVat == isVat) return
        st.reverseVat = isVat
        render()
    }

    internal fun setExtraDiscount(enabled: Boolean) {
        val st = stateOf(CalcMode.DISCOUNT)
        if (st.extraOn == enabled) return
        st.extraOn = enabled
        render()
    }

    /** 빠른 선택 칩 — 현재 모드의 퍼센트 입력 칸을 그 값으로 바꾼다. */
    internal fun applyPreset(percentValue: String) {
        val key = when (mode) {
            CalcMode.DISCOUNT, CalcMode.X_OF_Y, CalcMode.REVERSE -> FIELD_PERCENT
            CalcMode.BREAKEVEN -> FIELD_LOSS
            else -> return
        }
        setInputViaUi(key, percentValue)
    }

    /** 화면의 입력 칸을 직접 고쳐 TextWatcher → 실시간 재계산 경로를 그대로 탄다. */
    internal fun setInputViaUi(key: String, value: String) {
        val et = findTag(window.decorView, "input_$key") as? EditText
        if (et != null) {
            et.setText(value)
            et.setSelection(et.text.length)
        } else {
            stateOf(mode).fields[key] = value
            recalculate()
        }
    }

    internal fun findTag(rootView: View, tag: String): View? {
        if (rootView.tag == tag) return rootView
        if (rootView is ViewGroup) {
            for (i in 0 until rootView.childCount) {
                findTag(rootView.getChildAt(i), tag)?.let { return it }
            }
        }
        return null
    }

    // ───────────────────────── 복사·기록 저장 ─────────────────────────

    internal fun copyCurrentResult() {
        val outcome = lastOutcome
        if (!outcome.isOk) {
            snackbar(getString(R.string.snack_nothing_to_copy))
            return
        }
        copyToClipboard("percent-result", copyTextOf(outcome))
        snackbar(getString(R.string.snack_copied))
    }

    internal fun copyToClipboard(label: String, text: String) {
        try {
            val cm = getSystemService(ClipboardManager::class.java)
            cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        } catch (_: Throwable) {
            // 클립보드 접근이 막힌 환경에서도 앱은 계속 동작한다.
        }
    }

    internal fun saveCurrentToHistory() {
        val outcome = lastOutcome
        if (!outcome.isOk) {
            snackbar(getString(R.string.snack_nothing_to_save))
            return
        }
        val st = stateOf(mode)
        val item = HistoryItem(
            id = nextHistoryId(),
            mode = mode.key,
            fields = LinkedHashMap(st.fields),
            extraOn = st.extraOn,
            reverseVat = st.reverseVat,
            title = modeTitle(),
            expression = expressionText(outcome),
            result = headlineText(outcome),
            note = noteText(outcome),
            createdAt = System.currentTimeMillis(),
        )
        history = store.addHistory(item).toMutableList()
        snackbar(getString(R.string.snack_saved))
    }

    private fun nextHistoryId(): Long {
        val now = System.currentTimeMillis()
        val maxExisting = history.maxOfOrNull { it.id } ?: 0L
        return maxOf(now, maxExisting + 1)
    }

    internal fun modeTitle(): String = getString(modeTitleRes(mode))

    // ───────────────────────── 기록 화면 동작 ─────────────────────────

    internal fun loadHistoryItem(item: HistoryItem) {
        val m = CalcMode.fromKey(item.mode)
        val st = stateOf(m)
        st.fields.clear()
        st.fields.putAll(item.fields)
        if (m == CalcMode.DISCOUNT) st.extraOn = item.extraOn
        if (m == CalcMode.REVERSE) st.reverseVat = item.reverseVat
        mode = m
        tab = TAB_CALC
        infoOpen = false
        render()
        pageScroll?.scrollTo(0, 0)
        snackbar(getString(R.string.snack_history_loaded))
    }

    internal fun deleteHistoryAt(index: Int) {
        val item = history.getOrNull(index) ?: return
        history = store.removeHistory(item.id).toMutableList()
        render()
        snackbar(getString(R.string.snack_history_deleted))
    }

    internal fun confirmClearHistory() {
        if (history.isEmpty()) return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_clear_history_title)
            .setMessage(getString(R.string.dialog_clear_history_msg, history.size))
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                store.clearHistory()
                history = store.history()
                render()
                snackbar(getString(R.string.snack_history_cleared))
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    // ───────────────────────── 정보 화면 · 링크 ─────────────────────────

    internal fun openInfo() {
        if (infoOpen) return
        infoOpen = true
        render()
        pageScroll?.scrollTo(0, 0)
    }

    internal fun closeInfo() {
        if (!infoOpen) return
        infoOpen = false
        render()
        pageScroll?.scrollTo(0, 0)
    }

    internal fun openEmail() {
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + getString(R.string.info_email_value)))
            startActivity(intent)
        } catch (_: Throwable) {
            snackbar(getString(R.string.toast_no_email_app))
        }
    }

    internal fun copyEmail() {
        copyToClipboard("email", getString(R.string.info_email_value))
        snackbar(getString(R.string.snack_email_copied))
    }

    internal fun openUrl(url: String) {
        val uri = Uri.parse(url)
        try {
            CustomTabsIntent.Builder().build().launchUrl(this, uri)
        } catch (_: Throwable) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Throwable) {
                snackbar(getString(R.string.toast_cant_open_browser))
            }
        }
    }

    internal fun openPrivacyPolicy() = openUrl(getString(R.string.privacy_policy_url))

    internal fun openContactPage() = openUrl(getString(R.string.contact_url))

    // ───────────────────────── 언어 · 테마 ─────────────────────────

    internal fun currentLanguageTag(): String = store.languageTag

    internal fun showLanguageDialog() {
        val tags = LANGUAGE_TAGS
        val labels = arrayOf(
            getString(R.string.language_system),
            "한국어", "English", "日本語", "繁體中文", "Español",
            "Português (Brasil)", "Deutsch", "Français", "Bahasa Indonesia", "Tiếng Việt",
        )
        val current = currentLanguageTag()
        val checked = tags.indexOf(current).let { if (it < 0) 0 else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_language_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                if (tags[which] != current) applyLanguage(tags[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    /** 앱 언어를 저장하고 화면을 다시 만든다. 빈 문자열이면 시스템 기본. */
    internal fun applyLanguage(tag: String) {
        store.languageTag = tag
        try {
            recreate()
        } catch (_: Throwable) {
            // 테스트 환경 등에서 recreate 가 지원되지 않아도 저장은 끝났다.
        }
    }

    /** 라이트/다크/시스템 테마를 저장하고 적용한다. */
    internal fun applyThemeChoice(choice: String) {
        val normalized = when (choice) {
            CalcStore.THEME_LIGHT, CalcStore.THEME_DARK -> choice
            else -> CalcStore.THEME_SYSTEM
        }
        if (store.themeMode == normalized) return
        store.themeMode = normalized
        val night = when (normalized) {
            CalcStore.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            CalcStore.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        try {
            if (AppCompatDelegate.getDefaultNightMode() != night) AppCompatDelegate.setDefaultNightMode(night)
        } catch (_: Throwable) {
        }
        try {
            recreate()
        } catch (_: Throwable) {
        }
    }

    private fun applySavedTheme() {
        val t = getSharedPreferences(CalcStore.PREFS_NAME, MODE_PRIVATE)
            .getString(CalcStore.KEY_THEME, CalcStore.THEME_SYSTEM) ?: CalcStore.THEME_SYSTEM
        val night = when (t) {
            CalcStore.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            CalcStore.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        try {
            AppCompatDelegate.setDefaultNightMode(night)
        } catch (_: Throwable) {
        }
    }

    // ───────────────────────── 알림 ─────────────────────────

    internal fun snackbar(message: String) {
        try {
            Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show()
        } catch (_: Throwable) {
            try {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            } catch (_: Throwable) {
            }
        }
    }

    // ───────────────────────── 하단 광고 (Google AdMob) ─────────────────────────

    private fun setupBanner() {
        // 광고 제거를 구매했으면(오프라인 캐시 포함) 배너를 새로 불러오지 않고 슬롯을 접는다.
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            adsRemoved = true
            bannerSlot.visibility = View.GONE
            return
        }
        if (isTestEnvironment()) return
        try {
            MobileAds.initialize(this) {}
            val widthDp = resources.configuration.screenWidthDp
            val adView = AdView(this).apply {
                adUnitId = getString(R.string.admob_banner_unit_id)
                setAdSize(
                    if (widthDp > 0) AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this@MainActivity, widthDp)
                    else AdSize.BANNER
                )
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        // 로드가 끝나는 사이에 광고 제거를 구매했을 수 있다 — 다시 보이지 않게 차단한다.
                        if (adsRemoved || AdFreeStore.isAdFree(this@MainActivity)) {
                            bannerSlot.visibility = View.GONE
                            return
                        }
                        // 배너 슬롯은 본문 아래 전용 줄을 차지한다 — 본문을 가리지 않고 그만큼 본문이 줄어든다.
                        bannerSlot.visibility = View.VISIBLE
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        // 로드 실패·광고 없음 상태에서는 슬롯을 접어(높이 0) 빈 공간을 남기지 않는다.
                        bannerSlot.visibility = View.GONE
                    }
                }
            }
            bannerAdContainer.addView(
                adView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { gravity = Gravity.CENTER }
            )
            bannerAdView = adView
            adView.loadAd(AdRequest.Builder().build())
        } catch (_: Throwable) {
            bannerSlot.visibility = View.GONE
        }
    }

    /** Robolectric 같은 테스트 환경인지 — 테스트에서는 광고 SDK를 초기화하지 않는다. */
    private fun isTestEnvironment(): Boolean =
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            Build.MODEL.contains("robolectric", ignoreCase = true)

    // ───────────────────────── 인앱 결제: 광고 제거 (remove_ads) ─────────────────────────

    /** 더보기 화면 '광고 제거' 가격 버튼 — Play 결제 화면을 연다. */
    internal fun requestRemoveAdsPurchase() {
        if (::billing.isInitialized) billing.buy(this)
    }

    /** 더보기 화면 '구매 복원' 버튼 — Play 구매 내역을 다시 조회한다. */
    internal fun requestRemoveAdsRestore() {
        if (::billing.isInitialized) billing.restore()
    }

    /** BillingManager 상태가 바뀔 때마다 호출 — 구매 즉시 배너를 숨기고 더보기 화면의 결제 카드를 갱신한다. */
    internal fun onBillingStateChanged(state: BillingManager.State) {
        if (state.adFree && !adsRemoved) {
            hideBannerForAdFree()
        } else if (!state.adFree && adsRemoved) {
            // 환불·취소로 Play 구매 내역이 사라진 것이 확인된 경우 — 광고를 다시 불러온다.
            adsRemoved = false
            if (bannerAdView == null) setupBanner()
        }
        renderRemoveAdsCard()
        if (state.status == BillingManager.Status.PURCHASED) {
            try {
                Toast.makeText(this, getString(R.string.remove_ads_status_purchased), Toast.LENGTH_SHORT).show()
            } catch (_: Throwable) {
            }
        }
    }

    /** 광고 제거 구매가 확인되면 배너 영역을 즉시 숨기고 다시 로드되지 않게 막는다. */
    private fun hideBannerForAdFree() {
        adsRemoved = true
        bannerSlot.visibility = View.GONE
        val ad = bannerAdView
        if (ad != null) {
            try {
                ad.destroy()
            } catch (_: Throwable) {
                // 이미 해제된 AdView 정리는 실패해도 화면을 막지 않는다.
            }
        }
        bannerAdView = null
        try {
            bannerAdContainer.removeAllViews()
        } catch (_: Throwable) {
            // 배너 뷰 정리 실패가 화면을 막지 않는다.
        }
    }

    /** 더보기 화면의 '광고 제거' 카드 상태를 갱신한다 — 구매 전에는 가격 버튼+구매 복원, 구매 후에는 완료 배지. */
    internal fun renderRemoveAdsCard() {
        val card = removeAdsCard ?: return
        if (!billingEnabled() || !::billing.isInitialized) {
            card.visibility = View.GONE
            return
        }
        val st = billing.state
        val price = st.priceText.ifBlank { AdFreeStore.DEFAULT_PRICE }
        removeAdsBadge?.visibility = if (st.adFree) View.VISIBLE else View.GONE
        removeAdsSub?.text = getString(if (st.adFree) R.string.remove_ads_done_sub else R.string.remove_ads_sub)
        removeAdsPriceBtn?.apply {
            visibility = if (st.adFree) View.GONE else View.VISIBLE
            text = getString(R.string.remove_ads_button, price)
            val enabled = st.status != BillingManager.Status.PURCHASING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        removeAdsRestoreBtn?.apply {
            val enabled = st.status != BillingManager.Status.PURCHASING && st.status != BillingManager.Status.CONNECTING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        val msg = removeAdsStatusMessage(st)
        removeAdsStatus?.apply {
            visibility = if (msg == null) View.GONE else View.VISIBLE
            text = msg ?: ""
            setTextColor(col(when (st.status) {
                BillingManager.Status.PURCHASED,
                BillingManager.Status.RESTORED,
                BillingManager.Status.CONNECTED -> R.color.accent
                BillingManager.Status.CANCELED,
                BillingManager.Status.RESTORE_EMPTY,
                BillingManager.Status.UNAVAILABLE -> R.color.text_secondary
                BillingManager.Status.FAILED,
                BillingManager.Status.PRODUCT_UNAVAILABLE -> R.color.up
                else -> R.color.accent_deep
            }))
        }
    }

    private fun removeAdsStatusMessage(st: BillingManager.State): String? = when (st.status) {
        BillingManager.Status.IDLE -> null
        BillingManager.Status.CONNECTING -> getString(R.string.remove_ads_status_connecting)
        BillingManager.Status.CONNECTED -> getString(R.string.remove_ads_status_connected)
        BillingManager.Status.UNAVAILABLE -> getString(R.string.remove_ads_status_unavailable)
        BillingManager.Status.PRODUCT_UNAVAILABLE -> getString(R.string.remove_ads_status_product_unavailable)
        BillingManager.Status.PURCHASING -> getString(R.string.remove_ads_status_purchasing)
        BillingManager.Status.PENDING -> getString(R.string.remove_ads_status_pending)
        BillingManager.Status.PURCHASED -> getString(R.string.remove_ads_status_purchased)
        BillingManager.Status.RESTORED -> getString(R.string.remove_ads_status_restored)
        BillingManager.Status.RESTORE_EMPTY -> getString(R.string.remove_ads_status_restore_empty)
        BillingManager.Status.CANCELED -> getString(R.string.remove_ads_status_canceled)
        BillingManager.Status.FAILED -> getString(R.string.remove_ads_status_failed)
        BillingManager.Status.ALREADY_OWNED -> getString(R.string.remove_ads_status_already_owned)
    }

    // ───────────────────────── 기본 레이아웃 ─────────────────────────

    private fun buildRoot(): View {
        // 세로 3단 구조 — [본문(weight 1)] / [배너 슬롯] / [하단 탭바]
        // 각자 전용 줄을 차지하므로 배너가 떠 있거나 닫혀도(GONE) 본문·버튼을 가리지 않는다.
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(col(R.color.ground))
            tag = "root_column"
        }

        // 1) 본문 — 남는 높이 전부. 배너가 뜨면 그 높이만큼 줄어든다.
        pageHost = FrameLayout(this).apply { tag = "page_host" }
        root.addView(pageHost, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

        // 2) AdMob 적응형 배너 슬롯 — 로드 전·실패 시 GONE(높이 0). 위쪽에 얇은 1dp 구분선.
        bannerSlot = FrameLayout(this).apply {
            visibility = View.GONE
            setBackgroundColor(col(R.color.card))
            tag = "banner_slot"
        }
        root.addView(bannerSlot, LinearLayout.LayoutParams(MATCH, WRAP))

        val topLine = View(this).apply {
            setBackgroundColor(col(R.color.divider))
            tag = "banner_top_line"
        }
        bannerSlot.addView(topLine, FrameLayout.LayoutParams(MATCH, dp(1f)).apply { gravity = Gravity.TOP })

        bannerAdContainer = FrameLayout(this).apply {
            setPadding(0, dp(4f), 0, dp(2f))
            tag = "banner_ad_container"
        }
        bannerSlot.addView(
            bannerAdContainer,
            FrameLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(1f) }
        )

        // 3) 하단 탭 내비게이션 — 본문·배너 아래 전용 줄.
        tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(col(R.color.card), 21f)
            elevation = dp(10f).toFloat()
            clipToOutline = true
            setPadding(dp(6f), 0, dp(6f), 0)
            tag = "tab_bar"
        }
        root.addView(
            tabBar,
            LinearLayout.LayoutParams(MATCH, dp(56f)).apply {
                setMargins(dp(16f), dp(6f), dp(16f), dp(10f))
            }
        )

        val entries = listOf(
            Triple(R.string.tab_calc, "tab_calc", 0),
            Triple(R.string.tab_history, "tab_history", 1),
            Triple(R.string.tab_more, "tab_more", 2),
        )
        for (entry in entries) {
            val tv = TextView(this).apply {
                text = getString(entry.first)
                gravity = Gravity.CENTER
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15f)
                typeface = boldTypeface()
                includeFontPadding = false
                isClickable = true
                isFocusable = true
                tag = entry.second
                layoutParams = LinearLayout.LayoutParams(0, dp(44f), 1f).apply {
                    topMargin = dp(6f)
                    bottomMargin = dp(6f)
                }
                setOnClickListener { selectTab(entry.third) }
            }
            tabViews.add(tv)
            tabBar.addView(tv)
        }
        return root
    }

    companion object {
        /** 저장된 앱 언어 설정이 있으면 그 로케일로 리소스를 감싼다. */
        fun wrapLanguage(base: Context): Context {
            val tag = base.getSharedPreferences(CalcStore.PREFS_NAME, Context.MODE_PRIVATE)
                .getString(CalcStore.KEY_LANGUAGE, "") ?: ""
            if (tag.isEmpty()) return base
            val locale = Locale.forLanguageTag(tag)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            return base.createConfigurationContext(config)
        }
    }
}
