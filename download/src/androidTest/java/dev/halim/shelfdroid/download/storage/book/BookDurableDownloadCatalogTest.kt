package dev.halim.shelfdroid.download.storage.book

import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.halim.shelfdroid.download.storage.ReadableStoragePolicy
import dev.halim.shelfdroid.download.storage.SharedDownloadStorage
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookDurableDownloadCatalogTest {
  @Test
  fun newCatalog_rediscoversAllAvailableTracksFromOriginalBookFolder() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val policy = ReadableStoragePolicy()
    val storage = SharedDownloadStorage(context)
    val suffix = UUID.randomUUID().toString()
    val originalTitle = "Original title $suffix"
    val renamedTitle = "Renamed book $suffix"
    val author = "ShelfDroid"
    val firstTrack = "$suffix-1.mp3"
    val secondTrack = "$suffix-2.mp3"
    val filenames = listOf(firstTrack, secondTrack)
    val folder = policy.bookRelativePath(originalTitle, author)
    val writer = BookDurableDownloadCatalog(context, policy, storage, Dispatchers.IO)
    val writtenUris = mutableListOf<Uri>()

    try {
      val firstUri = writer.writeTrack(folder, firstTrack) { it.write(1) }
      writtenUris += firstUri
      val reader = BookDurableDownloadCatalog(context, policy, storage, Dispatchers.IO)
      assertEquals(setOf(firstTrack), reader.trackUris(originalTitle, author, filenames).keys)
      assertTrue(reader.trackUris(renamedTitle, author, filenames).isEmpty())

      val secondUri = writer.writeTrack(folder, secondTrack) { it.write(2) }
      writtenUris += secondUri
      reader.refresh()

      val recovered = reader.trackUris(renamedTitle, author, filenames)
      assertEquals(filenames.toSet(), recovered.keys)
      filenames.forEachIndexed { index, filename ->
        val uri = recovered.getValue(filename)
        assertEquals(index + 1, context.contentResolver.openInputStream(uri)?.use { it.read() })
      }
    } finally {
      writtenUris.forEach { context.contentResolver.delete(it, null, null) }
    }
  }

  @Test
  fun refresh_whenBookFileAppearsOutsideCatalog_rediscoversTrack() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val storagePolicy = ReadableStoragePolicy()
    val catalog =
      BookDurableDownloadCatalog(
        context,
        storagePolicy,
        SharedDownloadStorage(context),
        Dispatchers.IO,
      )
    val suffix = UUID.randomUUID().toString()
    val title = "Rediscovery $suffix"
    val author = "ShelfDroid"
    val filename = "$suffix.mp3"
    val relativePath = storagePolicy.bookRelativePath(title, author)

    assertTrue(catalog.trackUris(title, author, listOf(filename)).isEmpty())

    val uri =
      checkNotNull(
        context.contentResolver.insert(
          MediaStore.Downloads.EXTERNAL_CONTENT_URI,
          ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
            put(MediaStore.MediaColumns.IS_PENDING, 0)
          },
        )
      )

    try {
      assertTrue(catalog.trackUris(title, author, listOf(filename)).isEmpty())

      catalog.refresh()

      assertTrue(catalog.trackUris(title, author, listOf(filename))[filename] != null)
    } finally {
      context.contentResolver.delete(uri, null, null)
    }
  }
}
