package com.karalog.app.data.local

import com.karalog.app.data.local.entity.SongEntity
import java.text.Normalizer

/**
 * アップデート時のプリセット曲追加に伴う、
 * 既存ユーザー登録曲とのマッチング・データ統合（マージ）を行うヘルパー。
 */
object SongMatchingHelper {

    private val BRACKET_REGEX = Regex("[\\(（\\[【〜~][^\\)）\\]】〜~]*[\\)）\\]】〜~]")
    private val STRIP_SYMBOLS_REGEX = Regex("[\\s\\u3000・･\\-‐‑‒–—―_!！?？.,。、'’\"”/／&＆]+")

    /**
     * NFKC正規化・小文字化・空白および記号除去を行う。
     */
    fun normalize(text: String): String {
        if (text.isBlank()) return ""
        val nfkc = Normalizer.normalize(text.trim(), Normalizer.Form.NFKC)
        return STRIP_SYMBOLS_REGEX.replace(nfkc.lowercase(), "")
    }

    /**
     * カッコ書き・副題（例: "奏 (かなで)" -> "奏"）を除去して正規化する。
     */
    fun normalizeBase(text: String): String {
        if (text.isBlank()) return ""
        val withoutBrackets = BRACKET_REGEX.replace(text, "")
        return normalize(withoutBrackets)
    }

    /**
     * Spotify / YouTube Music URL の比較用正規化（クエリ・末尾スラッシュ除去）。
     */
    fun normalizeUrl(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return ""
        return trimmed.substringBefore("?").trimEnd('/').lowercase()
    }

    /**
     * 既存曲 [existing] が、アプデで追加されるシード曲 [seed] と同一楽曲とみなせるか判定する。
     * 同名異曲（アーティストが明確に異なる曲）の誤マージを防ぐ。
     */
    fun isSameSong(existing: SongEntity, seed: SongEntity): Boolean {
        // 1. Spotify / YouTube Music URL の一致
        val existingSpotify = normalizeUrl(existing.spotifyUrl)
        val seedSpotify = normalizeUrl(seed.spotifyUrl)
        if (existingSpotify.isNotEmpty() && existingSpotify == seedSpotify) return true

        val existingYt = normalizeUrl(existing.youtubeMusicUrl)
        val seedYt = normalizeUrl(seed.youtubeMusicUrl)
        if (existingYt.isNotEmpty() && existingYt == seedYt) return true

        // 2. タイトルの一致判定（完全正規化 または カッコ除去ベース正規化）
        val existingTitle = normalize(existing.title)
        val seedTitle = normalize(seed.title)
        if (existingTitle.isEmpty() || seedTitle.isEmpty()) return false

        val existingBaseTitle = normalizeBase(existing.title)
        val seedBaseTitle = normalizeBase(seed.title)

        val titleMatches = (existingTitle == seedTitle) ||
            (existingBaseTitle.isNotEmpty() && existingBaseTitle == seedBaseTitle)
        if (!titleMatches) return false

        // 3. アーティストの一致判定
        val existingArtist = normalize(existing.artist)
        val seedArtist = normalize(seed.artist)

        // ユーザーがアーティスト未入力で登録していた場合は同一曲として移行対象にする
        if (existingArtist.isEmpty() || seedArtist.isEmpty()) return true

        // 完全正規化一致
        if (existingArtist == seedArtist) return true

        // カッコ除去ベース一致（例: "Mrs. GREEN APPLE" vs "Mrs. GREEN APPLE (feat. 井上苑子)"）
        val existingBaseArtist = normalizeBase(existing.artist)
        val seedBaseArtist = normalizeBase(seed.artist)
        if (existingBaseArtist.isNotEmpty() && existingBaseArtist == seedBaseArtist) return true

        // 部分一致（例: "初音ミク" vs "WhiteFlame feat.初音ミク"）※誤爆防止のため3文字以上
        val minLen = minOf(existingArtist.length, seedArtist.length)
        if (minLen >= 3 && (existingArtist.contains(seedArtist) || seedArtist.contains(existingArtist))) {
            return true
        }

        return false
    }

    /**
     * アプデ後のシード曲 [seed] をベースに、ユーザーがアプデ前に登録していた曲群 [oldSongs] の
     * ユーザー設定・カスタマイズを一切失わずにマージした新しい [SongEntity] を生成する。
     */
    fun mergeUserSongsIntoSeed(seed: SongEntity, oldSongs: List<SongEntity>): SongEntity {
        if (oldSongs.isEmpty()) return seed

        // 更新日時が新しい順に並べて最新ユーザー設定を優先
        val sortedByNewest = oldSongs.sortedByDescending { it.updatedAt }

        val mergedKey = sortedByNewest.firstOrNull { it.defaultKey != 0 }?.defaultKey ?: seed.defaultKey
        val mergedIsKept = oldSongs.any { it.isKept } || seed.isKept
        val mergedSpotifyUrl = sortedByNewest.firstOrNull { it.spotifyUrl.isNotBlank() }?.spotifyUrl
            ?: seed.spotifyUrl
        val mergedYoutubeUrl = sortedByNewest.firstOrNull { it.youtubeMusicUrl.isNotBlank() }?.youtubeMusicUrl
            ?: seed.youtubeMusicUrl
        val mergedStageTag = sortedByNewest.firstOrNull { it.stageTag.isNotBlank() }?.stageTag
            ?: seed.stageTag
        val mergedRequestNumber = seed.requestNumber.ifBlank {
            sortedByNewest.firstOrNull { it.requestNumber.isNotBlank() }?.requestNumber ?: ""
        }
        val mergedDuration = seed.duration.ifBlank {
            sortedByNewest.firstOrNull { it.duration.isNotBlank() }?.duration ?: ""
        }
        val mergedGenre = seed.genre.ifBlank {
            sortedByNewest.firstOrNull { it.genre.isNotBlank() }?.genre ?: ""
        }
        val mergedMemo = sortedByNewest
            .map { it.memo.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .joinToString("\n")
            .ifEmpty { seed.memo }

        val earliestCreatedAt = oldSongs.minOf { it.createdAt }
        val latestUpdatedAt = maxOf(oldSongs.maxOf { it.updatedAt }, System.currentTimeMillis())

        return seed.copy(
            id = 0,
            title = seed.title.trim(),
            artist = seed.artist.trim(),
            duration = mergedDuration,
            requestNumber = mergedRequestNumber,
            isDamAvailable = seed.isDamAvailable || oldSongs.any { it.isDamAvailable },
            isJoysoundAvailable = seed.isJoysoundAvailable || oldSongs.any { it.isJoysoundAvailable },
            defaultKey = mergedKey,
            isKept = mergedIsKept,
            genre = mergedGenre,
            stageTag = mergedStageTag,
            memo = mergedMemo,
            spotifyUrl = mergedSpotifyUrl,
            youtubeMusicUrl = mergedYoutubeUrl,
            isTrashed = false,
            createdAt = earliestCreatedAt,
            updatedAt = latestUpdatedAt
        )
    }

    /**
     * 既に1件だけ存在する既存曲が、シード曲の情報と完全に一致しており
     * メタデータの更新も移行も不要かどうかを判定する。
     */
    fun isAlreadyUpToDate(existing: SongEntity, seed: SongEntity): Boolean {
        return existing.title.trim() == seed.title.trim() &&
            existing.artist.trim() == seed.artist.trim() &&
            (seed.requestNumber.isBlank() || existing.requestNumber == seed.requestNumber) &&
            (seed.duration.isBlank() || existing.duration == seed.duration) &&
            (seed.genre.isBlank() || existing.genre == seed.genre) &&
            (seed.spotifyUrl.isBlank() || existing.spotifyUrl.isNotBlank()) &&
            (seed.youtubeMusicUrl.isBlank() || existing.youtubeMusicUrl.isNotBlank()) &&
            (seed.stageTag.isBlank() || existing.stageTag.isNotBlank())
    }
}
