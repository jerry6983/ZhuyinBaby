package com.jerry.zhuyinbaby

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp

// ─────────────── 首頁 ───────────────

@Composable
fun HomeScreen(app: App, onDaily: () -> Unit, onGame: () -> Unit, onAll: () -> Unit, onBook: () -> Unit, onParent: () -> Unit) {
    val press = { go: () -> Unit -> { app.sound.pop(); go() } }
    val menu = @Composable { w: Dp, big: Dp, small: Dp ->
        val gap = 14.dp
        val one = (w - gap * 2) / 3
        Column(Modifier.width(w), verticalArrangement = Arrangement.spacedBy(gap)) {
            Tile("開始學注音", C.Red, Modifier.fillMaxWidth().height(big), RoundedCornerShape(big * 0.24f), 10.dp, onClick = press(onDaily)) {
                val k = pulse(amount = 0.06f)
                Row(
                    Modifier.graphicsLayer { scaleX = k; scaleY = k },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(big * 0.16f),
                ) {
                    PlayMark(big * 0.40f)
                    Glyph("開始", big * 0.36f, C.Cream)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                MenuTile("找一找", one, small, press(onGame)) { Icon(R.drawable.ic_find, it) }
                MenuTile("全部注音", one, small, press(onAll)) {
                    Row { "ㄅㄆㄇ".forEachIndexed { i, c -> Glyph(c.toString(), it * 0.52f, if (i == 1) C.Red else C.Green) } }
                }
                MenuTile("貼紙簿", one, small, press(onBook)) {
                    Box(Modifier.size(it * 1.2f, it)) {
                        Picture(Bank.of('ㄘ'), it * 0.72f, Modifier.align(Alignment.BottomStart).graphicsLayer { rotationZ = -12f })
                        Picture(Bank.of('ㄞ'), it * 0.72f, Modifier.align(Alignment.TopEnd).graphicsLayer { rotationZ = 13f })
                    }
                }
            }
        }
    }
    Scene(
        behind = {
            // 橫拿：柴柴坐在前面那座山丘後面
            if (maxWidth > maxHeight) {
                val dog = min(maxWidth * 0.42f, maxHeight * 0.60f)
                Dog(app, dog, Modifier.align(Alignment.BottomStart).padding(start = maxWidth * 0.05f, bottom = maxHeight * (1f - 0.588f - HILL_GAP) - maxHeight * 0.075f))
            }
        },
    ) {
        if (maxWidth > maxHeight) {
            val w = min(maxWidth * 0.44f, maxHeight * 1.1f)
            val big = min(w * 0.36f, maxHeight * 0.32f)
            val small = min(w * 0.42f, maxHeight * 0.36f)
            Box(Modifier.align(Alignment.CenterEnd).padding(end = maxWidth * 0.045f, top = maxHeight * 0.08f)) { menu(w, big, small) }
        } else {
            val w = min(maxWidth - 36.dp, 620.dp)
            val big = min(w * 0.36f, maxHeight * 0.17f)
            val small = min(w * 0.44f, maxHeight * 0.20f)
            val foot = 32.dp
            val menuH = big + small + 14.dp + foot
            val dog = min(maxWidth * 0.89f, maxHeight - menuH - 84.dp)
            Dog(app, dog, Modifier.align(Alignment.BottomCenter).padding(bottom = menuH - dog * 0.075f))
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = foot)) { menu(w, big, small) }
        }
        val title = if (min(maxWidth, maxHeight) > 560.dp) 56.dp else 36.dp
        Row(Modifier.align(Alignment.TopCenter).fillMaxWidth().safe().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Glyph("幼兒注音", title)
            Spacer(Modifier.weight(1f))
            HoldButton(R.drawable.ic_gear, "家長設定", onHeld = onParent)
        }
    }
}

/** 點柴柴會隨機說一個注音 */
@Composable
private fun Dog(app: App, size: Dp, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "dog")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breath")
    Tile(
        "柴柴", Color.Transparent, modifier.size(size), RoundedCornerShape(0.dp), 0.dp,
        onClick = { app.sound.pop(); val z = Bank.order.random(); app.sound.say(z.solo, "~250", z.phrase) },
    ) {
        Image(
            painterResource(R.drawable.shiba_boss), null,
            Modifier.size(size).graphicsLayer { transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f); scaleY = 0.985f + 0.015f * b },
        )
    }
}

/** 上圖下字的小按鈕，art 收到的是圖示大小 */
@Composable
private fun MenuTile(label: String, w: Dp, h: Dp, onClick: () -> Unit, art: @Composable (Dp) -> Unit) {
    val icon = min(w * 0.56f, h * 0.44f)
    Tile(label, null, Modifier.size(w, h), RoundedCornerShape(min(w, h) * 0.2f), 9.dp, onClick = onClick) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(h * 0.07f)) {
            Box(Modifier.height(icon), contentAlignment = Alignment.Center) { art(icon) }
            Glyph(label, min(w * 0.17f, h * 0.16f))
        }
    }
}

// ─────────────── 全部注音、貼紙簿 ───────────────

@Composable
private fun GridPage(app: App, title: String, onHome: () -> Unit, cell: @Composable (Zy, Dp) -> Unit) {
    DisposableEffect(Unit) { onDispose { app.sound.hush() } }
    Scene(horizon = 0.74f) {
        val gap = 12.dp
        val cols = when { maxWidth < 500.dp -> 3; maxWidth < 760.dp -> 4; maxWidth < 1000.dp -> 5; else -> 7 }
        val w = (maxWidth - 32.dp - gap * (cols - 1)) / cols
        Column(Modifier.safe()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                RoundButton(R.drawable.ic_home, "回首頁") { app.sound.pop(); onHome() }
                Glyph(title, 32.dp, modifier = Modifier.weight(1f, fill = false))
            }
            LazyVerticalGrid(
                GridCells.Fixed(cols), Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 28.dp),
                horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(gap),
            ) { items(Bank.all, key = { it.n }) { cell(it, w) } }
        }
    }
}

/** 37 個注音全部都在這裡，點哪個就學哪個 */
@Composable
fun AllScreen(app: App, onHome: () -> Unit, onPick: (Zy) -> Unit) {
    GridPage(app, "全部注音", onHome) { z, w ->
        Tile(z.s, null, Modifier.size(w, w * 1.14f), RoundedCornerShape(w * 0.18f), 8.dp, onClick = { app.sound.pop(); onPick(z) }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Glyph(z.s, w * 0.56f, C.of(z))
                Picture(z, w * 0.40f)
            }
            if (app.store.level(z) > 0) Icon(R.drawable.ic_star, w * 0.25f, Modifier.align(Alignment.TopEnd).padding(w * 0.03f))
        }
    }
}

/** 學過的注音會變成彩色貼紙 */
@Composable
fun BookScreen(app: App, onHome: () -> Unit) {
    GridPage(app, "貼紙簿 ${app.store.learned} / 37", onHome) { z, w ->
        val has = app.store.level(z) > 0
        Sticker(z, w, has) { app.sound.pop(); if (has) app.sound.say(z.solo, "~250", z.phrase) else app.sound.say(z.solo) }
    }
}

@Composable
fun Sticker(z: Zy, w: Dp, has: Boolean, onClick: () -> Unit) {
    Tile(z.s, if (has) null else Color(0xFFE6DDC0), Modifier.size(w), RoundedCornerShape(w * 0.18f), if (has) 8.dp else 3.dp, onClick = onClick) {
        if (has) {
            Picture(z, w * 0.62f, Modifier.align(Alignment.BottomEnd).padding(w * 0.03f))
            Glyph(z.s, w * 0.42f, C.of(z), Modifier.align(Alignment.TopStart).padding(start = w * 0.07f, top = w * 0.04f))
        } else Glyph(z.s, w * 0.5f, Color(0xFFB3A377))
    }
}

// ─────────────── 柴柴睡覺了 ───────────────

@Composable
fun SleepScreen(app: App, onWake: () -> Unit) {
    val t = rememberInfiniteTransition(label = "sleep")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breath")
    val stars = remember { List(36) { Triple(Math.random().toFloat(), Math.random().toFloat() * 0.55f, 1.2f + Math.random().toFloat() * 2.4f) } }
    LaunchedEffect(Unit) { app.sound.hush() }
    Scene(
        night = true,
        behind = {
            val s = min(maxWidth * 0.8f, maxHeight * 0.5f)
            Canvas(Modifier.fillMaxSize()) {
                stars.forEach { (x, y, r) -> drawCircle(Color(0xFFFFF3C4).copy(alpha = 0.35f + 0.5f * ((x * 7 + b) % 1f)), r.dp.toPx(), Offset(x * size.width, y * size.height)) }
            }
            Box(Modifier.fillMaxSize().padding(bottom = maxHeight * (1f - 0.588f - HILL_GAP) - maxHeight * 0.06f), contentAlignment = Alignment.BottomCenter) {
                Image(
                    painterResource(R.drawable.shiba_happy), "柴柴睡著了",
                    Modifier.size(s).graphicsLayer {
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
                        scaleY = 0.97f + 0.03f * b
                    },
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color(0xFFB4BDE0), androidx.compose.ui.graphics.BlendMode.Modulate),
                )
                Row(Modifier.padding(start = s * 0.74f, bottom = s * 0.86f), verticalAlignment = Alignment.Bottom) {
                    listOf(0.10f, 0.14f, 0.19f).forEachIndexed { i, k ->
                        Glyph("Z", s * k, Color(0xFFE4EAFF).copy(alpha = 0.45f + 0.5f * ((b + i * 0.3f) % 1f)), Modifier.padding(bottom = s * 0.07f * i))
                    }
                }
            }
        },
    ) {
        Box(Modifier.fillMaxSize().safe().padding(horizontal = 20.dp, vertical = 16.dp), contentAlignment = Alignment.TopStart) {
            HoldButton(R.drawable.ic_lock, "家長叫醒柴柴", tint = Color(0xFFC3CDEE), onHeld = onWake)
        }
    }
}

// ─────────────── 家長設定 ───────────────

@Composable
fun ParentScreen(app: App, onHome: () -> Unit) {
    var ask by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(C.Paper).safe().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                RoundButton(R.drawable.ic_home, "回首頁") { onHome() }
                Text("給爸媽的設定", fontSize = 26.sp, style = BaseText)
            }
            Section("每次玩多久") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5 to "5 分", 10 to "10 分", 15 to "15 分", 0 to "不限").forEach { (m, t) -> Choice(t, app.store.limit == m, Modifier.weight(1f)) { app.store.changeLimit(m) } }
                }
                Note("時間到了，會等這一課上完，柴柴才去睡覺。要繼續玩，請在睡覺畫面按住左上角的鎖 3 秒；休息一小時也會自動醒來。")
            }
            Section("背景音樂") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "開", false to "關").forEach { (on, t) ->
                        Choice(t, app.store.music == on, Modifier.weight(1f)) { if (app.store.music != on) { app.store.toggleMusic(); app.sound.syncBgm() } }
                    }
                }
            }
            Section("怎麼陪孩子玩") {
                Note("• 按「開始」就好，每次會先複習，再學 2 個新的注音。")
                Note("• 唸到「換你唸唸看」時，跟孩子一起大聲唸。App 不會錄音，也不會打分數。")
                Note("• 塗色只是熟悉樣子，不用在意筆順。")
                Note("• 怕孩子跳出 App，可以用 Android 的「螢幕固定」功能。")
            }
            Section("學習紀錄：學過 ${app.store.learned} / 37 個") {
                if (!ask) Choice("清除紀錄", false, Modifier.fillMaxWidth()) { ask = true }
                else {
                    Note("清除後，貼紙和進度都會不見，不能復原。確定嗎？")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Choice("不要", true, Modifier.weight(1f)) { ask = false }
                        Choice("確定清除", false, Modifier.weight(1f)) { app.store.reset(); ask = false }
                    }
                }
            }
            Section("隱私權政策") {
                Note("• 這個 App 不連網路、沒有廣告、不用登入，也不會蒐集或傳送任何個人資料。")
                Note("• 不使用麥克風、相機和位置。")
                Note("• 學習進度和設定只存在這台裝置，按「清除紀錄」或移除 App 就會刪除進度。")
            }
            Section("關於") {
                Note("圖片：Microsoft Fluent Emoji（MIT 授權）。字型：justfont Open 粉圓（SIL OFL 授權）。")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(C.White, RoundedCornerShape(24.dp)).border(2.dp, C.PlaqueLine, RoundedCornerShape(24.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, fontSize = 20.sp, style = BaseText, fontWeight = FontWeight.Normal)
        content()
    }
}

@Composable
private fun Note(t: String) = Text(t, fontSize = 16.sp, lineHeight = 24.sp, style = BaseText, color = C.Brown)

@Composable
private fun Choice(t: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Tile(t, if (on) C.Green else Color(0xFFF3E8C6), modifier.heightIn(min = 56.dp), RoundedCornerShape(18.dp), 5.dp, onClick = onClick) {
        Text(t, Modifier.padding(horizontal = 8.dp, vertical = 14.dp), fontSize = 17.sp, style = BaseText, color = if (on) Color.White else C.Ink)
    }
}
