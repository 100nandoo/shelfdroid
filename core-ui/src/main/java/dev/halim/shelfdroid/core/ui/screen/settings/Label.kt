package dev.halim.shelfdroid.core.ui.screen.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.components.MySwitch
import dev.halim.shelfdroid.core.ui.components.TextTitleMedium
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview

@Composable
fun SettingsSublabel(
  modifier: Modifier = Modifier,
  text: String,
  style: TextStyle = MaterialTheme.typography.bodyMedium,
) {
  Text(
    text = text,
    style = style,
    modifier = modifier,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

@Composable
fun SettingsBody(
  modifier: Modifier = Modifier,
  text: String,
  style: TextStyle = MaterialTheme.typography.bodySmall,
) {
  Text(text = text, style = style, modifier = modifier)
}

@ShelfDroidPreview
@Composable
fun LabelPreview() {
  PreviewWrapper {
    Column(Modifier.padding(16.dp)) {
      SettingsNavigationRow(R.string.playback, {})
      TextTitleMedium(text = stringResource(R.string.display))
      MySwitch(
        Modifier,
        stringResource(R.string.dark_mode),
        true,
        stringResource(R.string.dark_mode),
        true,
        {},
      )
      SettingsSublabel(text = stringResource(R.string.home_screen))
      MySwitch(
        Modifier,
        stringResource(R.string.list_view),
        true,
        stringResource(R.string.list_view),
        true,
        {},
      )
    }
  }
}
