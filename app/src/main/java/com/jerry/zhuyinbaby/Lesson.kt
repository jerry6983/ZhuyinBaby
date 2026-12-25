package com.jerry.zhuyinbaby

import android.graphics.Region
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.content.res.ResourcesCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max

@Composable
fun LessonScreen(app: App, steps: List<Step>, onHome: () -> Unit, onDone: () -> Unit) {
    var i by remember(steps) { mutableIntStateOf(0) }
    val next: () -> Unit = { if (i < steps.lastIndex) i += 1 else onDone() }
    DisposableEffect(steps) { onDispose { app.sound.hush() } }
    // 每一步自己畫整個場景，上方的按鈕和進度疊在最上層
    Box(Modifier.fillMaxSize()) {
        key(steps, i) {
            when (val s = steps[i]) {
                is Step.Meet -> Meet(app, s.z, next)
                is Step.Paint -> PaintStep(app, s.z, next)
                is Step.Find -> Find(app, s, next)
                Step.Feed -> Feed(app, next)
            }
        }
        Row(Modifier.fillMaxWidth().safe().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(R.drawable.ic_home, "回首頁") { app.sound.pop(); onHome() }
            Steps(i, steps.size, Modifier.weight(1f).padding(start = 16.dp))
        }
    }
}

/** 上方按鈕列佔的高度 */
private val TOP = 92.dp

/** 再加上瀏海或鏡頭孔 */
@Composable
private fun topSpace(): Dp = TOP + WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()

/** 進度：走一步亮一顆 */
@Composable
private fun Steps(now: Int, total: Int, modifier: Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { k ->
            val c = if (k < now) C.Red else if (k == now) C.Gold else C.Groove
            Box(Modifier.weight(1f).height(16.dp).clip(CircleShape).background(lerp(c, Color(0xFF4A3410), 0.22f)).padding(bottom = 3.dp).clip(CircleShape).background(c))
        }
    }
}

// ─────────────── 1. 認識：看、聽、點三下、跟著唸 ───────────────

@Composable
private fun Meet(app: App, z: Zy, next: () -> Unit) {
    val need = 3
    var taps by remember { mutableIntStateOf(0) }
    val yourTurn = taps >= need
    val hop = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var lastTap by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) { app.sound.say("~350", z.solo, "~450", z.phrase, "~400", z.solo) }

    fun tapSymbol() {
        val now = System.currentTimeMillis()
        if (yourTurn || now - lastTap < 350) return
        lastTap = now
        app.sound.pop()
        taps++
        scope.launch { hop.snapTo(1f); hop.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = 260f)) }
        if (taps >= need) app.sound.say(z.solo, "~500", "yourturn", "~150", z.solo, "~2600") { next() } else app.sound.say(z.solo)
    }

    Scene {
        val wide = maxWidth > maxHeight
        val dot = if (wide) 58.dp else 70.dp
        // 牌子的寬度；圖片坐在牌子上緣
        val card = if (wide) min(maxWidth * 0.40f, maxHeight - TOP - dot - 40.dp) else min(maxWidth * 0.68f, (maxHeight - topSpace() - dot - 70.dp) * 0.53f).coerceAtMost(420.dp)
        val picture = @Composable {
            PopIn {
                Tile(z.word, Color.Transparent, Modifier.size(card * 0.84f), RoundedCornerShape(24.dp), 0.dp, onClick = { if (!yourTurn) { app.sound.pop(); app.sound.say(z.phrase) } }) {
                    Picture(z, card * 0.80f)
                }
            }
        }
        val symbol = @Composable {
            PopIn(900) {
                val k = pulse(!yourTurn, 0.05f) * (1f + hop.value * 0.12f)
                Tile(
                    z.s, null,
                    Modifier.size(card, card * 0.93f).graphicsLayer { scaleX = k * 0.96f; scaleY = k * 0.96f; rotationZ = hop.value * -7f },
                    RoundedCornerShape(card * 0.16f), 12.dp, onClick = ::tapSymbol,
                ) {
                    Box(Modifier.fillMaxSize().padding(card * 0.045f).border(2.dp, C.PlaqueLine, RoundedCornerShape(card * 0.12f)))
                    if (yourTurn) Ripples(card)
                    Glyph(z.s, card * 0.74f)
                }
            }
        }
        Column(
            Modifier.fillMaxSize().safe().padding(top = TOP, bottom = if (wide) 16.dp else 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (wide) Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(36.dp), verticalAlignment = Alignment.CenterVertically) { picture(); symbol() }
            else Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { picture(); symbol() }
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                repeat(need) { k ->
                    Box(Modifier.size(dot).background(C.PlaqueEdge, CircleShape).padding(bottom = 5.dp).background(C.Plaque, CircleShape).border(3.dp, C.White, CircleShape), contentAlignment = Alignment.Center) {
                        if (k < taps) PopIn { Icon(R.drawable.ic_star, dot * 0.66f) } else Box(Modifier.size(dot * 0.26f).background(Color(0xFFD2C6A7), CircleShape))
                    }
                }
            }
        }
    }
}

/** 換小朋友唸的時候，一圈一圈往外擴 */
@Composable
private fun Ripples(size: Dp) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { while (true) { t.snapTo(0f); t.animateTo(1f, tween(1300, easing = LinearEasing)) } }
    Canvas(Modifier.size(size)) {
        for (k in 0..1) {
            val v = (t.value + k * 0.5f) % 1f
            drawCircle(C.Gold.copy(alpha = 0.7f * (1 - v)), size.toPx() * (0.25f + 0.4f * v), style = Stroke(8.dp.toPx()))
        }
    }
}

// ─────────────── 2. 塗色：手指隨意塗滿，沒有筆順、沒有對錯 ───────────────

/** 注音字形，加粗後放進 px 見方的格子，並取出字裡面的取樣點 */
private class InkShape(ctx: android.content.Context, s: String, px: Float) {
    val path: Path
    val dots: List<Offset>

    init {
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            typeface = ResourcesCompat.getFont(ctx, R.font.huninn)
            textSize = px
        }
        val raw = android.graphics.Path()
        paint.getTextPath(s, 0, s.length, 0f, 0f, raw)
        val b = android.graphics.RectF()
        raw.computeBounds(b, true)
        val k = px * 0.70f / max(b.width(), b.height())
        raw.transform(android.graphics.Matrix().apply { setTranslate(-b.centerX(), -b.centerY()); postScale(k, k); postTranslate(px / 2, px / 2) })
        paint.style = android.graphics.Paint.Style.STROKE
        paint.strokeWidth = px * 0.055f
        paint.strokeJoin = android.graphics.Paint.Join.ROUND
        paint.strokeCap = android.graphics.Paint.Cap.ROUND
        val fat = android.graphics.Path()
        paint.getFillPath(raw, fat)
        fat.op(raw, android.graphics.Path.Op.UNION)
        path = fat.asComposePath()
        val n = px.toInt()
        val region = Region().apply { setPath(fat, Region(0, 0, n, n)) }
        val step = max(1, n / 44)
        dots = buildList {
            for (y in step / 2 until n step step) for (x in step / 2 until n step step) if (region.contains(x, y)) add(Offset(x.toFloat(), y.toFloat()))
        }
    }
}

@Composable
private fun PaintStep(app: App, z: Zy, next: () -> Unit) {
    val top = topSpace()
    val ctx = LocalContext.current
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { app.sound.say("~250", z.solo) }

    Scene {
        val wide = maxWidth > maxHeight
        val board = if (wide) min(maxHeight - top - 14.dp, maxWidth * 0.52f).coerceAtMost(720.dp) else min(maxWidth - 40.dp, maxHeight * 0.52f)
        val tall = if (wide) board else min(board * 1.14f, maxHeight * 0.56f)
        val foot = if (wide) (maxHeight - top + 6.dp - tall) / 2 else 40.dp
        // 柴柴坐在畫板後面看
        val dog = if (wide) min(maxWidth * 0.36f, maxHeight * 0.66f) else min(maxWidth * 0.80f, maxHeight - top - tall - foot + 18.dp)
        Image(
            painterResource(if (done) R.drawable.shiba_star else R.drawable.shiba_happy), null,
            if (wide) Modifier.align(Alignment.BottomStart).padding(start = maxWidth * 0.05f).size(dog)
            else Modifier.align(Alignment.BottomCenter).padding(bottom = foot + tall - dog * 0.085f).size(dog),
        )
        val px = with(LocalDensity.current) { board.toPx() }
        val shape = remember(px) { InkShape(ctx, z.s, px) }
        val brush = px * 0.19f
        val ink = remember(px) { Path() }
        val hit = remember(px) { BooleanArray(shape.dots.size) }
        var tick by remember { mutableIntStateOf(0) }
        val rainbow = remember(px) { Brush.linearGradient(C.Rainbow, Offset(px * 0.15f, px * 0.15f), Offset(px * 0.85f, px * 0.85f)) }
        val flash = remember { Animatable(1f) }
        val scope = rememberCoroutineScope()

        fun stroke(a: Offset, b: Offset) {
            if (done) return
            ink.moveTo(a.x, a.y)
            ink.lineTo(b.x + 0.1f, b.y)
            val r2 = brush * brush / 4
            val d = b - a
            val len2 = d.x * d.x + d.y * d.y
            shape.dots.forEachIndexed { i, p ->
                if (!hit[i]) {
                    val t = if (len2 == 0f) 0f else (((p.x - a.x) * d.x + (p.y - a.y) * d.y) / len2).coerceIn(0f, 1f)
                    val q = Offset(a.x + d.x * t, a.y + d.y * t) - p
                    if (q.x * q.x + q.y * q.y <= r2) hit[i] = true
                }
            }
            tick++
            if (hit.count { it } >= hit.size * 0.78f) {
                done = true
                app.store.markLearned(z)
                app.sound.star()
                scope.launch { flash.animateTo(1.1f, tween(180)); flash.animateTo(1f, spring(dampingRatio = 0.4f)) }
                app.sound.say("~350", z.solo, "~300", "paint", "~300") { next() }
            }
        }

        // 停下來一陣子，就用跳動的圓點提示還沒塗到的地方
        var hint by remember { mutableStateOf<Offset?>(null) }
        LaunchedEffect(tick) {
            hint = null
            delay(if (tick == 0) 900 else 1600)
            if (!done) hint = hit.indexOfFirst { !it }.takeIf { it >= 0 }?.let { shape.dots[it] }
        }
        val beat = pulse(amount = 0.5f)

        val round = RoundedCornerShape(board * 0.1f)
        Box(
            (if (wide) Modifier.align(Alignment.BottomEnd).padding(end = maxWidth * 0.05f, bottom = foot) else Modifier.align(Alignment.BottomCenter).padding(bottom = foot))
                .size(board, tall).clip(round).background(C.PlaqueEdge).padding(bottom = 10.dp).clip(round).background(C.PaperTile).border(5.dp, C.White, round),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize().padding(16.dp)) {
                drawRoundRect(
                    Color(0xFFD8CBA9), cornerRadius = androidx.compose.ui.geometry.CornerRadius(board.toPx() * 0.075f),
                    style = Stroke(3.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 7.dp.toPx()))),
                )
            }
            Canvas(
                Modifier.requiredSize(board).graphicsLayer { scaleX = flash.value; scaleY = flash.value }
                    .pointerInput(px) {
                        awaitPointerEventScope {
                            while (true) {
                                // 每一根手指（或手掌）都算
                                awaitPointerEvent().changes.forEach { c ->
                                    if (c.pressed) { stroke(if (c.previousPressed) c.previousPosition else c.position, c.position); c.consume() }
                                }
                            }
                        }
                    },
            ) {
                drawPath(shape.path, C.Unpainted)
                if (done) drawPath(shape.path, rainbow)
                else if (tick > 0) clipPath(shape.path) { drawPath(ink, rainbow, style = Stroke(brush, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
                hint?.let {
                    drawCircle(C.Red.copy(alpha = 0.25f), px * 0.052f * beat, it)
                    drawCircle(Color.White, px * 0.036f, it)
                    drawCircle(C.Red, px * 0.026f, it)
                }
            }
            if (done) Confetti(Modifier.fillMaxSize())
        }
    }
}

// ─────────────── 3. 找一找：聽聲音選符號。選錯不扣分，再唸一次並提示 ───────────────

@Composable
private fun Find(app: App, step: Step.Find, next: () -> Unit) {
    val top = topSpace()
    val z = step.z
    var wrong by remember { mutableStateOf(setOf<Zy>()) }
    var right by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { app.sound.say("~300", "listen", "~200", z.solo) }
    // 很久沒動作就再唸一次
    LaunchedEffect(wrong.size, right) {
        while (!right) { delay(8000); if (!right) app.sound.say(z.solo) }
    }

    fun pick(o: Zy) {
        if (right || o in wrong) return
        if (o == z) {
            right = true
            app.store.answered(z, wrong.isEmpty())
            app.sound.star()
            app.sound.say("~250", "good${(1..5).random()}", "~200", z.solo, "~250", z.phrase, "~500") { next() }
        } else {
            wrong = wrong + o
            app.sound.pop()
            app.sound.say("again${(1..2).random()}", "~150", z.solo)
        }
    }

    Scene {
        val wide = maxWidth > maxHeight
        val gap = 16.dp
        val n = step.options.size
        // 直拿：答案在下面、柴柴坐在答案後面；橫拿：柴柴在左邊
        val dogWide = min(maxWidth * 0.29f, maxHeight * 0.60f)
        val bWide = dogWide * 0.40f
        val edge = 22.dp
        val area = if (wide) maxWidth - edge * 2 - dogWide * 0.86f - bWide - gap else maxWidth - 36.dp
        val tile = min((area - gap * (n - 1)) / n, if (wide) maxHeight * 0.56f else maxHeight * 0.27f).coerceAtMost(280.dp)
        val tall = if (wide || n < 3) tile * 1.16f else tile * 1.34f
        val foot = if (wide) (maxHeight - tall) * 0.42f else 32.dp
        val dog = if (wide) dogWide else min(maxWidth * 0.77f, maxHeight - top - tall - foot)
        val dogBox = if (wide) Modifier.align(Alignment.BottomStart).padding(start = edge) else Modifier.align(Alignment.BottomStart).padding(start = 4.dp, bottom = foot + tall - dog * 0.085f)
        Image(painterResource(if (right) R.drawable.shiba_star else R.drawable.shiba_happy), null, dogBox.size(dog))
        // 喇叭在柴柴臉旁邊；答對後換成例詞的圖
        val b = if (wide) bWide else min(maxWidth * 0.26f, dog * 0.42f)
        val side = if (wide) Modifier.align(Alignment.BottomStart).padding(start = edge + dog * 0.86f, bottom = dog * 0.55f)
        else Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = foot + tall + dog * 0.44f)
        val prize = if (wide) Modifier.align(Alignment.BottomStart).padding(start = edge + dog * 0.55f, bottom = dog * 0.96f)
        else Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = foot + tall + dog * 0.78f)
        if (right) PopIn(0, prize) { Picture(z, b * 1.45f) }
        else Tile("再聽一次", null, side.size(b), RoundedCornerShape(b * 0.32f), 8.dp, onClick = { app.sound.pop(); app.sound.say(z.solo) }) { Icon(R.drawable.ic_voice, b * 0.64f) }
        Row(
            if (wide) Modifier.align(Alignment.BottomEnd).padding(end = edge, bottom = foot) else Modifier.align(Alignment.BottomCenter).padding(bottom = foot),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            step.options.forEach { o ->
                val isAnswer = o == z
                val alpha by animateFloatAsState(if (o in wrong) 0.35f else if (right && !isAnswer) 0.25f else 1f, tween(300), label = "fade")
                val grow by animateFloatAsState(if (right && isAnswer) 1.05f else 1f, spring(dampingRatio = 0.4f), label = "grow")
                val wiggle = pulse(isAnswer && !right && wrong.isNotEmpty(), 0.07f)
                Tile(
                    o.s, if (right && isAnswer) C.Correct else null,
                    Modifier.size(tile, tall).graphicsLayer { this.alpha = alpha; scaleX = grow * wiggle; scaleY = grow * wiggle },
                    RoundedCornerShape(tile * 0.18f), 9.dp, enabled = !right && o !in wrong, onClick = { pick(o) },
                ) { Glyph(o.s, tile * 0.82f) }
            }
        }
        if (right) Confetti(Modifier.fillMaxSize())
    }
}

// ─────────────── 4. 餵柴柴 ───────────────

@Composable
private fun Feed(app: App, next: () -> Unit) {
    val top = topSpace()
    val fly = remember { Animatable(0f) }
    var fed by remember { mutableStateOf(false) }
    var eaten by remember { mutableStateOf(false) }
    val chew = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Scene(horizon = 0.66f) {
        val bone = min(maxWidth * 0.3f, maxHeight * 0.24f)
        val dog = min(maxWidth * 0.9f, maxHeight - top - bone - 24.dp).coerceAtMost(maxHeight * 0.58f)
        Image(
            painterResource(if (fed) R.drawable.shiba_star else R.drawable.shiba_happy), null,
            Modifier.align(Alignment.BottomCenter).offset(y = dog * (if (fed) 0.075f else 0.03f)).size(dog).graphicsLayer {
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
                scaleY = 1f + chew.value * 0.03f; scaleX = 1f - chew.value * 0.015f
            },
        )
        if (!eaten) {
            val k = pulse(!fed, 0.12f)
            val from = top + 6.dp
            val to = maxHeight - dog * 0.62f - bone / 2
            Tile(
                "餵柴柴吃骨頭", null,
                Modifier.align(Alignment.TopCenter).size(bone).graphicsLayer {
                    translationY = (from + (to - from) * fly.value).toPx()
                    val s = k * (1f - 0.6f * fly.value)
                    scaleX = s; scaleY = s
                },
                CircleShape, enabled = !fed,
                onClick = {
                    fed = true
                    app.sound.pop()
                    scope.launch {
                        fly.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
                        eaten = true
                        app.sound.munch()
                        repeat(4) { chew.animateTo(1f, tween(120)); chew.animateTo(0f, tween(130)) }
                        app.sound.star()
                        delay(700)
                        next()
                    }
                },
            ) { Image(painterResource(R.drawable.bone), null, Modifier.size(bone * 0.7f)) }
        } else Confetti(Modifier.fillMaxSize())
    }
}

/** 上完一課：今天拿到的貼紙 */
@Composable
fun FinishScreen(app: App, got: List<Zy>, onHome: () -> Unit, onMore: () -> Unit) {
    LaunchedEffect(Unit) { app.sound.say("~300", "done") }
    DisposableEffect(Unit) { onDispose { app.sound.hush() } }
    Scene {
        val wide = maxWidth > maxHeight
        val cols = if (got.size <= 2) got.size.coerceAtLeast(1) else 3
        val rows = (got.size + cols - 1) / cols
        val pad = 20.dp
        val area = if (wide) maxWidth * 0.52f else maxWidth - pad * 2
        val btn = if (wide) min(maxHeight * 0.24f, 130.dp) else min(maxWidth * 0.28f, 150.dp)
        val tile = min((area - 14.dp * (cols - 1)) / cols, if (wide) (maxHeight - btn - 80.dp) / rows - 14.dp else maxHeight * 0.36f / rows - 14.dp).coerceAtMost(220.dp)
        val stickers = @Composable {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                got.chunked(cols).forEachIndexed { r, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        row.forEachIndexed { c, z -> PopIn(250 + 220 * (r * cols + c)) { Sticker(z, tile, true) { app.sound.pop(); app.sound.say(z.solo, "~250", z.phrase) } } }
                    }
                }
            }
        }
        val buttons = @Composable {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Tile("回首頁", null, Modifier.size(btn), RoundedCornerShape(btn * 0.28f), 9.dp, onClick = { app.sound.pop(); onHome() }) { Icon(R.drawable.ic_home, btn * 0.58f) }
                Tile("再玩一次", C.Red, Modifier.size(btn * 1.9f, btn), RoundedCornerShape(btn * 0.28f), 9.dp, onClick = { app.sound.pop(); onMore() }) { PlayMark(btn * 0.5f) }
            }
        }
        if (wide) {
            val dog = min(maxWidth * 0.38f, maxHeight * 0.8f)
            Image(painterResource(R.drawable.shiba_star), null, Modifier.align(Alignment.BottomStart).padding(start = maxWidth * 0.03f).size(dog))
            Column(
                Modifier.align(Alignment.CenterEnd).padding(end = maxWidth * 0.04f).width(area),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp),
            ) { stickers(); buttons() }
        } else {
            val foot = 36.dp
            val top = 44.dp
            val dog = min(maxWidth * 0.86f, maxHeight - top - (tile + 14.dp) * rows - btn - foot)
            Image(painterResource(R.drawable.shiba_star), null, Modifier.align(Alignment.BottomCenter).padding(bottom = foot + btn - dog * 0.085f).size(dog))
            Box(Modifier.align(Alignment.TopCenter).safe().padding(top = top)) { stickers() }
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = foot)) { buttons() }
        }
        Confetti(Modifier.fillMaxSize())
    }
}

/** 白色的播放三角形 */
@Composable
fun PlayMark(size: Dp) {
    Canvas(Modifier.size(size)) {
        val s = size.toPx()
        val p = Path().apply { moveTo(s * 0.26f, s * 0.16f); lineTo(s * 0.86f, s * 0.5f); lineTo(s * 0.26f, s * 0.84f); close() }
        drawPath(p, C.Cream)
        drawPath(p, C.Cream, style = Stroke(s * 0.14f, join = StrokeJoin.Round))
    }
}
