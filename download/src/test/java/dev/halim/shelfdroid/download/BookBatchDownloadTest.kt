package dev.halim.shelfdroid.download

import android.app.Application
import android.content.ComponentName
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadCursor
import androidx.media3.exoplayer.offline.DownloadIndex
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import dev.halim.core.network.response.libraryitem.FileMetadata
import dev.halim.core.network.response.play.AudioTrack
import dev.halim.shelfdroid.core.DownloadState
import dev.halim.shelfdroid.core.PlayPauseControlStateHolder
import dev.halim.shelfdroid.core.PlayerInternalStateHolder
import dev.halim.shelfdroid.download.notification.DownloadNotificationPayload
import dev.halim.shelfdroid.download.storage.book.BookDurableDownloadCatalog
import dev.halim.shelfdroid.download.storage.podcast.PodcastDurableDownloadCatalog
import dev.halim.shelfdroid.helper.Helper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], manifest = Config.NONE)
class BookBatchDownloadTest {
  @Test
  fun partialFailure_canRetryAndRequiresEveryDurableTrackForOfflinePlayback() = runBlocking {
    val tracks = listOf(track(1), track(2))
    val filenames = tracks.map { it.metadata.filename }
    val catalog = mock(BookDurableDownloadCatalog::class.java)
    val podcastCatalog = mock(PodcastDurableDownloadCatalog::class.java)
    val manager = mock(DownloadManager::class.java)
    val index = mock(DownloadIndex::class.java)
    val helper = mock(Helper::class.java)
    val context = DownloadCommandContext(RuntimeEnvironment.getApplication())
    val relativePath = "Download/ShelfDroid/books/Book_Author/"
    val durableUris = mutableMapOf<String, Uri>()
    `when`(catalog.changes).thenReturn(MutableStateFlow(0))
    `when`(podcastCatalog.changes).thenReturn(MutableStateFlow(0))
    `when`(catalog.resolveRelativePath(title, author, filenames)).thenReturn(relativePath)
    `when`(catalog.trackUris(title, author, filenames)).thenAnswer { durableUris.toMap() }
    `when`(catalog.deleteBookFolderContents(relativePath)).thenAnswer {
      val count = durableUris.size
      durableUris.clear()
      count
    }
    `when`(manager.downloadIndex).thenReturn(index)
    `when`(index.getDownloads()).thenReturn(mock(DownloadCursor::class.java))
    tracks.forEach { track ->
      `when`(helper.generateDownloadId(bookId, track.index.toString()))
        .thenReturn("$bookId|${track.index}")
      `when`(helper.generateContentUrl(track.contentUrl))
        .thenReturn("https://server.example${track.contentUrl}")
    }
    val repository =
      DownloadRepo(
        manager,
        helper,
        DownloadMapper(),
        catalog,
        podcastCatalog,
        PlayPauseControlStateHolder(),
        PlayerInternalStateHolder(),
        context,
      )
    val capturedListener = ArgumentCaptor.forClass(DownloadManager.Listener::class.java)
    verify(manager).addListener(capturedListener.capture())
    val listener = capturedListener.value

    val initial = repository.multipleTrackItem(bookId, title, author, tracks)
    repository.downloadBook(bookId, title, author, initial.items)
    val firstRequests = context.takeRequests()
    assertBatch(firstRequests, filenames, relativePath)

    val firstUri = Uri.parse("content://downloads/1")
    durableUris[filenames[0]] = firstUri
    listener.onDownloadChanged(manager, firstRequests[0].asDownload(Download.STATE_COMPLETED), null)
    listener.onDownloadChanged(manager, firstRequests[1].asDownload(Download.STATE_FAILED), null)

    val failed = repository.multipleTrackItem(bookId, title, author, tracks)
    assertEquals(DownloadState.Incomplete, failed.state)
    assertEquals(
      listOf(DownloadState.Completed, DownloadState.Failed),
      failed.items.map { it.state },
    )
    assertFalse(repository.isBookDownloaded(title, author, tracks))
    assertEquals(
      mapOf(1 to firstUri.toString()),
      repository.localBookTrackUris(title, author, tracks),
    )

    repository.downloadBook(bookId, title, author, failed.items)
    firstRequests.forEach { verify(manager).removeDownload(it.id) }
    val retryRequests = context.takeRequests()
    assertBatch(retryRequests, filenames, relativePath)
    assertTrue(repository.localBookTrackUris(title, author, tracks).isEmpty())

    retryRequests.forEach {
      listener.onDownloadChanged(manager, it.asDownload(Download.STATE_COMPLETED), null)
    }
    durableUris[filenames[0]] = firstUri
    assertFalse(repository.isBookDownloaded(title, author, tracks))

    val secondUri = Uri.parse("content://downloads/2")
    durableUris[filenames[1]] = secondUri
    assertTrue(repository.isBookDownloaded(title, author, tracks))
    assertEquals(
      DownloadState.Completed,
      repository.multipleTrackItem(bookId, title, author, tracks).state,
    )
    assertEquals(
      mapOf(1 to firstUri.toString(), 2 to secondUri.toString()),
      repository.localBookTrackUris(title, author, tracks),
    )
  }

  private fun assertBatch(
    requests: List<DownloadRequest>,
    filenames: List<String>,
    relativePath: String,
  ) {
    assertEquals(listOf("$bookId|1", "$bookId|2"), requests.map { it.id })
    val payloads = requests.map { DownloadNotificationPayload.fromBytes(it.data, it.id) }
    assertEquals(filenames, payloads.map { it.filename })
    payloads.forEach { payload ->
      assertTrue(payload.isBookBatch())
      assertEquals(bookId, payload.batchId)
      assertEquals(filenames.size, payload.trackCount)
      assertEquals(relativePath, payload.relativePath)
    }
  }

  private fun track(index: Int) =
    AudioTrack(
      index = index,
      metadata = FileMetadata(filename = "track-$index.mp3"),
      contentUrl = "/audio/$index",
    )

  private fun DownloadRequest.asDownload(state: Int) =
    Download(
      this,
      state,
      0L,
      0L,
      0L,
      Download.STOP_REASON_NONE,
      if (state == Download.STATE_FAILED) Download.FAILURE_REASON_UNKNOWN
      else Download.FAILURE_REASON_NONE,
    )

  private class DownloadCommandContext(application: Application) : ContextWrapper(application) {
    private val requests = mutableListOf<DownloadRequest>()

    override fun startService(service: Intent): ComponentName? {
      assertEquals(DownloadService.ACTION_ADD_DOWNLOAD, service.action)
      requests +=
        requireNotNull(
          service.getParcelableExtra(
            DownloadService.KEY_DOWNLOAD_REQUEST,
            DownloadRequest::class.java,
          )
        )
      return service.component
    }

    override fun startForegroundService(service: Intent): ComponentName? = startService(service)

    fun takeRequests(): List<DownloadRequest> = requests.toList().also { requests.clear() }
  }

  private val bookId = "book"
  private val title = "Book"
  private val author = "Author"
}
