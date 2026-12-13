package com.karalog.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class BottomTab {
    HOME, SEARCH, SING, HISTORY, SETTINGS
}

@Composable
fun BottomNavBar(
    currentTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = isSystemInDarkTheme()
) {
    val tabs = listOf(
        Triple(BottomTab.HOME, Icons.Filled.Home, Icons.Outlined.Home),
        Triple(BottomTab.SEARCH, Icons.Filled.Search, Icons.Outlined.Search),
        Triple(BottomTab.SING, Icons.Filled.Mic, Icons.Outlined.Mic),
        Triple(BottomTab.HISTORY, Icons.Filled.Schedule, Icons.Outlined.Schedule),
        Triple(BottomTab.SETTINGS, Icons.Filled.Tune, Icons.Outlined.Tune)
    )

    val dockBgColor = if (isDark) Color(0xFF141519) else Color(0xFFFFFFFF)
    val dockBorderColor = if (isDark) Color(0x28FFFFFF) else Color(0x18000000)
    val dockShadowColor = if (isDark) Color(0x99000000) else Color(0x22000000)
    val activeIconColor = if (isDark) Color(0xFFF4F5F7) else Color(0xFF141517)
    val inactiveIconColor = if (isDark) Color(0xFF7B808A) else Color(0xFF8E9199)
    val activePillBg = if (isDark) Color(0xFF25272E) else Color(0xFFECEEF2)

    val selectedIndex = tabs.indexOfFirst { it.first == currentTab }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    if (isDark) listOf(
                        Color.Transparent,
                        Color(0xFF0A0A0C).copy(alpha = 0.4f),
                        Color(0xFF0A0A0C).copy(alpha = 0.92f)
                    ) else listOf(
                        Color.Transparent,
                        Color(0xFFF5F5F7).copy(alpha = 0.4f),
                        Color(0xFFF5F5F7).copy(alpha = 0.92f)
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = dockBgColor,
            border = BorderStroke(1.dp, dockBorderColor),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = dockShadowColor,
                    spotColor = dockShadowColor
                )
        ) {
            // スプリングで滑らかに移動するタブインジケーター (Sliding Tab Indicator)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                val slotWidth = maxWidth / tabs.size
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex + (slotWidth - 48.dp) / 2,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "tabIndicatorSlide"
                )

                // スライドする円形インジケーターピル
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(activePillBg)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { (tab, filledIcon, outlinedIcon) ->
                        val isSelected = currentTab == tab
                        val icon = if (isSelected) filledIcon else outlinedIcon
                        val tint by animateColorAsState(
                            if (isSelected) activeIconColor else inactiveIconColor,
                            label = "tabTint"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.08f else 0.96f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "tabScale"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onTabSelected(tab) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(23.dp)
                                        .scale(iconScale)
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(3.5.dp)
                                            .clip(CircleShape)
                                            .background(activeIconColor)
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
