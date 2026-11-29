package com.example.myapplication

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.ui.components.CompactActionButton
import com.example.myapplication.ui.components.CompactOutlinedButton
import com.example.myapplication.ui.components.EqualHeightMetricRow
import com.example.myapplication.ui.components.MetricStatTile
import com.example.myapplication.ui.components.OptionPillRow
import com.example.myapplication.ui.components.SegmentedTabBar
import com.example.myapplication.ui.theme.AppThemes
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Compose UI tests verifying layout integrity, non-clipping buttons,
 * segmented tab switching, and equal-height paired metric cards on a 360dp viewport.
 */
@RunWith(AndroidJUnit4::class)
class GuardianUiResponsivenessTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun roleSelectionScreen_rendersAndNavigatesOn360dp() {
        var selectedRole = ""
        composeTestRule.setContent {
            MyApplicationTheme(themeMode = AppThemes.MIDNIGHT_OBSIDIAN, particleFps = 0) {
                Box(modifier = Modifier.width(360.dp)) {
                    RoleSelectionScreen(
                        currentTheme = AppThemes.MIDNIGHT_OBSIDIAN,
                        onRoleSelected = { selectedRole = it }
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("CONTROL CENTER").assertIsDisplayed()
        composeTestRule.onNodeWithText("COMPANION NODE").assertIsDisplayed()
        composeTestRule.onNodeWithText("CONTROL CENTER").performClick()
        assertEquals("Parent", selectedRole)
    }

    @Test
    fun segmentedTabBar_switchesSubTabsWithBadgeOn360dp() {
        var selectedIndex by mutableIntStateOf(0)
        composeTestRule.setContent {
            MyApplicationTheme(themeMode = AppThemes.AURORA_FROST, particleFps = 0) {
                Box(modifier = Modifier.width(360.dp)) {
                    SegmentedTabBar(
                        tabs = listOf("Overview", "Devices (2)"),
                        selectedIndex = selectedIndex,
                        onTabSelected = { selectedIndex = it },
                        badgeCounts = mapOf(0 to 3)
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Overview").assertIsDisplayed()
        composeTestRule.onNodeWithText("Devices (2)").assertIsDisplayed()
        composeTestRule.onNodeWithText("3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Devices (2)").performClick()
        assertEquals(1, selectedIndex)
    }

    @Test
    fun optionPillRow_updatesSelectionAndRendersAllPillsOn360dp() {
        var selected by mutableIntStateOf(15)
        composeTestRule.setContent {
            MyApplicationTheme(themeMode = AppThemes.MIDNIGHT_OBSIDIAN, particleFps = 0) {
                Box(modifier = Modifier.width(360.dp)) {
                    OptionPillRow(
                        options = listOf(15 to "+15m", 30 to "+30m", 45 to "+45m", 60 to "+60m"),
                        selectedValue = selected,
                        onSelect = { selected = it }
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("+15m").assertIsDisplayed()
        composeTestRule.onNodeWithText("+30m").assertIsDisplayed()
        composeTestRule.onNodeWithText("+45m").assertIsDisplayed()
        composeTestRule.onNodeWithText("+60m").assertIsDisplayed()
        composeTestRule.onNodeWithText("+45m").performClick()
        assertEquals(45, selected)
    }

    @Test
    fun equalHeightMetricRow_matchesTileHeightsEvenWithMultiLineValue() {
        var firstHeight = 0
        var secondHeight = 0

        composeTestRule.setContent {
            MyApplicationTheme(themeMode = AppThemes.MIDNIGHT_OBSIDIAN, particleFps = 0) {
                Box(modifier = Modifier.width(328.dp)) {
                    EqualHeightMetricRow {
                        MetricStatTile(
                            label = "Under Limit",
                            value = "5 Days",
                            icon = Icons.Rounded.LocalFireDepartment,
                            modifier = Modifier
                                .weight(1f)
                                .onSizeChanged { firstHeight = it.height }
                        )
                        MetricStatTile(
                            label = "Bedtime Schedule",
                            value = "21:00 PM\nNext Unlock",
                            icon = Icons.Rounded.Bedtime,
                            modifier = Modifier
                                .weight(1f)
                                .onSizeChanged { secondHeight = it.height }
                        )
                    }
                }
            }
        }

        composeTestRule.waitForIdle()
        assertTrue("Tile height must be positive", firstHeight > 0)
        assertEquals("Paired MetricStatTile heights must match", firstHeight, secondHeight)
    }

    @Test
    fun compactButtonsAndLoginSection_renderWithoutClipping() {
        composeTestRule.setContent {
            MyApplicationTheme(themeMode = AppThemes.MIDNIGHT_OBSIDIAN, particleFps = 0) {
                Box(modifier = Modifier.width(360.dp)) {
                    LoginSection(
                        errorMessage = null,
                        onEmailSignIn = { _, _ -> },
                        onGoogleSignIn = {},
                        onNavigateBack = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Sign In / Register").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue with Google").assertIsDisplayed()
    }

    @Test
    fun compactActionButtons_displayShortAndMediumLabelsCleanly() {
        var clicked = 0
        composeTestRule.setContent {
            MyApplicationTheme(themeMode = AppThemes.AURORA_FROST, particleFps = 0) {
                Box(modifier = Modifier.width(328.dp)) {
                    EqualHeightMetricRow {
                        CompactOutlinedButton(
                            text = "Edit (60m)",
                            onClick = { clicked += 1 },
                            modifier = Modifier.weight(1f)
                        )
                        CompactActionButton(
                            text = "Approve +30m",
                            onClick = { clicked += 10 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithText("Edit (60m)").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithText("Approve +30m").assertIsDisplayed().performClick()
        assertEquals(11, clicked)
    }
}
