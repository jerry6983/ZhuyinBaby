package com.jerry.zhuyinbaby

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** 學習紀錄和設定，只存在這台裝置 */
class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("baby", Context.MODE_PRIVATE)
    private val levels = mutableStateMapOf<Int, Int>().apply { Bank.all.forEach { put(it.n, p.getInt("lv${it.n}", 0)) } }

    fun level(z: Zy): Int = levels[z.n] ?: 0
    fun last(z: Zy): Long = p.getLong("t${z.n}", 0)
    val learned: Int get() = levels.values.count { it > 0 }

    private fun set(z: Zy, lv: Int) {
        levels[z.n] = lv
        p.edit().putInt("lv${z.n}", lv).putLong("t${z.n}", System.currentTimeMillis()).apply()
    }

    fun markLearned(z: Zy) = set(z, maxOf(1, level(z)))

    /** 第一次就選對才加分；選錯退一級，但學過的不會變回沒學過 */
    fun answered(z: Zy, firstTry: Boolean) {
        val lv = level(z)
        if (lv > 0) set(z, if (firstTry) minOf(Planner.MAX, lv + 1) else maxOf(1, lv - 1))
    }

    var music by mutableStateOf(p.getBoolean("music", true))
        private set

    fun toggleMusic() { music = !music; p.edit().putBoolean("music", music).apply() }

    /** 每次可以玩幾分鐘，0 是不限 */
    var limit by mutableIntStateOf(p.getInt("limit", 10))
        private set

    fun changeLimit(m: Int) { limit = m; p.edit().putInt("limit", m).apply() }

    private var usedMs by mutableLongStateOf(p.getLong("used", 0))

    /** 休息超過一小時就重新計時 */
    fun freshen(now: Long = System.currentTimeMillis()) {
        if (now - p.getLong("lastTick", 0) > 60 * 60_000L) wake()
    }

    fun tick(ms: Long) {
        usedMs += ms
        p.edit().putLong("used", usedMs).putLong("lastTick", System.currentTimeMillis()).apply()
    }

    val timeUp: Boolean get() = limit > 0 && usedMs >= limit * 60_000L

    fun wake() { usedMs = 0; p.edit().putLong("used", 0).apply() }

    fun reset() {
        val e = p.edit()
        Bank.all.forEach { levels[it.n] = 0; e.remove("lv${it.n}").remove("t${it.n}") }
        e.apply()
    }
}
