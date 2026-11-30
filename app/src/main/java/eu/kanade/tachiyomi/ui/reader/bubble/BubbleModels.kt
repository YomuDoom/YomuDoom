package eu.kanade.tachiyomi.ui.reader.bubble

import android.graphics.Rect
import androidx.compose.runtime.Immutable

/**
 * Normalized bounding box (`0f..1f`) of a detected speech bubble or panel on a manga page.
 */
@Immutable
data class BubbleRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
    val centerX: Float get() = (left + right) * 0.5f
    val centerY: Float get() = (top + bottom) * 0.5f
    val area: Float get() = width * height

    fun toPixelRect(bitmapWidth: Int, bitmapHeight: Int): Rect {
        val l = (left * bitmapWidth).toInt().coerceIn(0, (bitmapWidth - 1).coerceAtLeast(0))
        val t = (top * bitmapHeight).toInt().coerceIn(0, (bitmapHeight - 1).coerceAtLeast(0))
        val r = (right * bitmapWidth).toInt().coerceIn(l + 1, bitmapWidth)
        val b = (bottom * bitmapHeight).toInt().coerceIn(t + 1, bitmapHeight)
        return Rect(l, t, r, b)
    }

    fun padded(padX: Float, padY: Float): BubbleRect {
        return BubbleRect(
            left = (left - padX).coerceIn(0f, 1f),
            top = (top - padY).coerceIn(0f, 1f),
            right = (right + padX).coerceIn(0f, 1f),
            bottom = (bottom + padY).coerceIn(0f, 1f),
        )
    }

    fun containsPoint(x: Float, y: Float): Boolean {
        return x in left..right && y in top..bottom
    }

    fun iou(other: BubbleRect): Float {
        val interLeft = maxOf(left, other.left)
        val interTop = maxOf(top, other.top)
        val interRight = minOf(right, other.right)
        val interBottom = minOf(bottom, other.bottom)
        if (interRight <= interLeft || interBottom <= interTop) return 0f
        val interArea = (interRight - interLeft) * (interBottom - interTop)
        val unionArea = area + other.area - interArea
        return if (unionArea > 0f) interArea / unionArea else 0f
    }
}

interface BubbleDetector {
    suspend fun detect(bitmap: android.graphics.Bitmap, isRtl: Boolean): List<BubbleRect>
}
