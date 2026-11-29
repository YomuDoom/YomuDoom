package eu.kanade.presentation.reader

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

@Composable
fun ReaderBubbleOverlay(
    visible: Boolean,
    isAnalyzing: Boolean,
    bubbleBitmap: ImageBitmap?,
    currentBubbleIndex: Int,
    totalBubbles: Int,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onOpenMenu: () -> Unit,
    onExitBubbleMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (bubbleBitmap != null) {
                    Color.Black.copy(alpha = 0.65f)
                } else {
                    Color.Transparent
                },
            )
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
        contentAlignment = Alignment.Center,
    ) {
        if (bubbleBitmap != null) {
            AnimatedContent(
                targetState = Triple(currentBubbleIndex, totalBubbles, bubbleBitmap),
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.86f, animationSpec = tween(220)))
                        .togetherWith(fadeOut(tween(120)) + scaleOut(targetScale = 0.94f, animationSpec = tween(120)))
                },
                label = "BubbleZoomTransition",
            ) { (_, _, bitmap) ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .heightIn(min = 120.dp, max = 520.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 16.dp,
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    ),
                ) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                    )
                }
            }
        }

        // Bottom status & quick exit pill
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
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
                            text = "Sem balões nesta página • Toque para avançar",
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
