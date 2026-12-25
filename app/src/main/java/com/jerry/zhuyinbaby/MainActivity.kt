package com.jerry.zhuyinbaby

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay

class App(val store: Store, val sound: Sound)

sealed interface Screen {
    data object Home : Screen
    data object All : Screen
    data object Book : Screen
    data object Parent : Screen
    data object Sleep : Screen
    data class Lesson(val steps: List<Step>, val again: () -> List<Step>, val back: Screen) : Screen
    data class Finish(val from: Lesson) : Screen
}

/** 避開瀏海和鏡頭孔（系統列已經隱藏） */
@Composable
fun Modifier.safe(): Modifier = windowInsetsPadding(WindowInsets.displayCutout)

class MainActivity : ComponentActivity() {
    private lateinit var app: App
    private var resumed by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= 28) window.attributes = window.attributes.apply { layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES }
        val store = Store(applicationContext)
        app = App(store, Sound(applicationContext, store))
        setContent { MaterialTheme(lightColorScheme(primary = C.Red, background = C.Cream, surface = C.Cream)) { Root(app, resumed, intent.getStringExtra("go")) } }
    }

    override fun onResume() {
        super.onResume()
        app.store.freshen()
        app.sound.resume()
        resumed = true
        hideBars()
    }

    override fun onPause() {
        resumed = false
        app.sound.pause()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideBars()
    }

    override fun onDestroy() {
        app.sound.release()
        super.onDestroy()
    }

    /** 全螢幕，免得小朋友碰到系統按鈕 */
    private fun hideBars() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}

@Composable
fun Root(app: App, resumed: Boolean, test: String? = null) {
    var screen by remember { mutableStateOf<Screen>(testScreen(app, test)) }

    // 時間到了就去睡覺；正在上的課會先上完
    fun go(to: Screen) { screen = if (app.store.timeUp && to != Screen.Parent) Screen.Sleep else to }
    fun lesson(back: Screen, make: () -> List<Step>) = go(Screen.Lesson(make(), make, back))

    LaunchedEffect(screen == Screen.Sleep) { app.sound.syncBgm(screen != Screen.Sleep) }
    LaunchedEffect(resumed, screen == Screen.Sleep || screen == Screen.Parent) {
        while (resumed && screen != Screen.Sleep && screen != Screen.Parent) { delay(5000); app.store.tick(5000) }
    }
    // 休息超過一小時回來，柴柴自己醒來
    LaunchedEffect(resumed) { if (test == null && resumed && screen == Screen.Sleep && !app.store.timeUp) screen = Screen.Home }
    BackHandler(screen != Screen.Home) {
        when (val s = screen) {
            is Screen.Lesson -> go(s.back)
            Screen.Sleep -> Unit
            else -> go(Screen.Home)
        }
    }

    val lv = app.store::level
    val last = app.store::last
    key(screen) {
        when (val s = screen) {
            Screen.Home -> HomeScreen(
                app,
                onDaily = { lesson(Screen.Home) { Planner.daily(lv, last) } },
                onGame = { lesson(Screen.Home) { Planner.game(lv, last) } },
                onAll = { go(Screen.All) },
                onBook = { go(Screen.Book) },
                onParent = { app.sound.hush(); go(Screen.Parent) },
            )
            Screen.All -> AllScreen(app, { go(Screen.Home) }) { z -> lesson(Screen.All) { Planner.single(z, lv) } }
            Screen.Book -> BookScreen(app) { go(Screen.Home) }
            Screen.Parent -> ParentScreen(app) { go(Screen.Home) }
            Screen.Sleep -> SleepScreen(app) { app.store.wake(); screen = Screen.Home }
            is Screen.Lesson -> LessonScreen(app, s.steps, { go(s.back) }) { screen = Screen.Finish(s) }
            is Screen.Finish -> FinishScreen(app, stickers(s.from.steps).ifEmpty { listOf(Bank.of('ㄅ'), Bank.of('ㄇ')) }, { go(s.from.back) }) { lesson(s.from.back, s.from.again) }
        }
    }
}

/** 這一課學的注音；沒有新的就列出複習過的 */
private fun stickers(steps: List<Step>): List<Zy> =
    steps.filterIsInstance<Step.Meet>().map { it.z }.ifEmpty { steps.filterIsInstance<Step.Find>().map { it.z }.distinct() }

private fun testScreen(app: App, t: String?): Screen {
    if (t != null) Bank.order.take(9).forEach { app.store.markLearned(it) }
    val b = Bank.of('ㄅ'); val m = Bank.of('ㄇ'); val a = Bank.of('ㄚ'); val h = Bank.of('ㄏ')
    fun l(vararg s: Step) = Screen.Lesson(s.toList(), { s.toList() }, Screen.Home)
    return when (t) {
        "all" -> Screen.All; "book" -> Screen.Book; "parent" -> Screen.Parent; "sleep" -> Screen.Sleep
        "meet" -> l(Step.Meet(m), Step.Paint(m), Step.Feed); "paint" -> l(Step.Paint(b), Step.Feed)
        "find2" -> l(Step.Find(m, listOf(a, m)), Step.Feed); "find3" -> l(Step.Find(h, listOf(a, m, h)), Step.Feed)
        "feed" -> l(Step.Feed, Step.Feed).let { Screen.Lesson(listOf(Step.Feed), { emptyList() }, Screen.Home) }
        "game6" -> Screen.Finish(Screen.Lesson(Bank.all.take(6).map { Step.Meet(it) }, { emptyList() }, Screen.Home))
        else -> Screen.Home
    }
}
