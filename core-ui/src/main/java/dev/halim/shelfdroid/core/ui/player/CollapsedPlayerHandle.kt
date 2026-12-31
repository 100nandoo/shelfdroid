package dev.halim.shelfdroid.core.ui.player

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.halim.shelfdroid.core.ui.Animations
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.mySharedBound

@Composable
internal fun CollapsedPlayerHandle(id: String, isPlaying: Boolean, onRestore: () -> Unit) {
  Box(Modifier.fillMaxWidth().navigationBarsPadding(), contentAlignment = Alignment.Center) {
    Box(
      Modifier.size(72.dp, 48.dp)
        .clip(CircleShape)
        .pointerInput(Unit) {
          var drag = 0f
          detectVerticalDragGestures(
            onDragStart = { drag = 0f },
            onDragEnd = { if (drag < 0f) onRestore() },
          ) { _, delta ->
            drag += delta
          }
        }
        .clickable(role = Role.Button, onClick = onRestore),
      contentAlignment = Alignment.Center,
    ) {
      val colors = MaterialTheme.colorScheme
      Row(
        Modifier.mySharedBound(Animations.Companion.Player.containerKey(id))
          .size(72.dp, 28.dp)
          .background(colors.secondaryContainer, CircleShape),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          painterResource(R.drawable.equalizer),
          null,
          Modifier.size(20.dp).equalizerMotion(isPlaying),
          tint = colors.onSecondaryContainer,
        )
        Icon(
          painterResource(R.drawable.keyboard_arrow_up),
          stringResource(R.string.show_mini_player),
          tint = colors.onSecondaryContainer,
        )
      }
    }
  }
}

@Composable
private fun Modifier.equalizerMotion(isPlaying: Boolean): Modifier {
  if (!isPlaying) return this
  val transition = rememberInfiniteTransition(label = "Equalizer")
  val height by
    transition.animateFloat(
      initialValue = 1f,
      targetValue = 0.6f,
      animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
      label = "Bar height",
    )
  return graphicsLayer {
    transformOrigin = TransformOrigin(0.5f, 0.83f)
    scaleY = height
  }
}
