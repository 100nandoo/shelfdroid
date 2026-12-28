package dev.halim.shelfdroid.core.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryItemCatalogMigrationTest {

  private val context = ApplicationProvider.getApplicationContext<Context>()
  private val databaseName = "library-item-catalog-migration-test.db"

  @After
  fun deleteDatabase() {
    context.deleteDatabase(databaseName)
  }

  @Test
  fun catalog_readsCurrentLibraryItemFields() {
    AndroidSqliteDriver(MyDatabase.Schema, context).use { driver ->
      val queries = LibraryItemEntityQueries(driver)
      queries.insert(
        LibraryItemEntity(
          id = "podcast-1",
          libraryId = "library-1",
          author = "Author",
          authorFirstLast = "Author",
          authorLastFirst = "Author",
          title = "Podcast",
          description = "",
          cover = "cover",
          updatedAt = 0,
          rssFeed = null,
          isBook = 0,
          inoId = "",
          duration = 1234.5,
          addedAt = 1,
        )
      )

      assertEquals(
        LibraryItemCatalog(
          id = "podcast-1",
          libraryId = "library-1",
          author = "Author",
          authorFirstLast = "Author",
          authorLastFirst = "Author",
          title = "Podcast",
          cover = "cover",
          duration = 1234.5,
          isBook = 0,
          addedAt = 1,
          episodeCount = 0,
        ),
        queries.libraryItemCatalog().executeAsOne(),
      )
    }
  }

  @Test
  fun openingLegacyDatabaseRebuildsCatalogAndPreservesListeningProgress() {
    val bookProgress =
      ProgressEntity("book-progress", "book-1", null, "book", 0.25, 100.0, 25.0, 0, 10)
    val episodeProgress =
      ProgressEntity(
        "episode-progress",
        "podcast-1",
        "episode-1",
        "podcastEpisode",
        1.0,
        90.0,
        90.0,
        1,
        20,
      )

    context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { database ->
      database.execSQL(
        """
        CREATE TABLE LibraryItemEntity (
          id TEXT PRIMARY KEY NOT NULL,
          libraryId TEXT NOT NULL,
          author TEXT NOT NULL DEFAULT '',
          title TEXT NOT NULL DEFAULT '',
          description TEXT NOT NULL DEFAULT '',
          cover TEXT NOT NULL DEFAULT '',
          updatedAt INTEGER NOT NULL DEFAULT 0,
          media TEXT NOT NULL DEFAULT '',
          rssFeed TEXT,
          isBook INTEGER NOT NULL DEFAULT 1,
          inoId TEXT NOT NULL DEFAULT '',
          duration TEXT NOT NULL DEFAULT '',
          addedAt INTEGER NOT NULL
        )
        """
          .trimIndent()
      )
      database.execSQL(
        """
        INSERT INTO LibraryItemEntity(
          id, libraryId, author, title, description, cover, updatedAt, media, rssFeed,
          isBook, inoId, duration, addedAt
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """
          .trimIndent(),
        arrayOf<Any?>(
          "podcast-1",
          "library-1",
          "Author",
          "Podcast",
          "",
          "cover",
          0,
          "x".repeat(3_000_000),
          null,
          0,
          "",
          "",
          1,
        ),
      )
      database.execSQL(
        """
        INSERT INTO LibraryItemEntity(
          id, libraryId, author, title, description, cover, updatedAt, media, rssFeed,
          isBook, inoId, duration, addedAt
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """
          .trimIndent(),
        arrayOf<Any?>(
          "book-1",
          "library-1",
          "Author",
          "Book",
          "",
          "cover",
          0,
          "book-media",
          null,
          1,
          "",
          "",
          1,
        ),
      )
      createLegacyLibraryEntity(database)
      database.execSQL(
        "INSERT INTO LibraryEntity(id, name, folders, isBookLibrary) VALUES ('library-1', 'Books', '[]', 1)"
      )
      createLegacyProgress(database, listOf(bookProgress, episodeProgress))
      database.version = 2
    }

    AndroidSqliteDriver(MyDatabase.Schema, context, databaseName).use { driver ->
      assertEquals(
        emptyList<LibraryItemCatalog>(),
        LibraryItemEntityQueries(driver).libraryItemCatalog().executeAsList(),
      )
      val progress = ProgressEntityQueries(driver)
      assertEquals(bookProgress, progress.bookById("book-1").executeAsOne())
      assertEquals(episodeProgress, progress.episodeById("episode-1").executeAsOne())
    }
  }

  @Test
  fun openingLegacyDatabaseDiscardsLegacyBookMediaCache() {
    context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { database ->
      database.execSQL(
        """
        CREATE TABLE LibraryItemEntity (
          id TEXT PRIMARY KEY NOT NULL,
          libraryId TEXT NOT NULL,
          author TEXT NOT NULL DEFAULT '',
          title TEXT NOT NULL DEFAULT '',
          description TEXT NOT NULL DEFAULT '',
          cover TEXT NOT NULL DEFAULT '',
          updatedAt INTEGER NOT NULL DEFAULT 0,
          media TEXT NOT NULL DEFAULT '',
          rssFeed TEXT,
          isBook INTEGER NOT NULL DEFAULT 1,
          inoId TEXT NOT NULL DEFAULT '',
          duration TEXT NOT NULL DEFAULT '',
          addedAt INTEGER NOT NULL
        )
        """
          .trimIndent()
      )
      database.execSQL(
        """
        INSERT INTO LibraryItemEntity(
          id, libraryId, author, title, description, cover, updatedAt, media, rssFeed,
          isBook, inoId, duration, addedAt
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """
          .trimIndent(),
        arrayOf<Any?>(
          "book-1",
          "library-1",
          "Author",
          "Book",
          "",
          "cover",
          0,
          "book-media",
          null,
          1,
          "",
          "",
          1,
        ),
      )
      createLegacyLibraryEntity(database)
      database.execSQL(
        "INSERT INTO LibraryEntity(id, name, folders, isBookLibrary) VALUES ('library-1', 'Books', '[]', 1)"
      )
      database.version = 2
    }

    AndroidSqliteDriver(MyDatabase.Schema, context, databaseName).use { driver ->
      assertEquals(
        emptyList<ByteArray>(),
        BookEntityQueries(driver).mediaChunksByLibraryItemId("book-1").executeAsList(),
      )
    }

    context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { database ->
      assertEquals(
        null,
        database
          .rawQuery("SELECT media FROM BookEntity WHERE libraryItemId = 'book-1'", null)
          .use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
          },
      )
      assertEquals(
        listOf("library-1"),
        database.rawQuery("SELECT id FROM LibraryEntity", null).use { cursor ->
          buildList {
            while (cursor.moveToNext()) add(cursor.getString(0))
          }
        },
      )
      assertEquals(
        listOf(
          "id",
          "libraryId",
          "author",
          "authorFirstLast",
          "authorLastFirst",
          "title",
          "description",
          "cover",
          "updatedAt",
          "rssFeed",
          "isBook",
          "inoId",
          "duration",
          "addedAt",
        ),
        database.rawQuery("PRAGMA table_info(LibraryItemEntity)", null).use { cursor ->
          buildList {
            while (cursor.moveToNext()) {
              add(cursor.getString(1))
            }
          }
        },
      )
    }
  }

  @Test
  fun openingLegacyDatabaseCreatesFinalPodcastTables() {
    context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { database ->
      database.execSQL(
        """
        CREATE TABLE LibraryItemEntity (
          id TEXT PRIMARY KEY NOT NULL,
          libraryId TEXT NOT NULL,
          author TEXT NOT NULL DEFAULT '',
          title TEXT NOT NULL DEFAULT '',
          description TEXT NOT NULL DEFAULT '',
          cover TEXT NOT NULL DEFAULT '',
          updatedAt INTEGER NOT NULL DEFAULT 0,
          media TEXT NOT NULL DEFAULT '',
          rssFeed TEXT,
          isBook INTEGER NOT NULL DEFAULT 1,
          inoId TEXT NOT NULL DEFAULT '',
          duration TEXT NOT NULL DEFAULT '',
          addedAt INTEGER NOT NULL
        )
        """
          .trimIndent()
      )
      database.execSQL(
        """
        INSERT INTO LibraryItemEntity(
          id, libraryId, author, title, description, cover, updatedAt, media, rssFeed,
          isBook, inoId, duration, addedAt
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """
          .trimIndent(),
        arrayOf<Any?>(
          "podcast-1",
          "library-1",
          "Author",
          "Podcast",
          "Description",
          "cover",
          0,
          "x".repeat(3_000_000),
          null,
          0,
          "",
          "",
          1,
        ),
      )
      createLegacyLibraryEntity(database)
      database.version = 2
    }

    AndroidSqliteDriver(MyDatabase.Schema, context, databaseName).use { driver ->
      assertEquals(
        emptyList<LibraryItemCatalog>(),
        LibraryItemEntityQueries(driver).libraryItemCatalog().executeAsList(),
      )
      assertEquals(
        emptyList<ByteArray>(),
        PodcastEntityQueries(driver).mediaChunksByLibraryItemId("podcast-1").executeAsList(),
      )
      assertEquals(
        emptyList<PodcastEpisodeEntity>(),
        PodcastEpisodeEntityQueries(driver).byLibraryItemId("podcast-1").executeAsList(),
      )
    }
  }

  private fun createLegacyProgress(database: SQLiteDatabase, progress: List<ProgressEntity>) {
    database.execSQL(
      """
      CREATE TABLE ProgressEntity (
        id TEXT NOT NULL,
        libraryItemId TEXT NOT NULL DEFAULT '',
        episodeId TEXT,
        mediaItemType TEXT NOT NULL DEFAULT '',
        progress REAL NOT NULL,
        duration REAL NOT NULL,
        currentTime REAL NOT NULL,
        isFinished INTEGER NOT NULL DEFAULT 0,
        lastUpdate INTEGER NOT NULL,
        PRIMARY KEY (libraryItemId, episodeId)
      )
      """
        .trimIndent()
    )
    progress.forEach { row ->
      database.execSQL(
        """
        INSERT INTO ProgressEntity
          (id, libraryItemId, episodeId, mediaItemType, progress, duration, currentTime, isFinished, lastUpdate)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """
          .trimIndent(),
        arrayOf<Any?>(
          row.id,
          row.libraryItemId,
          row.episodeId,
          row.mediaItemType,
          row.progress,
          row.duration,
          row.currentTime,
          row.isFinished,
          row.lastUpdate,
        ),
      )
    }
  }

  private fun createLegacyLibraryEntity(database: SQLiteDatabase) {
    database.execSQL(
      """
      CREATE TABLE LibraryEntity (
        id TEXT PRIMARY KEY NOT NULL,
        name TEXT NOT NULL DEFAULT '',
        folders TEXT NOT NULL,
        isBookLibrary INTEGER NOT NULL DEFAULT 1
      )
      """
        .trimIndent()
    )
  }
}
