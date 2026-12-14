package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.VoxelSkin
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive 2.5D Voxel Character Preview with smooth idle bounce and drag-to-orbit.
 */
@Composable
fun VoxelCharacterPreview(
    skin: VoxelSkin,
    modifier: Modifier = Modifier,
    interactive: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voxel_idle")
    val idleBob by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    var yawOffset by remember { mutableFloatStateOf(0.28f) }

    val gestureModifier = if (interactive) {
        modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                yawOffset = (yawOffset + dragAmount.x * 0.01f).coerceIn(-0.85f, 0.85f)
            }
        }
    } else {
        modifier
    }

    Canvas(modifier = gestureModifier) {
        val unit = minOf(size.width, size.height) / 38f
        val cx = size.width * 0.5f
        val baseY = size.height * 0.88f + idleBob * (unit * 0.2f)
        val depthRatio = yawOffset

        // Soft shadow on pedestal
        drawOval(
            color = Color.Black.copy(alpha = 0.28f),
            topLeft = Offset(cx - unit * 7.5f, size.height * 0.86f),
            size = Size(unit * 15f, unit * 3.5f)
        )

        // Cape behind torso if present
        skin.capeComposeColor?.let { capeCol ->
            drawIsometricBox(
                centerX = cx - depthRatio * unit * 3.5f,
                bottomY = baseY - unit * 11f,
                width = unit * 7.5f,
                height = unit * 11f,
                depth = unit * 1.5f,
                depthFactor = depthRatio,
                frontColor = capeCol,
                sideColor = shade(capeCol, 0.78f),
                topColor = shade(capeCol, 1.05f)
            )
        }

        // Legs (Left & Right)
        val legW = unit * 3.8f
        val legH = unit * 10.5f
        val shoeH = unit * 3.0f
        // Left Leg
        drawIsometricBox(
            centerX = cx - legW * 0.54f,
            bottomY = baseY - shoeH,
            width = legW,
            height = legH - shoeH,
            depth = unit * 3.4f,
            depthFactor = depthRatio,
            frontColor = skin.pantsComposeColor,
            sideColor = shade(skin.pantsComposeColor, 0.78f),
            topColor = shade(skin.pantsComposeColor, 1.1f)
        )
        drawIsometricBox(
            centerX = cx - legW * 0.54f,
            bottomY = baseY,
            width = legW,
            height = shoeH,
            depth = unit * 3.4f,
            depthFactor = depthRatio,
            frontColor = skin.shoeComposeColor,
            sideColor = shade(skin.shoeComposeColor, 0.75f),
            topColor = shade(skin.shoeComposeColor, 1.1f)
        )
        // Right Leg
        drawIsometricBox(
            centerX = cx + legW * 0.54f,
            bottomY = baseY - shoeH,
            width = legW,
            height = legH - shoeH,
            depth = unit * 3.4f,
            depthFactor = depthRatio,
            frontColor = skin.pantsComposeColor,
            sideColor = shade(skin.pantsComposeColor, 0.78f),
            topColor = shade(skin.pantsComposeColor, 1.1f)
        )
        drawIsometricBox(
            centerX = cx + legW * 0.54f,
            bottomY = baseY,
            width = legW,
            height = shoeH,
            depth = unit * 3.4f,
            depthFactor = depthRatio,
            frontColor = skin.shoeComposeColor,
            sideColor = shade(skin.shoeComposeColor, 0.75f),
            topColor = shade(skin.shoeComposeColor, 1.1f)
        )

        val torsoBottom = baseY - legH
        val torsoH = unit * 11.2f
        val torsoW = unit * 8.2f

        // Arms
        val armW = unit * 3.2f
        val armH = unit * 10.6f
        val armSwing = sin(idleBob * 0.5f) * unit * 0.4f
        drawIsometricBox(
            centerX = cx - torsoW * 0.5f - armW * 0.58f,
            bottomY = torsoBottom + armSwing,
            width = armW,
            height = armH * 0.45f,
            depth = unit * 3.2f,
            depthFactor = depthRatio,
            frontColor = skin.skinComposeColor,
            sideColor = shade(skin.skinComposeColor, 0.84f),
            topColor = skin.skinComposeColor
        )
        drawIsometricBox(
            centerX = cx - torsoW * 0.5f - armW * 0.58f,
            bottomY = torsoBottom - armH * 0.45f + armSwing,
            width = armW,
            height = armH * 0.55f,
            depth = unit * 3.2f,
            depthFactor = depthRatio,
            frontColor = skin.shirtComposeColor,
            sideColor = shade(skin.shirtComposeColor, 0.8f),
            topColor = shade(skin.shirtComposeColor, 1.12f)
        )

        // Torso
        drawIsometricBox(
            centerX = cx,
            bottomY = torsoBottom,
            width = torsoW,
            height = torsoH,
            depth = unit * 3.8f,
            depthFactor = depthRatio,
            frontColor = skin.shirtComposeColor,
            sideColor = shade(skin.shirtComposeColor, 0.78f),
            topColor = shade(skin.shirtComposeColor, 1.12f)
        )
        // Chest emblem
        drawRect(
            color = skin.accentComposeColor,
            topLeft = Offset(cx - unit * 1.8f, torsoBottom - torsoH * 0.72f),
            size = Size(unit * 3.6f, unit * 2.4f)
        )

        // Right Arm
        drawIsometricBox(
            centerX = cx + torsoW * 0.5f + armW * 0.58f,
            bottomY = torsoBottom - armSwing,
            width = armW,
            height = armH * 0.45f,
            depth = unit * 3.2f,
            depthFactor = depthRatio,
            frontColor = skin.skinComposeColor,
            sideColor = shade(skin.skinComposeColor, 0.84f),
            topColor = skin.skinComposeColor
        )
        drawIsometricBox(
            centerX = cx + torsoW * 0.5f + armW * 0.58f,
            bottomY = torsoBottom - armH * 0.45f - armSwing,
            width = armW,
            height = armH * 0.55f,
            depth = unit * 3.2f,
            depthFactor = depthRatio,
            frontColor = skin.shirtComposeColor,
            sideColor = shade(skin.shirtComposeColor, 0.8f),
            topColor = shade(skin.shirtComposeColor, 1.12f)
        )

        // Head
        val headBottom = torsoBottom - torsoH
        val headSize = unit * 8.4f
        drawIsometricBox(
            centerX = cx,
            bottomY = headBottom,
            width = headSize,
            height = headSize,
            depth = unit * 6.5f,
            depthFactor = depthRatio,
            frontColor = skin.skinComposeColor,
            sideColor = if (skin.hasHood) shade(skin.shirtComposeColor, 0.85f) else shade(skin.hairComposeColor, 0.88f),
            topColor = if (skin.hasHood) skin.shirtComposeColor else skin.hairComposeColor
        )

        // Hair top fringe
        val fringeColor = if (skin.hasHood) skin.shirtComposeColor else skin.hairComposeColor
        drawRect(
            color = fringeColor,
            topLeft = Offset(cx - headSize * 0.5f, headBottom - headSize),
            size = Size(headSize, headSize * 0.24f)
        )

        // Eyes or Visor
        if (skin.hasVisor) {
            drawRect(
                color = skin.accentComposeColor,
                topLeft = Offset(cx - headSize * 0.42f, headBottom - headSize * 0.58f),
                size = Size(headSize * 0.84f, headSize * 0.22f)
            )
            drawRect(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(cx - headSize * 0.34f, headBottom - headSize * 0.54f),
                size = Size(headSize * 0.25f, headSize * 0.08f)
            )
        } else {
            val eyeW = headSize * 0.16f
            val eyeY = headBottom - headSize * 0.54f
            // Left eye
            drawRect(Color.White, Offset(cx - headSize * 0.32f, eyeY), Size(eyeW, eyeW))
            drawRect(skin.eyeComposeColor, Offset(cx - headSize * 0.24f, eyeY), Size(eyeW * 0.6f, eyeW))
            // Right eye
            drawRect(Color.White, Offset(cx + headSize * 0.16f, eyeY), Size(eyeW, eyeW))
            drawRect(skin.eyeComposeColor, Offset(cx + headSize * 0.16f, eyeY), Size(eyeW * 0.6f, eyeW))
        }

        // Crown if present
        if (skin.hasCrown) {
            val crownBaseY = headBottom - headSize
            drawRect(
                color = skin.accentComposeColor,
                topLeft = Offset(cx - headSize * 0.46f, crownBaseY - unit * 1.4f),
                size = Size(headSize * 0.92f, unit * 1.4f)
            )
            // Crown spikes
            for (offsetFactor in listOf(-0.42f, -0.08f, 0.26f)) {
                drawRect(
                    color = skin.accentComposeColor,
                    topLeft = Offset(cx + headSize * offsetFactor, crownBaseY - unit * 2.5f),
                    size = Size(headSize * 0.16f, unit * 1.2f)
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawIsometricBox(
    centerX: Float,
    bottomY: Float,
    width: Float,
    height: Float,
    depth: Float,
    depthFactor: Float,
    frontColor: Color,
    sideColor: Color,
    topColor: Color
) {
    val left = centerX - width * 0.5f
    val right = centerX + width * 0.5f
    val top = bottomY - height
    val dx = depth * depthFactor
    val dy = -depth * 0.35f

    // Top face
    val topPath = Path().apply {
        moveTo(left, top)
        lineTo(right, top)
        lineTo(right + dx, top + dy)
        lineTo(left + dx, top + dy)
        close()
    }
    drawPath(topPath, topColor)

    // Side face (right or left depending on yaw sign)
    val sidePath = Path().apply {
        if (dx >= 0f) {
            moveTo(right, top)
            lineTo(right + dx, top + dy)
            lineTo(right + dx, bottomY + dy)
            lineTo(right, bottomY)
        } else {
            moveTo(left, top)
            lineTo(left + dx, top + dy)
            lineTo(left + dx, bottomY + dy)
            lineTo(left, bottomY)
        }
        close()
    }
    drawPath(sidePath, sideColor)

    // Front face
    drawRect(
        color = frontColor,
        topLeft = Offset(left, top),
        size = Size(width, height)
    )
}

private fun shade(color: Color, factor: Float): Color {
    return Color(
        red = (color.red * factor).coerceIn(0f, 1f),
        green = (color.green * factor).coerceIn(0f, 1f),
        blue = (color.blue * factor).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}
