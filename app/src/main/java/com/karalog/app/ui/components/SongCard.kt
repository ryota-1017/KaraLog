package com.karalog.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karalog.app.data.model.SongWithStats
import com.karalog.app.ui.theme.*
import com.karalog.app.util.HapticHelper

/**
 * 落ち着いたモノトーン・スレート調のミニマルジャケットアート
 */
@Composable
fun SongArtworkBadge(
    title: String,
    genre: String,
    sizeDp: Int = 46,
    modifier: Modifier = Modifier
) {
    val (startColor, endColor) = genreGradientColors(genre)
    val initial = title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "♪"

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(colors = listOf(startColor, endColor))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.12f),
            modifier = Modifier
                .size((sizeDp * 0.65f).dp)
                .align(Alignment.BottomEnd)
                .offset(x = 4.dp, y = 4.dp)
        )
        Text(
            text = initial,
            fontSize = (sizeDp * 0.38f).sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF4F5F7)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SongCard(
    songWithStats: SongWithStats,
    onSongClick: () -> Unit,
    onKeepToggle: () -> Unit,
    onSingClick: () -> Unit,
    onAddToQueue: (() -> Unit)? = null,
    onDeleteSong: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val song = songWithStats.song
    var showListenSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showContextMenu by remember { mutableStateOf(false) }

    // スワイプアクション（右スワイプで予約追加 / 左スワイプでキープ切替）
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    if (onAddToQueue != null) {
                        HapticHelper.playClick(context)
                        onAddToQueue()
                    }
                    false // アクション実行後、カードを元の位置へ戻す
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    HapticHelper.playClick(context)
                    onKeepToggle()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = onAddToQueue != null,
        enableDismissFromEndToStart = true,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isStart = direction == SwipeToDismissBoxValue.StartToEnd
            val bgColor = if (direction == SwipeToDismissBoxValue.Settled) Color.Transparent else BgSecondary
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (isStart) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (isStart && onAddToQueue != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                            contentDescription = null,
                            tint = TextMain,
                            modifier = Modifier.size(18.dp)
                        )
                        Text("予約に追加", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextMain)
                    }
                } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            if (song.isKept) "キープ解除" else "キープ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Icon(
                            imageVector = if (song.isKept) Icons.Outlined.BookmarkBorder else Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = TextMain,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    ) {
        Box {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardBg,
                border = BorderStroke(1.dp, CardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Song Info Area (タップで歌唱 / 長押しでコンテキストメニュー)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .combinedClickable(
                                onClick = { onSongClick() },
                                onLongClick = {
                                    HapticHelper.playClick(context)
                                    showContextMenu = true
                                }
                            )
                            .padding(end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        SongArtworkBadge(
                            title = song.title,
                            genre = song.genre,
                            sizeDp = 46
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (song.artist.isNotEmpty()) song.artist else "アーティスト未設定",
                                fontSize = 12.sp,
                                color = TextSub,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            val hasMeta = song.genre.isNotEmpty() || songWithStats.maxScore != null || song.defaultKey != 0
                            if (hasMeta) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (song.genre.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = BgSecondary
                                        ) {
                                            Text(
                                                text = song.genre,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = TextSub,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    songWithStats.maxScore?.let { max ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (max >= 90.0) TextMain else BgSecondary
                                        ) {
                                            Text(
                                                text = "★ ${String.format("%.1f", max)}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (max >= 90.0) BgPrimary else TextMain,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    if (song.defaultKey != 0) {
                                        val keyStr = if (song.defaultKey > 0) "+${song.defaultKey}" else "${song.defaultKey}"
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = BgSecondary
                                        ) {
                                            Text(
                                                text = "Key $keyStr",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextMain,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Right Action Buttons
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (onAddToQueue != null) {
                            Surface(
                                shape = CircleShape,
                                color = BgSecondary,
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.size(32.dp),
                                onClick = onAddToQueue
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                        contentDescription = "予約ストックに追加",
                                        tint = TextMain,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = BgSecondary,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.size(32.dp),
                            onClick = { showListenSheet = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Headphones,
                                    contentDescription = "原曲を聴く",
                                    tint = TextSub,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // いいねのはじけ＋スプリングアニメーション付きキープボタン
                        KeepBurstButton(
                            isKept = song.isKept,
                            onClick = {
                                HapticHelper.playClick(context)
                                onKeepToggle()
                            },
                            sizeDp = 32.dp,
                            iconSizeDp = 16.dp
                        )

                        if (onDeleteSong != null) {
                            Surface(
                                shape = CircleShape,
                                color = BgSecondary,
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.size(32.dp),
                                onClick = { showDeleteDialog = true }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "曲を削除",
                                        tint = IconInactive,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 長押しコンテキストメニュー (Context Menu)
            DropdownMenu(
                expanded = showContextMenu,
                onDismissRequest = { showContextMenu = false },
                containerColor = SurfaceElevated,
                shape = RoundedCornerShape(16.dp)
            ) {
                DropdownMenuItem(
                    text = { Text("今すぐ歌う", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextMain) },
                    leadingIcon = { Icon(Icons.Default.Mic, contentDescription = null, tint = TextMain, modifier = Modifier.size(18.dp)) },
                    onClick = {
                        showContextMenu = false
                        onSingClick()
                    }
                )
                if (onAddToQueue != null) {
                    DropdownMenuItem(
                        text = { Text("予約ストックに追加", fontSize = 13.sp, color = TextMain) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = null, tint = TextMain, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            showContextMenu = false
                            onAddToQueue()
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text(if (song.isKept) "キープを外す" else "キープする", fontSize = 13.sp, color = TextMain) },
                    leadingIcon = {
                        Icon(
                            if (song.isKept) Icons.Outlined.BookmarkBorder else Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = TextMain,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        showContextMenu = false
                        onKeepToggle()
                    }
                )
                DropdownMenuItem(
                    text = { Text("原曲を聴く", fontSize = 13.sp, color = TextMain) },
                    leadingIcon = { Icon(Icons.Default.Headphones, contentDescription = null, tint = TextSub, modifier = Modifier.size(18.dp)) },
                    onClick = {
                        showContextMenu = false
                        showListenSheet = true
                    }
                )
                if (onDeleteSong != null) {
                    DropdownMenuItem(
                        text = { Text("削除する", fontSize = 13.sp, color = TextSub) },
                        leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = TextSub, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            showContextMenu = false
                            showDeleteDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showListenSheet) {
        ListenMusicSheet(
            song = song,
            onDismiss = { showListenSheet = false }
        )
    }

    if (showDeleteDialog && onDeleteSong != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = CardBg,
            titleContentColor = TextMain,
            textContentColor = TextSub,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text("曲を削除しますか？", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Text("「${song.title}」をライブラリから削除します。過去の採点記録も同時に削除されます。", fontSize = 13.sp)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteSong()
                    }
                ) {
                    Text("削除する", color = TextMain, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("キャンセル", color = TextSub)
                }
            }
        )
    }
}
