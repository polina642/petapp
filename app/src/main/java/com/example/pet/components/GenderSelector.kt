package com.example.pet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pet.Gender
import com.example.pet.R
import com.example.pet.ui.theme.ButtonDarkBlue
import com.example.pet.ui.theme.PawBeige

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
