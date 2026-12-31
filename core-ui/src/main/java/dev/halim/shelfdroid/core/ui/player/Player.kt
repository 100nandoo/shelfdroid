package dev.halim.shelfdroid.core.ui.player

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import dev.halim.shelfdroid.core.PlayerState
import dev.halim.shelfdroid.core.PlayerUiState
import dev.halim.shelfdroid.core.ui.LocalAnimatedContentScope
import dev.halim.shelfdroid.core.ui.LocalSharedTransitionScope
import dev.halim.shelfdroid.core.ui.player.bigplayer.BigPlayerContent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal const val PlayerCollapseThreshold = 0.5f
internal const val PlayerCollapseFlingVelocity = 1_200f

internal fun shouldCollapsePlayerDrag(progress: Float, velocity: Float): Boolean {
  return progress >= PlayerCollapseThreshold || velocity >= PlayerCollapseFlingVelocity
}

@Composable
internal fun Player(
  sharedTransitionScope: SharedTransitionScope,
  uiState: State<PlayerUiState>,
  playerState: PlayerState,
  onEvent: (PlayerEvent) -> Unit,
) {
  val transitionState = remember { SeekableTransitionState(playerState) }
  val transition = rememberTransition(transitionState, label = "player")
  val compositionScope = rememberCoroutineScope()
  val latestPlayerState by rememberUpdatedState(playerState)
  var dragProgress by remember { mutableFloatStateOf(0f) }
  var isDraggingPlayer by remember { mutableStateOf(false) }

  suspend fun restoreExpandedPlayer() {
    if (latestPlayerState != PlayerState.Big) return
    val fraction = transitionState.fraction
    if (transitionState.targetState == PlayerState.Small && fraction > 0f) {
      val totalDurationMillis =
        (transition.totalDurationNanos / 1_000_000L).toInt().coerceAtLeast(1)
      coroutineScope {
        animate(
          initialValue = fraction,
          targetValue = 0f,
          animationSpec = tween((fraction * totalDurationMillis).toInt().coerceAtLeast(1)),
        ) { value, _ ->
          if (latestPlayerState == PlayerState.Big) {
            this@coroutineScope.launch { transitionState.seekTo(value, PlayerState.Small) }
          }
        }
      }
    }
    if (latestPlayerState == PlayerState.Big) {
      transitionState.snapTo(PlayerState.Big)
    }
  }

  PredictiveBackHandler(enabled = playerState == PlayerState.Big) { backEvent ->
    try {
      backEvent.collect { event ->
        transitionState.seekTo(event.progress, PlayerState.Small)
      }
      if (latestPlayerState == PlayerState.Big) {
        transitionState.animateTo(PlayerState.Small)
        onEvent(PlayerEvent.Small)
      }
    } catch (exception: CancellationException) {
      if (latestPlayerState == PlayerState.Big) {
        compositionScope.launch { restoreExpandedPlayer() }
      }
      throw exception
    }
  }

  LaunchedEffect(playerState) {
    if (playerState != transitionState.targetState) {
      transitionState.animateTo(playerState)
    }
  }

  if (isDraggingPlayer) {
    LaunchedEffect(transitionState) {
      snapshotFlow { dragProgress }
        .collect { progress ->
          if (isDraggingPlayer) transitionState.seekTo(progress, PlayerState.Small)
        }
    }
  }

  transition.AnimatedContent { targetState ->
    CompositionLocalProvider(
      LocalSharedTransitionScope provides sharedTransitionScope,
      LocalAnimatedContentScope provides this@AnimatedContent,
    ) {
      val onSwipeUp = {
        when (targetState) {
          is PlayerState.Hidden,
          PlayerState.TempHidden,
          PlayerState.Big -> {}
          PlayerState.Small -> onEvent(PlayerEvent.Big)
          PlayerState.Collapsed -> onEvent(PlayerEvent.Small)
        }
      }
      val onSwipeDown = {
        when (targetState) {
          PlayerState.Small -> {
            onEvent(PlayerEvent.Collapse)
          }
          PlayerState.Big -> onEvent(PlayerEvent.Small)
          is PlayerState.Hidden,
          PlayerState.Collapsed,
          PlayerState.TempHidden -> {}
        }
      }
      Column {
        when (targetState) {
          PlayerState.Collapsed ->
            CollapsedPlayerHandle(uiState.value.id, uiState.value.playPause.isPlaying, onSwipeUp)
          PlayerState.Small -> {
            val content = uiState.value
            SmallPlayerContent(
              id = content.id,
              author = content.author,
              title = content.title,
              cover = content.cover,
              progress = content.playbackProgress.progress,
              playPause = content.playPause,
              seekControls = content.seekControls,
              onSeekBackClick = { onEvent(PlayerEvent.SeekBackButton) },
              onSeekForwardClick = { onEvent(PlayerEvent.SeekForwardButton) },
              onPlayPauseClick = { onEvent(PlayerEvent.PlayPauseButton) },
              onClicked = { onEvent(PlayerEvent.Big) },
              onSwipeUp = onSwipeUp,
              onSwipeDown = onSwipeDown,
            )
          }
          PlayerState.Big -> {
            val content = uiState.value
            BigPlayerContent(
              id = content.id,
              isBook = content.episodeId.isBlank(),
              author = content.author,
              title = content.title,
              cover = content.cover,
              progress = content.playbackProgress,
              advancedControl = content.advancedControl,
              chapters = content.playerChapters,
              chapterTitleLine = content.chapterTitleLine,
              chapterTimeDisplay = content.chapterTimeDisplay,
              bookmarks = content.playerBookmarks,
              newBookmarkTime = content.newBookmarkTime,
              currentChapter = content.currentChapter,
              playPause = content.playPause,
              seekControls = content.seekControls,
              onSwipeUp = onSwipeUp,
              usePointTwoSpeedSteps = content.usePointTwoSpeedSteps,
              onSwipeDownProgress = { progress ->
                isDraggingPlayer = true
                dragProgress = progress
              },
              onSwipeDownEnd = { progress, velocity ->
                isDraggingPlayer = false
                compositionScope.launch {
                  transitionState.seekTo(progress, PlayerState.Small)
                  if (shouldCollapsePlayerDrag(progress, velocity)) {
                    transitionState.animateTo(PlayerState.Small)
                    onEvent(PlayerEvent.Small)
                  } else {
                    restoreExpandedPlayer()
                  }
                }
              },
              onSwipeDownCancel = {
                isDraggingPlayer = false
                compositionScope.launch { restoreExpandedPlayer() }
              },
              onEvent = onEvent,
            )
          }
          is PlayerState.Hidden,
          PlayerState.TempHidden -> {}
        }
      }
    }
  }
}
