package com.example.pet.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.ActivityLevel
import com.example.pet.PetData
import com.example.pet.calculateAgeInMonths
import com.example.pet.ui.theme.ButtonDarkBlue

data class WalkScheduleItem(
    val time: String,
    val title: String,
    val durationMinutes: Int
)

fun calculateWalkSchedule(pet: PetData): List<WalkScheduleItem> {
    val ageMonths = calculateAgeInMonths(pet.dateOfBirth)
    val isPuppy = ageMonths < 12

    if (isPuppy) {
        val duration = (ageMonths * 5).coerceAtLeast(10)
        val walksCount = (12 / ageMonths.coerceAtLeast(1) + 2).coerceIn(2, 5)
        val times = when (walksCount) {
            2 -> listOf("08:00", "20:00")
            3 -> listOf("08:00", "14:00", "20:00")
            4 -> listOf("08:00", "12:00", "16:00", "20:00")
            else -> listOf("07:00", "10:00", "14:00", "18:00", "21:00")
        }
        return times.mapIndexed { idx, t ->
            WalkScheduleItem(
                time = t,
                title = when(idx) {
                    0 -> "Ранковий вигул"
                    times.size - 1 -> "Вечірній вигул"
                    else -> "Денна прогулянка"
                },
                durationMinutes = duration
            )
        }
    } else {
        val energy = when(pet.activityLevel) {
            ActivityLevel.LOW -> 10.0
            ActivityLevel.MEDIUM -> 20.0
            ActivityLevel.HIGH -> 35.0
        }
        val conditionFactor = if (pet.isSterilized) 0.9 else 1.0
        val totalMinutes = ((30.0 + energy * 1.5) * conditionFactor).toInt()
        val walksCount = if (totalMinutes > 60) 3 else 2
        val durationPerWalk = totalMinutes / walksCount

        return if (walksCount == 3) {
            listOf(
                WalkScheduleItem("08:00", "Ранковий вигул", durationPerWalk),
                WalkScheduleItem("14:00", "Денна прогулянка", durationPerWalk),
                WalkScheduleItem("20:00", "Вечірній вигул", durationPerWalk)
            )
        } else {
            listOf(
                WalkScheduleItem("08:00", "Ранковий вигул", durationPerWalk),
                WalkScheduleItem("20:00", "Вечірній вигул", durationPerWalk)
            )
        }
    }
}

@Composable
fun ActivityWalkingScreen(
    modifier: Modifier = Modifier,
    pet: PetData
) {
    val schedule = remember(pet) { calculateWalkSchedule(pet) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Активність, вигул",
                fontSize = 28.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Рекомендований графік вигулу",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ButtonDarkBlue
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    schedule.forEachIndexed { index, item ->
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${item.time} - ${item.title} (${item.durationMinutes}хв)",
                                fontSize = 16.sp,
                                color = ButtonDarkBlue,
                                fontWeight = FontWeight.Medium
                            )
                            if (index < schedule.size - 1) {
                                HorizontalDivider(color = Color(0xFFE5E5E5), thickness = 1.dp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
