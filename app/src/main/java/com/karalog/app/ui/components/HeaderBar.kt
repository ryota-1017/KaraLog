package com.karalog.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karalog.app.ui.theme.*

@Composable
fun HeaderBar(
    onFilterClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    isHomeActive: Boolean = true,
    onCommandPaletteClick: () -> Unit = {},
    onFinishClick: (() -> Unit)? = null,
    onStartClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BgPrimary)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Minimal Monochrome Brand Pill (タップでクイックコマンドパレットを起動)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardBg,
                border = BorderStroke(1.dp, CardBorder),
                shadowElevation = 2.dp,
                onClick = onCommandPaletteClick
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(TextMain),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GraphicEq,
                            contentDescription = null,
                            tint = BgPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "KARA",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            color = TextMain
                        )
                        Text(
                            text = "·LOG",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 1.4.sp,
                            color = TextSub
                        )
                    }
                }
            }

            // Right Action Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // ライブラリ閲覧中：Startボタン
                if (onStartClick != null) {
                    Surface(
                        shape = RoundedCornerShape(19.dp),
                        color = TextMain,
                        shadowElevation = 2.dp,
                        modifier = Modifier.height(38.dp),
                        onClick = onStartClick
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = "カラオケを開始",
                                tint = BgPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Start",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BgPrimary
                            )
                        }
                    }
                }

                // カラオケ中：Finishロゴボタン（呼吸パルスドット付き）
                if (onFinishClick != null) {
                    Surface(
                        shape = RoundedCornerShape(19.dp),
                        color = CardBg,
                        border = BorderStroke(1.dp, CardBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.height(38.dp),
                        onClick = onFinishClick
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            PulseDot(color = TextMain, sizeDp = 5.dp)
                            Icon(
                                imageVector = Icons.Outlined.StopCircle,
                                contentDescription = "カラオケを終了",
                                tint = TextMain,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Finish",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                        }
                    }
                }

                // ホームに戻るボタン（右上常設・どの画面からでも1タップでホームへ）
                Surface(
                    shape = CircleShape,
                    color = if (isHomeActive) TextMain else CardBg,
                    border = if (isHomeActive) null else BorderStroke(1.dp, CardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(40.dp),
                    onClick = onHomeClick
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = "ホームに戻る",
                            tint = if (isHomeActive) BgPrimary else TextMain,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 設定ボタン
                Surface(
                    shape = CircleShape,
                    color = CardBg,
                    border = BorderStroke(1.dp, CardBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(40.dp),
                    onClick = onFilterClick
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "設定",
                            tint = TextMain,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
