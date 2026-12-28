package com.jootaanim.percentcalc

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/** 저장한 계산 기록 한 건. */
data class HistoryItem(
    val id: Long,
    val mode: String,
    val fields: Map<String, String>,
    val extraOn: Boolean,
    val reverseVat: Boolean,
    val title: String,
    val expression: String,
    val result: String,
    val note: String,
    val createdAt: Long,
)

/** 계산 기록(최대 100건)·언어·테마·소수점 자릿수를 기기 안 SharedPreferences에만 저장한다. */
class CalcStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ── 설정 ──

    var decimals: Int
        get() = prefs.getInt(KEY_DECIMALS, PercentLogic.DEFAULT_DECIMALS)
            .takeIf { it in PercentLogic.DECIMAL_OPTIONS } ?: PercentLogic.DEFAULT_DECIMALS
        set(value) {
            val v = if (value in PercentLogic.DECIMAL_OPTIONS) value else PercentLogic.DEFAULT_DECIMALS
            prefs.edit().putInt(KEY_DECIMALS, v).commit()
        }

    var languageTag: String
        get() = prefs.getString(KEY_LANGUAGE, "") ?: ""
        set(value) {
            val e = prefs.edit()
            if (value.isEmpty()) e.remove(KEY_LANGUAGE) else e.putString(KEY_LANGUAGE, value)
            e.commit()
        }

    var themeMode: String
        get() = prefs.getString(KEY_THEME, THEME_SYSTEM)
            ?.takeIf { it == THEME_SYSTEM || it == THEME_LIGHT || it == THEME_DARK } ?: THEME_SYSTEM
        set(value) {
            prefs.edit().putString(KEY_THEME, value).commit()
        }

    // ── 기록 ──

    fun history(): MutableList<HistoryItem> {
        val raw = prefs.getString(KEY_HISTORY, "[]") ?: "[]"
        return try {
            fromJson(raw).toMutableList()
        } catch (_: Throwable) {
            mutableListOf()
        }
    }

    /** 새 기록을 맨 앞에 넣고, 100건을 넘으면 가장 오래된 기록부터 지운다. */
    fun addHistory(item: HistoryItem): List<HistoryItem> {
        val list = history()
        list.removeAll { it.id == item.id }
        list.add(0, item)
        while (list.size > MAX_HISTORY) list.removeAt(list.size - 1)
        save(list)
        return list
    }

    fun removeHistory(id: Long): List<HistoryItem> {
        val list = history()
        list.removeAll { it.id == id }
        save(list)
        return list
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).commit()
    }

    private fun save(list: List<HistoryItem>) {
        prefs.edit().putString(KEY_HISTORY, toJson(list)).commit()
    }

    companion object {
        const val PREFS_NAME = "percent_calc_prefs"
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
        const val KEY_DECIMALS = "decimals"
        const val KEY_HISTORY = "history_json"
        const val MAX_HISTORY = 100

        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        fun toJson(list: List<HistoryItem>): String {
            val arr = JSONArray()
            for (it in list) {
                val o = JSONObject()
                o.put("id", it.id)
                o.put("mode", it.mode)
                val f = JSONObject()
                for ((k, v) in it.fields) f.put(k, v)
                o.put("fields", f)
                o.put("extraOn", it.extraOn)
                o.put("reverseVat", it.reverseVat)
                o.put("title", it.title)
                o.put("expression", it.expression)
                o.put("result", it.result)
                o.put("note", it.note)
                o.put("createdAt", it.createdAt)
                arr.put(o)
            }
            return arr.toString()
        }

        fun fromJson(raw: String): List<HistoryItem> {
            val arr = JSONArray(raw)
            val out = ArrayList<HistoryItem>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val fields = LinkedHashMap<String, String>()
                val f = o.optJSONObject("fields")
                if (f != null) {
                    val keys = f.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        fields[k] = f.optString(k, "")
                    }
                }
                val id = o.optLong("id", 0L)
                val mode = o.optString("mode", CalcMode.DISCOUNT.key)
                val title = o.optString("title", "")
                val expression = o.optString("expression", "")
                val result = o.optString("result", "")
                if (result.isBlank() && expression.isBlank()) continue
                out.add(
                    HistoryItem(
                        id = id,
                        mode = mode,
                        fields = fields,
                        extraOn = o.optBoolean("extraOn", false),
                        reverseVat = o.optBoolean("reverseVat", true),
                        title = title,
                        expression = expression,
                        result = result,
                        note = o.optString("note", ""),
                        createdAt = o.optLong("createdAt", 0L),
                    )
                )
            }
            return out
        }
    }
}
