package com.parisara.cycle.presentation.map

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.parisara.cycle.domain.model.HazardType
import com.parisara.cycle.domain.model.SafeRouteResult
import com.parisara.cycle.presentation.ai.AiChatBottomSheet
import com.parisara.cycle.presentation.map.components.PinHazardBottomSheet
import com.parisara.cycle.presentation.map.components.RouteBottomSheet
import com.parisara.cycle.ui.theme.AlternateRouteGray
import com.parisara.cycle.ui.theme.GreenPrimary
import com.parisara.cycle.ui.theme.SafeRouteGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun HomeMapScreen(
    viewModel: HomeMapViewModel = hiltViewModel(),
    onNavigateToActiveRide: () -> Unit
) {
    val routeState by viewModel.routeState.collectAsState()
    val dangerPins by viewModel.dangerPins.collectAsState()
    val currentLocation by viewModel.currentLocation.collectAsState()
    val isLoadingLocation by viewModel.isLoadingLocation.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAiChat by remember { mutableStateOf(false) }
    var showPinSheet by remember { mutableStateOf(false) }
    var selectedPinLocation by remember { mutableStateOf<LatLng?>(null) }

    var searchQuery by remember { mutableStateOf("") }

    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    LaunchedEffect(Unit) {
        permissionsState.launchMultiplePermissionRequest()
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            currentLocation ?: LatLng(20.5937, 78.9629),
            14f
        )
    }

    LaunchedEffect(currentLocation) {
        currentLocation?.let { loc ->
            cameraPositionState.position = CameraPosition.fromLatLngZoom(loc, 14f)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Parisara Cycle", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPrimary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAiChat = true },
                containerColor = GreenPrimary
            ) {
                Icon(Icons.Default.Chat, contentDescription = "Ask AI", tint = Color.White)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = permissionsState.allPermissionsGranted
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    myLocationButtonEnabled = true,
                    mapToolbarEnabled = false
                ),
                onMapLongClick = { latLng ->
                    selectedPinLocation = latLng
                    showPinSheet = true
                }
            ) {
                currentLocation?.let { location ->
                    Marker(
                        state = MarkerState(position = location),
                        title = "Your Location",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                    )
                }

                dangerPins.forEach { pin ->
                    val hue = when (pin.type) {
                        HazardType.POTHOLE -> BitmapDescriptorFactory.HUE_RED
                        HazardType.DANGEROUS_INTERSECTION -> BitmapDescriptorFactory.HUE_ORANGE
                        HazardType.ROAD_BLOCKAGE -> BitmapDescriptorFactory.HUE_YELLOW
                        HazardType.BROKEN_PATH -> BitmapDescriptorFactory.HUE_VIOLET
                    }

                    Marker(
                        state = MarkerState(position = LatLng(pin.lat, pin.lng)),
                        title = pin.type.label,
                        snippet = pin.description,
                        icon = BitmapDescriptorFactory.defaultMarker(hue)
                    )
                }

                when (val state = routeState) {
                    is RouteUiState.Success -> {
                        state.result.allRoutePolylines.forEachIndexed { index, points ->
                            Polyline(
                                points = points,
                                color = if (index == 0) SafeRouteGreen else AlternateRouteGray,
                                width = if (index == 0) 12f else 8f
                            )
                        }

                        state.result.destination?.let { dest ->
                            Marker(
                                state = MarkerState(position = dest),
                                title = "Destination",
                                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                            )
                        }
                    }
                    else -> {}
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search for safe cycling routes...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            if (searchQuery.isNotBlank()) {
                                viewModel.searchAndFindRoute(searchQuery)
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Please enter a destination")
                                }
                            }
                        }) {
                            Icon(Icons.Default.Search, contentDescription = "Find Route")
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    colors = androidx.compose.material3.TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                    )
                )

                when (routeState) {
                    is RouteUiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(8.dp),
                            color = GreenPrimary
                        )
                    }
                    is RouteUiState.Error -> {
                        Text(
                            text = (routeState as RouteUiState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(8.dp).background(Color.White.copy(alpha = 0.7f))
                        )
                    }
                    else -> {}
                }
            }

            if (routeState is RouteUiState.Success) {
                val sheetState = rememberModalBottomSheetState()
                ModalBottomSheet(
                    onDismissRequest = { viewModel.clearRoute() },
                    sheetState = sheetState
                ) {
                    RouteBottomSheet(
                        routeResult = (routeState as RouteUiState.Success).result,
                        onStartRide = onNavigateToActiveRide
                    )
                }
            }
        }
    }

    if (showAiChat) {
        AiChatBottomSheet(onDismiss = { showAiChat = false })
    }

    if (showPinSheet && selectedPinLocation != null) {
        PinHazardBottomSheet(
            location = selectedPinLocation!!,
            onDismiss = {
                showPinSheet = false
                selectedPinLocation = null
            },
            onSubmit = { type, description ->
                scope.launch {
                    snackbarHostState.showSnackbar("Hazard reported! Thank you 🙏")
                    showPinSheet = false
                    selectedPinLocation = null
                }
            }
        )
    }
}

private val SafeRouteResult.destination: LatLng?
    get() = polylinePoints.lastOrNull()