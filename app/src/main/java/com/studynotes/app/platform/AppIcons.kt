package com.studynotes.app.platform

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * The launcher icon choices.
 *
 * Every choice is an `activity-alias` in the manifest that targets [com.studynotes.app.MainActivity],
 * and exactly one of them is enabled at a time: the home screen therefore shows one icon, and
 * picking another one swaps the picture without touching anything inside the app.
 */
object AppIcons {

    /** Alias class names in the order the picker shows them. */
    private val ALIASES = listOf(
        "com.studynotes.app.IconClassic",
        "com.studynotes.app.IconTeal",
        "com.studynotes.app.IconPlum",
        "com.studynotes.app.IconForest",
        "com.studynotes.app.IconClay",
        "com.studynotes.app.IconOchre",
        "com.studynotes.app.IconGraphite",
        "com.studynotes.app.IconRose"
    )

    val count: Int get() = ALIASES.size

    /** Enables the alias for [index] and disables every other one. */
    fun apply(context: Context, index: Int) {
        val wanted = index.coerceIn(0, ALIASES.lastIndex)
        val pm = context.packageManager
        ALIASES.forEachIndexed { i, name ->
            val state = if (i == wanted) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            runCatching {
                pm.setComponentEnabledSetting(
                    ComponentName(context.packageName, name),
                    state,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }

    /**
     * Which alias the launcher currently uses, worked out from the enabled components. The stored
     * preference can be behind after the app is reinstalled, so the enabled alias wins.
     */
    fun current(context: Context): Int {
        val pm = context.packageManager
        ALIASES.forEachIndexed { i, name ->
            val state = runCatching {
                pm.getComponentEnabledSetting(ComponentName(context.packageName, name))
            }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return i
        }
        // Nothing has been switched yet: the classic alias is the one the manifest enables.
        return 0
    }
}
