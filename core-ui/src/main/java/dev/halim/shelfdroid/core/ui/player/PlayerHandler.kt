package dev.halim.shelfdroid.core.ui.player

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.halim.shelfdroid.core.PlayerState
import dev.halim.shelfdroid.core.PlayerUiState
import dev.halim.shelfdroid.core.ui.navigation.Book
import dev.halim.shelfdroid.core.ui.navigation.Episode
import dev.halim.shelfdroid.core.ui.navigation.Home
import dev.halim.shelfdroid.core.ui.navigation.Podcast
import dev.halim.shelfdroid.core.ui.navigation.ShelfNavKey
import dev.halim.shelfdroid.media.playback.PlayerStore

@Composable
fun PlayerHandler(
  currentKey: ShelfNavKey?,
  sharedTransitionScope: SharedTransitionScope,
  playerStore: PlayerStore,
  playerController: PlayerController,
) {
  PlayerHandler(
    currentKey,
    sharedTransitionScope,
    playerStore.uiState.collectAsStateWithLifecycle(),
    playerController::onEvent,
  )
}

@Composable
internal fun PlayerHandler(
  currentKey: ShelfNavKey?,
  sharedTransitionScope: SharedTransitionScope,
  uiState: State<PlayerUiState>,
  onEvent: (PlayerEvent) -> Unit,
) {
  val playerState by remember(uiState) { derivedStateOf { uiState.value.state } }
  val isVisibleRoute = isPlayerVisibleDestination(currentKey)
  LaunchedEffect(isVisibleRoute, playerState) {
    when {
      !isVisibleRoute && (playerState == PlayerState.Big || playerState == PlayerState.Small) ->
        onEvent(PlayerEvent.TempHidden)
      isVisibleRoute && playerState == PlayerState.TempHidden -> onEvent(PlayerEvent.Small)
    }
  }

  if (playerState == PlayerState.Collapsed && (!isVisibleRoute || uiState.value.id.isBlank()))
    return
  Player(sharedTransitionScope, uiState, playerState, onEvent)
}

fun isPlayerVisibleDestination(key: ShelfNavKey?): Boolean {
  return when (key) {
    is Home,
    is Book,
    is Podcast,
    is Episode -> true
    else -> false
  }
}
