package com.jerry.zhuyinbaby

import kotlin.random.Random

/** 一個注音：n 是 1..37，對應 voice/aNN（單獨唸）、voice/bNN（例詞）、drawable/wNN（圖片） */
data class Zy(val n: Int, val s: String, val word: String)

object Bank {
    val all: List<Zy> = listOf(
        "ㄅ" to "爸爸", "ㄆ" to "葡萄", "ㄇ" to "貓咪", "ㄈ" to "飛機", "ㄉ" to "大象", "ㄊ" to "兔子", "ㄋ" to "牛奶", "ㄌ" to "老虎",
        "ㄍ" to "鴿子", "ㄎ" to "咖啡", "ㄏ" to "河馬", "ㄐ" to "小雞", "ㄑ" to "氣球", "ㄒ" to "西瓜",
        "ㄓ" to "蜘蛛", "ㄔ" to "車子", "ㄕ" to "獅子", "ㄖ" to "熱狗", "ㄗ" to "嘴巴", "ㄘ" to "草莓", "ㄙ" to "雨傘",
        "ㄧ" to "衣服", "ㄨ" to "烏龜", "ㄩ" to "小魚",
        "ㄚ" to "阿公", "ㄛ" to "公雞喔喔叫", "ㄜ" to "天鵝", "ㄝ" to "椰子", "ㄞ" to "愛心", "ㄟ" to "杯子", "ㄠ" to "書包", "ㄡ" to "海鷗",
        "ㄢ" to "飯", "ㄣ" to "門", "ㄤ" to "小羊", "ㄥ" to "燈", "ㄦ" to "耳朵",
    ).mapIndexed { i, (s, w) -> Zy(i + 1, s, w) }

    private val byS = all.associateBy { it.s }
    fun of(s: Char): Zy = byS.getValue(s.toString())

    /** 教學順序：好發音、長得不像的先教，捲舌音和鼻音韻母最後 */
    val order: List<Zy> = "ㄅㄇㄚㄧㄨㄉㄏㄠㄋㄊㄆㄌㄍㄞㄩㄈㄎㄡㄟㄜㄐㄒㄢㄛㄑㄤㄝㄣㄥㄦㄓㄔㄕㄖㄗㄘㄙ".map { of(it) }

    /** 聲音或樣子容易搞混的，不會同時當選項 */
    private val alike = listOf(
        "ㄅㄆ", "ㄉㄊ", "ㄋㄌ", "ㄍㄎ", "ㄈㄏ", "ㄐㄑㄒ", "ㄓㄗ", "ㄔㄘ", "ㄕㄙ", "ㄓㄔㄕㄖ", "ㄗㄘㄙ", "ㄌㄖ", "ㄐㄓㄗ", "ㄑㄔㄘ", "ㄒㄕㄙ",
        "ㄧㄩ", "ㄛㄜㄡ", "ㄜㄝ", "ㄝㄟㄞ", "ㄠㄡ", "ㄢㄤ", "ㄣㄥ", "ㄢㄣ", "ㄤㄥ", "ㄜㄦ", "ㄨㄛ",
        "ㄇㄈ", "ㄅㄉ", "ㄆㄨ", "ㄚㄩ", "ㄎㄏㄌ", "ㄊㄙ", "ㄘㄊ", "ㄗㄕ", "ㄞㄢ", "ㄤㄠ", "ㄍㄑ", "ㄑㄥ", "ㄖㄇ", "ㄋㄟ", "ㄒㄧ", "ㄦㄌ", "ㄈㄩ", "ㄌㄉ", "ㄛㄦ", "ㄅㄥ",
    )

    fun confusing(a: Zy, b: Zy): Boolean = a == b || alike.any { a.s in it && b.s in it }
}

sealed interface Step {
    /** 認識：看圖、聽聲音、點三下 */
    data class Meet(val z: Zy) : Step

    /** 塗色：手指隨意塗滿 */
    data class Paint(val z: Zy) : Step

    /** 找一找：聽聲音選符號 */
    data class Find(val z: Zy, val options: List<Zy>) : Step

    /** 餵柴柴吃骨頭 */
    data object Feed : Step
}

/** 出題邏輯，不碰 Android，方便測試。level：0 還沒學，1~5 越大越熟 */
object Planner {
    const val MAX = 5

    fun find(z: Zy, count: Int, pool: Collection<Zy>, rnd: Random): Step.Find {
        val options = mutableListOf(z)
        // 先從學過的挑，不夠再從還沒學的補
        for (c in pool.shuffled(rnd) + Bank.order) {
            if (options.size >= count) break
            if (options.none { Bank.confusing(it, c) }) options += c
        }
        return Step.Find(z, options.shuffled(rnd))
    }

    fun choices(level: Int): Int = if (level >= 3) 3 else 2

    /** 最需要複習的排前面：不熟的、很久沒玩的 */
    fun review(level: (Zy) -> Int, last: (Zy) -> Long, n: Int, rnd: Random): List<Zy> =
        Bank.order.filter { level(it) > 0 }.shuffled(rnd).sortedWith(compareBy({ level(it) }, { last(it) })).take(n)

    /** 單一個注音 */
    fun single(z: Zy, level: (Zy) -> Int, rnd: Random = Random.Default): List<Step> {
        val pool = Bank.order.filter { level(it) > 0 && it != z }
        return listOf(Step.Meet(z), Step.Paint(z), find(z, 2, pool, rnd), find(z, choices(level(z)), pool, rnd), Step.Feed)
    }

    /** 今天的課：先複習兩個，再學兩個新的，最後混在一起找 */
    fun daily(level: (Zy) -> Int, last: (Zy) -> Long, rnd: Random = Random.Default): List<Step> {
        val fresh = Bank.order.filter { level(it) == 0 }.take(2)
        val old = review(level, last, if (fresh.isEmpty()) 6 else 2, rnd)
        val pool = Bank.order.filter { level(it) > 0 } + fresh
        val steps = mutableListOf<Step>()
        old.forEach { steps += find(it, choices(level(it)), pool, rnd) }
        fresh.forEach { steps += Step.Meet(it); steps += Step.Paint(it); steps += find(it, 2, pool, rnd) }
        (fresh + old.take(1)).shuffled(rnd).forEach { if (fresh.isNotEmpty()) steps += find(it, 2, pool, rnd) }
        return steps + Step.Feed
    }

    /** 找一找：只考學過的；還沒學滿三個就用第一批 */
    fun game(level: (Zy) -> Int, last: (Zy) -> Long, rnd: Random = Random.Default): List<Step> {
        var list = review(level, last, 6, rnd)
        if (list.size < 3) list = Bank.order.take(3)
        val targets = generateSequence(0) { it + 1 }.map { list[it % list.size] }.take(6).toList()
        val pool = Bank.order.filter { level(it) > 0 } + list
        return targets.map { find(it, choices(level(it)), pool, rnd) } + Step.Feed
    }
}
