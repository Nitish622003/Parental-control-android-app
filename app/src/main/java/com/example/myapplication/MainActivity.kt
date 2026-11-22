package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.BrandCyan
import com.example.myapplication.ui.theme.BrandIndigo
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.PrimaryGradient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Anti-screen-scraping & task snapshot leakage protection (OWASP MASVS-STORAGE)
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )
        setContent {
            var currentTheme by remember { mutableStateOf(PrefsManager.getThemeMode(this@MainActivity)) }

            MyApplicationTheme(themeMode = currentTheme) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    var currentScreen by remember { mutableStateOf("role_selection") }

                    when (currentScreen) {
                        "role_selection" -> {
                            RoleSelectionScreen(
                                modifier = Modifier.padding(innerPadding),
                                currentTheme = currentTheme,
                                onThemeSelected = { newTheme ->
                                    currentTheme = newTheme
                                    PrefsManager.saveThemeMode(this@MainActivity, newTheme)
                                },
                                onRoleSelected = { role ->
                                    if (role == "Parent") {
                                        currentScreen = "parent_dashboard"
                                    } else if (role == "Child") {
                                        currentScreen = "child_setup"
                                    }
                                }
                            )
                        }
                        "parent_dashboard" -> {
                            ParentDashboardScreen(
                                onNavigateBack = { currentScreen = "role_selection" },
                                onNavigateToLocation = { currentScreen = "location_tracker" }
                            )
                        }
                        "child_setup" -> {
                            ChildSetupScreen(
                                onNavigateBack = { currentScreen = "role_selection" }
                            )
                        }
                        "location_tracker" -> {
                            val familyId = PrefsManager.getFamilyId(this@MainActivity) ?: ""
                            LocationTrackerScreen(
                                familyId = familyId,
                                onNavigateBack = { currentScreen = "parent_dashboard" }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoleSelectionScreen(
    modifier: Modifier = Modifier,
    currentTheme: String = "SYSTEM",
    onThemeSelected: (String) -> Unit = {},
    onRoleSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val countryInfo = remember { CountryDetector.detectCountry(context) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Bar Controls (Theme, Country Badge & Language Pills)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThemeSelectorDropdown(currentTheme = currentTheme, onThemeSelected = onThemeSelected)
            Row(verticalAlignment = Alignment.CenterVertically) {
                CountryBadge(countryInfo = countryInfo)
                Spacer(modifier = Modifier.width(6.dp))
                LanguageSelectorDropdown()
            }
        }

        // Center Hero Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Glowing Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(PrimaryGradient)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.welcome_title),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.welcome_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Parent Option
            RoleCard(
                title = stringResource(R.string.role_parent),
                subtitle = "Control Center",
                description = stringResource(R.string.role_parent_desc),
                icon = Icons.Rounded.SupervisorAccount,
                accentColor = BrandIndigo,
                onClick = { onRoleSelected("Parent") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Child Option
            RoleCard(
                title = stringResource(R.string.role_child),
                subtitle = "Companion Node",
                description = stringResource(R.string.role_child_desc),
                icon = Icons.Rounded.ChildCare,
                accentColor = BrandCyan,
                onClick = { onRoleSelected("Child") }
            )
        }

        // Bottom Security Assurance
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(bottom = 12.dp)
                .fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "End-to-End Encrypted & Cloud Synchronized",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LanguageSelectorDropdown() {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var currentLang by remember { mutableStateOf(LocaleHelper.getCurrentLanguage(context)) }

    Box {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when (currentLang) {
                        "es" -> "Español"
                        "hi" -> "हिंदी"
                        "pt" -> "Português"
                        "ar" -> "العربية"
                        "fr" -> "Français"
                        "id" -> "Bahasa Indonesia"
                        "de" -> "Deutsch"
                        "ru" -> "Русский"
                        "tr" -> "Türkçe"
                        "it" -> "Italiano"
                        "bn" -> "বাংলা"
                        "mr" -> "मराठी"
                        "te" -> "తెలుగు"
                        "ta" -> "தமிழ்"
                        else -> "English"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            val languages = listOf(
                "en" to "English",
                "es" to "Español",
                "hi" to "हिंदी",
                "pt" to "Português",
                "ar" to "العربية",
                "fr" to "Français",
                "id" to "Bahasa Indonesia",
                "de" to "Deutsch",
                "ru" to "Русский",
                "tr" to "Türkçe",
                "it" to "Italiano",
                "bn" to "বাংলা",
                "mr" to "मराठी",
                "te" to "తెలుగు",
                "ta" to "தமிழ்"
            )

            languages.forEach { (code, displayName) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = displayName,
                            fontWeight = if (currentLang == code) FontWeight.Bold else FontWeight.Normal,
                            color = if (currentLang == code) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        expanded = false
                        currentLang = code
                        LocaleHelper.setLocale(context, code)
                    }
                )
            }
        }
    }
}

@Composable
fun ThemeSelectorDropdown(
    currentTheme: String,
    onThemeSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val icon = when (currentTheme) {
        "LIGHT" -> Icons.Rounded.LightMode
        "DARK" -> Icons.Rounded.DarkMode
        else -> Icons.Rounded.SettingsBrightness
    }

    val label = when (currentTheme) {
        "LIGHT" -> "Light"
        "DARK" -> "Dark"
        else -> "System"
    }

    Box {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            DropdownMenuItem(
                leadingIcon = { Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("Light Mode") },
                onClick = {
                    expanded = false
                    onThemeSelected("LIGHT")
                }
            )
            DropdownMenuItem(
                leadingIcon = { Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("Dark Mode") },
                onClick = {
                    expanded = false
                    onThemeSelected("DARK")
                }
            )
            DropdownMenuItem(
                leadingIcon = { Icon(Icons.Rounded.SettingsBrightness, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("System Default") },
                onClick = {
                    expanded = false
                    onThemeSelected("SYSTEM")
                }
            )
        }
    }
}

@Composable
fun RoleCard(
    title: String,
    subtitle: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(accentColor.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accentColor.copy(alpha = 0.1f),
                        modifier = Modifier.padding(bottom = 2.dp)
                    ) {
                        Text(
                            text = subtitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 9.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
