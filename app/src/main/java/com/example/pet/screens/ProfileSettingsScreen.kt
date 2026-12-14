package com.example.pet.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.PetData
import com.example.pet.R
import com.example.pet.formatAgeText
import com.example.pet.ui.theme.ButtonDarkBlue

@Composable
fun ProfileSettingsScreen(
    modifier: Modifier = Modifier,
    pet: PetData,
    pets: List<PetData>,
    selectedIndex: Int,
    onSelectPetIndex: (Int) -> Unit,
    onUpdatePetData: (PetData) -> Unit,
    onAddPetClick: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    var weightInput by remember(pet.weight) { mutableStateOf(pet.weight) }
    var isSterilized by remember(pet.isSterilized) { mutableStateOf(pet.isSterilized) }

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

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFDFCAA9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_camera),
                    contentDescription = null,
                    tint = ButtonDarkBlue,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val ageText = formatAgeText(pet.dateOfBirth)
            Text(
                text = "${pet.petName.ifBlank { "Бобік" }} · ${pet.breed.ifBlank { "Бігль" }}, $ageText",
                fontSize = 22.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onAddPetClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDFCAA9)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Text(
                    text = "+ Додати улюбленця",
                    fontSize = 14.sp,
                    color = ButtonDarkBlue,
                    fontWeight = FontWeight.Medium
                )
            }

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
                        text = "Параметри улюбленця",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ButtonDarkBlue
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Вага:", fontSize = 14.sp, color = ButtonDarkBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            TextField(
                                value = weightInput,
                                onValueChange = { weightInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF9F1E6),
                                    unfocusedContainerColor = Color(0xFFF9F1E6),
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                )
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Стерилізація:", fontSize = 14.sp, color = ButtonDarkBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF9F1E6))
                                    .clickable { isSterilized = !isSterilized }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = if (isSterilized) "Так" else "Ні", fontSize = 16.sp, color = ButtonDarkBlue)
                                    Text(text = "v", fontSize = 14.sp, color = ButtonDarkBlue)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            onUpdatePetData(pet.copy(weight = weightInput, isSterilized = isSterilized))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ButtonDarkBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            text = "Оновити та перерахувати норму",
                            fontSize = 15.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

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
                        text = "Налаштування",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ButtonDarkBlue
                    )

                    Text(
                        text = "Час нагадувань 08:00, 14:00, 20:00",
                        fontSize = 15.sp,
                        color = Color(0xFF666666)
                    )

                    HorizontalDivider(color = Color(0xFFE5E5E5), thickness = 1.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Тема оформлення",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = ButtonDarkBlue
                        )

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFEFE8DE))
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (!isDarkTheme) Color(0xFFDFCAA9) else Color.Transparent)
                                    .clickable { onToggleTheme(false) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Світла",
                                    fontSize = 14.sp,
                                    color = ButtonDarkBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDarkTheme) Color(0xFF1F426D) else Color.Transparent)
                                    .clickable { onToggleTheme(true) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Темна",
                                    fontSize = 14.sp,
                                    color = if (isDarkTheme) Color.White else ButtonDarkBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
