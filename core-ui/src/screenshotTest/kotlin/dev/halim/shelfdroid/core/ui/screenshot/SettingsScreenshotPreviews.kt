package dev.halim.shelfdroid.core.ui.screenshot

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import com.android.tools.screenshot.PreviewTest
import dev.halim.shelfdroid.core.data.screen.settings.SettingsUiState
import dev.halim.shelfdroid.core.data.screen.settings.home.SettingsHomeUiState
import dev.halim.shelfdroid.core.data.screen.settings.podcast.SettingsPodcastUiState
import dev.halim.shelfdroid.core.prefs.CrudPrefs
import dev.halim.shelfdroid.core.prefs.UserPrefs
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.preview.AnimatedPreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.settings.SettingsScreenContent
import dev.halim.shelfdroid.core.ui.screen.settings.home.SettingsHomeScreenContent
import dev.halim.shelfdroid.core.ui.screen.settings.listeningsession.SettingsListeningSessionContent
import dev.halim.shelfdroid.core.ui.screen.settings.notification.SettingsNotificationContent
import dev.halim.shelfdroid.core.ui.screen.settings.player.SettingsPlayerContent
import dev.halim.shelfdroid.core.ui.screen.settings.podcast.SettingsPodcastScreenContent
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchScreenContent
import dev.halim.shelfdroid.core.ui.screen.settings.search.rememberSettingsSearchIndex
import dev.halim.shelfdroid.core.ui.screen.settings.widget.SettingsWidgetScreen
import dev.halim.shelfdroid.core.ui.screen.settingsplayback.SettingsPlaybackContent
import dev.halim.shelfdroid.core.ui.screen.settingsplayback.playbackSettingsSearchDefinitions

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsServerScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    SettingsScreenContent(SettingsUiState(isAdmin = true, openServerByDefault = true))
  }
}

@PreviewTest
@androidx.compose.ui.tooling.preview.Preview(widthDp = 390, heightDp = 1540)
@Composable
fun SettingsFullAppScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    SettingsScreenContent(SettingsUiState(isAdmin = true, canDelete = true))
  }
}

@PreviewTest
@androidx.compose.ui.tooling.preview.Preview(widthDp = 360, heightDp = 800, fontScale = 1.6f)
@Composable
fun SettingsLargeTextScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    SettingsScreenContent(SettingsUiState(isAdmin = true, canDelete = true))
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsScreenScreenshot() {
  val uiState = SettingsUiState(canDelete = true)
  PreviewWrapper(dynamicColor = false) { SettingsScreenContent(uiState) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsSearchScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    val query = "speed"
    val index = rememberSettingsSearchIndex(playbackSettingsSearchDefinitions())
    SettingsSearchScreenContent(
      textFieldValue = TextFieldValue(query),
      results = index.search(query),
      searchTitle = stringResource(R.string.settings_search),
      listState = rememberLazyListState(),
      focusRequester = remember { FocusRequester() },
      onQueryChanged = {},
      onSearch = {},
      onSettingSelected = {},
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsHomeScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    SettingsHomeScreenContent(uiState = SettingsHomeUiState(canDelete = true))
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsPlaybackScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) { SettingsPlaybackContent() }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsPlayerScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) { SettingsPlayerContent() }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsWidgetScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    SettingsWidgetScreen(
      snackbarHostState = remember { SnackbarHostState() },
      onRequestPin = { false },
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsNotificationScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) { SettingsNotificationContent() }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsPodcastScreenScreenshot() {
  val uiState =
    SettingsPodcastUiState(
      crudPrefs = CrudPrefs(hardDelete = true),
      userPrefs = UserPrefs(isAdmin = true),
    )
  PreviewWrapper(dynamicColor = false) { SettingsPodcastScreenContent(uiState) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SettingsListeningSessionScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { SettingsListeningSessionContent() }
}
