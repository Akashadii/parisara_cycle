package com.parisara.cycle.presentation.buddy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.parisara.cycle.domain.model.BuddyLocation
import com.parisara.cycle.ui.theme.BuddyBlue
import com.parisara.cycle.ui.theme.GreenPrimary
import com.parisara.cycle.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuddyScreen(
    viewModel: BuddyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val cameraPositionState = rememberCameraPositionState {
        position = com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(
            uiState.currentLocation ?: LatLng(20.5937, 78.9629),
            14f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buddy System", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Share My Location",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (uiState.isSharing) "Sharing location..." else "Location hidden",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.isSharing) GreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = uiState.isSharing,
                        onCheckedChange = { enabled ->
                            if (enabled) viewModel.startSharing() else viewModel.stopSharing()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GreenPrimary,
                            checkedTrackColor = GreenPrimary.copy(alpha = 0.5f)
                        )
                    )
                }
            }

            if (uiState.isSharing) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = BuddyBlue.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = "Location shared only while on this screen",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                        color = BuddyBlue
                    )
                }
            }

            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = false),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = true
                )
            ) {
                uiState.currentLocation?.let { location ->
                    Marker(
                        state = MarkerState(position = location),
                        title = "You",
                        alpha = if (uiState.isSharing) 1f else 0.5f
                    )
                }

                uiState.buddies.forEach { buddy ->
                    Marker(
                        state = MarkerState(position = LatLng(buddy.lat, buddy.lng)),
                        title = buddy.displayName,
                        snippet = DateUtils.formatTimeAgo(buddy.timestamp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                items(uiState.buddies) { buddy ->
                    BuddyListItem(buddy = buddy)
                }
            }
        }
    }
}

@Composable
private fun BuddyListItem(buddy: BuddyLocation) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BuddyBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "C",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = buddy.displayName,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = DateUtils.formatTimeAgo(buddy.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}