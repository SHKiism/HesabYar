package com.example.hesabyar.ui.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hesabyar.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsContract.Effect.NavigateToLogin -> onLogoutClick()
                is SettingsContract.Effect.ShowError -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.nav_settings),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF071E27)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = Color(0xFF071E27)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF3FAFF)
                )
            )
        },
        containerColor = Color(0xFFF3FAFF)
    ) { paddingValues ->
        SettingsContent(
            state = state,
            onIntent = { viewModel.handleIntent(it) },
            paddingValues = paddingValues
        )
    }
}

@Composable
fun SettingsContent(
    state: SettingsContract.State,
    onIntent: (SettingsContract.Intent) -> Unit,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Profile Header Section
        ProfileHeaderSection(state.userName, state.userEmail)

        // Main Settings sections
        AppearanceSection(
            themeMode = state.themeMode,
            currentLanguage = state.currentLanguage,
            onThemeChange = { onIntent(SettingsContract.Intent.ThemeChanged(it)) },
            onLanguageChange = { onIntent(SettingsContract.Intent.LanguageChanged(it)) }
        )
        SecuritySection(state.isNotificationsEnabled) { onIntent(SettingsContract.Intent.NotificationsChanged(it)) }
        AboutSection(onLogoutClick = { onIntent(SettingsContract.Intent.Logout) })

        // Illustration/Footer
        FooterSection()
    }
}

@Composable
private fun ProfileHeaderSection(name: String, email: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .weight(2f)
                .height(100.dp),
            color = Color(0xFFE6F6FF),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFFDBF1FE))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Surface(
                        modifier = Modifier.size(60.dp),
                        shape = CircleShape,
                        color = Color(0xFFABF4AC).copy(alpha = 0.5f)
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.padding(12.dp),
                            tint = Color(0xFF0D631B)
                        )
                    }
                    Surface(
                        modifier = Modifier.size(20.dp),
                        shape = CircleShape,
                        color = Color(0xFF0D631B)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.padding(4.dp),
                            tint = Color.White
                        )
                    }
                }
                Column {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF071E27)
                    )
                    Text(
                        email,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF40493D)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .height(100.dp),
            color = Color(0xFFABF4AC),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = Color(0xFF0D631B),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    stringResource(R.string.label_premium),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0D631B)
                )
                Text(
                    stringResource(R.string.label_manage),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF0D631B),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AppearanceSection(
    themeMode: String,
    currentLanguage: String,
    onThemeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit
) {
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    SettingsCard(
        title = stringResource(R.string.section_appearance),
        icon = Icons.Default.Palette
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showThemeDialog = true },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(stringResource(R.string.label_dark_mode), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    when (themeMode) {
                        "light" -> stringResource(R.string.theme_light)
                        "dark" -> stringResource(R.string.theme_dark)
                        else -> stringResource(R.string.theme_system)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF0D631B),
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.Default.Brightness4, contentDescription = null, tint = Color(0xFF0D631B))
        }
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFDBF1FE))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showLanguageDialog = true },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(stringResource(R.string.label_language), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    if (currentLanguage == "fa") stringResource(R.string.lang_persian) else stringResource(R.string.lang_english),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF0D631B),
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.Default.Translate, contentDescription = null, tint = Color(0xFF0D631B))
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFDBF1FE))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(stringResource(R.string.label_currency), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.desc_currency), style = MaterialTheme.typography.labelSmall, color = Color(0xFF40493D))
            }
            Text(
                stringResource(R.string.currency_value_usd),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D631B)
            )
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(stringResource(R.string.label_select_theme)) },
            text = {
                Column {
                    ThemeOption(
                        label = stringResource(R.string.theme_light),
                        selected = themeMode == "light",
                        onClick = {
                            onThemeChange("light")
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        label = stringResource(R.string.theme_dark),
                        selected = themeMode == "dark",
                        onClick = {
                            onThemeChange("dark")
                            showThemeDialog = false
                        }
                    )
                    ThemeOption(
                        label = stringResource(R.string.theme_system),
                        selected = themeMode == "system",
                        onClick = {
                            onThemeChange("system")
                            showThemeDialog = false
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text(stringResource(R.string.action_back), color = Color.Gray)
                }
            },
            containerColor = Color.White
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.label_select_language)) },
            text = {
                Column {
                    LanguageOption(
                        label = stringResource(R.string.lang_persian),
                        selected = currentLanguage == "fa",
                        onClick = {
                            onLanguageChange("fa")
                            showLanguageDialog = false
                        }
                    )
                    LanguageOption(
                        label = stringResource(R.string.lang_english),
                        selected = currentLanguage == "en",
                        onClick = {
                            onLanguageChange("en")
                            showLanguageDialog = false
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.action_back), color = Color.Gray)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    LanguageOption(label = label, selected = selected, onClick = onClick)
}

@Composable
private fun LanguageOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (selected) Color(0xFF0D631B) else Color.Black,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF0D631B))
        }
    }
}

@Composable
private fun SecuritySection(isNotificationsEnabled: Boolean, onNotificationsChange: (Boolean) -> Unit) {
    SettingsCard(
        title = stringResource(R.string.section_security),
        icon = Icons.Default.Security
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(stringResource(R.string.label_push_notifications), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.desc_push_notifications), style = MaterialTheme.typography.labelSmall, color = Color(0xFF40493D))
            }
            Switch(
                checked = isNotificationsEnabled,
                onCheckedChange = onNotificationsChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF0D631B)
                )
            )
        }
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFDBF1FE))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(stringResource(R.string.label_change_password), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.desc_change_password), style = MaterialTheme.typography.labelSmall, color = Color(0xFF40493D))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF40493D))
        }
    }
}

@Composable
private fun AboutSection(onLogoutClick: () -> Unit) {
    SettingsCard(
        title = stringResource(R.string.section_about_app),
        icon = Icons.Default.Info
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AboutSmallCard(label = stringResource(R.string.label_version), value = "2.4.0-build", modifier = Modifier.weight(1f))
            AboutSmallButton(icon = Icons.Default.Help, label = stringResource(R.string.label_help_center), modifier = Modifier.weight(1f))
            AboutSmallButton(icon = Icons.Default.Description, label = stringResource(R.string.label_privacy_policy), modifier = Modifier.weight(1f))
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF071E27).copy(alpha = 0.4f)
                )
                Text(
                    stringResource(R.string.footer_text),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF40493D),
                    fontWeight = FontWeight.Light
                )
            }
            
            Button(
                onClick = onLogoutClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFBA1A1A).copy(alpha = 0.1f),
                    contentColor = Color(0xFFBA1A1A)
                ),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_logout), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FooterSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color(0xFFABF4AC).copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Savings,
                contentDescription = null,
                modifier = Modifier.size(50.dp),
                tint = Color(0xFF0D631B).copy(alpha = 0.6f)
            )
        }
        Text(
            stringResource(R.string.stress_free_finance),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF40493D),
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color(0xFFDBF1FE))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(icon, contentDescription = null, tint = Color(0xFF0D631B), modifier = Modifier.size(20.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF071E27)
                )
            }
            content()
        }
    }
}

@Composable
private fun AboutSmallCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color(0xFFF3FAFF),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFDBF1FE))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF40493D))
            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AboutSmallButton(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clickable { },
        color = Color(0xFFF3FAFF),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFDBF1FE))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF0D631B))
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
    }
}
