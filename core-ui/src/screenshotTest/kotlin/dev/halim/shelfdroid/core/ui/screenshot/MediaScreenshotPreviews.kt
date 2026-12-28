package dev.halim.shelfdroid.core.ui.screenshot

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.android.tools.screenshot.PreviewTest
import dev.halim.shelfdroid.core.data.GenericState
import dev.halim.shelfdroid.core.data.screen.addepisode.AddEpisodeFilterState
import dev.halim.shelfdroid.core.data.screen.addepisode.AddEpisodeUiState
import dev.halim.shelfdroid.core.data.screen.addpodcast.AddPodcastState
import dev.halim.shelfdroid.core.data.screen.addpodcast.AddPodcastUiState
import dev.halim.shelfdroid.core.data.screen.editepisode.EditEpisodeUiState
import dev.halim.shelfdroid.core.data.screen.editepisode.EpisodeDetailsForm
import dev.halim.shelfdroid.core.data.screen.searchpodcast.SearchPodcastUi
import dev.halim.shelfdroid.core.data.screen.searchpodcast.SearchPodcastUiState
import dev.halim.shelfdroid.core.ui.preview.AnimatedPreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.Defaults
import dev.halim.shelfdroid.core.ui.preview.Defaults.EDIT_ITEM_PODCAST_UI_STATE
import dev.halim.shelfdroid.core.ui.preview.Defaults.EDIT_ITEM_UI_STATE
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.addepisode.AddEpisodeScreenContent
import dev.halim.shelfdroid.core.ui.screen.addpodcast.AddPodcastScreenContent
import dev.halim.shelfdroid.core.ui.screen.editepisode.EditEpisodeScreenStateContent
import dev.halim.shelfdroid.core.ui.screen.edititem.EditItemScreenStateContent
import dev.halim.shelfdroid.core.ui.screen.searchpodcast.SearchPodcastScreenContent

@PreviewTest
@ShelfDroidPreview
@Composable
fun SearchPodcastScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    SearchPodcastScreenContent(
      uiState =
        SearchPodcastUiState(
          state = GenericState.Success,
          result =
            listOf(
              SearchPodcastUi("", 1, 2, "NPR", "Planet Money", genre = "Finance, News, Business")
            ),
        )
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun AddPodcastScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    AddPodcastScreenContent(
      uiState =
        AddPodcastUiState(
          state = AddPodcastState.ApiSourceFeedSuccess,
          title = "My Awesome Podcast",
          author = "John Doe",
          feedUrl = "https://example.com/feed.xml",
          description = "This is a great podcast about stuff and things.",
          folders = listOf(Defaults.DEFAULT_PODCAST_FOLDER, Defaults.DEFAULT_PODCAST_FOLDER_2),
          selectedFolder = Defaults.DEFAULT_PODCAST_FOLDER_2,
          language = "en",
          path = "My Awesome Podcast",
          genres = listOf("Technology", "Science", "Comedy"),
        )
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun AddEpisodeScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    AddEpisodeScreenContent(
      itemId = "podcast-1",
      uiState =
        AddEpisodeUiState(
          state = GenericState.Success,
          author = Defaults.AUTHOR_NAME,
          title = Defaults.EPISODE_PODCAST,
          cover = "",
          episodes = Defaults.ADD_EPISODE_EPISODES,
          filterState = AddEpisodeFilterState(hideDownloaded = false),
        ),
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EditBookScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    EditItemScreenStateContent(uiState = EDIT_ITEM_UI_STATE, onEvent = {})
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EditPodcastScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    EditItemScreenStateContent(uiState = EDIT_ITEM_PODCAST_UI_STATE, onEvent = {})
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EditEpisodeScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    EditEpisodeScreenStateContent(
      uiState =
        EditEpisodeUiState(
          state = GenericState.Success,
          podcastTitle = Defaults.EPISODE_PODCAST,
          details =
            EpisodeDetailsForm(
              title = Defaults.EPISODE_TITLE,
              season = "1",
              episode = "4",
              description = Defaults.EPISODE_DESCRIPTION,
            ),
        ),
      snackbarHostState = remember { SnackbarHostState() },
      onEvent = {},
    )
  }
}
