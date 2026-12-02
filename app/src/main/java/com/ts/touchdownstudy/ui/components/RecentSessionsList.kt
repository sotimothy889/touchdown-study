package com.ts.touchdownstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ts.touchdownstudy.viewmodel.SessionDisplay

@Composable
fun RecentSessionsList(
    recentSessions: List<SessionDisplay>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Recent Sessions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        recentSessions.forEach { session ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Subject: ${session.subject ?: "None"}", fontWeight = FontWeight.Bold)
                    Text("Note: ${session.note ?: "None"}")
                    Text("Duration: ${session.minutesFormatted} | Started: ${session.startedAt}")
                }
            }
        }
    }
}
