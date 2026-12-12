package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.model.HeritageLandmark
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream

/**
 * Generates official scannable QR codes (`istorya://card/<landmark_id>`) and high-resolution
 * 3:2 Printable Heritage Attraction Card PNG sheets complete with the bundled golden-hour
 * landmark photograph and scannable QR seal.
 */
object HeritageCardExporter {

    fun qrPayloadForLandmark(landmarkId: String): String =
        "istorya://card/$landmarkId"

    /**
     * Generates a crisp QR Code [Bitmap] using ZXing and packs dark/light modules into an
     * ARGB pixel array using bitwise hex constants.
     */
    fun generateQrCodeBitmap(
        payload: String,
        sizePx: Int = 256,
        darkArgb: Int = 0xFF1E1B18.toInt(),
        lightArgb: Int = 0xFFFBF9F5.toInt()
    ): Bitmap {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val bitMatrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val pixels = IntArray(width * height)

        for (y in 0 until height) {
            val rowOffset = y * width
            for (x in 0 until width) {
                pixels[rowOffset + x] = if (bitMatrix.get(x, y)) darkArgb else lightArgb
            }
        }

        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }

    /**
     * Renders a print-ready 1200x800 (3:2 landscape) ISTORYA Heritage Attraction Card
     * featuring the bundled golden-hour landmark photograph, official card number, title,
     * coordinates, 64-bit dHash signature, and scannable QR code seal.
     */
    fun sharePrintableHeritageCard(context: Context, landmark: HeritageLandmark) {
        val width = 1200
        val height = 800
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw bundled golden-hour landmark photo as full-bleed background
        val photoBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, landmark.heroDrawableResId)
        }.getOrNull()

        if (photoBitmap != null) {
            val srcRect = Rect(0, 0, photoBitmap.width, photoBitmap.height)
            val dstRect = Rect(0, 0, width, height)
            canvas.drawBitmap(photoBitmap, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
        } else {
            canvas.drawColor(Color.parseColor("#12100E"))
        }

        // Top and Bottom Scrim Gradients for high OCR & visual contrast
        val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                height.toFloat(),
                intArrayOf(
                    Color.argb(190, 18, 16, 14),
                    Color.argb(40, 18, 16, 14),
                    Color.argb(235, 18, 16, 14)
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)

        // Outer Terracotta Frame & Inner Antique Gold Border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = Color.parseColor("#B84A39")
        }
        canvas.drawRoundRect(RectF(24f, 24f, width - 24f, height - 24f), 28f, 28f, borderPaint)

        val goldInnerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.parseColor("#E2A03F")
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 20f, 20f, goldInnerBorder)

        // Top-Left Brand Pill (#B84A39 Terracotta)
        val brandPillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#B84A39")
        }
        canvas.drawRoundRect(RectF(68f, 68f, 620f, 134f), 33f, 33f, brandPillPaint)

        val brandTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("ISTORYA • ILOCOS NORTE HERITAGE", 96f, 111f, brandTextPaint)

        // Top-Right Card Code Pill (#E2A03F Antique Gold)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#E2A03F")
        }
        canvas.drawRoundRect(RectF(830f, 68f, 1132f, 134f), 33f, 33f, pillPaint)

        val codeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1B18")
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(landmark.cardCode.uppercase(), 862f, 112f, codeTextPaint)

        // Bottom Landmark Title, Coordinates & 64-Bit dHash Signature
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBF9F5")
            textSize = 50f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(landmark.shortTitle, 72f, 605f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EDE7DC")
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("${landmark.municipality}  •  ${landmark.coordinatesLabel}", 72f, 652f, subtitlePaint)

        val dHashHex = BitwiseHeritageEngine.formatHex64(
            BitwiseHeritageEngine.LANDMARK_REFERENCE_DHASHES[landmark.id] ?: 0L
        )
        val hashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2A03F")
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("dHash64: $dHashHex  •  ${qrPayloadForLandmark(landmark.id)}", 72f, 700f, hashPaint)

        // Draw QR Code Seal on Bottom-Right inside Parchment Frame
        val qrFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#FBF9F5")
        }
        canvas.drawRoundRect(RectF(884f, 474f, 1132f, 722f), 18f, 18f, qrFramePaint)
        val qrBitmap = generateQrCodeBitmap(qrPayloadForLandmark(landmark.id), sizePx = 228)
        canvas.drawBitmap(qrBitmap, 894f, 484f, null)

        val cacheDir = File(context.cacheDir, "cards").apply { mkdirs() }
        val outFile = File(cacheDir, "istorya_${landmark.id}_card.png")
        FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(
                Intent.EXTRA_TEXT,
                "ISTORYA Official Heritage Card — ${landmark.title} (${landmark.cardCode})"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Printable Heritage Card"))
    }
}
