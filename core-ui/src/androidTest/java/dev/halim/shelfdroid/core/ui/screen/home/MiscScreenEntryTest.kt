package dev.halim.shelfdroid.core.ui.screen.home

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.halim.shelfdroid.core.data.screen.settings.SettingsUiState
import dev.halim.shelfdroid.core.ui.screen.settings.*
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchSettingId
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MiscScreenEntryTest {
  @get:Rule val rule = createComposeRule()

  @Test
  fun serverNavigationAndPermissionLoss() {
    val admin = mutableStateOf(true)
    var clicks = 0
    rule.setContent {
      SettingsScreenContent(
        SettingsUiState(isAdmin = admin.value),
        serverContent = { ServerGroups(onLibrariesClicked = { clicks++ }) },
      )
    }
    rule.onNodeWithText("App").assertIsDisplayed().assertIsSelected()
    rule.onNodeWithText("Server").performScrollTo().assertIsDisplayed().performClick()
    rule.onNodeWithContentDescription("Search settings").assertDoesNotExist()
    rule.onNodeWithText("Server").assertIsDisplayed()
    rule.onNodeWithText("Libraries").assertIsDisplayed().performClick()
    assertEquals(1, clicks)
    rule.runOnIdle { admin.value = false }
    for (text in listOf("Server", "Libraries", "Open Server by default")) rule
      .onNodeWithText(text)
      .assertDoesNotExist()
    rule.onNodeWithText("Appearance").assertIsDisplayed()
    rule.runOnIdle { admin.value = true }
    rule.onNodeWithText("Server").assertExists()
  }

  @Test
  fun changingDefaultOnlyAffectsTheNextVisit() {
    val state = mutableStateOf(SettingsUiState(isAdmin = true))
    val visit = mutableStateOf(0)
    var changes = 0
    rule.setContent {
      androidx.compose.runtime.key(visit.value) {
        SettingsScreenContent(
          state.value,
          onEvent = {
            if (it is SettingsEvent.OpenServerByDefault) {
              changes++
              state.value = state.value.copy(openServerByDefault = it.enabled)
            }
          },
        )
      }
    }
    val switch = rule.onNodeWithText("Open Server by default")
    switch.performScrollTo().assertIsOff().performClick()
    switch.assertIsOn()
    assertEquals(1, changes)
    rule.onNodeWithText("App").assertIsSelected()
    rule.runOnIdle { visit.value++ }
    rule.onNodeWithText("Server").assertIsSelected()
    rule.onNodeWithText("App").performScrollTo().assertIsDisplayed().performClick()
    switch.assertIsOn()
  }

  @Test
  fun eachViewRetainsItsScrollPositionAcrossSelectionAndRestoration() {
    val restoration = StateRestorationTester(rule)
    restoration.setContent {
      SettingsScreenContent(SettingsUiState(isAdmin = true))
    }
    rule.onNodeWithText("Log out").performScrollTo()
    // Activate the offscreen segment directly to leave the current scroll offset intact.
    rule
      .onNodeWithText("Server")
      .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
    rule.onNodeWithText("Management").assertIsDisplayed()
    rule.onNodeWithText("Services").performScrollTo()
    restoration.emulateSavedInstanceStateRestore()
    rule.onNodeWithText("Services").assertIsDisplayed()
    rule
      .onNodeWithText("App")
      .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
    rule.onNodeWithText("Log out").assertIsDisplayed()
  }

  @Test
  fun searchReturnsToAppAndRevealsThePreference() {
    val target = mutableStateOf<String?>(null)
    rule.setContent {
      SettingsScreenContent(
        SettingsUiState(isAdmin = true, openServerByDefault = true),
        searchTargetId = target.value,
        onTargetConsumed = { target.value = null },
      )
    }
    rule.onNodeWithText("App").performScrollTo().assertIsDisplayed().performClick()
    rule.onNodeWithText("Log out").performScrollTo()
    rule.runOnIdle { target.value = SettingsSearchSettingId.OPEN_SERVER }
    rule.onNodeWithText("Open Server by default").assertIsDisplayed().assertIsOn()
  }
}
