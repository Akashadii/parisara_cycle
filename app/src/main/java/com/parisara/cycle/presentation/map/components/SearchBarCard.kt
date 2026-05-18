package com.parisara.cycle.presentation.map.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.parisara.cycle.ui.theme.GreenPrimary
import com.parisara.cycle.ui.theme.GreenTertiary

@Composable
fun SearchBarCard(
    currentLocation: LatLng?,
    onDestinationSelected: (LatLng) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var destinationText by remember { mutableStateOf("") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "Current Location",
                tint = GreenPrimary,
                modifier = Modifier.padding(end = 8.dp)
            )

            OutlinedTextField(
                value = currentLocation?.let { "%.4f, %.4f".format(it.latitude, it.longitude) } ?: "Getting location...",
                onValueChange = {},
                modifier = Modifier.weight(1f),
                label = { Text("From") },
                readOnly = true,
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = GreenPrimary)
                }
            )
        }
    }
}