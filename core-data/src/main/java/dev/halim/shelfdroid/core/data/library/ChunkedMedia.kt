package dev.halim.shelfdroid.core.data.library

import app.cash.sqldelight.Query
import app.cash.sqldelight.Transacter
import kotlinx.serialization.json.Json

internal inline fun <reified T : Any> Transacter.readChunkedMedia(
  query: Query<ByteArray>,
  json: Json,
): T? {
  // Cursor refills must read the same row version if the media is updated concurrently.
  val chunks = transactionWithResult { query.executeAsList() }
  if (chunks.isEmpty()) return null
  if (chunks.size == 1) return json.decodeFromString(chunks.single().decodeToString())

  val media = ByteArray(chunks.sumOf { it.size })
  var offset = 0
  for (chunk in chunks) {
    chunk.copyInto(media, destinationOffset = offset)
    offset += chunk.size
  }
  return json.decodeFromString(media.decodeToString())
}
