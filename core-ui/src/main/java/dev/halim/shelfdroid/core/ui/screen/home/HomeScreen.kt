@file:OptIn(ExperimentalMaterial3Api::class)

package dev.halim.shelfdroid.core.ui.screen.home

import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.halim.shelfdroid.core.data.screen.home.BookUiState
import dev.halim.shelfdroid.core.data.screen.home.HomeCatalogState
import dev.halim.shelfdroid.core.data.screen.home.HomeUiState
import dev.halim.shelfdroid.core.data.screen.home.LibraryDataSyncState
import dev.halim.shelfdroid.core.data.screen.home.PodcastUiState
import dev.halim.shelfdroid.core.extensions.formatDurationShort
import dev.halim.shelfdroid.core.prefs.BookSort
import dev.halim.shelfdroid.core.prefs.DisplayPrefs
import dev.halim.shelfdroid.core.prefs.Filter
import dev.halim.shelfdroid.core.prefs.PodcastSort
import dev.halim.shelfdroid.core.prefs.Prefs
import dev.halim.shelfdroid.core.prefs.SortOrder
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.components.MyIconButton
import dev.halim.shelfdroid.core.ui.components.VisibilityDown
import dev.halim.shelfdroid.core.ui.event.DisplayPrefsEvent
import dev.halim.shelfdroid.core.ui.navigation.Home
import dev.halim.shelfdroid.core.ui.preview.AnimatedPreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.Defaults
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.GenericMessageScreen
import dev.halim.shelfdroid.core.ui.screen.home.item.HomeItem
import dev.halim.shelfdroid.core.ui.screen.home.item.HomeItemBottomSheet
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
  navKey: Home,
  viewModel: HomeViewModel =
    hiltViewModel<HomeViewModel, HomeViewModel.Factory> { factory ->
      factory.create(navKey)
    },
  onBookClicked: (String) -> Unit,
  onPodcastClicked: (String) -> Unit,
  onSettingsClicked: () -> Unit,
  onSearchClicked: (String) -> Unit,
  onSessionClicked: () -> Unit,
  onOpenSessionClicked: () -> Unit,
  onUsersClicked: () -> Unit,
  onLibrariesClicked: () -> Unit,
  onApiKeysClicked: () -> Unit,
  onServerSettingsClicked: () -> Unit,
  onEmailManagementClicked: () -> Unit,
  onAppriseNotificationSettingsClicked: () -> Unit,
  onRssFeedsClicked: () -> Unit,
  onLogsClicked: () -> Unit,
  onBackupsClicked: () -> Unit,
  onMetadataUtilitiesClicked: () -> Unit = {},
  onEditItemClicked: (String) -> Unit = {},
  onAuthenticationSettingsClicked: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val libraryCount = uiState.librariesUiState.size + 1

  ReportDrawnWhen {
    uiState.catalog is HomeCatalogState.Ready &&
      uiState.libraryDataSyncState !is LibraryDataSyncState.Syncing
  }

  val pagerState =
    rememberPagerState(
      pageCount = { libraryCount },
      initialPage = initialHomePage(uiState.currentPage, libraryCount),
    )
  LaunchedEffect(pagerState.currentPage) {
    viewModel.onEvent(HomeEvent.ChangeLibrary(pagerState.currentPage))
  }
  LaunchedEffect(uiState.activeLibraryId, uiState.librariesUiState.map { it.id }) {
    val activeLibraryPage =
      uiState.librariesUiState.indexOfFirst { it.id == uiState.activeLibraryId }
    if (
      activeLibraryPage >= 0 &&
        pagerState.currentPage != libraryCount - 1 &&
        pagerState.currentPage != activeLibraryPage
    ) {
      // Home selection changes do not dispatch PlayerEvents, preserving any buffered playback.
      pagerState.scrollToPage(activeLibraryPage)
    }
  }

  HomeScreenContent(
    Modifier,
    libraryCount,
    pagerState,
    uiState,
    { homeEvent -> viewModel.onEvent(homeEvent) },
    onBookClicked,
    onPodcastClicked,
    onSettingsClicked,
    onSearchClicked,
    onSessionClicked,
    onOpenSessionClicked,
    onUsersClicked,
    onLibrariesClicked,
    onApiKeysClicked,
    onServerSettingsClicked,
    onEmailManagementClicked,
    onAppriseNotificationSettingsClicked,
    onRssFeedsClicked,
    onLogsClicked,
    onBackupsClicked,
    onMetadataUtilitiesClicked,
    onEditItemClicked,
    onAuthenticationSettingsClicked,
  )
}

internal fun initialHomePage(currentPage: Int, libraryCount: Int): Int {
  val lastPage = libraryCount - 1
  return if (currentPage == lastPage) lastPage else if (libraryCount > 1) 1 else 0
}

@Composable
fun HomeScreenContent(
  modifier: Modifier = Modifier,
  libraryCount: Int = 1,
  pagerState: PagerState = rememberPagerState { 1 },
  uiState: HomeUiState = HomeUiState(),
  onEvent: (HomeEvent) -> Unit = {},
  onBookClicked: (String) -> Unit = {},
  onPodcastClicked: (String) -> Unit = {},
  onSettingsClicked: () -> Unit = {},
  onSearchClicked: (String) -> Unit = {},
  onSessionClicked: () -> Unit = {},
  onOpenSessionClicked: () -> Unit = {},
  onUsersClicked: () -> Unit = {},
  onLibrariesClicked: () -> Unit = {},
  onApiKeysClicked: () -> Unit = {},
  onServerSettingsClicked: () -> Unit = {},
  onEmailManagementClicked: () -> Unit = {},
  onAppriseNotificationSettingsClicked: () -> Unit = {},
  onRssFeedsClicked: () -> Unit = {},
  onLogsClicked: () -> Unit = {},
  onBackupsClicked: () -> Unit = {},
  onMetadataUtilitiesClicked: () -> Unit = {},
  onEditItemClicked: (String) -> Unit = {},
  onAuthenticationSettingsClicked: () -> Unit = {},
) {
  val catalog = uiState.catalog
  val libraryDataSyncState = uiState.libraryDataSyncState
  val showOfflineEmptyState =
    catalog is HomeCatalogState.Ready &&
      libraryDataSyncState is LibraryDataSyncState.Offline &&
      uiState.librariesUiState.isEmpty()

  if (libraryDataSyncState is LibraryDataSyncState.Failed) {
    GenericMessageScreen(
      libraryDataSyncState.errorMessage ?: stringResource(R.string.home_sync_failed)
    )
  }

  HorizontalPager(state = pagerState, modifier = Modifier.testTag("catalog")) { page ->
    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
      VisibilityDown(
        libraryDataSyncState is LibraryDataSyncState.Syncing || catalog is HomeCatalogState.Loading
      ) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
      }
      if (pagerState.pageCount - 1 == page) {
        if (showOfflineEmptyState) {
          Text(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(16.dp),
            text = stringResource(R.string.home_offline_empty),
            textAlign = TextAlign.Center,
          )
        }
        MiscScreen(
          modifier = Modifier.weight(1f),
          isAdmin = uiState.prefs.userPrefs.isAdmin,
          onOpenSessionClicked = onOpenSessionClicked,
          onListeningSessionClicked = onSessionClicked,
          onSettingsClicked = onSettingsClicked,
          onUsersClicked = onUsersClicked,
          onLibrariesClicked = onLibrariesClicked,
          onApiKeysClicked = onApiKeysClicked,
          onServerSettingsClicked = onServerSettingsClicked,
          onAuthenticationSettingsClicked = onAuthenticationSettingsClicked,
          onEmailManagementClicked = onEmailManagementClicked,
          onAppriseNotificationSettingsClicked = onAppriseNotificationSettingsClicked,
          onRssFeedsClicked = onRssFeedsClicked,
          onLogsClicked = onLogsClicked,
          onBackupsClicked = onBackupsClicked,
          onMetadataUtilitiesClicked = onMetadataUtilitiesClicked,
        )
      } else {
        val library = uiState.librariesUiState[page]
        LibraryContent(
          modifier = Modifier.weight(1f),
          prefs = uiState.prefs,
          books = library.books,
          podcasts = library.podcasts,
          onEvent = onEvent,
          id = uiState.librariesUiState[page].id,
          name = uiState.librariesUiState[page].name,
          isBookLibrary = uiState.librariesUiState[page].isBookLibrary,
          onFilterChange = {
            onEvent(HomeEvent.HomeDisplayPrefsEvent(DisplayPrefsEvent.Filter(it)))
          },
          onBookSortChange = {
            onEvent(HomeEvent.HomeDisplayPrefsEvent(DisplayPrefsEvent.BookSort(it)))
          },
          onPodcastSortChange = {
            onEvent(HomeEvent.HomeDisplayPrefsEvent(DisplayPrefsEvent.PodcastSort(it)))
          },
          onSortOrderChange = {
            onEvent(HomeEvent.HomeDisplayPrefsEvent(DisplayPrefsEvent.SortOrder(it)))
          },
          onPodcastSortOrderChange = {
            onEvent(HomeEvent.HomeDisplayPrefsEvent(DisplayPrefsEvent.PodcastSortOrder(it)))
          },
          onRefresh = { onEvent(HomeEvent.RefreshLibrary(page)) },
          onSearchClicked = onSearchClicked,
          onBookClicked = onBookClicked,
          onPodcastClicked = onPodcastClicked,
          onEditItemClicked = onEditItemClicked,
        )
      }
    }
  }
}

@Composable
fun LibraryHeader(
  id: String,
  name: String,
  isBookLibrary: Boolean,
  prefs: Prefs = Prefs(),
  onFilterChange: (String) -> Unit,
  onBookSortChange: (String) -> Unit,
  onPodcastSortChange: (String) -> Unit,
  onSortOrderChange: (String) -> Unit,
  onPodcastSortOrderChange: (String) -> Unit,
  onRefresh: () -> Unit,
  onSearchClicked: (String) -> Unit,
  onDownloadedClick: () -> Unit,
) {
  val scope = rememberCoroutineScope()

  val displayPrefsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val showAddPodcast = isBookLibrary.not() && prefs.userPrefs.isAdmin
  DisplayPrefsSheet(
    displayPrefsSheetState,
    prefs.displayPrefs,
    isBookLibrary,
    onFilterChange,
    onBookSortChange,
    onPodcastSortChange,
    onSortOrderChange,
    onPodcastSortOrderChange,
  )

  val downloaded = prefs.displayPrefs.filter.isDownloaded()
  Column(Modifier.fillMaxWidth()) {
    FilterChip(
      modifier = Modifier.padding(horizontal = 16.dp),
      selected = downloaded,
      onClick = onDownloadedClick,
      label = { Text(stringResource(R.string.downloaded)) },
      leadingIcon =
        if (downloaded) {
          {
            Icon(
              painter = painterResource(R.drawable.check),
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          }
        } else {
          null
        },
    )
    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = name,
        Modifier.padding(horizontal = 8.dp).weight(1f),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Start,
      )
      if (showAddPodcast) {
        MyIconButton(
          painter = painterResource(R.drawable.add),
          contentDescription = stringResource(R.string.add_podcast),
          onClick = { onSearchClicked(id) },
          size = 48,
        )
      }
      MyIconButton(
        painter = painterResource(R.drawable.sort),
        contentDescription = stringResource(R.string.sort_and_filter),
        onClick = { scope.launch { displayPrefsSheetState.show() } },
        size = 48,
      )

      MyIconButton(
        painter = painterResource(R.drawable.refresh),
        contentDescription = stringResource(R.string.refresh),
        onClick = onRefresh,
        size = 48,
      )
    }
  }
}

@Composable
fun LibraryContent(
  modifier: Modifier = Modifier,
  prefs: Prefs,
  books: List<BookUiState>,
  podcasts: List<PodcastUiState>,
  onEvent: (HomeEvent) -> Unit,
  id: String,
  name: String,
  isBookLibrary: Boolean,
  onBookClicked: (String) -> Unit,
  onPodcastClicked: (String) -> Unit,
  onFilterChange: (String) -> Unit,
  onBookSortChange: (String) -> Unit,
  onPodcastSortChange: (String) -> Unit,
  onSortOrderChange: (String) -> Unit,
  onPodcastSortOrderChange: (String) -> Unit,
  onRefresh: () -> Unit,
  onSearchClicked: (String) -> Unit,
  onEditItemClicked: (String) -> Unit = {},
) {
  val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = 0)
  val savedFilter = prefs.displayPrefs.filter
  var quickFilter by rememberSaveable(id, savedFilter) { mutableStateOf<Filter?>(null) }
  val displayPrefs = prefs.displayPrefs.copy(filter = quickFilter ?: savedFilter)
  val unknownDuration = stringResource(R.string.unknown_duration)
  val listView = displayPrefs.listView
  val columnCount = remember(listView) { if (listView) 1 else 3 }
  val isDownloaded = displayPrefs.filter.isDownloaded()
  val processedBooks =
    remember(books, displayPrefs.filter, displayPrefs.bookSort, displayPrefs.sortOrder) {
      bookFilterAndSort(books, displayPrefs)
    }
  val processedPodcasts =
    remember(
      podcasts,
      displayPrefs.filter,
      displayPrefs.podcastSort,
      displayPrefs.podcastSortOrder,
    ) {
      podcastFilterAndSort(podcasts, displayPrefs)
    }
  val showDownloadedEmptyState =
    shouldShowDownloadedEmptyState(displayPrefs, processedBooks, processedPodcasts)

  val scope = rememberCoroutineScope()

  val sheetState = rememberModalBottomSheetState()
  var selectedBook by remember { mutableStateOf(BookUiState()) }
  var selectedPodcast by remember { mutableStateOf(PodcastUiState()) }
  var isBook by remember { mutableStateOf(false) }

  val canDelete = prefs.userPrefs.delete
  val canEdit = prefs.userPrefs.update

  fun onLongClick(book: BookUiState?, podcast: PodcastUiState?) {
    if (canDelete.not() && canEdit.not()) return
    if (book != null) {
      selectedBook = book
    } else if (podcast != null) {
      selectedPodcast = podcast
    }
    isBook = book != null
    scope.launch { sheetState.show() }
  }

  if (sheetState.isVisible) {
    HomeItemBottomSheet(
      sheetState = sheetState,
      isBook = isBook,
      selectedBook = selectedBook,
      selectedPodcast = selectedPodcast,
      initialHardDelete = prefs.crudPrefs.hardDelete,
      canEdit = canEdit,
      canDelete = canDelete,
      onDelete = {
        val itemId = if (isBook) selectedBook.id else selectedPodcast.id
        onEvent(HomeEvent.Delete(id, itemId, isBook, it))
      },
      onEdit = {
        val itemId = if (isBook) selectedBook.id else selectedPodcast.id
        onEditItemClicked(itemId)
      },
    )
  }

  LazyVerticalGrid(
    state = gridState,
    columns = GridCells.Fixed(columnCount),
    modifier = modifier.fillMaxSize().testTag("catalog-library"),
    reverseLayout = true,
    verticalArrangement = Arrangement.Bottom,
  ) {
    item(span = { GridItemSpan(maxLineSpan) }) {
      LibraryHeader(
        id = id,
        name = name,
        isBookLibrary = isBookLibrary,
        prefs = prefs.copy(displayPrefs = displayPrefs),
        onFilterChange = {
          quickFilter = null
          onFilterChange(it)
        },
        onBookSortChange = onBookSortChange,
        onPodcastSortChange = onPodcastSortChange,
        onSortOrderChange = onSortOrderChange,
        onPodcastSortOrderChange = onPodcastSortOrderChange,
        onRefresh = onRefresh,
        onSearchClicked = onSearchClicked,
        onDownloadedClick = { quickFilter = displayPrefs.filter.toggleDownloaded() },
      )
    }
    if (showDownloadedEmptyState) {
      item(key = "downloaded-empty", span = { GridItemSpan(maxLineSpan) }) {
        DownloadedEmptyState()
      }
    }
    items(items = processedBooks, key = { it.id }) { book ->
      HomeItem(
        listView = listView,
        id = book.id,
        title = book.title,
        secondaryText =
          when (displayPrefs.bookSort) {
            BookSort.AddedAt -> addedDateSecondaryText(book.addedAt)
            BookSort.Progress -> progressLastUpdatedSecondaryText(book.progressLastUpdate)
            else -> book.secondaryText(displayPrefs.bookSort, unknownDuration)
          },
        cover = book.cover,
        onClick = { onBookClicked(book.id) },
        onLongClick = { onLongClick(book, null) },
      )
      if (listView) {
        HorizontalDivider()
      }
    }
    items(items = processedPodcasts, key = { it.id }) { podcast ->
      val count = if (isDownloaded) podcast.unfinishedAndDownloadCount else podcast.unfinishedCount
      HomeItem(
        listView = listView,
        id = podcast.id,
        title = podcast.title,
        secondaryText =
          when (displayPrefs.podcastSort) {
            PodcastSort.AddedAt -> addedDateSecondaryText(podcast.addedAt)
            PodcastSort.Progress -> progressLastUpdatedSecondaryText(podcast.progressLastUpdate)
            else -> podcast.secondaryText(displayPrefs.podcastSort)
          },
        cover = podcast.cover,
        unfinishedEpisodeCount = count,
        onClick = { onPodcastClicked(podcast.id) },
        onLongClick = { onLongClick(null, podcast) },
      )
      if (listView) {
        HorizontalDivider()
      }
    }
  }
}

private const val ADDED_DATE_PATTERN = "d MMM yyyy"

internal fun formatAddedDate(
  addedAt: Long,
  locale: Locale = Locale.getDefault(),
  zoneId: ZoneId = ZoneId.systemDefault(),
): String? {
  if (addedAt <= 0L) return null

  return Instant.ofEpochMilli(addedAt)
    .atZone(zoneId)
    .format(DateTimeFormatter.ofPattern(ADDED_DATE_PATTERN, locale))
}

internal fun formatAddedDateSecondaryText(
  addedAt: Long,
  addedDateLabel: String,
  unknownAddedDate: String,
  locale: Locale = Locale.getDefault(),
  zoneId: ZoneId = ZoneId.systemDefault(),
): String {
  val formattedDate = formatAddedDate(addedAt, locale, zoneId)
  return formattedDate?.let { String.format(Locale.ROOT, addedDateLabel, it) } ?: unknownAddedDate
}

@Composable
private fun addedDateSecondaryText(addedAt: Long): String {
  val locale = LocalConfiguration.current.locales[0]
  return formatAddedDateSecondaryText(
    addedAt = addedAt,
    addedDateLabel = stringResource(R.string.added_date),
    unknownAddedDate = stringResource(R.string.unknown_added_date),
    locale = locale,
  )
}

private fun progressLastUpdatedFormatter(locale: Locale): DateTimeFormatter {
  return DateTimeFormatterBuilder()
    .appendLocalized(FormatStyle.MEDIUM, FormatStyle.SHORT)
    .toFormatter(locale)
}

internal fun formatProgressLastUpdated(
  lastUpdate: Long,
  locale: Locale = Locale.getDefault(),
  zoneId: ZoneId = ZoneId.systemDefault(),
): String? {
  if (lastUpdate <= 0L) return null

  return Instant.ofEpochMilli(lastUpdate)
    .atZone(zoneId)
    .format(progressLastUpdatedFormatter(locale))
}

internal fun formatProgressLastUpdatedSecondaryText(
  lastUpdate: Long,
  noProgressYet: String,
  locale: Locale = Locale.getDefault(),
  zoneId: ZoneId = ZoneId.systemDefault(),
): String {
  return formatProgressLastUpdated(lastUpdate, locale, zoneId) ?: noProgressYet
}

@Composable
private fun progressLastUpdatedSecondaryText(lastUpdate: Long): String {
  val locale = LocalConfiguration.current.locales[0]
  return formatProgressLastUpdatedSecondaryText(
    lastUpdate = lastUpdate,
    noProgressYet = stringResource(R.string.no_progress_yet),
    locale = locale,
  )
}

internal fun BookUiState.secondaryText(
  bookSort: BookSort,
  unknownDuration: String,
  addedDateText: String = "",
  progressLastUpdatedText: String = "",
): String =
  when (bookSort) {
    BookSort.AddedAt -> addedDateText
    BookSort.Duration -> if (duration > 0.0) duration.formatDurationShort() else unknownDuration
    BookSort.Progress -> progressLastUpdatedText
    else -> authorFor(bookSort)
  }

internal fun PodcastUiState.secondaryText(
  podcastSort: PodcastSort,
  addedDateText: String = "",
  progressLastUpdatedText: String = "",
): String =
  when (podcastSort) {
    PodcastSort.AddedAt -> addedDateText
    PodcastSort.Progress -> progressLastUpdatedText
    else -> author
  }

@Composable
private fun DownloadedEmptyState() {
  Column(
    modifier = Modifier.fillMaxWidth().padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.no_downloaded_items),
      style = MaterialTheme.typography.titleLarge,
      textAlign = TextAlign.Center,
    )
  }
}

internal fun shouldShowDownloadedEmptyState(
  displayPrefs: DisplayPrefs,
  processedBooks: List<BookUiState>,
  processedPodcasts: List<PodcastUiState>,
): Boolean {
  return displayPrefs.filter.isDownloaded() &&
    processedBooks.isEmpty() &&
    processedPodcasts.isEmpty()
}

internal fun bookFilterAndSort(
  books: List<BookUiState>,
  displayPrefs: DisplayPrefs,
): List<BookUiState> {
  val filtered = books.filter { !displayPrefs.filter.isDownloaded() || it.isDownloaded }

  if (displayPrefs.bookSort.isAuthorSort) {
    val orderMultiplier = if (displayPrefs.sortOrder == SortOrder.Desc) -1 else 1
    return filtered.sortedWith { left, right ->
      val leftAuthor = left.authorFor(displayPrefs.bookSort)
      val rightAuthor = right.authorFor(displayPrefs.bookSort)
      val leftMissing = leftAuthor.isBlank()
      val rightMissing = rightAuthor.isBlank()
      if (leftMissing != rightMissing) {
        if (leftMissing) 1 else -1
      } else {
        val authorComparison = leftAuthor.compareTo(rightAuthor, ignoreCase = true)
        if (authorComparison != 0) {
          authorComparison * orderMultiplier
        } else {
          left.title.compareTo(right.title, ignoreCase = true) * orderMultiplier
        }
      }
    }
  }

  val comparator =
    when (displayPrefs.bookSort) {
      BookSort.AddedAt -> compareBy<BookUiState> { it.addedAt }
      BookSort.Duration -> compareBy { it.duration }
      BookSort.Title -> compareBy { it.title }
      BookSort.Progress ->
        if (displayPrefs.sortOrder == SortOrder.Desc) {
          compareBy<BookUiState> { it.progressLastUpdate <= 0L }
            .thenByDescending { it.progressLastUpdate }
        } else {
          compareBy<BookUiState> { it.progressLastUpdate <= 0L }.thenBy { it.progressLastUpdate }
        }
      else -> error("Author sorting is handled above")
    }

  return if (
    displayPrefs.sortOrder == SortOrder.Desc && displayPrefs.bookSort != BookSort.Progress
  ) {
    filtered.sortedWith(comparator.reversed())
  } else {
    filtered.sortedWith(comparator)
  }
}

internal fun podcastFilterAndSort(
  podcasts: List<PodcastUiState>,
  displayPrefs: DisplayPrefs,
): List<PodcastUiState> {
  val filtered = podcasts.filter { !displayPrefs.filter.isDownloaded() || it.downloadedCount > 0 }

  if (displayPrefs.podcastSort == PodcastSort.Author) {
    val orderMultiplier = if (displayPrefs.podcastSortOrder == SortOrder.Desc) -1 else 1
    return filtered.sortedWith { left, right ->
      val leftMissing = left.author.isBlank()
      val rightMissing = right.author.isBlank()
      if (leftMissing != rightMissing) {
        if (leftMissing) 1 else -1
      } else if (leftMissing) {
        left.title.compareTo(right.title, ignoreCase = true) * orderMultiplier
      } else {
        val authorComparison = left.author.compareTo(right.author, ignoreCase = true)
        if (authorComparison != 0) {
          authorComparison * orderMultiplier
        } else {
          left.title.compareTo(right.title, ignoreCase = true) * orderMultiplier
        }
      }
    }
  }

  val comparator =
    when (displayPrefs.podcastSort) {
      PodcastSort.AddedAt ->
        if (displayPrefs.podcastSortOrder == SortOrder.Desc) {
          compareByDescending<PodcastUiState> { it.addedAt }.thenBy { it.title }
        } else {
          compareBy<PodcastUiState>({ it.addedAt }, { it.title })
        }
      PodcastSort.Title ->
        if (displayPrefs.podcastSortOrder == SortOrder.Desc) {
          compareByDescending<PodcastUiState> { it.title }
        } else {
          compareBy { it.title }
        }
      PodcastSort.Progress ->
        if (displayPrefs.podcastSortOrder == SortOrder.Desc) {
          compareBy<PodcastUiState> { it.progressLastUpdate <= 0L }
            .thenByDescending { it.progressLastUpdate }
            .thenBy { it.title }
        } else {
          compareBy<PodcastUiState> { it.progressLastUpdate <= 0L }
            .thenBy { it.progressLastUpdate }
            .thenBy { it.title }
        }
      PodcastSort.Author -> error("Author sorting is handled above")
    }

  return filtered.sortedWith(comparator)
}

@ShelfDroidPreview
@Composable
fun HomeScreenContentPreview() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    HomeScreenContent(
      pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 }),
      uiState = Defaults.HOME_UI_STATE,
    )
  }
}

@ShelfDroidPreview
@Composable
fun HomeScreenContentDynamicPreview() {
  AnimatedPreviewWrapper(dynamicColor = true) {
    HomeScreenContent(
      pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 }),
      uiState = Defaults.HOME_UI_STATE,
    )
  }
}

@ShelfDroidPreview
@Composable
fun HomeScreenContentListPreview() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    HomeScreenContent(
      pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 }),
      uiState = Defaults.HOME_UI_STATE_LIST,
    )
  }
}

@ShelfDroidPreview
@Composable
fun HomeScreenContentListDynamicPreview() {
  AnimatedPreviewWrapper(dynamicColor = true) {
    HomeScreenContent(
      pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 }),
      uiState = Defaults.HOME_UI_STATE_LIST,
    )
  }
}

@ShelfDroidPreview
@Composable
fun HomeScreenContentDownloadedEmptyPreview() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    HomeScreenContent(
      libraryCount = 2,
      pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 }),
      uiState =
        Defaults.HOME_UI_STATE.copy(
          prefs = Prefs(displayPrefs = DisplayPrefs(filter = Filter.Downloaded)),
          catalog = HomeCatalogState.Ready(listOf(Defaults.HOME_LIBRARY_STATE.first())),
        ),
    )
  }
}
