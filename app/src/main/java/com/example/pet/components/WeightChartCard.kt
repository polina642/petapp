package com.example.pet.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.ui.theme.ButtonDarkBlue
import java.util.Locale

@Composable
fun WeightChartCard(
    modifier: Modifier = Modifier,
    weightHistory: List<Float> = listOf(12.1f, 12.3f, 12.2f),
    onAddWeightClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Графік зміни ваги",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(horizontal = 16.dp)
            ) {
                val weights = if (weightHistory.isEmpty()) listOf(12.1f, 12.3f, 12.2f) else weightHistory
                val minW = (weights.minOrNull() ?: 10f) - 0.5f
                val maxW = (weights.maxOrNull() ?: 15f) + 0.5f
                val range = (maxW - minW).coerceAtLeast(1f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    val stepX = if (weights.size > 1) width / (weights.size - 1) else width

                    val points = weights.mapIndexed { index, w ->
                        val x = if (weights.size == 1) width / 2f else index * stepX
                        val normalized = (w - minW) / range
                        val y = height - (normalized * (height - 30.dp.toPx()) + 15.dp.toPx())
                        Offset(x, y)
                    }

                    if (points.size > 1) {
                        val path = Path().apply {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = ButtonDarkBlue,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    points.forEach { pt ->
                        drawCircle(
                            color = Color(0xFFDCC8A8),
                            radius = 6.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val weights = if (weightHistory.isEmpty()) listOf(12.1f, 12.3f, 12.2f) else weightHistory
                weights.forEach { w ->
                    Text(
                        text = "%.1f кг".format(Locale.getDefault(), w),
                        fontSize = 13.sp,
                        color = Color(0xFF555555),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider(
                color = Color(0xFFE5E5E5),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAddWeightClick,
                colors = ButtonDefaults.buttonColors(containerColor = ButtonDarkBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "+ Внести нову вагу",
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
