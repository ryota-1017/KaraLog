package com.karalog.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karalog.app.data.model.SongWithStats
import com.karalog.app.ui.theme.*

/**
 * ジャンルに応じたグラデーション・ジャケット風サムネイル（SongCard・SearchScreen 共通利用）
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
            tint = Color.White.copy(alpha = 0.18f),
            modifier = Modifier
                .size((sizeDp * 0.65f).dp)
                .align(Alignment.BottomEnd)
                .offset(x = 4.dp, y = 4.dp)
        )
        Text(
            text = initial,
            fontSize = (sizeDp * 0.40f).sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
    }
}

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
    val song = songWithStats.song
    var showListenSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardBg,
        border = BorderStroke(1.dp, CardBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Song Info Area (Clickable to inspect / sing)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSongClick() }
                    .padding(end = 8.dp),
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

                    // メタ情報チップ行（ジャンル・最高スコア・キー）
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
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSub,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            songWithStats.maxScore?.let { max ->
                                val isHigh = max >= 90.0
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isHigh) AccentGold.copy(alpha = 0.16f) else AccentSoft
                                ) {
                                    Text(
                                        text = "★ ${String.format("%.1f", max)}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isHigh) AccentGold else AccentPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            if (song.defaultKey != 0) {
                                val keyStr = if (song.defaultKey > 0) "+${song.defaultKey}" else "${song.defaultKey}"
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = AccentSoft
                                ) {
                                    Text(
                                        text = "Key $keyStr",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentPrimary,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Right Action Buttons (Clean, no double borders!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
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

                Surface(
                    shape = CircleShape,
                    color = if (song.isKept) AccentRose else BgSecondary,
                    border = if (song.isKept) null else BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.size(32.dp),
                    onClick = onKeepToggle
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (song.isKept) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "キープ",
                            tint = if (song.isKept) Color.White else IconInactive,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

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
                    Text("削除する", color = AccentRose, fontWeight = FontWeight.Bold)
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
