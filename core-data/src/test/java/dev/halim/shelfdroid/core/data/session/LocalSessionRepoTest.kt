package dev.halim.shelfdroid.core.data.session

import dev.halim.core.network.ApiService
import dev.halim.core.network.request.DeviceInfo
import dev.halim.core.network.request.SyncLocalAllSessionRequest
import dev.halim.core.network.request.SyncLocalSessionRequest
import dev.halim.shelfdroid.core.Device
import dev.halim.shelfdroid.core.PlayerInternalStateHolder
import dev.halim.shelfdroid.core.PlayerTrack
import dev.halim.shelfdroid.core.PlayerUiState
import dev.halim.shelfdroid.core.data.library.LibraryItemRepository
import dev.halim.shelfdroid.core.data.library.PodcastEpisodeRepository
import dev.halim.shelfdroid.core.data.prefs.PrefsRepository
import dev.halim.shelfdroid.core.data.screen.player.PlayerFinder
import dev.halim.shelfdroid.core.data.testing.bodyText
import dev.halim.shelfdroid.core.data.testing.jsonResponse
import dev.halim.shelfdroid.core.data.testing.withTestApi
import dev.halim.shelfdroid.core.data.testing.withTestDatabase
import dev.halim.shelfdroid.core.database.LocalSessionEntity
import dev.halim.shelfdroid.core.database.MyDatabase
import dev.halim.shelfdroid.core.database.ProgressEntity
import dev.halim.shelfdroid.core.datastore.DataStoreManager
import dev.halim.shelfdroid.helper.Helper
import java.util.concurrent.LinkedBlockingQueue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock

class LocalSessionRepoTest {
  @Test
  fun partialUpload_preservesActiveSessionAndRetriesOnlyRejectedSession() = runTest {
    val uploadedIds = LinkedBlockingQueue<Set<String>>()
    withTestApi({ chain ->
      val request = chain.request()
      when (request.url.encodedPath) {
        "/api/session/local-all" -> {
          val batch = Json.decodeFromString<SyncLocalAllSessionRequest>(request.bodyText())
          uploadedIds.add(batch.sessions.map { it.id }.toSet())
          request.jsonResponse(
            """{"results":[{"id":"active","success":true},{"id":"complete","success":true},{"id":"retry","success":false}]}"""
          )
        }
        "/api/session/local" -> {
          val session = Json.decodeFromString<SyncLocalSessionRequest>(request.bodyText())
          uploadedIds.add(setOf(session.id))
          request.jsonResponse("{}")
        }
        else -> error("Unexpected request: ${request.url}")
      }
    }) { api ->
      withTestDatabase { database ->
        val sessions = database.localSessionEntityQueries
        val active = session("active", "book")
        val retry = session("retry", "podcast", "episode")
        sessions.insert(active)
        sessions.insert(session("complete", "other-book"))
        sessions.insert(retry)
        val playerState =
          PlayerInternalStateHolder().apply {
            changeMedia(PlayerUiState(id = "book"), "active")
          }
        val repository = repository(database, playerState, api)

        repository.syncToServer()

        assertEquals(setOf("active", "complete", "retry"), uploadedIds.remove())
        assertEquals(listOf(retry), sessions.allNotSync().executeAsList())
        assertEquals(
          mapOf("active" to active.copy(synced = 1), "retry" to retry),
          sessions.all().executeAsList().associateBy { it.id },
        )

        repository.syncToServer()

        assertEquals(setOf("retry"), uploadedIds.remove())
        assertTrue(uploadedIds.isEmpty())
        assertEquals(listOf(active.copy(synced = 1)), sessions.all().executeAsList())
      }
    }
  }

  @Test
  fun syncLocal_updatesBookAndEpisodeProgressIndependently() {
    withTestDatabase { database ->
      val progress = database.progressEntityQueries
      val sessions = database.localSessionEntityQueries
      val book = progress("book")
      val episode = progress("podcast", "episode")
      val sibling = progress("podcast", "other-episode")
      listOf(book, episode, sibling).forEach { progress.insert(it) }
      sessions.insert(session("book-session", "book"))
      sessions.insert(session("episode-session", "podcast", "episode"))
      val playerState = PlayerInternalStateHolder()
      val repository = repository(database, playerState, mock(ApiService::class.java))
      val bookState =
        PlayerUiState(
          id = "book",
          currentChapter = null,
          currentTrack = PlayerTrack(startOffset = 40.0),
        )
      playerState.changeMedia(bookState, "book-session")

      repository.syncLocal(bookState, rawPositionMs = 10_000, duration = 5.seconds)

      assertEquals(50.0, progress.bookById("book").executeAsOne().currentTime, 0.0)
      assertEquals(0.5, progress.bookById("book").executeAsOne().progress, 0.0)
      assertEquals(episode, progress.episodeById("episode").executeAsOne())

      val episodeState = PlayerUiState(id = "podcast", episodeId = "episode")
      playerState.changeMedia(episodeState, "episode-session")
      repository.syncLocal(episodeState, rawPositionMs = 25_000, duration = 7.seconds)

      assertEquals(50.0, progress.bookById("book").executeAsOne().currentTime, 0.0)
      assertEquals(25.0, progress.episodeById("episode").executeAsOne().currentTime, 0.0)
      assertEquals(0.25, progress.episodeById("episode").executeAsOne().progress, 0.0)
      assertEquals(sibling, progress.episodeById("other-episode").executeAsOne())
      val updatedSessions = sessions.all().executeAsList().associateBy { it.id }
      assertEquals(5L, updatedSessions.getValue("book-session").timeListening)
      assertEquals(7L, updatedSessions.getValue("episode-session").timeListening)
    }
  }

  private fun repository(db: MyDatabase, state: PlayerInternalStateHolder, api: ApiService) =
    LocalSessionRepo(
      dataStoreManager = mock(DataStoreManager::class.java),
      prefsRepository = mock(PrefsRepository::class.java),
      libraryItemRepo = mock(LibraryItemRepository::class.java),
      finder = PlayerFinder(),
      helper = mock(Helper::class.java),
      device = Device("Manufacturer", "Model", "OS", 37, "ShelfDroid", "test", "Player"),
      api = api,
      json = Json,
      state = state,
      podcastEpisodeRepo = PodcastEpisodeRepository(db, Json),
      db = db,
    )

  private fun progress(itemId: String, episodeId: String? = null) =
    ProgressEntity(
      id = episodeId ?: itemId,
      libraryItemId = itemId,
      episodeId = episodeId,
      mediaItemType = if (episodeId == null) "book" else "podcastEpisode",
      progress = 0.0,
      duration = 100.0,
      currentTime = 0.0,
      isFinished = 0,
      lastUpdate = 0,
    )

  private fun session(id: String, itemId: String, episodeId: String? = null) =
    LocalSessionEntity(
      id = id,
      userId = "listener",
      libraryId = "library",
      libraryItemId = itemId,
      episodeId = episodeId,
      mediaType = if (episodeId == null) "book" else "podcast",
      mediaMetadata = "{}",
      chapters = null,
      displayTitle = "Title",
      displayAuthor = "Author",
      coverPath = "",
      duration = 100.0,
      playMethod = 3,
      mediaPlayer = "Test player",
      deviceInfo = Json.encodeToString(DeviceInfo("test", "", "", "", 37, "ShelfDroid", "")),
      serverVersion = "",
      date = "2026-12-28",
      dayOfWeek = "MONDAY",
      timeListening = 0,
      startTime = 0.0,
      currentTime = 0.0,
      startedAt = 0,
      updatedAt = 0,
      synced = 0,
    )
}
