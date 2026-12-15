package com.example.pet

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pet.screens.CreateProfileScreen
import com.example.pet.screens.MainTabScreen
import com.example.pet.screens.PetParametersScreen
import com.example.pet.screens.PetProfileScreen
import com.example.pet.screens.UserLoginScreen
import com.example.pet.screens.WelcomeScreen
import com.example.pet.ui.theme.PetTheme
import com.example.pet.ui.viewmodel.AuthViewModel
import org.json.JSONArray
import org.json.JSONObject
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
    var weightHistory: List<Float> = emptyList()
)

data class TaskItem(
    val id: Int,
    val time: String,
    val title: String,
    var isCompleted: Boolean = false
)

private fun serializePets(pets: List<PetData>): String {
    val array = JSONArray()
    for (pet in pets) {
        val obj = JSONObject()
        obj.put("photoUri", pet.photoUri?.toString() ?: "")
        obj.put("petName", pet.petName)
        obj.put("breed", pet.breed)
        obj.put("gender", pet.gender.name)
        obj.put("dateOfBirth", pet.dateOfBirth)
        obj.put("weight", pet.weight)
        obj.put("activityLevel", pet.activityLevel.name)
        obj.put("isSterilized", pet.isSterilized)
        obj.put("currentCalories", pet.currentCalories)
        obj.put("currentWater", pet.currentWater)
        obj.put("currentWalks", pet.currentWalks)
        obj.put("currentSleep", pet.currentSleep)
        val historyArray = JSONArray()
        for (w in pet.weightHistory) {
            historyArray.put(w.toDouble())
        }
        obj.put("weightHistory", historyArray)
        array.put(obj)
    }
    return array.toString()
}

private fun deserializePets(jsonStr: String?): MutableList<PetData> {
    if (jsonStr.isNullOrBlank()) return mutableListOf()
    val list = mutableListOf<PetData>()
    try {
        val array = JSONArray(jsonStr)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val uriStr = obj.optString("photoUri", "")
            val photoUri = if (uriStr.isNotBlank()) Uri.parse(uriStr) else null
            val petName = obj.optString("petName", "")
            val breed = obj.optString("breed", "")
            val genderStr = obj.optString("gender", Gender.BOY.name)
            val gender = try { Gender.valueOf(genderStr) } catch (_: Exception) { Gender.BOY }
            val dateOfBirth = obj.optString("dateOfBirth", "")
            val weight = obj.optString("weight", "")
            val actStr = obj.optString("activityLevel", ActivityLevel.MEDIUM.name)
            val activityLevel = try { ActivityLevel.valueOf(actStr) } catch (_: Exception) { ActivityLevel.MEDIUM }
            val isSterilized = obj.optBoolean("isSterilized", false)
            val currentCalories = obj.optInt("currentCalories", 0)
            val currentWater = obj.optInt("currentWater", 0)
            val currentWalks = obj.optInt("currentWalks", 0)
            val currentSleep = obj.optInt("currentSleep", 0)
            val weightHistory = mutableListOf<Float>()
            val historyArray = obj.optJSONArray("weightHistory")
            if (historyArray != null) {
                for (j in 0 until historyArray.length()) {
                    weightHistory.add(historyArray.getDouble(j).toFloat())
                }
            }
            list.add(
                PetData(
                    photoUri = photoUri,
                    petName = petName,
                    breed = breed,
                    gender = gender,
                    dateOfBirth = dateOfBirth,
                    weight = weight,
                    activityLevel = activityLevel,
                    isSterilized = isSterilized,
                    currentCalories = currentCalories,
                    currentWater = currentWater,
                    currentWalks = currentWalks,
                    currentSleep = currentSleep,
                    weightHistory = weightHistory
                )
            )
        }
    } catch (_: Exception) {}
    return list
}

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
            val authViewModel: AuthViewModel = viewModel()
            val context = LocalContext.current
            val petsPrefs = remember { context.getSharedPreferences("user_pets_store_prefs", Context.MODE_PRIVATE) }

            PetTheme(darkTheme = isDarkTheme) {
                val initialScreen = remember {
                    if (authViewModel.isUserLoggedIn()) {
                        val savedScreenName = authViewModel.getSavedLastScreen()
                        val savedScreen = savedScreenName?.let { name ->
                            try { AppScreen.valueOf(name) } catch (_: Exception) { null }
                        }
                        savedScreen ?: AppScreen.PET_DASHBOARD
                    } else {
                        AppScreen.WELCOME
                    }
                }
                var currentScreen by rememberSaveable { mutableStateOf(initialScreen) }
                var registeredEmail by rememberSaveable {
                    mutableStateOf(authViewModel.getCurrentUserEmail() ?: "")
                }
                var registeredPassword by rememberSaveable { mutableStateOf("") }

                val userPetsStore = remember { mutableStateMapOf<String, MutableList<PetData>>() }
                var selectedPetIndex by rememberSaveable { mutableIntStateOf(0) }
                var tempPetData by remember { mutableStateOf(PetData()) }

                val activeUserEmail = (authViewModel.getCurrentUserEmail() ?: registeredEmail).trim().lowercase()
                if (activeUserEmail.isNotBlank() && !userPetsStore.containsKey(activeUserEmail)) {
                    val savedJson = petsPrefs.getString("pets_$activeUserEmail", null)
                    val loadedPets = deserializePets(savedJson)
                    userPetsStore[activeUserEmail] = loadedPets
                }

                fun saveCurrentAccountPets() {
                    if (activeUserEmail.isNotBlank()) {
                        val list = userPetsStore[activeUserEmail] ?: emptyList()
                        petsPrefs.edit().putString("pets_$activeUserEmail", serializePets(list)).apply()
                    }
                }

                LaunchedEffect(currentScreen) {
                    if (authViewModel.isUserLoggedIn()) {
                        authViewModel.saveLastScreen(currentScreen.name)
                    }
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            val isForward = targetState.ordinal > initialState.ordinal
                            if (isForward) {
                                (slideInHorizontally(
                                    animationSpec = tween(durationMillis = 300),
                                    initialOffsetX = { fullWidth -> fullWidth }
                                ) + fadeIn(animationSpec = tween(durationMillis = 300))).togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = tween(durationMillis = 300),
                                        targetOffsetX = { fullWidth -> -fullWidth / 3 }
                                    ) + fadeOut(animationSpec = tween(durationMillis = 300))
                                )
                            } else {
                                (slideInHorizontally(
                                    animationSpec = tween(durationMillis = 300),
                                    initialOffsetX = { fullWidth -> -fullWidth / 3 }
                                ) + fadeIn(animationSpec = tween(durationMillis = 300))).togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = tween(durationMillis = 300),
                                        targetOffsetX = { fullWidth -> fullWidth }
                                    ) + fadeOut(animationSpec = tween(durationMillis = 300))
                                )
                            }
                        },
                        label = "ScreenTransition"
                    ) { targetScreen ->
                        when (targetScreen) {
                            AppScreen.WELCOME -> {
                                WelcomeScreen(
                                    onStartSetupClick = {
                                        currentScreen = AppScreen.CREATE_PROFILE
                                    }
                                )
                            }
                            AppScreen.CREATE_PROFILE -> {
                                CreateProfileScreen(
                                    authViewModel = authViewModel,
                                    onBackClick = {
                                        currentScreen = AppScreen.WELCOME
                                    },
                                    onCreateProfileSuccess = { email, password ->
                                        val cleanEmail = email.trim().lowercase()
                                        registeredEmail = cleanEmail
                                        registeredPassword = password
                                        val pets = userPetsStore.getOrPut(cleanEmail) {
                                            deserializePets(petsPrefs.getString("pets_$cleanEmail", null))
                                        }
                                        if (pets.isNotEmpty()) {
                                            selectedPetIndex = 0
                                            currentScreen = AppScreen.PET_DASHBOARD
                                        } else {
                                            tempPetData = PetData()
                                            currentScreen = AppScreen.PET_PROFILE
                                        }
                                    },
                                    onNavigateToLogin = {
                                        currentScreen = AppScreen.USER_LOGIN
                                    }
                                )
                            }
                            AppScreen.USER_LOGIN -> {
                                UserLoginScreen(
                                    authViewModel = authViewModel,
                                    onBackClick = {
                                        currentScreen = AppScreen.CREATE_PROFILE
                                    },
                                    onLoginClick = { email, password ->
                                        registeredEmail = email.trim().lowercase()
                                        registeredPassword = password
                                        true
                                    },
                                    onLoginSuccess = {
                                        val activeEmail = (authViewModel.getCurrentUserEmail() ?: registeredEmail).trim().lowercase()
                                        val pets = userPetsStore.getOrPut(activeEmail) {
                                            deserializePets(petsPrefs.getString("pets_$activeEmail", null))
                                        }
                                        if (pets.isNotEmpty()) {
                                            selectedPetIndex = 0
                                            currentScreen = AppScreen.PET_DASHBOARD
                                        } else {
                                            tempPetData = PetData()
                                            currentScreen = AppScreen.PET_PROFILE
                                        }
                                    }
                                )
                            }
                            AppScreen.PET_PROFILE -> {
                                PetProfileScreen(
                                    initialData = tempPetData,
                                    onBackClick = {
                                        val activeEmail = (authViewModel.getCurrentUserEmail() ?: registeredEmail).trim().lowercase()
                                        val pets = userPetsStore[activeEmail]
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
                                            currentSleep = 0,
                                            weightHistory = if (weight.toFloatOrNull() != null) listOf(weight.toFloat()) else emptyList()
                                        )
                                        val activeEmail = (authViewModel.getCurrentUserEmail() ?: registeredEmail).trim().lowercase()
                                        val petsList = userPetsStore.getOrPut(activeEmail) { mutableListOf() }
                                        petsList.add(finalPet)
                                        selectedPetIndex = petsList.size - 1
                                        saveCurrentAccountPets()
                                        currentScreen = AppScreen.PET_DASHBOARD
                                    }
                                )
                            }
                            AppScreen.PET_DASHBOARD -> {
                                val activeEmail = (authViewModel.getCurrentUserEmail() ?: registeredEmail).trim().lowercase()
                                val petsList = userPetsStore[activeEmail] ?: mutableListOf()
                                MainTabScreen(
                                    pets = petsList,
                                    selectedIndex = selectedPetIndex,
                                    onSelectPetIndex = { newIndex ->
                                        selectedPetIndex = newIndex
                                    },
                                    onUpdatePetData = { updatedPet ->
                                        val pets = userPetsStore[activeEmail]
                                        if (pets != null && selectedPetIndex in pets.indices) {
                                            pets[selectedPetIndex] = updatedPet
                                            saveCurrentAccountPets()
                                        }
                                    },
                                    onAddPetClick = {
                                        tempPetData = PetData()
                                        currentScreen = AppScreen.PET_PROFILE
                                    },
                                    isDarkTheme = isDarkTheme,
                                    onToggleTheme = { dark -> isDarkTheme = dark },
                                    onLogoutClick = {
                                        authViewModel.logout {
                                            registeredEmail = ""
                                            registeredPassword = ""
                                            currentScreen = AppScreen.WELCOME
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
