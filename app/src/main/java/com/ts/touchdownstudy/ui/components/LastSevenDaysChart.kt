package com.ts.touchdownstudy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ts.touchdownstudy.data.repository.StudyRepository

@Composable
fun LastSevenDaysChart(
    chartModel: StudyRepository.ChartModel,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Last 7 Days",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Vertical axis labels (2 divisions)
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 4.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    chartModel.yAxisLabels.forEach { label ->
                        Text(
                            text = "${label}h",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                // Bars container
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    chartModel.bars.forEach { bar ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Plotting area anchored to bottom
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.6f)
                                        .fillMaxHeight(bar.heightFraction.coerceAtLeast(0.02f))
                                        .background(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = MaterialTheme.shapes.extraSmall
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            // Day label
                            Text(
                                text = bar.day,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun LastSevenDaysChartPreview() {
    LastSevenDaysChart(StudyRepository.ChartModel(
        yAxisLabels = listOf(1, 0),
        bars = listOf(
            StudyRepository.BarItem("D", 0.2f, "2h"),
            StudyRepository.BarItem("D", 0.3f, "2h"),
            StudyRepository.BarItem("D", 0.4f, "2h"),
            StudyRepository.BarItem("D", 0.5f, "2h"),
            StudyRepository.BarItem("D", 0.8f, "2h"),
            StudyRepository.BarItem("D", 0.1f, "2h"),
            StudyRepository.BarItem("D", 0.2f, "2h")

        ),
    ))
}