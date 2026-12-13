package com.karalog.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.karalog.app.data.local.entity.SongEntity
import com.karalog.app.data.model.SingingRecordWithSong
import com.karalog.app.data.model.SongWithStats
import com.karalog.app.ui.theme.*

/**
 * DESIGN.md (Atmospheric Glass × shadcn/ui):
 * 落ち着いたモノトーンの半透明ガラス質感＋上端ヘアライン光沢ボーダーを備えた共通コンテナ。
 */
@Composable
fun AtmosphericGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = IsDarkTheme
    val glassBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF232328).copy(alpha = 0.92f),
                    Color(0xFF16161A).copy(alpha = 0.88f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFFFF).copy(alpha = 0.96f),
                    Color(0xFFF6F6F8).copy(alpha = 0.90f)
                )
            )
        }
    }
    val rimBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.04f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color(0xFFDADAE0).copy(alpha = 0.85f)
                )
            )
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, rimBrush),
            shadowElevation = elevation,
            onClick = onClick
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glassBrush),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, rimBrush),
            shadowElevation = elevation
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glassBrush),
                content = content
            )
        }
    }
}

/**
 * Recharts インスパイア:
 * 採点スコア推移を滑らかなベジェ曲線＋グラデーション面積＋平均線＋最高点リングで描画するモノトーンチャート。
 */
@Composable
fun ScoreTrendChart(
    records: List<SingingRecordWithSong>,
    modifier: Modifier = Modifier
) {
    // 古い順（左→右）で直近12件を表示
    val points = remember(records) {
        records.sortedBy { it.record.date }.takeLast(12)
    }
    if (points.size < 2) return

    val scores = remember(points) { points.map { it.record.score } }
    val minScore = remember(scores) { (scores.minOrNull() ?: 70.0).coerceAtMost(85.0) - 2.0 }
    val maxScore = remember(scores) { ((scores.maxOrNull() ?: 100.0) + 1.5).coerceAtMost(100.0) }
    val avgScore = remember(scores) { scores.average() }
    val bestScore = remember(scores) { scores.maxOrNull() ?: 0.0 }
    val bestIdx = remember(scores) { scores.indexOfLast { it == bestScore } }

    val animProgress = remember(points) { Animatable(0f) }
    LaunchedEffect(points) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
    }

    val lineColor = TextMain
    val subLineColor = TextSub.copy(alpha = 0.45f)
    val bgDotColor = CardBg

    AtmosphericGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        cornerRadius = 20.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SCORE TREND",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = TextSub
                    )
                    Text(
                        text = "直近${points.size}曲のスコア推移",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("平均", fontSize = 9.sp, color = TextSub)
                        Text(
                            text = String.format("%.2f", avgScore),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = TextSub
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("最高", fontSize = 9.sp, color = TextSub)
                        Text(
                            text = String.format("%.2f", bestScore),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = TextMain
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                val padX = 10.dp.toPx()
                val padY = 10.dp.toPx()
                val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                val chartH = (size.height - padY * 2).coerceAtLeast(1f)
                val span = (maxScore - minScore).coerceAtLeast(1.0)

                fun yFor(score: Double): Float {
                    val norm = ((score - minScore) / span).coerceIn(0.0, 1.0).toFloat()
                    return padY + chartH * (1f - norm)
                }

                // 平均スコアの点線ガイド
                val avgY = yFor(avgScore)
                drawLine(
                    color = subLineColor,
                    start = Offset(padX, avgY),
                    end = Offset(size.width - padX, avgY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )

                val stepX = chartW / (scores.size - 1).coerceAtLeast(1)
                val progress = animProgress.value
                val coords = scores.mapIndexed { i, sc ->
                    val targetY = yFor(sc)
                    val animatedY = padY + chartH - (padY + chartH - targetY) * progress
                    Offset(padX + stepX * i, animatedY)
                }

                // 滑らかなベジェ曲線パス
                val strokePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val ctrlX = (p0.x + p1.x) / 2f
                        cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(coords.last().x, padY + chartH)
                    lineTo(coords.first().x, padY + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.16f),
                            lineColor.copy(alpha = 0.0f)
                        ),
                        startY = padY,
                        endY = padY + chartH
                    )
                )

                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                )

                // 各データポイントのドット（最高点は二重リング強調）
                coords.forEachIndexed { idx, pt ->
                    if (idx == bestIdx) {
                        drawCircle(
                            color = lineColor.copy(alpha = 0.20f),
                            radius = 7.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = lineColor,
                            radius = 4.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = bgDotColor,
                            radius = 1.8.dp.toPx(),
                            center = pt
                        )
                    } else {
                        drawCircle(
                            color = lineColor,
                            radius = 2.6.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }
        }
    }
}

/**
 * cmdk インスパイア:
 * どの画面からでも開けるクイックコマンドパレット＆曲名即時ジャンプモーダル。
 */
private data class QuickCommandItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val keywords: String,
    val onExecute: () -> Unit
)

@Composable
fun QuickCommandPaletteDialog(
    songs: List<SongWithStats>,
    isSessionActive: Boolean,
    onDismiss: () -> Unit,
    onGoHome: () -> Unit,
    onGoSearch: () -> Unit,
    onGoHistory: () -> Unit,
    onGoSettings: () -> Unit,
    onStartOrFinish: () -> Unit,
    onSelectSongToSing: (SongEntity) -> Unit,
    onRandomSing: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val commands = remember(isSessionActive) {
        listOf(
            QuickCommandItem(
                id = "home",
                title = "ホームに戻る",
                subtitle = "ダッシュボードと予約リストを表示",
                icon = Icons.Outlined.Home,
                keywords = "home ホーム 戻る トップ",
                onExecute = { onDismiss(); onGoHome() }
            ),
            QuickCommandItem(
                id = "search",
                title = "曲を探す・フィルター",
                subtitle = "3,500曲ライブラリから検索＆絞り込み",
                icon = Icons.Outlined.Search,
                keywords = "search 検索 探す フィルター",
                onExecute = { onDismiss(); onGoSearch() }
            ),
            QuickCommandItem(
                id = "random",
                title = "おまかせランダム選曲",
                subtitle = "ライブラリから1曲ランダムに歌う",
                icon = Icons.Outlined.Shuffle,
                keywords = "random ランダム ガチャ おまかせ",
                onExecute = { onDismiss(); onRandomSing() }
            ),
            QuickCommandItem(
                id = "history",
                title = "歌唱履歴・スコア推移",
                subtitle = "今日のセトリとスコアグラフを確認",
                icon = Icons.Outlined.History,
                keywords = "history 履歴 スコア グラフ セトリ",
                onExecute = { onDismiss(); onGoHistory() }
            ),
            QuickCommandItem(
                id = "session",
                title = if (isSessionActive) "カラオケを終了する" else "カラオケを開始する",
                subtitle = if (isSessionActive) "本日のサマリーを確認して終了" else "機種を選択してセッション開始",
                icon = if (isSessionActive) Icons.Outlined.StopCircle else Icons.Outlined.PlayArrow,
                keywords = "start finish 開始 終了 カラオケ セッション",
                onExecute = { onDismiss(); onStartOrFinish() }
            ),
            QuickCommandItem(
                id = "settings",
                title = "設定を開く",
                subtitle = "テーマ切替・機種・深夜3時リセット",
                icon = Icons.Outlined.Tune,
                keywords = "settings 設定 テーマ ダーク ライト",
                onExecute = { onDismiss(); onGoSettings() }
            )
        )
    }

    val filteredCommands = remember(query, commands) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) commands
        else commands.filter {
            it.title.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.keywords.lowercase().contains(q)
        }
    }

    val matchedSongs = remember(query, songs) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else songs.asSequence()
            .filter {
                it.song.title.lowercase().contains(q) ||
                    it.song.artist.lowercase().contains(q)
            }
            .take(8)
            .toList()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AtmosphericGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(max = 520.dp),
            cornerRadius = 24.dp,
            elevation = 10.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUICK COMMAND",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        color = TextSub
                    )
                    Surface(
                        shape = CircleShape,
                        color = BgSecondary,
                        modifier = Modifier.size(30.dp),
                        onClick = onDismiss
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "閉じる",
                                tint = TextMain,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            "機能や曲名・アーティスト名を入力...",
                            fontSize = 13.sp,
                            color = TextSub
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = TextSub,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TextMain,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = CardBg,
                        unfocusedContainerColor = CardBg,
                        focusedTextColor = TextMain,
                        unfocusedTextColor = TextMain
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (filteredCommands.isNotEmpty()) {
                        item {
                            Text(
                                text = "アクション",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSub,
                                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(filteredCommands, key = { it.id }) { cmd ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BgSecondary.copy(alpha = 0.6f))
                                    .clickable(onClick = cmd.onExecute)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(CardBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = cmd.icon,
                                        contentDescription = null,
                                        tint = TextMain,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cmd.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMain
                                    )
                                    Text(
                                        text = cmd.subtitle,
                                        fontSize = 11.sp,
                                        color = TextSub,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (matchedSongs.isNotEmpty()) {
                        item {
                            Text(
                                text = "一致した曲（タップで今すぐ歌う）",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSub,
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp)
                            )
                        }
                        items(matchedSongs, key = { "song_${it.song.id}" }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CardBg)
                                    .clickable {
                                        onDismiss()
                                        onSelectSongToSing(item.song)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MusicNote,
                                    contentDescription = null,
                                    tint = TextMain,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.song.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.song.artist,
                                        fontSize = 11.sp,
                                        color = TextSub,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
