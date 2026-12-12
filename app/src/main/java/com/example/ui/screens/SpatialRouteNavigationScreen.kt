package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Villa
import androidx.compose.material.icons.filled.WindPower
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HeritageLandmark
import com.example.model.LandmarkPinKind
import com.example.ui.components.VettedTourismBadge
import com.example.ui.theme.AntiqueGoldSecondary
import com.example.ui.theme.ArReticleCyan
import com.example.ui.theme.MapCoastlineStroke
import com.example.ui.theme.MapLandmassParchment
import com.example.ui.theme.MapPaoayLake
import com.example.ui.theme.MapWestPhilippineSea
import com.example.ui.theme.OfflineSlate
import com.example.ui.theme.OnOfflineWhite
import com.example.ui.theme.TerracottaPrimary
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SpatialRouteNavigationScreen(
    landmarks: List<HeritageLandmark>,
    selectedLandmarkId: String,
    routePreviewActive: Boolean,
    hasBottomBar: Boolean,
    onSelectLandmark: (String) -> Unit,
    onToggleRoutePreview: () -> Unit,
    onOpenDossier: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val selectedLandmark = remember(landmarks, selectedLandmarkId) {
        landmarks.find { it.id == selectedLandmarkId } ?: landmarks.first()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = if (hasBottomBar) 88.dp else 16.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 1.dp
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = stringResource(R.string.map_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.map_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = OfflineSlate,
                            contentColor = OnOfflineWhite
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OfflinePin,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.map_cached_badge),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
                }
            }

            // Scrollable Map + Destination Drawer
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = if (hasBottomBar) 108.dp else 24.dp)
                ) {
                    // Interactive Vector Map View (380dp height matching HTML)
                    IlocosCoastalVectorMap(
                        landmarks = landmarks,
                        selectedLandmark = selectedLandmark,
                        routePreviewActive = routePreviewActive,
                        onSelectLandmark = onSelectLandmark
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

                    // Active Destination Card
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = stringResource(R.string.map_selected_dest),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${selectedLandmark.shortTitle}, ${selectedLandmark.municipality.substringBefore(",")}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    VettedTourismBadge(text = stringResource(R.string.map_vetted))
                                }

                                // Spatial Metrics (3-column grid)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1.3f)) {
                                            Text(
                                                text = "Coordinates",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = selectedLandmark.coordinatesLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Column(modifier = Modifier.weight(0.85f)) {
                                            Text(
                                                text = "Distance",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = selectedLandmark.distanceKm,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Column(modifier = Modifier.weight(0.85f)) {
                                            Text(
                                                text = "Drive Time",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = selectedLandmark.driveTime,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }

                                // Dual Navigation Triggers
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            val geoUri = Uri.parse(
                                                "geo:${selectedLandmark.latitude},${selectedLandmark.longitude}?q=${selectedLandmark.latitude},${selectedLandmark.longitude}(${Uri.encode(selectedLandmark.title)})"
                                            )
                                            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
                                            val webIntent = Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://maps.google.com/?q=${selectedLandmark.latitude},${selectedLandmark.longitude}")
                                            )
                                            runCatching {
                                                if (mapIntent.resolveActivity(context.packageManager) != null) {
                                                    context.startActivity(mapIntent)
                                                } else if (webIntent.resolveActivity(context.packageManager) != null) {
                                                    context.startActivity(webIntent)
                                                } else {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            "No external maps app installed. Use In-App Route Preview below."
                                                        )
                                                    }
                                                }
                                            }.onFailure {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Unable to launch external navigation app.")
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("map_open_external_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.map_open_external),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onToggleRoutePreview,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("map_preview_route_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AltRoute,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(
                                                if (routePreviewActive) R.string.map_in_app_preview_active else R.string.map_in_app_preview
                                            ),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }

                                // Cached Corridor Waypoints when In-App Preview Active
                                AnimatedVisibility(visible = routePreviewActive) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Cached Corridor Waypoints",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Surface(
                                                    onClick = { onOpenDossier(selectedLandmark.id) },
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.primaryContainer
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.MenuBook,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Text(
                                                            text = "Dossier",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                            selectedLandmark.routeWaypoints.forEachIndexed { idx, step ->
                                                Text(
                                                    text = "${idx + 1}. $step",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }

                                // Offline Notice
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Info,
                                        contentDescription = null,
                                        tint = OfflineSlate,
                                        modifier = Modifier.padding(top = 2.dp).size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.map_offline_notice),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (!hasBottomBar) {
                        Spacer(modifier = Modifier.navigationBarsPadding())
                    }
                }
            }
        }
    }
}

@Composable
private fun IlocosCoastalVectorMap(
    landmarks: List<HeritageLandmark>,
    selectedLandmark: HeritageLandmark,
    routePreviewActive: Boolean,
    onSelectLandmark: (String) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gpsPulse")
    val pulseRadiusMultiplier by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gpsPulseRadius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gpsPulseAlpha"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .background(MapWestPhilippineSea)
    ) {
        val density = LocalDensity.current
        val mapWidthPx = with(density) { maxWidth.toPx() }
        val mapHeightPx = with(density) { maxHeight.toPx() }

        // User Live GPS Origin (Laoag City Center, normalized from 412x380 viewBox)
        val userGpsNormX = 158f / 412f
        val userGpsNormY = 225f / 380f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 412f
            val sy = size.height / 380f

            // West Philippine Sea background
            drawRect(color = MapWestPhilippineSea)

            // Ilocos Norte Landmass Polygon
            val landmass = Path().apply {
                moveTo(165f * sx, 0f)
                lineTo(412f * sx, 0f)
                lineTo(412f * sx, 380f * sy)
                lineTo(110f * sx, 380f * sy)
                lineTo(120f * sx, 315f * sy)
                lineTo(95f * sx, 255f * sy)
                lineTo(118f * sx, 195f * sy)
                lineTo(138f * sx, 130f * sy)
                lineTo(178f * sx, 72f * sy)
                lineTo(245f * sx, 35f * sy)
                lineTo(310f * sx, 18f * sy)
                close()
            }
            drawPath(path = landmass, color = MapLandmassParchment)
            drawPath(
                path = landmass,
                color = MapCoastlineStroke,
                style = Stroke(width = 2.dp.toPx())
            )

            // Paoay Lake
            drawOval(
                color = MapPaoayLake,
                topLeft = Offset(154f * sx, 296f * sy),
                size = Size(36f * sx, 24f * sy)
            )

            // Manila North Road / Coastal Highway (dashed gold)
            val highwayPath = Path().apply {
                moveTo(148f * sx, 365f * sy)
                cubicTo(
                    152f * sx, 320f * sy,
                    142f * sx, 270f * sy,
                    158f * sx, 225f * sy
                )
                cubicTo(
                    175f * sx, 180f * sy,
                    172f * sx, 135f * sy,
                    202f * sx, 88f * sy
                )
                cubicTo(
                    228f * sx, 50f * sy,
                    278f * sx, 34f * sy,
                    335f * sx, 28f * sy
                )
            }
            drawPath(
                path = highwayPath,
                color = AntiqueGoldSecondary,
                style = Stroke(
                    width = 3.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 9f), 0f)
                )
            )

            // Active Route Polyline from Laoag GPS to Selected Landmark
            val startX = userGpsNormX * size.width
            val startY = userGpsNormY * size.height
            val endX = selectedLandmark.mapXFraction * size.width
            val endY = selectedLandmark.mapYFraction * size.height
            val ctrl1X = (startX + endX) / 2f + 16f * sx
            val ctrl1Y = (startY + endY) / 2f - 10f * sy

            val activeRoute = Path().apply {
                moveTo(startX, startY)
                quadraticTo(ctrl1X, ctrl1Y, endX, endY)
            }
            drawPath(
                path = activeRoute,
                color = TerracottaPrimary.copy(alpha = if (routePreviewActive) 1f else 0.25f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Pulsing User Live GPS Dot
            val gpsCenter = Offset(startX, startY)
            val dotRadius = 8.dp.toPx()
            drawCircle(
                color = ArReticleCyan.copy(alpha = pulseAlpha),
                radius = dotRadius * pulseRadiusMultiplier,
                center = gpsCenter
            )
            drawCircle(
                color = Color.White,
                radius = dotRadius + 2.dp.toPx(),
                center = gpsCenter
            )
            drawCircle(
                color = ArReticleCyan,
                radius = dotRadius,
                center = gpsCenter
            )
        }

        // 5 Custom Interactive Landmark Pins
        landmarks.forEach { landmark ->
            val isSelected = landmark.id == selectedLandmark.id
            val centerX = (landmark.mapXFraction * mapWidthPx).roundToInt()
            val centerY = (landmark.mapYFraction * mapHeightPx).roundToInt()
            val halfWidthPx = with(density) { 52.dp.toPx() }.roundToInt()
            val halfCirclePx = with(density) { 24.dp.toPx() }.roundToInt()

            Column(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (centerX - halfWidthPx).coerceIn(0, (mapWidthPx - halfWidthPx * 2).roundToInt().coerceAtLeast(0)),
                            y = (centerY - halfCirclePx).coerceIn(0, (mapHeightPx - halfCirclePx * 2).roundToInt().coerceAtLeast(0))
                        )
                    }
                    .width(104.dp)
                    .clickable { onSelectLandmark(landmark.id) }
                    .testTag("map_pin_${landmark.id}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val circleSize = if (isSelected) 40.dp else 36.dp
                Box(
                    modifier = Modifier
                        .size(circleSize)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
                        )
                        .border(
                            BorderStroke(
                                2.dp,
                                if (isSelected) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.primary
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (landmark.pinKind) {
                            LandmarkPinKind.CHURCH -> Icons.Filled.Church
                            LandmarkPinKind.LIGHTHOUSE -> Icons.Filled.LightMode
                            LandmarkPinKind.WIND_FARM -> Icons.Filled.WindPower
                            LandmarkPinKind.MANSION -> Icons.Filled.Villa
                            LandmarkPinKind.DUNES -> Icons.Filled.Landscape
                        },
                        contentDescription = landmark.mapPinLabel,
                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(if (isSelected) 20.dp else 18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f)
                    },
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = landmark.mapPinLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
