package eu.kanade.presentation.reader

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.reader.bubble.BubbleRect
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ReaderBubbleOverlay(
    visible: Boolean,
    isAnalyzing: Boolean,
    bubbleBitmap: ImageBitmap?,
    bubbleRect: BubbleRect?,
    pageAspectRatio: Float,
    currentBubbleIndex: Int,
    totalBubbles: Int,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onOpenMenu: () -> Unit,
    onExitBubbleMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { offset ->
                        if (offset.x < size.width * 0.16f) {
                            onPrevious()
                        } else {
                            onNext()
                        }
                    },
                    onLongPress = { onOpenMenu() },
                )
            },
    ) {
        val density = LocalDensity.current
        val containerW = constraints.maxWidth.toFloat()
        val containerH = constraints.maxHeight.toFloat()

        if (bubbleBitmap != null && bubbleRect != null && containerW > 0f && containerH > 0f) {
            val safeAspect = pageAspectRatio.coerceIn(0.2f, 3.0f)
            val containerAspect = containerW / containerH
            val pageW: Float
            val pageH: Float
            if (safeAspect > containerAspect) {
                pageW = containerW
                pageH = containerW / safeAspect
            } else {
                pageH = containerH
                pageW = containerH * safeAspect
            }
            val pageLeft = (containerW - pageW) * 0.5f
            val pageTop = (containerH - pageH) * 0.5f

            val bx = pageLeft + bubbleRect.left * pageW
            val by = pageTop + bubbleRect.top * pageH
            val bw = (bubbleRect.width * pageW).coerceAtLeast(24f)
            val bh = (bubbleRect.height * pageH).coerceAtLeast(24f)

            val marginPx = with(density) { 14.dp.toPx() }
            val bottomSafePx = with(density) { 80.dp.toPx() }
            val maxAllowedW = (containerW - marginPx * 2f).coerceAtLeast(bw)
            val maxAllowedH = (containerH - marginPx - bottomSafePx).coerceAtLeast(bh)

            val targetScale = minOf(
                1.95f,
                (maxAllowedW * 0.88f) / bw,
                (maxAllowedH * 0.55f) / bh,
            ).coerceAtLeast(1.25f)

            val scaledW = bw * targetScale
            val scaledH = bh * targetScale
            val centerX = bx + bw * 0.5f
            val centerY = by + bh * 0.5f

            val minCenterX = marginPx + scaledW * 0.5f
            val maxCenterX = (containerW - marginPx - scaledW * 0.5f).coerceAtLeast(minCenterX)
            val minCenterY = marginPx + scaledH * 0.5f
            val maxCenterY = (containerH - bottomSafePx - scaledH * 0.5f).coerceAtLeast(minCenterY)

            val targetTx = centerX.coerceIn(minCenterX, maxCenterX) - centerX
            val targetTy = centerY.coerceIn(minCenterY, maxCenterY) - centerY

            val animScale = remember { Animatable(1f) }
            val animAlpha = remember { Animatable(0f) }
            val animTx = remember { Animatable(0f) }
            val animTy = remember { Animatable(0f) }

            LaunchedEffect(currentBubbleIndex, bubbleRect) {
                animScale.snapTo(1f)
                animAlpha.snapTo(0.25f)
                animTx.snapTo(0f)
                animTy.snapTo(0f)

                val springSpec = spring<Float>(
                    dampingRatio = 0.84f,
                    stiffness = Spring.StiffnessMediumLow,
                )
                launch { animScale.animateTo(targetScale, springSpec) }
                launch { animTx.animateTo(targetTx, springSpec) }
                launch { animTy.animateTo(targetTy, springSpec) }
                launch { animAlpha.animateTo(1f, tween(180, easing = FastOutSlowInEasing)) }
            }

            val widthDp = with(density) { bw.toDp() }
            val heightDp = with(density) { bh.toDp() }

            Surface(
                modifier = Modifier
                    .offset { IntOffset(bx.roundToInt(), by.roundToInt()) }
                    .size(width = widthDp, height = heightDp)
                    .graphicsLayer {
                        scaleX = animScale.value
                        scaleY = animScale.value
                        translationX = animTx.value
                        translationY = animTy.value
                        alpha = animAlpha.value
                        transformOrigin = TransformOrigin.Center
                    },
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                shadowElevation = 14.dp,
                border = BorderStroke(
                    width = 0.75.dp,
                    color = Color.Black.copy(alpha = 0.18f),
                ),
            ) {
                Image(
                    bitmap = bubbleBitmap,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    filterQuality = FilterQuality.High,
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                tonalElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Detectando balões...",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    } else if (totalBubbles > 0) {
                        Text(
                            text = "Balão ${currentBubbleIndex + 1} / $totalBubbles",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    } else {
                        Text(
                            text = "Sem falas nesta página • Toque para avançar",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Sair do modo balão",
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onExitBubbleMode),
                    )
                }
            }
        }
    }
}
