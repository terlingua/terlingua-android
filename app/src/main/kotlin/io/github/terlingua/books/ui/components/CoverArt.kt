package io.github.terlingua.books.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Deterministic parameters of a procedural cover; the same slug always yields the same artwork. */
@Immutable
data class CoverDesign(
    val motif: Motif,
    val role: Int,
    val hueShift: Float,
    val density: Float,
    val phase: Float,
    val focus: Offset,
) {
    enum class Motif { Meridians, Waves, Isometric, Contours, Dots, Strata }

    companion object {
        const val ROLES = 3
        private val HUE_SHIFTS = floatArrayOf(-48f, -24f, 0f, 24f, 48f, 96f, 150f)

        fun of(slug: String): CoverDesign {
            var state = slug.fold(-0x340d631b7bdddcdbL) { h, c -> (h xor c.code.toLong()) * 0x100000001b3L }
            fun next(): Long {
                state += -0x61c8864680b583ebL
                var z = state
                z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
                z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
                return z xor (z ushr 31)
            }

            fun pick(bound: Int): Int = ((next() ushr 1) % bound).toInt()
            fun unit(): Float = pick(10_000) / 10_000f
            return CoverDesign(
                motif = Motif.entries[pick(Motif.entries.size)],
                role = pick(ROLES),
                hueShift = HUE_SHIFTS[pick(HUE_SHIFTS.size)],
                density = unit(),
                phase = unit(),
                focus = Offset(0.55f + 0.35f * unit(), 0.15f + 0.45f * unit()),
            )
        }
    }
}

private val StopWords = setOf("a", "an", "and", "for", "from", "how", "in", "it", "of", "on", "or", "the", "to", "what", "with", "without")
private val Word = Regex("""[\p{L}\p{N}]+""")

/** Up to three characters standing for a title: a leading acronym, or the initials of its first significant words. */
fun monogram(title: String): String {
    val words = Word.findAll(title.substringBefore(':').ifBlank { title }).map { it.value }.toList()
    val significant = words.filter { it.first().isLetter() && it.lowercase() !in StopWords }.ifEmpty { words }
    val lead = significant.firstOrNull() ?: return "?"
    return when {
        lead.length in 2..3 && lead.all { it.isUpperCase() } -> lead
        significant.size == 1 -> lead.take(2).replaceFirstChar(Char::uppercaseChar)
        else -> significant.take(2).joinToString("") { it.first().uppercase() }
    }
}

@Immutable
data class CoverColors(val deep: Color, val bright: Color, val ink: Color) {
    val monogram: Color get() = lerp(deep, if (ink == Color.White) Color.Black else Color.White, 0.35f)
}

/** Keeps the theme's saturation and lightness while rotating hue, so covers vary without clashing. */
fun coverColors(design: CoverDesign, role: Color, container: Color): CoverColors {
    val base = if (role.luminance() <= container.luminance()) role else container
    val deep = base.rotateHue(design.hueShift)
    val ink = if (deep.luminance() > 0.36f) Color.Black else Color.White
    return CoverColors(deep, lerp(base.rotateHue(design.hueShift + 34f), ink, 0.16f), ink)
}

private fun Color.rotateHue(degrees: Float): Color {
    val high = max(red, max(green, blue))
    val low = min(red, min(green, blue))
    val chroma = high - low
    val lightness = (high + low) / 2
    if (chroma < 0.001f) return this
    val saturation = chroma / (1 - abs(2 * lightness - 1))
    val hue = 60 * when (high) {
        red -> ((green - blue) / chroma).mod(6f)
        green -> (blue - red) / chroma + 2
        else -> (red - green) / chroma + 4
    }
    return Color.hsl((hue + degrees).mod(360f), saturation.coerceIn(0.28f, 0.66f), lightness.coerceIn(0f, 1f))
}

fun DrawScope.drawCover(design: CoverDesign, colors: CoverColors) {
    drawRect(Brush.linearGradient(listOf(colors.deep, colors.bright), Offset.Zero, Offset(size.width, size.height)))
    val focus = Offset(size.width * design.focus.x, size.height * design.focus.y)
    drawRect(Brush.radialGradient(listOf(colors.ink.copy(alpha = 0.22f), Color.Transparent), focus, max(size.width, size.height) * 0.7f))
    clipRect {
        when (design.motif) {
            CoverDesign.Motif.Meridians -> meridians(design, colors.ink, focus)
            CoverDesign.Motif.Waves -> waves(design, colors.ink)
            CoverDesign.Motif.Isometric -> isometric(design, colors.ink)
            CoverDesign.Motif.Contours -> contours(design, colors.ink, focus)
            CoverDesign.Motif.Dots -> dots(design, colors.ink, focus)
            CoverDesign.Motif.Strata -> strata(design, colors.ink)
        }
    }
}

private val DrawScope.hairline: Float get() = max(1f, size.minDimension * 0.011f)

private fun DrawScope.meridians(design: CoverDesign, ink: Color, center: Offset) {
    val radius = size.minDimension * (0.62f + 0.22f * design.density)
    val stroke = Stroke(hairline)
    drawCircle(ink.copy(alpha = 0.10f), radius, center)
    drawCircle(ink.copy(alpha = 0.55f), radius, center, style = stroke)
    val count = 4
    for (i in 0 until count) {
        val width = radius * sin(((i + 0.35f + 0.5f * design.phase) / count) * PI / 2).toFloat()
        drawOval(ink.copy(alpha = 0.38f), Offset(center.x - width, center.y - radius), Size(width * 2, radius * 2), style = stroke)
    }
    for (i in -3..3) {
        val dy = radius * i / 4f
        val half = sqrt(radius * radius - dy * dy)
        drawLine(ink.copy(alpha = if (i == 0) 0.55f else 0.28f), Offset(center.x - half, center.y + dy), Offset(center.x + half, center.y + dy), hairline)
    }
}

private fun DrawScope.waves(design: CoverDesign, ink: Color) {
    val layers = 5
    for (layer in 0 until layers) {
        val base = size.height * (0.30f + 0.15f * layer)
        val amplitude = size.height * (0.10f - 0.012f * layer)
        val cycles = 1.1f + design.density + 0.22f * layer
        val shift = (design.phase + layer * 0.21f) * 2 * PI
        val path = Path()
        path.moveTo(0f, size.height)
        for (step in 0..48) {
            val x = size.width * step / 48f
            path.lineTo(x, base + amplitude * sin(cycles * 2 * PI * step / 48 + shift).toFloat())
        }
        path.lineTo(size.width, size.height)
        path.close()
        drawPath(path, ink.copy(alpha = 0.09f + 0.02f * layer))
    }
}

private fun DrawScope.isometric(design: CoverDesign, ink: Color) {
    val edge = size.minDimension * (0.20f + 0.10f * design.density)
    val dx = edge * cos(PI / 6).toFloat()
    val dy = edge / 2
    val columns = (size.width / dx).toInt() + 2
    val rows = (size.height / (edge * 1.5f)).toInt() + 2
    val seed = (design.phase * 97).toInt()
    for (row in -1..rows) {
        for (column in -1..columns) {
            if ((column + row).mod(2) != 0) continue
            val x = column * dx
            val y = row * edge * 1.5f
            val lift = (column * 7 + row * 13 + seed).mod(5)
            face(x, y, dx, -dy, 0f, -edge, -dx, -dy, ink.copy(alpha = 0.05f + 0.045f * lift))
            face(x, y, dx, -dy, dx, dy, 0f, edge, ink.copy(alpha = 0.03f + 0.018f * lift))
            face(x, y, -dx, -dy, -dx, dy, 0f, edge, ink.copy(alpha = 0.11f))
        }
    }
}

private fun DrawScope.face(x: Float, y: Float, ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float, color: Color) {
    val path = Path()
    path.moveTo(x, y)
    path.lineTo(x + ax, y + ay)
    path.lineTo(x + bx, y + by)
    path.lineTo(x + cx, y + cy)
    path.close()
    drawPath(path, color)
}

private fun DrawScope.contours(design: CoverDesign, ink: Color, center: Offset) {
    val rings = 9
    val reach = hypot(size.width, size.height) * 0.72f
    for (ring in 1..rings) {
        val radius = reach * ring / rings
        val path = Path()
        for (step in 0..72) {
            val angle = 2 * PI * step / 72
            val wobble = 1 + 0.13f * sin(3 * angle + design.phase * 6 + ring * 0.28).toFloat() +
                0.07f * sin(5 * angle + design.density * 9 - ring * 0.2).toFloat()
            val x = center.x + radius * wobble * cos(angle).toFloat()
            val y = center.y + radius * wobble * 0.8f * sin(angle).toFloat()
            if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, ink.copy(alpha = if (ring % 3 == 0) 0.52f else 0.26f), style = Stroke(hairline * if (ring % 3 == 0) 1.4f else 1f))
    }
    drawCircle(ink.copy(alpha = 0.6f), hairline * 2.2f, center)
}

private fun DrawScope.dots(design: CoverDesign, ink: Color, center: Offset) {
    val gap = size.minDimension * (0.085f + 0.04f * design.density)
    val reach = hypot(size.width, size.height) * 0.75f
    var row = 0
    var y = gap / 2
    while (y < size.height + gap) {
        var x = if (row % 2 == 0) gap / 2 else gap
        while (x < size.width + gap) {
            val distance = hypot(x - center.x, y - center.y) / reach
            val pulse = 0.5f + 0.5f * cos(distance * (9 + 5 * design.phase))
            drawCircle(ink.copy(alpha = 0.14f + 0.36f * pulse), gap * (0.10f + 0.26f * pulse), Offset(x, y))
            x += gap
        }
        y += gap * 0.86f
        row++
    }
}

private fun DrawScope.strata(design: CoverDesign, ink: Color) {
    val slope = size.height * (0.45f + 0.35f * design.density) * if (design.phase > 0.5f) 1 else -1
    var y = -abs(slope)
    var band = (design.phase * 11).toInt()
    while (y < size.height + abs(slope)) {
        val thickness = size.minDimension * (0.05f + 0.045f * (band * 5).mod(4))
        val path = Path()
        path.moveTo(0f, y)
        path.cubicTo(size.width * 0.35f, y + slope * 0.15f, size.width * 0.6f, y + slope * 0.85f, size.width, y + slope)
        path.lineTo(size.width, y + slope + thickness)
        path.cubicTo(size.width * 0.6f, y + slope * 0.85f + thickness, size.width * 0.35f, y + slope * 0.15f + thickness, 0f, y + thickness)
        path.close()
        drawPath(path, ink.copy(alpha = 0.05f + 0.055f * (band * 3).mod(5)))
        y += thickness
        band++
    }
}
