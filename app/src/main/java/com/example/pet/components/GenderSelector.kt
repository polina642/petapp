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
import androidx.compose.material3.MaterialTheme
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

@Composable
fun GenderSelector(
    selectedGender: Gender?,
    onGenderSelected: (Gender) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardColor = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(id = R.string.gender),
            fontSize = 18.sp,
            color = textColor,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(cardColor)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .background(
                        if (selectedGender == Gender.BOY) primaryColor else Color.Transparent
                    )
                    .clickable { onGenderSelected(Gender.BOY) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.boy),
                    fontSize = 18.sp,
                    color = if (selectedGender == Gender.BOY) MaterialTheme.colorScheme.onPrimary else textColor,
                    fontWeight = FontWeight.Normal
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .background(
                        if (selectedGender == Gender.GIRL) secondaryColor else Color.Transparent
                    )
                    .clickable { onGenderSelected(Gender.GIRL) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.girl),
                    fontSize = 18.sp,
                    color = if (selectedGender == Gender.GIRL) MaterialTheme.colorScheme.onSecondary else textColor,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}
