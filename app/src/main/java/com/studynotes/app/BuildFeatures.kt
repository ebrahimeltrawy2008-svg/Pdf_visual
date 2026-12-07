package com.studynotes.app

/**
 * Build switches for this copy of the app.
 *
 * [UPDATER] is off in the visual copy: that copy is never published as a release, so a check against
 * the original repository could only offer the older version as an "update". The main app keeps it on.
 */
object BuildFeatures {
    const val UPDATER: Boolean = false
}
