package com.posecoach.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.posecoach.R
import com.posecoach.domain.model.Pose

object FramingGuideOverlayTags {
    const val ROOT = "framing_overlay_root"
    const val GUIDANCE_CONTENT = "framing_overlay_guidance_content"
    const val FULL_BODY_GUIDE = "framing_overlay_full_body_guide"
    const val LIGHTING_PILL = "framing_overlay_lighting_pill"
    const val HIDE_BUTTON = "framing_overlay_hide_button"
}

private val OutlineColor = Color(0xCCFFFFFF)
private val FillColor = Color(0x40FFFFFF)

@Composable
fun FramingGuideOverlay(
    pose: Pose,
    modifier: Modifier = Modifier
) {
    var isCollapsed by remember { mutableStateOf(false) }
    var isHidden by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(0.8f) }
    val outlineSpec = remember(pose.id, pose.name, pose.steps, pose.cameraAngle, pose.style, pose.cameraTilt) {
        resolvePoseOutlineSpec(pose)
    }

    Box(
        modifier = modifier
            .testTag(FramingGuideOverlayTags.ROOT)
    ) {
        if (isHidden) {
            return@Box
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag(FramingGuideOverlayTags.GUIDANCE_CONTENT)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(0.35f, 1.5f)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(scale)
                ) {
                    drawPoseOutline(outlineSpec)
                }
            }

            if (pose.cameraDistance.equals("full_body", true)) {
                Box(modifier = Modifier.testTag(FramingGuideOverlayTags.FULL_BODY_GUIDE))
            }

            val cameraHeightHint = when (pose.cameraHeight?.lowercase()) {
                "low_angle" -> stringResource(R.string.camera_guidance_raise_camera)
                "high_angle" -> stringResource(R.string.camera_guidance_lower_camera)
                else -> null
            }

            if (cameraHeightHint != null) {
                Text(
                    text = cameraHeightHint,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 16.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(FillColor)
                        .border(1.dp, OutlineColor, RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    color = Color.White,
                    fontSize = 12.sp
                )
            }

            val lightingTip = pose.lightingTip?.trim()?.takeIf { it.isNotBlank() }?.take(40)
            if (lightingTip != null) {
                Text(
                    text = lightingTip,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp)
                        .testTag(FramingGuideOverlayTags.LIGHTING_PILL)
                        .clip(RoundedCornerShape(999.dp))
                        .background(FillColor)
                        .border(1.dp, OutlineColor, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = "Step into the outline to match the pose",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 50.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x55161616))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                color = Color.White,
                fontSize = 12.sp
            )

            IconButton(
                onClick = { isHidden = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .testTag(FramingGuideOverlayTags.HIDE_BUTTON)
            ) {
                Text(
                    text = stringResource(R.string.camera_guidance_close),
                    color = Color.White,
                    fontSize = 18.sp
                )
            }

            if (isCollapsed) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 128.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                        .background(FillColor)
                        .border(
                            width = 1.dp,
                            color = OutlineColor,
                            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        )
                        .clickable { isCollapsed = false }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.camera_guidance_expand_tab),
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 128.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(FillColor)
                        .border(1.dp, OutlineColor, RoundedCornerShape(16.dp))
                        .clickable { isCollapsed = true }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pose.steps.firstOrNull().orEmpty().ifBlank {
                            stringResource(R.string.camera_guidance_default_step)
                        },
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    pose.microTips.firstOrNull()?.takeIf { it.isNotBlank() }?.let {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(4.dp)
                                    .background(Color.White, RoundedCornerShape(50))
                            )
                            Text(
                                text = it,
                                color = Color.White,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawPoseOutline(spec: PoseOutlineSpec) {
    val mainStroke = Stroke(width = size.minDimension * 0.0085f)
    val accentStroke = Stroke(width = size.minDimension * 0.0048f)
    val primary = Color.White.copy(alpha = 0.9f)
    val secondary = Color.White.copy(alpha = 0.5f)

    fun point(p: NormalizedPoint): Offset = Offset(p.x * size.width, p.y * size.height)

    val headCenter = point(spec.headCenter)
    val headSize = Size(
        width = spec.headSize.x * size.width * 2f,
        height = spec.headSize.y * size.height * 2f,
    )
    drawOval(
        color = primary,
        topLeft = Offset(headCenter.x - (headSize.width / 2f), headCenter.y - (headSize.height / 2f)),
        size = headSize,
        style = mainStroke,
    )

    val leftShoulder = point(spec.leftShoulder)
    val rightShoulder = point(spec.rightShoulder)
    val leftHip = point(spec.leftHip)
    val rightHip = point(spec.rightHip)
    val pelvisCenter = Offset((leftHip.x + rightHip.x) / 2f, (leftHip.y + rightHip.y) / 2f)
    val neckCenter = Offset((leftShoulder.x + rightShoulder.x) / 2f, (leftShoulder.y + rightShoulder.y) / 2f)
    val torsoTarget = pelvisCenter.copy(x = pelvisCenter.x + (spec.torsoLean * size.width))

    drawLine(primary, leftShoulder, rightShoulder, strokeWidth = mainStroke.width)
    drawLine(primary, leftHip, rightHip, strokeWidth = mainStroke.width)
    drawLine(primary, neckCenter, torsoTarget, strokeWidth = mainStroke.width)

    val leftElbow = point(spec.leftElbow)
    val rightElbow = point(spec.rightElbow)
    val leftHand = point(spec.leftHand)
    val rightHand = point(spec.rightHand)

    drawLine(primary, leftShoulder, leftElbow, strokeWidth = mainStroke.width)
    drawLine(primary, leftElbow, leftHand, strokeWidth = mainStroke.width)
    drawLine(primary, rightShoulder, rightElbow, strokeWidth = mainStroke.width)
    drawLine(primary, rightElbow, rightHand, strokeWidth = mainStroke.width)

    val leftKnee = point(spec.leftKnee)
    val rightKnee = point(spec.rightKnee)
    val leftFoot = point(spec.leftFoot)
    val rightFoot = point(spec.rightFoot)

    drawLine(primary, leftHip, leftKnee, strokeWidth = mainStroke.width)
    drawLine(primary, leftKnee, leftFoot, strokeWidth = mainStroke.width)
    drawLine(primary, rightHip, rightKnee, strokeWidth = mainStroke.width)
    drawLine(primary, rightKnee, rightFoot, strokeWidth = mainStroke.width)

    drawCircle(color = secondary, radius = size.minDimension * 0.012f, center = leftHand)
    drawCircle(color = secondary, radius = size.minDimension * 0.012f, center = rightHand)

    if (spec.archetype == PoseOutlineArchetype.SIDE_PROFILE || spec.archetype == PoseOutlineArchetype.LEANING) {
        val arrowStart = neckCenter.copy(y = neckCenter.y - size.height * 0.08f)
        val arrowEnd = arrowStart.copy(x = arrowStart.x + (spec.torsoLean * size.width * 0.8f))
        drawLine(secondary, arrowStart, arrowEnd, strokeWidth = accentStroke.width)

        val wingY = size.height * 0.012f
        val wingX = size.width * 0.01f
        drawLine(
            color = secondary,
            start = arrowEnd,
            end = Offset(arrowEnd.x - wingX, arrowEnd.y - wingY),
            strokeWidth = accentStroke.width,
        )
        drawLine(
            color = secondary,
            start = arrowEnd,
            end = Offset(arrowEnd.x - wingX, arrowEnd.y + wingY),
            strokeWidth = accentStroke.width,
        )
    }
}
