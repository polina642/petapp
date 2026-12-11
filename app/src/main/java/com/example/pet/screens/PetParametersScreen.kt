package com.example.pet.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.ActivityLevel
import com.example.pet.PetData
import com.example.pet.R
import com.example.pet.components.ActivityLevelSelector
import com.example.pet.components.CustomInputField
import com.example.pet.components.SterilizationRow
import com.example.pet.ui.theme.BackgroundBlue
import com.example.pet.ui.theme.ButtonDarkBlue
import com.example.pet.ui.theme.PawBeige
import com.example.pet.ui.theme.PetTheme

@Composable
fun PetParametersScreen(
    modifier: Modifier = Modifier,
    initialData: PetData = PetData(),
    onBackClick: () -> Unit = {},
    onGeneratePlanClick: (weight: String, activity: ActivityLevel, isSterilized: Boolean) -> Unit = { _, _, _ -> }
) {
    BackHandler {
        onBackClick()
    }

    var weight by rememberSaveable { mutableStateOf(initialData.weight) }
    var activityLevel by rememberSaveable { mutableStateOf(initialData.activityLevel) }
    var isSterilized by rememberSaveable { mutableStateOf(initialData.isSterilized) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val fillRequiredError = stringResource(id = R.string.fill_required_fields)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlue),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stringResource(id = R.string.step_4_of_4),
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(id = R.string.parameters),
                fontSize = 32.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar (4/4 filled = 100%)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(100))
                    .background(PawBeige)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                CustomInputField(
                    value = weight,
                    onValueChange = {
                        weight = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.weight_kg),
                    keyboardType = KeyboardType.Decimal
                )

                ActivityLevelSelector(
                    selectedLevel = activityLevel,
                    onLevelSelected = {
                        activityLevel = it
                    }
                )

                SterilizationRow(
                    isChecked = isSterilized,
                    onCheckedChange = {
                        isSterilized = it
                    }
                )
            }

            errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = {
                    if (weight.isBlank()) {
                        errorMessage = fillRequiredError
                    } else {
                        errorMessage = null
                        onGeneratePlanClick(weight.trim(), activityLevel, isSterilized)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = ButtonDarkBlue
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.generate_care_plan),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal,
                    color = ButtonDarkBlue
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PetParametersScreenPreview() {
    PetTheme {
        PetParametersScreen()
    }
}
