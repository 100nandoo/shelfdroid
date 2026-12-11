package dev.halim.shelfdroid.core.ui.player.bigplayer

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.halim.shelfdroid.core.ui.player.PlayerEvent
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SpeedSliderTest {
  @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun sliderShowsTheCurrentPlaybackSpeedAndSelectsConfiguredStops() {
    val usePointTwoSpeedSteps = mutableStateOf(false)
    val speed = mutableFloatStateOf(1.25f)
    val events = mutableListOf<PlayerEvent>()
    composeRule.setContent {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        SpeedSlider(speed.floatValue, events::add, usePointTwoSpeedSteps.value)
      }
    }

    composeRule
      .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(1.25f, 0.5f..2f, 5)))
      .assertIsDisplayed()
    composeRule.runOnIdle { usePointTwoSpeedSteps.value = true }
    composeRule.onNodeWithText("Speed: 1.25x").assertIsDisplayed()
    composeRule.runOnIdle {
      assertEquals(emptyList<PlayerEvent>(), events)
      speed.floatValue = 2f
    }
    composeRule.onNodeWithText("Speed: 2x").assertIsDisplayed()
    composeRule.runOnIdle { assertEquals(emptyList<PlayerEvent>(), events) }

    val speedSlider =
      composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(1.8f, 0.6f..1.8f, 5)))
    speedSlider.performSemanticsAction(SemanticsActions.SetProgress) { it(1.6f) }
    composeRule.runOnIdle { assertEquals(1.6f, (events.single() as PlayerEvent.ChangeSpeed).speed) }
    composeRule
      .onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))
      .performSemanticsAction(SemanticsActions.SetProgress) { it(1.8f) }
    composeRule.runOnIdle { assertEquals(1.8f, (events.last() as PlayerEvent.ChangeSpeed).speed) }

    composeRule.runOnIdle { speed.floatValue = 1.75f }
    composeRule.onNodeWithText("Speed: 1.75x").assertIsDisplayed()
    composeRule.waitUntil(5_000) { composeRule.activity.hasWindowFocus() }
    speedSlider.performTouchInput { click(center.copy(x = width * 0.92f)) }
    composeRule.runOnIdle {
      assertEquals(3, events.size)
      assertEquals(1.8f, (events.last() as PlayerEvent.ChangeSpeed).speed)
    }
    speedSlider.performTouchInput { click(center) }
    composeRule.runOnIdle {
      assertEquals(4, events.size)
      assertEquals(1.2f, (events.last() as PlayerEvent.ChangeSpeed).speed)
    }
  }
}
