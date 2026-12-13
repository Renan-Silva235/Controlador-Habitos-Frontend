package com.renansilva235.controlador_habitos.presentation.screens.auth

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import com.renansilva235.controlador_habitos.viewModel.auth.LoginViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.renansilva235.controlador_habitos.security.TokenStorage

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onNavigateToVerification: (String) -> Unit = {},
    onNavigateToRegister: () -> Unit = {},
    onNavigateToForgotPassword: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: LoginViewModel = viewModel(
        factory = viewModelFactory {
            initializer { LoginViewModel(TokenStorage(context)) }
        }
    )
    var passwordVisible by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.loginSuccess) {
        if (viewModel.loginSuccess) {
            onLoginSuccess()
            viewModel.clearFields()
        }
    }

    LaunchedEffect(viewModel.emailNotVerified) {
        if (viewModel.emailNotVerified) {
            val targetEmail = viewModel.email
            onNavigateToVerification(targetEmail)
            viewModel.clearFields()
        }
    }

    LaunchedEffect(viewModel.loginError) {
        if (viewModel.loginError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.loginError.asString(context)
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = colorResource(R.color.background)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorResource(R.color.background))
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = if (isLandscape) 16.dp else 24.dp
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            LoginBannerCard(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(if (isLandscape) 0.5f else 1f)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = if (isLandscape) 2 else 1,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    LoginTextField(
                        label = stringResource(R.string.email),
                        placeholder = stringResource(R.string.email_placeholder),
                        value = viewModel.email,
                        onValueChange = { viewModel.email = it.lowercase() },
                        isError = viewModel.emailError,
                        errorMessage = stringResource(
                            if (viewModel.emailRequiredError) {
                                R.string.email_required
                            } else {
                                R.string.email_error
                            }
                        )
                    )

                    LoginTextField(
                        label = stringResource(R.string.password),
                        placeholder = stringResource(R.string.password_placeholder),
                        value = viewModel.password,
                        onValueChange = { viewModel.password = it },
                        isError = viewModel.passwordError,
                        errorMessage = stringResource(
                            if (viewModel.passwordRequiredError) {
                                R.string.password_required
                            } else {
                                R.string.password_error
                            }
                        ),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null
                                )
                            }
                        }
                    )

                    RememberMeRow(
                        checked = viewModel.rememberMe,
                        onCheckedChange = { viewModel.rememberMe = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Button(
                        onClick = { viewModel.login() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.primary),
                            contentColor = Color.White
                        ),
                        enabled = !viewModel.isLoading
                    ) {
                        Text(
                            text = if (viewModel.isLoading) {
                                stringResource(R.string.logging_in).uppercase()
                            } else {
                                stringResource(R.string.open).uppercase()
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = stringResource(R.string.forgot_password),
                        color = colorResource(R.color.primary),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickable { onNavigateToForgotPassword() }
                            .padding(8.dp)
                    )

                    Text(
                        text = stringResource(R.string.no_account),
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .alpha(0.5f),
                        style = MaterialTheme.typography.labelLarge
                    )

                    Button(
                        onClick = { onNavigateToRegister() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.backgroundBannerColor),
                            contentColor = colorResource(R.color.primary)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.register_button),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// banner da tela de login
@Composable
fun LoginBannerCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(colorResource(R.color.backgroundBannerColor))
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .border(1.5.dp, colorResource(R.color.primary), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(1.5.dp, colorResource(R.color.primary), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .border(1.5.dp, colorResource(R.color.primary), CircleShape)
                )
            }
        }

        Text(
            text = stringResource(R.string.app_name)
                .uppercase()
                .replaceFirst(" ", "\n"),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = colorResource(R.color.second)
        )

        Text(
            text = stringResource(R.string.login_subtitle),
            color = colorResource(R.color.text_primary),
            modifier = Modifier.alpha(0.6f)
        )
    }
}

// campo de texto com label e mensagem de erro
@Composable
fun LoginTextField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    errorMessage: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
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
            singleLine = true,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon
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

// linha "Mantenha-me conectado"
@Composable
fun RememberMeRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colorResource(R.color.backgroundBannerColor))
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = colorResource(R.color.primary),
                uncheckedColor = colorResource(R.color.text_primary),
                checkmarkColor = colorResource(R.color.background)
            )
        )

        Text(
            text = stringResource(R.string.remember_me),
            color = colorResource(R.color.primary),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}