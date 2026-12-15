package com.example.pet.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.PetData
import com.example.pet.R
import com.example.pet.ui.theme.BackgroundBlue
import com.example.pet.ui.theme.ButtonDarkBlue

@Composable
fun MainTabScreen(
    modifier: Modifier = Modifier,
    pets: List<PetData>,
    selectedIndex: Int,
    onSelectPetIndex: (Int) -> Unit,
    onUpdatePetData: (PetData) -> Unit,
    onAddPetClick: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onLogoutClick: () -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeHealthCategory by rememberSaveable { mutableStateOf<String?>(null) }
    val pet = pets.getOrNull(selectedIndex) ?: PetData(petName = "Бобік", dateOfBirth = "10.10.2023", weight = "10")

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0 && activeHealthCategory == null,
                    onClick = { selectedTab = 0; activeHealthCategory = null },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_paw),
                            contentDescription = "Головна",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = { Text("Головна", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ButtonDarkBlue,
                        selectedTextColor = ButtonDarkBlue,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = BackgroundBlue
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 1 && activeHealthCategory == null,
                    onClick = { selectedTab = 1; activeHealthCategory = null },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = "Харчування",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = { Text("Харчування", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ButtonDarkBlue,
                        selectedTextColor = ButtonDarkBlue,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = BackgroundBlue
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 2 && activeHealthCategory == null,
                    onClick = { selectedTab = 2; activeHealthCategory = null },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_camera),
                            contentDescription = "Активність",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = { Text("Активність", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ButtonDarkBlue,
                        selectedTextColor = ButtonDarkBlue,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = BackgroundBlue
                    )
                )

                NavigationBarItem(
                    selected = (selectedTab == 3 || activeHealthCategory != null),
                    onClick = { selectedTab = 3; activeHealthCategory = null },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = "Здоров'я",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = { Text("Здоров'я", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ButtonDarkBlue,
                        selectedTextColor = ButtonDarkBlue,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = BackgroundBlue
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == 4 && activeHealthCategory == null,
                    onClick = { selectedTab = 4; activeHealthCategory = null },
                    icon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_eye),
                            contentDescription = "Профіль",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = { Text("Профіль", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ButtonDarkBlue,
                        selectedTextColor = ButtonDarkBlue,
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = BackgroundBlue
                    )
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (activeHealthCategory != null) {
                NewRecordScreen(
                    category = activeHealthCategory!!,
                    onBackClick = { activeHealthCategory = null },
                    onSaveClick = { activeHealthCategory = null }
                )
            } else {
                when (selectedTab) {
                    0 -> PetDashboardScreen(
                        pets = pets,
                        selectedIndex = selectedIndex,
                        onSelectPetIndex = onSelectPetIndex,
                        onUpdatePetData = onUpdatePetData,
                        onAddPetClick = onAddPetClick
                    )
                    1 -> NutritionWeightScreen(
                        pet = pet,
                        onUpdatePetData = onUpdatePetData
                    )
                    2 -> ActivityWalkingScreen(
                        pet = pet
                    )
                    3 -> HealthMedicalScreen(
                        onCategoryClick = { categoryName ->
                            activeHealthCategory = categoryName
                        }
                    )
                    4 -> ProfileSettingsScreen(
                        pet = pet,
                        pets = pets,
                        selectedIndex = selectedIndex,
                        onSelectPetIndex = onSelectPetIndex,
                        onUpdatePetData = onUpdatePetData,
                        onAddPetClick = onAddPetClick,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onLogoutClick = onLogoutClick
                    )
                }
            }
        }
    }
}
