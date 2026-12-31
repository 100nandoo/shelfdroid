package dev.halim.shelfdroid.core.ui.screen.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import dev.halim.shelfdroid.core.ui.Animations
import dev.halim.shelfdroid.core.ui.LocalAnimatedContentScope
import dev.halim.shelfdroid.core.ui.LocalSharedTransitionScope
import dev.halim.shelfdroid.core.ui.screen.home.item.HomeItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeItemTransitionTest {
  @get:Rule val rule = createComposeRule()

  @Test fun gridCoverMatchesDuringNavigation() = checkCover(listView = false)

  @Test fun listCoverMatchesDuringNavigation() = checkCover(listView = true)

  private fun checkCover(listView: Boolean) {
    val state = SeekableTransitionState(false)
    lateinit var scope: CoroutineScope
    lateinit var cover: SharedTransitionScope.SharedContentState
    rule.setContent {
      scope = rememberCoroutineScope()
      SharedTransitionLayout {
        rememberTransition(state, label = "navigation").AnimatedContent { detail ->
          if (detail) {
            cover = rememberSharedContentState(Animations.coverKey("item"))
            Box(Modifier.size(200.dp).sharedElement(cover, this@AnimatedContent))
          } else {
            CompositionLocalProvider(
              LocalSharedTransitionScope provides this@SharedTransitionLayout,
              LocalAnimatedContentScope provides this@AnimatedContent,
            ) {
              LazyVerticalGrid(columns = GridCells.Fixed(if (listView) 1 else 3)) {
                item(key = "item") {
                  HomeItem(listView, "item", "Title", "Author", "", onClick = {}, onLongClick = {})
                }
              }
            }
          }
        }
      }
    }
    rule.onNodeWithText("Title").assertIsDisplayed()
    rule.runOnIdle { scope.launch { state.seekTo(0.4f, true) } }
    rule.runOnIdle { assertTrue("Opening details", cover.isMatchFound) }
    rule.runOnIdle { scope.launch { state.animateTo(true) } }
    rule.runOnIdle { scope.launch { state.seekTo(0.4f, false) } }
    rule.runOnIdle { assertTrue("Returning to catalog", cover.isMatchFound) }
    rule.runOnIdle { scope.launch { state.animateTo(true) } }
    rule.runOnIdle { scope.launch { state.animateTo(false) } }
    rule.onNodeWithText("Title").assertIsDisplayed()
  }
}
