package dev.firetvlite.iptv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import dev.firetvlite.iptv.ui.theme.FireLiteTheme

/** Thin progress bar for watch progress or the running time of a programme. [progress] is 0..1. */
@Composable
fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    liveProgress: Float? = null,
) {
    val accent = FireLiteTheme.colors.accent
    Box(modifier.fillMaxWidth().height(6.dp)) {
        Box(Modifier.fillMaxSize().clip(FireLiteTheme.shapes.pill).background(FireLiteTheme.colors.track)) {
            if (liveProgress != null) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(liveProgress.coerceIn(0f, 1f))
                    .background(FireLiteTheme.colors.trackFilled))
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .background(FireLiteTheme.colors.accent),
            )
        }
        // The seek marker is drawn outside the thin track so it can be seen from the couch.
        if (liveProgress != null) Canvas(Modifier.fillMaxSize()) {
            val radius = 9.dp.toPx()
            val outer = radius + 2.dp.toPx()
            val x = (size.width * liveProgress.coerceIn(0f, 1f)).coerceIn(outer, (size.width - outer).coerceAtLeast(outer))
            val centre = Offset(x, size.height / 2)
            drawCircle(Color.Black, outer, centre)
            drawCircle(Color.White, radius, centre)
            drawCircle(accent, radius - 4.dp.toPx(), centre)
        }
    }
}
