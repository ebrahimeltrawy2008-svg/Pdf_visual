package com.studynotes.app.ui.viewer

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.studynotes.app.R
import com.studynotes.app.ui.components.GlassSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Which panel the tray is showing. */
enum class TrayMode { CLOCK, TIMER, POMODORO, STOPWATCH }

/**
 * The clock, countdown, pomodoro and stopwatch that sit in the corner of the reader.
 *
 * All four run off the monotonic clock, so a screen-off pause or a slow frame cannot make the
 * countdown drift: only the moment they are started or paused is recorded, and the time on screen is
 * always worked out from that.
 */
class TrayState {

    var mode by mutableStateOf(TrayMode.CLOCK)
        private set

    var expanded by mutableStateOf(false)

    // ---- clock ----
    var now by mutableLongStateOf(System.currentTimeMillis())
        private set

    // ---- countdown ----
    var timerTotalMs by mutableLongStateOf(5 * 60_000L)
        private set
    var timerLeftMs by mutableLongStateOf(5 * 60_000L)
        private set
    var timerRunning by mutableStateOf(false)
        private set

    // ---- pomodoro ----
    var pomodoroFocus by mutableStateOf(true)
        private set
    var pomodoroRound by mutableIntStateOf(1)
        private set
    var pomodoroLeftMs by mutableLongStateOf(FOCUS_MS)
        private set
    var pomodoroRunning by mutableStateOf(false)
        private set

    // ---- stopwatch ----
    var stopwatchMs by mutableLongStateOf(0L)
        private set
    var stopwatchRunning by mutableStateOf(false)
        private set
    val laps = mutableStateListOf<Long>()

    /** Set for one frame when a countdown or a pomodoro phase reaches zero. */
    var justFinished by mutableStateOf<TrayMode?>(null)
        private set

    private var timerEndsAt = 0L
    private var pomodoroEndsAt = 0L
    private var stopwatchStartedAt = 0L

    fun select(mode: TrayMode) {
        this.mode = mode
        expanded = true
    }

    fun timerStart() {
        if (timerRunning) return
        if (timerLeftMs <= 0L) timerLeftMs = timerTotalMs
        timerEndsAt = SystemClock.elapsedRealtime() + timerLeftMs
        timerRunning = true
    }

    fun timerPause() {
        if (!timerRunning) return
        timerLeftMs = (timerEndsAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        timerRunning = false
    }

    fun timerReset(totalMs: Long = timerTotalMs) {
        timerRunning = false
        timerTotalMs = totalMs
        timerLeftMs = totalMs
    }

    fun pomodoroStart() {
        if (pomodoroRunning) return
        if (pomodoroLeftMs <= 0L) pomodoroLeftMs = phaseLength()
        pomodoroEndsAt = SystemClock.elapsedRealtime() + pomodoroLeftMs
        pomodoroRunning = true
    }

    fun pomodoroPause() {
        if (!pomodoroRunning) return
        pomodoroLeftMs = (pomodoroEndsAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        pomodoroRunning = false
    }

    fun pomodoroReset() {
        pomodoroRunning = false
        pomodoroFocus = true
        pomodoroRound = 1
        pomodoroLeftMs = FOCUS_MS
    }

    fun pomodoroSkip() {
        pomodoroRunning = false
        advancePhase()
    }

    fun stopwatchToggle() {
        if (stopwatchRunning) {
            stopwatchMs += SystemClock.elapsedRealtime() - stopwatchStartedAt
            stopwatchRunning = false
        } else {
            stopwatchStartedAt = SystemClock.elapsedRealtime()
            stopwatchRunning = true
        }
    }

    fun stopwatchReset() {
        stopwatchRunning = false
        stopwatchMs = 0L
        laps.clear()
    }

    fun lap() {
        if (!stopwatchRunning) return
        laps.add(0, stopwatchMs + (SystemClock.elapsedRealtime() - stopwatchStartedAt))
    }

    fun dismissFinished() {
        justFinished = null
    }

    private fun phaseLength(): Long =
        if (pomodoroFocus) FOCUS_MS else if (pomodoroRound >= ROUNDS) LONG_BREAK_MS else BREAK_MS

    private fun advancePhase() {
        if (pomodoroFocus) {
            pomodoroFocus = false
            pomodoroLeftMs = if (pomodoroRound >= ROUNDS) LONG_BREAK_MS else BREAK_MS
        } else {
            if (pomodoroRound >= ROUNDS) pomodoroRound = 1 else pomodoroRound += 1
            pomodoroFocus = true
            pomodoroLeftMs = FOCUS_MS
        }
    }

    /** One place that advances every running clock; called once per frame by the tray. */
    fun tick() {
        now = System.currentTimeMillis()
        val elapsed = SystemClock.elapsedRealtime()
        if (timerRunning) {
            val left = timerEndsAt - elapsed
            if (left <= 0L) {
                timerRunning = false
                timerLeftMs = 0L
                justFinished = TrayMode.TIMER
            } else {
                timerLeftMs = left
            }
        }
        if (pomodoroRunning) {
            val left = pomodoroEndsAt - elapsed
            if (left <= 0L) {
                pomodoroRunning = false
                pomodoroLeftMs = 0L
                justFinished = TrayMode.POMODORO
                advancePhase()
            } else {
                pomodoroLeftMs = left
            }
        }
    }

    /** What the collapsed pill shows. */
    fun headline(): String = when (mode) {
        TrayMode.CLOCK -> clockText()
        TrayMode.TIMER -> formatClock(timerLeftMs)
        TrayMode.POMODORO -> formatClock(pomodoroLeftMs)
        TrayMode.STOPWATCH -> formatStopwatch(stopwatchNow())
    }

    fun clockText(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now))

    fun isBusy(): Boolean = timerRunning || pomodoroRunning || stopwatchRunning

    /** The stopwatch reading including the run that is still going. */
    fun stopwatchNow(): Long =
        stopwatchMs + if (stopwatchRunning) SystemClock.elapsedRealtime() - stopwatchStartedAt else 0L

    companion object {
        const val FOCUS_MS = 25 * 60_000L
        const val BREAK_MS = 5 * 60_000L
        const val LONG_BREAK_MS = 15 * 60_000L
        const val ROUNDS = 4
    }
}

/** mm:ss, or h:mm:ss once it passes an hour. */
internal fun formatClock(ms: Long): String {
    val total = (ms.coerceAtLeast(0L) + 999L) / 1000L
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s) else String.format(Locale.US, "%02d:%02d", m, s)
}

/** Stopwatch style: m:ss.t, with tenths so short laps read correctly. */
internal fun formatStopwatch(ms: Long): String {
    val total = ms.coerceAtLeast(0L)
    val h = total / 3_600_000
    val m = (total % 3_600_000) / 60_000
    val s = (total % 60_000) / 1000
    val tenth = (total % 1000) / 100
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d.%d", m, s, tenth)
}

/**
 * The floating tray: a small pill with the time on it. Tapping it opens the four panels, and the
 * frame loop only runs while something is counting, so an idle reader pays nothing for it.
 */
@Composable
fun TrayBar(
    state: TrayState,
    onFinished: (TrayMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val running = state.isBusy() || state.expanded
    LaunchedEffect(running) {
        while (running) {
            state.tick()
            withFrameMillis { }
        }
    }
    LaunchedEffect(state.justFinished) {
        val finished = state.justFinished
        if (finished != null) {
            onFinished(finished)
            state.dismissFinished()
        }
    }

    Box(modifier) {
        GlassSurface(
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 3.dp,
            modifier = Modifier.clip(RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier
                    .clickable { state.expanded = !state.expanded }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = stringResource(R.string.tray_title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = state.headline(),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (state.expanded) {
            Popup(
                alignment = Alignment.TopStart,
                onDismissRequest = { state.expanded = false }
            ) {
                GlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier.width(280.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TrayMode.entries.forEach { mode ->
                                val selected = state.mode == mode
                                Text(
                                    text = stringResource(modeLabel(mode)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else Color.Transparent
                                        )
                                        .clickable { state.select(mode) }
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Spacer(Modifier.size(12.dp))
                        when (state.mode) {
                            TrayMode.CLOCK -> ClockPanel(state)
                            TrayMode.TIMER -> TimerPanel(state)
                            TrayMode.POMODORO -> PomodoroPanel(state)
                            TrayMode.STOPWATCH -> StopwatchPanel(state)
                        }
                    }
                }
            }
        }
    }
}

private fun modeLabel(mode: TrayMode): Int = when (mode) {
    TrayMode.CLOCK -> R.string.tray_clock
    TrayMode.TIMER -> R.string.tray_timer
    TrayMode.POMODORO -> R.string.tray_pomodoro
    TrayMode.STOPWATCH -> R.string.tray_stopwatch
}

@Composable
private fun ClockPanel(state: TrayState) {
    Column {
        Text(
            text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(state.now)),
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = SimpleDateFormat("EEEE، d MMMM", Locale.getDefault()).format(Date(state.now)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TimerPanel(state: TrayState) {
    Column {
        Text(
            text = formatClock(state.timerLeftMs),
            style = MaterialTheme.typography.displaySmall,
            fontFamily = FontFamily.Monospace
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 6.dp)
        ) {
            listOf(5, 10, 15, 25, 45).forEach { minutes ->
                Text(
                    text = "$minutes",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { state.timerReset(minutes * 60_000L) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(onClick = { if (state.timerRunning) state.timerPause() else state.timerStart() }) {
                Icon(
                    imageVector = if (state.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(stringResource(if (state.timerRunning) R.string.tray_pause else R.string.tray_start))
            }
            TextButton(onClick = { state.timerReset() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.tray_reset))
            }
        }
    }
}

@Composable
private fun PomodoroPanel(state: TrayState) {
    Column {
        Text(
            text = stringResource(
                if (state.pomodoroFocus) R.string.tray_focus else R.string.tray_break
            ) + " · " + stringResource(R.string.tray_round, state.pomodoroRound, TrayState.ROUNDS),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = formatClock(state.pomodoroLeftMs),
            style = MaterialTheme.typography.displaySmall,
            fontFamily = FontFamily.Monospace
        )
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(onClick = { if (state.pomodoroRunning) state.pomodoroPause() else state.pomodoroStart() }) {
                Icon(
                    imageVector = if (state.pomodoroRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(stringResource(if (state.pomodoroRunning) R.string.tray_pause else R.string.tray_start))
            }
            TextButton(onClick = { state.pomodoroSkip() }) {
                Text(stringResource(R.string.tray_skip))
            }
            TextButton(onClick = { state.pomodoroReset() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun StopwatchPanel(state: TrayState) {
    Column {
        Text(
            text = formatStopwatch(state.stopwatchNow()),
            style = MaterialTheme.typography.displaySmall,
            fontFamily = FontFamily.Monospace
        )
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(onClick = { state.stopwatchToggle() }) {
                Icon(
                    imageVector = if (state.stopwatchRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(stringResource(if (state.stopwatchRunning) R.string.tray_pause else R.string.tray_start))
            }
            TextButton(onClick = { state.lap() }, enabled = state.stopwatchRunning) {
                Text(stringResource(R.string.tray_lap))
            }
            TextButton(onClick = { state.stopwatchReset() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
        state.laps.take(3).forEachIndexed { index, lap ->
            Row(
                modifier = Modifier.padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "#${state.laps.size - index}  ${formatStopwatch(lap)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
