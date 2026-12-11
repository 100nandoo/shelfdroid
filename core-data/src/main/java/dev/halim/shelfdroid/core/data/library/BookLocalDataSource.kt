package dev.halim.shelfdroid.core.data.library

import app.cash.sqldelight.coroutines.asFlow
import dev.halim.core.network.response.libraryitem.Book
import dev.halim.shelfdroid.core.database.BookEntity
import dev.halim.shelfdroid.core.database.MyDatabase
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class BookLocalDataSource @Inject constructor(db: MyDatabase, private val json: Json) {

  private val queries = db.bookEntityQueries

  fun byId(libraryItemId: String): Book? {
    return queries.readChunkedMedia(queries.mediaChunksByLibraryItemId(libraryItemId), json)
  }

  fun flowById(libraryItemId: String): Flow<Book?> {
    return queries.mediaChunksByLibraryItemId(libraryItemId).asFlow().map { query ->
      withContext(Dispatchers.IO) { queries.readChunkedMedia(query, json) }
    }
  }

  fun insert(libraryItemId: String, book: Book) {
    queries.insert(BookEntity(libraryItemId = libraryItemId, media = json.encodeToString(book)))
  }

  fun deleteById(libraryItemId: String) {
    queries.deleteByLibraryItemId(libraryItemId)
  }
}
