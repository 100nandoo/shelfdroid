package dev.halim.shelfdroid.core

import dev.halim.shelfdroid.core.prefs.ChapterTimeDisplay
import kotlin.time.Duration

sealed interface PlayerState {
  class Hidden(val error: Throwable? = null) : PlayerState

  data object TempHidden : PlayerState

  data object Big : PlayerState

  data object Small : PlayerState

  data object Collapsed : PlayerState
}

sealed interface MediaStructure {
  data object SingleTrackWithChapters : MediaStructure

  data object MultiTrackWithChapters : MediaStructure

  data object SingleTrack : MediaStructure

  data object MultiTrack : MediaStructure

  companion object {
    fun from(hasChapter: Boolean, multipleTrack: Boolean): MediaStructure {
      return when {
        hasChapter && multipleTrack -> MultiTrackWithChapters
        hasChapter && !multipleTrack -> SingleTrackWithChapters
        !hasChapter && multipleTrack -> MultiTrack
        else -> SingleTrack
      }
    }
  }
}

data class PlayerUiState(
  val state: PlayerState = PlayerState.Hidden(),
  val playPause: PlayPauseControlState = PlayPauseControlState(),
  val seekControls: SeekControlsState = SeekControlsState(),
  val id: String = "",
  val episodeId: String = "",
  val author: String = "",
  val title: String = "",
  val libraryItemTitle: String = "",
  val cover: String = "",
  val currentTime: Double = 0.0,
  val playerTracks: List<PlayerTrack> = emptyList(),
  val currentTrack: PlayerTrack = PlayerTrack(),
  val playerChapters: List<PlayerChapter> = emptyList(),
  val currentChapter: PlayerChapter? = PlayerChapter(),
  val episodeChapters: List<PlayerChapter> = emptyList(),
  val currentEpisodeChapter: PlayerChapter? = null,
  val playbackProgress: PlaybackProgress = PlaybackProgress(),
  val advancedControl: AdvancedControl = AdvancedControl(),
  val playerBookmarks: List<PlayerBookmark> = emptyList(),
  val newBookmarkTime: PlayerBookmark = PlayerBookmark(),
  val downloadState: DownloadState = DownloadState.Unknown,
  val chapterTitleLine: Int = 2,
  val chapterTimeDisplay: ChapterTimeDisplay = ChapterTimeDisplay.TimeRange,
  val usePointTwoSpeedSteps: Boolean = false,
)

data class PlayerTrack(
  val index: Int = 0,
  val url: String = "",
  val duration: Double = 0.0,
  val startOffset: Double = 0.0,
)

data class PlayerChapter(
  val id: Int = 0,
  val startTimeSeconds: Double = 0.0,
  val endTimeSeconds: Double = 0.0,
  val startFormattedTime: String = "",
  val endFormattedTime: String = "",
  val title: String = "",
  val chapterPosition: ChapterPosition = ChapterPosition.First,
) {
  fun isFirst() = chapterPosition == ChapterPosition.First

  fun isLast() = chapterPosition == ChapterPosition.Last
}

enum class ChapterPosition {
  First,
  Last,
  Middle,
}

data class RawPlaybackProgress(val positionMs: Long = 0, val bufferedPosition: Long = 0)

data class PlaybackProgress(
  val position: Long = 0,
  val duration: Long = 0,
  val bufferedPosition: Float = 0f,
  val progress: Float = 0f,
)

data class AdvancedControl(
  val speed: Float = 1f,
  val sleepTimerLeft: Duration = Duration.Companion.ZERO,
  val sleepTimerDuration: Duration = Duration.ZERO,
)

data class PlayerBookmark(val title: String = "", val readableTime: String = "", val time: Long = 0)

data class PlayPauseControlState(
  val isPlaying: Boolean = false,
  val enabled: Boolean = false,
  val showPlayIcon: Boolean = true,
  val showLoadingIndicator: Boolean = false,
)

data class SeekControlsState(
  val seekBackEnabled: Boolean = false,
  val seekForwardEnabled: Boolean = false,
  val seekSliderEnabled: Boolean = false,
)

enum class ChangeBehaviour {
  Episode,
  Type,
  Book,
}
