package dev.halim.shelfdroid.core.data.screen.settings.player

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import dev.halim.shelfdroid.core.data.prefs.PrefsRepository
import dev.halim.shelfdroid.core.datastore.DataStoreManager
import dev.halim.shelfdroid.core.prefs.NotificationPrefs
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsPlayerRepositoryTest {

  @Test
  fun concurrentPlayerSettingsUpdates_preserveSelectionsAndNotificationSpeeds() = runBlocking {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val file = Files.createTempFile("settings-player", ".preferences_pb").toFile()
    file.deleteOnExit()
    try {
      val dataStore = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
      val prefsRepository = PrefsRepository(DataStoreManager(dataStore))
      val repository = SettingsPlayerRepository(prefsRepository)
      val notificationPrefs =
        NotificationPrefs(
          playbackSpeedCycle = listOf(1f, 1.75f, 2f),
          playbackSpeedToggleTarget = 1.75f,
        )
      prefsRepository.updateNotificationPrefs(notificationPrefs)
      assertFalse(repository.playerPrefs.first().usePointTwoSpeedSteps)

      coroutineScope {
        repeat(100) {
          launch { repository.updateSeekBackSeconds(60) }
          launch { repository.updateSeekForwardSeconds(15) }
          launch { repository.updateSpeedSteps(true) }
        }
      }

      val prefs = repository.playerPrefs.first()
      assertEquals(60, prefs.seekBackSeconds)
      assertEquals(15, prefs.seekForwardSeconds)
      assertTrue(prefs.usePointTwoSpeedSteps)
      assertEquals(notificationPrefs, prefsRepository.notificationPrefs.first())
    } finally {
      scope.cancel()
      file.delete()
    }
  }
}
