package dev.halim.shelfdroid.core.data.library

import android.content.Context
import dev.halim.core.network.request.BatchLibraryItemsRequest
import dev.halim.core.network.response.LibraryItem
import dev.halim.core.network.response.libraryitem.Book
import dev.halim.core.network.response.libraryitem.BookMetadata
import dev.halim.core.network.response.libraryitem.MEDIA_TYPE_BOOK
import dev.halim.shelfdroid.core.data.listening.ProgressRepository
import dev.halim.shelfdroid.core.data.testing.bodyText
import dev.halim.shelfdroid.core.data.testing.jsonResponse
import dev.halim.shelfdroid.core.data.testing.withTestApi
import dev.halim.shelfdroid.core.data.testing.withTestDatabase
import dev.halim.shelfdroid.core.database.LibraryEntity
import dev.halim.shelfdroid.core.database.ProgressEntity
import dev.halim.shelfdroid.core.datastore.DataStoreManager
import dev.halim.shelfdroid.download.DownloadRepo
import dev.halim.shelfdroid.helper.Helper
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock

class LibraryItemCatalogPersistenceTest {
  @Test
  fun failedChunk_preservesPersistedCatalogAndSuccessfulRetryAppliesAllItems() = runTest {
    val remote = (1..51).map { book("book-$it", "Updated title $it") }
    val byId = remote.associate { it.id to it.asServerJson() }
    val requests = ConcurrentLinkedQueue<List<String>>()
    val failLastChunk = AtomicBoolean(true)

    withTestApi({ chain ->
      val request = chain.request()
      when (request.url.encodedPath) {
        "/api/libraries/books/items" ->
          request.jsonResponse(
            buildJsonObject { put("results", JsonArray(byId.values.toList())) }.toString()
          )
        "/api/items/batch/get" -> {
          val ids =
            Json.decodeFromString<BatchLibraryItemsRequest>(request.bodyText()).libraryItemIds
          requests.add(ids)
          if (failLastChunk.get() && remote.last().id in ids) {
            request.jsonResponse("{}", code = 503)
          } else {
            request.jsonResponse(
              buildJsonObject { put("libraryItems", JsonArray(ids.map(byId::getValue))) }.toString()
            )
          }
        }
        else -> error("Unexpected request: ${request.url}")
      }
    }) { api ->
      withTestDatabase { database ->
        val helper = Helper(mock(DataStoreManager::class.java), mock(Context::class.java))
        val repository =
          LibraryItemRepository(
            api,
            database,
            helper,
            Json,
            mock(DownloadRepo::class.java),
            ProgressRepository(database, helper),
            BookLocalDataSource(database, Json),
            PodcastLocalDataSource(database, Json),
            PodcastEpisodeRepository(database, Json),
          )
        database.libraryEntityQueries.insert(LibraryEntity("books", "Books", "[]", 1, 0, "books-2"))
        repository.updateItem(book("book-1", "Cached title"))
        repository.updateItem(book("removed-book", "Book awaiting removal"))
        val progress = ProgressEntity("progress", "book-1", null, "book", 0.2, 100.0, 20.0, 0, 1)
        database.progressEntityQueries.insert(progress)
        val catalog = database.libraryItemEntityQueries
        val cachedRows = catalog.all().executeAsList().associateBy { it.id }

        val failure = repository.refreshLibraryItems()

        assertFalse(failure.isSuccess)
        assertEquals("books", failure.failures.single().libraryId)
        assertEquals(listOf(1, 50), requests.map { it.size }.sorted())
        assertEquals(byId.keys, requests.flatten().toSet())
        assertEquals(cachedRows, catalog.all().executeAsList().associateBy { it.id })
        assertEquals("Cached title", repository.bookById("book-1")?.metadata?.title)
        assertEquals(progress, database.progressEntityQueries.bookById("book-1").executeAsOne())

        failLastChunk.set(false)
        val retried = repository.refreshLibraryItems()

        assertTrue(retried.isSuccess)
        assertEquals(setOf("books"), retried.refreshedLibraryIds)
        assertEquals(byId.keys, catalog.all().executeAsList().map { it.id }.toSet())
        assertEquals("Updated title 1", repository.bookById("book-1")?.metadata?.title)
        assertNull(repository.bookById("removed-book"))
        assertEquals(progress, database.progressEntityQueries.bookById("book-1").executeAsOne())
      }
    }
  }

  private fun book(id: String, title: String) =
    LibraryItem(
      id = id,
      libraryId = "books",
      mediaType = MEDIA_TYPE_BOOK,
      media = Book(metadata = BookMetadata(title = title)),
    )

  private fun LibraryItem.asServerJson() = buildJsonObject {
    put("id", id)
    put("mediaType", mediaType)
    put("media", Json.encodeToJsonElement(media as Book))
  }
}
