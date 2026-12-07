package com.renansilva235.controlador_habitos.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.renansilva235.controlador_habitos.R

@Composable
fun BackButton(onClick: () -> Unit = {}){
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable {
            onClick()
        }
    ) {
        Text(
            text = "‹",
            style = MaterialTheme.typography.headlineMedium,
            color = colorResource(R.color.primary)

        )

        Text(
            text = stringResource(R.string.back),
            modifier = Modifier.padding(start = 8.dp),
            color = colorResource(R.color.primary)
        )
    }
}