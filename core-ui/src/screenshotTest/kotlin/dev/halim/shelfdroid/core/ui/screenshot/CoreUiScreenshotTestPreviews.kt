@file:OptIn(ExperimentalMaterial3Api::class)

package dev.halim.shelfdroid.core.ui.screenshot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import dev.halim.shelfdroid.core.PlayPauseControlState
import dev.halim.shelfdroid.core.PlaybackProgress
import dev.halim.shelfdroid.core.SeekControlsState
import dev.halim.shelfdroid.core.data.GenericState
import dev.halim.shelfdroid.core.data.screen.home.HomeCatalogState
import dev.halim.shelfdroid.core.data.screen.podcast.PodcastUiState
import dev.halim.shelfdroid.core.prefs.DisplayPrefs
import dev.halim.shelfdroid.core.prefs.Prefs
import dev.halim.shelfdroid.core.prefs.UserPrefs
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.components.CoverNoAnimation
import dev.halim.shelfdroid.core.ui.components.MyAlertDialogWithCheckbox
import dev.halim.shelfdroid.core.ui.player.SmallPlayerContent
import dev.halim.shelfdroid.core.ui.player.bigplayer.BigPlayerContent
import dev.halim.shelfdroid.core.ui.player.bigplayer.ChapterBottomSheet
import dev.halim.shelfdroid.core.ui.preview.AnimatedPreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.Defaults
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.preview.sheetState
import dev.halim.shelfdroid.core.ui.screen.book.BookScreenContent
import dev.halim.shelfdroid.core.ui.screen.edititem.tabs.EpisodesTab
import dev.halim.shelfdroid.core.ui.screen.episode.EpisodeScreenContent
import dev.halim.shelfdroid.core.ui.screen.home.HomeScreenContent
import dev.halim.shelfdroid.core.ui.screen.login.LoginScreenContent
import dev.halim.shelfdroid.core.ui.screen.podcast.PodcastScreenContent

private val podcastEpisodeListState =
  PodcastUiState(
    state = GenericState.Success,
    title = Defaults.TITLE,
    author = Defaults.AUTHOR_NAME,
    description = Defaults.DESCRIPTION,
    episodes = Defaults.EPISODES,
    canDeleteEpisode = true,
  )

@PreviewTest
@ShelfDroidPreview
@Composable
fun HomeScreenGridScreenshot() {
  HomeBooksPreview(listView = false)
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun HomeScreenListScreenshot() {
  HomeBooksPreview(listView = true)
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun HomeMiscScreenScreenshot() {
  val uiState = Defaults.HOME_UI_STATE.copy(prefs = Prefs(userPrefs = UserPrefs(isAdmin = true)))
  val libraryCount = uiState.librariesUiState.size + 1
  val pagerState = rememberPagerState(initialPage = libraryCount - 1, pageCount = { libraryCount })
  AnimatedPreviewWrapper(dynamicColor = false) {
    HomeScreenContent(libraryCount = libraryCount, pagerState = pagerState, uiState = uiState)
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun BookScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { BookScreenContent(onPlayClicked = {}) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun PodcastEpisodeListListeningScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    PodcastScreenContent(uiState = podcastEpisodeListState)
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun PodcastEpisodeListSelectionScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    PodcastScreenContent(
      uiState =
        podcastEpisodeListState.copy(
          isSelectionMode = true,
          selectedEpisodeIds = setOf("2", "5"),
        )
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EditItemEpisodesTabScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    EpisodesTab(uiState = Defaults.EDIT_ITEM_PODCAST_UI_STATE)
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EditItemEpisodesTabEmptyScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    EpisodesTab(uiState = Defaults.EDIT_ITEM_PODCAST_UI_STATE.copy(episodes = emptyList()))
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EpisodeScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { EpisodeScreenContent() }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun LoginScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) { LoginScreenContent() }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun LoginScreenMixedMethodsScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    LoginScreenContent(uiState = Defaults.LOGIN_MIXED_METHODS_UI_STATE)
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun LoginScreenForcedReLoginScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    LoginScreenContent(uiState = Defaults.LOGIN_RELOGIN_UI_STATE)
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun LoginScreenOpenIdOnlyScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    LoginScreenContent(uiState = Defaults.LOGIN_OPEN_ID_ONLY_UI_STATE)
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun SmallPlayerScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    Column {
      Box(modifier = Modifier.weight(1f))
      SmallPlayerContent(onClicked = {}, onSwipeUp = {}, onSwipeDown = {})
    }
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun BigPlayerScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    BigPlayerContent(
      id = Defaults.BOOK_ID,
      title = Defaults.BOOK_TITLE,
      author = Defaults.BOOK_AUTHOR,
      progress = PlaybackProgress(position = 740, duration = 3_600, progress = 0.205f),
      chapters = Defaults.DEFAULT_PLAYER_CHAPTER_LIST,
      currentChapter = Defaults.DEFAULT_PLAYER_CHAPTER_LIST[1],
      bookmarks = Defaults.DEFAULT_PLAYER_BOOKMARK_LIST,
      newBookmarkTime = Defaults.DEFAULT_PLAYER_BOOKMARK,
      playPause = PlayPauseControlState(enabled = true),
      seekControls =
        SeekControlsState(
          seekBackEnabled = true,
          seekForwardEnabled = true,
          seekSliderEnabled = true,
        ),
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun CoverFallbackScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    CoverNoAnimation(modifier = Modifier.padding(16.dp), coverUrl = "")
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun DeleteDialogScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    MyAlertDialogWithCheckbox(
      showDialog = true,
      title = stringResource(R.string.delete),
      text = stringResource(R.string.dialog_delete_episode),
      confirmText = stringResource(R.string.delete),
      onConfirm = {},
      checkboxChecked = true,
      onCheckboxChange = { _ -> },
      checkboxText = stringResource(R.string.delete_from_file_system),
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun ChapterBottomSheetScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    ChapterBottomSheet(
      sheetState = sheetState(LocalDensity.current),
      chapters = Defaults.DEFAULT_PLAYER_CHAPTER_LIST,
      currentChapter = Defaults.DEFAULT_PLAYER_CHAPTER,
    )
  }
}

@Composable
private fun HomeBooksPreview(listView: Boolean) {
  val pagerState = rememberPagerState(pageCount = { 2 })
  val library = Defaults.HOME_LIBRARY_STATE.first()
  val uiState =
    Defaults.HOME_UI_STATE.copy(
      catalog =
        HomeCatalogState.Ready(
          listOf(library.copy(books = library.books.map { it.copy(cover = "") }))
        ),
      prefs = Prefs(displayPrefs = DisplayPrefs(listView = listView)),
    )
  AnimatedPreviewWrapper(dynamicColor = false) {
    HomeScreenContent(libraryCount = 2, pagerState = pagerState, uiState = uiState)
  }
}
