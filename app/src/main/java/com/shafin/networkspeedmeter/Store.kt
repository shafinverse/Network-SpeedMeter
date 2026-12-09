package com.shafin.networkspeedmeter

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

object Store {
    private fun p(c: Context) = c.getSharedPreferences("nsm", 0)
    fun day(t: Long = System.currentTimeMillis()): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(t))
    fun stamp(t: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(t))

    /** [wifiBytes, mobileBytes] for a day key. Uses the "w2_" prefix so old wrong counts are ignored. */
    fun usage(c: Context, d: String): LongArray {
        val s = p(c).getString("w2_$d", "0,0")!!.split(",")
        return longArrayOf(s[0].toLong(), s[1].toLong())
    }
    /** Overwrites a day's totals with the system's own numbers. */
    fun setUsage(c: Context, d: String, wifi: Long, mobile: Long) {
        p(c).edit().putString("w2_$d", "$wifi,$mobile").apply()
    }
    fun tests(c: Context): List<JSONObject> {
        val a = JSONArray(p(c).getString("tests", "[]")); val min = System.currentTimeMillis() - 30L * 86400000
        return (0 until a.length()).map { a.getJSONObject(it) }.filter { it.getLong("ts") >= min }
    }
    fun addTest(c: Context, o: JSONObject) {
        val a = JSONArray(); (tests(c) + o).forEach { a.put(it) }
        p(c).edit().putString("tests", a.toString()).apply()
    }
    fun clearAll(c: Context) = p(c).edit().clear().apply()
    fun size(b: Long): String = when {
        b >= 1e9 -> String.format(Locale.US, "%.2f GB", b / 1e9)
        b >= 1e7 -> String.format(Locale.US, "%.0f MB", b / 1e6)
        else -> String.format(Locale.US, "%.1f MB", b / 1e6)
    }
}
