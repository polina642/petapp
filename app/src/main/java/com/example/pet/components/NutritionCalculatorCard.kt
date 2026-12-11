package com.example.pet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.ui.theme.ButtonDarkBlue

@Composable
fun NutritionCalculatorCard(
    modifier: Modifier = Modifier,
    targetCalories: Int,
    targetWater: Int,
    mealsCount: Int = 3,
    onAddPortionClick: () -> Unit,
    onAddWaterClick: () -> Unit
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
                text = "Калькулятор добової норми",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$targetCalories",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ButtonDarkBlue
                    )
                    Text(
                        text = "ккал/день",
                        fontSize = 13.sp,
                        color = Color(0xFF666666)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp)
                        .background(Color(0xFFE0E0E0))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$targetWater",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ButtonDarkBlue
                    )
                    Text(
                        text = "мл води",
                        fontSize = 13.sp,
                        color = Color(0xFF666666)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp)
                        .background(Color(0xFFE0E0E0))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$mealsCount",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ButtonDarkBlue
                    )
                    Text(
                        text = "прийоми їжі",
                        fontSize = 13.sp,
                        color = Color(0xFF666666)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onAddPortionClick,
                colors = ButtonDefaults.buttonColors(containerColor = ButtonDarkBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "+ Додати порцію",
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onAddWaterClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDFCAA9)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "+ 100 мл води",
                    fontSize = 16.sp,
                    color = ButtonDarkBlue,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
