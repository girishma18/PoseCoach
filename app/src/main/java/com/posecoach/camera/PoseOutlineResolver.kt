package com.posecoach.camera

import com.posecoach.domain.model.Pose
import kotlin.math.abs

internal enum class PoseOutlineArchetype {
    FRONT_STANDING,
    SIDE_PROFILE,
    SEATED,
    STRIDE,
    LEANING,
}

internal data class NormalizedPoint(
    val x: Float,
    val y: Float,
)

internal data class PoseOutlineSpec(
    val archetype: PoseOutlineArchetype,
    val headCenter: NormalizedPoint,
    val headSize: NormalizedPoint,
    val leftShoulder: NormalizedPoint,
    val rightShoulder: NormalizedPoint,
    val leftHip: NormalizedPoint,
    val rightHip: NormalizedPoint,
    val leftElbow: NormalizedPoint,
    val rightElbow: NormalizedPoint,
    val leftHand: NormalizedPoint,
    val rightHand: NormalizedPoint,
    val leftKnee: NormalizedPoint,
    val rightKnee: NormalizedPoint,
    val leftFoot: NormalizedPoint,
    val rightFoot: NormalizedPoint,
    val torsoLean: Float,
) {
    val bodyHeight: Float
        get() = (leftFoot.y.coerceAtLeast(rightFoot.y) - headCenter.y).coerceAtLeast(0.1f)
}

internal fun resolvePoseOutlineSpec(pose: Pose): PoseOutlineSpec {
    val archetype = inferArchetype(pose)
    val seed = stableSeed(pose)

    val base = when (archetype) {
        PoseOutlineArchetype.FRONT_STANDING -> baseFrontStanding()
        PoseOutlineArchetype.SIDE_PROFILE -> baseSideProfile()
        PoseOutlineArchetype.SEATED -> baseSeated()
        PoseOutlineArchetype.STRIDE -> baseStride()
        PoseOutlineArchetype.LEANING -> baseLeaning()
    }

    return applyPoseVariation(base, seed, archetype)
}

internal fun inferArchetype(pose: Pose): PoseOutlineArchetype {
    val nameAndSteps = buildString {
        append(pose.name)
        append(' ')
        append(pose.steps.joinToString(" "))
    }.lowercase()

    if (nameAndSteps.contains("sit") || nameAndSteps.contains("seated") || nameAndSteps.contains("chair")) {
        return PoseOutlineArchetype.SEATED
    }
    if (nameAndSteps.contains("walk") || nameAndSteps.contains("stride") || nameAndSteps.contains("step forward")) {
        return PoseOutlineArchetype.STRIDE
    }
    if (nameAndSteps.contains("lean") || pose.cameraTilt?.contains("slight", ignoreCase = true) == true) {
        return PoseOutlineArchetype.LEANING
    }
    if (pose.cameraAngle.any { it.contains("profile", ignoreCase = true) || it.contains("side", ignoreCase = true) }) {
        return PoseOutlineArchetype.SIDE_PROFILE
    }

    return PoseOutlineArchetype.FRONT_STANDING
}

private fun applyPoseVariation(
    spec: PoseOutlineSpec,
    seed: Int,
    archetype: PoseOutlineArchetype,
): PoseOutlineSpec {
    val variationA = normalized(seed, salt = 11)
    val variationB = normalized(seed, salt = 23)
    val variationC = normalized(seed, salt = 37)

    val shoulderLift = lerp(-0.03f, 0.03f, variationA)
    val handSpread = lerp(-0.06f, 0.06f, variationB)
    val stanceSpread = lerp(-0.05f, 0.05f, variationC)
    val leanBias = when (archetype) {
        PoseOutlineArchetype.LEANING -> 0.12f
        PoseOutlineArchetype.SIDE_PROFILE -> 0.08f
        else -> 0f
    }
    val torsoLean = (spec.torsoLean + lerp(-0.05f, 0.05f, variationA) + leanBias).coerceIn(-0.2f, 0.2f)

    val adjusted = spec.copy(
        leftShoulder = spec.leftShoulder.dy(-shoulderLift),
        rightShoulder = spec.rightShoulder.dy(shoulderLift),
        leftHand = spec.leftHand.dx(-handSpread).dy(lerp(-0.02f, 0.03f, variationC)),
        rightHand = spec.rightHand.dx(handSpread).dy(lerp(-0.02f, 0.03f, variationB)),
        leftFoot = spec.leftFoot.dx(-stanceSpread),
        rightFoot = spec.rightFoot.dx(stanceSpread),
        torsoLean = torsoLean,
    )

    return clamp(adjusted)
}

private fun clamp(spec: PoseOutlineSpec): PoseOutlineSpec {
    fun c(point: NormalizedPoint): NormalizedPoint {
        return NormalizedPoint(
            x = point.x.coerceIn(0.1f, 0.9f),
            y = point.y.coerceIn(0.08f, 0.95f),
        )
    }

    return spec.copy(
        headCenter = c(spec.headCenter),
        headSize = NormalizedPoint(
            x = spec.headSize.x.coerceIn(0.07f, 0.14f),
            y = spec.headSize.y.coerceIn(0.08f, 0.16f),
        ),
        leftShoulder = c(spec.leftShoulder),
        rightShoulder = c(spec.rightShoulder),
        leftHip = c(spec.leftHip),
        rightHip = c(spec.rightHip),
        leftElbow = c(spec.leftElbow),
        rightElbow = c(spec.rightElbow),
        leftHand = c(spec.leftHand),
        rightHand = c(spec.rightHand),
        leftKnee = c(spec.leftKnee),
        rightKnee = c(spec.rightKnee),
        leftFoot = c(spec.leftFoot),
        rightFoot = c(spec.rightFoot),
        torsoLean = spec.torsoLean.coerceIn(-0.2f, 0.2f),
    )
}

private fun baseFrontStanding(): PoseOutlineSpec {
    return PoseOutlineSpec(
        archetype = PoseOutlineArchetype.FRONT_STANDING,
        headCenter = NormalizedPoint(0.5f, 0.24f),
        headSize = NormalizedPoint(0.095f, 0.11f),
        leftShoulder = NormalizedPoint(0.39f, 0.35f),
        rightShoulder = NormalizedPoint(0.61f, 0.35f),
        leftHip = NormalizedPoint(0.43f, 0.55f),
        rightHip = NormalizedPoint(0.57f, 0.55f),
        leftElbow = NormalizedPoint(0.34f, 0.48f),
        rightElbow = NormalizedPoint(0.66f, 0.48f),
        leftHand = NormalizedPoint(0.34f, 0.63f),
        rightHand = NormalizedPoint(0.66f, 0.63f),
        leftKnee = NormalizedPoint(0.45f, 0.74f),
        rightKnee = NormalizedPoint(0.55f, 0.74f),
        leftFoot = NormalizedPoint(0.44f, 0.9f),
        rightFoot = NormalizedPoint(0.56f, 0.9f),
        torsoLean = 0f,
    )
}

private fun baseSideProfile(): PoseOutlineSpec {
    return PoseOutlineSpec(
        archetype = PoseOutlineArchetype.SIDE_PROFILE,
        headCenter = NormalizedPoint(0.54f, 0.24f),
        headSize = NormalizedPoint(0.09f, 0.1f),
        leftShoulder = NormalizedPoint(0.47f, 0.35f),
        rightShoulder = NormalizedPoint(0.58f, 0.37f),
        leftHip = NormalizedPoint(0.48f, 0.55f),
        rightHip = NormalizedPoint(0.57f, 0.57f),
        leftElbow = NormalizedPoint(0.44f, 0.47f),
        rightElbow = NormalizedPoint(0.62f, 0.5f),
        leftHand = NormalizedPoint(0.4f, 0.62f),
        rightHand = NormalizedPoint(0.67f, 0.64f),
        leftKnee = NormalizedPoint(0.48f, 0.73f),
        rightKnee = NormalizedPoint(0.57f, 0.77f),
        leftFoot = NormalizedPoint(0.47f, 0.9f),
        rightFoot = NormalizedPoint(0.59f, 0.92f),
        torsoLean = 0.06f,
    )
}

private fun baseSeated(): PoseOutlineSpec {
    return PoseOutlineSpec(
        archetype = PoseOutlineArchetype.SEATED,
        headCenter = NormalizedPoint(0.5f, 0.26f),
        headSize = NormalizedPoint(0.1f, 0.11f),
        leftShoulder = NormalizedPoint(0.4f, 0.36f),
        rightShoulder = NormalizedPoint(0.6f, 0.36f),
        leftHip = NormalizedPoint(0.43f, 0.54f),
        rightHip = NormalizedPoint(0.57f, 0.54f),
        leftElbow = NormalizedPoint(0.36f, 0.48f),
        rightElbow = NormalizedPoint(0.64f, 0.48f),
        leftHand = NormalizedPoint(0.39f, 0.62f),
        rightHand = NormalizedPoint(0.61f, 0.62f),
        leftKnee = NormalizedPoint(0.44f, 0.67f),
        rightKnee = NormalizedPoint(0.56f, 0.67f),
        leftFoot = NormalizedPoint(0.4f, 0.8f),
        rightFoot = NormalizedPoint(0.6f, 0.8f),
        torsoLean = 0f,
    )
}

private fun baseStride(): PoseOutlineSpec {
    return PoseOutlineSpec(
        archetype = PoseOutlineArchetype.STRIDE,
        headCenter = NormalizedPoint(0.49f, 0.23f),
        headSize = NormalizedPoint(0.09f, 0.1f),
        leftShoulder = NormalizedPoint(0.38f, 0.34f),
        rightShoulder = NormalizedPoint(0.61f, 0.36f),
        leftHip = NormalizedPoint(0.42f, 0.54f),
        rightHip = NormalizedPoint(0.57f, 0.56f),
        leftElbow = NormalizedPoint(0.34f, 0.47f),
        rightElbow = NormalizedPoint(0.67f, 0.49f),
        leftHand = NormalizedPoint(0.31f, 0.62f),
        rightHand = NormalizedPoint(0.7f, 0.6f),
        leftKnee = NormalizedPoint(0.4f, 0.73f),
        rightKnee = NormalizedPoint(0.62f, 0.7f),
        leftFoot = NormalizedPoint(0.36f, 0.91f),
        rightFoot = NormalizedPoint(0.66f, 0.87f),
        torsoLean = -0.03f,
    )
}

private fun baseLeaning(): PoseOutlineSpec {
    return PoseOutlineSpec(
        archetype = PoseOutlineArchetype.LEANING,
        headCenter = NormalizedPoint(0.53f, 0.24f),
        headSize = NormalizedPoint(0.09f, 0.11f),
        leftShoulder = NormalizedPoint(0.4f, 0.34f),
        rightShoulder = NormalizedPoint(0.62f, 0.37f),
        leftHip = NormalizedPoint(0.41f, 0.55f),
        rightHip = NormalizedPoint(0.58f, 0.58f),
        leftElbow = NormalizedPoint(0.35f, 0.48f),
        rightElbow = NormalizedPoint(0.66f, 0.5f),
        leftHand = NormalizedPoint(0.34f, 0.63f),
        rightHand = NormalizedPoint(0.68f, 0.64f),
        leftKnee = NormalizedPoint(0.42f, 0.72f),
        rightKnee = NormalizedPoint(0.58f, 0.76f),
        leftFoot = NormalizedPoint(0.4f, 0.9f),
        rightFoot = NormalizedPoint(0.6f, 0.91f),
        torsoLean = 0.1f,
    )
}

private fun stableSeed(pose: Pose): Int {
    val fingerprint = buildString {
        append(pose.id)
        append('|')
        append(pose.name)
        append('|')
        append(pose.cameraAngle.joinToString(","))
        append('|')
        append(pose.style.joinToString(","))
        append('|')
        append(pose.cameraTilt.orEmpty())
        append('|')
        append(pose.steps.joinToString("|"))
    }
    return fingerprint.fold(17) { acc, ch -> acc * 31 + ch.code }
}

private fun normalized(seed: Int, salt: Int): Float {
    val mixed = seed xor (salt * 1103515245)
    val positive = abs(mixed % 10_000)
    return positive / 10_000f
}

private fun lerp(start: Float, end: Float, t: Float): Float = start + (end - start) * t

private fun NormalizedPoint.dx(value: Float): NormalizedPoint = copy(x = x + value)

private fun NormalizedPoint.dy(value: Float): NormalizedPoint = copy(y = y + value)