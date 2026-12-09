package com.karalog.app.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.karalog.app.ui.theme.*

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

    val dockBgColor = if (isDark) Color(0xFF141720) else Color(0xFFFFFFFF)
    val dockBorderColor = if (isDark) Color(0x2EFFFFFF) else Color(0x1A0E1528)
    val dockShadowColor = if (isDark) Color(0x99000000) else Color(0x2612182B)
    val activeIconColor = if (isDark) Color(0xFF818CF8) else Color(0xFF5558F5)
    val inactiveIconColor = if (isDark) Color(0xFF7B859B) else Color(0xFF8A94A8)
    val activePillBg = if (isDark) Color(0x2B818CF8) else Color(0x185558F5)

    // True Floating Island Dock with subtle transparent backdrop
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    if (isDark) listOf(
                        Color.Transparent,
                        Color(0xFF08090D).copy(alpha = 0.4f),
                        Color(0xFF08090D).copy(alpha = 0.92f)
                    ) else listOf(
                        Color.Transparent,
                        Color(0xFFF4F6FB).copy(alpha = 0.4f),
                        Color(0xFFF4F6FB).copy(alpha = 0.92f)
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Floating 3D Capsule Dock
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
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { (tab, filledIcon, outlinedIcon) ->
                    val isSelected = currentTab == tab
                    val icon = if (isSelected) filledIcon else outlinedIcon
                    val tint by animateColorAsState(
                        if (isSelected) activeIconColor else inactiveIconColor,
                        label = "tabTint"
                    )
                    val pillBg by animateColorAsState(
                        if (isSelected) activePillBg else Color.Transparent,
                        label = "tabBg"
                    )

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(pillBg)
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
                                modifier = Modifier.size(23.dp)
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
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
