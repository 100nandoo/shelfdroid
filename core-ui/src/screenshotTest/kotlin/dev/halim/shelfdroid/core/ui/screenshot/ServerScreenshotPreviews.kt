package dev.halim.shelfdroid.core.ui.screenshot

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.halim.shelfdroid.core.data.GenericState
import dev.halim.shelfdroid.core.data.screen.apprisenotificationsettings.AppriseGlobalSettingsForm
import dev.halim.shelfdroid.core.data.screen.apprisenotificationsettings.AppriseNotificationSettingsUiState
import dev.halim.shelfdroid.core.data.screen.apprisenotificationsettings.NotificationEventUi
import dev.halim.shelfdroid.core.data.screen.apprisenotificationsettings.NotificationRuleForm
import dev.halim.shelfdroid.core.data.screen.apprisenotificationsettings.NotificationRuleStatus
import dev.halim.shelfdroid.core.data.screen.apprisenotificationsettings.NotificationRuleUi
import dev.halim.shelfdroid.core.data.screen.authenticationsettings.AuthenticationSettingsState
import dev.halim.shelfdroid.core.data.screen.emailmanagement.DeviceEditorState
import dev.halim.shelfdroid.core.ui.preview.AnimatedPreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.Defaults
import dev.halim.shelfdroid.core.ui.preview.Defaults.API_KEYS_UI_STATE
import dev.halim.shelfdroid.core.ui.preview.Defaults.EDIT_API_KEYS_UI_STATE_ACTIVE
import dev.halim.shelfdroid.core.ui.preview.Defaults.LOG_UI_STATE
import dev.halim.shelfdroid.core.ui.preview.Defaults.RSS_FEEDS_UI_STATE
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.apikeys.ApiKeysContent
import dev.halim.shelfdroid.core.ui.screen.apikeys.createedit.CreateApiKeysContent
import dev.halim.shelfdroid.core.ui.screen.apikeys.createedit.EditApiKeysContent
import dev.halim.shelfdroid.core.ui.screen.apprisenotificationsettings.AppriseNotificationSettingsContent
import dev.halim.shelfdroid.core.ui.screen.apprisenotificationsettings.notificationruleeditor.NotificationRuleEditorContent
import dev.halim.shelfdroid.core.ui.screen.authenticationsettings.AuthenticationSettingsContent
import dev.halim.shelfdroid.core.ui.screen.authenticationsettings.authenticationPreviewSettings
import dev.halim.shelfdroid.core.ui.screen.authenticationsettings.authenticationPreviewUiState
import dev.halim.shelfdroid.core.ui.screen.backups.BackupsContent
import dev.halim.shelfdroid.core.ui.screen.emailmanagement.EmailManagementContent
import dev.halim.shelfdroid.core.ui.screen.emailmanagement.previewEmailManagementUiState
import dev.halim.shelfdroid.core.ui.screen.logs.LogsContent
import dev.halim.shelfdroid.core.ui.screen.rssfeeds.RssFeedsContent
import dev.halim.shelfdroid.core.ui.screen.serversettings.ServerSettingsContent

@PreviewTest
@ShelfDroidPreview
@Composable
fun ServerSettingsScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) { ServerSettingsContent() }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun AuthenticationSettingsScreenScreenshot() {
  val settings = authenticationPreviewSettings()
  PreviewWrapper(dynamicColor = false) {
    AuthenticationSettingsContent(
      state = AuthenticationSettingsState.Ready(settings),
      uiState = authenticationPreviewUiState(settings),
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun ApiKeysScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { ApiKeysContent(uiState = API_KEYS_UI_STATE) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun CreateApiKeysScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { CreateApiKeysContent() }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EditApiKeysScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { EditApiKeysContent(EDIT_API_KEYS_UI_STATE_ACTIVE) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EmailManagementScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    EmailManagementContent(
      uiState = previewEmailManagementUiState(editorState = DeviceEditorState())
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun AppriseNotificationSettingsScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    AppriseNotificationSettingsContent(
      uiState =
        AppriseNotificationSettingsUiState(
          state = GenericState.Success,
          savedSettings =
            AppriseGlobalSettingsForm(
              appriseApiUrl = "https://apprise.example.com/notify",
              maxNotificationQueue = "5",
              maxFailedAttempts = "3",
            ),
          draftSettings =
            AppriseGlobalSettingsForm(
              appriseApiUrl = "https://apprise.example.com/notify",
              maxNotificationQueue = "5",
              maxFailedAttempts = "3",
            ),
          notificationRules =
            listOf(
              NotificationRuleUi(
                id = "rule-1",
                eventName = "onBackupFailed",
                enabled = true,
                destinationSummary = "discord://alerts\nmailto://ops@example.com",
                status = NotificationRuleStatus.LastFired,
                statusValue = "25 July 2026 3:45PM",
                consecutiveFailedAttempts = "0",
                titleTemplate = "Backup failed",
                bodyTemplate = "The latest backup failed on the Audiobookshelf server.",
              ),
              NotificationRuleUi(
                id = "rule-2",
                eventName = "onRSSFeedDisabled",
                enabled = false,
                destinationSummary = "mailto://reader@example.com",
                status = NotificationRuleStatus.NeverFired,
                statusValue = "",
                consecutiveFailedAttempts = "2",
                titleTemplate = "",
                bodyTemplate = "",
              ),
            ),
        )
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun NotificationRuleEditorScreenScreenshot() {
  PreviewWrapper(dynamicColor = false) {
    NotificationRuleEditorContent(
      uiState =
        AppriseNotificationSettingsUiState(
          state = GenericState.Success,
          notificationEvents =
            listOf(
              NotificationEventUi(
                name = "onBackupFailed",
                description = "Sent when an Audiobookshelf server backup fails.",
                variables = listOf("{{backupName}}", "{{error}}"),
                defaultTitleTemplate = "Backup failed",
                defaultBodyTemplate = "{{backupName}} failed: {{error}}",
              )
            ),
        ),
      form =
        NotificationRuleForm(
          eventName = "onBackupFailed",
          urls = listOf("discord://alerts"),
          titleTemplate = "Backup failed",
          bodyTemplate = "{{backupName}} failed: {{error}}",
        ),
      onFormChange = { _ -> },
      onSave = {},
      onCancel = {},
    )
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun RssFeedsScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    RssFeedsContent(uiState = RSS_FEEDS_UI_STATE)
  }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun LogsScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { LogsContent(LOG_UI_STATE) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun BackupsScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) {
    BackupsContent(uiState = Defaults.BACKUPS_UI_STATE)
  }
}
