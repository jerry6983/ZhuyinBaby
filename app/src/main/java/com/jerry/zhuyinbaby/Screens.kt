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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
    Box(Modifier.fillMaxSize().background(C.Paper)) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth > maxHeight
            Hills(Modifier.fillMaxSize(), if (wide) 0.6f else 0.42f)
            val menu = @Composable { w: Dp ->
                val gap = w * 0.045f
                val small = (w - gap * 2) / 3
                Column(Modifier.widthIn(max = w), verticalArrangement = Arrangement.spacedBy(gap * 1.2f)) {
                    val k = pulse(amount = 0.03f)
                    Tile("開始學注音", C.Red, Modifier.fillMaxWidth().height(w * 0.32f).graphicsLayer { scaleX = k; scaleY = k }, RoundedCornerShape(w * 0.1f), 10.dp, onClick = press(onDaily)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(w * 0.05f)) {
                            PlayMark(w * 0.16f)
                            Glyph("開始", w * 0.13f, Color.White)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        MenuTile("找一找", Color(0xFFFFE3A0), small, press(onGame)) { Magnifier(small * 0.46f) }
                        MenuTile("全部注音", Color(0xFFCFE6C2), small, press(onAll)) { Glyph("ㄅㄆㄇ", small * 0.27f, C.Green) }
                        MenuTile("貼紙簿", Color(0xFFFFD2C4), small, press(onBook)) { Picture(Bank.of('ㄆ'), small * 0.5f) }
                    }
                }
            }
            if (wide) {
                Row(Modifier.fillMaxSize().safe().padding(horizontal = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(18.dp))
                        Title(min(this@BoxWithConstraints.maxWidth * 0.07f, 84.dp))
                        Dog(app, Modifier.weight(1f))
                    }
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        menu(min(this@BoxWithConstraints.maxWidth * 0.43f, this@BoxWithConstraints.maxHeight * 0.95f))
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().safe(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(76.dp))
                    Title(min(this@BoxWithConstraints.maxWidth * 0.155f, 104.dp))
                    Dog(app, Modifier.weight(1f))
                    menu(min(this@BoxWithConstraints.maxWidth * 0.88f, 640.dp))
                    Spacer(Modifier.height(30.dp))
                }
            }
        }
        Box(Modifier.fillMaxSize().safe().padding(12.dp), contentAlignment = Alignment.TopEnd) {
            HoldButton(R.drawable.ic_gear, "家長設定", onHeld = onParent)
        }
    }
}

@Composable
private fun Title(size: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Glyph("柴柴", size, C.Ink)
        "ㄅㄆㄇ".forEachIndexed { i, c -> Glyph(c.toString(), size, listOf(C.Red, Color(0xFFC86512), C.Blue)[i]) }
    }
}

/** 點柴柴會跳一下，隨機說一個注音 */
@Composable
private fun Dog(app: App, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "dog")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breath")
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        val s = min(maxWidth, maxHeight)
        Tile(
            "柴柴", Color.Transparent, Modifier.size(s), RoundedCornerShape(0.dp), 0.dp,
            onClick = { app.sound.pop(); val z = Bank.order.random(); app.sound.say(z.solo, "~250", z.phrase) },
        ) {
            Image(
                painterResource(R.drawable.shiba_boss), null,
                Modifier.size(s).graphicsLayer { transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f); scaleY = 0.985f + 0.015f * b },
            )
        }
    }
}

@Composable
private fun MenuTile(label: String, color: Color, w: Dp, onClick: () -> Unit, art: @Composable () -> Unit) {
    Tile(label, color, Modifier.size(w, w * 1.12f), RoundedCornerShape(w * 0.2f), onClick = onClick) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(w * 0.05f)) {
            Box(Modifier.height(w * 0.54f), contentAlignment = Alignment.Center) { art() }
            Glyph(label, w * 0.17f)
        }
    }
}

@Composable
private fun Magnifier(size: Dp) {
    Canvas(Modifier.size(size)) {
        val s = size.toPx()
        drawLine(C.Brown, Offset(s * 0.62f, s * 0.62f), Offset(s * 0.92f, s * 0.92f), s * 0.16f, androidx.compose.ui.graphics.StrokeCap.Round)
        drawCircle(Color.White, s * 0.32f, Offset(s * 0.4f, s * 0.4f))
        drawCircle(C.Red, s * 0.32f, Offset(s * 0.4f, s * 0.4f), style = androidx.compose.ui.graphics.drawscope.Stroke(s * 0.1f))
    }
}

// ─────────────── 全部注音、貼紙簿 ───────────────

@Composable
private fun GridPage(app: App, title: String, onHome: () -> Unit, cell: @Composable (Zy, Dp) -> Unit) {
    DisposableEffect(Unit) { onDispose { app.sound.hush() } }
    BoxWithConstraints(Modifier.fillMaxSize().background(C.Paper).safe()) {
        val gap = 12.dp
        val cols = when { maxWidth < 500.dp -> 3; maxWidth < 760.dp -> 4; maxWidth < 1000.dp -> 5; else -> 7 }
        val w = (maxWidth - 32.dp - gap * (cols - 1)) / cols
        Column {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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
        Tile(z.s, C.of(z), Modifier.size(w, w * 1.12f), RoundedCornerShape(w * 0.18f), onClick = { app.sound.pop(); onPick(z) }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Glyph(z.s, w * 0.56f, Color.White)
                Box(Modifier.size(w * 0.4f).background(Color.White, RoundedCornerShape(w * 0.12f)), contentAlignment = Alignment.Center) { Picture(z, w * 0.33f) }
            }
            if (app.store.level(z) > 0) Icon(R.drawable.ic_star, w * 0.22f, Modifier.align(Alignment.TopEnd).padding(w * 0.03f))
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
    Tile(z.s, if (has) Color.White else C.Groove, Modifier.size(w), RoundedCornerShape(w * 0.18f), if (has) 7.dp else 3.dp, onClick = onClick) {
        if (has) {
            Picture(z, w * 0.62f, Modifier.align(Alignment.BottomEnd).padding(w * 0.03f))
            Glyph(z.s, w * 0.42f, C.of(z), Modifier.align(Alignment.TopStart).padding(start = w * 0.07f, top = w * 0.04f))
        } else Glyph(z.s, w * 0.5f, Color(0xFFBBAA7C))
    }
}

// ─────────────── 柴柴睡覺了 ───────────────

@Composable
fun SleepScreen(app: App, onWake: () -> Unit) {
    val t = rememberInfiniteTransition(label = "sleep")
    val b by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breath")
    val stars = remember { List(40) { Triple(Math.random().toFloat(), Math.random().toFloat() * 0.6f, 1f + Math.random().toFloat() * 2.4f) } }
    LaunchedEffect(Unit) { app.sound.hush() }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF1F2F52))) {
        val s = min(maxWidth * 0.8f, maxHeight * 0.55f)
        Canvas(Modifier.fillMaxSize()) {
            stars.forEach { (x, y, r) -> drawCircle(Color(0xFFFFF3C4).copy(alpha = 0.35f + 0.5f * ((x * 7 + b) % 1f)), r.dp.toPx(), Offset(x * size.width, y * size.height)) }
            drawCircle(Color(0xFFFFE9A8), size.minDimension * 0.1f, Offset(size.width * 0.2f, size.height * 0.17f))
            drawCircle(Color(0xFF1F2F52), size.minDimension * 0.09f, Offset(size.width * 0.2f + size.minDimension * 0.045f, size.height * 0.17f - size.minDimension * 0.02f))
            drawOval(Color(0xFF2F4F4C), Offset(-size.width * 0.3f, size.height * 0.82f), androidx.compose.ui.geometry.Size(size.width * 1.6f, size.height * 0.8f))
        }
        Image(
            painterResource(R.drawable.shiba_happy), "柴柴睡著了",
            Modifier.align(Alignment.BottomCenter).size(s).graphicsLayer {
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
                scaleY = 0.97f + 0.03f * b; rotationZ = 4f
            },
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color(0xFFA9B4DC), androidx.compose.ui.graphics.BlendMode.Modulate),
        )
        Row(Modifier.align(Alignment.Center).padding(start = s * 0.55f, bottom = s * 0.62f), verticalAlignment = Alignment.Bottom) {
            listOf(0.10f, 0.14f, 0.19f).forEachIndexed { i, k ->
                Glyph("Z", s * k, Color(0xFFDDE4FF).copy(alpha = 0.45f + 0.5f * ((b + i * 0.3f) % 1f)), Modifier.padding(bottom = s * 0.07f * i))
            }
        }
        Box(Modifier.fillMaxSize().safe().padding(12.dp), contentAlignment = Alignment.TopEnd) {
            HoldButton(R.drawable.ic_lock, "家長叫醒柴柴", tint = Color(0xFFB9C4EA), onHeld = onWake)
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
                Note("時間到了，會等這一課上完，柴柴才去睡覺。要繼續玩，請在睡覺畫面按住右上角的鎖 3 秒；休息一小時也會自動醒來。")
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
            Section("關於") {
                Note("不用網路、沒有廣告、不收集任何資料，紀錄只存在這台裝置。")
                Note("圖片：Microsoft Fluent Emoji（MIT 授權）。字型：justfont Open 粉圓（SIL OFL 授權）。")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(24.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, fontSize = 20.sp, style = BaseText, fontWeight = FontWeight.Normal)
        content()
    }
}

@Composable
private fun Note(t: String) = Text(t, fontSize = 16.sp, lineHeight = 24.sp, style = BaseText, color = C.Brown)

@Composable
private fun Choice(t: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Tile(t, if (on) C.Green else Color(0xFFF1E7C9), modifier.heightIn(min = 56.dp), RoundedCornerShape(18.dp), 5.dp, onClick = onClick) {
        Text(t, Modifier.padding(horizontal = 8.dp, vertical = 14.dp), fontSize = 17.sp, style = BaseText, color = if (on) Color.White else C.Ink)
    }
}
