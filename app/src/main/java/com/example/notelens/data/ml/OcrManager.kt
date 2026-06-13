package com.example.notelens.data.ml

import android.graphics.Bitmap
import com.example.notelens.data.model.OcrResult
import com.example.notelens.data.model.TextBlock
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class OcrManager {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun extractText(bitmap: Bitmap): OcrResult =
        suspendCancellableCoroutine { continuation ->
            val inputImage = InputImage.fromBitmap(bitmap, 0)

            recognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    val blocks = visionText.textBlocks.map { block ->
                        TextBlock(
                            text = block.text,
                            lines = block.lines.map { it.text }
                        )
                    }

                    val confidence = if (visionText.textBlocks.isNotEmpty()) {
                        visionText.textBlocks
                            .flatMap { it.lines }
                            .flatMap { it.elements }
                            .mapNotNull { it.confidence }
                            .average()
                            .toFloat()
                            .takeIf { !it.isNaN() } ?: 0f
                    } else 0f

                    val result = OcrResult(
                        fullText = visionText.text,
                        blocks = blocks,
                        confidence = confidence
                    )
                    continuation.resume(result)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }

            continuation.invokeOnCancellation {
                // Cleanup if needed
            }
        }

    fun close() {
        recognizer.close()
    }
}