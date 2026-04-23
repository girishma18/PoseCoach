package com.posecoach.pose

import android.content.Context
import com.google.mediapipe.framework.image.MediaImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import androidx.camera.core.ImageProxy
import com.posecoach.domain.model.LandmarkPoint

class MediaPipePoseDetector(private val context: Context) {
    fun process(frames: Flow<ImageProxy>): Flow<LivePoseFrame> = callbackFlow {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("pose_landmarker_lite.task")
            .build()

        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumPoses(1)
            .setMinPoseDetectionConfidence(0.5f)
            .setMinTrackingConfidence(0.5f)
            .setResultListener { result: PoseLandmarkerResult, _: com.google.mediapipe.framework.image.MPImage ->
                val firstPose = result.landmarks().firstOrNull().orEmpty()
                val mapped = firstPose.map {
                    LandmarkPoint(
                        x = it.x(),
                        y = it.y(),
                        z = it.z(),
                        visibility = it.visibility().orElse(1f)
                    )
                }
                trySend(LivePoseFrame(mapped, System.currentTimeMillis()))
            }
            .setErrorListener {
                // Keep MVP resilient and continue processing future frames.
            }
            .build()

        val landmarker = PoseLandmarker.createFromOptions(context, options)

        val collector = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default).launch {
            frames.collect { frame ->
                val mediaImage = frame.image
                if (mediaImage != null) {
                    val mpImage = MediaImageBuilder(mediaImage).build()
                    landmarker.detectAsync(mpImage, frame.imageInfo.timestamp)
                }
                frame.close()
            }
        }

        awaitClose {
            collector.cancel()
            landmarker.close()
        }
    }
}
