package com.rainai.app.screens.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rainai.app.model.Zona

@Composable
fun MapaJardin(zonas: List<Zona>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(180.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Fondo verde
            drawRoundRect(
                color = Color(0xFF81C784),
                size = size,
                cornerRadius = CornerRadius(16.dp.toPx())
            )

            val totalZonas = zonas.size
            val zonaAncho = 80.dp.toPx()
            val zonaAlto = 60.dp.toPx()
            val espacioTotal = size.width / (totalZonas + 1)

            zonas.forEachIndexed { index, zona ->
                val colorZona = when {
                    zona.humedadActual >= 60 -> Color(0xFF1B5E20)
                    zona.humedadActual >= 30 -> Color(0xFFF57F17)
                    else -> Color(0xFFB71C1C)
                }

                val centroX = espacioTotal * (index + 1)
                val centroY = size.height / 2

                // Cuadrado
                drawRoundRect(
                    color = colorZona,
                    topLeft = Offset(centroX - zonaAncho / 2, centroY - zonaAlto / 2),
                    size = Size(zonaAncho, zonaAlto),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )

                // Texto centrado dentro del cuadrado
                drawContext.canvas.nativeCanvas.drawText(
                    zona.nombre,
                    centroX,
                    centroY + 5.dp.toPx(),
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 12.sp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                )
            }
        }
    }
}