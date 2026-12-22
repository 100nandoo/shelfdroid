package dev.halim.shelfdroid.core.ui.screen.settings.search

import dev.halim.shelfdroid.core.data.screen.settings.notification.SettingsNotificationUiState
import dev.halim.shelfdroid.core.prefs.MediaNotificationAction
import dev.halim.shelfdroid.core.prefs.PlaybackSpeedNotificationMode
import dev.halim.shelfdroid.core.ui.navigation.SettingsSearchDestination
import dev.halim.shelfdroid.core.ui.screen.settings.home.homeSettingsSearchDefinitions
import dev.halim.shelfdroid.core.ui.screen.settings.notification.notificationSettingsSearchDefinitions
import dev.halim.shelfdroid.core.ui.screen.settings.notification.resolveNotificationSearchTarget
import dev.halim.shelfdroid.core.ui.screen.settings.player.playerSettingsSearchDefinitions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSearchOwnershipTest {
  @Test
  fun revokingHomeDeleteAccessRemovesThePreviouslyVisibleResult() {
    val permanentDeleteId = SettingsSearchSettingId.PERMANENT_DELETE
    val visibleIndex = index(homeSettingsSearchDefinitions(canDelete = true).map { it.toEntry() })
    val selectedEntry = visibleIndex.search("permanently delete").single()

    val currentIndex = index(homeSettingsSearchDefinitions(canDelete = false).map { it.toEntry() })

    assertFalse(currentIndex.contains(selectedEntry.id))
  }

  @Test
  fun playbackSpeedStepSearchResultKeepsItsPlayerDestinationAndTargetId() {
    val definition =
      playerSettingsSearchDefinitions().single {
        it.id == SettingsSearchSettingId.PLAYBACK_SPEED_STEP
      }
    val result =
      index(listOf(definition.toEntry("Use 0.2 speed steps")))
        .search("playback speed step")
        .single()

    assertEquals(SettingsSearchDestination.PLAYER, result.destination)
    assertEquals(SettingsSearchSettingId.PLAYBACK_SPEED_STEP, result.id)
  }

  @Test
  fun hiddenPlaybackSpeedCycleResultLandsOnItsModePrerequisite() {
    val definition =
      notificationSettingsSearchDefinitions().single {
        it.id == SettingsSearchSettingId.PLAYBACK_SPEED_CYCLE
      }
    val result =
      index(listOf(definition.toEntry("Playback speed cycle")))
        .search("cycle playback speeds")
        .single()
    val uiState =
      SettingsNotificationUiState(
        firstAction = MediaNotificationAction.PlaybackSpeed,
        playbackSpeedMode = PlaybackSpeedNotificationMode.Toggle,
      )

    val landing =
      resolveNotificationSearchTarget(
        result.id,
        uiState,
        sleepTimerEnabled = false,
        playbackSpeedEnabled = true,
      )

    assertTrue(notificationSettingsSearchDefinitions().any { it.id == result.id })
    assertEquals(SettingsSearchSettingId.PLAYBACK_SPEED_MODE, landing.targetSettingId)
  }

  private fun index(entries: List<SettingsSearchEntry>) = SettingsSearchIndex(entries)

  private fun SettingsSearchDefinition.toEntry(title: String = id) =
    SettingsSearchEntry(
      id = id,
      destination = destination,
      title = title,
      path = pathResourceIds.map(Int::toString),
      keywords = keywords,
      aliases = aliases,
    )
}
