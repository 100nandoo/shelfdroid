package dev.halim.shelfdroid.test.app

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dev.halim.shelfdroid.core.data.di.DatabaseModule
import dev.halim.shelfdroid.core.datastore.DataStoreManager
import dev.halim.shelfdroid.core.ui.screen.MainActivity
import dev.halim.shelfdroid.test.app.testdi.FakeApiService
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class AppTest {

  @get:Rule(order = 0) var hiltRule = HiltAndroidRule(this)

  @get:Rule(order = 1)
  val mediaPermissionRule =
    GrantPermissionRule.grant(
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
      } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
      }
    )

  @get:Rule(order = 2) val composeTestRule = createEmptyComposeRule()

  @Inject lateinit var fakeApiService: FakeApiService
  @Inject lateinit var dataStoreManager: DataStoreManager

  private var scenario: ActivityScenario<MainActivity>? = null

  @Before
  fun setUp() {
    hiltRule.inject()
    resetAppState()
  }

  @After
  fun tearDown() {
    scenario?.close()
    scenario = null
    resetAppState()
  }

  @Test
  fun launch_gates_to_login_when_logged_out() {
    launchMainActivity()

    composeTestRule.onNodeWithText("Login").assertExists()
    composeTestRule.onNodeWithText("Server URL").assertExists()
  }

  @Test
  fun home_supports_media_drill_down() {
    launchMainActivity()
    login()

    composeTestRule.onNodeWithText("Daily Bytes").assertExists()
    repeat(2) {
      composeTestRule.onRoot().performTouchInput { swipeRight() }
      composeTestRule.waitForIdle()
    }
    composeTestRule.onNodeWithText("Systems Book").performClick()
    composeTestRule.onNodeWithText("Systems Book").assertExists()
  }

  @Test
  fun returning_from_logs_restores_misc_screen() {
    launchMainActivity()
    login()

    repeat(2) {
      composeTestRule.onRoot().performTouchInput { swipeLeft() }
      composeTestRule.waitForIdle()
    }
    composeTestRule.onNodeWithText("Server").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.onNodeWithText("Logs").performScrollTo().performClick()
    waitForText("Server Log Level")

    scenario!!.onActivity { it.onBackPressedDispatcher.onBackPressed() }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Logs").assertIsDisplayed()
  }

  @Test
  fun home_supports_relogin_from_settings() {
    launchMainActivity()
    login()

    repeat(2) {
      composeTestRule.onRoot().performTouchInput { swipeLeft() }
      composeTestRule.waitForIdle()
    }
    composeTestRule.onNodeWithText("Re-login").performScrollTo().performClick()
    composeTestRule.onNodeWithText("OK").performClick()
    composeTestRule.onNodeWithText("Login").performClick()

    waitForText("Systems Book", "Daily Bytes")
  }

  @Test
  fun settingsDefaultAppliesOnReturnAndSearchRevealsTheSwitch() {
    launchMainActivity()
    login()
    repeat(2) {
      composeTestRule.onRoot().performTouchInput { swipeLeft() }
      composeTestRule.waitForIdle()
    }
    val preference = composeTestRule.onNodeWithText("Open Server by default")
    preference.performScrollTo().performClick()
    composeTestRule.waitUntil(5000) {
      runBlocking { dataStoreManager.displayPrefs.first().openServerByDefault }
    }
    preference.assertIsOn()
    composeTestRule.onNodeWithText("App").assertIsSelected()
    composeTestRule.onRoot().performTouchInput { swipeRight() }
    composeTestRule.waitForIdle()
    composeTestRule.onRoot().performTouchInput { swipeLeft() }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Server").assertIsSelected()
    composeTestRule.onNodeWithText("App").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.onNodeWithText("Log out").performScrollTo()
    composeTestRule.onNodeWithContentDescription("Search settings").performClick()
    composeTestRule.onNode(hasSetTextAction()).performTextInput("default settings view")
    preference.performClick()
    preference.assertIsDisplayed().assertIsOn()
  }

  @Test
  fun widget_settings_can_be_opened_from_settings() {
    launchMainActivity()
    login()

    repeat(2) {
      composeTestRule.onRoot().performTouchInput { swipeLeft() }
      composeTestRule.waitForIdle()
    }
    composeTestRule.onNodeWithText("Widget").performScrollTo().performClick()

    composeTestRule.onNodeWithText("Add widget").assertExists()
  }

  @Test
  fun api_key_screen_renders_seeded_list() {
    launchMainActivity()
    login()

    repeat(2) {
      composeTestRule.onRoot().performTouchInput { swipeLeft() }
      composeTestRule.waitForIdle()
    }
    composeTestRule.onNodeWithText("Server").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.onNodeWithText("API Keys").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    waitForText("Primary Key")
    composeTestRule.onNodeWithText("Primary Key", substring = true).assertExists()
  }

  private fun launchMainActivity() {
    scenario =
      ActivityScenario.launch(
        Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java)
      )
    waitForText("Login", "Daily Bytes")
  }

  private fun login() {
    composeTestRule.onNodeWithTag("server").performTextInput("example.com")
    composeTestRule.onNodeWithTag("Username").performTextInput("root")
    composeTestRule.onNodeWithTag("Password").performTextInput("root")
    composeTestRule.onNodeWithTag("Login").performClick()
    waitForText("Systems Book", "Daily Bytes")
    // Home can start on either library. Begin navigation checks on the podcast page.
    if (composeTestRule.onAllNodesWithText("Systems Book").fetchSemanticsNodes().isNotEmpty()) {
      composeTestRule.onRoot().performTouchInput { swipeLeft() }
      waitForText("Daily Bytes")
    }
  }

  private fun resetAppState() {
    scenario?.close()
    scenario = null
    fakeApiService.reset()
    runBlocking { dataStoreManager.clear() }
    val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    targetContext.deleteDatabase(DatabaseModule.DATABASE_NAME)
  }

  private fun waitForText(vararg values: String) {
    composeTestRule.waitUntil(timeoutMillis = 10_000) {
      values.any { value ->
        composeTestRule
          .onAllNodesWithText(value, substring = true)
          .fetchSemanticsNodes()
          .isNotEmpty()
      }
    }
  }
}
