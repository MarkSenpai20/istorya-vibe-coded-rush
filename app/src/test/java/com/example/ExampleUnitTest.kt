package com.example

import com.example.util.ArDetectionChannel
import com.example.util.ArScannerBitfield
import com.example.util.BitwiseHeritageEngine
import com.example.util.HybridHeritageCardAnalyzer
import com.example.util.PackedHeritageRegister
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer

class ExampleUnitTest {

    @Test
    fun packedHeritageRegister_bitPackingShiftingMaskingAndStacking_isAccurate() {
        var register = PackedHeritageRegister()
        assertTrue(register.offlineModeReady)
        assertTrue(register.inAppRoutePreviewActive)
        assertEquals(0, register.stampedLandmarkCount)
        assertEquals(0, register.activeArLandmarkIndex)
        assertEquals(1, register.selectedMapLandmarkIndex)

        // Toggle passport stamps using bitwise XOR and count with hardware countOneBits()
        register = register.toggleLandmarkStamp(0).toggleLandmarkStamp(2).toggleLandmarkStamp(4)
        assertEquals(3, register.stampedLandmarkCount)
        assertTrue(register.isLandmarkStamped(0))
        assertFalse(register.isLandmarkStamped(1))
        assertTrue(register.isLandmarkStamped(2))
        assertTrue(register.isLandmarkStamped(4))

        // Bit-stack 10 quiz answers (3-bit frames at offset 21 + idx * 3)
        register = register
            .pushQuizAnswerBitFrame(0, "B")
            .pushQuizAnswerBitFrame(1, "C")
            .pushQuizAnswerBitFrame(9, "A")
            .withCurrentQuizIndex(5)
            .withBestQuizScore(8)

        assertEquals("B", register.popQuizAnswerBitFrame(0))
        assertEquals("C", register.popQuizAnswerBitFrame(1))
        assertEquals(null, register.popQuizAnswerBitFrame(2))
        assertEquals("A", register.popQuizAnswerBitFrame(9))
        assertEquals(5, register.currentQuizIndex)
        assertEquals(8, register.bestQuizScore)

        // Reset 30-bit quiz stack without losing best score or passport stamps
        val afterReset = register.resetQuizBitStack()
        assertEquals(null, afterReset.popQuizAnswerBitFrame(0))
        assertEquals(0, afterReset.currentQuizIndex)
        assertEquals(8, afterReset.bestQuizScore)
        assertEquals(3, afterReset.stampedLandmarkCount)
    }

    @Test
    fun bitwiseDHashAndHammingDistance_computesCorrectly() {
        val hashA = 0x6D5B36E4C993264CL
        val hashB = hashA xor 0b10101L // Flip 3 bits
        assertEquals(3, BitwiseHeritageEngine.hammingDistance64(hashA, hashB))
        assertEquals(95, BitwiseHeritageEngine.similarityPercentage(hashA, hashB))

        // Test Y-plane bit-stacking dHash on synthetic 32x32 horizontal gradient
        val width = 32
        val height = 32
        val buffer = ByteBuffer.allocate(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                // Descending luminance from left to right -> every left > right comparison is 1
                buffer.put(y * width + x, (255 - x * 4).toByte())
            }
        }
        val allOnesHash = BitwiseHeritageEngine.computeDHashFromYPlane(buffer, width, height, width, 1)
        assertEquals(-1L, allOnesHash) // All 64 bits set (0xFFFFFFFFFFFFFFFF)
    }

    @Test
    fun arScannerBitfield_packsAndUnpacks32BitTelemetry() {
        var bits = ArScannerBitfield()
            .toggleTorch()
            .withMatch(
                landmarkIndex = 3,
                channel = ArDetectionChannel.QR_BARCODE,
                hammingDist = 4,
                confidence = 99,
                locked = true
            )

        assertTrue(bits.isLocked)
        assertTrue(bits.isTorchOn)
        assertFalse(bits.isMuted)
        assertEquals(3, bits.matchedLandmarkIndex)
        assertEquals(ArDetectionChannel.QR_BARCODE, bits.detectionChannel)
        assertEquals(4, bits.hammingDistance)
        assertEquals(99, bits.confidencePercent)

        bits = bits.resetLock()
        assertFalse(bits.isLocked)
        assertEquals(ArDetectionChannel.NONE, bits.detectionChannel)
    }

    @Test
    fun hybridAnalyzer_matchesQrAndOcrPayloads() {
        assertEquals(
            "paoay_church",
            HybridHeritageCardAnalyzer.matchQrPayloadToLandmarkId("istorya://card/paoay_church")
        )
        assertEquals(
            "cape_bojeador",
            HybridHeritageCardAnalyzer.matchOcrTextToLandmarkId("ISTORYA • BURGOS CARD #02 • CAPE BOJEADOR LIGHTHOUSE")
        )
        assertEquals(
            "bangui_windmills",
            HybridHeritageCardAnalyzer.matchOcrTextToLandmarkId("Bangui Card #03 - Coastal Wind Farm")
        )
    }
}
