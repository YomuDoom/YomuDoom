package eu.kanade.tachiyomi.ui.reader.bubble

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThan
import org.junit.jupiter.api.Test

class HeuristicBubbleDetectorTest {

    @Test
    fun `detects and orders bubbles in RTL and LTR across panels`() {
        val w = 400
        val h = 600
        // Start with white page background (gutters)
        val luma = IntArray(w * h) { 255 }

        // Draw 4 gray-shaded panels with 20px gutters
        fillRect(luma, w, 20, 20, 190, 290, 110) // Top-Left panel
        fillRect(luma, w, 210, 20, 380, 290, 110) // Top-Right panel
        fillRect(luma, w, 20, 310, 190, 580, 110) // Bottom-Left panel
        fillRect(luma, w, 210, 310, 380, 580, 110) // Bottom-Right panel

        // Draw 1 white speech bubble with dark "text" inside each panel
        drawBubbleWithText(luma, w, 50, 50, 140, 130) // TL bubble
        drawBubbleWithText(luma, w, 240, 60, 340, 140) // TR bubble
        drawBubbleWithText(luma, w, 50, 340, 140, 420) // BL bubble
        drawBubbleWithText(luma, w, 240, 350, 340, 430) // BR bubble

        val detector = HeuristicBubbleDetector()

        // RTL (Manga): TR -> TL -> BR -> BL
        val rtlBubbles = detector.detectFromLuma(luma, w, h, isRtl = true)
        rtlBubbles shouldHaveSize 4
        rtlBubbles[0].centerX shouldBeGreaterThan 0.5f
        rtlBubbles[0].centerY shouldBeLessThan 0.5f
        rtlBubbles[1].centerX shouldBeLessThan 0.5f
        rtlBubbles[1].centerY shouldBeLessThan 0.5f
        rtlBubbles[2].centerX shouldBeGreaterThan 0.5f
        rtlBubbles[2].centerY shouldBeGreaterThan 0.5f
        rtlBubbles[3].centerX shouldBeLessThan 0.5f
        rtlBubbles[3].centerY shouldBeGreaterThan 0.5f

        // LTR (Western comic): TL -> TR -> BL -> BR
        val ltrBubbles = detector.detectFromLuma(luma, w, h, isRtl = false)
        ltrBubbles shouldHaveSize 4
        ltrBubbles[0].centerX shouldBeLessThan 0.5f
        ltrBubbles[0].centerY shouldBeLessThan 0.5f
        ltrBubbles[1].centerX shouldBeGreaterThan 0.5f
        ltrBubbles[1].centerY shouldBeLessThan 0.5f
        ltrBubbles[2].centerX shouldBeLessThan 0.5f
        ltrBubbles[2].centerY shouldBeGreaterThan 0.5f
        ltrBubbles[3].centerX shouldBeGreaterThan 0.5f
        ltrBubbles[3].centerY shouldBeGreaterThan 0.5f
    }

    private fun fillRect(luma: IntArray, stride: Int, l: Int, t: Int, r: Int, b: Int, value: Int) {
        for (y in t until b) {
            val row = y * stride
            for (x in l until r) {
                luma[row + x] = value
            }
        }
    }

    private fun drawBubbleWithText(luma: IntArray, stride: Int, l: Int, t: Int, r: Int, b: Int) {
        // Dark bubble outline + white interior
        fillRect(luma, stride, l, t, r, b, 20)
        fillRect(luma, stride, l + 3, t + 3, r - 3, b - 3, 250)
        // Simulated text strokes inside bubble
        fillRect(luma, stride, l + 15, t + 18, r - 15, t + 26, 20)
        fillRect(luma, stride, l + 15, t + 34, r - 20, t + 42, 20)
        fillRect(luma, stride, l + 15, t + 50, r - 25, t + 58, 20)
    }
}
