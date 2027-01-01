package com.jerry.zhuyinbaby

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PlannerTest {
    private val none: (Zy) -> Int = { 0 }
    private val never: (Zy) -> Long = { 0L }

    @Test fun `37 個注音都有而且不重複`() {
        assertEquals(37, Bank.all.map { it.s }.toSet().size)
        assertEquals(Bank.all.toSet(), Bank.order.toSet())
        assertEquals(37, Bank.order.size)
        assertEquals("ㄅㄆㄇㄈㄉㄊㄋㄌㄍㄎㄏㄐㄑㄒㄓㄔㄕㄖㄗㄘㄙㄧㄨㄩㄚㄛㄜㄝㄞㄟㄠㄡㄢㄣㄤㄥㄦ", Bank.all.joinToString("") { it.s })
    }

    @Test fun `選項一定有答案、數量對、沒有容易搞混的`() {
        val rnd = Random(1)
        repeat(300) {
            for (z in Bank.all) for (n in 2..3) {
                val pool = Bank.all.shuffled(rnd).take(it % 38)
                val f = Planner.find(z, n, pool, rnd)
                assertEquals("${z.s} $n", n, f.options.size)
                assertTrue(z in f.options)
                for (a in f.options) for (b in f.options) if (a != b) assertFalse("${a.s}${b.s}", Bank.confusing(a, b))
            }
        }
    }

    @Test fun `每天兩個新的，19 天內教完 37 個`() {
        val lv = HashMap<Zy, Int>()
        var days = 0
        while (lv.size < 37) {
            val steps = Planner.daily({ lv[it] ?: 0 }, never, Random(days))
            val fresh = steps.filterIsInstance<Step.Meet>().map { it.z }
            assertTrue(fresh.size in 1..2 && fresh.none { it in lv })
            assertEquals(Step.Feed, steps.last())
            assertTrue(steps.size <= 12)
            fresh.forEach { lv[it] = 1 }
            days++
        }
        assertEquals(19, days)
        val after = Planner.daily({ 3 }, never, Random(5))
        assertEquals(7, after.size)
        assertTrue(after.dropLast(1).all { it is Step.Find && it.options.size == 3 })
    }

    @Test fun `找一找只考學過的，新手用第一批`() {
        val known = Bank.order.take(4).toSet()
        val g = Planner.game({ if (it in known) 1 else 0 }, never, Random(2)).filterIsInstance<Step.Find>()
        assertEquals(6, g.size)
        assertTrue(g.all { it.z in known })
        assertEquals(6, Planner.game(none, never, Random(3)).filterIsInstance<Step.Find>().size)
    }

    @Test fun `不熟的先複習`() {
        val weak = Bank.of('ㄏ')
        assertEquals(weak, Planner.review({ if (it == weak) 1 else 4 }, never, 1, Random(1)).single())
    }

    @Test fun 尾巴來回播放不會超出影格() {
        val got = (0L..17L).map { pingPong(it, 9) }
        org.junit.Assert.assertEquals(listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 7, 6, 5, 4, 3, 2, 1, 0, 1), got)
        org.junit.Assert.assertEquals(0, pingPong(5, 1))
    }
}
