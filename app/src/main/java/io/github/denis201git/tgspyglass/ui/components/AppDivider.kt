package io.github.denis201git.tgspyglass.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.denis201git.tgspyglass.ui.theme.DividerShape
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AppDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant,
    opacityPercent: Int = 55,
    widthPercent: Int = 90,
    shape: DividerShape = DividerShape.STRAIGHT,
    thickness: Dp = 1.dp,
    wavyHeight: Dp = 8.dp
) {
    val resolvedColor = color.copy(
        alpha = color.alpha * (opacityPercent.coerceIn(0, 100) / 100f)
    )
    val dividerHeight = if (shape == DividerShape.WAVY) wavyHeight else 2.dp

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(dividerHeight)
    ) {
        val span = size.width * (widthPercent.coerceIn(10, 100) / 100f)
        val startX = (size.width - span) / 2f
        val centerY = size.height / 2f

        if (shape == DividerShape.WAVY) {
            val path = Path()
            val steps = 64
            val amplitude = size.height * 0.3f
            val cycles = 4.0

            for (index in 0..steps) {
                val t = index / steps.toFloat()
                val x = startX + span * t
                val y = centerY + (sin(t * PI * 2.0 * cycles) * amplitude).toFloat()
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            drawPath(
                path = path,
                color = resolvedColor,
                style = Stroke(
                    width = thickness.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        } else {
            drawLine(
                color = resolvedColor,
                start = Offset(startX, centerY),
                end = Offset(startX + span, centerY),
                strokeWidth = thickness.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
