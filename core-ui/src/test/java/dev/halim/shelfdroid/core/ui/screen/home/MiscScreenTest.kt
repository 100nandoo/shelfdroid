package dev.halim.shelfdroid.core.ui.screen.home

import dev.halim.shelfdroid.core.prefs.DisplayPrefs
import dev.halim.shelfdroid.core.ui.screen.settings.displaySettingsSearchDefinitions
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchSettingId
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class MiscScreenTest {
  @Test
  fun onlyAdminsCanSearchForTheServerDefault() {
    val id = SettingsSearchSettingId.OPEN_SERVER
    assertFalse(displaySettingsSearchDefinitions(false).any { it.id == id })
    assertTrue(
      displaySettingsSearchDefinitions(true).single { it.id == id }.keywords.contains("default")
    )
  }

  @Test
  fun existingDisplayPreferencesDefaultToAppAndRoundTripTheChoice() {
    val existing = Json.decodeFromString<DisplayPrefs>("""{"listView":false}""")
    assertFalse(existing.openServerByDefault)
    val changed = existing.copy(openServerByDefault = true)
    assertEquals(changed, Json.decodeFromString<DisplayPrefs>(Json.encodeToString(changed)))
  }
}
