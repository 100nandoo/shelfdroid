package dev.halim.shelfdroid.core.ui.screenshot

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.halim.shelfdroid.core.data.GenericState
import dev.halim.shelfdroid.core.data.metadata.custommetadata.CustomMetadataProvider
import dev.halim.shelfdroid.core.data.metadata.custommetadata.CustomMetadataUiState
import dev.halim.shelfdroid.core.data.metadata.genre.GenreUiState
import dev.halim.shelfdroid.core.data.metadata.tag.TagUiState
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.metadata.MetadataUtilsScreen
import dev.halim.shelfdroid.core.ui.screen.metadata.custommetadata.CustomMetadataContent
import dev.halim.shelfdroid.core.ui.screen.metadata.genre.GenreContent
import dev.halim.shelfdroid.core.ui.screen.metadata.tag.TagContent

@PreviewTest
@ShelfDroidPreview
@Composable
fun MetadataUtilsScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    MetadataUtilsScreen(
      onTagsClicked = {},
      onGenresClicked = {},
      onCustomProvidersClicked = {},
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun TagScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    TagContent(
      uiState = TagUiState(state = GenericState.Success, tags = listOf("Adventure", "History")),
      onEvent = {},
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun GenreScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    GenreContent(
      uiState =
        GenreUiState(state = GenericState.Success, genres = listOf("Drama", "Science Fiction")),
      onEvent = {},
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun CustomMetadataScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    CustomMetadataContent(
      uiState =
        CustomMetadataUiState(
          state = GenericState.Success,
          providers =
            listOf(
              CustomMetadataProvider(
                id = "google-books",
                name = "Google Books",
                url = "https://books.google.com",
              )
            ),
        ),
      onEvent = {},
    )
  }
}
