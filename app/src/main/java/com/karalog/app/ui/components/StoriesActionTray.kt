package com.karalog.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karalog.app.ui.theme.*

@Composable
fun StoriesActionTray(
    onSearchClick: () -> Unit,
    onSingClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StoryActionItem(
            icon = Icons.Default.Search,
            label = "曲を探す",
            accentColor = AccentPrimary,
            onClick = onSearchClick
        )
        StoryActionItem(
            icon = Icons.Default.Mic,
            label = "フリー歌唱",
            accentColor = AccentRose,
            onClick = onSingClick
        )
        StoryActionItem(
            icon = Icons.Default.Schedule,
            label = "歌唱履歴",
            accentColor = AccentGold,
            onClick = onHistoryClick
        )
        StoryActionItem(
            icon = Icons.Default.Add,
            label = "曲を登録",
            accentColor = AccentEmerald,
            onClick = onAddClick
        )
    }
}

@Composable
private fun StoryActionItem(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            shape = CircleShape,
            color = CardBg,
            border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.3f)),
            shadowElevation = 3.dp,
            modifier = Modifier.size(56.dp),
            onClick = onClick
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(accentColor.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSub
        )
    }
}
