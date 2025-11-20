package com.lenhathuy.smiledetection

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions

class SmileAnalyzer(
    private val onSmileDetected: (Boolean) -> Unit,
    private val onDetectFailed: () -> Unit,
) : ImageAnalysis.Analyzer {

    private val detector: FaceDetector

    init {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
        detector = FaceDetection.getClient(options)
    }

    @OptIn(ExperimentalGetImage::class) override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        detector.process(image)
            .addOnSuccessListener { faces ->
                var smiling = false
                for (face in faces) {
                    val prob = face.smilingProbability ?: -1f
                    if (prob > 0.8f) {
                        smiling = true
                        break
                    }
                }
                if (smiling) {
                    onSmileDetected(true)
                }
            }
            .addOnFailureListener { e ->
                onDetectFailed()
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }
}
