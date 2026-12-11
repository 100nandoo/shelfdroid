package dev.halim.shelfdroid.media.playback

import androidx.media3.exoplayer.ExoPlayer
import dagger.Lazy
import dev.halim.shelfdroid.core.AdvancedControl
import dev.halim.shelfdroid.core.PlayPauseControlStateHolder
import dev.halim.shelfdroid.core.PlayerInternalStateHolder
import dev.halim.shelfdroid.core.data.prefs.PrefsRepository
import dev.halim.shelfdroid.core.data.screen.player.PlayerRepository
import dev.halim.shelfdroid.core.prefs.NotificationPrefs
import dev.halim.shelfdroid.core.prefs.PlayerPrefs
import dev.halim.shelfdroid.media.exoplayer.ExoPlayerManager
import dev.halim.shelfdroid.media.exoplayer.PlayerEventListener
import dev.halim.shelfdroid.media.mediaitem.MediaItemMapper
import dev.halim.shelfdroid.media.misc.SessionManager
import dev.halim.shelfdroid.media.misc.TimerManager
import dev.halim.shelfdroid.media.playback.controls.PlayPauseControlStateMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerStoreSpeedStepTest {
  private val dispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(dispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun enablingFineStepsClampsCurrentPlaybackAndNotificationCanStillSelectTwoTimes() =
    runTest(dispatcher) {
      val player = mock(ExoPlayer::class.java)
      val playerManager = mock(ExoPlayerManager::class.java)
      `when`(playerManager.player).thenReturn(Lazy { player })
      val prefs = MutableStateFlow(PlayerPrefs())
      val prefsRepository = mock(PrefsRepository::class.java)
      `when`(prefsRepository.playerPrefs).thenReturn(prefs)
      `when`(prefsRepository.notificationPrefs).thenReturn(MutableStateFlow(NotificationPrefs()))
      val repository = mock(PlayerRepository::class.java)
      val store =
        PlayerStore(
          playerEventListener = Lazy { mock(PlayerEventListener::class.java) },
          playerManager = playerManager,
          playPauseControlStateHolder = mock(PlayPauseControlStateHolder::class.java),
          playPauseControlStateMapper = PlayPauseControlStateMapper(),
          playerRepository = repository,
          mediaItemMapper = mock(MediaItemMapper::class.java),
          timerManager = mock(TimerManager::class.java),
          sessionManager = mock(SessionManager::class.java),
          state = mock(PlayerInternalStateHolder::class.java),
          prefsRepository = prefsRepository,
        )
      runCurrent()
      val active =
        store.uiState.value.copy(id = "book", advancedControl = AdvancedControl(speed = 2f))
      val clamped = active.copy(advancedControl = AdvancedControl(speed = 1.8f))
      val fineSteps = clamped.copy(usePointTwoSpeedSteps = true)
      val notificationSpeed = fineSteps.copy(advancedControl = active.advancedControl)
      doReturn(clamped).`when`(repository).changeSpeed(active, 1.8f)
      doReturn(notificationSpeed).`when`(repository).changeSpeed(fineSteps, 2f)
      store.uiState.value = active

      prefs.value = prefs.value.copy(usePointTwoSpeedSteps = true)
      runCurrent()
      assertEquals(fineSteps, store.uiState.value)
      verify(player).setPlaybackSpeed(1.8f)

      store.changeSpeedFromMediaNotification()
      prefs.value = prefs.value.copy(seekBackSeconds = 30)
      runCurrent()
      assertEquals(notificationSpeed, store.uiState.value)
      verify(player).setPlaybackSpeed(2f)
    }
}
