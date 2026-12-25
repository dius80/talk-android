/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.nextcloud.talk.camera

import org.webrtc.VideoFrame
import org.webrtc.VideoProcessor
import org.webrtc.VideoSink

/**
 * Crops the center of each camera frame by [zoom], so that a wide angle camera far away from the people in front of
 * it shows them larger. The crop is scaled to [outputScale] times the size of the incoming frame, which already
 * follows the bandwidth adaptation of WebRTC.
 */
class ZoomFrameProcessor(private val outputScale: Float) : VideoProcessor {

    @Volatile
    var zoom: Float = MIN_ZOOM
        set(value) {
            field = value.coerceIn(MIN_ZOOM, MAX_ZOOM)
        }

    private var sink: VideoSink? = null

    override fun setSink(sink: VideoSink?) {
        this.sink = sink
    }

    override fun onCapturerStarted(success: Boolean) = Unit

    override fun onCapturerStopped() = Unit

    override fun onFrameCaptured(frame: VideoFrame) {
        val buffer = frame.buffer
        val cropWidth = even(buffer.width / zoom)
        val cropHeight = even(buffer.height / zoom)
        val cropX = even((buffer.width - cropWidth) / 2f)
        val cropY = even((buffer.height - cropHeight) / 2f)
        val scaled = buffer.cropAndScale(
            cropX,
            cropY,
            cropWidth,
            cropHeight,
            even(buffer.width * outputScale),
            even(buffer.height * outputScale)
        )
        val zoomedFrame = VideoFrame(scaled, frame.rotation, frame.timestampNs)
        sink?.onFrame(zoomedFrame)
        zoomedFrame.release()
    }

    private fun even(value: Float): Int = value.toInt() and 1.inv()

    companion object {
        const val MIN_ZOOM = 1.0f
        const val MAX_ZOOM = 2.0f
        const val ZOOM_STEP = 0.25f
        const val DEFAULT_ZOOM = 1.5f
    }
}
