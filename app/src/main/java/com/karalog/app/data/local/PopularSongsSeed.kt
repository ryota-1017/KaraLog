package com.karalog.app.data.local

import com.karalog.app.data.local.entity.SongEntity

object PopularSongsSeed {
    /**
     * プリセット曲リストのバージョン。
     * アップデートで曲を追加・更新するたびに +1 すると、
     * 既存ユーザーの端末で自動的に新曲が追加され、既存の登録データ・歌唱記録が移行されます。
     */
    const val SEED_VERSION = 2

    val POPULAR_RANKING_SONGS = listOf(
        SongEntity(
            title = "怪獣の花唄",
            artist = "Vaundy",
            duration = "3:45",
            requestNumber = "4894-32",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "ドライフラワー",
            artist = "優里",
            duration = "4:46",
            requestNumber = "4621-10",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "マリーゴールド",
            artist = "あいみょん",
            duration = "5:06",
            requestNumber = "4321-08",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "アイドル",
            artist = "YOASOBI",
            duration = "3:33",
            requestNumber = "5120-44",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "シンデレラボーイ",
            artist = "Saucy Dog",
            duration = "4:41",
            requestNumber = "4782-15",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "水平線",
            artist = "back number",
            duration = "4:48",
            requestNumber = "4690-33",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "ライラック",
            artist = "Mrs. GREEN APPLE",
            duration = "3:41",
            requestNumber = "5410-80",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "Bling-Bang-Bang-Born",
            artist = "Creepy Nuts",
            duration = "2:50",
            requestNumber = "5390-12",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "点描の唄",
            artist = "Mrs. GREEN APPLE (feat. 井上苑子)",
            duration = "5:06",
            requestNumber = "4288-02",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "青と夏",
            artist = "Mrs. GREEN APPLE",
            duration = "4:32",
            requestNumber = "4250-18",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "残酷な天使のテーゼ",
            artist = "高橋洋子",
            duration = "4:05",
            requestNumber = "2891-01",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "丸ノ内サディスティック",
            artist = "椎名林檎",
            duration = "3:55",
            requestNumber = "1980-22",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "Lemon",
            artist = "米津玄師",
            duration = "4:15",
            requestNumber = "4210-55",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "Pretender",
            artist = "Official髭男dism",
            duration = "5:26",
            requestNumber = "4412-88",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "Subtitle",
            artist = "Official髭男dism",
            duration = "5:01",
            requestNumber = "5044-19",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "高嶺の花子さん",
            artist = "back number",
            duration = "4:54",
            requestNumber = "3820-41",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "さよならエレジー",
            artist = "菅田将暉",
            duration = "4:16",
            requestNumber = "4198-12",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "奏 (かなで)",
            artist = "スキマスイッチ",
            duration = "5:28",
            requestNumber = "1650-70",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "小さな恋のうた",
            artist = "MONGOL800",
            duration = "3:43",
            requestNumber = "1205-30",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "晩餐歌",
            artist = "tuki.",
            duration = "3:38",
            requestNumber = "5380-05",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "猫",
            artist = "DISH//",
            duration = "4:34",
            requestNumber = "4420-11",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "ベテルギウス",
            artist = "優里",
            duration = "3:51",
            requestNumber = "4810-60",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "白日",
            artist = "King Gnu",
            duration = "4:34",
            requestNumber = "4380-25",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "CHE.R.RY",
            artist = "YUI",
            duration = "3:34",
            requestNumber = "2190-35",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "ハナミズキ",
            artist = "一青窈",
            duration = "5:22",
            requestNumber = "1620-45",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "糸",
            artist = "中島みゆき",
            duration = "5:08",
            requestNumber = "1090-12",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "天体観測",
            artist = "BUMP OF CHICKEN",
            duration = "4:45",
            requestNumber = "1380-50",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "HANABI",
            artist = "Mr.Children",
            duration = "5:43",
            requestNumber = "2340-10",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "恋",
            artist = "星野源",
            duration = "4:13",
            requestNumber = "3950-80",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "How Many Boogie",
            artist = "SKRYU, WAZ",
            duration = "3:10",
            requestNumber = "4901-22",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        ),
        SongEntity(
            title = "みどり",
            artist = "CHEHON",
            duration = "4:15",
            requestNumber = "1284-90",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "脳内麻薬",
            artist = "RAY",
            duration = "3:42",
            requestNumber = "3029-14",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "聞いてま。",
            artist = "初音ミク",
            duration = "3:30",
            requestNumber = "8821-05",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "BEST"
        ),
        SongEntity(
            title = "千本桜",
            artist = "WhiteFlame feat.初音ミク",
            duration = "4:04",
            requestNumber = "3310-88",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "CLIMAX"
        ),
        SongEntity(
            title = "愛を伝えたいだとか",
            artist = "あいみょん",
            duration = "3:58",
            requestNumber = "4012-30",
            isDamAvailable = true,
            isJoysoundAvailable = true,
            defaultKey = 0,
            stageTag = "WARMUP"
        )
    )
}
