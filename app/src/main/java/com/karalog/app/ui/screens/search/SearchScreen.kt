package com.karalog.app.ui.screens.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karalog.app.data.local.entity.SongEntity
import com.karalog.app.data.model.SongWithStats
import com.karalog.app.ui.components.KeepBurstButton
import com.karalog.app.ui.components.ListenMusicSheet
import com.karalog.app.ui.components.SongArtworkBadge
import com.karalog.app.ui.components.StaggeredFadeSlideIn
import com.karalog.app.ui.components.shakeOnTrigger
import com.karalog.app.ui.theme.*
import com.karalog.app.util.HapticHelper
import com.karalog.app.util.IntentHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class SongSortOption(val label: String, val shortLabel: String) {
    RECOMMENDED("おすすめ・更新順", "おすすめ"),
    TITLE_ASC("曲名順 (あ→ん / A→Z)", "曲名順"),
    ARTIST_ASC("アーティスト名順", "歌手名順"),
    SCORE_DESC("最高スコアが高い順", "高スコア"),
    SING_COUNT_DESC("歌唱回数が多い順", "よく歌う"),
    RECENT_SUNG("最近歌った順", "最近歌った"),
    KEY_DESC("設定キーが高い順", "キー順"),
    SHUFFLE("ランダムシャッフル", "ランダム")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    songsWithStats: List<SongWithStats>,
    onSongClick: (SongEntity) -> Unit,
    onKeepToggle: (SongEntity) -> Unit,
    onSingClick: (SongEntity) -> Unit,
    onAddOrEditSong: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit = {},
    onDeleteSong: (Long) -> Unit = {},
    initialCategory: String = "ALL",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedMachine by remember { mutableStateOf("ALL") }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedGenre by remember { mutableStateOf("ALL") }
    var selectedScoreFilter by remember { mutableStateOf("ALL") }
    var onlyWithKey by remember { mutableStateOf(false) }
    var onlyWithLink by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(SongSortOption.RECOMMENDED) }
    var shuffleSeed by remember { mutableStateOf(0) }
    var isRefreshing by remember { mutableStateOf(false) }

    var showSortSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var editingSong by remember { mutableStateOf<SongEntity?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var listeningSong by remember { mutableStateOf<SongEntity?>(null) }
    var songToDelete by remember { mutableStateOf<SongEntity?>(null) }

    fun showSnack(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
        }
    }

    val genreCounts = remember(songsWithStats) {
        songsWithStats
            .map { it.song.genre.trim() }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
    }

    val activeFilterCount = remember(
        selectedMachine, selectedGenre, selectedScoreFilter, onlyWithKey, onlyWithLink
    ) {
        var count = 0
        if (selectedMachine != "ALL") count++
        if (selectedGenre != "ALL") count++
        if (selectedScoreFilter != "ALL") count++
        if (onlyWithKey) count++
        if (onlyWithLink) count++
        count
    }

    val hasAnyFilter = searchQuery.isNotBlank() || selectedCategory != "ALL" || activeFilterCount > 0

    val filteredSongs = remember(
        songsWithStats,
        searchQuery,
        selectedMachine,
        selectedCategory,
        selectedGenre,
        selectedScoreFilter,
        onlyWithKey,
        onlyWithLink,
        sortOption,
        shuffleSeed
    ) {
        val q = searchQuery.trim().lowercase()
        val filtered = songsWithStats.filter { item ->
            val song = item.song
            val matchesQuery = q.isEmpty() ||
                song.title.lowercase().contains(q) ||
                song.artist.lowercase().contains(q) ||
                song.genre.lowercase().contains(q) ||
                song.requestNumber.lowercase().contains(q)

            val matchesMachine = when (selectedMachine) {
                "DAM" -> song.isDamAvailable
                "JOY" -> song.isJoysoundAvailable
                else -> true
            }

            val matchesGenre = selectedGenre == "ALL" || song.genre.equals(selectedGenre, ignoreCase = true)

            val matchesCategory = when (selectedCategory) {
                "KEPT" -> song.isKept
                "SUNG" -> item.singCount > 0
                "UNSUNG" -> item.singCount == 0
                "HIGH90" -> (item.maxScore ?: 0.0) >= 90.0
                "WARMUP" -> song.stageTag == "WARMUP"
                "BEST" -> song.stageTag == "BEST" || (item.maxScore ?: 0.0) >= 90.0
                "CLIMAX" -> song.stageTag == "CLIMAX"
                "PRACTICE" -> song.stageTag == "PRACTICE"
                else -> true
            }

            val matchesScore = when (selectedScoreFilter) {
                "SUNG" -> item.singCount > 0
                "UNSUNG" -> item.singCount == 0
                "SCORE90" -> (item.maxScore ?: 0.0) >= 90.0
                "SCORE95" -> (item.maxScore ?: 0.0) >= 95.0
                else -> true
            }

            val matchesKey = !onlyWithKey || song.defaultKey != 0
            val matchesLink = !onlyWithLink || song.spotifyUrl.isNotBlank() || song.youtubeMusicUrl.isNotBlank()

            matchesQuery && matchesMachine && matchesGenre && matchesCategory && matchesScore && matchesKey && matchesLink
        }

        when (sortOption) {
            SongSortOption.RECOMMENDED -> filtered
            SongSortOption.TITLE_ASC -> filtered.sortedBy { it.song.title.lowercase() }
            SongSortOption.ARTIST_ASC -> filtered.sortedWith(
                compareBy<SongWithStats> { it.song.artist.isBlank() }
                    .thenBy { it.song.artist.lowercase() }
                    .thenBy { it.song.title.lowercase() }
            )
            SongSortOption.SCORE_DESC -> filtered.sortedWith(
                compareByDescending<SongWithStats> { it.maxScore ?: -1.0 }
                    .thenByDescending { it.singCount }
            )
            SongSortOption.SING_COUNT_DESC -> filtered.sortedWith(
                compareByDescending<SongWithStats> { it.singCount }
                    .thenByDescending { it.maxScore ?: -1.0 }
            )
            SongSortOption.RECENT_SUNG -> filtered.sortedWith(
                compareByDescending<SongWithStats> { it.lastSungDate ?: 0L }
                    .thenByDescending { it.song.updatedAt }
            )
            SongSortOption.KEY_DESC -> filtered.sortedWith(
                compareByDescending<SongWithStats> { it.song.defaultKey != 0 }
                    .thenByDescending { it.song.defaultKey }
            )
            SongSortOption.SHUFFLE -> filtered.shuffled(Random(shuffleSeed))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BgPrimary)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search & Filter Control Header (Quiet Monochrome)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgPrimary)
                    .padding(top = 6.dp, bottom = 6.dp)
            ) {
                // 1. Minimal Search Capsule
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardBg,
                    border = BorderStroke(
                        width = if (searchQuery.isNotEmpty()) 1.4.dp else 1.dp,
                        color = if (searchQuery.isNotEmpty()) TextMain else CardBorder
                    ),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = if (searchQuery.isNotEmpty()) TextMain else TextSub,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "曲名・歌手名・ジャンル・リンクで検索 (${songsWithStats.size}曲)",
                                    fontSize = 13.sp,
                                    color = TextSub,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextMain
                                ),
                                cursorBrush = SolidColor(TextMain),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (searchQuery.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = BgSecondary,
                                modifier = Modifier.size(26.dp),
                                onClick = { searchQuery = "" }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "クリア",
                                        tint = TextMain,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Link Detect Bar
                val isSpotify = IntentHelper.isSpotifyUrl(searchQuery)
                val isYtMusic = IntentHelper.isYouTubeMusicUrl(searchQuery)
                if (isSpotify || isYtMusic) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BgSecondary,
                        border = BorderStroke(1.dp, TextMain),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        onClick = {
                            val newSong = if (isSpotify) {
                                SongEntity(title = "", spotifyUrl = searchQuery.trim())
                            } else {
                                SongEntity(title = "", youtubeMusicUrl = searchQuery.trim())
                            }
                            editingSong = newSong
                            showEditDialog = true
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isSpotify) "Spotifyリンクを検出" else "YouTube Musicリンクを検出",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMain
                            )
                            Text(
                                text = "このリンクで登録 →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                        }
                    }
                }

                // 2. Sort / Filter / Shuffle / Add Toolbar (Monochrome)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isSortActive = sortOption != SongSortOption.RECOMMENDED
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSortActive) TextMain else CardBg,
                        border = if (isSortActive) null else BorderStroke(1.dp, CardBorder),
                        onClick = {
                            HapticHelper.playClick(context)
                            showSortSheet = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "並び替え",
                                tint = if (isSortActive) BgPrimary else TextMain,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = sortOption.shortLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSortActive) BgPrimary else TextMain
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeFilterCount > 0) TextMain else CardBg,
                        border = if (activeFilterCount > 0) null else BorderStroke(1.dp, CardBorder),
                        onClick = {
                            HapticHelper.playClick(context)
                            showFilterSheet = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "絞り込み",
                                tint = if (activeFilterCount > 0) BgPrimary else TextMain,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (activeFilterCount > 0) "絞り込み ($activeFilterCount)" else "絞り込み",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeFilterCount > 0) BgPrimary else TextMain
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (sortOption == SongSortOption.SHUFFLE) TextMain else CardBg,
                        border = if (sortOption == SongSortOption.SHUFFLE) null else BorderStroke(1.dp, CardBorder),
                        onClick = {
                            HapticHelper.playClick(context)
                            sortOption = SongSortOption.SHUFFLE
                            shuffleSeed = Random.nextInt()
                            showSnack("曲をランダムにシャッフルしました")
                        }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "シャッフル",
                                tint = if (sortOption == SongSortOption.SHUFFLE) BgPrimary else TextMain,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BgSecondary,
                        border = BorderStroke(1.dp, CardBorder),
                        onClick = {
                            HapticHelper.playClick(context)
                            editingSong = SongEntity(title = searchQuery.trim())
                            showEditDialog = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = TextMain,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "登録",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                        }
                    }
                }

                // 3. 横スクロール・ジャンルピル
                if (genreCounts.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            val isSel = selectedGenre == "ALL"
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) TextMain else CardBg,
                                border = if (isSel) null else BorderStroke(1.dp, CardBorder),
                                onClick = {
                                    HapticHelper.playClick(context)
                                    selectedGenre = "ALL"
                                }
                            ) {
                                Text(
                                    text = "全ジャンル",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) BgPrimary else TextSub,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                        }

                        items(genreCounts) { (genre, count) ->
                            val isSel = selectedGenre == genre
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) TextMain else CardBg,
                                border = if (isSel) null else BorderStroke(1.dp, CardBorder),
                                onClick = {
                                    HapticHelper.playClick(context)
                                    selectedGenre = if (isSel) "ALL" else genre
                                }
                            ) {
                                Text(
                                    text = "$genre ($count)",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) BgPrimary else TextSub,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                }

                // 4. 横スクロール・ステージ＆ステータスフィルターピル
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val quickCategories = listOf(
                        "ALL" to "すべて",
                        "KEPT" to "キープ",
                        "SUNG" to "歌唱済み",
                        "UNSUNG" to "未歌唱",
                        "HIGH90" to "90点以上",
                        "WARMUP" to "序盤",
                        "BEST" to "勝負曲",
                        "CLIMAX" to "終盤",
                        "PRACTICE" to "練習中"
                    )
                    items(quickCategories) { (code, label) ->
                        val isSelected = selectedCategory == code
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) TextMain else BgSecondary,
                            border = if (isSelected) null else BorderStroke(1.dp, CardBorder),
                            onClick = {
                                HapticHelper.playClick(context)
                                selectedCategory = code
                            }
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                color = if (isSelected) BgPrimary else TextSub,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // 5. ヒット件数 ＆ フィルターリセット行
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredSongs.size}件を表示" +
                            if (filteredSongs.size != songsWithStats.size) " / 全${songsWithStats.size}曲" else "",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSub
                    )
                    if (hasAnyFilter || sortOption != SongSortOption.RECOMMENDED) {
                        Text(
                            text = "条件をリセット",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain,
                            modifier = Modifier.clickable {
                                HapticHelper.playClick(context)
                                searchQuery = ""
                                selectedMachine = "ALL"
                                selectedCategory = "ALL"
                                selectedGenre = "ALL"
                                selectedScoreFilter = "ALL"
                                onlyWithKey = false
                                onlyWithLink = false
                                sortOption = SongSortOption.RECOMMENDED
                            }
                        )
                    }
                }
            }

            // 6. プルトゥリフレッシュ対応 Search Results List
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    scope.launch {
                        isRefreshing = true
                        HapticHelper.playClick(context)
                        delay(420)
                        sortOption = SongSortOption.SHUFFLE
                        shuffleSeed = Random.nextInt()
                        isRefreshing = false
                        showSnack("リストをランダムに更新しました")
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .background(BgPrimary)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp, top = 2.dp)
                ) {
                    if (filteredSongs.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = IconInactive,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (searchQuery.isEmpty()) "条件に一致する曲がありません" else "「$searchQuery」に一致する曲は見つかりませんでした",
                                    fontSize = 13.sp,
                                    color = TextSub,
                                    textAlign = TextAlign.Center
                                )
                                if (searchQuery.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = TextMain,
                                        shadowElevation = 2.dp,
                                        onClick = {
                                            editingSong = SongEntity(title = searchQuery.trim())
                                            showEditDialog = true
                                        }
                                    ) {
                                        Text(
                                            text = "「$searchQuery」を新規登録する",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BgPrimary,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(filteredSongs, key = { _, item -> item.song.id }) { index, item ->
                            val song = item.song
                            StaggeredFadeSlideIn(index = index) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = CardBg,
                                    border = BorderStroke(1.dp, CardBorder),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 11.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onSongClick(song) },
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
                                                    text = if (song.artist.isNotEmpty()) song.artist else "アーティスト未設定",
                                                    fontSize = 12.sp,
                                                    color = TextSub,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(top = 1.dp)
                                                )

                                                Spacer(modifier = Modifier.height(5.dp))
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
                                                    item.maxScore?.let { max ->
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
                                                    if (item.singCount > 0) {
                                                        Text(
                                                            text = "${item.singCount}回",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = TextSub
                                                        )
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
                                                    if (song.requestNumber.isNotEmpty()) {
                                                        Text(
                                                            text = "#${song.requestNumber}",
                                                            fontSize = 9.sp,
                                                            fontFamily = FontFamily.Monospace,
                                                            color = TextSub
                                                        )
                                                    }
                                                }
                                            }

                                            // 歌うボタン（落ち着いたモノトーンメインCTA）
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = TextMain,
                                                shadowElevation = 2.dp,
                                                modifier = Modifier.height(34.dp),
                                                onClick = {
                                                    HapticHelper.playClick(context)
                                                    onSingClick(song)
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Mic,
                                                        contentDescription = null,
                                                        tint = BgPrimary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = "歌う",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = BgPrimary
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = BgSecondary,
                                                border = BorderStroke(1.dp, CardBorder),
                                                onClick = {
                                                    HapticHelper.playClick(context)
                                                    listeningSong = song
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Headphones,
                                                        contentDescription = "原曲を聴く",
                                                        tint = TextSub,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "原曲を聴く",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = TextSub
                                                    )
                                                }
                                            }

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = BgSecondary,
                                                    border = BorderStroke(1.dp, CardBorder),
                                                    modifier = Modifier.size(30.dp),
                                                    onClick = {
                                                        HapticHelper.playClick(context)
                                                        onAddToQueue(song)
                                                        showSnack("「${song.title}」を予約ストックに追加しました")
                                                    }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.AutoMirrored.Filled.PlaylistAdd,
                                                            contentDescription = "予約に追加",
                                                            tint = TextMain,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }

                                                // いいねのはじけ＋スプリング付きキープボタン
                                                KeepBurstButton(
                                                    isKept = song.isKept,
                                                    onClick = {
                                                        HapticHelper.playClick(context)
                                                        onKeepToggle(song)
                                                    },
                                                    sizeDp = 30.dp,
                                                    iconSizeDp = 15.dp
                                                )

                                                Surface(
                                                    shape = CircleShape,
                                                    color = BgSecondary,
                                                    border = BorderStroke(1.dp, CardBorder),
                                                    modifier = Modifier.size(30.dp),
                                                    onClick = {
                                                        HapticHelper.playClick(context)
                                                        editingSong = song
                                                        showEditDialog = true
                                                    }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.Default.Edit,
                                                            contentDescription = "編集",
                                                            tint = IconInactive,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }

                                                Surface(
                                                    shape = CircleShape,
                                                    color = BgSecondary,
                                                    border = BorderStroke(1.dp, CardBorder),
                                                    modifier = Modifier.size(30.dp),
                                                    onClick = {
                                                        HapticHelper.playClick(context)
                                                        songToDelete = song
                                                    }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            Icons.Default.DeleteOutline,
                                                            contentDescription = "曲を削除",
                                                            tint = IconInactive,
                                                            modifier = Modifier.size(15.dp)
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
                }
            }
        }

        // フローティング・モノトーン Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
        ) { data ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = TextMain,
                shadowElevation = 6.dp
            ) {
                Text(
                    text = data.visuals.message,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BgPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                )
            }
        }
    }

    // ====== 並び替えボトムシート (Monochrome) ======
    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            containerColor = CardBg,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text("並び替え", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextMain)
                Text("曲の表示順を選択してください", fontSize = 12.sp, color = TextSub, modifier = Modifier.padding(top = 2.dp, bottom = 14.dp))

                SongSortOption.entries.forEach { option ->
                    val isSel = sortOption == option
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) BgSecondary else Color.Transparent,
                        border = if (isSel) BorderStroke(1.dp, CardBorder) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        onClick = {
                            HapticHelper.playClick(context)
                            sortOption = option
                            if (option == SongSortOption.SHUFFLE) {
                                shuffleSeed = Random.nextInt()
                            }
                            showSortSheet = false
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.label,
                                fontSize = 14.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) TextMain else TextSub
                            )
                            if (isSel) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = TextMain, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // ====== 詳細フィルターボトムシート (Monochrome) ======
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = CardBg,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("詳細フィルター", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextMain)
                        Text("${filteredSongs.size}件が一致しています", fontSize = 12.sp, color = TextSub, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(
                        onClick = {
                            HapticHelper.playClick(context)
                            selectedMachine = "ALL"
                            selectedGenre = "ALL"
                            selectedScoreFilter = "ALL"
                            onlyWithKey = false
                            onlyWithLink = false
                        }
                    ) {
                        Text("リセット", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("対応機種", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSub)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "全機種", "DAM" to "DAM", "JOY" to "JOYSOUND").forEach { (code, label) ->
                            val isSel = selectedMachine == code
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) TextMain else BgSecondary,
                                border = if (isSel) null else BorderStroke(1.dp, CardBorder),
                                onClick = { selectedMachine = code }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) BgPrimary else TextMain,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("歌唱履歴・スコア", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSub)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "ALL" to "すべて",
                            "SUNG" to "歌唱済みのみ",
                            "UNSUNG" to "まだ歌ってない",
                            "SCORE90" to "90点以上",
                            "SCORE95" to "95点以上"
                        ).forEach { (code, label) ->
                            val isSel = selectedScoreFilter == code
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) TextMain else BgSecondary,
                                border = if (isSel) null else BorderStroke(1.dp, CardBorder),
                                onClick = { selectedScoreFilter = code }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) BgPrimary else TextMain,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("その他の条件", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSub)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (onlyWithKey) TextMain else BgSecondary,
                            border = if (onlyWithKey) null else BorderStroke(1.dp, CardBorder),
                            onClick = { onlyWithKey = !onlyWithKey }
                        ) {
                            Text(
                                text = "キー設定ありのみ",
                                fontSize = 12.sp,
                                fontWeight = if (onlyWithKey) FontWeight.Bold else FontWeight.Medium,
                                color = if (onlyWithKey) BgPrimary else TextMain,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (onlyWithLink) TextMain else BgSecondary,
                            border = if (onlyWithLink) null else BorderStroke(1.dp, CardBorder),
                            onClick = { onlyWithLink = !onlyWithLink }
                        ) {
                            Text(
                                text = "試聴リンクありのみ",
                                fontSize = 12.sp,
                                fontWeight = if (onlyWithLink) FontWeight.Bold else FontWeight.Medium,
                                color = if (onlyWithLink) BgPrimary else TextMain,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (genreCounts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ジャンル", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSub)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            val isAllGenre = selectedGenre == "ALL"
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isAllGenre) TextMain else BgSecondary,
                                border = if (isAllGenre) null else BorderStroke(1.dp, CardBorder),
                                onClick = { selectedGenre = "ALL" }
                            ) {
                                Text(
                                    text = "すべて",
                                    fontSize = 11.sp,
                                    fontWeight = if (isAllGenre) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isAllGenre) BgPrimary else TextMain,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                            genreCounts.forEach { (genre, count) ->
                                val isSel = selectedGenre == genre
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) TextMain else BgSecondary,
                                    border = if (isSel) null else BorderStroke(1.dp, CardBorder),
                                    onClick = { selectedGenre = if (isSel) "ALL" else genre }
                                ) {
                                    Text(
                                        text = "$genre ($count)",
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) BgPrimary else TextMain,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = TextMain,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    onClick = { showFilterSheet = false }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${filteredSongs.size}件を表示する",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BgPrimary
                        )
                    }
                }
            }
        }
    }

    // 試聴シート
    if (listeningSong != null) {
        ListenMusicSheet(
            song = listeningSong!!,
            onDismiss = { listeningSong = null }
        )
    }

    // 曲の削除確認ダイアログ
    if (songToDelete != null) {
        val s = songToDelete!!
        AlertDialog(
            onDismissRequest = { songToDelete = null },
            shape = RoundedCornerShape(22.dp),
            title = { Text("曲の削除", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextMain) },
            text = { Text("「${s.title}」をライブラリから削除しますか？", fontSize = 13.sp, color = TextSub) },
            confirmButton = {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TextMain,
                    onClick = {
                        onDeleteSong(s.id)
                        songToDelete = null
                        showSnack("「${s.title}」を削除しました")
                    }
                ) {
                    Text(
                        "削除する",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BgPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { songToDelete = null }) {
                    Text("キャンセル", fontSize = 12.sp, color = TextSub)
                }
            },
            containerColor = CardBg
        )
    }

    // 曲の登録・編集ダイアログ（空欄エラー時のシェイクアニメーション付き）
    if (showEditDialog && editingSong != null) {
        val target = editingSong!!
        var titleInput by remember { mutableStateOf(target.title) }
        var artistInput by remember { mutableStateOf(target.artist) }
        var genreInput by remember { mutableStateOf(target.genre) }
        var keyInput by remember { mutableStateOf(target.defaultKey) }
        var reqInput by remember { mutableStateOf(target.requestNumber) }
        var damInput by remember { mutableStateOf(target.isDamAvailable) }
        var joyInput by remember { mutableStateOf(target.isJoysoundAvailable) }
        var stageInput by remember { mutableStateOf(target.stageTag) }
        var spotifyInput by remember { mutableStateOf(target.spotifyUrl) }
        var ytMusicInput by remember { mutableStateOf(target.youtubeMusicUrl) }
        var titleShakeTrigger by remember { mutableStateOf(0) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = if (target.id == 0L) "新しい曲を登録" else "楽曲の編集",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("曲名 (必須)") },
                        isError = titleShakeTrigger > 0 && titleInput.isBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shakeOnTrigger(titleShakeTrigger)
                    )
                    OutlinedTextField(
                        value = artistInput,
                        onValueChange = { artistInput = it },
                        label = { Text("アーティスト名") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = genreInput,
                        onValueChange = { genreInput = it },
                        label = { Text("ジャンル (例: J-POP, ロック, アニソン)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("マイキー設定:", fontSize = 12.sp, color = TextSub)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = BgSecondary,
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.size(32.dp),
                                onClick = { keyInput-- }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = when {
                                    keyInput == 0 -> "±0"
                                    keyInput > 0 -> "+$keyInput"
                                    else -> "$keyInput"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain,
                                modifier = Modifier.width(34.dp),
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = CircleShape,
                                color = BgSecondary,
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.size(32.dp),
                                onClick = { keyInput++ }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reqInput,
                        onValueChange = { reqInput = it },
                        label = { Text("デンモク予約番号") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = spotifyInput,
                        onValueChange = { spotifyInput = it },
                        label = { Text("Spotifyリンク (任意)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://open.spotify.com/...", fontSize = 11.sp) }
                    )
                    OutlinedTextField(
                        value = ytMusicInput,
                        onValueChange = { ytMusicInput = it },
                        label = { Text("YouTube Musicリンク (任意)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://music.youtube.com/...", fontSize = 11.sp) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("配信機種:", fontSize = 12.sp, color = TextSub)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = damInput, onCheckedChange = { damInput = it })
                            Text("DAM", fontSize = 12.sp, color = TextMain)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = joyInput, onCheckedChange = { joyInput = it })
                            Text("JOY", fontSize = 12.sp, color = TextMain)
                        }
                    }
                }
            },
            confirmButton = {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = TextMain,
                    shadowElevation = 2.dp,
                    onClick = {
                        if (titleInput.isNotBlank()) {
                            onAddOrEditSong(
                                target.copy(
                                    title = titleInput.trim(),
                                    artist = artistInput.trim(),
                                    genre = genreInput.trim(),
                                    defaultKey = keyInput,
                                    requestNumber = reqInput.trim(),
                                    isDamAvailable = damInput,
                                    isJoysoundAvailable = joyInput,
                                    stageTag = stageInput,
                                    spotifyUrl = spotifyInput.trim(),
                                    youtubeMusicUrl = ytMusicInput.trim()
                                )
                            )
                            showEditDialog = false
                            showSnack("曲を保存しました")
                        } else {
                            HapticHelper.playClick(context)
                            titleShakeTrigger++
                        }
                    }
                ) {
                    Text(
                        text = "保存する",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BgPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("キャンセル", fontSize = 12.sp, color = TextSub)
                }
            },
            containerColor = CardBg
        )
    }
}
