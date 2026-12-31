package dev.halim.shelfdroid.core.ui.player

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import dev.halim.shelfdroid.core.PlayerState
import dev.halim.shelfdroid.core.PlayerUiState
import dev.halim.shelfdroid.core.ui.navigation.Home
import dev.halim.shelfdroid.core.ui.navigation.Settings
import dev.halim.shelfdroid.core.ui.navigation.ShelfNavKey
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PlayerHandlerTest {
  @get:Rule val rule = createComposeRule()
  private val route = mutableStateOf<ShelfNavKey>(Home(fromLogin = false))
  private val state = mutableStateOf(PlayerUiState(state = PlayerState.Big, title = "Test title"))
  private val events = mutableListOf<PlayerEvent>()

  private fun showPlayer() {
    rule.setContent {
      SharedTransitionLayout {
        PlayerHandler(route.value, this, state) { events.add(it) }
      }
    }
  }

  @Test
  fun routeChangesRestoreOnlyTemporarilyHiddenPlayback() {
    showPlayer()
    rule.runOnIdle { route.value = Settings }
    rule.runOnIdle {
      assertEquals(listOf(PlayerEvent.TempHidden), events)
      state.value = state.value.copy(state = PlayerState.TempHidden)
    }
    rule.runOnIdle { route.value = Home(fromLogin = false) }
    rule.runOnIdle {
      assertEquals(listOf(PlayerEvent.TempHidden, PlayerEvent.Small), events)
      events.clear()
      state.value = state.value.copy(state = PlayerState.Hidden())
      route.value = Settings
    }
    rule.runOnIdle { route.value = Home(fromLogin = false) }
    rule.runOnIdle { assertEquals(emptyList<PlayerEvent>(), events) }
  }

  @Test
  fun swipeDownCollapsesMiniPlayerAndTapRestoresIt() {
    state.value = PlayerUiState(id = "book", title = "Test title", state = PlayerState.Small)
    rule.setContent {
      SharedTransitionLayout {
        PlayerHandler(route.value, this, state) { event ->
          val next =
            when (event) {
              PlayerEvent.Collapse -> PlayerState.Collapsed
              PlayerEvent.Small -> PlayerState.Small
              else -> error("Unexpected event: $event")
            }
          state.value = state.value.copy(state = next)
        }
      }
    }
    val title = rule.onNodeWithText("Test title")
    title.performTouchInput { swipeDown() }
    rule.onNodeWithContentDescription("Show mini player").performClick()
    title.assertIsDisplayed()
  }

  @Test
  fun collapsedHandleRestoresByTapOrSwipeOnlyOnPlayerRoutes() {
    state.value = PlayerUiState(id = "book", state = PlayerState.Collapsed)
    showPlayer()
    val handle = rule.onNodeWithContentDescription("Show mini player")
    handle.assertIsDisplayed()
    rule.runOnIdle { route.value = Settings }
    handle.assertDoesNotExist()
    rule.runOnIdle { route.value = Home(fromLogin = false) }
    handle.performClick()
    handle.performTouchInput { swipeUp() }
    rule.runOnIdle {
      assertEquals(listOf(PlayerEvent.Small, PlayerEvent.Small), events)
      state.value = state.value.copy(id = "")
    }
    handle.assertDoesNotExist()
    rule.runOnIdle { state.value = PlayerUiState(id = "book", state = PlayerState.Hidden(Error())) }
    handle.assertDoesNotExist()
  }

  @Test
  fun cancellingDownwardDragRestoresExpandedPlayer() {
    showPlayer()
    val title = rule.onNodeWithText("Test title")
    repeat(2) {
      val start = title.fetchSemanticsNode().boundsInRoot.center
      rule.onRoot().performTouchInput {
        down(start)
        moveBy(Offset(0f, height * 0.06f))
        moveBy(Offset(0f, height * 0.12f))
      }
      rule.onAllNodesWithText("Test title").assertCountEquals(2)
      rule.onRoot().performTouchInput { cancel() }
      title.assertIsDisplayed()
    }
    rule.runOnIdle { assertEquals(emptyList<PlayerEvent>(), events) }
  }
}
