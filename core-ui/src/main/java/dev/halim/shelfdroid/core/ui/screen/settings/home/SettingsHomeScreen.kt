package dev.halim.shelfdroid.core.ui.screen.settings.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.halim.shelfdroid.core.data.screen.settings.home.SettingsHomeUiState
import dev.halim.shelfdroid.core.prefs.BookSort
import dev.halim.shelfdroid.core.prefs.Filter
import dev.halim.shelfdroid.core.prefs.PodcastSort
import dev.halim.shelfdroid.core.prefs.SortOrder
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.components.ChipDropdownMenu
import dev.halim.shelfdroid.core.ui.components.LabelPosition
import dev.halim.shelfdroid.core.ui.components.MySwitch
import dev.halim.shelfdroid.core.ui.components.TextTitleMedium
import dev.halim.shelfdroid.core.ui.event.DisplayPrefsEvent
import dev.halim.shelfdroid.core.ui.navigation.SettingsSearchDestination
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.settings.SettingsSublabel
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchDefinition
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchSettingId
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchTarget

internal fun homeSettingsSearchDefinitions(canDelete: Boolean): List<SettingsSearchDefinition> {
  val settings = R.string.settings
  val home = R.string.home_screen
  val bookLibraryPath = listOf(settings, home, R.string.book_library)
  val podcastLibraryPath = listOf(settings, home, R.string.podcast_library)
  return buildList {
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.LIST_VIEW,
        SettingsSearchDestination.HOME,
        R.string.list_view,
        listOf(settings, home),
        keywords = "layout catalog books podcasts",
        aliases = listOf("list layout"),
      )
    )
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.SHOW_ONLY_DOWNLOADED,
        SettingsSearchDestination.HOME,
        R.string.show_only_downloaded,
        listOf(settings, home),
        keywords = "offline filter downloads",
        aliases = listOf("downloaded filter", "offline only"),
      )
    )
    if (canDelete) {
      add(
        SettingsSearchDefinition(
          SettingsSearchSettingId.PERMANENT_DELETE,
          SettingsSearchDestination.HOME,
          R.string.user_permanent_delete,
          listOf(settings, home),
          keywords = "delete books podcasts",
          aliases = listOf("hard delete", "permanently delete"),
        )
      )
    }
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.BOOK_SORT,
        SettingsSearchDestination.HOME,
        R.string.sort,
        bookLibraryPath,
        keywords = "books title author order",
        aliases = listOf("book sorting", "sort books"),
      )
    )
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.BOOK_ORDER,
        SettingsSearchDestination.HOME,
        R.string.order,
        bookLibraryPath,
        keywords = "books ascending descending",
        aliases = listOf("book sort order", "sort direction"),
      )
    )
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.PODCAST_SORT,
        SettingsSearchDestination.HOME,
        R.string.sort,
        podcastLibraryPath,
        keywords = "podcasts title author date",
        aliases = listOf("podcast sorting", "sort podcasts"),
      )
    )
    add(
      SettingsSearchDefinition(
        SettingsSearchSettingId.PODCAST_ORDER,
        SettingsSearchDestination.HOME,
        R.string.order,
        podcastLibraryPath,
        keywords = "podcasts ascending descending",
        aliases = listOf("podcast sort order", "sort direction"),
      )
    )
  }
}

@Composable
fun SettingsHomeScreen(
  viewModel: SettingsHomeViewModel = hiltViewModel(),
  searchTargetId: String? = null,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  SettingsHomeScreenContent(
    uiState = uiState,
    onEvent = viewModel::onEvent,
    searchTargetId = searchTargetId,
  )
}

@Composable
fun SettingsHomeScreenContent(
  uiState: SettingsHomeUiState = SettingsHomeUiState(),
  onEvent: (SettingsHomeEvent) -> Unit = {},
  searchTargetId: String? = null,
) {
  Column(
    modifier =
      Modifier.fillMaxSize().padding(vertical = 16.dp).verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.Bottom,
  ) {
    TextTitleMedium(
      Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp),
      text = stringResource(R.string.home_screen),
    )
    val paddingStart = Modifier.padding(start = 24.dp, end = 16.dp)
    SettingsSearchTarget(
      settingId = SettingsSearchSettingId.LIST_VIEW,
      label = stringResource(R.string.list_view),
      targetSettingId = searchTargetId,
    ) {
      MySwitch(
        modifier = paddingStart,
        title = stringResource(R.string.list_view),
        checked = uiState.displayPrefs.listView,
        contentDescription = stringResource(R.string.list_view),
        onCheckedChange = { onEvent(SettingsHomeEvent.SwitchListView(it)) },
      )
    }
    SettingsSearchTarget(
      settingId = SettingsSearchSettingId.SHOW_ONLY_DOWNLOADED,
      label = stringResource(R.string.show_only_downloaded),
      targetSettingId = searchTargetId,
    ) {
      MySwitch(
        modifier = paddingStart,
        title = stringResource(R.string.show_only_downloaded),
        checked = uiState.displayPrefs.filter.isDownloaded(),
        contentDescription = stringResource(R.string.show_only_downloaded),
        onCheckedChange = {
          val filter = if (it) Filter.Downloaded else Filter.All
          onEvent(SettingsHomeEvent.DisplayPrefs(DisplayPrefsEvent.Filter(filter.name)))
        },
      )
    }
    if (uiState.canDelete) {
      SettingsSearchTarget(
        settingId = SettingsSearchSettingId.PERMANENT_DELETE,
        label = stringResource(R.string.user_permanent_delete),
        targetSettingId = searchTargetId,
      ) {
        MySwitch(
          modifier = paddingStart,
          title = stringResource(R.string.user_permanent_delete),
          checked = uiState.crudPrefs.hardDelete,
          contentDescription = stringResource(R.string.user_permanent_delete),
          onCheckedChange = { onEvent(SettingsHomeEvent.SwitchHardDelete(it)) },
        )
      }
    }
    val paddingStartTwo = Modifier.padding(start = 24.dp, top = 4.dp, end = 16.dp)
    SettingsSublabel(
      Modifier.padding(start = 24.dp, top = 4.dp),
      text = stringResource(R.string.book_library),
    )
    SettingsSearchTarget(
      settingId = SettingsSearchSettingId.BOOK_SORT,
      label = stringResource(R.string.sort),
      targetSettingId = searchTargetId,
    ) {
      ChipDropdownMenu(
        modifier = paddingStartTwo.fillMaxWidth(),
        label = stringResource(R.string.sort),
        labelPosition = LabelPosition.Expand,
        options = BookSort.entries.map { it.label },
        initialValue = uiState.displayPrefs.bookSort.label,
        onClick = {
          onEvent(SettingsHomeEvent.DisplayPrefs(DisplayPrefsEvent.BookSort(it)))
        },
      )
    }
    SettingsSearchTarget(
      settingId = SettingsSearchSettingId.BOOK_ORDER,
      label = stringResource(R.string.order),
      targetSettingId = searchTargetId,
    ) {
      ChipDropdownMenu(
        modifier = paddingStartTwo.fillMaxWidth(),
        label = stringResource(R.string.order),
        labelPosition = LabelPosition.Expand,
        options = SortOrder.entries.map { it.name },
        initialValue = uiState.displayPrefs.sortOrder.name,
        onClick = { onEvent(SettingsHomeEvent.DisplayPrefs(DisplayPrefsEvent.SortOrder(it))) },
      )
    }

    SettingsSublabel(
      Modifier.padding(start = 24.dp, top = 4.dp),
      text = stringResource(R.string.podcast_library),
    )
    SettingsSearchTarget(
      settingId = SettingsSearchSettingId.PODCAST_SORT,
      label = stringResource(R.string.sort),
      targetSettingId = searchTargetId,
    ) {
      ChipDropdownMenu(
        modifier = paddingStartTwo.fillMaxWidth(),
        label = stringResource(R.string.sort),
        labelPosition = LabelPosition.Expand,
        options = PodcastSort.entries.map { it.label },
        initialValue = uiState.displayPrefs.podcastSort.label,
        onClick = {
          onEvent(SettingsHomeEvent.DisplayPrefs(DisplayPrefsEvent.PodcastSort(it)))
        },
      )
    }
    SettingsSearchTarget(
      settingId = SettingsSearchSettingId.PODCAST_ORDER,
      label = stringResource(R.string.order),
      targetSettingId = searchTargetId,
    ) {
      ChipDropdownMenu(
        modifier = paddingStartTwo.fillMaxWidth(),
        label = stringResource(R.string.order),
        labelPosition = LabelPosition.Expand,
        options = SortOrder.entries.map { it.name },
        initialValue = uiState.displayPrefs.podcastSortOrder.name,
        onClick = {
          onEvent(SettingsHomeEvent.DisplayPrefs(DisplayPrefsEvent.PodcastSortOrder(it)))
        },
      )
    }
  }
}

@ShelfDroidPreview
@Composable
private fun SettingsHomeScreenContentPreview() {
  PreviewWrapper(dynamicColor = false) {
    SettingsHomeScreenContent(uiState = SettingsHomeUiState(canDelete = true))
  }
}
