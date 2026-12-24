package io.github.louis141414.wiiwicket.avatar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

@Composable
fun AvatarCanvas(
    avatar: AvatarData,
    modifier: Modifier = Modifier,
    size: Dp = Dp(300f)
) {
    Canvas(modifier = modifier.size(size)) {
        drawAvatar(avatar, size.toPx())
    }
}

private fun DrawScope.drawAvatar(avatar: AvatarData, canvasSize: Float) {
    val centerX = canvasSize / 2
    val centerY = canvasSize / 2
    
    // Draw face
    drawFace(avatar, centerX, centerY, canvasSize)
    
    // Draw hair (behind face for some styles)
    if (avatar.hairStyle != HairStyle.NONE && avatar.hairStyle != HairStyle.BALD) {
        drawHair(avatar, centerX, centerY, canvasSize)
    }
    
    // Draw eyes
    drawEyes(avatar, centerX, centerY, canvasSize)
    
    // Draw eyebrows
    if (avatar.eyebrowStyle != EyebrowStyle.NONE) {
        drawEyebrows(avatar, centerX, centerY, canvasSize)
    }
    
    // Draw nose
    drawNose(avatar, centerX, centerY, canvasSize)
    
    // Draw mouth
    drawMouth(avatar, centerX, centerY, canvasSize)
    
    // Draw facial hair
    if (avatar.facialHairStyle != FacialHairStyle.NONE) {
        drawFacialHair(avatar, centerX, centerY, canvasSize)
    }
    
    // Draw glasses
    if (avatar.glassesStyle != GlassesStyle.NONE) {
        drawGlasses(avatar, centerX, centerY, canvasSize)
    }
}

private fun DrawScope.drawFace(avatar: AvatarData, centerX: Float, centerY: Float, canvasSize: Float) {
    val faceRadius = canvasSize * 0.35f
    val faceColor = avatar.skinColor
    
    when (avatar.faceShape) {
        FaceShape.ROUND -> {
            drawCircle(
                color = faceColor,
                radius = faceRadius,
                center = Offset(centerX, centerY)
            )
        }
        FaceShape.OVAL -> {
            drawOval(
                color = faceColor,
                topLeft = Offset(centerX - faceRadius * 0.8f, centerY - faceRadius),
                size = Size(faceRadius * 1.6f, faceRadius * 2f)
            )
        }
        FaceShape.SQUARE -> {
            val cornerRadius = faceRadius * 0.3f
            drawRoundRect(
                color = faceColor,
                topLeft = Offset(centerX - faceRadius, centerY - faceRadius),
                size = Size(faceRadius * 2, faceRadius * 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
            )
        }
        FaceShape.HEART -> {
            val path = Path().apply {
                moveTo(centerX, centerY + faceRadius * 0.8f)
                cubicTo(
                    centerX - faceRadius, centerY - faceRadius * 0.5f,
                    centerX - faceRadius * 0.8f, centerY - faceRadius,
                    centerX, centerY - faceRadius * 0.6f
                )
                cubicTo(
                    centerX + faceRadius * 0.8f, centerY - faceRadius,
                    centerX + faceRadius, centerY - faceRadius * 0.5f,
                    centerX, centerY + faceRadius * 0.8f
                )
            }
            drawPath(path, faceColor)
        }
        FaceShape.DIAMOND -> {
            val path = Path().apply {
                moveTo(centerX, centerY - faceRadius)
                lineTo(centerX + faceRadius * 0.8f, centerY)
                lineTo(centerX, centerY + faceRadius)
                lineTo(centerX - faceRadius * 0.8f, centerY)
                close()
            }
            drawPath(path, faceColor)
        }
    }
}

private fun DrawScope.drawHair(avatar: AvatarData, centerX: Float, centerY: Float, canvasSize: Float) {
    val faceRadius = canvasSize * 0.35f
    val hairColor = avatar.hairColor
    
    when (avatar.hairStyle) {
        HairStyle.SHORT -> {
            drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - faceRadius, centerY - faceRadius),
                size = Size(faceRadius * 2, faceRadius * 2)
            )
        }
        HairStyle.MEDIUM -> {
            drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - faceRadius * 1.1f, centerY - faceRadius * 1.1f),
                size = Size(faceRadius * 2.2f, faceRadius * 2.2f)
            )
            // Side hair
            drawCircle(hairColor, faceRadius * 0.3f, Offset(centerX - faceRadius, centerY))
            drawCircle(hairColor, faceRadius * 0.3f, Offset(centerX + faceRadius, centerY))
        }
        HairStyle.LONG -> {
            drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - faceRadius * 1.2f, centerY - faceRadius * 1.2f),
                size = Size(faceRadius * 2.4f, faceRadius * 2.4f)
            )
            // Long side hair
            drawRoundRect(
                color = hairColor,
                topLeft = Offset(centerX - faceRadius * 1.1f, centerY - faceRadius * 0.5f),
                size = Size(faceRadius * 0.4f, faceRadius * 1.5f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(faceRadius * 0.2f, faceRadius * 0.2f)
            )
            drawRoundRect(
                color = hairColor,
                topLeft = Offset(centerX + faceRadius * 0.7f, centerY - faceRadius * 0.5f),
                size = Size(faceRadius * 0.4f, faceRadius * 1.5f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(faceRadius * 0.2f, faceRadius * 0.2f)
            )
        }
        HairStyle.CURLY -> {
            // Draw multiple circles for curly hair
            val curlRadius = faceRadius * 0.25f
            for (i in 0..4) {
                val angle = (i * 45f - 90f) * Math.PI.toFloat() / 180f
                val x = centerX + kotlin.math.cos(angle) * faceRadius * 0.8f
                val y = centerY + kotlin.math.sin(angle) * faceRadius * 0.8f - faceRadius * 0.3f
                drawCircle(hairColor, curlRadius, Offset(x, y))
            }
        }
        HairStyle.SPIKY -> {
            val path = Path().apply {
                moveTo(centerX - faceRadius, centerY - faceRadius * 0.3f)
                lineTo(centerX - faceRadius * 0.5f, centerY - faceRadius * 1.2f)
                lineTo(centerX, centerY - faceRadius * 0.8f)
                lineTo(centerX + faceRadius * 0.5f, centerY - faceRadius * 1.2f)
                lineTo(centerX + faceRadius, centerY - faceRadius * 0.3f)
                lineTo(centerX + faceRadius, centerY)
                lineTo(centerX - faceRadius, centerY)
                close()
            }
            drawPath(path, hairColor)
        }
        HairStyle.PONYTAIL -> {
            drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - faceRadius, centerY - faceRadius),
                size = Size(faceRadius * 2, faceRadius * 2)
            )
            // Ponytail
            drawCircle(hairColor, faceRadius * 0.4f, Offset(centerX + faceRadius * 1.2f, centerY - faceRadius * 0.5f))
        }
        else -> {}
    }
}

private fun DrawScope.drawEyes(avatar: AvatarData, centerX: Float, centerY: Float, canvasSize: Float) {
    val faceRadius = canvasSize * 0.35f
    val eyeOffsetX = faceRadius * 0.4f
    val eyeOffsetY = -faceRadius * 0.2f
    val eyeRadius = faceRadius * 0.15f
    val eyeColor = avatar.eyeColor
    
    val leftEyeCenter = Offset(centerX - eyeOffsetX, centerY + eyeOffsetY)
    val rightEyeCenter = Offset(centerX + eyeOffsetX, centerY + eyeOffsetY)
    
    when (avatar.eyeStyle) {
        EyeStyle.ROUND -> {
            drawCircle(eyeColor, eyeRadius, leftEyeCenter)
            drawCircle(eyeColor, eyeRadius, rightEyeCenter)
            // Pupils
            drawCircle(Color.Black, eyeRadius * 0.5f, leftEyeCenter)
            drawCircle(Color.Black, eyeRadius * 0.5f, rightEyeCenter)
        }
        EyeStyle.OVAL -> {
            drawOval(
                color = eyeColor,
                topLeft = Offset(leftEyeCenter.x - eyeRadius * 0.7f, leftEyeCenter.y - eyeRadius),
                size = Size(eyeRadius * 1.4f, eyeRadius * 2f)
            )
            drawOval(
                color = eyeColor,
                topLeft = Offset(rightEyeCenter.x - eyeRadius * 0.7f, rightEyeCenter.y - eyeRadius),
                size = Size(eyeRadius * 1.4f, eyeRadius * 2f)
            )
        }
        EyeStyle.HAPPY -> {
            // Happy closed eyes (arcs)
            drawArc(
                color = Color.Black,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(leftEyeCenter.x - eyeRadius, leftEyeCenter.y - eyeRadius * 0.5f),
                size = Size(eyeRadius * 2, eyeRadius),
                style = Stroke(width = eyeRadius * 0.3f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color.Black,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(rightEyeCenter.x - eyeRadius, rightEyeCenter.y - eyeRadius * 0.5f),
                size = Size(eyeRadius * 2, eyeRadius),
                style = Stroke(width = eyeRadius * 0.3f, cap = StrokeCap.Round)
            )
        }
        EyeStyle.ANGRY -> {
            drawCircle(eyeColor, eyeRadius, leftEyeCenter)
            drawCircle(eyeColor, eyeRadius, rightEyeCenter)
            drawCircle(Color.Black, eyeRadius * 0.5f, leftEyeCenter)
            drawCircle(Color.Black, eyeRadius * 0.5f, rightEyeCenter)
            // Angry eyebrows
            drawLine(
                color = Color.Black,
                start = Offset(leftEyeCenter.x - eyeRadius, leftEyeCenter.y - eyeRadius * 1.5f),
                end = Offset(leftEyeCenter.x + eyeRadius, leftEyeCenter.y - eyeRadius * 0.5f),
                strokeWidth = eyeRadius * 0.3f
            )
            drawLine(
                color = Color.Black,
                start = Offset(rightEyeCenter.x - eyeRadius, rightEyeCenter.y - eyeRadius * 0.5f),
                end = Offset(rightEyeCenter.x + eyeRadius, rightEyeCenter.y - eyeRadius * 1.5f),
                strokeWidth = eyeRadius * 0.3f
            )
        }
        EyeStyle.SAD -> {
            drawCircle(eyeColor, eyeRadius, leftEyeCenter)
            drawCircle(eyeColor, eyeRadius, rightEyeCenter)
            drawCircle(Color.Black, eyeRadius * 0.5f, leftEyeCenter)
            drawCircle(Color.Black, eyeRadius * 0.5f, rightEyeCenter)
            // Sad eyebrows
            drawLine(
                color = Color.Black,
                start = Offset(leftEyeCenter.x - eyeRadius, leftEyeCenter.y - eyeRadius * 0.5f),
                end = Offset(leftEyeCenter.x + eyeRadius, leftEyeCenter.y - eyeRadius * 1.5f),
                strokeWidth = eyeRadius * 0.3f
            )
            drawLine(
                color = Color.Black,
                start = Offset(rightEyeCenter.x - eyeRadius, rightEyeCenter.y - eyeRadius * 1.5f),
                end = Offset(rightEyeCenter.x + eyeRadius, rightEyeCenter.y - eyeRadius * 0.5f),
                strokeWidth = eyeRadius * 0.3f
            )
        }
        EyeStyle.SURPRISED -> {
            drawCircle(Color.White, eyeRadius * 1.2f, leftEyeCenter)
            drawCircle(Color.White, eyeRadius * 1.2f, rightEyeCenter)
            drawCircle(eyeColor, eyeRadius * 0.8f, leftEyeCenter)
            drawCircle(eyeColor, eyeRadius * 0.8f, rightEyeCenter)
            drawCircle(Color.Black, eyeRadius * 0.4f, leftEyeCenter)
            drawCircle(Color.Black, eyeRadius * 0.4f, rightEyeCenter)
        }
    }
}

private fun DrawScope.drawEyebrows(avatar: AvatarData, centerX: Float, centerY: Float, canvasSize: Float) {
    val faceRadius = canvasSize * 0.35f
    val eyeOffsetX = faceRadius * 0.4f
    val eyeOffsetY = -faceRadius * 0.2f
    val eyebrowOffsetY = eyeOffsetY - faceRadius * 0.25f
    val eyebrowColor = avatar.hairColor
    val eyebrowWidth = when (avatar.eyebrowStyle) {
        EyebrowStyle.THIN -> faceRadius * 0.05f
        EyebrowStyle.THICK -> faceRadius * 0.1f
        else -> faceRadius * 0.07f
    }
    
    val leftEyebrowStart = Offset(centerX - eyeOffsetX - faceRadius * 0.15f, centerY + eyebrowOffsetY)
    val leftEyebrowEnd = Offset(centerX - eyeOffsetX + faceRadius * 0.15f, centerY + eyebrowOffsetY)
    val rightEyebrowStart = Offset(centerX + eyeOffsetX - faceRadius * 0.15f, centerY + eyebrowOffsetY)
    val rightEyebrowEnd = Offset(centerX + eyeOffsetX + faceRadius * 0.15f, centerY + eyebrowOffsetY)
    
    when (avatar.eyebrowStyle) {
        EyebrowStyle.ARCHED -> {
            drawLine(eyebrowColor, leftEyebrowStart, leftEyebrowEnd, eyebrowWidth, StrokeCap.Round)
            drawLine(eyebrowColor, rightEyebrowStart, rightEyebrowEnd, eyebrowWidth, StrokeCap.Round)
        }
        EyebrowStyle.ANGRY -> {
            drawLine(
                eyebrowColor,
                Offset(leftEyebrowStart.x, leftEyebrowStart.y + eyebrowWidth),
                Offset(leftEyebrowEnd.x, leftEyebrowEnd.y - eyebrowWidth),
                eyebrowWidth, StrokeCap.Round
            )
            drawLine(
                eyebrowColor,
                Offset(rightEyebrowStart.x, rightEyebrowStart.y - eyebrowWidth),
                Offset(rightEyebrowEnd.x, rightEyebrowEnd.y + eyebrowWidth),
                eyebrowWidth, StrokeCap.Round
            )
        }
        else -> {
            drawLine(eyebrowColor, leftEyebrowStart, leftEyebrowEnd, eyebrowWidth, StrokeCap.Round)
            drawLine(eyebrowColor, rightEyebrowStart, rightEyebrowEnd, eyebrowWidth, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawNose(avatar: AvatarData, centerX: Float, centerY: Float, canvasSize: Float) {
    val faceRadius = canvasSize * 0.35f
    val noseY = centerY + faceRadius * 0.1f
    val noseRadius = faceRadius * 0.08f
    
    drawCircle(
        color = avatar.skinColor.copy(alpha = 0.7f),
        radius = noseRadius,
        center = Offset(centerX, noseY)
    )
}

private fun DrawScope.drawMouth(avatar: AvatarData, centerX: Float, centerY: Float, canvasSize: Float) {
    val faceRadius = canvasSize * 0.35f
    val mouthY = centerY + faceRadius * 0.35f
    val mouthWidth = faceRadius * 0.4f
    val mouthColor = Color(0xFF8B0000)
    
    when (avatar.mouthStyle) {
        MouthStyle.SMILE -> {
            drawArc(
                color = mouthColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(centerX - mouthWidth / 2, mouthY - mouthWidth / 4),
                size = Size(mouthWidth, mouthWidth / 2),
                style = Stroke(width = faceRadius * 0.05f, cap = StrokeCap.Round)
            )
        }
        MouthStyle.NEUTRAL -> {
            drawLine(
                color = mouthColor,
                start = Offset(centerX - mouthWidth / 2, mouthY),
                end = Offset(centerX + mouthWidth / 2, mouthY),
                strokeWidth = faceRadius * 0.05f,
                cap = StrokeCap.Round
            )
        }
        MouthStyle.SAD -> {
            drawArc(
                color = mouthColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(centerX - mouthWidth / 2, mouthY),
                size = Size(mouthWidth, mouthWidth / 2),
                style = Stroke(width = faceRadius * 0.05f, cap = StrokeCap.Round)
            )
        }
        MouthStyle.SURPRISED -> {
            drawCircle(
                color = mouthColor,
                radius = faceRadius * 0.1f,
                center = Offset(centerX, mouthY)
            )
        }
        MouthStyle.GRIN -> {
            drawArc(
                color = mouthColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - mouthWidth / 2, mouthY - mouthWidth / 4),
                size = Size(mouthWidth, mouthWidth / 2)
            )
            drawArc(
                color = Color.White,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(centerX - mouthWidth / 2 + faceRadius * 0.05f, mouthY - mouthWidth / 4 + faceRadius * 0.05f),
                size = Size(mouthWidth - faceRadius * 0.1f, mouthWidth / 2 - faceRadius * 0.1f)
            )
        }
        MouthStyle.FROWN -> {
            drawArc(
                color = mouthColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(centerX - mouthWidth / 2, mouthY + mouthWidth / 4),
                size = Size(mouthWidth, mouthWidth / 2),
                style = Stroke(width = faceRadius * 0.05f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawFacialHair(avatar: AvatarData, centerX: Float, centerY: Float, canvasSize: Float) {
    val faceRadius = canvasSize * 0.35f
    val hairColor = avatar.hairColor
    
    when (avatar.facialHairStyle) {
        FacialHairStyle.MUSTACHE -> {
            val mustacheY = centerY + faceRadius * 0.25f
            drawRoundRect(
                color = hairColor,
                topLeft = Offset(centerX - faceRadius * 0.2f, mustacheY),
                size = Size(faceRadius * 0.4f, faceRadius * 0.08f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(faceRadius * 0.04f, faceRadius * 0.04f)
            )
        }
        FacialHairStyle.BEARD -> {
            val path = Path().apply {
                moveTo(centerX - faceRadius * 0.8f, centerY + faceRadius * 0.2f)
                quadraticBezierTo(
                    centerX, centerY + faceRadius * 1.2f,
                    centerX + faceRadius * 0.8f, centerY + faceRadius * 0.2f
                )
                lineTo(centerX + faceRadius * 0.6f, centerY + faceRadius * 0.1f)
                quadraticBezierTo(
                    centerX, centerY + faceRadius * 0.9f,
                    centerX - faceRadius * 0.6f, centerY + faceRadius * 0.1f
                )
                close()
            }
            drawPath(path, hairColor.copy(alpha = 0.8f))
        }
        FacialHairStyle.GOATEE -> {
            drawCircle(
                color = hairColor,
                radius = faceRadius * 0.15f,
                center = Offset(centerX, centerY + faceRadius * 0.5f)
            )
        }
        FacialHairStyle.STUBBLE -> {
            // Semi-transparent overlay on lower face
            drawCircle(
                color = hairColor.copy(alpha = 0.3f),
                radius = faceRadius * 0.9f,
                center = Offset(centerX, centerY + faceRadius * 0.3f)
            )
        }
        else -> {}
    }
}

private fun DrawScope.drawGlasses(avatar: AvatarData, centerX: Float, centerY: Float, canvasSize: Float) {
    val faceRadius = canvasSize * 0.35f
    val eyeOffsetX = faceRadius * 0.4f
    val eyeOffsetY = -faceRadius * 0.2f
    val lensRadius = faceRadius * 0.25f
    val frameColor = Color.Black
    
    val leftLensCenter = Offset(centerX - eyeOffsetX, centerY + eyeOffsetY)
    val rightLensCenter = Offset(centerX + eyeOffsetX, centerY + eyeOffsetY)
    
    when (avatar.glassesStyle) {
        GlassesStyle.ROUND -> {
            drawCircle(
                color = frameColor,
                radius = lensRadius,
                center = leftLensCenter,
                style = Stroke(width = faceRadius * 0.03f)
            )
            drawCircle(
                color = frameColor,
                radius = lensRadius,
                center = rightLensCenter,
                style = Stroke(width = faceRadius * 0.03f)
            )
            // Bridge
            drawLine(
                color = frameColor,
                start = Offset(leftLensCenter.x + lensRadius, leftLensCenter.y),
                end = Offset(rightLensCenter.x - lensRadius, rightLensCenter.y),
                strokeWidth = faceRadius * 0.03f
            )
        }
        GlassesStyle.SQUARE -> {
            drawRect(
                color = frameColor,
                topLeft = Offset(leftLensCenter.x - lensRadius, leftLensCenter.y - lensRadius),
                size = Size(lensRadius * 2, lensRadius * 2),
                style = Stroke(width = faceRadius * 0.03f)
            )
            drawRect(
                color = frameColor,
                topLeft = Offset(rightLensCenter.x - lensRadius, rightLensCenter.y - lensRadius),
                size = Size(lensRadius * 2, lensRadius * 2),
                style = Stroke(width = faceRadius * 0.03f)
            )
            drawLine(
                color = frameColor,
                start = Offset(leftLensCenter.x + lensRadius, leftLensCenter.y),
                end = Offset(rightLensCenter.x - lensRadius, rightLensCenter.y),
                strokeWidth = faceRadius * 0.03f
            )
        }
        GlassesStyle.SUNGLASSES -> {
            drawCircle(
                color = Color.Black,
                radius = lensRadius,
                center = leftLensCenter
            )
            drawCircle(
                color = Color.Black,
                radius = lensRadius,
                center = rightLensCenter
            )
            drawLine(
                color = Color.Black,
                start = Offset(leftLensCenter.x + lensRadius, leftLensCenter.y),
                end = Offset(rightLensCenter.x - lensRadius, rightLensCenter.y),
                strokeWidth = faceRadius * 0.05f
            )
        }
        GlassesStyle.READING -> {
            drawCircle(
                color = frameColor,
                radius = lensRadius,
                center = leftLensCenter,
                style = Stroke(width = faceRadius * 0.02f)
            )
            drawCircle(
                color = frameColor,
                radius = lensRadius,
                center = rightLensCenter,
                style = Stroke(width = faceRadius * 0.02f)
            )
            drawLine(
                color = frameColor,
                start = Offset(leftLensCenter.x + lensRadius, leftLensCenter.y),
                end = Offset(rightLensCenter.x - lensRadius, rightLensCenter.y),
                strokeWidth = faceRadius * 0.02f
            )
        }
        else -> {}
    }
}
