package dev.halim.shelfdroid.download.storage

import android.content.Context
import android.os.Environment
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import dev.halim.shelfdroid.download.storage.book.BookDurableDownloadCatalog
import dev.halim.shelfdroid.download.storage.podcast.PodcastDurableDownloadCatalog
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 30)
class DownloadFolderCleanupTest {
  private val context = ApplicationProvider.getApplicationContext<Context>()
  private val storagePolicy = ReadableStoragePolicy()

  @Test
  fun deleteBook_removesEmptyFolder() = runBlocking {
    val catalog = BookDurableDownloadCatalog(context, storagePolicy, Dispatchers.IO)
    val title = "Book ${UUID.randomUUID()}"
    val author = "ShelfDroid"
    val relativePath = storagePolicy.bookRelativePath(title, author)
    val folder = downloadFolder(relativePath)
    val filename = "track.mp3"
    val uri = catalog.writeTrack(relativePath, filename) { it.write(0) }

    try {
      assertTrue(folder.isDirectory)
      assertTrue(catalog.deleteBook(title, author, listOf(filename)))
      assertFalse(folder.exists())
    } finally {
      context.contentResolver.delete(uri, null, null)
      folder.delete()
    }
  }

  @Test
  fun deleteBook_keepsFolderWithSubdirectory() = runBlocking {
    val catalog = BookDurableDownloadCatalog(context, storagePolicy, Dispatchers.IO)
    val title = "Book ${UUID.randomUUID()}"
    val author = "ShelfDroid"
    val relativePath = storagePolicy.bookRelativePath(title, author)
    val folder = downloadFolder(relativePath)
    val subdirectory = File(folder, "extras")
    val filename = "track.mp3"
    val uri = catalog.writeTrack(relativePath, filename) { it.write(0) }

    try {
      assertTrue(subdirectory.mkdir())
      assertTrue(catalog.deleteBook(title, author, listOf(filename)))
      assertTrue(subdirectory.isDirectory)
    } finally {
      context.contentResolver.delete(uri, null, null)
      subdirectory.delete()
      folder.delete()
    }
  }

  @Test
  fun deleteEpisode_removesFolderAfterLastEpisode() = runBlocking {
    val catalog = PodcastDurableDownloadCatalog(context, storagePolicy, Dispatchers.IO)
    val title = "Podcast ${UUID.randomUUID()}"
    val folder = downloadFolder(storagePolicy.podcastRelativePath(title))
    val first = catalog.writeEpisode(title, "first.mp3") { it.write(0) }
    val last = catalog.writeEpisode(title, "last.mp3") { it.write(0) }

    try {
      assertTrue(folder.isDirectory)
      assertTrue(catalog.deleteEpisode(title, "first.mp3"))
      assertTrue(folder.isDirectory)
      assertTrue(catalog.deleteEpisode("Renamed $title", "last.mp3"))
      assertFalse(folder.exists())
    } finally {
      context.contentResolver.delete(first, null, null)
      context.contentResolver.delete(last, null, null)
      folder.delete()
    }
  }

  @Suppress("DEPRECATION")
  private fun downloadFolder(relativePath: String): File =
    File(Environment.getExternalStorageDirectory(), relativePath)
}
