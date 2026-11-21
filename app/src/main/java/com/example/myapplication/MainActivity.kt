package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var currentTheme by remember { mutableStateOf(PrefsManager.getThemeMode(this@MainActivity)) }

            MyApplicationTheme(themeMode = currentTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    var currentScreen by remember { mutableStateOf("role_selection") }

                    if (currentScreen == "role_selection") {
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
                    } else if (currentScreen == "parent_dashboard") {
                        ParentDashboardScreen(
                            onNavigateBack = { currentScreen = "role_selection" },
                            onNavigateToLocation = { currentScreen = "location_tracker" }
                        )
                    } else if (currentScreen == "child_setup") {
                        ChildSetupScreen(
                            onNavigateBack = { currentScreen = "role_selection" }
                        )
                    } else if (currentScreen == "location_tracker") {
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

@Composable
fun RoleSelectionScreen(
    modifier: Modifier = Modifier,
    currentTheme: String = "SYSTEM",
    onThemeSelected: (String) -> Unit = {},
    onRoleSelected: (String) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThemeSelectorDropdown(currentTheme = currentTheme, onThemeSelected = onThemeSelected)
            LanguageSelectorDropdown()
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        RoleCard(
            title = stringResource(R.string.role_parent),
            description = stringResource(R.string.role_parent_desc),
            iconEmoji = "👨‍👩‍👧",
            onClick = { onRoleSelected("Parent") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        RoleCard(
            title = stringResource(R.string.role_child),
            description = stringResource(R.string.role_child_desc),
            iconEmoji = "🧒",
            onClick = { onRoleSelected("Child") }
        )
    }
}

@Composable
fun LanguageSelectorDropdown() {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var currentLang by remember { mutableStateOf(LocaleHelper.getCurrentLanguage(context)) }

    Column {
        OutlinedButton(onClick = { expanded = true }) {
            Text("🌐 " + when (currentLang) {
                "es" -> "Español"
                "hi" -> "हिंदी"
                else -> "English"
            })
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("English") },
                onClick = {
                    expanded = false
                    currentLang = "en"
                    LocaleHelper.setLocale(context, "en")
                }
            )
            DropdownMenuItem(
                text = { Text("Español") },
                onClick = {
                    expanded = false
                    currentLang = "es"
                    LocaleHelper.setLocale(context, "es")
                }
            )
            DropdownMenuItem(
                text = { Text("हिंदी") },
                onClick = {
                    expanded = false
                    currentLang = "hi"
                    LocaleHelper.setLocale(context, "hi")
                }
            )
        }
    }
}

@Composable
fun ThemeSelectorDropdown(
    currentTheme: String,
    onThemeSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(when (currentTheme) {
                "LIGHT" -> "☀️ Light"
                "DARK" -> "🌙 Dark"
                else -> "🌗 System"
            })
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("☀️ Light Mode") },
                onClick = {
                    expanded = false
                    onThemeSelected("LIGHT")
                }
            )
            DropdownMenuItem(
                text = { Text("🌙 Dark Mode") },
                onClick = {
                    expanded = false
                    onThemeSelected("DARK")
                }
            )
            DropdownMenuItem(
                text = { Text("🌗 System Default") },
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
    description: String,
    iconEmoji: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = androidx.compose.foundation.shape.CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = iconEmoji,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RoleSelectionPreview() {
    MyApplicationTheme {
        RoleSelectionScreen(onRoleSelected = {})
    }
}