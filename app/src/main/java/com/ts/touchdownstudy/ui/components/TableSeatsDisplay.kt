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
import com.ts.touchdownstudy.viewmodel.SeatDisplayItem

@Composable
fun TableSeatsDisplay(
    followingCount: Int,
    seats: List<SeatDisplayItem>,
    modifier: Modifier = Modifier
) {
    if (followingCount == 0 && seats.isEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Follow someone to fill your table!",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Table Seats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(seats) { seat ->
                    SeatRow(seat = seat)
                }
            }
        }
    }
}

@Composable
fun SeatRow(seat: SeatDisplayItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = seat.username,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                if (!seat.subject.isNullOrBlank()) {
                    Text(
                        text = "Subject: ${seat.subject}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (!seat.note.isNullOrBlank()) {
                    Text(
                        text = "Note: ${seat.note}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = seat.status.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = when (seat.status) {
                        "studying" -> MaterialTheme.colorScheme.primary
                        "idle" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.outline
                    }
                )
                Text(
                    text = "${seat.minutesTodayFormatted} today",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview
@Composable
fun TableSeatsDisplayPreview() {
    TableSeatsDisplay(
        2,
        listOf(
            SeatDisplayItem(
                1,
                "hi",
                "studying",
                minutesTodayFormatted = "5h",
                subject = "tspmo",
                note = "fahhhh",
                startedAt = 0
            ), SeatDisplayItem(
                1,
                "hi",
                "studying",
                minutesTodayFormatted = "5h",
                subject = "",
                note = "",
                startedAt = 0
            )
        )
    )
}