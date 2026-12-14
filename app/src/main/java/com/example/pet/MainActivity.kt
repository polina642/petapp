package com.example.pet

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.pet.screens.CreateProfileScreen
import com.example.pet.screens.MainTabScreen
import com.example.pet.screens.PetParametersScreen
import com.example.pet.screens.PetProfileScreen
import com.example.pet.screens.UserLoginScreen
import com.example.pet.screens.WelcomeScreen
import com.example.pet.ui.theme.PetTheme
import java.util.Calendar
import kotlin.math.pow

enum class AppScreen {
    WELCOME,
    CREATE_PROFILE,
    USER_LOGIN,
    PET_PROFILE,
    PET_PARAMETERS,
    PET_DASHBOARD
}

enum class Gender {
    BOY,
    GIRL
}

enum class ActivityLevel {
    LOW,
    MEDIUM,
    HIGH
}

enum class MetricType {
    CALORIES,
    WATER,
    WALKS,
    SLEEP
}

data class PetData(
    var photoUri: Uri? = null,
    var petName: String = "",
    var breed: String = "",
    var gender: Gender = Gender.BOY,
    var dateOfBirth: String = "",
    var weight: String = "",
    var activityLevel: ActivityLevel = ActivityLevel.MEDIUM,
    var isSterilized: Boolean = false,
    var currentCalories: Int = 0,
    var currentWater: Int = 0,
    var currentWalks: Int = 0,
    var currentSleep: Int = 0,
    var weightHistory: List<Float> = listOf(12.1f, 12.3f, 12.2f)
)

data class TaskItem(
    val id: Int,
    val time: String,
    val title: String,
    var isCompleted: Boolean = false
)

fun calculateAgeInMonths(dob: String): Int {
    return try {
        val parts = dob.split(".")
        if (parts.size != 3) return 24
        val day = parts[0].toInt()
        val month = parts[1].toInt() - 1
        val year = parts[2].toInt()

        val dobCal = Calendar.getInstance().apply { set(year, month, day) }
        val now = Calendar.getInstance()

        var months = (now.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)) * 12 +
                (now.get(Calendar.MONTH) - dobCal.get(Calendar.MONTH))
        if (now.get(Calendar.DAY_OF_MONTH) < dobCal.get(Calendar.DAY_OF_MONTH)) {
            months--
        }
        if (months < 1) 1 else months
    } catch (_: Exception) {
        24
    }
}

fun formatAgeText(dob: String): String {
    val months = calculateAgeInMonths(dob)
    val years = months / 12
    return when {
        years < 1 -> {
            when (val m = if (months < 1) 1 else months) {
                1 -> "1 місяць"
                in 2..4 -> "$m місяці"
                else -> "$m місяців"
            }
        }
        years == 1 -> "1 рік"
        years in 2..4 -> "$years роки"
        else -> "$years років"
    }
}

fun calculateTargetCalories(pet: PetData): Int {
    val weight = pet.weight.toDoubleOrNull() ?: 10.0
    val months = calculateAgeInMonths(pet.dateOfBirth)
    val ageYears = months / 12.0

    val ageCoeff = when {
        months < 12 -> 1.5
        ageYears < 7.0 -> 1.0
        else -> 0.85
    }

    val sterCoeff = if (pet.isSterilized) 1.0 else 1.1

    val activityCoeff = when (pet.activityLevel) {
        ActivityLevel.LOW -> 1.3
        ActivityLevel.MEDIUM -> 1.6
        ActivityLevel.HIGH -> 2.0
    }

    return (70.0 * weight.pow(0.75) * ageCoeff * sterCoeff * activityCoeff).toInt()
}

fun calculateTargetWater(pet: PetData): Int {
    val weight = pet.weight.toDoubleOrNull() ?: 10.0
    return (weight * 55.0).toInt()
}

fun calculateTargetWalks(pet: PetData): Int {
    val months = calculateAgeInMonths(pet.dateOfBirth)
    val ageYears = months / 12.0
    return when {
        months < 12 -> (months * 10).coerceAtLeast(30) / 30
        ageYears < 7.0 -> 3
        else -> 2
    }
}

fun calculateTargetSleep(pet: PetData): Int {
    val months = calculateAgeInMonths(pet.dateOfBirth)
    val ageYears = months / 12.0
    return when {
        months < 12 -> 18
        ageYears < 7.0 -> 13
        else -> 17
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }
            PetTheme(darkTheme = isDarkTheme) {
                var currentScreen by rememberSaveable { mutableStateOf(AppScreen.WELCOME) }
                var registeredEmail by rememberSaveable { mutableStateOf("") }
                var registeredPassword by rememberSaveable { mutableStateOf("") }

                val userPetsStore = remember { mutableStateMapOf<String, MutableList<PetData>>() }
                var selectedPetIndex by rememberSaveable { mutableIntStateOf(0) }
                var tempPetData by remember { mutableStateOf(PetData()) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        AppScreen.WELCOME -> {
                            WelcomeScreen(
                                onStartSetupClick = {
                                    currentScreen = AppScreen.CREATE_PROFILE
                                }
                            )
                        }
                        AppScreen.CREATE_PROFILE -> {
                            CreateProfileScreen(
                                onBackClick = {
                                    currentScreen = AppScreen.WELCOME
                                },
                                onCreateProfileSuccess = { email, password ->
                                    registeredEmail = email
                                    registeredPassword = password
                                    if (!userPetsStore.containsKey(email)) {
                                        userPetsStore[email] = mutableListOf()
                                    }
                                    currentScreen = AppScreen.USER_LOGIN
                                }
                            )
                        }
                        AppScreen.USER_LOGIN -> {
                            UserLoginScreen(
                                onBackClick = {
                                    currentScreen = AppScreen.CREATE_PROFILE
                                },
                                onLoginClick = { email, password ->
                                    val isMatch = email.trim().equals(registeredEmail, ignoreCase = true) &&
                                            password == registeredPassword
                                    if (isMatch) {
                                        val pets = userPetsStore[registeredEmail]
                                        if (pets.isNullOrEmpty()) {
                                            tempPetData = PetData()
                                            currentScreen = AppScreen.PET_PROFILE
                                        } else {
                                            selectedPetIndex = 0
                                            currentScreen = AppScreen.PET_DASHBOARD
                                        }
                                    }
                                    isMatch
                                }
                            )
                        }
                        AppScreen.PET_PROFILE -> {
                            PetProfileScreen(
                                initialData = tempPetData,
                                onBackClick = {
                                    val pets = userPetsStore[registeredEmail]
                                    currentScreen = if (!pets.isNullOrEmpty()) {
                                        AppScreen.PET_DASHBOARD
                                    } else {
                                        AppScreen.USER_LOGIN
                                    }
                                },
                                onNextClick = { photoUri, name, breed, gender, dob ->
                                    tempPetData = tempPetData.copy(
                                        photoUri = photoUri,
                                        petName = name,
                                        breed = breed,
                                        gender = gender,
                                        dateOfBirth = dob
                                    )
                                    currentScreen = AppScreen.PET_PARAMETERS
                                }
                            )
                        }
                        AppScreen.PET_PARAMETERS -> {
                            PetParametersScreen(
                                initialData = tempPetData,
                                onBackClick = {
                                    currentScreen = AppScreen.PET_PROFILE
                                },
                                onGeneratePlanClick = { weight, activity, isSterilized ->
                                    val finalPet = tempPetData.copy(
                                        weight = weight,
                                        activityLevel = activity,
                                        isSterilized = isSterilized,
                                        currentCalories = 0,
                                        currentWater = 0,
                                        currentWalks = 0,
                                        currentSleep = 0
                                    )
                                    val petsList = userPetsStore.getOrPut(registeredEmail) { mutableListOf() }
                                    petsList.add(finalPet)
                                    selectedPetIndex = petsList.size - 1
                                    currentScreen = AppScreen.PET_DASHBOARD
                                }
                            )
                        }
                        AppScreen.PET_DASHBOARD -> {
                            val petsList = userPetsStore[registeredEmail] ?: mutableListOf()
                            MainTabScreen(
                                pets = petsList,
                                selectedIndex = selectedPetIndex,
                                onSelectPetIndex = { newIndex ->
                                    selectedPetIndex = newIndex
                                },
                                onUpdatePetData = { updatedPet ->
                                    val pets = userPetsStore[registeredEmail]
                                    if (pets != null && selectedPetIndex in pets.indices) {
                                        pets[selectedPetIndex] = updatedPet
                                    }
                                },
                                onAddPetClick = {
                                    tempPetData = PetData()
                                    currentScreen = AppScreen.PET_PROFILE
                                },
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = { dark -> isDarkTheme = dark }
                            )
                        }
                    }
                }
            }
        }
    }
}
