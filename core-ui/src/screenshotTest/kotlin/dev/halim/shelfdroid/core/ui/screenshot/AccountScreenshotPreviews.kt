package dev.halim.shelfdroid.core.ui.screenshot

import androidx.compose.runtime.Composable
import com.android.tools.screenshot.PreviewTest
import dev.halim.shelfdroid.core.data.GenericState
import dev.halim.shelfdroid.core.data.screen.listeningsession.ListeningSessionUiState
import dev.halim.shelfdroid.core.data.screen.opensession.OpenSessionUiState
import dev.halim.shelfdroid.core.ui.preview.AnimatedPreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.Defaults.LISTENING_SESSIONS
import dev.halim.shelfdroid.core.ui.preview.Defaults.USER_INFO_UI_STATE
import dev.halim.shelfdroid.core.ui.preview.Defaults.USER_SETTINGS_UI_STATE
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.listeningsession.ListeningSessionContent
import dev.halim.shelfdroid.core.ui.screen.opensession.OpenSessionContent
import dev.halim.shelfdroid.core.ui.screen.userinfo.UserInfoContent
import dev.halim.shelfdroid.core.ui.screen.usersettings.UserSettingsContent
import dev.halim.shelfdroid.core.ui.screen.usersettings.changepassword.ChangePasswordContent
import dev.halim.shelfdroid.core.ui.screen.usersettings.edit.EditUserContent

@PreviewTest
@ShelfDroidPreview
@Composable
fun ListeningSessionScreenScreenshot() {
  val uiState = ListeningSessionUiState(state = GenericState.Success, sessions = LISTENING_SESSIONS)
  AnimatedPreviewWrapper(dynamicColor = false) { ListeningSessionContent(uiState = uiState) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun OpenSessionScreenScreenshot() {
  val uiState = OpenSessionUiState(state = GenericState.Success, sessions = LISTENING_SESSIONS)
  AnimatedPreviewWrapper(dynamicColor = false) { OpenSessionContent(uiState = uiState) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun UserSettingsScreenScreenshot() {
  val uiState = USER_SETTINGS_UI_STATE
  AnimatedPreviewWrapper(dynamicColor = false) { UserSettingsContent(uiState = uiState) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun UserInfoScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { UserInfoContent(USER_INFO_UI_STATE) }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun EditUserScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { EditUserContent() }
}

@PreviewTest
@ShelfDroidPreview
@Composable
fun ChangePasswordScreenScreenshot() {
  AnimatedPreviewWrapper(dynamicColor = false) { ChangePasswordContent() }
}
