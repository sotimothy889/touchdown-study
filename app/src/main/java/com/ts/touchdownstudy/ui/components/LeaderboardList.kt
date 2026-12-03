package com.ts.touchdownstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ts.touchdownstudy.viewmodel.LeaderboardDisplayItem

@Composable
fun LeaderboardList(
    rankings: List<LeaderboardDisplayItem>,
    currentUserId: Int,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(rankings) { item ->
            LeaderboardItem(
                item = item,
                isMe = item.id == currentUserId,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun LeaderboardItem(
    item: LeaderboardDisplayItem,
    isMe: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            contentColor = if (isMe) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#${item.rank}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(48.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = item.username,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal
                )
            }
            Text(
                text = item.minutesFormatted,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview
@Composable
fun LeaderboardListPreview() {
    LeaderboardList(
        rankings = listOf(
            LeaderboardDisplayItem(
                rank = 1,
                id = 3,
                username = "sybau User",
                minutesFormatted = "3h 0m"
            ), LeaderboardDisplayItem(
                rank = 2,
                id = 2,
                username = "Me",
                minutesFormatted = "2h 10m"
            ), LeaderboardDisplayItem(
                rank = 3,
                id = 98,
                username = "Bruhed",
                minutesFormatted = "2h 0m"
            )
        ),
        currentUserId = 2
    )
}

@Preview
@Composable
fun LeaderboardItemPreview() {
    LeaderboardItem(LeaderboardDisplayItem(2, 1,"sybauer", "2m"), false)
}