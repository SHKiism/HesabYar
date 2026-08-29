package com.example.hesabyar.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hesabyar.R

@Composable
fun SignUpScreen(
    viewModel: SignUpViewModel,
    onLoginClick: () -> Unit,
    onSignUpSuccess: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SignUpContract.Effect.NavigateToDashboard -> onSignUpSuccess()
                is SignUpContract.Effect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background
    val inputFieldColor = Color.White
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainerColor = MaterialTheme.colorScheme.onPrimaryContainer
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(backgroundColor)) {
        Box(
            modifier = Modifier
                .size(384.dp)
                .offset(x = 100.dp, y = (-100).dp)
                .align(Alignment.TopEnd)
                .background(primaryContainerColor.copy(alpha = 0.2f), CircleShape)
                .blur(72.dp)
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayMedium,
                    color = primaryColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .padding(bottom = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(primaryContainerColor.copy(alpha = 0.2f), CircleShape)
                    )
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp),
                        tint = primaryColor
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = stringResource(R.string.signup_header),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.signup_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceVariantColor,
                        modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    SignUpInputField(
                        label = stringResource(R.string.label_fullname_caps),
                        value = state.name,
                        onValueChange = { viewModel.handleIntent(SignUpContract.Intent.NameChanged(it)) },
                        placeholder = stringResource(R.string.placeholder_fullname),
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        backgroundColor = inputFieldColor
                    )

                    SignUpInputField(
                        label = stringResource(R.string.label_email_caps),
                        value = state.email,
                        onValueChange = { viewModel.handleIntent(SignUpContract.Intent.EmailChanged(it)) },
                        placeholder = stringResource(R.string.placeholder_email_alt),
                        isError = state.emailError != null,
                        errorText = if (state.emailError != null) stringResource(R.string.error_invalid_email) else null,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        backgroundColor = inputFieldColor
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SignUpInputField(
                            label = stringResource(R.string.label_password_caps),
                            value = state.password,
                            onValueChange = { viewModel.handleIntent(SignUpContract.Intent.PasswordChanged(it)) },
                            placeholder = stringResource(R.string.placeholder_password),
                            modifier = Modifier.weight(1f),
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next,
                            backgroundColor = inputFieldColor
                        )
                        SignUpInputField(
                            label = stringResource(R.string.label_confirm_caps),
                            value = state.confirmPassword,
                            onValueChange = { viewModel.handleIntent(SignUpContract.Intent.ConfirmPasswordChanged(it)) },
                            placeholder = stringResource(R.string.placeholder_password),
                            modifier = Modifier.weight(1f),
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            backgroundColor = inputFieldColor
                        )
                    }

                    Button(
                        onClick = { viewModel.handleIntent(SignUpContract.Intent.SignUpClicked) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                            .height(56.dp),
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryContainerColor,
                            contentColor = onPrimaryContainerColor
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(color = onPrimaryContainerColor, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = stringResource(R.string.btn_create_account_caps),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.25.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .padding(top = 32.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.msg_has_account),
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceVariantColor
                    )
                    TextButton(onClick = onLoginClick) {
                        Text(
                            text = stringResource(R.string.login_title),
                            style = MaterialTheme.typography.bodyMedium,
                            color = primaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
fun SignUpInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: () -> Unit = {},
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    backgroundColor: Color
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color(0xFF707A6C).copy(alpha = 0.6f)) },
            modifier = Modifier.fillMaxWidth(),
            isError = isError,
            supportingText = if (errorText != null) {
                {
                    Text(
                        text = errorText,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            } else null,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = backgroundColor,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                errorIndicatorColor = MaterialTheme.colorScheme.error,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedPlaceholderColor = Color(0xFF707A6C).copy(alpha = 0.6f),
                unfocusedPlaceholderColor = Color(0xFF707A6C).copy(alpha = 0.6f)
            ),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onAny = { onImeAction() }),
            visualTransformation = visualTransformation,
            singleLine = true
        )
    }
}
