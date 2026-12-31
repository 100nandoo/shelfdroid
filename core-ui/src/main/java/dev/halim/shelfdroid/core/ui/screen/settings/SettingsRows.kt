package dev.halim.shelfdroid.core.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.halim.shelfdroid.core.ui.R

@Composable
internal fun SettingsGroup(title: Int? = null, content: @Composable ColumnScope.() -> Unit) {
  Column {
    if (title != null)
      Text(
        stringResource(title),
        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() },
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )
    Column(
      Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)),
      verticalArrangement = Arrangement.spacedBy(2.dp),
      content = content,
    )
  }
}

@Composable
internal fun SettingsRow(
  title: String,
  modifier: Modifier = Modifier,
  supporting: String? = null,
  destructive: Boolean = false,
  enabled: Boolean = true,
  trailing: @Composable () -> Unit = {},
) {
  val colors = MaterialTheme.colorScheme
  Row(
    Modifier.fillMaxWidth()
      .clip(RoundedCornerShape(4.dp))
      .background(colors.surfaceContainer)
      .then(modifier)
      .heightIn(min = if (supporting == null) 56.dp else 72.dp)
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(Modifier.weight(1f)) {
      Text(
        title,
        style = MaterialTheme.typography.bodyLarge,
        color =
          when {
            destructive -> colors.error
            !enabled -> colors.onSurface.copy(alpha = 0.38f)
            else -> colors.onSurface
          },
      )
      if (supporting != null)
        Text(
          supporting,
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
        )
    }
    trailing()
  }
}

@Composable
internal fun SettingsNavigationRow(title: Int, onClick: () -> Unit, supporting: String? = null) {
  SettingsRow(stringResource(title), Modifier.clickable(onClick = onClick), supporting) {
    Icon(
      painterResource(R.drawable.chevron_right),
      null,
      Modifier.size(20.dp),
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
internal fun SettingsSwitchRow(
  title: String,
  checked: Boolean,
  supporting: String? = null,
  enabled: Boolean = true,
  onChange: (Boolean) -> Unit,
) {
  SettingsRow(
    title,
    Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
    supporting,
    enabled = enabled,
  ) {
    Switch(checked, onCheckedChange = null, enabled = enabled)
  }
}

@Composable
internal fun SettingsActionRow(title: Int, destructive: Boolean = false, onClick: () -> Unit) {
  SettingsRow(
    stringResource(title),
    Modifier.clickable(role = Role.Button, onClick = onClick),
    destructive = destructive,
  )
}
