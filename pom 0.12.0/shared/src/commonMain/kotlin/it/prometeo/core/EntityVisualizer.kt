package it.prometeo.core

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visualizzatore olografico locale: volto, boot o nucleo energetico.
 * Le espressioni sono animazioni procedurali dimostrative, non emozioni reali.
 */
@Composable
internal fun EntityVisualizer(mode: String, gender: String) {
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(
        initialValue = 0.72f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse)
    )
    val orbit by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart)
    )
    val expression by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6200, easing = LinearEasing), RepeatMode.Reverse)
    )
    var dragRotation by remember { mutableFloatStateOf(0f) }
    val cyan = Color(0xFF42D9FF)
    val pale = Color(0xFFB8F4FF)
    val dim = Color(0xFF147DA8)

    val attitude = when {
        expression < 0.18f -> "ATTESA · espressione rilassata"
        expression < 0.43f -> "ASCOLTO · attenzione e sguardo"
        expression < 0.72f -> "RAGIONAMENTO · occhi in movimento"
        else -> "RISPOSTA · movimento labiale simulato"
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Canvas(
        Modifier.fillMaxWidth().height(224.dp)
            .pointerInput(mode) {
                detectDragGestures { change, drag ->
                    change.consume()
                    dragRotation = (dragRotation + drag.x * 0.45f).coerceIn(-28f, 28f)
                }
            }
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val unit = size.minDimension / 2f
        when (mode) {
            "boot" -> {
                drawCircle(dim.copy(alpha = 0.18f), unit * 0.78f, c)
                drawCircle(cyan.copy(alpha = pulse), unit * 0.72f, c, style = Stroke(unit * 0.018f))
                drawCircle(dim, unit * 0.56f, c, style = Stroke(unit * 0.012f))
                rotate(orbit, c) {
                    drawLine(pale, Offset(c.x - unit * 0.92f, c.y), Offset(c.x - unit * 0.62f, c.y), unit * 0.035f, StrokeCap.Round)
                    drawLine(cyan, Offset(c.x + unit * 0.62f, c.y), Offset(c.x + unit * 0.92f, c.y), unit * 0.035f, StrokeCap.Round)
                    drawCircle(pale, unit * 0.055f, Offset(c.x, c.y - unit * 0.72f))
                }
                for (i in 0..5) {
                    val y = c.y - unit * 0.28f + i * unit * 0.11f
                    val w = unit * (0.25f + 0.25f * pulse) * (1f - i * 0.07f)
                    drawLine(cyan.copy(alpha = 0.85f), Offset(c.x - w, y), Offset(c.x + w, y), unit * 0.018f, StrokeCap.Round)
                }
            }
            "orb" -> {
                drawCircle(dim.copy(alpha = 0.18f), unit * 0.78f, c)
                drawCircle(cyan.copy(alpha = 0.20f + pulse * 0.18f), unit * 0.43f, c)
                drawCircle(pale.copy(alpha = pulse), unit * 0.25f, c)
                drawCircle(cyan, unit * 0.64f, c, style = Stroke(unit * 0.025f))
                rotate(orbit, c) {
                    drawOval(cyan.copy(alpha = 0.82f), Offset(c.x - unit * 0.86f, c.y - unit * 0.28f), Size(unit * 1.72f, unit * 0.56f), style = Stroke(unit * 0.025f))
                    drawCircle(pale, unit * 0.065f, Offset(c.x + unit * 0.84f, c.y))
                }
                rotate(-orbit * 0.63f, c) {
                    drawOval(dim, Offset(c.x - unit * 0.78f, c.y - unit * 0.42f), Size(unit * 1.56f, unit * 0.84f), style = Stroke(unit * 0.018f))
                }
                drawCircle(pale.copy(alpha = pulse), unit * 0.10f, c)
            }
            else -> {
                // Volto sintetico stilizzato. Il genere cambia il profilo grafico, non abilita inferenze.
                rotate(dragRotation + sin(expression * PI.toFloat() * 2f) * 3.5f, c) {
                    drawOval(dim.copy(alpha = 0.18f), Offset(c.x - unit * 0.48f, c.y - unit * 0.82f), Size(unit * 0.96f, unit * 1.55f))
                    drawOval(cyan.copy(alpha = 0.90f), Offset(c.x - unit * 0.39f, c.y - unit * 0.78f), Size(unit * 0.78f, unit * 1.35f), style = Stroke(unit * 0.018f))
                    // Capelli/contorno superiore differenziati dalla preferenza esplicita dell'utente.
                    if (gender == "female") {
                        drawArc(cyan, 190f, 160f, false, Offset(c.x - unit * 0.47f, c.y - unit * 0.91f), Size(unit * 0.94f, unit * 0.78f), style = Stroke(unit * 0.055f))
                        drawLine(dim, Offset(c.x - unit * 0.40f, c.y - unit * 0.25f), Offset(c.x - unit * 0.48f, c.y + unit * 0.48f), unit * 0.035f)
                        drawLine(dim, Offset(c.x + unit * 0.40f, c.y - unit * 0.25f), Offset(c.x + unit * 0.48f, c.y + unit * 0.48f), unit * 0.035f)
                    } else if (gender == "male") {
                        drawArc(pale, 195f, 150f, false, Offset(c.x - unit * 0.42f, c.y - unit * 0.84f), Size(unit * 0.84f, unit * 0.54f), style = Stroke(unit * 0.045f))
                    } else {
                        drawArc(cyan, 190f, 160f, false, Offset(c.x - unit * 0.43f, c.y - unit * 0.87f), Size(unit * 0.86f, unit * 0.60f), style = Stroke(unit * 0.035f))
                    }
                    val blink = if (expression in 0.46f..0.54f) 0.18f else 1f
                    val gaze = (expression - 0.5f) * unit * 0.10f
                    val eyeY = c.y - unit * 0.18f
                    drawLine(pale, Offset(c.x - unit * 0.25f, eyeY), Offset(c.x - unit * 0.07f, eyeY + gaze), unit * 0.035f * blink, StrokeCap.Round)
                    drawLine(pale, Offset(c.x + unit * 0.07f, eyeY + gaze), Offset(c.x + unit * 0.25f, eyeY), unit * 0.035f * blink, StrokeCap.Round)
                    drawCircle(cyan, unit * 0.035f * blink, Offset(c.x - unit * 0.16f + gaze, eyeY))
                    drawCircle(cyan, unit * 0.035f * blink, Offset(c.x + unit * 0.16f + gaze, eyeY))
                    drawLine(dim, Offset(c.x, eyeY + unit * 0.04f), Offset(c.x - unit * 0.025f, eyeY + unit * 0.20f), unit * 0.018f)
                    val mouthOpen = 0.025f + (0.10f * (0.5f + 0.5f * sin(expression * PI.toFloat() * 8f)))
                    drawOval(pale, Offset(c.x - unit * 0.12f, c.y + unit * 0.32f), Size(unit * 0.24f, unit * mouthOpen), style = Stroke(unit * 0.018f))
                }
                // Griglia/scansione olografica sovrapposta.
                for (i in 0..8) {
                    val y = size.height * (0.12f + i * 0.095f)
                    drawLine(cyan.copy(alpha = 0.12f), Offset(size.width * 0.20f, y), Offset(size.width * 0.80f, y), 1f)
                }
            }
        }
    }
    Text(
        when (mode) {
            "boot" -> "SEQUENZA DI AVVIO · sistema in inizializzazione"
            "orb" -> "NUCLEO ARC · energia e rotazione in ciclo"
            else -> attitude
        },
        style = MaterialTheme.typography.labelSmall,
        color = cyan.copy(alpha = 0.9f)
    )
    }
}
