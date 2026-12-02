package com.ts.touchdownstudy.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ts.touchdownstudy.viewmodel.DayStatDisplay

@Composable
fun LastSevenDaysChart(
    last7Days: List<DayStatDisplay>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Last 7 Days",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        last7Days.forEach { dayStat ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(dayStat.day)
                    Text(dayStat.minutesFormatted, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
