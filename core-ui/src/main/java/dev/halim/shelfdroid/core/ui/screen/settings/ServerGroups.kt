package dev.halim.shelfdroid.core.ui.screen.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.halim.shelfdroid.core.ui.R

@Composable
fun ServerGroups(
  onListeningSessionClicked: () -> Unit = {},
  onOpenSessionClicked: () -> Unit = {},
  onUsersClicked: () -> Unit = {},
  onLibrariesClicked: () -> Unit = {},
  onApiKeysClicked: () -> Unit = {},
  onServerSettingsClicked: () -> Unit = {},
  onEmailManagementClicked: () -> Unit = {},
  onAppriseNotificationSettingsClicked: () -> Unit = {},
  onRssFeedsClicked: () -> Unit = {},
  onLogsClicked: () -> Unit = {},
  onBackupsClicked: () -> Unit = {},
  onMetadataUtilitiesClicked: () -> Unit = {},
  onAuthenticationSettingsClicked: () -> Unit = {},
) {
  SettingsGroup(R.string.settings_services) {
    SettingsNavigationRow(R.string.rss_feeds, onRssFeedsClicked)
    SettingsNavigationRow(R.string.email_management, onEmailManagementClicked)
    SettingsNavigationRow(R.string.settings_apprise, onAppriseNotificationSettingsClicked)
  }
  SettingsGroup(R.string.settings_maintenance) {
    SettingsNavigationRow(R.string.backups, onBackupsClicked)
    SettingsNavigationRow(R.string.logs, onLogsClicked)
    SettingsNavigationRow(
      R.string.settings_metadata,
      onMetadataUtilitiesClicked,
      stringResource(R.string.settings_metadata_hint),
    )
  }
  SettingsGroup(R.string.settings_activity) {
    SettingsNavigationRow(R.string.open_sessions, onOpenSessionClicked)
    SettingsNavigationRow(R.string.listening_sessions, onListeningSessionClicked)
  }
  SettingsGroup(R.string.settings_management) {
    SettingsNavigationRow(R.string.api_keys, onApiKeysClicked)
    SettingsNavigationRow(R.string.authentication_settings, onAuthenticationSettingsClicked)
    SettingsNavigationRow(R.string.users, onUsersClicked)
    SettingsNavigationRow(R.string.libraries, onLibrariesClicked)
    SettingsNavigationRow(R.string.server_settings, onServerSettingsClicked)
  }
}
