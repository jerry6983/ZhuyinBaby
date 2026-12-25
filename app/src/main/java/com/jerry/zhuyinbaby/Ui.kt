package com.jerry.zhuyinbaby

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import kotlin.math.min
import kotlin.random.Random

/** GPT 設計 A「柴柴的繪本」：米白紙、綠山丘、大太陽、磚紅按鈕，和「心算小達人」同一家 */
object C {
    val Red = Color(0xFFD4543A)
    val RedEdge = Color(0xFFA83B2B)
    val Ink = Color(0xFF233B33)
    val Brown = Color(0xFF5E5135)
    val Cream = Color(0xFFFFF9E7)
    val Plaque = Color(0xFFFFF3D0)
    val PlaqueEdge = Color(0xFFD5C69C)
    val PlaqueLine = Color(0xFFEADCB9)
    val White = Color(0xFFFFFDF3)
    val Gold = Color(0xFFF2C75C)
    val Sun = Color(0xFFF6D67C)
    val Green = Color(0xFF38684F)
    val Hill = Color(0xFF6DA878)
    val HillFront = Color(0xFF93BE92)
    val Groove = Color(0xFFD7D0B8)
    val Unpainted = Color(0xFFDCE3CC)
    val Correct = Color(0xFFCFE6C2)
    val Paper = Brush.verticalGradient(0f to Color(0xFFFFF9E7), 0.68f to Color(0xFFF7EDCF), 1f to Color(0xFFECDFBD))
    val PaperTile = Brush.linearGradient(listOf(Color(0xFFFFFDF3), Color(0xFFF7E9C5)))
    val Rainbow = listOf(Color(0xFFE8503A), Color(0xFFF39A2B), Color(0xFFF2C52E), Color(0xFF57B05A), Color(0xFF3D9BD1), Color(0xFF9466C9))

    private val groups = listOf(
        "ㄅㄆㄇㄈ" to 0xFFC2432D, "ㄉㄊㄋㄌ" to 0xFFC86512, "ㄍㄎㄏ" to 0xFF8D6A00, "ㄐㄑㄒ" to 0xFF3E8440, "ㄓㄔㄕㄖ" to 0xFF1D7F78,
        "ㄗㄘㄙ" to 0xFF2574B0, "ㄧㄨㄩ" to 0xFF5A59B5, "ㄚㄛㄜㄝ" to 0xFF8E4BA8, "ㄞㄟㄠㄡ" to 0xFFBC3F7A, "ㄢㄣㄤㄥㄦ" to 0xFF8A5230,
    )

    /** 同一組注音同一個顏色 */
    fun of(z: Zy): Color = Color(groups.first { z.s in it.first }.second)
}

val Huninn = FontFamily(Font(R.font.huninn))
val BaseText = TextStyle(fontFamily = Huninn, color = C.Ink, platformStyle = PlatformTextStyle(includeFontPadding = false))

/** 固定大小的字，不跟系統字級放大（注音要剛好放進牌子裡） */
val Dp.fixedSp: TextUnit
    @Composable get() = with(LocalDensity.current) { toSp() }

@Composable
fun Glyph(text: String, size: Dp, color: Color = C.Ink, modifier: Modifier = Modifier) {
    Text(text, modifier, fontSize = size.fixedSp, lineHeight = size.fixedSp, color = color, style = BaseText, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
}

@Composable
fun Icon(@DrawableRes id: Int, size: Dp, modifier: Modifier = Modifier) {
    Image(painterResource(id), null, modifier.size(size))
}

@Composable
fun Picture(z: Zy, size: Dp, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val id = remember(z) { ctx.resources.getIdentifier("w%02d".format(java.util.Locale.ROOT, z.n), "drawable", ctx.packageName) }
    Image(painterResource(id), z.word, modifier.size(size))
}

/** 有厚度、按下去會縮一下的牌子。color 不給就是米白厚紙牌 */
@Composable
fun Tile(
    label: String,
    color: Color?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    depth: Dp = 7.dp,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val down by src.collectIsPressedAsState()
    val k by animateFloatAsState(if (down) 0.93f else 1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium), label = "press")
    val edge = when (color) {
        null -> C.PlaqueEdge
        C.Red -> C.RedEdge
        Color.Transparent -> Color.Transparent
        else -> lerp(color, Color(0xFF4A3410), 0.24f)
    }
    Box(
        modifier.graphicsLayer { scaleX = k; scaleY = k }.clip(shape).background(edge)
            .clickable(src, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(bottom = depth).clip(shape)
            .then(if (color == null) Modifier.background(C.PaperTile).border(3.dp, C.White, shape) else Modifier.background(color)),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

/** 方形小按鈕（左上角的回家） */
@Composable
fun RoundButton(@DrawableRes icon: Int, label: String, size: Dp = 64.dp, onClick: () -> Unit) {
    Tile(label, null, Modifier.size(size), RoundedCornerShape(size * 0.34f), 6.dp, onClick = onClick) { Icon(icon, size * 0.6f) }
}

/** 要按住 3 秒才有反應，擋住小朋友 */
@Composable
fun HoldButton(@DrawableRes icon: Int, label: String, size: Dp = 60.dp, tint: Color = C.Plaque, onHeld: () -> Unit) {
    var held by remember { mutableStateOf(false) }
    val ring = remember { Animatable(0f) }
    val go by rememberUpdatedState(onHeld)
    LaunchedEffect(held) {
        if (held) {
            ring.animateTo(1f, tween(((1f - ring.value) * 3000).toInt(), easing = LinearEasing))
            go()
            ring.snapTo(0f)
            held = false
        } else ring.animateTo(0f, tween(200))
    }
    Box(
        Modifier.size(size).semantics { contentDescription = "$label，按住 3 秒" }
            .pointerInput(Unit) { detectTapGestures(onPress = { held = true; tryAwaitRelease(); held = false }) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(size)) {
            val w = 6.dp.toPx()
            drawCircle(tint, size.toPx() / 2 - w)
            drawArc(C.Red, -90f, 360f * ring.value, false, Offset(w / 2, w / 2), Size(size.toPx() - w, size.toPx() - w), style = Stroke(w, cap = StrokeCap.Round))
        }
        Icon(icon, size * 0.46f)
    }
}

/** 一直輕輕放大縮小，提示「點這裡」 */
@Composable
fun pulse(on: Boolean = true, amount: Float = 0.06f): Float {
    if (!on) return 1f
    val t = rememberInfiniteTransition(label = "pulse")
    val v by t.animateFloat(1f, 1f + amount, infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    return v
}

/** 出現時彈一下 */
@Composable
fun PopIn(delayMs: Int = 0, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delayMs.toLong())
        a.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 320f))
    }
    Box(modifier.graphicsLayer { scaleX = a.value; scaleY = a.value; alpha = a.value.coerceIn(0f, 1f) }, contentAlignment = Alignment.Center, content = content)
}

/** 綵帶：從中間噴出來再掉下去 */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val t = remember { Animatable(0f) }
    val bits = remember { List(34) { Triple(Random.nextFloat() * 2 - 1, Random.nextFloat(), Random.nextInt(6)) } }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(1500, easing = LinearEasing)) }
    Canvas(modifier) {
        val v = t.value
        if (v >= 1f) return@Canvas
        bits.forEach { (dx, up, c) ->
            val x = size.width / 2 + dx * size.width * 0.55f * (1 - (1 - v) * (1 - v))
            val y = size.height * 0.45f - (0.25f + up * 0.45f) * size.height * v * 1.6f + size.height * 1.1f * v * v
            drawCircle(C.Rainbow[c].copy(alpha = (1.6f - 1.6f * v).coerceIn(0f, 1f)), (5 + 5 * up).dp.toPx(), Offset(x, y))
        }
    }
}

/** 前面那座山丘的頂端比後面的低多少（畫面高度的比例） */
const val HILL_GAP = 0.115f
private const val HILL_ARC = 0.13f

private fun DrawScope.hill(left: Float, right: Float, top: Float, color: Color, rim: Color) {
    val x = size.width * left
    val w = size.width * (right - left)
    val y = size.height * top
    val arc = size.height * HILL_ARC
    fun shape(grow: Float, c: Color) {
        drawOval(c, Offset(x - grow, y - grow), Size(w + grow * 2, arc * 2 + grow * 2))
        drawRect(c, Offset(x - grow, y + arc), Size(w + grow * 2, size.height))
    }
    shape(4.dp.toPx(), rim)
    shape(0f, color)
}

/** 繪本場景：天空、一顆大太陽、兩層剪紙山丘。behind 會夾在兩座山丘中間（柴柴坐在山丘後面） */
@Composable
fun Scene(
    modifier: Modifier = Modifier,
    horizon: Float = 0.588f,
    night: Boolean = false,
    behind: (@Composable BoxWithConstraintsScope.() -> Unit)? = null,
    content: @Composable BoxWithConstraintsScope.() -> Unit,
) {
    val sky = if (night) Brush.verticalGradient(listOf(Color(0xFF1B2B4B), Color(0xFF33496B))) else C.Paper
    val rim = if (night) Color(0xFF7F97AE) else C.White
    val back = if (night) Color(0xFF2F5450) else C.Hill
    val front = if (night) Color(0xFF3D6A5E) else C.HillFront
    BoxWithConstraints(modifier.fillMaxSize().background(sky)) {
        Canvas(Modifier.fillMaxSize()) {
            val r = min(size.width * 0.256f, size.height * 0.19f)
            val c = Offset(size.width * 0.82f - r * 0.56f, size.height * 0.112f + r)
            if (night) {
                drawCircle(Color(0xFFFFE9A8), r * 0.7f, c)
                drawCircle(Color(0xFF22345A), r * 0.6f, Offset(c.x - r * 0.32f, c.y - r * 0.16f))
            } else {
                drawCircle(Color(0xFFF0CB69), r, c)
                drawCircle(C.Sun, r * 0.96f, Offset(c.x - r * 0.04f, c.y - r * 0.04f))
            }
            hill(-0.385f, 1.10f, horizon, back, rim)
        }
        behind?.invoke(this)
        Canvas(Modifier.fillMaxSize()) { hill(-0.155f, 1.435f, horizon + HILL_GAP, front, rim) }
        content()
    }
}
