package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.HeritageCatalog
import com.example.model.HeritageLandmark
import com.example.ui.components.IstoryaAsyncImage
import com.example.ui.components.PrintableHeritageCardsSheet
import com.example.ui.theme.ArReticleCyan
import com.example.ui.theme.ArScrimDark
import com.example.ui.theme.OnArScrimLight
import com.example.ui.theme.OnSuccessWhite
import com.example.ui.theme.OutlineStone
import com.example.ui.theme.OutlineVariantWarm
import com.example.ui.theme.SuccessGreen
import com.example.util.ArDetectionChannel
import com.example.util.ArScannerBitfield
import com.example.util.BitwiseHeritageEngine
import com.example.util.CardDetectionEvent
import com.example.util.HybridHeritageCardAnalyzer
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import kotlin.math.roundToInt

@Composable
fun ArViewfinderScreen(
    landmarks: List<HeritageLandmark>,
    activeLandmarkId: String,
    onSelectLandmark: (String) -> Unit,
    onClose: () -> Unit,
    onOpenRender: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    // 32-bit packed AR Scanner telemetry register (zero-allocation @JvmInline value class)
    val initialIdx = remember(landmarks, activeLandmarkId) {
        landmarks.indexOfFirst { it.id == activeLandmarkId }.coerceAtLeast(0)
    }
    var scannerBits by remember {
        mutableStateOf(
            ArScannerBitfield().withMatch(
                landmarkIndex = initialIdx,
                channel = ArDetectionChannel.NONE,
                hammingDist = 0,
                confidence = 0,
                locked = false
            )
        )
    }
    var liveDHash64 by remember {
        mutableLongStateOf(
            BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[activeLandmarkId] ?: 0L
        )
    }
    var showPrintableCardsSheet by remember { mutableStateOf(false) }
    var cameraControlRef by remember { mutableStateOf<Camera?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    // Zero-permission Android Photo Picker for scanning saved/downloaded card images
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            HybridHeritageCardAnalyzer.analyzePickedCardUri(
                context = context,
                uri = uri,
                fallbackLandmarkId = activeLandmarkId
            ) { event ->
                liveDHash64 = event.liveDHash64
                val matchedId = event.matchedLandmarkId ?: activeLandmarkId
                onSelectLandmark(matchedId)
                scannerBits = scannerBits.withMatch(
                    landmarkIndex = event.matchedLandmarkIndex,
                    channel = event.channel,
                    hammingDist = event.hammingDistance,
                    confidence = event.confidencePercent,
                    locked = true
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(scannerBits.isTorchOn, cameraControlRef) {
        cameraControlRef?.cameraControl?.enableTorch(scannerBits.isTorchOn)
    }

    val activeLandmark = remember(landmarks, activeLandmarkId, scannerBits.matchedLandmarkIndex) {
        landmarks.find { it.id == activeLandmarkId }
            ?: landmarks.getOrElse(scannerBits.matchedLandmarkIndex) { landmarks.first() }
    }

    // 1-Second Auto-Lock Controller: plays confirmation chime + haptic click, waits 1000ms,
    // and automatically opens the AR Floating Interactive Overlay.
    LaunchedEffect(scannerBits.isLocked, activeLandmark.id) {
        if (scannerBits.isLocked) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (!scannerBits.isMuted) {
                runCatching {
                    val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
                    toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 180)
                }
            }
            delay(1000L)
            if (scannerBits.isLocked) {
                onOpenRender(activeLandmark.id)
            }
        }
    }

    if (showPrintableCardsSheet) {
        PrintableHeritageCardsSheet(
            landmarks = landmarks,
            onDismiss = { showPrintableCardsSheet = false },
            onTestScanCard = { landmarkId ->
                showPrintableCardsSheet = false
                val idx = landmarks.indexOfFirst { it.id == landmarkId }.coerceAtLeast(0)
                onSelectLandmark(landmarkId)
                liveDHash64 = BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[landmarkId] ?: 0L
                scannerBits = scannerBits.withMatch(
                    landmarkIndex = idx,
                    channel = ArDetectionChannel.QR_BARCODE,
                    hammingDist = 0,
                    confidence = 100,
                    locked = true
                )
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArScrimDark)
    ) {
        // Live CameraX Preview + Hybrid Analyzer when granted & live mode active
        if (hasCameraPermission && !scannerBits.useSampleCardFeed) {
            CameraXHybridAnalyzerLayer(
                isLockedProvider = { scannerBits.isLocked },
                onCameraReady = { cam -> cameraControlRef = cam },
                onTelemetryEvent = { event: CardDetectionEvent ->
                    liveDHash64 = event.liveDHash64
                    if (event.matchedLandmarkId != null && !scannerBits.isLocked) {
                        onSelectLandmark(event.matchedLandmarkId)
                        scannerBits = scannerBits.withMatch(
                            landmarkIndex = event.matchedLandmarkIndex,
                            channel = event.channel,
                            hammingDist = event.hammingDistance,
                            confidence = event.confidencePercent,
                            locked = true
                        )
                    } else if (!scannerBits.isLocked) {
                        scannerBits = scannerBits.withMatch(
                            landmarkIndex = event.matchedLandmarkIndex,
                            channel = ArDetectionChannel.NONE,
                            hammingDist = event.hammingDistance,
                            confidence = event.confidencePercent,
                            locked = false
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            IstoryaAsyncImage(
                imageUrl = activeLandmark.heroImageUrl,
                drawableResId = activeLandmark.heroDrawableResId,
                contentDescription = "Live viewfinder aimed at official ISTORYA attraction card",
                modifier = Modifier.fillMaxSize()
            )
        }

        // Darkened ambient edges leaving crisp 75% center aperture
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ArScrimDark.copy(alpha = 0.78f),
                            Color.Transparent,
                            Color.Transparent,
                            ArScrimDark.copy(alpha = 0.86f)
                        )
                    )
                )
        )

        // Foreground HUD & Reticle
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Row & Instructional Pill
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Simulate Lock / Reset Search Pill
                    Surface(
                        onClick = {
                            if (scannerBits.isLocked) {
                                scannerBits = scannerBits.resetLock()
                            } else {
                                val idx = landmarks.indexOfFirst { it.id == activeLandmark.id }.coerceAtLeast(0)
                                liveDHash64 = BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[activeLandmark.id] ?: 0L
                                scannerBits = scannerBits.withMatch(
                                    landmarkIndex = idx,
                                    channel = ArDetectionChannel.PERCEPTUAL_DHASH,
                                    hammingDist = 0,
                                    confidence = 100,
                                    locked = true
                                )
                            }
                        },
                        shape = CircleShape,
                        color = ArScrimDark.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, OutlineStone),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ar_simulate_lock_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CenterFocusStrong,
                                contentDescription = null,
                                tint = ArReticleCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (scannerBits.isLocked) "Reset Search" else "Simulate Lock",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnArScrimLight
                            )
                        }
                    }

                    // Top Right HUD Controls: Photo Picker, Torch, Mute, Close
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = CircleShape,
                            color = ArScrimDark.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, OutlineStone),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ar_pick_card_photo_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoLibrary,
                                    contentDescription = "Scan card from photo library",
                                    tint = OnArScrimLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = { scannerBits = scannerBits.toggleTorch() },
                            shape = CircleShape,
                            color = if (scannerBits.isTorchOn) MaterialTheme.colorScheme.secondary else ArScrimDark.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, OutlineStone),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ar_torch_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (scannerBits.isTorchOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                                    contentDescription = "Toggle flashlight",
                                    tint = if (scannerBits.isTorchOn) MaterialTheme.colorScheme.onSecondary else OnArScrimLight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = { scannerBits = scannerBits.toggleMute() },
                            shape = CircleShape,
                            color = ArScrimDark.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, OutlineStone),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ar_mute_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (scannerBits.isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                                    contentDescription = "Mute or unmute narration",
                                    tint = OnArScrimLight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = onClose,
                            shape = CircleShape,
                            color = ArScrimDark.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, OutlineStone),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ar_close_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close AR Viewfinder",
                                    tint = OnArScrimLight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Floating Instructional Pill + Printable Cards Trigger
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ArScrimDark.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, OutlineStone.copy(alpha = 0.6f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Auto-Scan: QR Seal • Printed Title OCR • 64-Bit dHash",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnArScrimLight,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }

                    Surface(
                        onClick = { showPrintableCardsSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        shadowElevation = 6.dp,
                        modifier = Modifier.testTag("ar_open_printable_cards_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Badge,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "5 Cards",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            // Center 3:2 Target Alignment Reticle
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                ArTargetReticle(
                    isLocked = scannerBits.isLocked,
                    activeCardLabel = activeLandmark.cardCode,
                    detectionChannel = scannerBits.detectionChannel,
                    onTapReticle = {
                        if (scannerBits.isLocked) {
                            scannerBits = scannerBits.resetLock()
                        } else {
                            val idx = landmarks.indexOfFirst { it.id == activeLandmark.id }.coerceAtLeast(0)
                            liveDHash64 = BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[activeLandmark.id] ?: 0L
                            scannerBits = scannerBits.withMatch(
                                landmarkIndex = idx,
                                channel = ArDetectionChannel.PERCEPTUAL_DHASH,
                                hammingDist = 0,
                                confidence = 100,
                                locked = true
                            )
                        }
                    }
                )
            }

            // Bottom Card Selector, Bitwise Telemetry & Tracking Footer
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Bitwise Telemetry Pill (64-bit dHash + XOR Hamming Distance + 32-bit Packed Register)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ArScrimDark.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, ArReticleCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Memory,
                                contentDescription = null,
                                tint = ArReticleCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "dHash64 ${BitwiseHeritageEngine.formatHex64(liveDHash64)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnArScrimLight
                            )
                        }
                        Text(
                            text = "XOR Δ=${scannerBits.hammingDistance}b • Reg ${scannerBits.toHex32()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArReticleCyan
                        )
                    }
                }

                // Quick Marker Card Switcher (Offline Cached DB)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    itemsIndexed(landmarks, key = { _, it -> it.id }) { idx, item ->
                        val selected = item.id == activeLandmark.id
                        Surface(
                            onClick = {
                                onSelectLandmark(item.id)
                                liveDHash64 = BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[item.id] ?: 0L
                                scannerBits = scannerBits.withMatch(
                                    landmarkIndex = idx,
                                    channel = scannerBits.detectionChannel,
                                    hammingDist = 0,
                                    confidence = 100,
                                    locked = scannerBits.isLocked
                                )
                            },
                            shape = CircleShape,
                            color = if (selected) ArReticleCyan else ArScrimDark.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, if (selected) ArReticleCyan else OutlineStone.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = item.cardCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) ArScrimDark else OnArScrimLight,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (hasCameraPermission) {
                        item {
                            Surface(
                                onClick = { scannerBits = scannerBits.toggleSampleFeed() },
                                shape = CircleShape,
                                color = ArScrimDark.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, OutlineStone.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = if (scannerBits.useSampleCardFeed) "Use Live Camera" else "Sample Card Feed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnArScrimLight,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Tracking Footer Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ArScrimDark.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, OutlineStone.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Hybrid Engine: QR + OCR + 64-Bit dHash",
                                style = MaterialTheme.typography.labelMedium,
                                color = OnArScrimLight
                            )
                            Text(
                                text = stringResource(R.string.ar_cards_cached),
                                style = MaterialTheme.typography.bodySmall,
                                color = OutlineVariantWarm
                            )
                        }

                        Button(
                            onClick = { onOpenRender(activeLandmark.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ar_open_render_button")
                        ) {
                            Text(
                                text = stringResource(R.string.ar_open_render),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArTargetReticle(
    isLocked: Boolean,
    activeCardLabel: String,
    detectionChannel: ArDetectionChannel,
    onTapReticle: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanline")
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0.04f,
        targetValue = 0.94f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanlineProgress"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 2f)
            .clickable(onClick = onTapReticle),
        contentAlignment = Alignment.Center
    ) {
        val boxHeightPx = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.dp.toPx()
            val dashEffect = if (isLocked) null else PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
            drawRoundRect(
                color = if (isLocked) SuccessGreen else ArReticleCyan.copy(alpha = 0.82f),
                style = Stroke(width = strokePx, pathEffect = dashEffect),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
            )

            // 4 Corner Brackets
            val bracketLen = 28.dp.toPx()
            val bracketWidth = 4.dp.toPx()
            val bracketColor = if (isLocked) SuccessGreen else ArReticleCyan
            val corners = listOf(
                Path().apply {
                    moveTo(0f, bracketLen)
                    lineTo(0f, 0f)
                    lineTo(bracketLen, 0f)
                },
                Path().apply {
                    moveTo(size.width - bracketLen, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, bracketLen)
                },
                Path().apply {
                    moveTo(0f, size.height - bracketLen)
                    lineTo(0f, size.height)
                    lineTo(bracketLen, size.height)
                },
                Path().apply {
                    moveTo(size.width - bracketLen, size.height)
                    lineTo(size.width, size.height)
                    lineTo(size.width, size.height - bracketLen)
                }
            )
            corners.forEach { path ->
                drawPath(
                    path = path,
                    color = bracketColor,
                    style = Stroke(width = bracketWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Animated Pulse Scanning Line when Searching
        if (!isLocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(0, (boxHeightPx * scanProgress).roundToInt()) }
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ArReticleCyan,
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Searching Indicator
        AnimatedVisibility(
            visible = !isLocked,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180))
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ArScrimDark.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, ArReticleCyan.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = ArReticleCyan,
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = stringResource(R.string.ar_looking_card),
                        style = MaterialTheme.typography.labelLarge,
                        color = OnArScrimLight
                    )
                }
            }
        }

        // Locked Indicator (Auto-opening AR Overlay after 1 second)
        AnimatedVisibility(
            visible = isLocked,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180))
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SuccessGreen,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = OnSuccessWhite,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "$activeCardLabel Locked • ${detectionChannel.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnSuccessWhite
                        )
                    }
                    Text(
                        text = "Opening AR Overlay in 1s…",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSuccessWhite.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraXHybridAnalyzerLayer(
    isLockedProvider: () -> Boolean,
    onCameraReady: (Camera?) -> Unit,
    onTelemetryEvent: (CardDetectionEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val analyzer = remember {
        HybridHeritageCardAnalyzer(
            isLockedProvider = isLockedProvider,
            onTelemetryUpdate = { event ->
                mainExecutor.execute {
                    onTelemetryEvent(event)
                }
            }
        )
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(analysisExecutor, analyzer)
                    }

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )
                onCameraReady(camera)
            }
        }
        cameraProviderFuture.addListener(listener, mainExecutor)

        onDispose {
            runCatching {
                cameraProviderFuture.get().unbindAll()
            }
            analyzer.close()
            analysisExecutor.shutdown()
            onCameraReady(null)
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
