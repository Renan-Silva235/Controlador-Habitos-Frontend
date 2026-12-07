package com.renansilva235.controlador_habitos.presentation.screens.user

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.presentation.components.BackButton
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import com.renansilva235.controlador_habitos.viewModel.user.VerificationEmailViewModel
import java.util.Locale

@Composable
fun VerificationEmailScreen(
    viewModel: VerificationEmailViewModel = viewModel(),
    email: String,
    onNavigateBack: () -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val context = LocalContext.current

    LaunchedEffect(email) {
        viewModel.email = email
        viewModel.resetVerificationLimits()
    }

    LaunchedEffect(viewModel.verifySuccess) {
        if (viewModel.verifySuccess != StringValue.Empty) {
            Toast.makeText(
                context,
                viewModel.verifySuccess.asString(context),
                Toast.LENGTH_SHORT
            ).show()
            onNavigateBack()
        }
    }

    LaunchedEffect(viewModel.resendSuccess) {
        if (viewModel.resendSuccess != StringValue.Empty) {
            Toast.makeText(
                context,
                viewModel.resendSuccess.asString(context),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Scaffold(
        containerColor = colorResource(R.color.background)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .background(colorResource(R.color.background))
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = if (isLandscape) 16.dp else 50.dp
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BackButton(onNavigateBack)

            Text(
                text = stringResource(R.string.verify_email_label),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 35.sp
                ),
                modifier = Modifier.align(Alignment.Start),
                color = colorResource(R.color.second)
            )

            Spacer(Modifier.height(18.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = if (isLandscape) 2 else 1,
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EmailSentBannerCard(modifier = Modifier.fillMaxWidth())
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = maskEmail(email),
                        color = colorResource(R.color.primary),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OtpCodeInput(
                        code = viewModel.code,
                        onChangeCode = viewModel::onCodeChange,
                        modifier = Modifier.fillMaxWidth()
                    )

                    VerificationStatusRow(
                        remainingSeconds = viewModel.remainingSeconds,
                        remainingAttempts = viewModel.remainingAttempts,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (viewModel.verifyError != StringValue.Empty) {
                        Text(
                            text = viewModel.verifyError.asString(context),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = { viewModel.verifyCode() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.primary),
                            contentColor = Color.White
                        ),
                        enabled = !viewModel.isLoading
                    ) {
                        Text(
                            text = stringResource(R.string.verify_code_label),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.did_not_receive_code),
                        fontSize = 16.sp,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .alpha(0.5f)
                    )

                    TextButton(
                        onClick = { viewModel.resendCode() },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .background(colorResource(R.color.background)),
                        enabled = !viewModel.isLoading
                    ) {
                        Text(
                            text = stringResource(R.string.resend_code),
                            fontSize = 14.sp,
                            color = colorResource(R.color.primary),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// banner da tela de verificação
@Composable
fun EmailSentBannerCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.backgroundBannerColor))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Mail,
            contentDescription = null,
            tint = colorResource(R.color.primary),
            modifier = Modifier
                .padding(start = 14.dp)
                .size(42.dp)
        )
        Text(
            text = stringResource(R.string.verify_email_check_inbox_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                color = colorResource(R.color.second),
                fontWeight = FontWeight.Bold
            )
        )

        Text(
            text = stringResource(R.string.verify_email_check_inbox_subtitle),
            fontSize = 18.sp,
            modifier = Modifier.alpha(0.5f)
        )
    }
}
@Composable
fun OtpCodeInput(
    code: String,
    onChangeCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = code,
        onValueChange = { newValue ->
            if (newValue.length <= 6 && newValue.all { it.isDigit() }) {
                onChangeCode(newValue)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                repeat(6) { index ->
                    val char = code.getOrNull(index)?.toString() ?: "-"
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(width = 44.dp, height = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 1.dp,
                                color = Color.LightGray,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Text(text = char)
                    }
                }
            }
        }
    )
}

@Composable
fun VerificationStatusRow(
    remainingSeconds: Int,
    remainingAttempts: Int,
    modifier: Modifier = Modifier
) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

    Text(
        text = "Validade: $formattedTime  ·  Até $remainingAttempts tentativas",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

fun maskEmail(email: String): String {
    val clean = email.trim()
    val atIndex = clean.indexOf('@')
    if (atIndex <= 0) return clean

    val namePart = clean.substring(0, atIndex)
    val domainPart = clean.substring(atIndex)
    val visibleStart = namePart.take(2)
    return "$visibleStart***$domainPart"
}