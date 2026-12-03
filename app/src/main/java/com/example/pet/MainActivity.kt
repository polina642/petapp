package com.example.pet

import android.app.DatePickerDialog
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.ui.theme.BackgroundBlue
import com.example.pet.ui.theme.ButtonDarkBlue
import com.example.pet.ui.theme.PawBeige
import com.example.pet.ui.theme.PetTheme
import java.util.Calendar
import java.util.Locale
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

@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    onStartSetupClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlue),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_paw),
                contentDescription = null,
                modifier = Modifier.size(150.dp)
            )

            Spacer(modifier = Modifier.height(64.dp))

            Button(
                onClick = onStartSetupClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonDarkBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 36.dp, vertical = 16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.start_setup),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Normal
                    )
                )
            }
        }
    }
}

@Composable
fun CreateProfileScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onCreateProfileSuccess: (String, String) -> Unit = { _, _ -> }
) {
    BackHandler {
        onBackClick()
    }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var isConfirmPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlue),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 56.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stringResource(id = R.string.step_1_of_4),
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(id = R.string.profile_creation),
                fontSize = 32.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar (1/4 filled)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(100))
                    .background(Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.25f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100))
                        .background(PawBeige)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CustomInputField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.email),
                    keyboardType = KeyboardType.Email
                )

                CustomInputField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.password),
                    isPassword = true,
                    isPasswordVisible = isPasswordVisible,
                    onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible }
                )

                CustomInputField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.confirm_password),
                    isPassword = true,
                    isPasswordVisible = isConfirmPasswordVisible,
                    onTogglePasswordVisibility = { isConfirmPasswordVisible = !isConfirmPasswordVisible }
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

            Spacer(modifier = Modifier.height(36.dp))

            val emptyFieldsError = stringResource(id = R.string.fill_all_fields)
            val mismatchError = stringResource(id = R.string.passwords_dont_match)

            Button(
                onClick = {
                    when {
                        email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
                            errorMessage = emptyFieldsError
                        }
                        password != confirmPassword -> {
                            errorMessage = mismatchError
                        }
                        else -> {
                            errorMessage = null
                            onCreateProfileSuccess(email.trim(), password)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonDarkBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.create_profile),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun UserLoginScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onLoginClick: (String, String) -> Boolean = { _, _ -> false },
    onRecoverClick: () -> Unit = {}
) {
    BackHandler {
        onBackClick()
    }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val fillFieldsError = stringResource(id = R.string.fill_all_fields)
    val invalidCredsError = stringResource(id = R.string.invalid_credentials)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlue),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 56.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stringResource(id = R.string.step_2_of_4),
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(id = R.string.user_login),
                fontSize = 32.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar (2/4 filled = 50%)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(100))
                    .background(Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.50f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100))
                        .background(PawBeige)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CustomInputField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.email),
                    keyboardType = KeyboardType.Email
                )

                CustomInputField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.password),
                    isPassword = true,
                    isPasswordVisible = isPasswordVisible,
                    onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible }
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

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = {
                    errorMessage = if (email.isBlank() || password.isBlank()) {
                        fillFieldsError
                    } else {
                        val isSuccess = onLoginClick(email, password)
                        if (!isSuccess) invalidCredsError else null
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonDarkBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.login_button),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val annotatedText = buildAnnotatedString {
                append(stringResource(id = R.string.forgot_password))
                append(" ")
                withStyle(
                    style = SpanStyle(
                        fontStyle = FontStyle.Italic,
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Normal
                    )
                ) {
                    append(stringResource(id = R.string.recover))
                }
            }

            Text(
                text = annotatedText,
                fontSize = 16.sp,
                color = ButtonDarkBlue,
                modifier = Modifier.clickable {
                    onRecoverClick()
                }
            )
        }
    }
}

@Composable
fun PetProfileScreen(
    modifier: Modifier = Modifier,
    initialData: PetData = PetData(),
    onBackClick: () -> Unit = {},
    onNextClick: (photoUri: Uri?, name: String, breed: String, gender: Gender, dob: String) -> Unit = { _, _, _, _, _ -> }
) {
    BackHandler {
        onBackClick()
    }

    val context = LocalContext.current

    var selectedImageUri by rememberSaveable { mutableStateOf(initialData.photoUri) }
    var petName by rememberSaveable { mutableStateOf(initialData.petName) }
    var breed by rememberSaveable { mutableStateOf(initialData.breed) }
    var selectedGender by rememberSaveable { mutableStateOf<Gender?>(initialData.gender) }
    var dateOfBirth by rememberSaveable { mutableStateOf(initialData.dateOfBirth) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    val calendar = Calendar.getInstance()
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dateOfBirth = String.format(Locale.getDefault(), "%02d.%02d.%04d", dayOfMonth, month + 1, year)
                errorMessage = null
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val bitmap = remember(selectedImageUri) {
        selectedImageUri?.let { uri ->
            try {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
            } catch (_: Exception) {
                null
            }
        }
    }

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
                text = stringResource(id = R.string.step_3_of_4),
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(id = R.string.profile),
                fontSize = 32.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Normal,
                color = ButtonDarkBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar (3/4 filled = 75%)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(100))
                    .background(Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100))
                        .background(PawBeige)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Pet photo picker circle
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(Color(0xFFF7E5C8))
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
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
                        tint = Color.Unspecified,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CustomInputField(
                    value = petName,
                    onValueChange = {
                        petName = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.pet_name)
                )

                CustomInputField(
                    value = breed,
                    onValueChange = {
                        breed = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.breed)
                )

                GenderSelector(
                    selectedGender = selectedGender,
                    onGenderSelected = {
                        selectedGender = it
                        errorMessage = null
                    }
                )

                CustomInputField(
                    value = dateOfBirth,
                    onValueChange = {
                        dateOfBirth = it
                        errorMessage = null
                    },
                    placeholder = stringResource(id = R.string.date_of_birth),
                    trailingIconRes = R.drawable.ic_calendar,
                    readOnly = true,
                    onClick = { datePickerDialog.show() }
                )
            }

            errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            val fillRequiredError = stringResource(id = R.string.fill_required_fields)

            Button(
                onClick = {
                    val currentGender = selectedGender
                    if (petName.isBlank() || dateOfBirth.isBlank() || currentGender == null) {
                        errorMessage = fillRequiredError
                    } else {
                        errorMessage = null
                        onNextClick(selectedImageUri, petName.trim(), breed.trim(), currentGender, dateOfBirth.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonDarkBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.next),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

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

@Composable
fun DashboardCard(
    modifier: Modifier = Modifier,
    title: String,
    valueText: String,
    progressFraction: Float,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = ButtonDarkBlue,
                fontWeight = FontWeight.Normal
            )

            Text(
                text = valueText,
                fontSize = 16.sp,
                color = ButtonDarkBlue,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(100))
                    .background(Color(0xFFEBF3FA))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100))
                        .background(PawBeige)
                )
            }
        }
    }
}

@Composable
fun TaskCard(
    task: TaskItem,
    onToggleCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = task.time,
                fontSize = 16.sp,
                color = ButtonDarkBlue,
                fontWeight = FontWeight.Normal
            )

            Text(
                text = task.title,
                fontSize = 18.sp,
                color = ButtonDarkBlue,
                fontWeight = FontWeight.Normal
            )
        }

        Button(
            onClick = onToggleCompleted,
            colors = ButtonDefaults.buttonColors(
                containerColor = ButtonDarkBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.completed),
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
fun ActivityLevelSelector(
    selectedLevel: ActivityLevel,
    onLevelSelected: (ActivityLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(id = R.string.activity_level),
            fontSize = 18.sp,
            color = ButtonDarkBlue,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .background(
                        if (selectedLevel == ActivityLevel.LOW) PawBeige else Color.Transparent
                    )
                    .clickable { onLevelSelected(ActivityLevel.LOW) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.activity_low),
                    fontSize = 18.sp,
                    color = ButtonDarkBlue,
                    fontWeight = FontWeight.Normal
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (selectedLevel == ActivityLevel.MEDIUM) Color(0xFFF3DEBA) else Color.Transparent
                    )
                    .clickable { onLevelSelected(ActivityLevel.MEDIUM) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.activity_medium),
                    fontSize = 18.sp,
                    color = ButtonDarkBlue,
                    fontWeight = FontWeight.Normal
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .background(
                        if (selectedLevel == ActivityLevel.HIGH) Color(0xFFE0C49F) else Color.Transparent
                    )
                    .clickable { onLevelSelected(ActivityLevel.HIGH) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.activity_high),
                    fontSize = 18.sp,
                    color = ButtonDarkBlue,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun SterilizationRow(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(id = R.string.sterilization),
            fontSize = 18.sp,
            color = ButtonDarkBlue,
            fontWeight = FontWeight.Normal
        )

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PawBeige,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFD9E2EC),
                uncheckedBorderColor = Color.Transparent,
                checkedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
fun GenderSelector(
    selectedGender: Gender?,
    onGenderSelected: (Gender) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(id = R.string.gender),
            fontSize = 18.sp,
            color = ButtonDarkBlue,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .background(
                        if (selectedGender == Gender.BOY) ButtonDarkBlue else Color.Transparent
                    )
                    .clickable { onGenderSelected(Gender.BOY) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.boy),
                    fontSize = 18.sp,
                    color = if (selectedGender == Gender.BOY) Color.White else ButtonDarkBlue,
                    fontWeight = FontWeight.Normal
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .background(
                        if (selectedGender == Gender.GIRL) PawBeige else Color.Transparent
                    )
                    .clickable { onGenderSelected(Gender.GIRL) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.girl),
                    fontSize = 18.sp,
                    color = ButtonDarkBlue,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun CustomInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: () -> Unit = {},
    trailingIconRes: Int? = null,
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Box(modifier = modifier.fillMaxWidth()) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            placeholder = {
                Text(
                    text = placeholder,
                    fontSize = 18.sp,
                    color = ButtonDarkBlue
                )
            },
            singleLine = true,
            visualTransformation = if (isPassword && !isPasswordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            trailingIcon = when {
                isPassword -> {
                    {
                        IconButton(onClick = onTogglePasswordVisibility) {
                            Icon(
                                painter = painterResource(
                                    id = if (isPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_slash
                                ),
                                contentDescription = null,
                                tint = ButtonDarkBlue
                            )
                        }
                    }
                }
                trailingIconRes != null -> {
                    {
                        Icon(
                            painter = painterResource(id = trailingIconRes),
                            contentDescription = null,
                            tint = ButtonDarkBlue,
                            modifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier
                        )
                    }
                }
                else -> null
            },
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedTextColor = ButtonDarkBlue,
                unfocusedTextColor = ButtonDarkBlue
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 18.sp,
                color = ButtonDarkBlue
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (onClick != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { onClick() }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    PetTheme {
        WelcomeScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun CreateProfileScreenPreview() {
    PetTheme {
        CreateProfileScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun UserLoginScreenPreview() {
    PetTheme {
        UserLoginScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun PetProfileScreenPreview() {
    PetTheme {
        PetProfileScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun PetParametersScreenPreview() {
    PetTheme {
        PetParametersScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun PetDashboardScreenPreview() {
    PetTheme {
        PetDashboardScreen()
    }
}

@Composable
fun MainTabScreen(
    modifier: Modifier = Modifier,
    pets: List<PetData>,
    selectedIndex: Int,
    onSelectPetIndex: (Int) -> Unit,
    onUpdatePetData: (PetData) -> Unit,
    onAddPetClick: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit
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
                        onToggleTheme = onToggleTheme
                    )
                }
            }
        }
    }
}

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

@Composable
fun HealthMedicalScreen(
    modifier: Modifier = Modifier,
    onCategoryClick: (String) -> Unit
) {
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
                text = "Здоров'я та медкарта",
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
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Листопад",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ButtonDarkBlue
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд").forEach { day ->
                            Text(text = day, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ButtonDarkBlue)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    val weeks = listOf(
                        listOf("", "", "1", "2", "3", "4", "5"),
                        listOf("6", "7", "8", "9", "10", "11", "12"),
                        listOf("13", "14", "15", "16", "17", "18", "19"),
                        listOf("20", "21", "22", "23", "24", "25", "26"),
                        listOf("27", "28", "29", "30", "", "", "")
                    )

                    weeks.forEach { week ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            week.forEach { d ->
                                Box(
                                    modifier = Modifier.size(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (d.isNotEmpty()) {
                                        Text(
                                            text = d,
                                            fontSize = 16.sp,
                                            color = ButtonDarkBlue,
                                            fontWeight = if (d == "15" || d == "16") FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val categories = listOf(
                "Щеплення" to "Наступне: 15.11.2026",
                "Обробки" to "Через 12 днів",
                "Гігієна" to "",
                "Візити до лікаря" to ""
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { (title, subtitle) ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .clickable { onCategoryClick(title) }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ButtonDarkBlue
                                )
                                if (subtitle.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = subtitle,
                                        fontSize = 13.sp,
                                        color = Color(0xFF666666)
                                    )
                                }
                            }
                            Text(
                                text = ">",
                                fontSize = 20.sp,
                                color = ButtonDarkBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun NewRecordScreen(
    modifier: Modifier = Modifier,
    category: String,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    var titleInput by remember { mutableStateOf("Нобівак DHPPi") }
    var dateInput by remember { mutableStateOf("15.05.2026") }
    var autoReminder by remember { mutableStateOf(false) }
    var repeatValue by remember { mutableStateOf("12") }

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "< Назад",
                    fontSize = 16.sp,
                    color = ButtonDarkBlue,
                    modifier = Modifier.clickable { onBackClick() }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Новий запис: $category",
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Назва препарату/процедури", fontSize = 16.sp, color = ButtonDarkBlue)
                        TextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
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

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Дата проведення", fontSize = 16.sp, color = ButtonDarkBlue)
                        TextField(
                            value = dateInput,
                            onValueChange = { dateInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_calendar),
                                    contentDescription = null,
                                    tint = ButtonDarkBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF9F1E6),
                                unfocusedContainerColor = Color(0xFFF9F1E6),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Автоматичне нагадування", fontSize = 16.sp, color = ButtonDarkBlue)
                        Switch(
                            checked = autoReminder,
                            onCheckedChange = { autoReminder = it }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Повторити через:", fontSize = 16.sp, color = ButtonDarkBlue)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextField(
                                value = repeatValue,
                                onValueChange = { repeatValue = it },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF9F1E6),
                                    unfocusedContainerColor = Color(0xFFF9F1E6),
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                )
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF9F1E6))
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Місяців", fontSize = 16.sp, color = ButtonDarkBlue)
                                    Text(text = "v", fontSize = 14.sp, color = ButtonDarkBlue)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSaveClick,
                colors = ButtonDefaults.buttonColors(containerColor = ButtonDarkBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Зберегти запис",
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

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
