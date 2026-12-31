package dev.halim.shelfdroid.core.ui

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.OverlayClip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import javax.inject.Inject

class Animations @Inject constructor() {
  companion object {
    // between home and book/podcast
    fun containerKey(id: String) = "container_$id"

    fun titleKey(id: String, title: String) = "${id}_title_$title"

    fun authorKey(id: String, author: String) = "${id}_author_$author"

    fun coverKey(id: String) = "cover_$id"

    // between podcast and episode
    object Episode {
      fun titleKey(id: String) = "${id}_episode"

      fun containerKey(id: String) = "container_$id"

      fun publishedAtKey(id: String) = "episode_published_at_$id"
    }

    object NotificationRule {
      fun eventNameKey(id: String) = "notification_rule_event_name_$id"

      fun destinationKey(id: String) = "notification_rule_destination_$id"
    }

    object Player {
      fun containerKey(id: String) = "player_container_$id"

      fun titleKey(title: String) = "player_title_$title"

      fun coverKey(id: String) = "player_cover_$id"

      fun progressKey(id: String) = "player_progress_$id"

      fun authorKey(author: String) = "player_author_$author"

      fun playKey(id: String) = "player_play_$id"

      fun seekBackKey(id: String) = "player_seek_back_$id"

      fun seekForwardKey(id: String) = "player_seek_forward_$id"
    }
  }
}

val LocalSharedTransitionScope =
  staticCompositionLocalOf<SharedTransitionScope> { error("SharedTransitionScope not provided") }

val LocalAnimatedContentScope =
  staticCompositionLocalOf<AnimatedContentScope> { error("AnimatedContentScope not provided") }

@Composable
fun Modifier.mySharedBound(id: String, enabled: Boolean = true): Modifier {
  if (!enabled) return this
  val sharedTransitionScope = LocalSharedTransitionScope.current
  val animatedContentScope = LocalAnimatedContentScope.current
  return with(sharedTransitionScope) {
    this@mySharedBound.sharedBounds(
      rememberSharedContentState(key = id),
      animatedVisibilityScope = animatedContentScope,
    )
  }
}

@Composable
fun Modifier.mySharedElement(id: String, overlayClip: OverlayClip): Modifier {
  val sharedTransitionScope = LocalSharedTransitionScope.current
  val animatedContentScope = LocalAnimatedContentScope.current
  return with(sharedTransitionScope) {
    this@mySharedElement.sharedElement(
      rememberSharedContentState(key = id),
      animatedVisibilityScope = animatedContentScope,
      clipInOverlayDuringTransition = overlayClip,
    )
  }
}

@Composable
fun Modifier.mySharedElement(id: String): Modifier {
  val sharedTransitionScope = LocalSharedTransitionScope.current
  val animatedContentScope = LocalAnimatedContentScope.current
  return with(sharedTransitionScope) {
    this@mySharedElement.sharedElement(
      rememberSharedContentState(key = id),
      animatedVisibilityScope = animatedContentScope,
    )
  }
}
