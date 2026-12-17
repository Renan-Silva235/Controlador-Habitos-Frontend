package com.renansilva235.controlador_habitos.presentation.screens.habit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R

// campo de nome do hábito com label e mensagem de erro
@Composable
fun HabitNameField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    errorMessage: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.habit_name_label),
            color = colorResource(R.color.text_primary),
            fontSize = 14.sp
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    modifier = Modifier.alpha(0.5f)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = colorResource(R.color.primary),
                unfocusedBorderColor = colorResource(R.color.primary).copy(alpha = 0.2f),
                focusedTextColor = colorResource(R.color.text_primary),
                unfocusedTextColor = colorResource(R.color.text_primary),
            ),
            isError = isError,
            singleLine = true
        )

        if (isError) {
            Text(
                text = errorMessage,
                color = colorResource(R.color.fieldError),
                fontSize = 12.sp
            )
        }
    }
}