package com.ts.touchdownstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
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
            RecentSessionItem(session)
        }
    }
}

@Composable
fun RecentSessionItem(session: SessionDisplay) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(session.subject ?: "General study sesh", fontWeight = FontWeight.Bold)
            Text(session.note ?: "No note")
            Text("From ${session.startedAtFormatted} for ${session.minutesFormatted}")
        }
    }
}

@Preview
@Composable
fun RecentSessionItemPreview() {
    RecentSessionItem(SessionDisplay(
        id = 2,
        userId = 2,
        subject = "tspmo",
        note = "stop",
        status = "dying",
        startedAtFormatted = "startTIme",
        endedAtFormatted = "endTIme",
        minutesFormatted = "durationS"
    ))
}