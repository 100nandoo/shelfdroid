package dev.halim.shelfdroid.download.storage

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import dev.halim.shelfdroid.download.storage.book.BookDurableDownloadCatalog
import dev.halim.shelfdroid.download.storage.podcast.PodcastDurableDownloadCatalog
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 30)
class DownloadFolderCleanupTest {
  private val context = ApplicationProvider.getApplicationContext<Context>()
  private val storagePolicy = ReadableStoragePolicy()
  private val sharedDownloadStorage = SharedDownloadStorage(context)

  @Test
  fun deleteBook_removesEmptyFolder() = runBlocking {
    withDownloadedBook { folder, deleteBook ->
      assertTrue(folder.isDirectory)
      assertTrue(isIndexed(folder))
      assertTrue(deleteBook())
      assertFalse(folder.exists())
      awaitIndexRemoval(folder)
    }
  }

  @Test
  fun deleteBook_keepsFolderWithSubdirectory() = runBlocking {
    withDownloadedBook { folder, deleteBook ->
      val subdirectory = File(folder, "extras")
      try {
        assertTrue(subdirectory.mkdir())
        assertTrue(deleteBook())
        assertTrue(subdirectory.isDirectory)
      } finally {
        subdirectory.delete()
      }
    }
  }

  @Test
  fun deleteEpisode_forReplacementKeepsEmptyFolder() = runBlocking {
    val catalog =
      PodcastDurableDownloadCatalog(context, storagePolicy, sharedDownloadStorage, Dispatchers.IO)
    val title = "Podcast ${UUID.randomUUID()}"
    val folder = downloadFolder(storagePolicy.podcastRelativePath(title))
    val filename = "episode.mp3"
    val uri = catalog.writeEpisode(title, filename) { it.write(0) }

    try {
      assertTrue(catalog.deleteEpisode(title, filename, removeEmptyFolder = false))
      assertTrue(folder.isDirectory)
    } finally {
      context.contentResolver.delete(uri, null, null)
      folder.delete()
    }
  }

  private suspend fun withDownloadedBook(test: suspend (File, suspend () -> Boolean) -> Unit) {
    val catalog =
      BookDurableDownloadCatalog(context, storagePolicy, sharedDownloadStorage, Dispatchers.IO)
    val title = "Book ${UUID.randomUUID()}"
    val author = "ShelfDroid"
    val relativePath = storagePolicy.bookRelativePath(title, author)
    val folder = downloadFolder(relativePath)
    val filename = "track.mp3"

    try {
      val uri = catalog.writeTrack(relativePath, filename) { it.write(0) }
      try {
        test(folder) { catalog.deleteBook(title, author, listOf(filename)) }
      } finally {
        context.contentResolver.delete(uri, null, null)
      }
    } finally {
      folder.delete()
    }
  }

  @Test
  fun deleteEpisode_removesFolderAfterLastEpisode() = runBlocking {
    val catalog =
      PodcastDurableDownloadCatalog(context, storagePolicy, sharedDownloadStorage, Dispatchers.IO)
    val title = "Podcast ${UUID.randomUUID()}"
    val folder = downloadFolder(storagePolicy.podcastRelativePath(title))
    val first = catalog.writeEpisode(title, "first.mp3") { it.write(0) }
    val last = catalog.writeEpisode(title, "last.mp3") { it.write(0) }

    try {
      assertTrue(folder.isDirectory)
      assertTrue(isIndexed(folder))
      assertTrue(catalog.deleteEpisode(title, "first.mp3"))
      assertTrue(folder.isDirectory)
      assertTrue(isIndexed(folder))
      assertTrue(catalog.deleteEpisode("Renamed $title", "last.mp3"))
      assertFalse(folder.exists())
      awaitIndexRemoval(folder)
    } finally {
      context.contentResolver.delete(first, null, null)
      context.contentResolver.delete(last, null, null)
      folder.delete()
    }
  }

  @Test
  fun writeEpisode_failedReplacementCanBeRetriedWithoutOrphanEntry() = runBlocking {
    val catalog =
      PodcastDurableDownloadCatalog(context, storagePolicy, sharedDownloadStorage, Dispatchers.IO)
    val title = "Podcast ${UUID.randomUUID()}"
    val filename = "episode.mp3"
    val relativePath = storagePolicy.podcastRelativePath(title)
    val folder = downloadFolder(relativePath)
    val originalUri = catalog.writeEpisode(title, filename) { it.write(byteArrayOf(9)) }
    var retryUri: Uri? = null

    try {
      var copyFailed = false
      try {
        catalog.writeEpisode(title, filename) { output ->
          output.write(byteArrayOf(1, 2, 3))
          throw IOException("Simulated copy failure")
        }
      } catch (_: IOException) {
        copyFailed = true
      }

      assertTrue(copyFailed)
      assertFalse(hasMediaStoreEntry(relativePath, filename))

      retryUri = catalog.writeEpisode(title, filename) { it.write(byteArrayOf(4, 5, 6)) }
      assertTrue(hasMediaStoreEntry(relativePath, filename))
    } finally {
      context.contentResolver.delete(originalUri, null, null)
      retryUri?.let { context.contentResolver.delete(it, null, null) }
      folder.delete()
    }
  }

  private suspend fun awaitIndexRemoval(folder: File) {
    withTimeout(3_000) {
      while (isIndexed(folder)) delay(50)
    }
  }

  private fun isIndexed(folder: File): Boolean {
    // MediaStore directory rows have no owner and are filtered out of app queries.
    val command =
      "content query --uri content://media/external/file --projection _data --where format=12289"
    val result =
      InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
    return ParcelFileDescriptor.AutoCloseInputStream(result).bufferedReader().use {
      it.lineSequence().any { line -> line.substringAfter(" _data=") == folder.absolutePath }
    }
  }

  private fun hasMediaStoreEntry(relativePath: String, filename: String): Boolean {
    val selection =
      "${MediaStore.MediaColumns.RELATIVE_PATH}=? AND " +
        "${MediaStore.MediaColumns.DISPLAY_NAME}=?"
    return context.contentResolver
      .query(
        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
        arrayOf(MediaStore.MediaColumns._ID),
        selection,
        arrayOf(relativePath, filename),
        null,
      )
      ?.use { it.moveToFirst() } == true
  }

  @Suppress("DEPRECATION")
  private fun downloadFolder(relativePath: String): File =
    File(Environment.getExternalStorageDirectory(), relativePath)
}
