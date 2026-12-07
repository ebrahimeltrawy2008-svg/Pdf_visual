package com.studynotes.app.ui.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChromeReaderMode
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CropPortrait
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studynotes.app.R
import com.studynotes.app.ui.components.GlassSurface

/**
 * Reading without touching the screen: an auto-scroll that can be slowed down or sped up, and a
 * reading mode that puts every panel away. Both live next to the zoom control.
 */
@Composable
fun ReadingControls(
    scrolling: Boolean,
    speed: Float,
    onToggleScroll: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onEnterReadingMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassSurface(shape = RoundedCornerShape(20.dp), shadowElevation = 3.dp, modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            ControlButton(
                selected = scrolling,
                description = stringResource(if (scrolling) R.string.autoscroll_stop else R.string.autoscroll_start),
                onClick = onToggleScroll
            ) {
                Icon(
                    imageVector = if (scrolling) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (scrolling) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )
            }
            ControlButton(selected = false, description = stringResource(R.string.autoscroll_slower), onClick = {
                onSpeedChange((speed - SPEED_STEP).coerceAtLeast(SPEED_MIN))
            }) {
                Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(15.dp))
            }
            Text(
                text = "${speed.toInt()}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            ControlButton(selected = false, description = stringResource(R.string.autoscroll_faster), onClick = {
                onSpeedChange((speed + SPEED_STEP).coerceAtMost(SPEED_MAX))
            }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(15.dp))
            }
            ControlButton(selected = false, description = stringResource(R.string.reading_mode), onClick = onEnterReadingMode) {
                Icon(
                    imageVector = Icons.Rounded.ChromeReaderMode,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/** The pill that brings the tools back while reading mode is on. */
@Composable
fun ReadingModeExit(onExit: () -> Unit, modifier: Modifier = Modifier) {
    GlassSurface(shape = RoundedCornerShape(18.dp), shadowElevation = 2.dp, modifier = modifier) {
        Row(
            modifier = Modifier
                .clickable(onClick = onExit)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ChromeReaderMode,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = stringResource(R.string.reading_mode_exit),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
private fun ControlButton(
    selected: Boolean,
    description: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

internal const val SPEED_MIN = 10f
internal const val SPEED_MAX = 120f
internal const val SPEED_STEP = 10f

