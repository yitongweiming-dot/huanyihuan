package com.xinjing.kit

import android.content.Context

/**
 * 完全可选的本地统计：默认关闭，只存在本机，随时可清空。
 * 只记「哪个方法对我有用」，不记时间、不记内容、不上传。
 */
class KitStats(private val ctx: Context) {

    private val sp = ctx.getSharedPreferences("kit_stats", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = sp.getBoolean("on", false)
        set(v) = sp.edit().putBoolean("on", v).apply()

    fun mark(toolId: String, verdict: String) {
        if (!enabled) return
        val key = "t_" + toolId + "_" + verdict
        sp.edit().putInt(key, sp.getInt(key, 0) + 1).apply()
        sp.edit().putLong("last_" + toolId, System.currentTimeMillis()).apply()
    }

    fun count(toolId: String, verdict: String): Int = sp.getInt("t_" + toolId + "_" + verdict, 0)

    /** 有过任何一次完成记录？没有的话首页不显示「我的工具箱」。 */
    fun hasData(): Boolean = Kit.tools.any { t ->
        count(t.id, "good") + count(t.id, "mid") + count(t.id, "bad") > 0
    }

    /** 最近用过的动作 id（只存 id，不存内容，跟统计开关无关）。 */
    fun pushRecent(toolId: String) {
        val old = recentList().filter { it != toolId }
        sp.edit().putString("recent", (listOf(toolId) + old).take(3).joinToString(",")).apply()
    }

    fun recentList(): List<String> =
        sp.getString("recent", "")?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

    /** 返回（工具 id, 好一些次数, 总次数），按好一些的比例排序 */
    fun ranking(): List<Triple<String, Int, Int>> {
        return Kit.tools.mapNotNull { t ->
            val good = count(t.id, "good")
            val mid = count(t.id, "mid")
            val bad = count(t.id, "bad")
            val total = good + mid + bad
            if (total == 0) null else Triple(t.id, good, total)
        }.sortedByDescending { if (it.third == 0) 0.0 else it.second.toDouble() / it.third }
    }

    fun clear() {
        sp.edit().clear().apply()
    }
}
