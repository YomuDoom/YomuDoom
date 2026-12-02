package eu.kanade.tachiyomi.ui.reader.bubble

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * On-device manga speech bubble & reading-order detector using luminance connected-components
 * and recursive XY-cut panel segmentation.
 */
class HeuristicBubbleDetector : BubbleDetector {

    override suspend fun detect(bitmap: Bitmap, isRtl: Boolean): List<BubbleRect> {
        val (panels, bubbles) = detectPanelsAndWhiteBubbles(bitmap, isRtl)
        return sortReadingOrder(bubbles, panels, isRtl)
    }

    internal fun detectPanelsAndWhiteBubbles(
        bitmap: Bitmap,
        isRtl: Boolean,
    ): Pair<List<BubbleRect>, List<BubbleRect>> {
        if (bitmap.width < 32 || bitmap.height < 32) {
            return listOf(BubbleRect(0f, 0f, 1f, 1f)) to emptyList()
        }

        val targetWidth = min(bitmap.width, MAX_ANALYSIS_WIDTH)
        val scale = targetWidth.toFloat() / bitmap.width
        val targetHeight = (bitmap.height * scale).roundToInt().coerceAtLeast(32)

        val scaled = if (bitmap.width == targetWidth && bitmap.height == targetHeight) {
            bitmap
        } else {
            Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
        }

        val w = scaled.width
        val h = scaled.height
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)

        val luma = IntArray(w * h)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            luma[i] = (r * 77 + g * 150 + b * 29) shr 8
        }

        val panels = detectPanels(luma, w, h, isRtl)
        val whiteBubbles = detectSpeechBubbles(luma, w, h, isDark = false)
        val darkBubbles = detectSpeechBubbles(luma, w, h, isDark = true)
        val mergedBubbles = deduplicateBubbles(whiteBubbles + darkBubbles)
        return panels to mergedBubbles
    }

    internal fun detectFromLuma(
        luma: IntArray,
        w: Int,
        h: Int,
        isRtl: Boolean,
    ): List<BubbleRect> {
        val panels = detectPanels(luma, w, h, isRtl)
        val rawBubbles = detectSpeechBubbles(luma, w, h)
        val mergedBubbles = deduplicateBubbles(rawBubbles)
        val ordered = sortReadingOrder(mergedBubbles, panels, isRtl)
        if (ordered.isNotEmpty()) return ordered

        // Fallback to detected panels if no speech bubbles passed the filter
        return if (panels.size > 1) {
            panels
        } else {
            emptyList()
        }
    }

    private fun detectPanels(
        luma: IntArray,
        w: Int,
        h: Int,
        isRtl: Boolean,
    ): List<BubbleRect> {
        val result = mutableListOf<BubbleRect>()
        splitRegionXY(
            luma = luma,
            stride = w,
            left = 0,
            top = 0,
            right = w,
            bottom = h,
            isRtl = isRtl,
            depth = 0,
            outPanels = result,
            totalW = w,
            totalH = h,
        )
        return if (result.isEmpty()) {
            listOf(BubbleRect(0f, 0f, 1f, 1f))
        } else {
            result
        }
    }

    private fun splitRegionXY(
        luma: IntArray,
        stride: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        isRtl: Boolean,
        depth: Int,
        outPanels: MutableList<BubbleRect>,
        totalW: Int,
        totalH: Int,
    ) {
        val rw = right - left
        val rh = bottom - top
        if (depth >= 4 || rw < totalW * 0.18f || rh < totalH * 0.14f) {
            outPanels.add(
                BubbleRect(
                    left = left.toFloat() / totalW,
                    top = top.toFloat() / totalH,
                    right = right.toFloat() / totalW,
                    bottom = bottom.toFloat() / totalH,
                ),
            )
            return
        }

        val minGutterRows = (totalH * 0.012f).toInt().coerceAtLeast(3)
        val minGutterCols = (totalW * 0.012f).toInt().coerceAtLeast(3)

        val hSplit = findStrongGutterSplit(
            isHorizontal = true,
            luma = luma,
            stride = stride,
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            minThickness = minGutterRows,
        )
        if (hSplit != null) {
            val (gStart, gEnd) = hSplit
            if (gStart - top >= totalH * 0.10f && bottom - gEnd >= totalH * 0.10f) {
                splitRegionXY(luma, stride, left, top, right, gStart, isRtl, depth + 1, outPanels, totalW, totalH)
                splitRegionXY(luma, stride, left, gEnd, right, bottom, isRtl, depth + 1, outPanels, totalW, totalH)
                return
            }
        }

        val vSplit = findStrongGutterSplit(
            isHorizontal = false,
            luma = luma,
            stride = stride,
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            minThickness = minGutterCols,
        )
        if (vSplit != null) {
            val (gStart, gEnd) = vSplit
            if (gStart - left >= totalW * 0.10f && right - gEnd >= totalW * 0.10f) {
                if (isRtl) {
                    splitRegionXY(luma, stride, gEnd, top, right, bottom, true, depth + 1, outPanels, totalW, totalH)
                    splitRegionXY(luma, stride, left, top, gStart, bottom, true, depth + 1, outPanels, totalW, totalH)
                } else {
                    splitRegionXY(luma, stride, left, top, gStart, bottom, false, depth + 1, outPanels, totalW, totalH)
                    splitRegionXY(luma, stride, gEnd, top, right, bottom, false, depth + 1, outPanels, totalW, totalH)
                }
                return
            }
        }

        outPanels.add(
            BubbleRect(
                left = left.toFloat() / totalW,
                top = top.toFloat() / totalH,
                right = right.toFloat() / totalW,
                bottom = bottom.toFloat() / totalH,
            ),
        )
    }

    private fun findStrongGutterSplit(
        isHorizontal: Boolean,
        luma: IntArray,
        stride: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
        minThickness: Int,
    ): Pair<Int, Int>? {
        val start = if (isHorizontal) top else left
        val end = if (isHorizontal) bottom else right
        val span = end - start
        val margin = (span * 0.12f).toInt()
        val scanStart = start + margin
        val scanEnd = end - margin
        if (scanEnd <= scanStart) return null

        var bestRunStart = -1
        var bestRunEnd = -1
        var bestRunLen = 0
        var runStart = -1

        for (pos in scanStart until scanEnd) {
            val isGutter = if (isHorizontal) {
                isUniformGutterRow(luma, stride, pos, left, right)
            } else {
                isUniformGutterCol(luma, stride, pos, top, bottom)
            }

            if (isGutter) {
                if (runStart == -1) runStart = pos
            } else if (runStart != -1) {
                val len = pos - runStart
                if (len >= minThickness && len > bestRunLen) {
                    bestRunLen = len
                    bestRunStart = runStart
                    bestRunEnd = pos
                }
                runStart = -1
            }
        }

        if (runStart != -1) {
            val len = scanEnd - runStart
            if (len >= minThickness && len > bestRunLen) {
                bestRunStart = runStart
                bestRunEnd = scanEnd
            }
        }

        return if (bestRunStart != -1) bestRunStart to bestRunEnd else null
    }

    private fun isUniformGutterRow(luma: IntArray, stride: Int, y: Int, left: Int, right: Int): Boolean {
        val rowOffset = y * stride
        val len = right - left
        var whiteCount = 0
        var blackCount = 0
        for (x in left until right) {
            val v = luma[rowOffset + x]
            if (v >= GUTTER_WHITE_LUMA) whiteCount++
            if (v <= GUTTER_BLACK_LUMA) blackCount++
        }
        val threshold = (len * 0.88f).toInt()
        return whiteCount >= threshold || blackCount >= threshold
    }

    private fun isUniformGutterCol(luma: IntArray, stride: Int, x: Int, top: Int, bottom: Int): Boolean {
        val len = bottom - top
        var whiteCount = 0
        var blackCount = 0
        for (y in top until bottom) {
            val v = luma[y * stride + x]
            if (v >= GUTTER_WHITE_LUMA) whiteCount++
            if (v <= GUTTER_BLACK_LUMA) blackCount++
        }
        val threshold = (len * 0.88f).toInt()
        return whiteCount >= threshold || blackCount >= threshold
    }

    private fun detectSpeechBubbles(luma: IntArray, w: Int, h: Int, isDark: Boolean = false): List<BubbleRect> {
        val totalPixels = w * h
        val visited = BooleanArray(totalPixels)
        val queue = IntArray(totalPixels)
        val bubbles = mutableListOf<BubbleRect>()

        val minBubbleW = (w * 0.055f).toInt().coerceAtLeast(14)
        val minBubbleH = (h * 0.035f).toInt().coerceAtLeast(14)
        val maxBubbleW = (w * 0.65f).toInt()
        val maxBubbleH = (h * 0.50f).toInt()
        val maxComponentPixels = (totalPixels * 0.25f).toInt()
        val minComponentPixels = (minBubbleW * minBubbleH * 0.35f).toInt()

        for (y in 2 until h - 2) {
            val rowOffset = y * w
            for (x in 2 until w - 2) {
                val startIdx = rowOffset + x
                val matchesBg = if (isDark) luma[startIdx] <= BUBBLE_DARK_LUMA else luma[startIdx] >= BUBBLE_WHITE_LUMA
                if (visited[startIdx] || !matchesBg) continue

                var head = 0
                var tail = 0
                queue[tail++] = startIdx
                visited[startIdx] = true

                var minX = x
                var maxX = x
                var minY = y
                var maxY = y
                var count = 0
                var touchesBorder = false

                while (head < tail) {
                    val idx = queue[head++]
                    count++
                    val cx = idx % w
                    val cy = idx / w

                    if (cx < minX) minX = cx
                    if (cx > maxX) maxX = cx
                    if (cy < minY) minY = cy
                    if (cy > maxY) maxY = cy
                    if (cx <= 1 || cx >= w - 2 || cy <= 1 || cy >= h - 2) {
                        touchesBorder = true
                    }

                    // 4-neighbor expansion
                    val nLeft = idx - 1
                    if (cx > 0 && !visited[nLeft] &&
                        (if (isDark) luma[nLeft] <= BUBBLE_DARK_LUMA else luma[nLeft] >= BUBBLE_WHITE_LUMA)
                    ) {
                        visited[nLeft] = true
                        queue[tail++] = nLeft
                    }
                    val nRight = idx + 1
                    if (cx < w - 1 && !visited[nRight] &&
                        (if (isDark) luma[nRight] <= BUBBLE_DARK_LUMA else luma[nRight] >= BUBBLE_WHITE_LUMA)
                    ) {
                        visited[nRight] = true
                        queue[tail++] = nRight
                    }
                    val nUp = idx - w
                    if (cy > 0 && !visited[nUp] &&
                        (if (isDark) luma[nUp] <= BUBBLE_DARK_LUMA else luma[nUp] >= BUBBLE_WHITE_LUMA)
                    ) {
                        visited[nUp] = true
                        queue[tail++] = nUp
                    }
                    val nDown = idx + w
                    if (cy < h - 1 && !visited[nDown] &&
                        (if (isDark) luma[nDown] <= BUBBLE_DARK_LUMA else luma[nDown] >= BUBBLE_WHITE_LUMA)
                    ) {
                        visited[nDown] = true
                        queue[tail++] = nDown
                    }
                }

                if (touchesBorder || count < minComponentPixels || count > maxComponentPixels) continue

                val bw = maxX - minX + 1
                val bh = maxY - minY + 1
                if (bw < minBubbleW || bh < minBubbleH || bw > maxBubbleW || bh > maxBubbleH) continue

                val aspect = bw.toFloat() / bh.toFloat()
                if (aspect < 0.22f || aspect > 4.2f) continue

                val boxArea = bw * bh
                val fillRatio = count.toFloat() / boxArea.toFloat()
                if (fillRatio < 0.30f) continue

                // Verify the interior contains contrasting ink (text) and isn't an empty margin
                var inkPixels = 0
                val innerPadX = (bw * 0.12f).toInt()
                val innerPadY = (bh * 0.12f).toInt()
                val iLeft = (minX + innerPadX).coerceAtMost(maxX)
                val iRight = (maxX - innerPadX).coerceAtLeast(iLeft + 1)
                val iTop = (minY + innerPadY).coerceAtMost(maxY)
                val iBottom = (maxY - innerPadY).coerceAtLeast(iTop + 1)

                for (iy in iTop..iBottom) {
                    val iRow = iy * w
                    for (ix in iLeft..iRight) {
                        val pxLuma = luma[iRow + ix]
                        if (if (isDark) pxLuma >= TEXT_LIGHT_LUMA else pxLuma <= TEXT_DARK_LUMA) {
                            inkPixels++
                        }
                    }
                }
                val innerArea = ((iRight - iLeft + 1) * (iBottom - iTop + 1)).coerceAtLeast(1)
                val inkRatio = inkPixels.toFloat() / innerArea.toFloat()
                if (inkRatio < 0.004f || inkRatio > 0.60f) continue

                bubbles.add(
                    BubbleRect(
                        left = minX.toFloat() / w,
                        top = minY.toFloat() / h,
                        right = (maxX + 1).toFloat() / w,
                        bottom = (maxY + 1).toFloat() / h,
                    ).padded(padX = 0.015f, padY = 0.012f),
                )
            }
        }

        return bubbles
    }

    internal fun deduplicateBubbles(bubbles: List<BubbleRect>): List<BubbleRect> {
        if (bubbles.size <= 1) return bubbles
        val sortedByArea = bubbles.sortedByDescending { it.area }
        val kept = mutableListOf<BubbleRect>()
        for (candidate in sortedByArea) {
            val overlapsExisting = kept.any { existing ->
                existing.iou(candidate) > 0.45f ||
                    (
                        existing.containsPoint(candidate.centerX, candidate.centerY) &&
                            candidate.area < existing.area * 0.65f
                        )
            }
            if (!overlapsExisting) {
                kept.add(candidate)
            }
        }
        return kept
    }

    internal fun sortReadingOrder(
        bubbles: List<BubbleRect>,
        panels: List<BubbleRect>,
        isRtl: Boolean,
    ): List<BubbleRect> {
        if (bubbles.size <= 1) return bubbles

        val grouped = Array(panels.size) { mutableListOf<BubbleRect>() }
        for (bubble in bubbles) {
            val exactIndex = panels.indexOfFirst { it.containsPoint(bubble.centerX, bubble.centerY) }
            val panelIndex = if (exactIndex != -1) {
                exactIndex
            } else {
                panels.indices.minByOrNull { idx ->
                    val p = panels[idx]
                    abs(p.centerX - bubble.centerX) + abs(p.centerY - bubble.centerY)
                } ?: 0
            }
            grouped[panelIndex].add(bubble)
        }

        val ordered = mutableListOf<BubbleRect>()
        for (panelBubbles in grouped) {
            if (panelBubbles.isEmpty()) continue
            panelBubbles.sortWith { a, b ->
                val yOverlap = min(a.bottom, b.bottom) - maxOf(a.top, b.top)
                val minHeight = min(a.height, b.height).coerceAtLeast(0.001f)
                if (yOverlap / minHeight >= 0.25f) {
                    if (isRtl) {
                        b.centerX.compareTo(a.centerX)
                    } else {
                        a.centerX.compareTo(b.centerX)
                    }
                } else {
                    a.centerY.compareTo(b.centerY)
                }
            }
            ordered.addAll(panelBubbles)
        }
        return ordered
    }

    private companion object {
        const val MAX_ANALYSIS_WIDTH = 420
        const val GUTTER_WHITE_LUMA = 230
        const val GUTTER_BLACK_LUMA = 22
        const val BUBBLE_WHITE_LUMA = 195
        const val BUBBLE_DARK_LUMA = 45
        const val TEXT_DARK_LUMA = 155
        const val TEXT_LIGHT_LUMA = 190
    }
}
