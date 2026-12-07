package com.studynotes.app.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.draw.blur
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.studynotes.app.ui.theme.GlassToolbarShape
import com.studynotes.app.ui.theme.LocalGlassColors

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = GlassToolbarShape,
    shadowElevation: Dp = 6.dp,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassColors.current
    Surface(
        modifier = modifier,
        shape = shape,
        color = glass.container,
        border = BorderStroke(1.dp, glass.border),
        tonalElevation = 0.dp,
        shadowElevation = shadowElevation
    ) {
        if (!glass.enabled) {
            content()
            return@Surface
        }
        // A light sheen down the panel and a brighter line along its top edge: that pair is what
        // separates a pane of glass from a flat translucent sheet. It is painted, never blurred, so
        // it costs nothing per frame.
        Box {
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to glass.highlight.copy(alpha = glass.highlight.alpha * 0.55f),
                            0.45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.05f)
                        )
                    )
            )
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to glass.highlight,
                            0.06f to Color.Transparent
                        )
                    )
            )
            content()
        }
    }
}

/**
 * Softens what sits behind a floating panel, which is what makes a translucent panel read as glass
 * instead of a coloured sheet. Compose can only blur on Android 12 and newer; older versions keep the
 * plain translucent surface, so nothing breaks and nothing is drawn twice.
 */
fun Modifier.glassBackdrop(blur: Boolean, radius: Dp = 18.dp): Modifier =
    if (blur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) this.blur(radius) else this
