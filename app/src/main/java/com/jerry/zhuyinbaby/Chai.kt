package com.jerry.zhuyinbaby

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/** 3D 柴柴的動作。影格由 Blender 模型算好，尾巴左到右 9 格來回播放。ms 是每格的時間 */
enum class Chai(val ms: Int, vararg val ids: Int) {
    Idle(52, R.drawable.chai_idle_0, R.drawable.chai_idle_1, R.drawable.chai_idle_2, R.drawable.chai_idle_3, R.drawable.chai_idle_4, R.drawable.chai_idle_5, R.drawable.chai_idle_6, R.drawable.chai_idle_7, R.drawable.chai_idle_8),
    Blink(52, R.drawable.chai_blink_0, R.drawable.chai_blink_1, R.drawable.chai_blink_2, R.drawable.chai_blink_3, R.drawable.chai_blink_4, R.drawable.chai_blink_5, R.drawable.chai_blink_6, R.drawable.chai_blink_7, R.drawable.chai_blink_8),
    Laugh(36, R.drawable.chai_laugh_0, R.drawable.chai_laugh_1, R.drawable.chai_laugh_2, R.drawable.chai_laugh_3, R.drawable.chai_laugh_4, R.drawable.chai_laugh_5, R.drawable.chai_laugh_6, R.drawable.chai_laugh_7, R.drawable.chai_laugh_8),
    Want(36, R.drawable.chai_want_0, R.drawable.chai_want_1, R.drawable.chai_want_2, R.drawable.chai_want_3, R.drawable.chai_want_4, R.drawable.chai_want_5, R.drawable.chai_want_6, R.drawable.chai_want_7, R.drawable.chai_want_8),
    Five(40, R.drawable.chai_five_0, R.drawable.chai_five_1, R.drawable.chai_five_2, R.drawable.chai_five_3, R.drawable.chai_five_4, R.drawable.chai_five_5, R.drawable.chai_five_6, R.drawable.chai_five_7, R.drawable.chai_five_8),
    Chew(0, R.drawable.chai_chew),
    Sleep(0, R.drawable.chai_sleep),
}

private val cache = ConcurrentHashMap<Int, ImageBitmap>()
private fun frame(res: Resources, id: Int): ImageBitmap =
    cache.getOrPut(id) { BitmapFactory.decodeResource(res, id, BitmapFactory.Options().apply { inScaled = false }).asImageBitmap() }

/** 來回播放：0..n-1..0 */
fun pingPong(step: Long, n: Int): Int {
    if (n < 2) return 0
    val k = (step % (2 * n - 2)).toInt()
    return if (k < n) k else 2 * n - 2 - k
}

/** 會動的 3D 柴柴。腳貼齊底邊；squash 是咀嚼或呼吸時的壓扁量 */
@Composable
fun ChaiDog(pose: Chai, size: Dp, modifier: Modifier = Modifier, tint: ColorFilter? = null, squash: () -> Float = { 0f }) {
    val res = LocalContext.current.resources
    // 換動作時先把整組讀好再換，中間不會閃爍；第一次出現只讀中間那一格
    var shown by remember { mutableStateOf(pose) }
    var ready by remember { mutableStateOf(false) }
    var img by remember { mutableStateOf(frame(res, pose.ids[pose.ids.size / 2])) }
    LaunchedEffect(pose) {
        withContext(Dispatchers.Default) { (pose.ids.toList() + if (pose == Chai.Idle) Chai.Blink.ids.toList() else emptyList()).forEach { frame(res, it) } }
        shown = pose
        ready = true
    }
    LaunchedEffect(shown, ready) {
        if (!ready) return@LaunchedEffect
        // 先記住這次的動作：換動作時舊的迴圈還會再跑一格，不能讀到新動作
        val act = shown
        if (act.ms == 0) { img = frame(res, act.ids[0]); return@LaunchedEffect }
        val n = act.ids.size
        val start = withFrameMillis { it }
        while (true) withFrameMillis { now ->
            val t = now - start
            val k = pingPong(t / act.ms + n / 2, n)
            // 每 3.4 秒眨一次眼
            val closed = act == Chai.Idle && (t + 1200) % 3400 < 150
            img = frame(res, (if (closed) Chai.Blink else act).ids[k])
        }
    }
    Canvas(modifier.size(size)) {
        val s = this.size.width
        // 腳下的影子
        scale(1f, 0.16f, Offset(s * 0.5f, s * 0.955f)) {
            val r = s * 0.40f
            drawCircle(Brush.radialGradient(0f to Color(0x55203A2C), 0.6f to Color(0x33203A2C), 1f to Color.Transparent, center = Offset(s * 0.5f, s * 0.955f), radius = r), r, Offset(s * 0.5f, s * 0.955f))
        }
        val q = squash()
        scale(1f - q * 0.5f, 1f + q, Offset(s * 0.5f, s)) {
            drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset.Zero, IntSize(s.toInt(), s.toInt()), colorFilter = tint, filterQuality = FilterQuality.Medium)
        }
    }
}
