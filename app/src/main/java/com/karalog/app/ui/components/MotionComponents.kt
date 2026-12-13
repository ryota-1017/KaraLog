package com.karalog.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karalog.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * ナンバーティッカー (Number Ticker):
 * 数値が変わったときに0または前回値から滑らかにカウントアップするアニメーション。
 */
@Composable
fun AnimatedIntTicker(
    targetValue: Int,
    fontSize: TextUnit = 17.sp,
    fontWeight: FontWeight = FontWeight.Black,
    color: Color = TextMain,
    suffix: String = "",
    modifier: Modifier = Modifier
) {
    val animated by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "intTicker"
    )
    Text(
        text = "$animated$suffix",
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = FontFamily.Monospace,
        color = color,
        modifier = modifier
    )
}

@Composable
fun AnimatedDoubleTicker(
    targetValue: Double,
    decimals: Int = 3,
    fontSize: TextUnit = 46.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    color: Color = TextMain,
    letterSpacing: TextUnit = (-1).sp,
    modifier: Modifier = Modifier
) {
    val animatable = remember { Animatable(0f) }
    LaunchedEffect(targetValue) {
        animatable.animateTo(
            targetValue = targetValue.toFloat(),
            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
        )
    }
    Text(
        text = String.format("%.${decimals}f", animatable.value.toDouble()),
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = FontFamily.Monospace,
        color = color,
        letterSpacing = letterSpacing,
        modifier = modifier
    )
}

/**
 * いいねのはじけ＋スプリングアニメーション (Like Burst + Spring):
 * キープ（ブックマーク）ボタンをタップすると、スプリングで弾みつつ繊細なモノトーンパーティクルがはじける。
 */
@Composable
fun KeepBurstButton(
    isKept: Boolean,
    onClick: () -> Unit,
    sizeDp: Dp = 32.dp,
    iconSizeDp: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    var burstTrigger by remember { mutableStateOf(0) }
    val burstProgress = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val particleColor = TextMain

    LaunchedEffect(burstTrigger) {
        if (burstTrigger > 0) {
            scale.snapTo(0.72f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    LaunchedEffect(burstTrigger, isKept) {
        if (burstTrigger > 0 && isKept) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier.size(sizeDp + 8.dp),
        contentAlignment = Alignment.Center
    ) {
        // パーティクルのはじけ描画
        if (burstProgress.value > 0f && burstProgress.value < 1f) {
            val p = burstProgress.value
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension * 0.56f
                val count = 8
                for (i in 0 until count) {
                    val angle = (i * (360.0 / count)) * PI / 180.0
                    val r = maxRadius * p
                    val cx = center.x + (cos(angle) * r).toFloat()
                    val cy = center.y + (sin(angle) * r).toFloat()
                    val dotRadius = (2.6.dp.toPx()) * (1f - p)
                    drawCircle(
                        color = particleColor.copy(alpha = (1f - p) * 0.85f),
                        radius = dotRadius.coerceAtLeast(0.5f),
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = if (isKept) TextMain else BgSecondary,
            border = if (isKept) null else BorderStroke(1.dp, CardBorder),
            modifier = Modifier
                .size(sizeDp)
                .scale(scale.value),
            onClick = {
                burstTrigger++
                onClick()
            }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isKept) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "キープ",
                    tint = if (isKept) BgPrimary else IconInactive,
                    modifier = Modifier.size(iconSizeDp)
                )
            }
        }
    }
}

/**
 * パルスアニメーション (Pulse Animation):
 * セッション中・歌唱中を静かに伝えるモノトーン呼吸ドット。
 */
@Composable
fun PulseDot(
    color: Color = TextMain,
    sizeDp: Dp = 7.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier.size(sizeDp * 2.2f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .scale(pulseScale)
                .alpha(pulseAlpha)
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(sizeDp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * プログレスバー (Animated Score Progress Bar):
 * スコア（0〜100点）に応じて滑らかに伸びるミニマルモノトーンバー。
 */
@Composable
fun AnimatedScoreProgressBar(
    score: Double,
    modifier: Modifier = Modifier
) {
    val targetFraction = ((score - 60.0) / 40.0).coerceIn(0.05, 1.0).toFloat()
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "scoreBar"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(BgSecondary)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFraction)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(TextMain)
        )
    }
}

/**
 * コンフェッティ (Confetti):
 * 自己ベスト更新・90点以上達成時に上品なモノトーン＆シルバーの紙吹雪が舞うオーバーレイ。
 */
private data class ConfettiPiece(
    val xFraction: Float,
    val speed: Float,
    val sizeDp: Float,
    val initialRotation: Float,
    val spinSpeed: Float,
    val swayAmplitude: Float,
    val shadeIndex: Int
)

@Composable
fun ConfettiOverlay(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val pieces = remember {
        val rnd = Random(System.currentTimeMillis())
        List(36) {
            ConfettiPiece(
                xFraction = rnd.nextFloat(),
                speed = 0.65f + rnd.nextFloat() * 0.7f,
                sizeDp = 5f + rnd.nextFloat() * 5f,
                initialRotation = rnd.nextFloat() * 360f,
                spinSpeed = (rnd.nextFloat() - 0.5f) * 360f,
                swayAmplitude = 10f + rnd.nextFloat() * 18f,
                shadeIndex = rnd.nextInt(4)
            )
        }
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
    }

    val palette = if (isDark) {
        listOf(Color(0xFFFFFFFF), Color(0xFFD0D4DC), Color(0xFF989DA8), Color(0xFFE5DFD0))
    } else {
        listOf(Color(0xFF141517), Color(0xFF4A4D55), Color(0xFF8C909A), Color(0xFF2E3036))
    }

    if (progress.value < 1f) {
        val t = progress.value
        Canvas(modifier = modifier.fillMaxSize()) {
            val fadeAlpha = if (t > 0.7f) ((1f - t) / 0.3f).coerceIn(0f, 1f) else 1f
            pieces.forEach { p ->
                val y = (-20f) + (size.height + 60f) * (t * p.speed).coerceAtMost(1.2f)
                val x = size.width * p.xFraction + sin(t * 6.0 * PI + p.initialRotation).toFloat() * p.swayAmplitude
                val px = p.sizeDp.dp.toPx()
                val color = palette[p.shadeIndex].copy(alpha = fadeAlpha * 0.85f)
                rotate(degrees = p.initialRotation + p.spinSpeed * t, pivot = Offset(x, y)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(x - px / 2f, y - px * 0.3f),
                        size = Size(px, px * 0.55f)
                    )
                }
            }
        }
    }
}

/**
 * スタッガーアニメーション (Stagger Animation):
 * 先頭のアイテム群がわずかな時間差でふわっと浮かび上がる。
 */
@Composable
fun StaggeredFadeSlideIn(
    index: Int,
    content: @Composable () -> Unit
) {
    val visible = remember { mutableStateOf(index > 8) }
    LaunchedEffect(Unit) {
        if (index <= 8) {
            delay((index * 28L).coerceAtMost(220L))
            visible.value = true
        }
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible.value) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "staggerAlpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible.value) 0f else 14f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "staggerOffset"
    )
    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offsetY
        }
    ) {
        content()
    }
}

/**
 * シェイクアニメーション (Shake Animation):
 * 入力エラー時などに要素を左右にブルッと軽く揺らすモディファイア。
 */
fun Modifier.shakeOnTrigger(trigger: Int): Modifier = composed {
    val offsetX = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            val pattern = listOf(-14f, 14f, -10f, 10f, -5f, 5f, 0f)
            for (target in pattern) {
                offsetX.animateTo(target, animationSpec = tween(38))
            }
        }
    }
    this.graphicsLayer { translationX = offsetX.value }
}
