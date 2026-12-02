package eu.kanade.tachiyomi.ui.reader.bubble

import android.content.Context
import android.graphics.Bitmap
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.sdkinternal.MlKitContext
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Hybrid speech bubble detector combining on-device ML Kit OCR text validation
 * with luminance bubble contours and XY-cut manga reading-order sorting.
 */
class OcrBubbleDetector(
    private val context: Context,
    private val heuristic: HeuristicBubbleDetector = HeuristicBubbleDetector(),
) : BubbleDetector {

    private val recognizer by lazy {
        runCatching { MlKitContext.initializeIfNeeded(context.applicationContext) }
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    override suspend fun detect(bitmap: Bitmap, isRtl: Boolean): List<BubbleRect> {
        if (bitmap.width < 32 || bitmap.height < 32) return emptyList()

        val ocrResult = try {
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image).awaitResult()
        } catch (_: Throwable) {
            return emptyList()
        }

        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()

        val validTextBoxes = ocrResult.textBlocks.mapNotNull { block ->
            val raw = block.text.trim()
            if (!isValidSpeechText(raw)) return@mapNotNull null
            val box = block.boundingBox ?: return@mapNotNull null
            if (box.width() < 8 || box.height() < 8) return@mapNotNull null

            BubbleRect(
                left = (box.left / w).coerceIn(0f, 1f),
                top = (box.top / h).coerceIn(0f, 1f),
                right = (box.right / w).coerceIn(0f, 1f),
                bottom = (box.bottom / h).coerceIn(0f, 1f),
            )
        }

        if (validTextBoxes.isEmpty()) return emptyList()

        val (panels, whiteBubbles) = heuristic.detectPanelsAndWhiteBubbles(bitmap, isRtl)
        val matchedTextIndices = mutableSetOf<Int>()
        val resultBubbles = mutableListOf<BubbleRect>()

        // 1. Validate white bubbles against OCR text blocks and split compound bubbles
        for (bubble in whiteBubbles) {
            val toleranceBox = bubble.padded(0.01f, 0.01f)
            val insideIndices = validTextBoxes.indices.filter { idx ->
                val tb = validTextBoxes[idx]
                toleranceBox.containsPoint(tb.centerX, tb.centerY)
            }

            if (insideIndices.isEmpty()) {
                // No text inside -> false positive (e.g. clothing/legs/highlights), discard!
                continue
            }

            matchedTextIndices.addAll(insideIndices)

            if (insideIndices.size == 1) {
                val tb = validTextBoxes[insideIndices[0]]
                // If the region is disproportionately larger than the text, tighten around text
                if (bubble.area > tb.area * 5.5f) {
                    resultBubbles.add(tb.padded(0.035f, 0.026f))
                } else {
                    resultBubbles.add(bubble)
                }
            } else {
                // Only split compound bubbles if the text blocks are horizontally separated
                // (avoid slicing a single tall speech bubble into 2 parts)
                val insideBoxes = insideIndices.map { validTextBoxes[it] }
                val hasHorizontalSplit = insideBoxes.zipWithNext().any { (a, b) ->
                    val xOverlap = minOf(a.right, b.right) - maxOf(a.left, b.left)
                    val minW = minOf(a.width, b.width).coerceAtLeast(0.001f)
                    xOverlap / minW < 0.40f
                }

                if (!hasHorizontalSplit) {
                    resultBubbles.add(bubble)
                } else {
                    for (tbRaw in insideBoxes) {
                        val tb = tbRaw.padded(0.025f, 0.020f)
                        resultBubbles.add(
                            BubbleRect(
                                left = maxOf(bubble.left, tb.left),
                                top = maxOf(bubble.top, tb.top),
                                right = minOf(bubble.right, tb.right),
                                bottom = minOf(bubble.bottom, tb.bottom),
                            ),
                        )
                    }
                }
            }
        }

        // 2. Include any valid OCR text blocks that weren't inside a detected bubble
        for (idx in validTextBoxes.indices) {
            if (idx !in matchedTextIndices) {
                resultBubbles.add(validTextBoxes[idx].padded(0.035f, 0.026f))
            }
        }

        val deduplicated = heuristic.deduplicateBubbles(resultBubbles)
        return heuristic.sortReadingOrder(deduplicated, panels, isRtl)
    }

    private fun isValidSpeechText(text: String): Boolean {
        if (text.isEmpty()) return false
        if (text.contains("...")) return true
        return text.any { it.isLetterOrDigit() || it == '?' || it == '!' }
    }

    private suspend fun Task<Text>.awaitResult(): Text = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }.addOnFailureListener { e ->
            if (cont.isActive) cont.resumeWithException(e)
        }.addOnCanceledListener {
            cont.cancel()
        }
    }
}
