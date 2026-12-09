package com.karalog.app.data.local

import com.karalog.app.data.local.dao.SingingRecordDao
import com.karalog.app.data.local.dao.SongDao
import com.karalog.app.data.local.entity.SingingRecordEntity
import com.karalog.app.data.local.entity.SongEntity
import com.karalog.app.data.repository.KaraLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongMatchingHelperTest {

    @Test
    fun isSameSong_matchesArtistBlankAndVariantTitles() {
        val seed = SongEntity(
            title = "奏 (かなで)",
            artist = "スキマスイッチ",
            requestNumber = "1650-70",
            duration = "5:28",
            stageTag = "BEST"
        )

        // タイトル一致＋アーティスト未入力
        assertTrue(SongMatchingHelper.isSameSong(SongEntity(title = "奏", artist = ""), seed))
        // タイトルカッコ省略＋アーティスト一致
        assertTrue(SongMatchingHelper.isSameSong(SongEntity(title = "奏", artist = "スキマスイッチ"), seed))
        // 全角スペース・大文字小文字の違い
        val seedEng = SongEntity(title = "Bling-Bang-Bang-Born", artist = "Creepy Nuts")
        assertTrue(
            SongMatchingHelper.isSameSong(
                SongEntity(title = "bling bang bang born", artist = "creepy　nuts"),
                seedEng
            )
        )
    }

    @Test
    fun popularSongsSeed_hasNoDuplicatesAndContains2500Songs() {
        val seeds = PopularSongsSeed.POPULAR_RANKING_SONGS
        assertEquals(2500, seeds.size)

        val seen = mutableSetOf<Pair<String, String>>()
        val duplicates = mutableListOf<String>()
        for (song in seeds) {
            val key = SongMatchingHelper.normalize(song.title) to SongMatchingHelper.normalize(song.artist)
            if (!seen.add(key)) {
                duplicates.add("${song.title} / ${song.artist}")
            }
        }
        assertTrue("Duplicate songs found: $duplicates", duplicates.isEmpty())
    }

    @Test
    fun isSameSong_doesNotMergeDifferentArtistsWithSameTitle() {
        val seed = SongEntity(title = "HANABI", artist = "Mr.Children")
        val otherArtistSong = SongEntity(title = "HANABI", artist = "浜崎あゆみ")

        assertFalse(SongMatchingHelper.isSameSong(otherArtistSong, seed))
    }

    @Test
    fun syncPopularSongs_migratesUserRecordsAndSettingsToNewSeedSong() = runBlocking {
        val fakeSongDao = InMemorySongDao()
        val fakeRecordDao = InMemorySingingRecordDao()
        val repo = KaraLogRepository(fakeSongDao, fakeRecordDao, database = null)

        // アプデ前：ユーザーが手動登録した曲（アーティスト空欄＆表記揺れの2件）と歌唱記録
        val oldId1 = fakeSongDao.insertSong(
            SongEntity(
                title = "怪獣の花唄",
                artist = "",
                defaultKey = 2,
                isKept = true,
                memo = "サビは裏声",
                spotifyUrl = "https://open.spotify.com/track/user-saved",
                createdAt = 1000L,
                updatedAt = 2000L
            )
        )
        val oldId2 = fakeSongDao.insertSong(
            SongEntity(
                title = "怪獣の花唄",
                artist = "vaundy",
                defaultKey = 0,
                isKept = false,
                memo = "ラスサビ盛り上げ",
                createdAt = 1500L,
                updatedAt = 1800L
            )
        )
        fakeRecordDao.insertRecord(SingingRecordEntity(songId = oldId1, score = 94.5, keyChange = 2))
        fakeRecordDao.insertRecord(SingingRecordEntity(songId = oldId2, score = 96.2, keyChange = 2))

        // 同名異曲（移行されてはいけない）
        val unrelatedId = fakeSongDao.insertSong(SongEntity(title = "HANABI", artist = "浜崎あゆみ"))
        fakeRecordDao.insertRecord(SingingRecordEntity(songId = unrelatedId, score = 91.0))

        // アプデ後のシード曲リスト
        val newSeeds = listOf(
            SongEntity(
                title = "怪獣の花唄",
                artist = "Vaundy",
                duration = "3:45",
                requestNumber = "4894-32",
                stageTag = "CLIMAX"
            ),
            SongEntity(
                title = "HANABI",
                artist = "Mr.Children",
                duration = "5:43",
                requestNumber = "2340-10",
                stageTag = "BEST"
            )
        )

        val result = repo.syncPopularSongs(seedSongs = newSeeds, force = true)

        assertEquals(1, result.addedCount) // Mr.Children の HANABI のみ純増
        assertEquals(1, result.migratedSongsCount) // 怪獣の花唄 が統合移行
        assertEquals(2, result.migratedRecordsCount) // 2件の歌唱記録がすべて移行

        val activeSongs = fakeSongDao.getAllActiveSongsOnce()
        // 怪獣の花唄(新), HANABI(浜崎あゆみ), HANABI(Mr.Children) の3曲
        assertEquals(3, activeSongs.size)

        val migratedKaiju = activeSongs.first { it.title == "怪獣の花唄" }
        assertEquals("Vaundy", migratedKaiju.artist)
        assertEquals("4894-32", migratedKaiju.requestNumber)
        assertEquals("3:45", migratedKaiju.duration)
        assertEquals(2, migratedKaiju.defaultKey)
        assertTrue(migratedKaiju.isKept)
        assertEquals("https://open.spotify.com/track/user-saved", migratedKaiju.spotifyUrl)
        assertTrue(migratedKaiju.memo.contains("サビは裏声"))
        assertTrue(migratedKaiju.memo.contains("ラスサビ盛り上げ"))
        assertEquals(1000L, migratedKaiju.createdAt)

        // 旧IDの記録は0件、新IDに2件すべて移行されていること
        assertEquals(0, fakeRecordDao.countRecordsForSong(oldId1))
        assertEquals(0, fakeRecordDao.countRecordsForSong(oldId2))
        assertEquals(2, fakeRecordDao.countRecordsForSong(migratedKaiju.id))

        // 同名異曲（浜崎あゆみ）の記録は無傷であること
        assertEquals(1, fakeRecordDao.countRecordsForSong(unrelatedId))
    }

    private class InMemorySongDao : SongDao {
        private var nextId = 1L
        private val items = mutableListOf<SongEntity>()
        private val flow = MutableStateFlow<List<SongEntity>>(emptyList())

        private fun publish() {
            flow.value = items.filter { !it.isTrashed }
        }

        override fun getAllActiveSongs(): Flow<List<SongEntity>> = flow
        override suspend fun getAllActiveSongsOnce(): List<SongEntity> = items.filter { !it.isTrashed }
        override fun getKeptSongs(): Flow<List<SongEntity>> = MutableStateFlow(items.filter { !it.isTrashed && it.isKept })
        override suspend fun getSongById(id: Long): SongEntity? = items.find { it.id == id }
        override suspend fun getSongByTitleAndArtist(title: String, artist: String): SongEntity? =
            items.find { !it.isTrashed && it.title.trim().equals(title.trim(), true) && it.artist.trim().equals(artist.trim(), true) }
        override fun getTrashSongs(): Flow<List<SongEntity>> = MutableStateFlow(items.filter { it.isTrashed })
        override suspend fun insertSong(song: SongEntity): Long {
            val id = if (song.id == 0L) nextId++ else song.id
            items.removeAll { it.id == id }
            items.add(song.copy(id = id))
            publish()
            return id
        }
        override suspend fun insertSongs(songs: List<SongEntity>) {
            songs.forEach { insertSong(it) }
        }
        override suspend fun updateSong(song: SongEntity) {
            val idx = items.indexOfFirst { it.id == song.id }
            if (idx >= 0) items[idx] = song
            publish()
        }
        override suspend fun updateKeptStatus(songId: Long, isKept: Boolean) {
            items.find { it.id == songId }?.let { updateSong(it.copy(isKept = isKept)) }
        }
        override suspend fun updateDefaultKey(songId: Long, key: Int) {
            items.find { it.id == songId }?.let { updateSong(it.copy(defaultKey = key)) }
        }
        override suspend fun moveToTrash(id: Long) {
            items.find { it.id == id }?.let { updateSong(it.copy(isTrashed = true)) }
        }
        override suspend fun restoreFromTrash(id: Long) {
            items.find { it.id == id }?.let { updateSong(it.copy(isTrashed = false)) }
        }
        override suspend fun deletePermanently(id: Long) {
            items.removeAll { it.id == id }
            publish()
        }
        override suspend fun emptyTrash() {
            items.removeAll { it.isTrashed }
            publish()
        }
        override suspend fun deleteAll() {
            items.clear()
            publish()
        }
    }

    private class InMemorySingingRecordDao : SingingRecordDao {
        private var nextId = 1L
        private val items = mutableListOf<SingingRecordEntity>()
        private val flow = MutableStateFlow<List<SingingRecordEntity>>(emptyList())

        private fun publish() {
            flow.value = items.filter { !it.isTrashed }
        }

        override fun getAllActiveRecords(): Flow<List<SingingRecordEntity>> = flow
        override fun getRecordsForSong(songId: Long): Flow<List<SingingRecordEntity>> =
            MutableStateFlow(items.filter { !it.isTrashed && it.songId == songId })
        override fun getTrashRecords(): Flow<List<SingingRecordEntity>> =
            MutableStateFlow(items.filter { it.isTrashed })
        override suspend fun insertRecord(record: SingingRecordEntity): Long {
            val id = if (record.id == 0L) nextId++ else record.id
            items.removeAll { it.id == id }
            items.add(record.copy(id = id))
            publish()
            return id
        }
        override suspend fun updateRecord(record: SingingRecordEntity) {
            val idx = items.indexOfFirst { it.id == record.id }
            if (idx >= 0) items[idx] = record
            publish()
        }
        override suspend fun moveToTrash(id: Long) {
            items.find { it.id == id }?.let { updateRecord(it.copy(isTrashed = true)) }
        }
        override suspend fun restoreFromTrash(id: Long) {
            items.find { it.id == id }?.let { updateRecord(it.copy(isTrashed = false)) }
        }
        override suspend fun countRecordsForSong(songId: Long): Int =
            items.count { it.songId == songId }
        override suspend fun migrateSongId(fromSongId: Long, toSongId: Long): Int {
            var count = 0
            for (i in items.indices) {
                if (items[i].songId == fromSongId) {
                    items[i] = items[i].copy(songId = toSongId)
                    count++
                }
            }
            publish()
            return count
        }
        override suspend fun deletePermanently(id: Long) {
            items.removeAll { it.id == id }
            publish()
        }
        override suspend fun emptyTrash() {
            items.removeAll { it.isTrashed }
            publish()
        }
        override suspend fun deleteAll() {
            items.clear()
            publish()
        }
    }
}
