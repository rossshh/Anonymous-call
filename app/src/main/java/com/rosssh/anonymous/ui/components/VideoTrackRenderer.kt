package com.rosssh.anonymous.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import io.livekit.android.renderer.SurfaceViewRenderer
import io.livekit.android.room.track.VideoTrack
import livekit.org.webrtc.EglBase
import livekit.org.webrtc.RendererCommon

/**
 * A reusable Composable that renders a LiveKit VideoTrack
 * using AndroidView wrapping SurfaceViewRenderer.
 *
 * Works with any version of the LiveKit Android SDK.
 */
@Composable
fun VideoTrackRenderer(
    videoTrack: VideoTrack,
    modifier: Modifier = Modifier,
    mirror: Boolean = false,
    scalingType: RendererCommon.ScalingType = RendererCommon.ScalingType.SCALE_ASPECT_FILL
) {
    var renderer by remember { mutableStateOf<SurfaceViewRenderer?>(null) }

    DisposableEffect(videoTrack) {
        renderer?.let { view ->
            videoTrack.addRenderer(view)
        }
        onDispose {
            renderer?.let { view ->
                videoTrack.removeRenderer(view)
            }
        }
    }

    AndroidView(
        factory = { context: Context ->
            SurfaceViewRenderer(context).apply {
                // Initialize the EGL context for WebRTC rendering
                val eglContext = EglBase.create().eglBaseContext
                init(eglContext, null)
                setScalingType(scalingType)
                setMirror(mirror)
                setEnableHardwareScaler(true)
                // Attach the track
                videoTrack.addRenderer(this)
                renderer = this
            }
        },
        modifier = modifier,
        onRelease = { view ->
            videoTrack.removeRenderer(view)
            view.release()
            renderer = null
        }
    )
}
