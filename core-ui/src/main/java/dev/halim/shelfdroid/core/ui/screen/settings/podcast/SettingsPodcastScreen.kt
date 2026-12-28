package dev.halim.shelfdroid.core.ui.screen.settings.podcast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.halim.shelfdroid.core.data.screen.settings.podcast.SettingsPodcastUiState
import dev.halim.shelfdroid.core.prefs.CrudPrefs
import dev.halim.shelfdroid.core.prefs.UserPrefs
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.components.MySwitch
import dev.halim.shelfdroid.core.ui.components.TextTitleMedium
import dev.halim.shelfdroid.core.ui.navigation.SettingsSearchDestination
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchDefinition
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchSettingId
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchTarget

internal fun podcastSettingsSearchDefinitions(
  canDelete: Boolean,
  isAdmin: Boolean,
): List<SettingsSearchDefinition> = buildList {
  val settingsAndPodcast = listOf(R.string.settings, R.string.podcast)
  if (canDelete) {
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.PODCAST_PERMANENT_DELETE,
        SettingsSearchDestination.PODCAST,
        R.string.user_permanent_deletion,
        settingsAndPodcast,
        keywords = "delete episode hard",
        aliases = listOf("permanently delete episodes"),
      )
    )
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.AUTO_SELECT_FINISHED_EPISODES,
        SettingsSearchDestination.PODCAST,
        R.string.auto_select_finished_episodes,
        settingsAndPodcast,
        keywords = "select completed played episodes",
        aliases = listOf("select played episodes automatically"),
      )
    )
  }
  if (isAdmin) {
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.HIDE_DOWNLOADED_EPISODES,
        SettingsSearchDestination.PODCAST,
        R.string.hide_downloaded_episodes,
        settingsAndPodcast,
        keywords = "filter offline downloads",
        aliases = listOf("hide offline episodes"),
      )
    )
  }
}

@Composable
fun SettingsPodcastScreen(
  viewModel: SettingsPodcastViewModel = hiltViewModel(),
  searchTargetId: String? = null,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  SettingsPodcastScreenContent(uiState, viewModel::onEvent, searchTargetId)
}

@Composable
internal fun SettingsPodcastScreenContent(
  uiState: SettingsPodcastUiState = SettingsPodcastUiState(),
  onEvent: (SettingsPodcastEvent) -> Unit = {},
  searchTargetId: String? = null,
) {
  val canAdd by remember(uiState.userPrefs.isAdmin) { mutableStateOf(uiState.userPrefs.isAdmin) }
  val canDelete by
    remember(uiState.userPrefs.isAdmin, uiState.userPrefs.delete) {
      mutableStateOf(uiState.userPrefs.delete || uiState.userPrefs.isAdmin)
    }
  Column(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.Bottom,
  ) {
    if (canDelete) {
      TextTitleMedium(text = stringResource(R.string.delete))
      SettingsSearchTarget(
        settingId = SettingsSearchSettingId.PODCAST_PERMANENT_DELETE,
        label = stringResource(R.string.user_permanent_deletion),
        targetSettingId = searchTargetId,
      ) {
        MySwitch(
          modifier = Modifier.padding(start = 8.dp),
          title = stringResource(R.string.user_permanent_deletion),
          checked = uiState.crudPrefs.episodeHardDelete,
          contentDescription = stringResource(R.string.user_permanent_deletion),
          onCheckedChange = { onEvent(SettingsPodcastEvent.SwitchHardDelete(it)) },
        )
      }
      SettingsSearchTarget(
        settingId = SettingsSearchSettingId.AUTO_SELECT_FINISHED_EPISODES,
        label = stringResource(R.string.auto_select_finished_episodes),
        targetSettingId = searchTargetId,
      ) {
        MySwitch(
          modifier = Modifier.padding(start = 8.dp),
          title = stringResource(R.string.auto_select_finished_episodes),
          checked = uiState.crudPrefs.episodeAutoSelectFinished,
          contentDescription = stringResource(R.string.auto_select_finished_episodes),
          onCheckedChange = { onEvent(SettingsPodcastEvent.SwitchAutoSelectFinished(it)) },
        )
      }
    }
    Spacer(modifier = Modifier.height(16.dp))

    if (canAdd) {
      TextTitleMedium(text = stringResource(R.string.add_episode))
      SettingsSearchTarget(
        settingId = SettingsSearchSettingId.HIDE_DOWNLOADED_EPISODES,
        label = stringResource(R.string.hide_downloaded_episodes),
        targetSettingId = searchTargetId,
      ) {
        MySwitch(
          modifier = Modifier.padding(start = 8.dp),
          title = stringResource(R.string.hide_downloaded_episodes),
          checked = uiState.crudPrefs.addEpisodeHideDownloaded,
          contentDescription = stringResource(R.string.hide_downloaded_episodes),
          onCheckedChange = { onEvent(SettingsPodcastEvent.SwitchHideDownloaded(it)) },
        )
      }
    }
  }
}

@ShelfDroidPreview
@Composable
fun SettingsPodcastScreenContentPreview() {
  val uiState =
    SettingsPodcastUiState(
      crudPrefs = CrudPrefs(hardDelete = true),
      userPrefs = UserPrefs(isAdmin = true),
    )
  PreviewWrapper(dynamicColor = false) { SettingsPodcastScreenContent(uiState) }
}

@ShelfDroidPreview
@Composable
fun PodcastScreenContentDynamicPreview() {
  val uiState =
    SettingsPodcastUiState(
      crudPrefs = CrudPrefs(hardDelete = true),
      userPrefs = UserPrefs(delete = true),
    )
  PreviewWrapper(dynamicColor = true) { SettingsPodcastScreenContent(uiState) }
}
