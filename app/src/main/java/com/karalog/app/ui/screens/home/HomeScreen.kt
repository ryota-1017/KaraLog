package com.karalog.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karalog.app.data.local.entity.SongEntity
import com.karalog.app.data.model.SingingRecordWithSong
import com.karalog.app.data.model.SongWithStats
import com.karalog.app.ui.components.AnimatedIntTicker
import com.karalog.app.ui.components.AtmosphericGlassCard
import com.karalog.app.ui.components.SongArtworkBadge
import com.karalog.app.ui.components.SongCard
import com.karalog.app.ui.components.StoriesActionTray
import com.karalog.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    recommendedSongs: List<SongWithStats>,
    keptSongs: List<SongWithStats>,
    rankingRecords: List<SingingRecordWithSong>,
    reservedQueue: List<SongEntity> = emptyList(),
    onSongClick: (SongEntity) -> Unit,
    onKeepToggle: (SongEntity) -> Unit,
    onSingClick: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit = {},
    onMoveQueueUp: (Int) -> Unit = {},
    onMoveQueueDown: (Int) -> Unit = {},
    onRemoveFromQueue: (Long) -> Unit = {},
    onDeleteSong: (Long) -> Unit = {},
    onSearchClick: () -> Unit,
    onBestClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("yyyy.M.d", Locale.JAPAN)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BgPrimary),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // 0. Quiet Atmospheric Glass Studio Dashboard Hero Card (ナンバーティッカー付き)
        item {
            val bestScore = rankingRecords.maxOfOrNull { it.record.score }
            val bestScoreStr = bestScore?.let { String.format("%.1f", it) } ?: "-"

            AtmosphericGlassCard(
                cornerRadius = 24.dp,
                elevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "KARAOKE STUDIO",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp,
                                    color = TextSub
                                )
                                Text(
                                    text = "マイライブラリ",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextMain,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = TextMain,
                                onClick = onSearchClick
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = BgPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "曲を探す",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BgPrimary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("収録曲", fontSize = 10.sp, color = TextSub, fontWeight = FontWeight.Medium)
                                AnimatedIntTicker(targetValue = recommendedSongs.size, fontSize = 18.sp, color = TextMain)
                            }
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("キープ", fontSize = 10.sp, color = TextSub, fontWeight = FontWeight.Medium)
                                AnimatedIntTicker(targetValue = keptSongs.size, fontSize = 18.sp, color = TextMain)
                            }
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("歌唱数", fontSize = 10.sp, color = TextSub, fontWeight = FontWeight.Medium)
                                AnimatedIntTicker(targetValue = rankingRecords.size, fontSize = 18.sp, color = TextMain)
                            }
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("自己ベスト", fontSize = 10.sp, color = TextSub, fontWeight = FontWeight.Medium)
                                Text(
                                    text = bestScoreStr,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = TextMain
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. 3D Circular Action Tray
        item {
            StoriesActionTray(
                onSearchClick = onSearchClick,
                onSingClick = { onSongClick(SongEntity(title = "フリー歌唱")) },
                onHistoryClick = onBestClick,
                onAddClick = onAddClick
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        // 1.5 Embla Carousel インスパイア：スワイプ式ピックアップ・カルーセル
        val carouselSongs = (keptSongs + recommendedSongs).distinctBy { it.song.id }.take(8)
        if (carouselSongs.size >= 2) {
            item {
                val pagerState = rememberPagerState(pageCount = { carouselSongs.size })
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PICKUP CAROUSEL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = TextSub
                        )
                        Text(
                            text = "${pagerState.currentPage + 1} / ${carouselSongs.size}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = TextSub
                        )
                    }

                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 10.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val item = carouselSongs[page]
                        val song = item.song
                        AtmosphericGlassCard(
                            cornerRadius = 20.dp,
                            elevation = 2.dp,
                            onClick = { onSongClick(song) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SongArtworkBadge(
                                    title = song.title,
                                    genre = song.genre,
                                    sizeDp = 46
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = song.artist.ifEmpty { song.genre },
                                        fontSize = 11.sp,
                                        color = TextSub,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = BgSecondary,
                                        border = BorderStroke(1.dp, CardBorder),
                                        onClick = { onAddToQueue(song) }
                                    ) {
                                        Text(
                                            text = "予約",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMain,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = TextMain,
                                        onClick = { onSingClick(song) }
                                    ) {
                                        Text(
                                            text = "歌う",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BgPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ページインジケータードット
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(carouselSongs.size) { i ->
                            val isSelected = pagerState.currentPage == i
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(4.dp)
                                    .width(if (isSelected) 16.dp else 5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (isSelected) TextMain else CardBorder)
                            )
                        }
                    }
                }
            }
        }

        // 2. 🎤 予約ストックリスト（順番入れ替え可能！）
        if (reservedQueue.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = TextMain,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.QueueMusic,
                                    contentDescription = null,
                                    tint = BgPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Text(
                            text = "予約ストック (${reservedQueue.size}曲)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                    }
                    Text(
                        text = "▲▼で順序入れ替え",
                        fontSize = 11.sp,
                        color = TextSub
                    )
                }
            }

            itemsIndexed(reservedQueue, key = { _, s -> "queue_${s.id}" }) { index, song ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardBg,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 3.dp)
                        .border(1.2.dp, CardBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Order Number badge
                        Surface(
                            shape = CircleShape,
                            color = if (index == 0) TextMain else BgSecondary,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (index == 0) BgPrimary else TextMain
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Title & Artist
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMain,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (song.artist.isNotEmpty()) {
                                Text(
                                    text = song.artist,
                                    fontSize = 11.sp,
                                    color = TextSub,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Reorder and Action Buttons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Move Up
                            if (index > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = BgSecondary,
                                    modifier = Modifier.size(28.dp),
                                    onClick = { onMoveQueueUp(index) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "上へ", tint = TextMain, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            // Move Down
                            if (index < reservedQueue.size - 1) {
                                Surface(
                                    shape = CircleShape,
                                    color = BgSecondary,
                                    modifier = Modifier.size(28.dp),
                                    onClick = { onMoveQueueDown(index) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "下へ", tint = TextMain, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            // Sing this song button
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = TextMain,
                                shadowElevation = 1.dp,
                                modifier = Modifier.height(28.dp),
                                onClick = {
                                    onRemoveFromQueue(song.id)
                                    onSingClick(song)
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text("歌う", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BgPrimary)
                                }
                            }

                            // Remove from queue button
                            Surface(
                                shape = CircleShape,
                                color = BgSecondary,
                                modifier = Modifier.size(28.dp),
                                onClick = { onRemoveFromQueue(song.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Close, contentDescription = "予約解除", tint = IconInactive, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // 3. キープ曲（歌いたい曲）
        if (keptSongs.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CardBg,
                            modifier = Modifier.size(22.dp).border(0.8.dp, CardBorder, CircleShape)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = TextMain,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Text(
                            text = "キープ曲 (${keptSongs.size}曲)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                    }
                    Text(
                        text = "タップで歌唱",
                        fontSize = 11.sp,
                        color = TextSub
                    )
                }
            }

            items(keptSongs.take(5), key = { it.song.id }) { item ->
                SongCard(
                    songWithStats = item,
                    onSongClick = { onSongClick(item.song) },
                    onKeepToggle = { onKeepToggle(item.song) },
                    onSingClick = { onSingClick(item.song) },
                    onAddToQueue = { onAddToQueue(item.song) },
                    onDeleteSong = { onDeleteSong(item.song.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // 4. オススメ曲 Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "オススメ曲",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
                Text(
                    text = "全曲を見る ➔",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSub,
                    modifier = Modifier.clickable { onSearchClick() }
                )
            }
        }

        items(recommendedSongs.take(4), key = { "rec_${it.song.id}" }) { item ->
            SongCard(
                songWithStats = item,
                onSongClick = { onSongClick(item.song) },
                onKeepToggle = { onKeepToggle(item.song) },
                onSingClick = { onSingClick(item.song) },
                onAddToQueue = { onAddToQueue(item.song) },
                onDeleteSong = { onDeleteSong(item.song.id) }
            )
        }

        // 5. 過去のランキング Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CardBg,
                    modifier = Modifier.size(22.dp).border(0.8.dp, CardBorder, CircleShape)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = TextMain,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Text(
                    text = "過去のランキング",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
            }
        }

        if (rankingRecords.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardBg,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("歌唱記録がまだありません", fontSize = 12.sp, color = TextSub)
                    }
                }
            }
        } else {
            val topRankings = rankingRecords.sortedByDescending { it.record.score }.take(5)
            items(topRankings.mapIndexed { index, item -> Pair(index + 1, item) }) { (rank, item) ->
                val rec = item.record
                val dateStr = dateFormat.format(Date(rec.date))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardBg,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Rank Circle Badge (Monochrome Hierarchy)
                        Surface(
                            shape = CircleShape,
                            color = if (rank == 1) TextMain else BgSecondary,
                            border = if (rank == 1) null else BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$rank",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (rank == 1) BgPrimary else TextMain
                                )
                            }
                        }

                        SongArtworkBadge(
                            title = item.songTitle,
                            genre = "J-POP",
                            sizeDp = 44
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.songTitle.ifEmpty { "不明な曲" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextMain
                                )
                                if (item.songArtist.isNotEmpty()) {
                                    Text(
                                        text = " · " + item.songArtist,
                                        fontSize = 12.sp,
                                        color = TextSub
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = dateStr,
                                    fontSize = 11.sp,
                                    color = TextSub
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = BgSecondary,
                                    modifier = Modifier.border(0.6.dp, CardBorder, RoundedCornerShape(6.dp))
                                ) {
                                    Text(
                                        text = rec.machineType,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSub,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        // Score Pill Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BgSecondary,
                            modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = String.format("%.1f 点", rec.score),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = TextMain,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatItem(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            color = if (highlight) Color(0xFFFDE68A) else Color.White
        )
    }
}
