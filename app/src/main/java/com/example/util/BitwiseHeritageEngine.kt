package com.example.util

import android.graphics.Bitmap
import java.nio.ByteBuffer

/**
 * High-performance Bitwise Algorithms Engine for ISTORYA.
 *
 * Implements:
 * 1. Bit-Packing & Unpacking (`shl`, `ushr`, `and`, `or`, `inv`) into 64-bit Long and 32-bit Int registers.
 * 2. Bit-Stacking for 10-question Quiz Answer Frames (10 x 3-bit slots stacked in a 30-bit segment).
 * 3. Bit-Stacking 64-Bit Perceptual Difference Hash (`dHash`) from 9x8 Y-plane luminance or ARGB bitmaps.
 * 4. Hardware Population Count (`countOneBits()`) and Bitwise XOR (`xor`) for O(1) Hamming distance
 *    and O(1) Visited Passport stamp counting.
 */
object BitwiseHeritageEngine {

    // =========================================================================
    // 1. 64-BIT PACKED HERITAGE STATE REGISTER LAYOUT
    // =========================================================================
    // Bits  0..4  (5 bits) : Visited Passport Bitmask (5 core landmarks: 1L shl index)
    // Bit   5     (1 bit)  : Offline Mode Ready flag (1 = offline ready, 0 = online sync)
    // Bit   6     (1 bit)  : In-App Route Preview Active flag (1 = active, 0 = hidden)
    // Bits  7..9  (3 bits) : Active AR Landmark Index (0..4)
    // Bits 10..12 (3 bits) : Selected Map Route Landmark Index (0..4)
    // Bits 13..16 (4 bits) : Best Quiz Score (0..10)
    // Bits 17..20 (4 bits) : Current Quiz Question Index (0..9)
    // Bits 21..50 (30 bits): Stacked Quiz Answer History (10 questions x 3-bit slot: 0=none, 1=A, 2=B, 3=C, 4=D)
    // Bit  51     (1 bit)  : Quiz Completed Flag

    const val PASSPORT_SHIFT = 0
    const val PASSPORT_MASK = 0x1FL // 0b11111 (5 landmarks)

    const val OFFLINE_BIT_SHIFT = 5
    const val ROUTE_PREVIEW_BIT_SHIFT = 6

    const val AR_LANDMARK_SHIFT = 7
    const val AR_LANDMARK_MASK = 0x7L // 3 bits (0..7)

    const val MAP_LANDMARK_SHIFT = 10
    const val MAP_LANDMARK_MASK = 0x7L // 3 bits (0..7)

    const val BEST_SCORE_SHIFT = 13
    const val BEST_SCORE_MASK = 0xFL // 4 bits (0..15)

    const val QUIZ_INDEX_SHIFT = 17
    const val QUIZ_INDEX_MASK = 0xFL // 4 bits (0..15)

    const val QUIZ_STACK_BASE_SHIFT = 21
    const val QUIZ_SLOT_BITS = 3
    const val QUIZ_SLOT_MASK = 0x7L // 3 bits per question (0..4)

    const val QUIZ_COMPLETED_BIT_SHIFT = 51

    /**
     * Default 64-bit register state:
     * - Offline Mode Ready = 1 (bit 5)
     * - In-App Route Preview = 1 (bit 6)
     * - Active AR Landmark = 0 (Paoay Church)
     * - Selected Map Landmark = 1 (Cape Bojeador Lighthouse)
     */
    val DEFAULT_PACKED_REGISTER: Long =
        (1L shl OFFLINE_BIT_SHIFT) or
            (1L shl ROUTE_PREVIEW_BIT_SHIFT) or
            (0L shl AR_LANDMARK_SHIFT) or
            (1L shl MAP_LANDMARK_SHIFT)

    /**
     * Generic bit-packing helper: clears the target bit window using `and (mask shl shift).inv()`
     * and inserts the masked value using `or ((value and mask) shl shift)`.
     */
    fun packBits(register: Long, value: Long, shift: Int, mask: Long): Long {
        val cleared = register and (mask shl shift).inv()
        val inserted = (value and mask) shl shift
        return cleared or inserted
    }

    /**
     * Generic bit-unpacking helper: unsigned right-shifts by `shift` and masks with `mask`.
     */
    fun unpackBits(register: Long, shift: Int, mask: Long): Long {
        return (register ushr shift) and mask
    }

    fun getFlag(register: Long, bitShift: Int): Boolean {
        return ((register ushr bitShift) and 1L) == 1L
    }

    fun setFlag(register: Long, bitShift: Int, enabled: Boolean): Long {
        val bitMask = 1L shl bitShift
        return if (enabled) {
            register or bitMask
        } else {
            register and bitMask.inv()
        }
    }

    fun toggleFlag(register: Long, bitShift: Int): Long {
        return register xor (1L shl bitShift)
    }

    // =========================================================================
    // 2. BIT-STACKED 64-BIT PERCEPTUAL DIFFERENCE HASH (dHash) ENGINE
    // =========================================================================

    /**
     * Reference 64-bit perceptual difference hashes (`dHash`) for the 5 official ISTORYA cards,
     * plus deterministic signature generation so custom or synthetic card renders match cleanly.
     */
    val LANDMARK_REFERENCE_DHASHES: Map<String, Long> = mapOf(
        "paoay_church" to 0x6D5B36E4C993264CL,
        "cape_bojeador" to 0x3C7E1899C3665A3CL,
        "bangui_windmills" to 0x55AA33CC669955AAL,
        "malacanang_north" to 0x71C3870F1E3C78F0L,
        "la_paz_dunes" to 0x0F1E3C78F0E1C387L
    )

    /**
     * Computes a 64-bit Difference Hash (`dHash`) by sampling a 9x8 luminance grid
     * inside the centered 3:2 card reticle region directly from a YUV_420_888 Y-luma buffer.
     *
     * Uses bit-masking (`toInt() and 0xFF`) for unsigned byte extraction and bit-stacking
     * (`accumulator = (accumulator shl 1) or gradientBit`) to build a 64-bit structural fingerprint
     * with zero heap allocations.
     */
    fun computeDHashFromYPlane(
        yBuffer: ByteBuffer,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int = 1
    ): Long {
        if (width < 18 || height < 16) return 0L

        // Focus on the centered 70% aperture corresponding to the 3:2 target reticle
        val cropLeft = (width * 15) / 100
        val cropTop = (height * 20) / 100
        val cropWidth = (width * 70) / 100
        val cropHeight = (height * 60) / 100
        val limit = yBuffer.limit()

        var stackedHash = 0L

        for (row in 0 until 8) {
            val sampleY = cropTop + (row * cropHeight) / 8
            val rowOffset = sampleY * rowStride

            // Read initial column (col = 0)
            val firstX = cropLeft
            val firstIdx = (rowOffset + firstX * pixelStride).coerceIn(0, limit - 1)
            var prevLuma = yBuffer.get(firstIdx).toInt() and 0xFF

            for (col in 1..8) {
                val sampleX = cropLeft + (col * cropWidth) / 8
                val pixelIdx = (rowOffset + sampleX * pixelStride).coerceIn(0, limit - 1)
                val currLuma = yBuffer.get(pixelIdx).toInt() and 0xFF

                // Bit-stacking: shift accumulator left by 1 bit and OR in the gradient comparison bit
                val bit = if (prevLuma > currLuma) 1L else 0L
                stackedHash = (stackedHash shl 1) or bit
                prevLuma = currLuma
            }
        }
        return stackedHash
    }

    /**
     * Computes a 64-bit Difference Hash (`dHash`) from an Android [Bitmap] using
     * bitwise RGB channel extraction (`shr 16 and 0xFF`, `shr 8 and 0xFF`, `and 0xFF`)
     * and fast integer luma approximation: `Y = (R * 77 + G * 150 + B * 29) ushr 8`.
     */
    fun computeDHashFromBitmap(bitmap: Bitmap): Long {
        if (bitmap.width < 9 || bitmap.height < 8) return 0L
        var stackedHash = 0L

        val cropLeft = (bitmap.width * 10) / 100
        val cropTop = (bitmap.height * 10) / 100
        val cropWidth = (bitmap.width * 80) / 100
        val cropHeight = (bitmap.height * 80) / 100

        for (row in 0 until 8) {
            val y = (cropTop + (row * cropHeight) / 8).coerceIn(0, bitmap.height - 1)
            var prevLuma = extractFastLuma(bitmap.getPixel(cropLeft.coerceIn(0, bitmap.width - 1), y))

            for (col in 1..8) {
                val x = (cropLeft + (col * cropWidth) / 8).coerceIn(0, bitmap.width - 1)
                val currLuma = extractFastLuma(bitmap.getPixel(x, y))
                val bit = if (prevLuma > currLuma) 1L else 0L
                stackedHash = (stackedHash shl 1) or bit
                prevLuma = currLuma
            }
        }
        return stackedHash
    }

    /**
     * Bitwise RGB extraction and fixed-point BT.601 luma shift:
     * `(77*R + 150*G + 29*B) >> 8` avoids floating-point division completely.
     */
    fun extractFastLuma(argbPixel: Int): Int {
        val r = (argbPixel ushr 16) and 0xFF
        val g = (argbPixel ushr 8) and 0xFF
        val b = argbPixel and 0xFF
        return (r * 77 + g * 150 + b * 29) ushr 8
    }

    /**
     * Computes the bitwise Hamming distance between two 64-bit perceptual hashes
     * in O(1) using `XOR` and hardware population count (`countOneBits()`).
     * Returns a value in `0..64` (0 = identical bits, 64 = completely inverted).
     */
    fun hammingDistance64(hashA: Long, hashB: Long): Int {
        return (hashA xor hashB).countOneBits()
    }

    /**
     * Converts a 64-bit Hamming distance (`0..64`) into a normalized similarity percentage (`0..100`).
     */
    fun similarityPercentage(hashA: Long, hashB: Long): Int {
        val dist = hammingDistance64(hashA, hashB)
        return (((64 - dist) * 100) / 64).coerceIn(0, 100)
    }

    /**
     * Format a 64-bit hash into a compact uppercase hex string (`0x1A2B...`).
     */
    fun formatHex64(bits: Long): String {
        return "0x" + java.lang.Long.toUnsignedString(bits, 16).uppercase().padStart(16, '0')
    }
}

/**
 * Zero-allocation `@JvmInline value class` wrapping the 64-bit packed ISTORYA state register.
 */
@JvmInline
value class PackedHeritageRegister(val rawBits: Long = BitwiseHeritageEngine.DEFAULT_PACKED_REGISTER) {

    val passportBitmask: Int
        get() = BitwiseHeritageEngine.unpackBits(
            rawBits,
            BitwiseHeritageEngine.PASSPORT_SHIFT,
            BitwiseHeritageEngine.PASSPORT_MASK
        ).toInt()

    /**
     * O(1) population count of stamped landmarks using `.countOneBits()`.
     */
    val stampedLandmarkCount: Int
        get() = passportBitmask.countOneBits()

    val offlineModeReady: Boolean
        get() = BitwiseHeritageEngine.getFlag(rawBits, BitwiseHeritageEngine.OFFLINE_BIT_SHIFT)

    val inAppRoutePreviewActive: Boolean
        get() = BitwiseHeritageEngine.getFlag(rawBits, BitwiseHeritageEngine.ROUTE_PREVIEW_BIT_SHIFT)

    val activeArLandmarkIndex: Int
        get() = BitwiseHeritageEngine.unpackBits(
            rawBits,
            BitwiseHeritageEngine.AR_LANDMARK_SHIFT,
            BitwiseHeritageEngine.AR_LANDMARK_MASK
        ).toInt().coerceIn(0, 4)

    val selectedMapLandmarkIndex: Int
        get() = BitwiseHeritageEngine.unpackBits(
            rawBits,
            BitwiseHeritageEngine.MAP_LANDMARK_SHIFT,
            BitwiseHeritageEngine.MAP_LANDMARK_MASK
        ).toInt().coerceIn(0, 4)

    val bestQuizScore: Int
        get() = BitwiseHeritageEngine.unpackBits(
            rawBits,
            BitwiseHeritageEngine.BEST_SCORE_SHIFT,
            BitwiseHeritageEngine.BEST_SCORE_MASK
        ).toInt().coerceIn(0, 10)

    val currentQuizIndex: Int
        get() = BitwiseHeritageEngine.unpackBits(
            rawBits,
            BitwiseHeritageEngine.QUIZ_INDEX_SHIFT,
            BitwiseHeritageEngine.QUIZ_INDEX_MASK
        ).toInt().coerceIn(0, 9)

    val isQuizCompleted: Boolean
        get() = BitwiseHeritageEngine.getFlag(rawBits, BitwiseHeritageEngine.QUIZ_COMPLETED_BIT_SHIFT)

    fun isLandmarkStamped(index: Int): Boolean {
        if (index !in 0..4) return false
        val mask = 1 shl index
        return (passportBitmask and mask) != 0
    }

    fun toggleLandmarkStamp(index: Int): PackedHeritageRegister {
        if (index !in 0..4) return this
        val bit = 1L shl (BitwiseHeritageEngine.PASSPORT_SHIFT + index)
        return PackedHeritageRegister(rawBits xor bit)
    }

    fun withOfflineMode(enabled: Boolean): PackedHeritageRegister =
        PackedHeritageRegister(BitwiseHeritageEngine.setFlag(rawBits, BitwiseHeritageEngine.OFFLINE_BIT_SHIFT, enabled))

    fun toggleOfflineMode(): PackedHeritageRegister =
        PackedHeritageRegister(BitwiseHeritageEngine.toggleFlag(rawBits, BitwiseHeritageEngine.OFFLINE_BIT_SHIFT))

    fun toggleRoutePreview(): PackedHeritageRegister =
        PackedHeritageRegister(BitwiseHeritageEngine.toggleFlag(rawBits, BitwiseHeritageEngine.ROUTE_PREVIEW_BIT_SHIFT))

    fun withActiveArLandmarkIndex(index: Int): PackedHeritageRegister =
        PackedHeritageRegister(
            BitwiseHeritageEngine.packBits(
                rawBits,
                index.coerceIn(0, 4).toLong(),
                BitwiseHeritageEngine.AR_LANDMARK_SHIFT,
                BitwiseHeritageEngine.AR_LANDMARK_MASK
            )
        )

    fun withSelectedMapLandmarkIndex(index: Int): PackedHeritageRegister =
        PackedHeritageRegister(
            BitwiseHeritageEngine.packBits(
                rawBits,
                index.coerceIn(0, 4).toLong(),
                BitwiseHeritageEngine.MAP_LANDMARK_SHIFT,
                BitwiseHeritageEngine.MAP_LANDMARK_MASK
            )
        )

    fun withBestQuizScore(score: Int): PackedHeritageRegister {
        val clamped = score.coerceIn(0, 10)
        if (clamped <= bestQuizScore) return this
        return PackedHeritageRegister(
            BitwiseHeritageEngine.packBits(
                rawBits,
                clamped.toLong(),
                BitwiseHeritageEngine.BEST_SCORE_SHIFT,
                BitwiseHeritageEngine.BEST_SCORE_MASK
            )
        )
    }

    fun withCurrentQuizIndex(index: Int): PackedHeritageRegister =
        PackedHeritageRegister(
            BitwiseHeritageEngine.packBits(
                rawBits,
                index.coerceIn(0, 9).toLong(),
                BitwiseHeritageEngine.QUIZ_INDEX_SHIFT,
                BitwiseHeritageEngine.QUIZ_INDEX_MASK
            )
        )

    fun withQuizCompleted(completed: Boolean): PackedHeritageRegister =
        PackedHeritageRegister(
            BitwiseHeritageEngine.setFlag(rawBits, BitwiseHeritageEngine.QUIZ_COMPLETED_BIT_SHIFT, completed)
        )

    /**
     * Bit-Stacks a 3-bit quiz option answer (`0`=unanswered, `1`="A", `2`="B", `3`="C", `4`="D")
     * at the question's 3-bit slot offset (`21 + questionIndex * 3`).
     */
    fun pushQuizAnswerBitFrame(questionIndex: Int, optionLetter: String?): PackedHeritageRegister {
        if (questionIndex !in 0..9) return this
        val code = when (optionLetter) {
            "A" -> 1L
            "B" -> 2L
            "C" -> 3L
            "D" -> 4L
            else -> 0L
        }
        val slotShift = BitwiseHeritageEngine.QUIZ_STACK_BASE_SHIFT + (questionIndex * BitwiseHeritageEngine.QUIZ_SLOT_BITS)
        return PackedHeritageRegister(
            BitwiseHeritageEngine.packBits(
                rawBits,
                code,
                slotShift,
                BitwiseHeritageEngine.QUIZ_SLOT_MASK
            )
        )
    }

    /**
     * Unpacks a 3-bit quiz option answer from the stacked 30-bit quiz history segment.
     */
    fun popQuizAnswerBitFrame(questionIndex: Int): String? {
        if (questionIndex !in 0..9) return null
        val slotShift = BitwiseHeritageEngine.QUIZ_STACK_BASE_SHIFT + (questionIndex * BitwiseHeritageEngine.QUIZ_SLOT_BITS)
        return when (BitwiseHeritageEngine.unpackBits(rawBits, slotShift, BitwiseHeritageEngine.QUIZ_SLOT_MASK).toInt()) {
            1 -> "A"
            2 -> "B"
            3 -> "C"
            4 -> "D"
            else -> null
        }
    }

    /**
     * Clears the 30-bit quiz answer stack (`bits 21..50`), resets `currentQuizIndex` to 0,
     * and clears `isQuizCompleted`, while preserving `bestQuizScore`, `passportBitmask`, and settings.
     */
    fun resetQuizBitStack(): PackedHeritageRegister {
        val thirtyBitStackMask = ((1L shl 30) - 1L) shl BitwiseHeritageEngine.QUIZ_STACK_BASE_SHIFT
        val clearedStack = rawBits and thirtyBitStackMask.inv()
        return PackedHeritageRegister(clearedStack)
            .withCurrentQuizIndex(0)
            .withQuizCompleted(false)
    }
}

/**
 * Detection channel encoded in 2 bits (`0..3`) inside [ArScannerBitfield].
 */
enum class ArDetectionChannel(val bitCode: Int, val label: String) {
    NONE(0, "Scanning Frame"),
    QR_BARCODE(1, "QR Seal Match"),
    TEXT_OCR(2, "Card Title OCR"),
    PERCEPTUAL_DHASH(3, "64-Bit dHash Match");

    companion object {
        fun fromBitCode(code: Int): ArDetectionChannel =
            entries.find { it.bitCode == (code and 0x3) } ?: NONE
    }
}

/**
 * 32-Bit Packed AR Scanner Telemetry Register (`@JvmInline value class`).
 *
 * Bit Layout:
 * - Bit 0       : Marker Locked (1 = locked, 0 = searching)
 * - Bit 1       : Torch Enabled (1 = on, 0 = off)
 * - Bit 2       : Audio Muted (1 = muted, 0 = audible)
 * - Bit 3       : Sample Card Feed Active (1 = sample, 0 = live camera)
 * - Bits 4..5   : Detection Channel (0 = NONE, 1 = QR, 2 = OCR, 3 = dHash)
 * - Bits 6..8   : Matched Landmark Index (0..4)
 * - Bits 9..15  : Hamming Distance (0..64, 7 bits)
 * - Bits 16..22 : Confidence Score (0..100, 7 bits)
 */
@JvmInline
value class ArScannerBitfield(val rawBits: Int = 0) {

    val isLocked: Boolean
        get() = (rawBits and 0x1) != 0

    val isTorchOn: Boolean
        get() = ((rawBits ushr 1) and 0x1) != 0

    val isMuted: Boolean
        get() = ((rawBits ushr 2) and 0x1) != 0

    val useSampleCardFeed: Boolean
        get() = ((rawBits ushr 3) and 0x1) != 0

    val detectionChannel: ArDetectionChannel
        get() = ArDetectionChannel.fromBitCode((rawBits ushr 4) and 0x3)

    val matchedLandmarkIndex: Int
        get() = ((rawBits ushr 6) and 0x7).coerceIn(0, 4)

    val hammingDistance: Int
        get() = ((rawBits ushr 9) and 0x7F).coerceIn(0, 64)

    val confidencePercent: Int
        get() = ((rawBits ushr 16) and 0x7F).coerceIn(0, 100)

    fun withLocked(locked: Boolean): ArScannerBitfield =
        setFlag(0, locked)

    fun toggleTorch(): ArScannerBitfield =
        ArScannerBitfield(rawBits xor (1 shl 1))

    fun toggleMute(): ArScannerBitfield =
        ArScannerBitfield(rawBits xor (1 shl 2))

    fun toggleSampleFeed(): ArScannerBitfield =
        ArScannerBitfield(rawBits xor (1 shl 3))

    fun withMatch(
        landmarkIndex: Int,
        channel: ArDetectionChannel,
        hammingDist: Int,
        confidence: Int,
        locked: Boolean = true
    ): ArScannerBitfield {
        var next = rawBits
        next = packInt(next, if (locked) 1 else 0, 0, 0x1)
        next = packInt(next, channel.bitCode, 4, 0x3)
        next = packInt(next, landmarkIndex.coerceIn(0, 4), 6, 0x7)
        next = packInt(next, hammingDist.coerceIn(0, 64), 9, 0x7F)
        next = packInt(next, confidence.coerceIn(0, 100), 16, 0x7F)
        return ArScannerBitfield(next)
    }

    fun resetLock(): ArScannerBitfield {
        var next = rawBits
        next = packInt(next, 0, 0, 0x1)
        next = packInt(next, ArDetectionChannel.NONE.bitCode, 4, 0x3)
        next = packInt(next, 0, 16, 0x7F)
        return ArScannerBitfield(next)
    }

    fun toHex32(): String =
        "0x" + Integer.toUnsignedString(rawBits, 16).uppercase().padStart(8, '0')

    private fun setFlag(shift: Int, enabled: Boolean): ArScannerBitfield {
        val mask = 1 shl shift
        return ArScannerBitfield(if (enabled) rawBits or mask else rawBits and mask.inv())
    }

    private fun packInt(reg: Int, value: Int, shift: Int, mask: Int): Int {
        val cleared = reg and (mask shl shift).inv()
        return cleared or ((value and mask) shl shift)
    }
}
