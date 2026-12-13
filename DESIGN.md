# DESIGN.md — KaraLog Design System (Quiet Atmospheric Glass)

> Based on Google Labs `DESIGN.md` specification, `Atmospheric Glass` principles, `shadcn/ui` precision borders, `Motion` spring physics, and WCAG 2.1 AA accessibility (`a11y-debugging` / `axe-core` standards).

## 1. Visual Identity & Philosophy
- **Core Aesthetic**: **Quiet Atmospheric Glass × Monotone**
  - 白・ソフトグレー・チャコール・漆黒の厳格なモノトーン階調をベースに、薄く透けるガラス層（Atmospheric Glass）と繊細な上端ハイライト（Hairline Specular Rim）で立体感と静謐さを両立する。
  - 原色・ネオン色・過度な装飾を排し、楽曲データ・スコア・操作アクションが最も美しく際立つ「スタジオ品質のUI」を目指す。
- **Anti-AI-Slop Rules (`gemini-frontend-design`)**:
  - 紫〜ピンクの安易なグラデーションや無意味な光彩を使わない。
  - すべての要素に意図的な余白・タイポグラフィ階層・機能的コントラストを持たせる。

## 2. Color Tokens
| Token | Light Mode | Dark Mode | Usage |
| :--- | :--- | :--- | :--- |
| `BgPrimary` | `#F6F6F7` | `#0A0A0C` | アプリ全体のキャンバス背景 |
| `CardBg` | `#FFFFFF` | `#16161A` | カード・シートの基本サーフェス |
| `GlassFillTop` | `rgba(255,255,255,0.92)` | `rgba(38,38,44,0.88)` | Atmospheric Glass 上端ハイライト層 |
| `GlassFillBottom` | `rgba(246,246,248,0.82)` | `rgba(20,20,24,0.82)` | Atmospheric Glass 下端ベース層 |
| `GlassRimTop` | `rgba(255,255,255,0.95)` | `rgba(255,255,255,0.14)` | ガラスのエッジ光沢ライン（1dp） |
| `CardBorder` | `#E4E4E7` | `#27272A` | shadcn/ui 準拠の精密ヘアラインボーダー |
| `TextMain` | `#111113` | `#FAFAFA` | 主要見出し・選択状態ピル背景 |
| `TextSub` | `#63636A` | `#A1A1AA` | 補助ラベル・アーティスト名 |

## 3. Typography & Hierarchy
- **Brand Wordmark**: `KARA·LOG` — ExtraBold / Light コントラスト、`letterSpacing = 1.4sp`
- **Numeric Data (Scores / Stats / Keys)**: `FontFamily.Monospace` + `FontWeight.Black`（桁ズレ防止＆精密機器感）
- **Section Eyebrow**: `10sp`, `FontWeight.Bold`, `letterSpacing = 1.4sp`, `TextSub`

## 4. Elevation & Shape
- **Cards**: `RoundedCornerShape(20.dp)`〜`24.dp`、`border = 1.dp`、`shadowElevation = 2.dp`〜`4.dp`
- **Pills & Filters**: 選択状態は `border = null`（二重枠線禁止）、未選択状態のみ `BorderStroke(1.dp, CardBorder)`
- **Floating Bottom Dock**: `RoundedCornerShape(32.dp)`、ライト＝白ベース／ダーク＝黒ベースでテーマ連動

## 5. Motion Grammar (`Motion` / `modern-web-guidance`)
- **Spring Physics**: タブインジケーター・いいねのはじけ・押下フィードバックは `Spring.DampingRatioMediumBouncy` / `StiffnessMediumLow` で自然な物理感を演出。
- **Micro-Interactions**:
  - **Swipe Actions**: 曲カード右スワイプ＝予約追加、左スワイプ＝キープ切替
  - **Context Menu**: 長押しでクイック操作メニュー
  - **Number Ticker**: 統計・スコアの滑らかなカウントアップ
  - **Command Palette (`cmdk`)**: いつでもワンタップで機能＆曲へ即時ジャンプ
  - **Interactive Score Chart (`Recharts`)**: 採点推移をベジェ曲線＋グラデーション面積で可視化
  - **Pickup Carousel (`Embla Carousel`)**: 横スワイプ可能なピックアップ楽曲カルーセル

## 6. Accessibility (`a11y-debugging` / `axe-core`)
- **Tap Targets**: すべての主要アイコンボタンは最小 `40dp〜48dp` の押しやすい領域と明確な余白を確保。
- **Semantics**: すべてのアイコンボタンに日本語の `contentDescription` を付与。
- **Contrast**: 本文・数値・アクティブボタンは WCAG AA（4.5:1 以上）のモノトーンコントラストを維持。
