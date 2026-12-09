package com.karalog.app.data.local

import com.karalog.app.data.local.entity.SongEntity

object PopularSongsSeed {
    /**
     * プリセット曲リストのバージョン。
     * アップデートで曲を追加・更新するたびに +1 すると、
     * 既存ユーザーの端末で自動的に新曲が追加され、既存の登録データ・歌唱記録が移行されます。
     */
    const val SEED_VERSION = 3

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
        ),

        // ====== v2.2.0 追加：最新ヒット＆カラオケ総合ランキング定番 100曲 ======
        // --- 最新ヒット・2023〜2025年上位定番 ---
        SongEntity(title = "ケセラセラ", artist = "Mrs. GREEN APPLE", duration = "4:32", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "ダンスホール", artist = "Mrs. GREEN APPLE", duration = "3:23", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "Soranji", artist = "Mrs. GREEN APPLE", duration = "5:44", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "僕のこと", artist = "Mrs. GREEN APPLE", duration = "5:22", genre = "ロック", stageTag = "BEST"),
        SongEntity(title = "インフェルノ", artist = "Mrs. GREEN APPLE", duration = "3:33", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "ロマンチシズム", artist = "Mrs. GREEN APPLE", duration = "3:35", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "ダーリン", artist = "Mrs. GREEN APPLE", duration = "4:37", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "幾億光年", artist = "Omoinotake", duration = "4:35", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "タイムパラドックス", artist = "Vaundy", duration = "3:47", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "踊り子", artist = "Vaundy", duration = "3:50", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "不可幸力", artist = "Vaundy", duration = "3:20", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "東京フラッシュ", artist = "Vaundy", duration = "4:20", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "裸の勇者", artist = "Vaundy", duration = "3:22", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "オトノケ", artist = "Creepy Nuts", duration = "3:06", genre = "ヒップホップ", stageTag = "CLIMAX"),
        SongEntity(title = "のびしろ", artist = "Creepy Nuts", duration = "3:56", genre = "ヒップホップ", stageTag = "WARMUP"),
        SongEntity(title = "はいよろこんで", artist = "こっちのけんと", duration = "2:39", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "さよーならまたいつか！", artist = "米津玄師", duration = "3:21", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "KICK BACK", artist = "米津玄師", duration = "3:13", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "アイネクライネ", artist = "米津玄師", duration = "4:49", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "ピースサイン", artist = "米津玄師", duration = "3:58", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "感電", artist = "米津玄師", duration = "4:24", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "LOSER", artist = "米津玄師", duration = "4:03", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "可愛くてごめん", artist = "HoneyWorks feat. ちゅーたん", duration = "3:39", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "唱", artist = "Ado", duration = "3:09", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "新時代", artist = "Ado", duration = "3:46", genre = "J-POP", stageTag = "CLIMAX"),

        // --- YOASOBI / Ado / 優里 / あいみょん / 髭男 / King Gnu / back number 定番 ---
        SongEntity(title = "夜に駆ける", artist = "YOASOBI", duration = "4:21", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "群青", artist = "YOASOBI", duration = "4:08", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "怪物", artist = "YOASOBI", duration = "3:26", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "勇者", artist = "YOASOBI", duration = "3:14", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "うっせぇわ", artist = "Ado", duration = "3:26", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "踊", artist = "Ado", duration = "3:30", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "私は最強", artist = "Ado", duration = "4:17", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "シャッター", artist = "優里", duration = "4:10", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "レオ", artist = "優里", duration = "3:59", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "ビリミリオン", artist = "優里", duration = "3:46", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "裸の心", artist = "あいみょん", duration = "4:55", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "君はロックを聴かない", artist = "あいみょん", duration = "4:06", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "ハルノヒ", artist = "あいみょん", duration = "5:25", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "Cry Baby", artist = "Official髭男dism", duration = "4:00", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "ミックスナッツ", artist = "Official髭男dism", duration = "3:33", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "I LOVE...", artist = "Official髭男dism", duration = "4:42", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "宿命", artist = "Official髭男dism", duration = "4:41", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "115万キロのフィルム", artist = "Official髭男dism", duration = "5:24", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "ノーダウト", artist = "Official髭男dism", duration = "3:22", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "一途", artist = "King Gnu", duration = "3:10", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "逆夢", artist = "King Gnu", duration = "5:08", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "SPECIALZ", artist = "King Gnu", duration = "3:58", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "クリスマスソング", artist = "back number", duration = "5:40", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "花束", artist = "back number", duration = "4:45", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "ハッピーエンド", artist = "back number", duration = "5:14", genre = "バラード", stageTag = "BEST"),

        // --- 人気バンド・シンガーソングライター・ボカロ定番 ---
        SongEntity(title = "なんでもないよ、", artist = "マカロニえんぴつ", duration = "3:59", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "恋人ごっこ", artist = "マカロニえんぴつ", duration = "3:28", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "ブルーベリー・ナイツ", artist = "マカロニえんぴつ", duration = "4:08", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "いつか", artist = "Saucy Dog", duration = "4:39", genre = "ロック", stageTag = "BEST"),
        SongEntity(title = "結", artist = "Saucy Dog", duration = "4:35", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "W/X/Y", artist = "Tani Yuuki", duration = "4:38", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "Myra", artist = "Tani Yuuki", duration = "4:07", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "魔法の絨毯", artist = "川崎鷹也", duration = "3:36", genre = "バラード", stageTag = "WARMUP"),
        SongEntity(title = "香水", artist = "瑛人", duration = "4:12", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "炎", artist = "LiSA", duration = "4:34", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "紅蓮華", artist = "LiSA", duration = "3:57", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "虹", artist = "菅田将暉", duration = "4:18", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "まちがいさがし", artist = "菅田将暉", duration = "3:39", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "ひまわりの約束", artist = "秦基博", duration = "5:14", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "鱗 (うろこ)", artist = "秦基博", duration = "5:23", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "打上花火", artist = "DAOKO × 米津玄師", duration = "4:50", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "シャルル", artist = "バルーン", duration = "3:50", genre = "ボカロ", stageTag = "BEST"),
        SongEntity(title = "ヴァンパイア", artist = "DECO*27", duration = "3:00", genre = "ボカロ", stageTag = "WARMUP"),
        SongEntity(title = "酔いどれ知らず", artist = "Kanaria", duration = "2:14", genre = "ボカロ", stageTag = "WARMUP"),
        SongEntity(title = "KING", artist = "Kanaria", duration = "2:14", genre = "ボカロ", stageTag = "CLIMAX"),
        SongEntity(title = "神っぽいな", artist = "ピノキオピー", duration = "3:24", genre = "ボカロ", stageTag = "CLIMAX"),
        SongEntity(title = "フォニイ", artist = "ツミキ", duration = "3:08", genre = "ボカロ", stageTag = "BEST"),
        SongEntity(title = "ただ君に晴れ", artist = "ヨルシカ", duration = "3:18", genre = "ロック", stageTag = "WARMUP"),
        SongEntity(title = "だから僕は音楽を辞めた", artist = "ヨルシカ", duration = "4:02", genre = "ロック", stageTag = "BEST"),
        SongEntity(title = "春泥棒", artist = "ヨルシカ", duration = "4:50", genre = "J-POP", stageTag = "WARMUP"),

        // --- 世代を超えて歌われるカラオケ絶対定番J-POP ---
        SongEntity(title = "366日", artist = "HY", duration = "5:57", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "AM11:00", artist = "HY", duration = "5:20", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "キセキ", artist = "GReeeeN", duration = "4:31", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "愛唄", artist = "GReeeeN", duration = "3:56", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "栄光の架橋", artist = "ゆず", duration = "5:25", genre = "バラード", stageTag = "CLIMAX"),
        SongEntity(title = "夏色", artist = "ゆず", duration = "3:21", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "カブトムシ", artist = "aiko", duration = "5:15", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "花火", artist = "aiko", duration = "4:41", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "ボーイフレンド", artist = "aiko", duration = "4:12", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "First Love", artist = "宇多田ヒカル", duration = "4:17", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "Automatic", artist = "宇多田ヒカル", duration = "5:12", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "One Last Kiss", artist = "宇多田ヒカル", duration = "4:10", genre = "J-POP", stageTag = "BEST"),
        SongEntity(title = "さくらんぼ", artist = "大塚愛", duration = "3:56", genre = "J-POP", stageTag = "CLIMAX"),
        SongEntity(title = "プラネタリウム", artist = "大塚愛", duration = "5:08", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "サウダージ", artist = "ポルノグラフィティ", duration = "4:21", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "アゲハ蝶", artist = "ポルノグラフィティ", duration = "4:40", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "メリッサ", artist = "ポルノグラフィティ", duration = "4:34", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "粉雪", artist = "レミオロメン", duration = "5:23", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "3月9日", artist = "レミオロメン", duration = "4:26", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "島人ぬ宝", artist = "BEGIN", duration = "5:20", genre = "J-POP", stageTag = "WARMUP"),
        SongEntity(title = "瞳をとじて", artist = "平井堅", duration = "5:42", genre = "バラード", stageTag = "BEST"),
        SongEntity(title = "バンザイ 〜好きでよかった〜", artist = "ウルフルズ", duration = "4:38", genre = "ロック", stageTag = "CLIMAX"),
        SongEntity(title = "チェリー", artist = "スピッツ", duration = "4:20", genre = "ロック", stageTag = "WARMUP"),
        SongEntity(title = "ロビンソン", artist = "スピッツ", duration = "4:20", genre = "ロック", stageTag = "WARMUP"),
        SongEntity(title = "空も飛べるはず", artist = "スピッツ", duration = "4:28", genre = "ロック", stageTag = "WARMUP")
    )
}
