package com.parisara.cycle.presentation.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.core.entry.entryModelOf
import com.parisara.cycle.domain.model.BadgeTier
import com.parisara.cycle.presentation.stats.components.RideHistoryCard
import com.parisara.cycle.presentation.stats.components.StatCard
import com.parisara.cycle.ui.theme.ChartBlue
import com.parisara.cycle.ui.theme.ChartDarkGreen
import com.parisara.cycle.ui.theme.ChartGreen
import com.parisara.cycle.ui.theme.ChartTeal
import com.parisara.cycle.ui.theme.GreenPrimary
import com.parisara.cycle.util.Co2Calculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoStatsScreen(
    viewModel: EcoStatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val recentRides by viewModel.recentRides.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Green Impact 🌿", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is EcoStatsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Loading...")
                }
            }

            is EcoStatsUiState.Success -> {
                val stats = state.stats
                val currentBadge = viewModel.getCurrentBadge(stats.allTimeCo2Grams)
                val (nextBadge, kgToNext) = viewModel.getNextBadgeInfo(stats.allTimeCo2Grams)
                val progress = viewModel.getBadgeProgress(stats.allTimeCo2Grams)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 8.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatCard(
                                title = "Today",
                                value = Co2Calculator.formatKg(stats.todayCo2Grams),
                                backgroundColor = ChartGreen,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                title = "This Week",
                                value = Co2Calculator.formatKg(stats.weekCo2Grams),
                                backgroundColor = ChartTeal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatCard(
                                title = "This Month",
                                value = Co2Calculator.formatKg(stats.monthCo2Grams),
                                backgroundColor = ChartBlue,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                title = "All Time",
                                value = Co2Calculator.formatKg(stats.allTimeCo2Grams),
                                backgroundColor = ChartDarkGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Last 7 Days CO2",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                val entries = stats.last7DaysData.map { it.co2Grams.toFloat() }
                                if (entries.isNotEmpty()) {
                                    val chartEntryModel = entryModelOf(*entries.toTypedArray())

                                    Chart(
                                        chart = columnChart(),
                                        model = chartEntryModel,
                                        startAxis = rememberStartAxis(),
                                        bottomAxis = rememberBottomAxis(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .padding(top = 16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "No data for last 7 days",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            colors = CardDefaults.cardColors(containerColor = GreenPrimary.copy(alpha = 0.1f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentBadge.icon,
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                    Column(modifier = Modifier.padding(start = 12.dp)) {
                                        Text(
                                            text = currentBadge.label,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = GreenPrimary
                                        )
                                        Text(
                                            text = "${stats.totalRides} rides • %.1f km total".format(stats.totalDistanceKm),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }

                                if (nextBadge != null) {
                                    Text(
                                        text = "%.1f kg to ${nextBadge.label} ${nextBadge.icon}".format(kgToNext),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )

                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = GreenPrimary,
                                        trackColor = GreenPrimary.copy(alpha = 0.2f)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Recent Rides",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(16.dp, 8.dp)
                        )
                    }

                    items(recentRides) { ride ->
                        RideHistoryCard(ride = ride)
                    }
                }
            }

            is EcoStatsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}