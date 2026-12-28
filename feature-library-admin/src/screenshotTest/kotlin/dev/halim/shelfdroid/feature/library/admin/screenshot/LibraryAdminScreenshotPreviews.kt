package dev.halim.shelfdroid.feature.library.admin.screenshot

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.halim.shelfdroid.core.MediaType
import dev.halim.shelfdroid.core.data.GenericState
import dev.halim.shelfdroid.core.data.screen.libraryadmin.LibraryAdminLibrary
import dev.halim.shelfdroid.core.data.screen.libraryadmin.LibraryAdminUiState
import dev.halim.shelfdroid.core.data.screen.libraryadmin.create.LibraryAdminCreateUiState
import dev.halim.shelfdroid.core.data.screen.libraryadmin.create.LibraryAdminDirectory
import dev.halim.shelfdroid.core.data.screen.libraryadmin.create.LibraryAdminDraft
import dev.halim.shelfdroid.core.data.screen.libraryadmin.create.LibraryAdminFilesystem
import dev.halim.shelfdroid.core.data.screen.libraryadmin.create.LibraryAdminFilesystemState
import dev.halim.shelfdroid.core.data.screen.libraryadmin.create.LibraryAdminProvider
import dev.halim.shelfdroid.core.data.screen.libraryadmin.create.LibraryAdminProviderState
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.libraryadmin.LibraryAdminContent
import dev.halim.shelfdroid.core.ui.screen.libraryadmin.create.LibraryAdminCreateContent
import dev.halim.shelfdroid.core.ui.screen.libraryadmin.create.LibraryAdminFilesystemContent

@PreviewTest
@ShelfDroidPreview
@Composable
fun LibraryAdminScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    LibraryAdminContent(
      uiState =
        LibraryAdminUiState(
          state = GenericState.Success,
          isRefreshing = false,
          libraries =
            listOf(
              LibraryAdminLibrary(
                id = "book-library",
                name = "Books",
                mediaType = MediaType.BOOK,
                displayOrder = 0,
              ),
              LibraryAdminLibrary(
                id = "podcast-library",
                name = "Podcasts",
                mediaType = MediaType.PODCAST,
                displayOrder = 1,
              ),
            ),
        )
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun CreateLibraryScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    LibraryAdminCreateContent(
      uiState =
        LibraryAdminCreateUiState(
          providerState =
            LibraryAdminProviderState.Success(
              listOf(
                LibraryAdminProvider(
                  "audible",
                  "Audible",
                )
              )
            )
        )
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EditLibraryScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    LibraryAdminCreateContent(
      uiState =
        LibraryAdminCreateUiState(
          libraryId = "book-library",
          draft = LibraryAdminDraft(name = "Books", folders = listOf("/media/books")),
          providerState =
            LibraryAdminProviderState.Success(
              listOf(
                LibraryAdminProvider(
                  "audible",
                  "Audible",
                )
              )
            ),
        )
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun LibraryFolderPickerScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    LibraryAdminFilesystemContent(
      LibraryAdminCreateUiState(
        filesystemState =
          LibraryAdminFilesystemState.Success(
            path = "/media",
            filesystem =
              LibraryAdminFilesystem(
                isPosix = true,
                directories =
                  listOf(
                    LibraryAdminDirectory("/media/books", "books", 2),
                    LibraryAdminDirectory("/media/podcasts", "podcasts", 2),
                  ),
              ),
          ),
        filesystemHistory = listOf("/"),
      ),
      {},
    )
  }
}
