package dev.halim.shelfdroid.core

import dev.halim.shelfdroid.core.prefs.BookSort
import dev.halim.shelfdroid.core.prefs.ChapterTimeDisplay
import dev.halim.shelfdroid.core.prefs.DisplayPrefs
import dev.halim.shelfdroid.core.prefs.LABEL_PROGRESS
import dev.halim.shelfdroid.core.prefs.ListeningSessionPrefs
import dev.halim.shelfdroid.core.prefs.PlayerPrefs
import dev.halim.shelfdroid.core.prefs.PodcastSort
import dev.halim.shelfdroid.core.prefs.SortOrder
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class PrefsDefaultsTest {

  @Test
  fun listeningSessionPrefs_keepsPageSizeAndDropsLegacyUser() {
    val json = """{"itemsPerPage":50,"defaultUserId":"old-user"}"""
    val prefs = Json.decodeFromString<ListeningSessionPrefs>(json)

    assertEquals(50, prefs.itemsPerPage)
    assertEquals("""{"itemsPerPage":50}""", Json.encodeToString(prefs))
  }

  @Test
  fun displayPrefs_defaultsPodcastLibraryToProgressDescending() {
    val prefs = DisplayPrefs()

    assertEquals(PodcastSort.Progress, prefs.podcastSort)
    assertEquals(SortOrder.Desc, prefs.podcastSortOrder)
  }

  @Test
  fun podcastSort_exposesAuthorCriterionInHomeOrder() {
    assertEquals(
      listOf(PodcastSort.AddedAt, PodcastSort.Author, PodcastSort.Title, PodcastSort.Progress),
      PodcastSort.entries,
    )
  }

  @Test
  fun podcastSort_fromLabel_readsAuthorCriterion() {
    assertEquals(PodcastSort.Author, PodcastSort.fromLabel("Author"))
  }

  @Test
  fun progressSort_usesLastUpdatedLabelForBothLibraries() {
    assertEquals("Progress: Last Updated", LABEL_PROGRESS)
    assertEquals(BookSort.Progress, BookSort.fromLabel("Progress: Last Updated"))
    assertEquals(PodcastSort.Progress, PodcastSort.fromLabel("Progress: Last Updated"))
  }

  @Test
  fun displayPrefs_selectPodcastSort_resetsOnlyWhenSwitchingToAuthor() {
    val descending =
      DisplayPrefs(podcastSort = PodcastSort.Title, podcastSortOrder = SortOrder.Desc)

    assertEquals(
      DisplayPrefs(podcastSort = PodcastSort.Author, podcastSortOrder = SortOrder.Asc),
      descending.selectPodcastSort(PodcastSort.Author),
    )
    assertEquals(
      DisplayPrefs(podcastSort = PodcastSort.Author, podcastSortOrder = SortOrder.Desc),
      DisplayPrefs(podcastSort = PodcastSort.Author, podcastSortOrder = SortOrder.Desc)
        .selectPodcastSort(PodcastSort.Author),
    )
  }

  @Test
  fun bookSort_exposesAuthorCriteriaInHomeOrder() {
    assertEquals(
      listOf(
        BookSort.AddedAt,
        BookSort.AuthorFirstLast,
        BookSort.AuthorLastFirst,
        BookSort.Duration,
        BookSort.Title,
        BookSort.Progress,
      ),
      BookSort.entries,
    )
  }

  @Test
  fun bookSort_fromLabel_readsBothAuthorCriteria() {
    assertEquals(BookSort.AuthorFirstLast, BookSort.fromLabel("Author (First Last)"))
    assertEquals(BookSort.AuthorLastFirst, BookSort.fromLabel("Author (Last, First)"))
  }

  @Test
  fun displayPrefs_selectBookSort_resetsOnlyWhenSwitchingToAnAuthorCriterion() {
    val descending = DisplayPrefs(bookSort = BookSort.Title, sortOrder = SortOrder.Desc)

    assertEquals(
      DisplayPrefs(bookSort = BookSort.AuthorFirstLast, sortOrder = SortOrder.Asc),
      descending.selectBookSort(BookSort.AuthorFirstLast),
    )
    assertEquals(
      DisplayPrefs(bookSort = BookSort.AuthorFirstLast, sortOrder = SortOrder.Desc),
      DisplayPrefs(bookSort = BookSort.AuthorFirstLast, sortOrder = SortOrder.Desc)
        .selectBookSort(BookSort.AuthorFirstLast),
    )
  }

  @Test
  fun playerPrefs_defaultsChapterTimeDisplayToShortDuration() {
    val prefs = PlayerPrefs()

    assertEquals(ChapterTimeDisplay.DurationShort, prefs.chapterTimeDisplay)
  }

  @Test
  fun playerPrefs_defaultsSeekIntervalsToTenSeconds() {
    val prefs = PlayerPrefs()

    assertEquals(10, prefs.seekBackSeconds)
    assertEquals(10, prefs.seekForwardSeconds)
  }
}
