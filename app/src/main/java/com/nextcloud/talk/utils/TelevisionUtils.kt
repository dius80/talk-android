/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.utils

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorManager
import android.view.View

object TelevisionUtils {
    private const val FOCUSED_SCALE = 1.25f
    private const val FOCUS_ANIMATION_DURATION_MS = 150L

    fun isTelevision(context: Context): Boolean {
        val uiModeManager = context.getSystemService(UiModeManager::class.java)
        return uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    }

    /**
     * Whether the device can tell portrait from landscape. Without an accelerometer (TV boxes, many external
     * displays) no orientation events arrive.
     */
    fun hasOrientationSensor(context: Context): Boolean =
        context.getSystemService(SensorManager::class.java)?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null

    /** Enlarges [views] while they hold the focus, as buttons without a focused state show no focus otherwise. */
    fun highlightOnFocus(vararg views: View) {
        views.forEach { view ->
            view.setOnFocusChangeListener { focusedView, hasFocus ->
                val scale = if (hasFocus) FOCUSED_SCALE else 1f
                focusedView.animate().scaleX(scale).scaleY(scale).setDuration(FOCUS_ANIMATION_DURATION_MS).start()
            }
        }
    }
}
