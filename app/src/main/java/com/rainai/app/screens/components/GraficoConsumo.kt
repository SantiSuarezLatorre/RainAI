package com.rainai.app.screens.components

import android.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun GraficoConsumo() {
    val dias = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    // Datos de ejemplo — en el futuro vendrán de Supabase
    val consumo = listOf(12f, 18f, 15f, 22f, 10f, 25f, 20f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(220.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Consumo de agua semanal (L)",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            AndroidView(
                factory = { context ->
                    LineChart(context).apply {
                        val entries = consumo.mapIndexed { i, v -> Entry(i.toFloat(), v) }
                        val dataSet = LineDataSet(entries, "Litros").apply {
                            color = Color.parseColor("#4CAF50")
                            setCircleColor(Color.parseColor("#4CAF50"))
                            lineWidth = 2f
                            circleRadius = 4f
                            setDrawFilled(true)
                            fillColor = Color.parseColor("#81C784")
                            fillAlpha = 80
                            valueTextSize = 10f
                            mode = LineDataSet.Mode.CUBIC_BEZIER
                        }
                        data = LineData(dataSet)
                        xAxis.apply {
                            valueFormatter = IndexAxisValueFormatter(dias)
                            position = XAxis.XAxisPosition.BOTTOM
                            granularity = 1f
                            setDrawGridLines(false)
                        }
                        axisLeft.apply {
                            setDrawGridLines(true)
                            gridColor = Color.parseColor("#E0E0E0")
                        }
                        axisRight.isEnabled = false
                        legend.isEnabled = false
                        description.isEnabled = false
                        setTouchEnabled(true)
                        setPinchZoom(false)
                        animateX(800)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}