package com.maros.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maros.launcher.model.BuiltInApp
import com.maros.launcher.model.IconStyle
import com.maros.launcher.model.InstalledApp
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BuiltInAppIcon(
    app: BuiltInApp,
    style: IconStyle,
    accent: Color,
    size: Dp = 58.dp,
    currentTime: LocalTime = LocalTime.now()
) {
    val corner = size * 0.245f
    val shape = RoundedCornerShape(corner)

    val gradientColors: List<Color> = when (style) {
        IconStyle.MONO -> listOf(Color(0xFF1F2733), Color(0xFF10151E))
        IconStyle.MAR_GLASS -> when (app) {
            BuiltInApp.SETTINGS -> listOf(Color(0xFF5D6A7D), Color(0xFF28303E))
            BuiltInApp.CALCULATOR -> listOf(Color(0xFF2A313D), Color(0xFF151921))
            BuiltInApp.NOTES -> listOf(Color(0xFFF5B841), Color(0xFFD9821E))
            BuiltInApp.CLOCK -> listOf(Color(0xFF1D2430), Color(0xFF0E1219))
            BuiltInApp.MESSAGES -> listOf(Color(0xFF20C997), Color(0xFF0D9488))
            BuiltInApp.SAFARI -> listOf(Color(0xFF3FA4FF), Color(0xFF1C64D8))
            BuiltInApp.CAMERA -> listOf(Color(0xFF475569), Color(0xFF1E293B))
        }
        IconStyle.VIBRANT -> when (app) {
            BuiltInApp.SETTINGS -> listOf(Color(0xFF8E99A8), Color(0xFF4B5563))
            BuiltInApp.CALCULATOR -> listOf(Color(0xFFFB923C), Color(0xFFEA580C))
            BuiltInApp.NOTES -> listOf(Color(0xFFFDE047), Color(0xFFEAB308))
            BuiltInApp.CLOCK -> listOf(Color(0xFF111827), Color(0xFF030712))
            BuiltInApp.MESSAGES -> listOf(Color(0xFF4ADE80), Color(0xFF16A34A))
            BuiltInApp.SAFARI -> listOf(Color(0xFF38BDF8), Color(0xFF2563EB))
            BuiltInApp.CAMERA -> listOf(Color(0xFF94A3B8), Color(0xFF334155))
        }
    }

    val borderColor = if (style == IconStyle.MONO) accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.28f)
    val fgColor = when {
        style == IconStyle.MONO -> Color(0xFFF1F5F9)
        app == BuiltInApp.NOTES && style == IconStyle.VIBRANT -> Color(0xFF1F2937)
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .size(size)
            .shadow(elevation = 6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(Brush.linearGradient(gradientColors, start = Offset.Zero, end = Offset(120f, 160f)))
            .border(width = 0.75.dp, color = borderColor, shape = shape),
        contentAlignment = Alignment.Center
    ) {
        // Subtle specular sheen across top edge for Mar Glass depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                    startY = 0f,
                    endY = this.size.height * 0.46f
                )
            )
        }

        when (app) {
            BuiltInApp.CLOCK -> LiveClockIconFace(
                time = currentTime,
                accent = if (style == IconStyle.MONO) accent else Color(0xFFF59E0B),
                size = size
            )
            BuiltInApp.CALCULATOR -> CalculatorIconArt(
                accent = if (style == IconStyle.VIBRANT) Color.White else accent,
                mono = style == IconStyle.MONO,
                size = size
            )
            BuiltInApp.SAFARI -> CompassIconArt(
                tint = fgColor,
                needleColor = if (style == IconStyle.MONO) accent else Color(0xFFF43F5E),
                size = size
            )
            BuiltInApp.CAMERA -> CameraIconArt(
                tint = fgColor,
                lensAccent = accent,
                size = size
            )
            BuiltInApp.NOTES -> NotesIconArt(
                headerTint = if (style == IconStyle.MONO) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.92f),
                lineTint = fgColor.copy(alpha = 0.88f),
                size = size
            )
            BuiltInApp.SETTINGS -> Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = app.label,
                tint = if (style == IconStyle.MONO) accent else fgColor,
                modifier = Modifier.size(size * 0.56f)
            )
            BuiltInApp.MESSAGES -> Icon(
                imageVector = Icons.Rounded.ChatBubble,
                contentDescription = app.label,
                tint = if (style == IconStyle.MONO) accent else fgColor,
                modifier = Modifier.size(size * 0.50f)
            )
        }
    }
}

@Composable
private fun LiveClockIconFace(time: LocalTime, accent: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size * 0.78f)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f
        drawCircle(color = Color.White, radius = radius)

        // Subtle hour ticks
        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val inner = radius * if (i % 3 == 0) 0.74f else 0.82f
            val outer = radius * 0.92f
            drawLine(
                color = if (i % 3 == 0) Color(0xFF0F172A) else Color(0xFF64748B),
                start = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat()),
                end = Offset(center.x + (cos(angle) * outer).toFloat(), center.y + (sin(angle) * outer).toFloat()),
                strokeWidth = if (i % 3 == 0) 2.2f else 1.3f,
                cap = StrokeCap.Round
            )
        }

        val hAngle = (((time.hour % 12) + time.minute / 60.0) * 30.0 - 90.0) * PI / 180.0
        val mAngle = ((time.minute + time.second / 60.0) * 6.0 - 90.0) * PI / 180.0
        val sAngle = (time.second * 6.0 - 90.0) * PI / 180.0

        drawLine(
            color = Color(0xFF0F172A),
            start = center,
            end = Offset(center.x + (cos(hAngle) * radius * 0.48f).toFloat(), center.y + (sin(hAngle) * radius * 0.48f).toFloat()),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF1E293B),
            start = center,
            end = Offset(center.x + (cos(mAngle) * radius * 0.70f).toFloat(), center.y + (sin(mAngle) * radius * 0.70f).toFloat()),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = accent,
            start = center,
            end = Offset(center.x + (cos(sAngle) * radius * 0.76f).toFloat(), center.y + (sin(sAngle) * radius * 0.76f).toFloat()),
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )
        drawCircle(color = accent, radius = radius * 0.08f, center = center)
    }
}

@Composable
private fun CalculatorIconArt(accent: Color, mono: Boolean, size: Dp) {
    Canvas(modifier = Modifier.size(size * 0.62f)) {
        val w = this.size.width
        val h = this.size.height
        val pad = w * 0.08f
        val cellW = (w - pad * 3) / 2f
        val cellH = (h - pad * 3) / 2f
        val r = CornerRadius(cellW * 0.28f)

        val tileColor = Color.White.copy(alpha = if (mono) 0.14f else 0.18f)
        drawRoundRect(tileColor, Offset(pad, pad), Size(cellW, cellH), r)
        drawRoundRect(tileColor, Offset(pad * 2 + cellW, pad), Size(cellW, cellH), r)
        drawRoundRect(tileColor, Offset(pad, pad * 2 + cellH), Size(cellW, cellH), r)
        drawRoundRect(accent.copy(alpha = if (mono) 0.9f else 0.95f), Offset(pad * 2 + cellW, pad * 2 + cellH), Size(cellW, cellH), r)

        val stroke = 2.4f
        val glyph = Color.White
        // Plus top-left
        val c1 = Offset(pad + cellW / 2, pad + cellH / 2)
        drawLine(glyph, Offset(c1.x - 6f, c1.y), Offset(c1.x + 6f, c1.y), stroke, StrokeCap.Round)
        drawLine(glyph, Offset(c1.x, c1.y - 6f), Offset(c1.x, c1.y + 6f), stroke, StrokeCap.Round)
        // Minus top-right
        val c2 = Offset(pad * 2 + cellW * 1.5f, pad + cellH / 2)
        drawLine(glyph, Offset(c2.x - 6f, c2.y), Offset(c2.x + 6f, c2.y), stroke, StrokeCap.Round)
        // Multiply bottom-left
        val c3 = Offset(pad + cellW / 2, pad * 2 + cellH * 1.5f)
        drawLine(glyph, Offset(c3.x - 5f, c3.y - 5f), Offset(c3.x + 5f, c3.y + 5f), stroke, StrokeCap.Round)
        drawLine(glyph, Offset(c3.x + 5f, c3.y - 5f), Offset(c3.x - 5f, c3.y + 5f), stroke, StrokeCap.Round)
        // Equals bottom-right
        val c4 = Offset(pad * 2 + cellW * 1.5f, pad * 2 + cellH * 1.5f)
        val eqColor = Color(0xFF0F172A)
        drawLine(eqColor, Offset(c4.x - 6f, c4.y - 3f), Offset(c4.x + 6f, c4.y - 3f), stroke, StrokeCap.Round)
        drawLine(eqColor, Offset(c4.x - 6f, c4.y + 3f), Offset(c4.x + 6f, c4.y + 3f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun CompassIconArt(tint: Color, needleColor: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size * 0.72f)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension / 2f
        drawCircle(color = tint.copy(alpha = 0.22f), radius = r, style = Stroke(width = 2.2f))
        for (i in 0 until 24) {
            val a = i * 15.0 * PI / 180.0
            val inner = if (i % 6 == 0) r * 0.70f else r * 0.82f
            drawLine(
                color = tint.copy(alpha = if (i % 6 == 0) 0.9f else 0.45f),
                start = Offset(c.x + (cos(a) * inner).toFloat(), c.y + (sin(a) * inner).toFloat()),
                end = Offset(c.x + (cos(a) * r * 0.92f).toFloat(), c.y + (sin(a) * r * 0.92f).toFloat()),
                strokeWidth = if (i % 6 == 0) 2f else 1.2f,
                cap = StrokeCap.Round
            )
        }
        // Angled needle
        val dir = -45.0 * PI / 180.0
        val perp = dir + PI / 2.0
        val tipN = Offset(c.x + (cos(dir) * r * 0.70f).toFloat(), c.y + (sin(dir) * r * 0.70f).toFloat())
        val tipS = Offset(c.x - (cos(dir) * r * 0.70f).toFloat(), c.y - (sin(dir) * r * 0.70f).toFloat())
        val left = Offset(c.x + (cos(perp) * r * 0.16f).toFloat(), c.y + (sin(perp) * r * 0.16f).toFloat())
        val right = Offset(c.x - (cos(perp) * r * 0.16f).toFloat(), c.y - (sin(perp) * r * 0.16f).toFloat())

        val north = androidx.compose.ui.graphics.Path().apply {
            moveTo(tipN.x, tipN.y); lineTo(left.x, left.y); lineTo(right.x, right.y); close()
        }
        val south = androidx.compose.ui.graphics.Path().apply {
            moveTo(tipS.x, tipS.y); lineTo(left.x, left.y); lineTo(right.x, right.y); close()
        }
        drawPath(north, needleColor)
        drawPath(south, tint)
        drawCircle(color = Color.White, radius = r * 0.08f, center = c)
    }
}

@Composable
private fun CameraIconArt(tint: Color, lensAccent: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size * 0.66f)) {
        val w = this.size.width
        val h = this.size.height
        // Top prism bump
        drawRoundRect(
            color = tint.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.30f, h * 0.14f),
            size = Size(w * 0.40f, h * 0.22f),
            cornerRadius = CornerRadius(6f)
        )
        // Body
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.04f, h * 0.24f),
            size = Size(w * 0.92f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.14f)
        )
        val lensCenter = Offset(w * 0.50f, h * 0.55f)
        drawCircle(color = Color(0xFF0F172A), radius = h * 0.22f, center = lensCenter)
        drawCircle(color = lensAccent.copy(alpha = 0.85f), radius = h * 0.13f, center = lensCenter, style = Stroke(width = 3f))
        drawCircle(color = Color.White.copy(alpha = 0.75f), radius = h * 0.045f, center = Offset(lensCenter.x - 4f, lensCenter.y - 4f))
        // Flash dot
        drawCircle(color = Color(0xFFF59E0B), radius = h * 0.045f, center = Offset(w * 0.82f, h * 0.36f))
    }
}

@Composable
private fun NotesIconArt(headerTint: Color, lineTint: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size * 0.62f)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = headerTint,
            topLeft = Offset(0f, h * 0.04f),
            size = Size(w, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.14f)
        )
        listOf(0.42f, 0.60f, 0.78f).forEachIndexed { i, yFrac ->
            val endX = if (i == 2) w * 0.64f else w * 0.92f
            drawLine(
                color = lineTint,
                start = Offset(w * 0.08f, h * yFrac),
                end = Offset(endX, h * yFrac),
                strokeWidth = 4.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun InstalledAppIcon(
    app: InstalledApp,
    style: IconStyle,
    accent: Color,
    size: Dp = 58.dp
) {
    val shape = RoundedCornerShape(size * 0.245f)
    val imageBitmap = remember(app.key, app.icon) { app.icon?.asImageBitmap() }

    Box(
        modifier = Modifier
            .size(size)
            .shadow(elevation = 4.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                if (style == IconStyle.MONO) Color(0xFF1A2230) else Color.White.copy(alpha = 0.92f)
            )
            .border(
                width = 0.65.dp,
                color = if (style == IconStyle.MONO) accent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.35f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                alpha = if (style == IconStyle.MONO) 0.82f else 1f,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (style == IconStyle.VIBRANT) 0.dp else 2.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Explore,
                contentDescription = app.label,
                tint = accent,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}
