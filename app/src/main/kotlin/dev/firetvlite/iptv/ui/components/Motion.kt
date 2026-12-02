package dev.firetvlite.iptv.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.firetvlite.iptv.ui.theme.FireLiteMotion

/**
 * Fades the content in while it rises a few dp, once per [key]. Only the drawing is animated: the content is
 * composed, laid out and focusable from the first frame, so remote focus behaves exactly as without it.
 */
@Composable
fun Modifier.appear(key: Any? = Unit): Modifier {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        // The first frames compose and lay out the whole screen and take longer than a frame; starting the
        // fade only after them keeps its 200 ms from being spent on frames that are never shown.
        repeat(2) { withFrameNanos { } }
        progress.animateTo(1f, tween(FireLiteMotion.STANDARD_MS, easing = FastOutSlowInEasing))
    }
    val rise = with(LocalDensity.current) { FireLiteMotion.RISE_DP.dp.toPx() }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * rise
    }
}
