package com.gemaar.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.gemaar.ui.theme.GemaARColors

/**
 * Scrollbar vertikal tipis untuk area yang memakai [ScrollState].
 *
 * Hanya tampil saat konten lebih tinggi dari viewport. Track dibuat redup dan
 * thumb emas agar terlihat di panel gelap tanpa mengganggu konten.
 */
@Composable
fun VerticalScrollIndicator(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
) {
    if (scrollState.maxValue <= 0 || scrollState.viewportSize <= 0) return

    BoxWithConstraints(
        modifier = modifier
            .width(4.dp)
            .fillMaxHeight(),
    ) {
        val contentHeight = scrollState.maxValue + scrollState.viewportSize
        val thumbFraction = (
            scrollState.viewportSize.toFloat() / contentHeight.toFloat()
            ).coerceIn(0.10f, 1f)
        val thumbHeight = (maxHeight * thumbFraction)
            .coerceAtLeast(24.dp)
            .coerceAtMost(maxHeight)
        val density = LocalDensity.current
        val trackPx = with(density) { maxHeight.toPx() }
        val thumbPx = with(density) { thumbHeight.toPx() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(999.dp))
                .background(GemaARColors.Border.copy(alpha = 0.35f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(thumbHeight)
                    .offset {
                        val max = scrollState.maxValue
                        val progress = if (max > 0) {
                            scrollState.value.toFloat() / max.toFloat()
                        } else {
                            0f
                        }
                        IntOffset(
                            0,
                            ((trackPx - thumbPx) * progress.coerceIn(0f, 1f))
                                .roundToInt(),
                        )
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(GemaARColors.Primary.copy(alpha = 0.85f)),
            )
        }
    }
}
