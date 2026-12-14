package com.example.pet.screens

import android.graphics.ImageDecoder
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.MetricType
import com.example.pet.PetData
import com.example.pet.R
import com.example.pet.TaskItem
import com.example.pet.calculateTargetCalories
import com.example.pet.calculateTargetSleep
import com.example.pet.calculateTargetWalks
import com.example.pet.calculateTargetWater
import com.example.pet.components.DashboardCard
import com.example.pet.components.TaskCard
import com.example.pet.formatAgeText
import com.example.pet.ui.theme.BackgroundBlue
import com.example.pet.ui.theme.ButtonDarkBlue
import com.example.pet.ui.theme.PetTheme

@Composable
fun PetDashboardScreen(
    modifier: Modifier = Modifier,
    pets: List<PetData> = listOf(PetData(petName = "Бобік", dateOfBirth = "10.10.2023", weight = "10")),
    selectedIndex: Int = 0,
    onSelectPetIndex: (Int) -> Unit = {},
    onUpdatePetData: (PetData) -> Unit = {},
    onAddPetClick: () -> Unit = {}
) {
    val pet = pets.getOrNull(selectedIndex) ?: PetData(petName = "Бобік", dateOfBirth = "10.10.2023", weight = "10")
    val context = LocalContext.current

    val bitmap = remember(pet.photoUri) {
        pet.photoUri?.let { uri ->
            try {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
            } catch (_: Exception) {
                null
            }
        }
    }

    val targetCalories = calculateTargetCalories(pet)
    val targetWater = calculateTargetWater(pet)
    val targetWalks = calculateTargetWalks(pet)
    val targetSleep = calculateTargetSleep(pet)

    var activeLogMetric by remember { mutableStateOf<MetricType?>(null) }

    // Dynamic queue of daily tasks (without vitamin task)
    val allDailyTasks = remember {
        mutableStateListOf(
            TaskItem(1, "08:00", "Ранкове годування"),
            TaskItem(2, "09:30", "Ранковий вигул"),
            TaskItem(3, "13:00", "Денний вигул"),
            TaskItem(4, "14:30", "Обіднє годування"),
            TaskItem(5, "20:00", "Вечірній вигул"),
            TaskItem(6, "21:30", "Вечірнє годування")
        )
    }

    val uncompletedTasks = allDailyTasks.filter { !it.isCompleted }
    val visibleTasks = uncompletedTasks.take(3)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlue),
        contentAlignment = Alignment.TopCenter
    ) {
        // Top right Add Pet Button (+)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, end = 24.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF7E5C8))
                    .clickable { onAddPetClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_plus),
                    contentDescription = null,
                    tint = ButtonDarkBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            // Pet Photo Avatar (clean circle with camera icon, no default dog picture)
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF7E5C8)),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_camera),
                        contentDescription = null,
                        tint = Color(0xFFCBA26B),
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pet Name & Age Selector Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (pets.size > 1) {
                    Text(
                        text = "< ",
                        fontSize = 24.sp,
                        color = ButtonDarkBlue,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.clickable {
                            val prevIndex = (selectedIndex - 1 + pets.size) % pets.size
                            onSelectPetIndex(prevIndex)
                        }
                    )
                }

                Text(
                    text = "${pet.petName.ifBlank { "Бобік" }}, ${formatAgeText(pet.dateOfBirth)}",
                    fontSize = 28.sp,
                    color = ButtonDarkBlue,
                    fontWeight = FontWeight.Normal
                )

                if (pets.size > 1) {
                    Text(
                        text = " >",
                        fontSize = 24.sp,
                        color = ButtonDarkBlue,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.clickable {
                            val nextIndex = (selectedIndex + 1) % pets.size
                            onSelectPetIndex(nextIndex)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 2x2 Grid Cards (Starting at 0, clickable to log progress)
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Calories Card
                    DashboardCard(
                        title = stringResource(id = R.string.calories_label),
                        valueText = "${pet.currentCalories}/$targetCalories ${stringResource(id = R.string.kcal)}",
                        progressFraction = pet.currentCalories.toFloat() / targetCalories.coerceAtLeast(1),
                        onClick = { activeLogMetric = MetricType.CALORIES },
                        modifier = Modifier.weight(1f)
                    )

                    // Water Card
                    DashboardCard(
                        title = stringResource(id = R.string.water_label),
                        valueText = "${pet.currentWater}/$targetWater ${stringResource(id = R.string.ml)}",
                        progressFraction = pet.currentWater.toFloat() / targetWater.coerceAtLeast(1),
                        onClick = { activeLogMetric = MetricType.WATER },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Walks Card
                    DashboardCard(
                        title = stringResource(id = R.string.walks_label),
                        valueText = "${pet.currentWalks}/$targetWalks",
                        progressFraction = pet.currentWalks.toFloat() / targetWalks.coerceAtLeast(1),
                        onClick = { activeLogMetric = MetricType.WALKS },
                        modifier = Modifier.weight(1f)
                    )

                    // Sleep Card
                    DashboardCard(
                        title = stringResource(id = R.string.sleep_label),
                        valueText = "${pet.currentSleep}/$targetSleep ${stringResource(id = R.string.hours_short)}",
                        progressFraction = pet.currentSleep.toFloat() / targetSleep.coerceAtLeast(1),
                        onClick = { activeLogMetric = MetricType.SLEEP },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Daily Tasks Header
            Text(
                text = stringResource(id = R.string.todays_tasks),
                fontSize = 24.sp,
                color = ButtonDarkBlue,
                fontWeight = FontWeight.Normal,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )

            // Dynamic Tasks List
            if (visibleTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.all_tasks_completed),
                        fontSize = 18.sp,
                        color = ButtonDarkBlue,
                        fontWeight = FontWeight.Normal
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    visibleTasks.forEach { task ->
                        TaskCard(
                            task = task,
                            onToggleCompleted = {
                                val targetIndex = allDailyTasks.indexOfFirst { it.id == task.id }
                                if (targetIndex != -1) {
                                    allDailyTasks[targetIndex] = task.copy(isCompleted = true)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    // Dialog for Logging Progress
    activeLogMetric?.let { metric ->
        AlertDialog(
            onDismissRequest = { activeLogMetric = null },
            title = {
                Text(
                    text = when (metric) {
                        MetricType.CALORIES -> "Калорії"
                        MetricType.WATER -> "Вода"
                        MetricType.WALKS -> "Прогулянки"
                        MetricType.SLEEP -> "Сон"
                    }
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    when (metric) {
                        MetricType.CALORIES -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdatePetData(pet.copy(currentCalories = pet.currentCalories + 100)) }) {
                                    Text("+100 ккал")
                                }
                                Button(onClick = { onUpdatePetData(pet.copy(currentCalories = pet.currentCalories + 200)) }) {
                                    Text("+200 ккал")
                                }
                            }
                        }
                        MetricType.WATER -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdatePetData(pet.copy(currentWater = pet.currentWater + 100)) }) {
                                    Text("+100 мл")
                                }
                                Button(onClick = { onUpdatePetData(pet.copy(currentWater = pet.currentWater + 200)) }) {
                                    Text("+200 мл")
                                }
                            }
                        }
                        MetricType.WALKS -> {
                            Button(onClick = { onUpdatePetData(pet.copy(currentWalks = pet.currentWalks + 1)) }) {
                                Text("+1 прогулянка")
                            }
                        }
                        MetricType.SLEEP -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdatePetData(pet.copy(currentSleep = pet.currentSleep + 1)) }) {
                                    Text("+1 год")
                                }
                                Button(onClick = { onUpdatePetData(pet.copy(currentSleep = pet.currentSleep + 2)) }) {
                                    Text("+2 год")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            val resetPet = when (metric) {
                                MetricType.CALORIES -> pet.copy(currentCalories = 0)
                                MetricType.WATER -> pet.copy(currentWater = 0)
                                MetricType.WALKS -> pet.copy(currentWalks = 0)
                                MetricType.SLEEP -> pet.copy(currentSleep = 0)
                            }
                            onUpdatePetData(resetPet)
                            activeLogMetric = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Скинути значення до 0", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeLogMetric = null }) {
                    Text("Готово", color = ButtonDarkBlue)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PetDashboardScreenPreview() {
    PetTheme {
        PetDashboardScreen()
    }
}
