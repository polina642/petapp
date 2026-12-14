package com.example.pet.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.PetData
import com.example.pet.calculateTargetCalories
import com.example.pet.calculateTargetWater
import com.example.pet.components.NutritionCalculatorCard
import com.example.pet.components.WeightChartCard
import com.example.pet.ui.theme.BackgroundBlue
import com.example.pet.ui.theme.ButtonDarkBlue

@Composable
fun NutritionWeightScreen(
    modifier: Modifier = Modifier,
    pet: PetData,
    onUpdatePetData: (PetData) -> Unit
) {
    val targetCalories = calculateTargetCalories(pet)
    val targetWater = calculateTargetWater(pet)

    var showWeightDialog by remember { mutableStateOf(false) }
    var newWeightInput by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlue),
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
                text = "Харчування та вага",
                fontSize = 28.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            NutritionCalculatorCard(
                targetCalories = targetCalories,
                targetWater = targetWater,
                mealsCount = 3,
                onAddPortionClick = {
                    onUpdatePetData(pet.copy(currentCalories = pet.currentCalories + 150))
                },
                onAddWaterClick = {
                    onUpdatePetData(pet.copy(currentWater = pet.currentWater + 100))
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            WeightChartCard(
                weightHistory = pet.weightHistory,
                onAddWeightClick = {
                    showWeightDialog = true
                }
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    if (showWeightDialog) {
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            title = { Text("Внести нову вагу (кг)") },
            text = {
                TextField(
                    value = newWeightInput,
                    onValueChange = { newWeightInput = it },
                    placeholder = { Text("Наприклад: 12.4") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = newWeightInput.trim().replace(',', '.').toFloatOrNull()
                        if (parsed != null) {
                            val updatedHistory = pet.weightHistory.toMutableList().apply { add(parsed) }
                            onUpdatePetData(pet.copy(weight = parsed.toString(), weightHistory = updatedHistory))
                        }
                        newWeightInput = ""
                        showWeightDialog = false
                    }
                ) {
                    Text("Зберегти", color = ButtonDarkBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) {
                    Text("Скасувати")
                }
            }
        )
    }
}
