package com.posecoach.camera

import android.util.Log
import androidx.camera.core.ImageProxy
import androidx.camera.core.ExperimentalGetImage
import androidx.annotation.OptIn
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.label.ImageLabel
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.posecoach.domain.model.ContextSignal
import kotlinx.coroutines.suspendCancellableCoroutine
import java.nio.ByteBuffer
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.math.max
import kotlin.math.min

class SceneContextAnalyzer @Inject constructor() {

    private val detectorOptions = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .build()

    private val detector by lazy { FaceDetection.getClient(detectorOptions) }
    private val labeler by lazy {
        ImageLabeling.getClient(
            ImageLabelerOptions.Builder()
                .setConfidenceThreshold(0.35f)
                .build()
        )
    }

    @OptIn(ExperimentalGetImage::class)
    suspend fun analyze(imageProxy: ImageProxy): ContextSignal {
        return try {
            val mediaImage = imageProxy.image
            if (mediaImage == null) {
                Log.d(TAG, "analyze: mediaImage is null")
                defaultSignal()
            } else {
                val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                val faceCount = detectFaceCount(inputImage)
                val averageLuma = sampleAverageLuma(imageProxy)
                val labels = detectSceneLabels(inputImage)
                val (peopleType, peopleConfidence) = peopleFromFaceCountAndLabels(faceCount, labels)
                val (location, locationConfidence) = locationFromLabelsAndBrightness(labels, averageLuma)
                val (outfit, outfitConfidence) = outfitFromLabels(labels)
                
                Log.d(TAG, "analyze: faceCount=$faceCount, luma=$averageLuma, labels=${labels.map { it.text to it.confidence }}")
                Log.d(TAG, "analyze: peopleType=$peopleType ($peopleConfidence), location=$location ($locationConfidence), outfit=$outfit ($outfitConfidence)")
                
                buildSignal(
                    faceCount = faceCount,
                    averageLuma = averageLuma,
                    detectedOutfit = outfit,
                    detectedOutfitConfidence = outfitConfidence,
                    detectedLocation = location,
                    detectedLocationConfidence = locationConfidence,
                    detectedPeopleType = peopleType,
                    detectedPeopleConfidence = peopleConfidence
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "analyze: Error during analysis", e)
            defaultSignal()
        } finally {
            imageProxy.close()
        }
    }

    internal fun buildSignal(
        faceCount: Int,
        averageLuma: Int,
        detectedOutfit: String? = null,
        detectedOutfitConfidence: Float = 0f,
        detectedLocation: String? = null,
        detectedLocationConfidence: Float = 0f,
        detectedPeopleType: String? = null,
        detectedPeopleConfidence: Float = 0f
    ): ContextSignal {
        val (fallbackPeopleType, fallbackPeopleConfidence) = peopleFromFaceCount(faceCount)
        val (fallbackLocation, fallbackLocationConfidence) = locationFromBrightness(averageLuma)
        val peopleType = detectedPeopleType ?: fallbackPeopleType
        val peopleConfidence = if (detectedPeopleType != null) {
            detectedPeopleConfidence
        } else {
            fallbackPeopleConfidence
        }
        val location = detectedLocation ?: fallbackLocation
        val locationConfidence = if (detectedLocation != null) {
            detectedLocationConfidence
        } else {
            fallbackLocationConfidence
        }
        return ContextSignal(
            peopleType = peopleType,
            location = location,
            outfit = detectedOutfit,
            peopleConfidence = peopleConfidence,
            locationConfidence = locationConfidence,
            outfitConfidence = detectedOutfitConfidence
        )
    }

    internal fun peopleFromFaceCount(faceCount: Int): Pair<String?, Float> {
        return when {
            faceCount <= 0 -> null to 0.4f
            faceCount == 1 -> null to 0.45f
            faceCount == 2 -> "group" to 0.55f
            else -> "group" to 0.85f
        }
    }

    internal fun peopleFromFaceCountAndLabels(
        faceCount: Int,
        labels: List<ImageLabel>
    ): Pair<String?, Float> {
        if (faceCount <= 0) return null to 0.4f

        val normalized = normalizeLabels(labels)
        val maleScore = scoreForHintGroups(normalized, MALE_DIRECT_HINTS, MALE_SOFT_HINTS)
        val femaleScore = scoreForHintGroups(normalized, FEMALE_DIRECT_HINTS, FEMALE_SOFT_HINTS)
        val childScore = scoreForKeywords(normalized, CHILD_HINTS)
        val (outfitGender, outfitGenderScore) = genderFromOutfitHints(labels)
        
        if (faceCount == 1) {
            // Child takes priority over gender if score is high enough
            if (childScore >= CHILD_SCORE_MIN && childScore >= maleScore && childScore >= femaleScore) {
                return "child" to childScore
            }
            if (maleScore >= GENDER_SCORE_MIN && maleScore >= femaleScore + GENDER_MARGIN) {
                return "solo_male" to maleScore
            }
            if (femaleScore >= GENDER_SCORE_MIN && femaleScore >= maleScore + GENDER_MARGIN) {
                return "solo_female" to femaleScore
            }

            // Weak fallback: pick the stronger side when there is at least a small signal.
            if (maleScore >= WEAK_GENDER_SCORE_MIN || femaleScore >= WEAK_GENDER_SCORE_MIN) {
                return if (maleScore >= femaleScore) {
                    "solo_male" to maleScore
                } else {
                    "solo_female" to femaleScore
                }
            }

            if (outfitGender == "solo_male" && outfitGenderScore >= OUTFIT_GENDER_SCORE_MIN) {
                return "solo_male" to outfitGenderScore
            }
            if (outfitGender == "solo_female" && outfitGenderScore >= OUTFIT_GENDER_SCORE_MIN) {
                return "solo_female" to outfitGenderScore
            }

            return peopleFromFaceCount(faceCount)
        }

        if (faceCount == 2) {
            // Couple is only valid when both male and female cues are present.
            if (maleScore >= GENDER_SCORE_MIN && femaleScore >= GENDER_SCORE_MIN) {
                return "couple" to min(0.95f, (maleScore + femaleScore) / 2f)
            }
            return "group" to max(0.7f, max(maleScore, femaleScore))
        }

        return "group" to max(0.85f, max(maleScore, femaleScore))
    }

    internal fun genderFromOutfitHints(labels: List<ImageLabel>): Pair<String?, Float> {
        val (outfit, score) = outfitFromLabels(labels)
        return when (outfit) {
            "saree", "lehenga" -> "solo_female" to max(0.62f, score)
            "sherwani" -> "solo_male" to max(0.62f, score)
            "kurta" -> "solo_male" to max(0.56f, score)
            else -> null to 0f
        }
    }

    internal fun locationFromBrightness(averageLuma: Int): Pair<String?, Float> {
        return when {
            averageLuma >= 150 -> "outdoor" to 0.72f
            averageLuma <= 100 -> "indoor" to 0.76f
            averageLuma >= 126 -> "outdoor" to 0.58f
            else -> "indoor" to 0.60f
        }
    }

    internal fun locationFromLabelsAndBrightness(
        labels: List<ImageLabel>,
        averageLuma: Int
    ): Pair<String?, Float> {
        val normalized = normalizeLabels(labels)

        val weddingScore = scoreForKeywords(normalized, WEDDING_STAGE_HINTS)
        if (weddingScore >= LOCATION_SCORE_MIN) return "wedding_stage" to max(0.82f, weddingScore)

        val studioScore = scoreForKeywords(normalized, STUDIO_HINTS)
        if (studioScore >= LOCATION_SCORE_MIN) return "studio" to max(0.8f, studioScore)

        val beachScore = scoreForKeywords(normalized, BEACH_HINTS)
        if (beachScore >= LOCATION_SCORE_MIN) return "beach" to max(0.8f, beachScore)

        val natureScore = scoreForKeywords(normalized, NATURE_HINTS)
        if (natureScore >= LOCATION_SCORE_MIN) return "nature" to max(0.76f, natureScore)

        val urbanScore = scoreForKeywords(normalized, URBAN_HINTS)
        if (urbanScore >= LOCATION_SCORE_MIN) return "urban" to max(0.76f, urbanScore)

        val indoorScore = scoreForKeywords(normalized, INDOOR_HINTS)
        val outdoorScore = scoreForKeywords(normalized, OUTDOOR_HINTS)
        if (indoorScore >= LOCATION_SCORE_MIN && indoorScore >= outdoorScore + LOCATION_MARGIN) {
            return "indoor" to max(0.72f, indoorScore)
        }
        if (outdoorScore >= LOCATION_SCORE_MIN && outdoorScore >= indoorScore + LOCATION_MARGIN) {
            return "outdoor" to max(0.72f, outdoorScore)
        }

        return locationFromBrightness(averageLuma)
    }

    internal fun sampleAverageLuma(
        imageProxy: ImageProxy,
        sampleCount: Int = 36
    ): Int {
        val yPlane = imageProxy.planes.firstOrNull() ?: return 128
        return sampleAverageLumaBuffer(
            yBuffer = yPlane.buffer,
            width = imageProxy.width,
            height = imageProxy.height,
            rowStride = yPlane.rowStride,
            pixelStride = yPlane.pixelStride,
            sampleCount = sampleCount
        )
    }

    internal fun sampleAverageLumaBuffer(
        yBuffer: ByteBuffer,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int,
        sampleCount: Int = 36
    ): Int {
        if (width <= 0 || height <= 0 || sampleCount <= 0) return 128

        val safePixelStride = if (pixelStride <= 0) 1 else pixelStride
        val duplicate = yBuffer.duplicate()
        var sum = 0
        var sampled = 0
        val gridSize = max(2, kotlin.math.sqrt(sampleCount.toDouble()).toInt())
        val stepX = max(1, width / gridSize)
        val stepY = max(1, height / gridSize)

        var y = stepY / 2
        while (y < height && sampled < sampleCount) {
            var x = stepX / 2
            while (x < width && sampled < sampleCount) {
                val index = y * rowStride + x * safePixelStride
                if (index < duplicate.limit()) {
                    sum += duplicate.get(index).toInt() and 0xFF
                } else {
                    sum += 128
                }
                sampled += 1
                x += stepX
            }
            y += stepY
        }

        if (sampled == 0) return 128
        return sum / sampled
    }

    private suspend fun detectSceneLabels(inputImage: InputImage): List<ImageLabel> {
        return suspendCancellableCoroutine { continuation ->
            labeler.process(inputImage)
                .addOnSuccessListener { labels ->
                    if (!continuation.isActive) return@addOnSuccessListener
                    Log.d(TAG, "detectSceneLabels: Got ${labels.size} labels: ${labels.map { it.text to it.confidence }}")
                    continuation.resume(labels)
                }
                .addOnFailureListener { error ->
                    Log.e(TAG, "detectSceneLabels: Error", error)
                    if (continuation.isActive) continuation.resume(emptyList())
                }
        }
    }

    internal fun outfitFromLabels(labels: List<ImageLabel>): Pair<String?, Float> {
        val normalized = normalizeLabels(labels)

        val sherwaniScore = scoreForKeywords(normalized, SHERWANI_HINTS)
        if (sherwaniScore >= OUTFIT_SCORE_MIN) return "sherwani" to sherwaniScore

        val sareeScore = scoreForKeywords(normalized, SAREE_HINTS)
        if (sareeScore >= OUTFIT_SCORE_MIN) return "saree" to sareeScore

        val lehengaScore = scoreForKeywords(normalized, LEHENGA_HINTS)
        if (lehengaScore >= OUTFIT_SCORE_MIN) return "lehenga" to lehengaScore

        val kurtaScore = scoreForKeywords(normalized, KURTA_HINTS)
        if (kurtaScore >= OUTFIT_SCORE_MIN) return "kurta" to kurtaScore

        val ethnicScore = scoreForKeywords(normalized, ETHNIC_HINTS)
        val westernScore = scoreForKeywords(normalized, WESTERN_HINTS)
        if (ethnicScore >= OUTFIT_SCORE_MIN && westernScore >= OUTFIT_SCORE_MIN) {
            return "ethnic_fusion" to min(ethnicScore, westernScore)
        }

        val formalScore = scoreForKeywords(normalized, FORMAL_HINTS)
        if (formalScore >= OUTFIT_SCORE_MIN) return "formal" to formalScore

        if (westernScore >= OUTFIT_SCORE_MIN) return "western" to westernScore

        val casualScore = scoreForKeywords(normalized, CASUAL_HINTS)
        if (casualScore >= OUTFIT_SCORE_MIN) return "casual" to casualScore

        return null to 0f
    }

    private fun normalizeLabels(labels: List<ImageLabel>): List<Pair<String, Float>> {
        return labels.map { it.text.lowercase() to it.confidence }
    }

    private fun scoreForKeywords(
        normalizedLabels: List<Pair<String, Float>>,
        hints: Set<String>
    ): Float {
        return normalizedLabels
            .filter { (text, _) -> hints.any { hint -> labelMatchesHint(text, hint) } }
            .maxOfOrNull { (_, confidence) -> confidence }
            ?: 0f
    }

    private fun scoreForHintGroups(
        normalizedLabels: List<Pair<String, Float>>,
        directHints: Set<String>,
        softHints: Set<String>
    ): Float {
        val direct = scoreForKeywords(normalizedLabels, directHints)
        val soft = scoreForKeywords(normalizedLabels, softHints)

        val directCount = normalizedLabels.count { (text, _) ->
            directHints.any { hint -> labelMatchesHint(text, hint) }
        }
        val softCount = normalizedLabels.count { (text, _) ->
            softHints.any { hint -> labelMatchesHint(text, hint) }
        }

        val countBonus = min(0.12f, (directCount * 0.03f) + (softCount * 0.02f))
        return min(0.98f, max(direct, soft * SOFT_HINT_WEIGHT) + countBonus)
    }

    private fun labelMatchesHint(text: String, hint: String): Boolean {
        if (hint.contains(" ")) {
            return text.contains(hint)
        }
        val regex = Regex("\\b${Regex.escape(hint)}\\b")
        return regex.containsMatchIn(text)
    }

    private suspend fun detectFaceCount(inputImage: InputImage): Int {
        return suspendCancellableCoroutine { continuation ->
            detector.process(inputImage)
                .addOnSuccessListener { faces ->
                    Log.d(TAG, "detectFaceCount: Detected ${faces.size} faces")
                    if (continuation.isActive) continuation.resume(faces.size)
                }
                .addOnFailureListener { error ->
                    Log.e(TAG, "detectFaceCount: Error", error)
                    if (continuation.isActive) continuation.resume(0)
                }
        }
    }

    private fun defaultSignal() = ContextSignal(
        peopleType = null,
        location = null,
        outfit = null,
        peopleConfidence = 0.4f,
        locationConfidence = 0.45f,
        outfitConfidence = 0f
    )

    private companion object {
        private const val TAG = "SceneContextAnalyzer"
        private const val GENDER_SCORE_MIN = 0.36f
        private const val GENDER_MARGIN = 0.03f
        private const val WEAK_GENDER_SCORE_MIN = 0.24f
        private const val CHILD_SCORE_MIN = 0.50f
        private const val LOCATION_SCORE_MIN = 0.55f
        private const val LOCATION_MARGIN = 0.06f
        private const val OUTFIT_SCORE_MIN = 0.55f
        private const val OUTFIT_GENDER_SCORE_MIN = 0.55f
        private const val SOFT_HINT_WEIGHT = 0.65f

        private val MALE_DIRECT_HINTS = setOf(
            "man", "male", "boy", "groom", "gentleman", "beard", "mustache", "moustache", "facial hair"
        )
        private val MALE_SOFT_HINTS = setOf("suit", "blazer", "tie", "sherwani", "kurta", "waistcoat")

        private val FEMALE_DIRECT_HINTS = setOf(
            "woman", "female", "girl", "bride", "lady", "lipstick", "makeup"
        )
        private val FEMALE_SOFT_HINTS = setOf(
            "dress", "skirt", "lehenga", "saree", "jewelry", "earring", "long hair"
        )
        private val CHILD_HINTS = setOf("child", "kid", "baby", "infant", "toddler", "young")

        private val SHERWANI_HINTS = setOf("sherwani", "groom", "turban", "waistcoat")
        private val SAREE_HINTS = setOf("sari", "saree")
        private val LEHENGA_HINTS = setOf("lehenga", "long skirt", "bridal skirt")
        private val KURTA_HINTS = setOf("kurta", "tunic", "kurti")
        private val ETHNIC_HINTS = setOf("ethnic", "traditional", "indian")
        private val FORMAL_HINTS = setOf("formal", "suit", "blazer", "tie", "gown", "business")
        private val WESTERN_HINTS = setOf("western", "streetwear", "denim", "jacket", "fashion")
        private val CASUAL_HINTS = setOf("casual", "t-shirt", "jeans", "hoodie", "sneaker", "apparel", "clothing")

        private val WEDDING_STAGE_HINTS = setOf("wedding", "ceremony", "mandap", "stage", "bride", "groom")
        private val STUDIO_HINTS = setOf("studio", "backdrop", "portrait lighting")
        private val BEACH_HINTS = setOf("beach", "ocean", "sea", "coast", "shore", "sand")
        private val NATURE_HINTS = setOf("nature", "forest", "mountain", "tree", "grass", "park", "garden")
        private val URBAN_HINTS = setOf("urban", "city", "street", "building", "architecture", "downtown")
        private val INDOOR_HINTS = setOf("indoor", "room", "home", "office", "studio", "hall")
        private val OUTDOOR_HINTS = setOf("outdoor", "outside", "sky", "landscape", "street")
    }
}
