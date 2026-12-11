package dev.halim.shelfdroid.media.playback

import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import dagger.Lazy
import dev.halim.shelfdroid.core.MediaStructure
import dev.halim.shelfdroid.core.PlayPauseControlStateHolder
import dev.halim.shelfdroid.core.PlayerInternalStateHolder
import dev.halim.shelfdroid.core.PlayerState
import dev.halim.shelfdroid.core.PlayerUiState
import dev.halim.shelfdroid.core.SeekControlsState
import dev.halim.shelfdroid.core.data.prefs.PrefsRepository
import dev.halim.shelfdroid.core.data.screen.player.PlayerRepository
import dev.halim.shelfdroid.core.playback.EXPANDED_PLAYER_FINE_SPEED_OPTIONS
import dev.halim.shelfdroid.core.playback.nextPlaybackSpeed
import dev.halim.shelfdroid.core.playback.nextSleepTimerDuration
import dev.halim.shelfdroid.core.playback.togglePlaybackSpeed
import dev.halim.shelfdroid.core.prefs.NotificationPrefs
import dev.halim.shelfdroid.core.prefs.PlaybackSpeedNotificationMode
import dev.halim.shelfdroid.core.prefs.PlayerPrefs
import dev.halim.shelfdroid.media.exoplayer.ExoPlayerManager
import dev.halim.shelfdroid.media.exoplayer.PlayerEventListener
import dev.halim.shelfdroid.media.exoplayer.playbackProgressFlow
import dev.halim.shelfdroid.media.mediaitem.MediaItemMapper
import dev.halim.shelfdroid.media.misc.SessionManager
import dev.halim.shelfdroid.media.misc.TimerManager
import dev.halim.shelfdroid.media.playback.controls.PlayPauseControlStateMapper
import dev.halim.shelfdroid.media.playback.controls.PlayerControlSnapshot
import dev.halim.shelfdroid.media.playback.controls.nextChapterControlState
import dev.halim.shelfdroid.media.playback.controls.previousChapterControlState
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Singleton
class PlayerStore
@Inject
constructor(
  private val playerEventListener: Lazy<PlayerEventListener>,
  private val playerManager: ExoPlayerManager,
  private val playPauseControlStateHolder: PlayPauseControlStateHolder,
  private val playPauseControlStateMapper: PlayPauseControlStateMapper,
  private val playerRepository: PlayerRepository,
  private val mediaItemMapper: MediaItemMapper,
  private val timerManager: TimerManager,
  private val sessionManager: SessionManager,
  private val state: PlayerInternalStateHolder,
  private val prefsRepository: PrefsRepository,
) {
  val uiState = MutableStateFlow(PlayerUiState())
  val isChapterTransitioning = MutableStateFlow(false)
  val notificationPrefs = MutableStateFlow(NotificationPrefs())
  val playerPrefs = MutableStateFlow(PlayerPrefs())
  private val syncScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
  private val playbackScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

  init {
    syncScope.launch(Dispatchers.Main) {
      prefsRepository.playerPrefs.collect { prefs ->
        if (prefs.usePointTwoSpeedSteps && !playerPrefs.value.usePointTwoSpeedSteps) {
          val speed = uiState.value.advancedControl.speed
          val boundedSpeed =
            speed.coerceIn(
              EXPANDED_PLAYER_FINE_SPEED_OPTIONS.first(),
              EXPANDED_PLAYER_FINE_SPEED_OPTIONS.last(),
            )
          if (boundedSpeed != speed) setPlaybackSpeed(boundedSpeed)
        }
        playerPrefs.value = prefs
        uiState.update {
          it.copy(
            chapterTitleLine = prefs.chapterTitleLine,
            chapterTimeDisplay = prefs.chapterTimeDisplay,
            usePointTwoSpeedSteps = prefs.usePointTwoSpeedSteps,
          )
        }
        playerManager.player.get().apply {
          setSeekBackIncrementMs(prefs.seekBackSeconds * 1000L)
          setSeekForwardIncrementMs(prefs.seekForwardSeconds * 1000L)
        }
      }
    }
    syncScope.launch { prefsRepository.notificationPrefs.collect { notificationPrefs.value = it } }
  }

  fun playContent(shouldPlay: Boolean = true) {
    playerManager.player.get().apply {
      changeContent()
      if (shouldPlay) {
        play()
      } else {
        pause()
      }
      collectPlaybackProgress()
      listenPlayer()
      syncSession()
    }
  }

  fun playPause() {
    if (!uiState.value.playPause.enabled) return
    playerManager.player.get().apply {
      if (Util.shouldShowPlayButton(this)) play() else pause()
    }
  }

  fun seekBack() {
    val player = playerManager.player.get()
    if (player.isCommandAvailable(Player.COMMAND_SEEK_BACK)) player.seekBack()
  }

  fun seekForward() {
    val player = playerManager.player.get()
    if (player.isCommandAvailable(Player.COMMAND_SEEK_FORWARD)) player.seekForward()
  }

  fun nextChapterFromMediaNotification(): Boolean {
    return chapterFromMediaNotification(isPrevious = false)
  }

  fun previousChapterFromMediaNotification(): Boolean {
    return chapterFromMediaNotification(isPrevious = true)
  }

  fun nextChapterFromWidget(): Boolean = chapterFromWidget(isPrevious = false)

  fun previousChapterFromWidget(): Boolean = chapterFromWidget(isPrevious = true)

  private fun chapterFromMediaNotification(isPrevious: Boolean): Boolean {
    val currentUiState = uiState.value
    val isEnabled =
      if (isPrevious) previousChapterControlState(currentUiState).enabled
      else nextChapterControlState(currentUiState).enabled
    if (!isEnabled) return false

    return changeChapter(currentUiState, isPrevious)
  }

  private fun chapterFromWidget(isPrevious: Boolean): Boolean {
    val currentUiState = uiState.value
    val isEpisode = currentUiState.episodeId.isNotBlank()
    val chapters = if (isEpisode) currentUiState.episodeChapters else currentUiState.playerChapters
    val currentChapter =
      if (isEpisode) currentUiState.currentEpisodeChapter else currentUiState.currentChapter
    val chapterIndex = currentChapter?.let(chapters::indexOf) ?: -1
    val canMove =
      chapters.size > 1 &&
        chapterIndex in chapters.indices &&
        if (isPrevious) chapterIndex > 0 else chapterIndex < chapters.lastIndex
    if (!canMove) return false

    if (isEpisode) {
      val player = playerManager.player.get()
      if (!player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)) return false
      val targetIndex = chapterIndex + if (isPrevious) -1 else 1
      val targetChapter = chapters[targetIndex]
      player.seekTo((targetChapter.startTimeSeconds * 1000).toLong())
      uiState.value =
        currentUiState.copy(
          currentTime = targetChapter.startTimeSeconds,
          currentEpisodeChapter = targetChapter,
        )
      return true
    }

    return changeChapter(currentUiState, isPrevious)
  }

  private fun changeChapter(currentUiState: PlayerUiState, isPrevious: Boolean): Boolean {
    if (isChapterTransitioning.value) return false
    isChapterTransitioning.value = true
    return try {
      val shouldPlay = playerManager.player.get().playWhenReady
      uiState.value = playerRepository.previousNextChapter(currentUiState, isPrevious)
      if (uiState.value.state is PlayerState.Hidden) {
        isChapterTransitioning.value = false
        return false
      }
      playContent(shouldPlay)
      true
    } catch (exception: RuntimeException) {
      isChapterTransitioning.value = false
      throw exception
    }
  }

  fun completeChapterTransition() {
    isChapterTransitioning.value = false
  }

  fun changeContent() {
    val current = uiState.value
    playerManager.player.get().apply {
      val multiTrackWithChapters = state.mediaStructure() == MediaStructure.MultiTrackWithChapters
      if (multiTrackWithChapters) {
        val mediaItems = mediaItemMapper.toMediaItemList(current)
        val positionMs = current.currentTime.toLong() * 1000
        setMediaItems(mediaItems, 0, positionMs)
      } else {
        val mediaItem = mediaItemMapper.toMediaItem(current, state)
        val positionMs = current.currentTime.toLong() * 1000
        setMediaItem(mediaItem, positionMs)
      }
      setPlaybackSpeed(current.advancedControl.speed)
      if (current.advancedControl.sleepTimerLeft > Duration.ZERO) {
        val control = current.advancedControl
        startSleepTimer(control.sleepTimerLeft, control.sleepTimerDuration)
      } else {
        clearTimer()
      }
      prepare()
    }
  }

  fun sleepTimer(duration: Duration) {
    startSleepTimer(duration, duration)
  }

  private fun startSleepTimer(duration: Duration, originalDuration: Duration) {
    sleepTimerJob?.cancel()
    uiState.update {
      val advancedControl =
        it.advancedControl.copy(sleepTimerLeft = duration, sleepTimerDuration = originalDuration)
      it.copy(advancedControl = advancedControl)
    }
    timerManager.start(duration, { playerManager.player.get().pause() })
    collectSleepTimer()
  }

  fun clearTimer() {
    timerManager.clear()
    uiState.update {
      it.copy(
        advancedControl =
          it.advancedControl.copy(
            sleepTimerLeft = Duration.ZERO,
            sleepTimerDuration = Duration.ZERO,
          )
      )
    }
  }

  fun sleepTimerFromMediaNotification() {
    val current = uiState.value.advancedControl
    val duration =
      notificationPrefs.value.nextSleepTimerDuration(
        current.sleepTimerLeft > Duration.ZERO,
        current.sleepTimerDuration,
      )
    if (duration > Duration.ZERO) sleepTimer(duration) else clearTimer()
  }

  fun changeSpeedFromMediaNotification(): Boolean {
    val prefs = notificationPrefs.value
    val currentSpeed = uiState.value.advancedControl.speed
    val speed =
      if (prefs.playbackSpeedMode == PlaybackSpeedNotificationMode.Toggle) {
        togglePlaybackSpeed(currentSpeed, prefs.playbackSpeedToggleTarget)
      } else {
        nextPlaybackSpeed(currentSpeed, prefs.playbackSpeedCycle)
      }
    setPlaybackSpeed(speed)
    return true
  }

  private fun setPlaybackSpeed(speed: Float) {
    uiState.update { playerRepository.changeSpeed(it, speed) }
    playerManager.player.get().setPlaybackSpeed(speed)
  }

  fun emptyState(): PlayerUiState {
    playbackProgressJob?.cancel()
    playbackProgressJob = null
    listenPlayer?.cancel()
    listenPlayer = null
    sleepTimerJob?.cancel()
    sleepTimerJob = null
    timerManager.clear()
    isChapterTransitioning.value = false
    playPauseControlStateHolder.update(playPauseControlStateMapper.map(emptyControlSnapshot()))
    return PlayerUiState()
  }

  fun syncSession() {
    sessionManager.start(uiState.value)
  }

  private var playbackProgressJob: Job? = null
  private var listenPlayer: Job? = null
  private var sleepTimerJob: Job? = null

  private fun listenPlayer() {
    listenPlayer?.cancel()
    listenPlayer =
      playerEventListener
        .get()
        .listen(
          uiState.value,
          changeChapterCallback(),
          { events ->
            if (
              events.containsAny(
                Player.EVENT_PLAYBACK_STATE_CHANGED,
                Player.EVENT_PLAY_WHEN_READY_CHANGED,
                Player.EVENT_IS_LOADING_CHANGED,
                Player.EVENT_IS_PLAYING_CHANGED,
                Player.EVENT_AVAILABLE_COMMANDS_CHANGED,
              )
            ) {
              syncControlStates()
            }
          },
        )
    syncControlStates()
  }

  private fun syncControlStates() {
    with(playerManager.player.get()) {
      val playPause =
        playPauseControlStateMapper.map(
          PlayerControlSnapshot(
            isPlaying = isPlaying,
            playWhenReady = playWhenReady,
            isLoading = isLoading,
            playbackState = playbackState,
            playPauseEnabled = Util.shouldEnablePlayPauseButton(this),
            showPlayIcon = Util.shouldShowPlayButton(this),
          )
        )
      val seekControls =
        SeekControlsState(
          seekBackEnabled = isCommandAvailable(Player.COMMAND_SEEK_BACK),
          seekForwardEnabled = isCommandAvailable(Player.COMMAND_SEEK_FORWARD),
          seekSliderEnabled = isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM),
        )
      playPauseControlStateHolder.update(playPause)
      uiState.update { it.copy(playPause = playPause, seekControls = seekControls) }
    }
  }

  private fun emptyControlSnapshot() =
    PlayerControlSnapshot(
      isPlaying = false,
      playWhenReady = false,
      isLoading = false,
      playbackState = Player.STATE_IDLE,
      playPauseEnabled = false,
      showPlayIcon = true,
    )

  private fun changeChapterCallback() = {
    uiState.update { playerRepository.previousNextChapter(it, false) }
    if (uiState.value.state !is PlayerState.Hidden) playContent()
  }

  private fun collectPlaybackProgress() {
    playbackProgressJob?.cancel()
    playbackProgressJob = playbackScope.launch {
      playerManager.player.get().playbackProgressFlow().collect { raw ->
        uiState.update { playerRepository.toPlayback(it, raw) }
      }
    }
  }

  private fun collectSleepTimer() {
    sleepTimerJob?.cancel()
    sleepTimerJob = playbackScope.launch {
      timerManager.duration.collect { currentDuration ->
        uiState.update {
          val updatedAdvancedControl =
            it.advancedControl.copy(
              sleepTimerLeft = currentDuration,
              sleepTimerDuration =
                if (currentDuration > Duration.ZERO) it.advancedControl.sleepTimerDuration
                else Duration.ZERO,
            )
          it.copy(advancedControl = updatedAdvancedControl)
        }
      }
    }
  }
}
