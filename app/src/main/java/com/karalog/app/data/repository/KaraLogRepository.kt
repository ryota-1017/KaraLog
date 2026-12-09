package com.karalog.app.data.repository

import androidx.room.withTransaction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.karalog.app.data.local.KaraLogDatabase
import com.karalog.app.data.local.PopularSongsSeed
import com.karalog.app.data.local.SongMatchingHelper
import com.karalog.app.data.local.dao.SingingRecordDao
import com.karalog.app.data.local.dao.SongDao
import com.karalog.app.data.local.entity.SingingRecordEntity
import com.karalog.app.data.local.entity.SongEntity
import com.karalog.app.data.model.SingingRecordWithSong
import com.karalog.app.data.model.SongWithStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

data class SeedSyncResult(
    val addedCount: Int = 0,
    val migratedSongsCount: Int = 0,
    val migratedRecordsCount: Int = 0,
    val migratedIdMap: Map<Long, SongEntity> = emptyMap()
) {
    val hasChanges: Boolean
        get() = addedCount > 0 || migratedSongsCount > 0
}

class KaraLogRepository(
    private val songDao: SongDao,
    private val recordDao: SingingRecordDao,
    private val database: KaraLogDatabase? = null
) {
    val songsFlow: Flow<List<SongEntity>> = songDao.getAllActiveSongs()
    val keptSongsFlow: Flow<List<SongEntity>> = songDao.getKeptSongs()
    val recordsFlow: Flow<List<SingingRecordEntity>> = recordDao.getAllActiveRecords()

    val songsWithStatsFlow: Flow<List<SongWithStats>> = combine(songsFlow, recordsFlow) { songs, records ->
        val recordMap = records.groupBy { it.songId }
        songs.map { song ->
            val songRecords = recordMap[song.id]?.sortedByDescending { it.date } ?: emptyList()
            val singCount = songRecords.size
            val maxScore = if (singCount > 0) songRecords.maxOf { it.score } else null
            val avgScore = if (singCount > 0) songRecords.map { it.score }.average() else null
            val lastSungDate = songRecords.firstOrNull()?.date
            val lastScore = songRecords.firstOrNull()?.score
            val previousScore = if (singCount > 1) songRecords[1].score else null

            SongWithStats(
                song = song,
                maxScore = maxScore,
                avgScore = avgScore,
                singCount = singCount,
                lastSungDate = lastSungDate,
                lastScore = lastScore,
                previousScore = previousScore
            )
        }
    }

    val recordsWithSongFlow: Flow<List<SingingRecordWithSong>> = combine(songsFlow, recordsFlow) { songs, records ->
        val songMap = songs.associateBy { it.id }
        records.mapNotNull { record ->
            val song = songMap[record.songId]
            if (song != null) {
                SingingRecordWithSong(
                    record = record,
                    songTitle = song.title,
                    songArtist = song.artist
                )
            } else null
        }
    }

    suspend fun insertSong(song: SongEntity): Long = songDao.insertSong(song)
    suspend fun updateSong(song: SongEntity) = songDao.updateSong(song)
    suspend fun toggleKeptStatus(songId: Long, currentKept: Boolean) = songDao.updateKeptStatus(songId, !currentKept)
    suspend fun updateDefaultKey(songId: Long, key: Int) = songDao.updateDefaultKey(songId, key)

    suspend fun seedPopularSongsIfNeeded(force: Boolean = false): Int {
        val result = syncPopularSongs(
            seedSongs = PopularSongsSeed.POPULAR_RANKING_SONGS,
            force = force
        )
        return result.addedCount
    }

    /**
     * アップデートで追加・更新されたプリセット曲 [seedSongs] をライブラリに同期する。
     * すでにユーザーが手動登録していた同一楽曲（表記揺れ・アーティスト未入力含む）が見つかった場合は、
     * 新しいプリセット曲データを作成し、旧曲の歌唱記録（singing_records）およびユーザー設定
     * （キー・キープ・メモ・リンク等）をすべて新曲データへ安全に移行した上で旧曲を削除する。
     */
    suspend fun syncPopularSongs(
        seedSongs: List<SongEntity> = PopularSongsSeed.POPULAR_RANKING_SONGS,
        force: Boolean = true
    ): SeedSyncResult {
        val executeSync: suspend () -> SeedSyncResult = {
            val activeSongs = songDao.getAllActiveSongsOnce()
            if (!force && activeSongs.size >= 15) {
                SeedSyncResult()
            } else {
                var addedCount = 0
                var migratedSongsCount = 0
                var migratedRecordsCount = 0
                val migratedIdMap = mutableMapOf<Long, SongEntity>()
                val consumedOldIds = mutableSetOf<Long>()
                val songsToBulkInsert = mutableListOf<SongEntity>()

                // 3,000曲超でも高速に照合できるよう、既存曲を正規化キーで事前インデックス化
                val byNormTitle = mutableMapOf<String, MutableList<SongEntity>>()
                val byBaseTitle = mutableMapOf<String, MutableList<SongEntity>>()
                val bySpotifyUrl = mutableMapOf<String, MutableList<SongEntity>>()
                val byYtUrl = mutableMapOf<String, MutableList<SongEntity>>()

                for (existing in activeSongs) {
                    val normT = SongMatchingHelper.normalize(existing.title)
                    if (normT.isNotEmpty()) byNormTitle.getOrPut(normT) { mutableListOf() }.add(existing)
                    val baseT = SongMatchingHelper.normalizeBase(existing.title)
                    if (baseT.isNotEmpty()) byBaseTitle.getOrPut(baseT) { mutableListOf() }.add(existing)
                    val spUrl = SongMatchingHelper.normalizeUrl(existing.spotifyUrl)
                    if (spUrl.isNotEmpty()) bySpotifyUrl.getOrPut(spUrl) { mutableListOf() }.add(existing)
                    val ytUrl = SongMatchingHelper.normalizeUrl(existing.youtubeMusicUrl)
                    if (ytUrl.isNotEmpty()) byYtUrl.getOrPut(ytUrl) { mutableListOf() }.add(existing)
                }

                for (seedSong in seedSongs) {
                    val candidates = linkedSetOf<SongEntity>()
                    val seedNormT = SongMatchingHelper.normalize(seedSong.title)
                    if (seedNormT.isNotEmpty()) byNormTitle[seedNormT]?.let { candidates.addAll(it) }
                    val seedBaseT = SongMatchingHelper.normalizeBase(seedSong.title)
                    if (seedBaseT.isNotEmpty()) byBaseTitle[seedBaseT]?.let { candidates.addAll(it) }
                    val seedSpUrl = SongMatchingHelper.normalizeUrl(seedSong.spotifyUrl)
                    if (seedSpUrl.isNotEmpty()) bySpotifyUrl[seedSpUrl]?.let { candidates.addAll(it) }
                    val seedYtUrl = SongMatchingHelper.normalizeUrl(seedSong.youtubeMusicUrl)
                    if (seedYtUrl.isNotEmpty()) byYtUrl[seedYtUrl]?.let { candidates.addAll(it) }

                    val matchedSongs = candidates.filter { existing ->
                        existing.id !in consumedOldIds &&
                            SongMatchingHelper.isSameSong(existing, seedSong)
                    }

                    when {
                        matchedSongs.isEmpty() -> {
                            songsToBulkInsert.add(seedSong.copy(id = 0))
                            addedCount++
                        }

                        matchedSongs.size == 1 &&
                            SongMatchingHelper.isAlreadyUpToDate(matchedSongs.first(), seedSong) -> {
                            consumedOldIds.add(matchedSongs.first().id)
                        }

                        else -> {
                            // ユーザー設定を引き継いだ新しいシード曲データを挿入
                            val mergedSong = SongMatchingHelper.mergeUserSongsIntoSeed(seedSong, matchedSongs)
                            val newSongId = songDao.insertSong(mergedSong.copy(id = 0))
                            val insertedSong = mergedSong.copy(id = newSongId)

                            // すべての旧曲に紐づく歌唱記録を新曲IDへ移行してから旧曲を削除
                            // （ForeignKey.CASCADE による記録消失を防ぐため必ず移行→削除の順で実行）
                            for (oldSong in matchedSongs) {
                                val movedRecords = recordDao.migrateSongId(oldSong.id, newSongId)
                                migratedRecordsCount += movedRecords
                                songDao.deletePermanently(oldSong.id)
                                consumedOldIds.add(oldSong.id)
                                migratedIdMap[oldSong.id] = insertedSong
                            }
                            migratedSongsCount++
                        }
                    }
                }

                if (songsToBulkInsert.isNotEmpty()) {
                    songDao.insertSongs(songsToBulkInsert)
                }

                SeedSyncResult(
                    addedCount = addedCount,
                    migratedSongsCount = migratedSongsCount,
                    migratedRecordsCount = migratedRecordsCount,
                    migratedIdMap = migratedIdMap
                )
            }
        }

        return if (database != null) {
            database.withTransaction { executeSync() }
        } else {
            executeSync()
        }
    }

    suspend fun saveOrMergeSong(song: SongEntity): SongEntity {
        val trimmedTitle = song.title.trim()
        val trimmedArtist = song.artist.trim()
        val existing = songDao.getSongByTitleAndArtist(trimmedTitle, trimmedArtist)

        return if (existing != null && (song.id == 0L || song.id == existing.id)) {
            val merged = existing.copy(
                title = trimmedTitle,
                artist = trimmedArtist,
                spotifyUrl = if (song.spotifyUrl.isNotEmpty()) song.spotifyUrl else existing.spotifyUrl,
                youtubeMusicUrl = if (song.youtubeMusicUrl.isNotEmpty()) song.youtubeMusicUrl else existing.youtubeMusicUrl,
                requestNumber = if (song.requestNumber.isNotEmpty()) song.requestNumber else existing.requestNumber,
                defaultKey = if (song.defaultKey != 0) song.defaultKey else existing.defaultKey,
                stageTag = if (song.stageTag.isNotEmpty()) song.stageTag else existing.stageTag,
                isDamAvailable = song.isDamAvailable,
                isJoysoundAvailable = song.isJoysoundAvailable,
                updatedAt = System.currentTimeMillis()
            )
            songDao.updateSong(merged)
            merged
        } else if (song.id != 0L) {
            songDao.updateSong(song)
            song
        } else {
            val id = songDao.insertSong(song.copy(title = trimmedTitle, artist = trimmedArtist))
            song.copy(id = id, title = trimmedTitle, artist = trimmedArtist)
        }
    }

    suspend fun findOrCreateSong(
        title: String,
        artist: String,
        spotifyUrl: String = "",
        youtubeMusicUrl: String = ""
    ): SongEntity {
        val trimmedTitle = title.trim()
        val trimmedArtist = artist.trim()
        val existing = songDao.getSongByTitleAndArtist(trimmedTitle, trimmedArtist)
        if (existing != null) {
            if ((spotifyUrl.isNotEmpty() && existing.spotifyUrl.isEmpty()) ||
                (youtubeMusicUrl.isNotEmpty() && existing.youtubeMusicUrl.isEmpty())) {
                val updated = existing.copy(
                    spotifyUrl = if (spotifyUrl.isNotEmpty()) spotifyUrl else existing.spotifyUrl,
                    youtubeMusicUrl = if (youtubeMusicUrl.isNotEmpty()) youtubeMusicUrl else existing.youtubeMusicUrl,
                    updatedAt = System.currentTimeMillis()
                )
                songDao.updateSong(updated)
                return updated
            }
            return existing
        }

        val newSong = SongEntity(
            title = trimmedTitle,
            artist = trimmedArtist,
            spotifyUrl = spotifyUrl,
            youtubeMusicUrl = youtubeMusicUrl
        )
        val id = songDao.insertSong(newSong)
        return newSong.copy(id = id)
    }

    suspend fun insertRecord(record: SingingRecordEntity): Long {
        val id = recordDao.insertRecord(record)
        val song = songDao.getSongById(record.songId)
        if (song != null) {
            songDao.updateSong(song.copy(updatedAt = System.currentTimeMillis()))
        }
        return id
    }

    suspend fun deleteRecord(recordId: Long) = recordDao.deletePermanently(recordId)
    suspend fun deleteSong(songId: Long) = songDao.deletePermanently(songId)

    suspend fun deleteAllData() {
        songDao.deleteAll()
        recordDao.deleteAll()
    }

    suspend fun exportJson(): String {
        val songs = songsFlow.first()
        val records = recordsFlow.first()
        val map = mapOf(
            "version" to "1.7.0",
            "songs" to songs,
            "records" to records
        )
        return Gson().toJson(map)
    }

    suspend fun importJson(json: String): Boolean {
        return try {
            val type = object : TypeToken<Map<String, Any>>() {}.type
            val map: Map<String, Any> = Gson().fromJson(json, type)
            val songsJson = Gson().toJson(map["songs"])
            val recordsJson = Gson().toJson(map["records"])

            val songsType = object : TypeToken<List<SongEntity>>() {}.type
            val recordsType = object : TypeToken<List<SingingRecordEntity>>() {}.type

            val songs: List<SongEntity> = Gson().fromJson(songsJson, songsType)
            val records: List<SingingRecordEntity> = Gson().fromJson(recordsJson, recordsType)

            songDao.deleteAll()
            recordDao.deleteAll()
            songDao.insertSongs(songs)
            records.forEach { recordDao.insertRecord(it) }
            true
        } catch (e: Exception) {
            false
        }
    }
}
