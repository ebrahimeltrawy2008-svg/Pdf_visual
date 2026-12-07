package com.studynotes.app.ui.viewer

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.studynotes.app.R
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A full colour picker: hue slider, saturation/brightness square, hex field, the colour's name, and
 * an eyedropper that takes a colour from whatever is on screen behind the dialog.
 *
 * It reports every change through [onPick] so the tool follows the finger, exactly like the swatches.
 */
@Composable
internal fun SpectrumPanel(
    rgb: Int,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val start = remember { hsvOf(rgb) }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var sat by remember { mutableFloatStateOf(start[1]) }
    var value by remember { mutableFloatStateOf(start[2]) }
    var hexText by remember { mutableStateOf(hexOf(rgb)) }
    var picking by remember { mutableStateOf(false) }

    fun emit(h: Float, s: Float, v: Float) {
        val argb = colorOf(h, s, v)
        hexText = hexOf(argb)
        onPick(argb)
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Saturation across, brightness down, at the chosen hue.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            sat = (offset.x / size.width).coerceIn(0f, 1f)
                            value = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                            emit(hue, sat, value)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            sat = (change.position.x / size.width).coerceIn(0f, 1f)
                            value = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                            emit(hue, sat, value)
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        sat = (offset.x / size.width).coerceIn(0f, 1f)
                        value = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                        emit(hue, sat, value)
                    }
                }
        ) {
            ComposeCanvas(Modifier.fillMaxSize()) {
                drawRect(Brush.horizontalGradient(listOf(Color.White, Color(colorOf(hue, 1f, 1f)))))
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                val cx = sat * size.width
                val cy = (1f - value) * size.height
                drawCircle(Color.White, radius = 9f, center = Offset(cx, cy), style = Stroke(width = 3f))
                drawCircle(Color.Black, radius = 11f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
            }
        }

        // Hue strip.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            hue = (offset.x / size.width).coerceIn(0f, 1f) * 360f
                            emit(hue, sat, value)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            hue = (change.position.x / size.width).coerceIn(0f, 1f) * 360f
                            emit(hue, sat, value)
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        hue = (offset.x / size.width).coerceIn(0f, 1f) * 360f
                        emit(hue, sat, value)
                    }
                }
        ) {
            ComposeCanvas(Modifier.fillMaxSize()) {
                drawRect(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFFFF0000), Color(0xFFFFFF00), Color(0xFF00FF00),
                            Color(0xFF00FFFF), Color(0xFF0000FF), Color(0xFFFF00FF), Color(0xFFFF0000)
                        )
                    )
                )
                val cx = hue / 360f * size.width
                drawCircle(Color.White, radius = size.height / 2f - 2f, center = Offset(cx, size.height / 2f), style = Stroke(width = 3f))
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(rgb or (0xFF shl 24)))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            )
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text(
                    text = stringResource(colourName(rgb)),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "#" + hexOf(rgb),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { picking = true }) {
                Icon(
                    imageVector = Icons.Rounded.Colorize,
                    contentDescription = stringResource(R.string.eyedropper),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        OutlinedTextField(
            value = hexText,
            onValueChange = { raw ->
                val clean = raw.filter { it.isLetterOrDigit() }.take(6).uppercase()
                hexText = clean
                if (clean.length == 6) {
                    val parsed = clean.toIntOrNull(16)
                    if (parsed != null) {
                        val hsv = hsvOf(parsed)
                        hue = hsv[0]
                        sat = hsv[1]
                        value = hsv[2]
                        onPick(parsed)
                    }
                }
            },
            singleLine = true,
            label = { Text(stringResource(R.string.hex_color)) },
            prefix = { Text("#") },
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (picking) {
            EyedropperDialog(
                onPick = { picked ->
                    val hsv = hsvOf(picked)
                    hue = hsv[0]
                    sat = hsv[1]
                    value = hsv[2]
                    hexText = hexOf(picked)
                    onPick(picked)
                    picking = false
                },
                onDismiss = { picking = false }
            )
        }
    }
}

/**
 * Takes a colour from whatever the reader is showing. The screen behind the dialog is captured when
 * this opens, so a tap on any page, note or picture gives back the colour under it.
 */
@Composable
internal fun EyedropperDialog(onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val snapshot = remember { captureScreen(context) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize()) {
            if (snapshot != null) {
                androidx.compose.foundation.Image(
                    bitmap = snapshot.asImageBitmap(),
                    contentDescription = stringResource(R.string.eyedropper),
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(snapshot) {
                            detectTapGestures { offset ->
                                val x = (offset.x / size.width * snapshot.width).toInt()
                                val y = (offset.y / size.height * snapshot.height).toInt()
                                if (x in 0 until snapshot.width && y in 0 until snapshot.height) {
                                    onPick(snapshot.getPixel(x, y))
                                }
                            }
                        }
                )
                Text(
                    text = stringResource(R.string.eyedropper_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/** Draws the activity's window into a bitmap so a pixel can be read back from it. */
private fun captureScreen(context: Context): Bitmap? {
    val activity = context.findHostActivity() ?: return null
    val view = activity.window?.decorView ?: return null
    if (view.width <= 0 || view.height <= 0) return null
    return runCatching {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        bitmap
    }.getOrNull()
}

internal fun Context.findHostActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}



// ---- colour maths ----

/** hue in degrees, saturation and value in 0..1. */
internal fun hsvOf(rgb: Int): FloatArray {
    val r = ((rgb ushr 16) and 0xFF) / 255f
    val g = ((rgb ushr 8) and 0xFF) / 255f
    val b = (rgb and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val hue = when {
        delta < 0.0001f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    val h = if (hue < 0f) hue + 360f else hue
    val s = if (max <= 0f) 0f else delta / max
    return floatArrayOf(h, s, max)
}

internal fun colorOf(hue: Float, sat: Float, value: Float): Int {
    val h = ((hue % 360f) + 360f) % 360f
    val c = value * sat
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = value - c
    val (r, g, b) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    val ri = ((r + m) * 255f).roundToInt().coerceIn(0, 255)
    val gi = ((g + m) * 255f).roundToInt().coerceIn(0, 255)
    val bi = ((b + m) * 255f).roundToInt().coerceIn(0, 255)
    return (ri shl 16) or (gi shl 8) or bi
}

internal fun hexOf(rgb: Int): String = "%06X".format(rgb and 0xFFFFFF)

/** The name shown under the picker: the nearest of a fixed set of names, so it is always readable. */
internal fun colourName(rgb: Int): Int {
    val r = (rgb ushr 16) and 0xFF
    val g = (rgb ushr 8) and 0xFF
    val b = rgb and 0xFF
    var best = 0
    var bestDistance = Int.MAX_VALUE
    ColourNameTable.forEachIndexed { index, entry ->
        val dr = r - ((entry.rgb ushr 16) and 0xFF)
        val dg = g - ((entry.rgb ushr 8) and 0xFF)
        val db = b - (entry.rgb and 0xFF)
        val distance = 2 * dr * dr + 4 * dg * dg + 3 * db * db
        if (distance < bestDistance) {
            bestDistance = distance
            best = index
        }
    }
    return ColourNameTable[best].label
}

private class ColourEntry(val rgb: Int, val label: Int)

private val ColourNameTable = listOf(
    ColourEntry(0x000000, R.string.colour_black),
    ColourEntry(0x3B3B3B, R.string.colour_charcoal),
    ColourEntry(0x808080, R.string.colour_grey),
    ColourEntry(0xC0C0C0, R.string.colour_silver),
    ColourEntry(0xFFFFFF, R.string.colour_white),
    ColourEntry(0xF5E9D0, R.string.colour_cream),
    ColourEntry(0x8B5A2B, R.string.colour_brown),
    ColourEntry(0xC19A6B, R.string.colour_tan),
    ColourEntry(0xE53935, R.string.colour_red),
    ColourEntry(0xB71C1C, R.string.colour_crimson),
    ColourEntry(0xFF7043, R.string.colour_coral),
    ColourEntry(0xFB8C00, R.string.colour_orange),
    ColourEntry(0xFFB300, R.string.colour_amber),
    ColourEntry(0xFDD835, R.string.colour_yellow),
    ColourEntry(0xC0CA33, R.string.colour_lime),
    ColourEntry(0x808000, R.string.colour_olive),
    ColourEntry(0x43A047, R.string.colour_green),
    ColourEntry(0x1B5E20, R.string.colour_forest),
    ColourEntry(0x00897B, R.string.colour_teal),
    ColourEntry(0x00ACC1, R.string.colour_cyan),
    ColourEntry(0x29B6F6, R.string.colour_sky),
    ColourEntry(0x1E88E5, R.string.colour_blue),
    ColourEntry(0x0D47A1, R.string.colour_navy),
    ColourEntry(0x3949AB, R.string.colour_indigo),
    ColourEntry(0x8E24AA, R.string.colour_violet),
    ColourEntry(0x6A1B9A, R.string.colour_purple),
    ColourEntry(0xD81B60, R.string.colour_magenta),
    ColourEntry(0xF06292, R.string.colour_pink)
)
