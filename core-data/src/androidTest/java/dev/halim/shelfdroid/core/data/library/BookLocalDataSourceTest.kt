package dev.halim.shelfdroid.core.data.library

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.halim.core.network.response.libraryitem.AudioFile
import dev.halim.core.network.response.libraryitem.Book
import dev.halim.core.network.response.libraryitem.BookMetadata
import dev.halim.shelfdroid.core.data.di.DatabaseModule
import dev.halim.shelfdroid.core.database.MyDatabase
import java.util.UUID
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookLocalDataSourceTest {

  private val context = ApplicationProvider.getApplicationContext<Context>()

  @Test
  fun readsBookMediaLargerThanAnAndroidCursorWindow() {
    withDataSource { dataSource ->
      val description = "Chapter 🎧\n".repeat(256 * 1024)
      val book = Book(metadata = BookMetadata(description = description))

      runBlocking {
        withTimeout(5_000) {
          val observedBooks = dataSource.flowById("large-book").produceIn(this)
          assertNull(observedBooks.receive())

          dataSource.insert("large-book", book)

          assertTrue(
            "Direct read changed the book",
            book.metadata == dataSource.byId("large-book")?.metadata,
          )
          assertTrue(
            "Observed read changed the book",
            book.metadata == observedBooks.receive()?.metadata,
          )

          dataSource.deleteById("large-book")
          assertNull(observedBooks.receive())
          observedBooks.cancel()
        }
      }
    }
  }

  @Test
  fun readsOversizedBookMediaAfterReopeningDatabase() {
    val databaseName = "book-media-${UUID.randomUUID()}.db"
    val windowSizeBytes = 16L * 1024 * 1024
    val description = "a".repeat(17 * 1024 * 1024)
    val book = Book(metadata = BookMetadata(description = description))

    try {
      withDataSource(databaseName, windowSizeBytes) { dataSource ->
        dataSource.insert("large-book", book)
      }

      withDataSource(databaseName, windowSizeBytes) { dataSource ->
        assertTrue(
          "Reopening the database changed the book",
          book.metadata == dataSource.byId("large-book")?.metadata,
        )
      }
    } finally {
      context.deleteDatabase(databaseName)
    }
  }

  @Test
  fun storesRetrievesAndDeletesBookMediaByLibraryItemId() {
    withDataSource { dataSource ->
      val book = Book(audioFiles = listOf(AudioFile(ino = "ino-1")))

      dataSource.insert("book-1", book)

      val stored = dataSource.byId("book-1")
      assertEquals("ino-1", stored?.audioFiles?.single()?.ino)

      dataSource.deleteById("book-1")

      assertNull(dataSource.byId("book-1"))
    }
  }

  private fun withDataSource(
    databaseName: String? = null,
    windowSizeBytes: Long? = null,
    block: (BookLocalDataSource) -> Unit,
  ) {
    AndroidSqliteDriver(MyDatabase.Schema, context, databaseName, windowSizeBytes = windowSizeBytes)
      .use { driver ->
        val database =
          DatabaseModule.provideSqlDelightAppDatabase(driver, DatabaseModule.provideMapAdapter())
        block(BookLocalDataSource(database, Json))
      }
  }
}
