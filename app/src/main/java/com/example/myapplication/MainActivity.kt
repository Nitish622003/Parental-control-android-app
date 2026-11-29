package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.myapplication.ui.theme.*

class MainActivity : ComponentActivity() {

    private var deepLinkIntentState by mutableStateOf<Intent?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkIntentState = intent
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkIntentState = intent
        // Anti-screen-scraping & task snapshot leakage protection (OWASP MASVS-STORAGE)
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )
        setContent {
            var currentTheme by remember { mutableStateOf(PrefsManager.getThemeMode(this@MainActivity)) }
            var currentFps by remember { mutableIntStateOf(PrefsManager.getParticleFps(this@MainActivity)) }

            MyApplicationTheme(themeMode = currentTheme, particleFps = currentFps) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by rememberSaveable { mutableStateOf("role_selection") }
                    var childInitialTab by rememberSaveable { mutableIntStateOf(0) }
                    var parentOpenChatSignal by remember { mutableIntStateOf(0) }

                    val incomingIntent = deepLinkIntentState
                    LaunchedEffect(incomingIntent) {
                        val target = incomingIntent?.getStringExtra(GuardianNotificationHelper.EXTRA_TARGET_SCREEN)
                        if (!target.isNullOrBlank()) {
                            currentScreen = target
                            childInitialTab = incomingIntent.getIntExtra(GuardianNotificationHelper.EXTRA_CHILD_TAB, 0)
                            if (incomingIntent.getBooleanExtra(GuardianNotificationHelper.EXTRA_OPEN_CHAT, false)) {
                                parentOpenChatSignal += 1
                            }
                            deepLinkIntentState = null
                        }
                    }

                    when (currentScreen) {
                        "role_selection" -> {
                            RoleSelectionScreen(
                                currentTheme = currentTheme,
                                currentFps = currentFps,
                                onThemeSelected = { newTheme ->
                                    currentTheme = newTheme
                                    PrefsManager.saveThemeMode(this@MainActivity, newTheme)
                                },
                                onFpsSelected = { newFps ->
                                    currentFps = newFps
                                    PrefsManager.saveParticleFps(this@MainActivity, newFps)
                                },
                                onRoleSelected = { role ->
                                    if (role == "Parent") {
                                        currentScreen = "parent_dashboard"
                                    } else if (role == "Child") {
                                        childInitialTab = 0
                                        currentScreen = "child_setup"
                                    }
                                }
                            )
                        }
                        "parent_dashboard" -> {
                            ParentDashboardScreen(
                                onNavigateBack = { currentScreen = "role_selection" },
                                onNavigateToLocation = { currentScreen = "location_tracker" },
                                currentTheme = currentTheme,
                                currentFps = currentFps,
                                onThemeChanged = { newTheme ->
                                    currentTheme = newTheme
                                    PrefsManager.saveThemeMode(this@MainActivity, newTheme)
                                },
                                onFpsChanged = { newFps ->
                                    currentFps = newFps
                                    PrefsManager.saveParticleFps(this@MainActivity, newFps)
                                },
                                openChatSignal = parentOpenChatSignal
                            )
                        }
                        "child_setup" -> {
                            ChildSetupScreen(
                                onNavigateBack = { currentScreen = "role_selection" },
                                currentTheme = currentTheme,
                                currentFps = currentFps,
                                onThemeChanged = { newTheme ->
                                    currentTheme = newTheme
                                    PrefsManager.saveThemeMode(this@MainActivity, newTheme)
                                },
                                onFpsChanged = { newFps ->
                                    currentFps = newFps
                                    PrefsManager.saveParticleFps(this@MainActivity, newFps)
                                },
                                initialActiveTab = childInitialTab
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
    currentTheme: String = AppThemes.SYSTEM,
    currentFps: Int = 30,
    onThemeSelected: (String) -> Unit = {},
    onFpsSelected: (Int) -> Unit = {},
    onRoleSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val countryInfo = remember { CountryDetector.detectCountry(context) }
    var showThemePicker by remember { mutableStateOf(false) }
    val tokens = LocalGlassTokens.current

    AmbientMeshCanvas {
        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar Controls (Theme Picker Pill, Country Badge & Language Pills)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f, fill = false)) {
                    ThemeSelectorPill(
                        currentTheme = currentTheme,
                        onClick = { showThemePicker = true }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CountryBadge(countryInfo = countryInfo)
                    Spacer(modifier = Modifier.width(6.dp))
                    LanguageSelectorDropdown()
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Center Hero Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Glowing Shield Emblem with Ambient Backlight
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(100.dp)
                        .ambientGlow(
                            color = tokens.heroGlowColor,
                            alpha = 0.22f,
                            radius = 150f
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(tokens.heroGlowColor.copy(alpha = 0.08f))
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(tokens.accentGradient)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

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
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Parent Option — Ultra-Premium Glass Card
                RoleCard(
                    title = stringResource(R.string.role_parent),
                    subtitle = "Control Center",
                    description = stringResource(R.string.role_parent_desc),
                    icon = Icons.Rounded.SupervisorAccount,
                    accentColor = MaterialTheme.colorScheme.primary,
                    tokens = tokens,
                    onClick = { onRoleSelected("Parent") }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Child Option — Ultra-Premium Glass Card
                RoleCard(
                    title = stringResource(R.string.role_child),
                    subtitle = "Companion Node",
                    description = stringResource(R.string.role_child_desc),
                    icon = Icons.Rounded.ChildCare,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    tokens = tokens,
                    onClick = { onRoleSelected("Child") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom Security Assurance
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "End-to-End Encrypted & Zero-Cloud Private",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

    // Modal Theme Switcher Sheet
    if (showThemePicker) {
        ThemePickerSheet(
            currentTheme = currentTheme,
            currentFps = currentFps,
            onThemeSelected = { newTheme ->
                onThemeSelected(newTheme)
            },
            onFpsSelected = onFpsSelected,
            onDismiss = { showThemePicker = false }
        )
    }
    }
}

@Composable
fun ThemeSelectorPill(
    currentTheme: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = "Themes",
                modifier = Modifier.size(15.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = AppThemes.displayName(currentTheme),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 135.dp)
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
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = when (currentLang) {
                        "es" -> "ES"
                        "hi" -> "HI"
                        "pt" -> "PT"
                        "ar" -> "AR"
                        "fr" -> "FR"
                        "id" -> "ID"
                        "de" -> "DE"
                        "ru" -> "RU"
                        "tr" -> "TR"
                        "it" -> "IT"
                        "bn" -> "BN"
                        "mr" -> "MR"
                        "te" -> "TE"
                        "ta" -> "TA"
                        else -> "EN"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            scrollState = rememberScrollState(),
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .width(220.dp)
                .heightIn(max = 280.dp)
        ) {
            Text(
                text = "SELECT LANGUAGE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 4.dp)
            )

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
                val isSelected = currentLang == code
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = displayName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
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
fun RoleCard(
    title: String,
    subtitle: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    tokens: GlassDesignTokens,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(
                tokens.copy(
                    glassTintColor = tokens.glassTintColor,
                    glassTintAlpha = if (tokens.isDark) 0.45f else 0.65f,
                    specularBorderBrush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (tokens.isDark) 0.50f else 0.80f),
                            accentColor.copy(alpha = 0.40f),
                            Color.Transparent
                        )
                    )
                ),
                cornerRadius = 24.dp,
                borderWidth = 1.2.dp
            )
            .innerHighlight(color = accentColor, alpha = 0.08f, cornerRadius = 24.dp)
            .clickable { onClick() }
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
                    .background(
                        Brush.radialGradient(
                            listOf(
                                accentColor.copy(alpha = 0.22f),
                                accentColor.copy(alpha = 0.06f)
                            )
                        )
                    )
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
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = subtitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        fontSize = 9.5.sp,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 19.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
