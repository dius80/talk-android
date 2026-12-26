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
 * it shows them larger.
 *
 * The output keeps the size that the WebRTC adaptation asks for. A smaller output would make the adaptation step
 * down from that smaller size again and again, until the video is tiny.
 */
class ZoomFrameProcessor : VideoProcessor {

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

    override fun onFrameCaptured(frame: VideoFrame, parameters: VideoProcessor.FrameAdaptationParameters) {
        if (parameters.drop) {
            return
        }
        // Zoom into the region the adaptation chose in the full camera frame, which keeps all of its pixels
        sendZoomed(
            frame,
            Region(parameters.cropX, parameters.cropY, parameters.cropWidth, parameters.cropHeight),
            parameters.scaleWidth,
            parameters.scaleHeight,
            parameters.timestampNs
        )
    }

    override fun onFrameCaptured(frame: VideoFrame) {
        val buffer = frame.buffer
        sendZoomed(
            frame,
            Region(0, 0, buffer.width, buffer.height),
            buffer.width,
            buffer.height,
            frame.timestampNs
        )
    }

    private fun sendZoomed(frame: VideoFrame, region: Region, width: Int, height: Int, timestampNs: Long) {
        val cropWidth = even(region.width / zoom)
        val cropHeight = even(region.height / zoom)
        val cropX = region.x + even((region.width - cropWidth) / 2f)
        val cropY = region.y + even((region.height - cropHeight) / 2f)
        val zoomedBuffer = frame.buffer.cropAndScale(cropX, cropY, cropWidth, cropHeight, width, height)
        val zoomedFrame = VideoFrame(zoomedBuffer, frame.rotation, timestampNs)
        sink?.onFrame(zoomedFrame)
        zoomedFrame.release()
    }

    private fun even(value: Float): Int = value.toInt() and 1.inv()

    private data class Region(val x: Int, val y: Int, val width: Int, val height: Int)

    companion object {
        const val MIN_ZOOM = 1.0f
        const val MAX_ZOOM = 2.0f
        const val ZOOM_STEP = 0.25f
        const val DEFAULT_ZOOM = 1.5f
    }
}
