package com.ts.touchdownstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun StartSessionFormCard(
    subjectInput: String,
    noteInput: String,
    onSubjectChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onStartSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Start Study Session",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = subjectInput,
                onValueChange = onSubjectChanged,
                label = { Text("Subject (max 30 chars)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = noteInput,
                onValueChange = onNoteChanged,
                label = { Text("Note (max 60 chars)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onStartSession,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lock In")
            }
        }
    }
}

@Preview
@Composable
fun StartSessionFormCardPreview() {
    StartSessionFormCard(
        subjectInput = "",
        noteInput = "",
        onSubjectChanged = {},
        onNoteChanged = {},
        onStartSession = {}
    )
}