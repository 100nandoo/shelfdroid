package dev.halim.shelfdroid.core.ui.screen.settings.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import dev.halim.shelfdroid.core.ui.navigation.SettingsSearchDestination

data class SettingsSearchEntry(
  val id: String,
  val destination: SettingsSearchDestination,
  val title: String,
  val path: List<String>,
  val keywords: String = "",
  val aliases: List<String> = emptyList(),
)

data class SettingsSearchDefinition(
  val id: String,
  val destination: SettingsSearchDestination,
  val titleResourceId: Int,
  val pathResourceIds: List<Int>,
  val keywords: String = "",
  val aliases: List<String> = emptyList(),
)

/** Offline search over setting labels and curated metadata. Preference values are never indexed. */
class SettingsSearchIndex(entries: List<SettingsSearchEntry>) {
  private data class IndexedEntry(
    val entry: SettingsSearchEntry,
    val title: String,
    val titleWords: List<String>,
    val keywordWords: List<String>,
    val pathWords: List<String>,
    val aliases: List<String>,
  )

  private val indexed = entries.map { entry ->
    val title = normalize(entry.title)
    IndexedEntry(
      entry = entry,
      title = title,
      titleWords = words(title),
      keywordWords = words(normalize(entry.keywords + " " + entry.aliases.joinToString(" "))),
      pathWords = words(normalize(entry.path.joinToString(" "))),
      aliases = entry.aliases.map(::normalize),
    )
  }

  fun search(query: String): List<SettingsSearchEntry> {
    val normalized = normalize(query)
    val terms = words(normalized).distinct()
    if (terms.isEmpty()) return emptyList()

    return indexed
      .mapNotNull { indexedEntry ->
        var score = 0
        for (term in terms) {
          score +=
            when {
              term in indexedEntry.titleWords -> 100
              indexedEntry.titleWords.any { it.startsWith(term) } -> 80
              term in indexedEntry.keywordWords -> 60
              indexedEntry.keywordWords.any { it.startsWith(term) } -> 50
              indexedEntry.pathWords.any { it.startsWith(term) } -> 20
              else -> return@mapNotNull null
            }
        }
        score +=
          when {
            indexedEntry.title == normalized || normalized in indexedEntry.aliases -> 1000
            indexedEntry.title.startsWith(normalized) -> 500
            indexedEntry.title.contains(normalized) -> 200
            else -> 0
          }
        indexedEntry.entry to score
      }
      .sortedByDescending { it.second }
      .map { it.first }
  }

  fun contains(id: String): Boolean = indexed.any { it.entry.id == id }

  private fun normalize(value: String): String =
    buildString(value.length) {
      var pendingSpace = false
      for (character in value.lowercase()) {
        if (character.isLetterOrDigit()) {
          if (pendingSpace) append(' ')
          append(character)
          pendingSpace = false
        } else {
          pendingSpace = isNotEmpty()
        }
      }
    }

  private fun words(value: String): List<String> = value.split(' ').filter(String::isNotEmpty)
}

object SettingsSearchSettingId {
  const val OPEN_SERVER = "personalization.open_server"
  const val DARK_MODE = "display.dark_mode"
  const val DYNAMIC_THEME = "display.dynamic_theme"
  const val LIST_VIEW = "home.list_view"
  const val SHOW_ONLY_DOWNLOADED = "home.show_only_downloaded"
  const val PERMANENT_DELETE = "home.permanent_delete"
  const val BOOK_SORT = "home.book_sort"
  const val BOOK_ORDER = "home.book_order"
  const val PODCAST_SORT = "home.podcast_sort"
  const val PODCAST_ORDER = "home.podcast_order"
  const val SEEK_BACK_INTERVAL = "player.seek_back_interval"
  const val SEEK_FORWARD_INTERVAL = "player.seek_forward_interval"
  const val CHAPTER_TIME_DISPLAY = "player.chapter_time_display"
  const val CHAPTER_TITLE_MAX_LINES = "player.chapter_title_max_lines"
  const val PLAYBACK_SPEED_STEP = "player.playback_speed_step"
  const val KEEP_SPEED_BETWEEN_TYPES = "playback.keep_speed_between_types"
  const val KEEP_TIMER_BETWEEN_TYPES = "playback.keep_timer_between_types"
  const val KEEP_SPEED_BETWEEN_EPISODES = "playback.keep_speed_between_episodes"
  const val KEEP_TIMER_BETWEEN_EPISODES = "playback.keep_timer_between_episodes"
  const val KEEP_SPEED_BETWEEN_BOOKS = "playback.keep_speed_between_books"
  const val KEEP_TIMER_BETWEEN_BOOKS = "playback.keep_timer_between_books"
  const val NOTIFICATION_OPENING_SCREEN = "notification.opening_screen"
  const val NOTIFICATION_PLAYER_PRESENTATION = "notification.player_presentation"
  const val SLEEP_TIMER_MODE = "notification.sleep_timer_mode"
  const val DEFAULT_SLEEP_TIMER = "notification.default_sleep_timer"
  const val SLEEP_TIMER_CYCLE = "notification.sleep_timer_cycle"
  const val PLAYBACK_SPEED_MODE = "notification.playback_speed_mode"
  const val PLAYBACK_SPEED_TARGET = "notification.playback_speed_target"
  const val PLAYBACK_SPEED_CYCLE = "notification.playback_speed_cycle"
  const val NOTIFICATION_ACTION_ONE = "notification.action_one"
  const val NOTIFICATION_ACTION_TWO = "notification.action_two"
  const val PODCAST_PERMANENT_DELETE = "podcast.permanent_delete"
  const val AUTO_SELECT_FINISHED_EPISODES = "podcast.auto_select_finished_episodes"
  const val HIDE_DOWNLOADED_EPISODES = "podcast.hide_downloaded_episodes"
}

@Composable
fun rememberSettingsSearchIndex(definitions: List<SettingsSearchDefinition>): SettingsSearchIndex {
  val entries = definitions.map { definition ->
    SettingsSearchEntry(
      id = definition.id,
      destination = definition.destination,
      title = stringResource(definition.titleResourceId),
      path = definition.pathResourceIds.map { stringResource(it) },
      keywords = definition.keywords,
      aliases = definition.aliases,
    )
  }
  return remember(entries) { SettingsSearchIndex(entries) }
}
