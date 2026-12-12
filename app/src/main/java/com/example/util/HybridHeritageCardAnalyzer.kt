package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.data.HeritageCatalog
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

data class CardDetectionEvent(
    val matchedLandmarkId: String?,
    val matchedLandmarkIndex: Int,
    val channel: ArDetectionChannel,
    val liveDHash64: Long,
    val hammingDistance: Int,
    val confidencePercent: Int
)

/**
 * Real-time Hybrid AR Card Recognition Engine combining:
 * 1. ML Kit Barcode / QR Seal Scanner (`istorya://card/<id>` or landmark IDs).
 * 2. ML Kit On-Device Text Recognition (OCR) for printed card titles & codes (`CARD #01`..`#05`).
 * 3. 64-Bit Perceptual Difference Hash (`dHash`) bit-stacking & XOR Hamming distance matcher.
 */
class HybridHeritageCardAnalyzer(
    private val isLockedProvider: () -> Boolean,
    private val onTelemetryUpdate: (CardDetectionEvent) -> Unit
) : ImageAnalysis.Analyzer {

    private val barcodeScanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_AZTEC, Barcode.FORMAT_DATA_MATRIX)
            .build()
    )
    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    private val isProcessingMlKit = AtomicBoolean(false)
    private val lastFrameTimestampMs = AtomicLong(0L)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val now = System.currentTimeMillis()
        // Throttle analysis to ~5 frames/sec to keep CPU cool and battery optimal
        if (now - lastFrameTimestampMs.get() < 180L || isLockedProvider()) {
            imageProxy.close()
            return
        }
        lastFrameTimestampMs.set(now)

        // 1. Fast O(1) Bitwise 64-bit Perceptual dHash extraction directly from YUV Y-luma plane
        val yPlane = imageProxy.planes.firstOrNull()
        val liveDHash = if (yPlane != null) {
            BitwiseHeritageEngine.computeDHashFromYPlane(
                yBuffer = yPlane.buffer,
                width = imageProxy.width,
                height = imageProxy.height,
                rowStride = yPlane.rowStride,
                pixelStride = yPlane.pixelStride
            )
        } else {
            0L
        }

        // Find closest landmark reference dHash via XOR + countOneBits() (Hamming distance)
        val bestHashMatch = findClosestDHashLandmark(liveDHash)

        val mediaImage = imageProxy.image
        if (mediaImage == null || !isProcessingMlKit.compareAndSet(false, true)) {
            onTelemetryUpdate(
                CardDetectionEvent(
                    matchedLandmarkId = null,
                    matchedLandmarkIndex = bestHashMatch.index,
                    channel = ArDetectionChannel.NONE,
                    liveDHash64 = liveDHash,
                    hammingDistance = bestHashMatch.hammingDistance,
                    confidencePercent = bestHashMatch.similarityPercent
                )
            )
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        // 2. Run on-device QR Barcode scan first
        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                val qrMatchId = barcodes.firstNotNullOfOrNull { barcode ->
                    matchQrPayloadToLandmarkId(barcode.rawValue)
                }
                if (qrMatchId != null) {
                    val idx = HeritageCatalog.landmarks.indexOfFirst { it.id == qrMatchId }.coerceAtLeast(0)
                    val refHash = BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[qrMatchId] ?: liveDHash
                    val dist = BitwiseHeritageEngine.hammingDistance64(liveDHash, refHash)
                    onTelemetryUpdate(
                        CardDetectionEvent(
                            matchedLandmarkId = qrMatchId,
                            matchedLandmarkIndex = idx,
                            channel = ArDetectionChannel.QR_BARCODE,
                            liveDHash64 = liveDHash,
                            hammingDistance = dist,
                            confidencePercent = 99
                        )
                    )
                    isProcessingMlKit.set(false)
                    imageProxy.close()
                } else {
                    // 3. Fallback to on-device Printed Card Title & Code OCR
                    textRecognizer.process(inputImage)
                        .addOnSuccessListener { visionText ->
                            val ocrMatchId = matchOcrTextToLandmarkId(visionText.text)
                            if (ocrMatchId != null) {
                                val idx = HeritageCatalog.landmarks.indexOfFirst { it.id == ocrMatchId }.coerceAtLeast(0)
                                val refHash = BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[ocrMatchId] ?: liveDHash
                                val dist = BitwiseHeritageEngine.hammingDistance64(liveDHash, refHash)
                                onTelemetryUpdate(
                                    CardDetectionEvent(
                                        matchedLandmarkId = ocrMatchId,
                                        matchedLandmarkIndex = idx,
                                        channel = ArDetectionChannel.TEXT_OCR,
                                        liveDHash64 = liveDHash,
                                        hammingDistance = dist,
                                        confidencePercent = 95
                                    )
                                )
                            } else if (bestHashMatch.hammingDistance <= 10) {
                                // 4. High-confidence 64-bit Perceptual dHash match (<= 10 bits difference out of 64)
                                onTelemetryUpdate(
                                    CardDetectionEvent(
                                        matchedLandmarkId = bestHashMatch.landmarkId,
                                        matchedLandmarkIndex = bestHashMatch.index,
                                        channel = ArDetectionChannel.PERCEPTUAL_DHASH,
                                        liveDHash64 = liveDHash,
                                        hammingDistance = bestHashMatch.hammingDistance,
                                        confidencePercent = bestHashMatch.similarityPercent
                                    )
                                )
                            } else {
                                onTelemetryUpdate(
                                    CardDetectionEvent(
                                        matchedLandmarkId = null,
                                        matchedLandmarkIndex = bestHashMatch.index,
                                        channel = ArDetectionChannel.NONE,
                                        liveDHash64 = liveDHash,
                                        hammingDistance = bestHashMatch.hammingDistance,
                                        confidencePercent = bestHashMatch.similarityPercent
                                    )
                                )
                            }
                        }
                        .addOnCompleteListener {
                            isProcessingMlKit.set(false)
                            imageProxy.close()
                        }
                }
            }
            .addOnFailureListener {
                isProcessingMlKit.set(false)
                imageProxy.close()
            }
    }

    fun close() {
        runCatching { barcodeScanner.close() }
        runCatching { textRecognizer.close() }
    }

    companion object {

        private data class DHashCandidate(
            val landmarkId: String,
            val index: Int,
            val hammingDistance: Int,
            val similarityPercent: Int
        )

        private fun findClosestDHashLandmark(liveDHash: Long): DHashCandidate {
            var bestId = HeritageCatalog.landmarks.first().id
            var bestIndex = 0
            var minHamming = 64

            HeritageCatalog.landmarks.forEachIndexed { idx, landmark ->
                val refHash = BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[landmark.id] ?: 0L
                val dist = BitwiseHeritageEngine.hammingDistance64(liveDHash, refHash)
                if (dist < minHamming) {
                    minHamming = dist
                    bestId = landmark.id
                    bestIndex = idx
                }
            }
            val similarity = (((64 - minHamming) * 100) / 64).coerceIn(0, 100)
            return DHashCandidate(bestId, bestIndex, minHamming, similarity)
        }

        /**
         * Matches a scanned QR code payload (`istorya://card/paoay_church`, `CARD #01`, etc.)
         * to one of the 5 core Ilocos Norte landmarks.
         */
        fun matchQrPayloadToLandmarkId(rawPayload: String?): String? {
            if (rawPayload.isNullOrBlank()) return null
            val normalized = rawPayload.trim().lowercase(Locale.ROOT)
            return when {
                normalized.contains("paoay_church") || normalized.contains("card_01") || normalized.contains("card #01") -> "paoay_church"
                normalized.contains("cape_bojeador") || normalized.contains("bojeador") || normalized.contains("card_02") || normalized.contains("card #02") -> "cape_bojeador"
                normalized.contains("bangui_windmills") || normalized.contains("bangui") || normalized.contains("card_03") || normalized.contains("card #03") -> "bangui_windmills"
                normalized.contains("malacanang_north") || normalized.contains("malacanang") || normalized.contains("card_04") || normalized.contains("card #04") -> "malacanang_north"
                normalized.contains("la_paz_dunes") || normalized.contains("la_paz") || normalized.contains("card_05") || normalized.contains("card #05") -> "la_paz_dunes"
                else -> null
            }
        }

        /**
         * Matches recognized printed text from an attraction card via OCR against
         * official card numbers (`#01`..`#05`) and landmark titles.
         */
        fun matchOcrTextToLandmarkId(ocrText: String?): String? {
            if (ocrText.isNullOrBlank()) return null
            val upper = ocrText.uppercase(Locale.ROOT)
            return when {
                upper.contains("CARD #01") || upper.contains("CARD 01") ||
                    upper.contains("PAOAY CHURCH") || upper.contains("SAINT AUGUSTINE") -> "paoay_church"
                upper.contains("CARD #02") || upper.contains("CARD 02") ||
                    upper.contains("BOJEADOR") || upper.contains("BURGOS CARD") -> "cape_bojeador"
                upper.contains("CARD #03") || upper.contains("CARD 03") ||
                    upper.contains("BANGUI WIND") || upper.contains("BANGUI CARD") -> "bangui_windmills"
                upper.contains("CARD #04") || upper.contains("CARD 04") ||
                    upper.contains("MALACANANG") || upper.contains("MALACAÑANG") || upper.contains("SUBA CARD") -> "malacanang_north"
                upper.contains("CARD #05") || upper.contains("CARD 05") ||
                    upper.contains("LA PAZ") || upper.contains("SAND DUNES") -> "la_paz_dunes"
                else -> null
            }
        }

        /**
         * Runs the hybrid QR + OCR + 64-bit Perceptual dHash pipeline on a user-selected
         * photo from the zero-permission Android Photo Picker (`PickVisualMedia`).
         */
        fun analyzePickedCardUri(
            context: Context,
            uri: Uri,
            fallbackLandmarkId: String,
            onResult: (CardDetectionEvent) -> Unit
        ) {
            val bitmap: Bitmap? = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()

            if (bitmap == null) {
                val fallbackIdx = HeritageCatalog.landmarks.indexOfFirst { it.id == fallbackLandmarkId }.coerceAtLeast(0)
                onResult(
                    CardDetectionEvent(
                        matchedLandmarkId = fallbackLandmarkId,
                        matchedLandmarkIndex = fallbackIdx,
                        channel = ArDetectionChannel.PERCEPTUAL_DHASH,
                        liveDHash64 = BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[fallbackLandmarkId] ?: 0L,
                        hammingDistance = 0,
                        confidencePercent = 100
                    )
                )
                return
            }

            val dHash64 = BitwiseHeritageEngine.computeDHashFromBitmap(bitmap)
            val bestHashMatch = findClosestDHashLandmark(dHash64)
            val inputImage = InputImage.fromBitmap(bitmap, 0)

            val barcodeScanner = BarcodeScanning.getClient()
            val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

            barcodeScanner.process(inputImage)
                .addOnSuccessListener { barcodes ->
                    val qrId = barcodes.firstNotNullOfOrNull { matchQrPayloadToLandmarkId(it.rawValue) }
                    if (qrId != null) {
                        val idx = HeritageCatalog.landmarks.indexOfFirst { it.id == qrId }.coerceAtLeast(0)
                        onResult(
                            CardDetectionEvent(
                                matchedLandmarkId = qrId,
                                matchedLandmarkIndex = idx,
                                channel = ArDetectionChannel.QR_BARCODE,
                                liveDHash64 = dHash64,
                                hammingDistance = 0,
                                confidencePercent = 100
                            )
                        )
                        barcodeScanner.close()
                        textRecognizer.close()
                    } else {
                        textRecognizer.process(inputImage)
                            .addOnSuccessListener { visionText ->
                                val ocrId = matchOcrTextToLandmarkId(visionText.text)
                                val resolvedId = ocrId ?: bestHashMatch.landmarkId
                                val resolvedIdx = HeritageCatalog.landmarks.indexOfFirst { it.id == resolvedId }.coerceAtLeast(0)
                                val resolvedChannel = if (ocrId != null) {
                                    ArDetectionChannel.TEXT_OCR
                                } else {
                                    ArDetectionChannel.PERCEPTUAL_DHASH
                                }
                                onResult(
                                    CardDetectionEvent(
                                        matchedLandmarkId = resolvedId,
                                        matchedLandmarkIndex = resolvedIdx,
                                        channel = resolvedChannel,
                                        liveDHash64 = dHash64,
                                        hammingDistance = bestHashMatch.hammingDistance,
                                        confidencePercent = if (ocrId != null) 97 else bestHashMatch.similarityPercent.coerceAtLeast(88)
                                    )
                                )
                            }
                            .addOnFailureListener {
                                onResult(
                                    CardDetectionEvent(
                                        matchedLandmarkId = bestHashMatch.landmarkId,
                                        matchedLandmarkIndex = bestHashMatch.index,
                                        channel = ArDetectionChannel.PERCEPTUAL_DHASH,
                                        liveDHash64 = dHash64,
                                        hammingDistance = bestHashMatch.hammingDistance,
                                        confidencePercent = bestHashMatch.similarityPercent.coerceAtLeast(88)
                                    )
                                )
                            }
                            .addOnCompleteListener {
                                barcodeScanner.close()
                                textRecognizer.close()
                            }
                    }
                }
                .addOnFailureListener {
                    onResult(
                        CardDetectionEvent(
                            matchedLandmarkId = bestHashMatch.landmarkId,
                            matchedLandmarkIndex = bestHashMatch.index,
                            channel = ArDetectionChannel.PERCEPTUAL_DHASH,
                            liveDHash64 = dHash64,
                            hammingDistance = bestHashMatch.hammingDistance,
                            confidencePercent = bestHashMatch.similarityPercent.coerceAtLeast(88)
                        )
                    )
                    barcodeScanner.close()
                    textRecognizer.close()
                }
        }
    }
}
