package com.lemartinster.iparrorratza.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val ColorRosa = Color(0xFFE8E6E1)
private val ColorNorte = Color(0xFFE5484D)
private val ColorFe = Color(0xFFF5B700)

/**
 * Rosa de los vientos que gira con el rumbo, con la línea de fe fija arriba,
 * como en una aguja de bitácora: lo que queda bajo la línea de fe es el rumbo.
 */
@Composable
fun RosaVientos(rumbo: Double, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(1f)) {
        val centro = Offset(size.width / 2f, size.height / 2f)
        val radio = min(size.width, size.height) / 2f * 0.88f

        // La rosa gira en sentido contrario al rumbo.
        rotate(degrees = -rumbo.toFloat(), pivot = centro) {
            drawCircle(ColorRosa, radius = radio, center = centro, style = Stroke(width = 3f))

            for (g in 0 until 360 step 5) {
                val largo = when {
                    g % 90 == 0 -> radio * 0.16f
                    g % 30 == 0 -> radio * 0.11f
                    g % 10 == 0 -> radio * 0.07f
                    else -> radio * 0.04f
                }
                val a = Math.toRadians(g.toDouble() - 90.0)
                val ext = Offset(centro.x + radio * cos(a).toFloat(), centro.y + radio * sin(a).toFloat())
                val int = Offset(
                    centro.x + (radio - largo) * cos(a).toFloat(),
                    centro.y + (radio - largo) * sin(a).toFloat(),
                )
                drawLine(
                    color = if (g == 0) ColorNorte else ColorRosa,
                    start = int, end = ext,
                    strokeWidth = if (g % 30 == 0) 4f else 2f,
                )
            }

            // Letras cardinales y cifras cada 30°.
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
            }
            for (g in 0 until 360 step 30) {
                val etiqueta = when (g) {
                    0 -> "N"; 90 -> "E"; 180 -> "S"; 270 -> "W"
                    else -> (g / 10).toString()
                }
                val esCardinal = g % 90 == 0
                paint.textSize = if (esCardinal) radio * 0.16f else radio * 0.09f
                paint.color = if (g == 0) ColorNorte.toArgb() else ColorRosa.toArgb()
                paint.isFakeBoldText = esCardinal
                val r = radio * 0.68f
                val a = Math.toRadians(g.toDouble() - 90.0)
                val x = centro.x + r * cos(a).toFloat()
                val y = centro.y + r * sin(a).toFloat() + paint.textSize / 3f
                // Se contragira con el rumbo para que cada etiqueta quede
                // siempre derecha en la pantalla, gire como gire la rosa.
                drawContext.canvas.nativeCanvas.apply {
                    save()
                    rotate(rumbo.toFloat(), x, y - paint.textSize / 3f)
                    drawText(etiqueta, x, y, paint)
                    restore()
                }
            }
        }

        // Línea de fe (fija, arriba).
        val fe = Path().apply {
            moveTo(centro.x, centro.y - radio - 4f)
            lineTo(centro.x - radio * 0.06f, centro.y - radio - radio * 0.14f)
            lineTo(centro.x + radio * 0.06f, centro.y - radio - radio * 0.14f)
            close()
        }
        drawPath(fe, ColorFe)
        drawLine(
            ColorFe,
            start = Offset(centro.x, centro.y - radio * 0.45f),
            end = Offset(centro.x, centro.y - radio + 2f),
            strokeWidth = 3f,
        )
        drawCircle(ColorFe, radius = 6f, center = centro)
    }
}

