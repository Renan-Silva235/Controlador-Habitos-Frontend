package com.renansilva235.controlador_habitos.presentation.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.UserApi
import com.renansilva235.controlador_habitos.presentation.components.BackButton
import com.renansilva235.controlador_habitos.presentation.screens.profile.components.ProfileHeaderCard
import com.renansilva235.controlador_habitos.presentation.screens.profile.components.ProfileMenuItem
import com.renansilva235.controlador_habitos.security.TokenStorage
import com.renansilva235.controlador_habitos.viewModel.profile.ProfileViewModel

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onOpenArchivedHabits: () -> Unit,
    onLogout: () -> Unit,
    onOpenHowItWorks: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenTerms: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: ProfileViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val tokenStorage = TokenStorage(context)
                ProfileViewModel(UserApi.create(tokenStorage))
            }
        }
    )

    LaunchedEffect(Unit) {
        viewModel.loadUser()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.background))
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackButton(onClick = onBack)

        Text(
            text = stringResource(R.string.profile_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.second)
        )

        viewModel.user?.let { user ->
            ProfileHeaderCard(name = user.name, email = user.email)
        }

        ProfileMenuItem(
            icon = Icons.Outlined.Archive,
            title = stringResource(R.string.archived_habits_title),
            onClick = onOpenArchivedHabits
        )

        ProfileMenuItem(
            icon = Icons.Outlined.Info,
            title = stringResource(R.string.profile_how_it_works),
            onClick = onOpenHowItWorks
        )

        ProfileMenuItem(
            icon = Icons.Outlined.GpsFixed,
            title = stringResource(R.string.settings),
            onClick = onOpenSettings
        )

        ProfileMenuItem(
            icon = Icons.Outlined.Info,
            title = stringResource(R.string.terms_link),
            onClick = onOpenTerms
        )

        ProfileMenuItem(
            icon = Icons.Outlined.Lock,
            title = stringResource(R.string.privacy_policy),
            onClick = onOpenPrivacy
        )

        ProfileMenuItem(
            icon = Icons.AutoMirrored.Outlined.Logout,
            title = stringResource(R.string.logout),
            onClick = onLogout,
            isDestructive = true
        )
    }
}