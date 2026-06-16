package id.komarasa.pos.features.shared

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun KomaRasaLogo(
    modifier: Modifier = Modifier,
    tintColor: Color = Color.Black,
    scale: Float = 1.0f
) {
    Box(
        modifier = modifier.size(60.dp * scale),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val strokeWidth = w * 0.05f
            val textPaint = SolidColor(tintColor)
            val strokeStyle = Stroke(
                width = strokeWidth,
                join = StrokeJoin.Miter,
                cap = StrokeCap.Butt
            )
            
            val path = Path().apply {
                // "K"
                moveTo(w * 0.1f, h * 0.35f); lineTo(w * 0.1f, h * 0.5f)
                moveTo(w * 0.1f, h * 0.41f); lineTo(w * 0.18f, h * 0.35f)
                moveTo(w * 0.13f, h * 0.39f); lineTo(w * 0.19f, h * 0.5f)
                // "O"
                moveTo(w * 0.23f, h * 0.425f)
                addOval(Rect(w * 0.23f, h * 0.35f, w * 0.35f, h * 0.5f))
                // "M"
                moveTo(w * 0.425f, h * 0.5f); lineTo(w * 0.425f, h * 0.35f)
                lineTo(w * 0.48f, h * 0.425f); lineTo(w * 0.535f, h * 0.35f)
                lineTo(w * 0.535f, h * 0.5f)
                
                // "R"
                moveTo(w * 0.1f, h * 0.55f); lineTo(w * 0.1f, h * 0.7f)
                moveTo(w * 0.1f, h * 0.55f); lineTo(w * 0.14f, h * 0.55f)
                addOval(Rect(w * 0.1f, h * 0.55f, w * 0.18f, h * 0.625f))
                moveTo(w * 0.13f, h * 0.65f); lineTo(w * 0.18f, h * 0.7f)
                // "A"
                moveTo(w * 0.23f, h * 0.7f); lineTo(w * 0.29f, h * 0.55f); lineTo(w * 0.35f, h * 0.7f)
                moveTo(w * 0.255f, h * 0.65f); lineTo(w * 0.325f, h * 0.65f)
                // "S"
                moveTo(w * 0.53f, h * 0.57f)
                quadraticTo(w * 0.445f, h * 0.59f, w * 0.445f, h * 0.665f)
                quadraticTo(w * 0.445f, h * 0.7f, w * 0.48f, h * 0.71f)
            }
            drawPath(path, textPaint, style = strokeStyle)
            
            val bigAPath = Path().apply {
                moveTo(w * 0.71f, h * 0.25f); lineTo(w * 0.795f, h * 0.25f)
                lineTo(w * 0.93f, h * 0.75f); lineTo(w * 0.83f, h * 0.75f)
                lineTo(w * 0.755f, h * 0.44f); lineTo(w * 0.68f, h * 0.75f)
                lineTo(w * 0.58f, h * 0.75f); close()
            }
            drawPath(bigAPath, tintColor)
            
            val bigCommaPath = Path().apply {
                moveTo(w * 0.71f, h * 0.55f)
                addOval(Rect(w * 0.71f, h * 0.55f, w * 0.79f, h * 0.65f))
            }
            drawPath(bigCommaPath, tintColor)
        }
    }
}
