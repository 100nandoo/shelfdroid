package dev.halim.shelfdroid.core.ui.screen.settings

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.halim.shelfdroid.core.data.screen.settings.SettingsState
import dev.halim.shelfdroid.core.data.screen.settings.SettingsUiState
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.components.MyAlertDialog
import dev.halim.shelfdroid.core.ui.components.MySegmentedButton
import dev.halim.shelfdroid.core.ui.components.VisibilityUp
import dev.halim.shelfdroid.core.ui.navigation.SettingsSearchDestination
import dev.halim.shelfdroid.core.ui.preview.Defaults
import dev.halim.shelfdroid.core.ui.preview.PreviewWrapper
import dev.halim.shelfdroid.core.ui.preview.ShelfDroidPreview
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchDefinition
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchSettingId
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchTarget

@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel = hiltViewModel(),
  onSettingsSearchClicked: () -> Unit = {},
  searchTargetId: String? = null,
  onTargetConsumed: () -> Unit = {},
  serverContent: @Composable () -> Unit = { ServerGroups() },
  onPlayerClicked: () -> Unit = {},
  onWidgetClicked: () -> Unit = {},
  onPlaybackClicked: () -> Unit = {},
  onNotificationClicked: () -> Unit = {},
  onPodcastClicked: () -> Unit = {},
  onListeningSessionClicked: () -> Unit = {},
  changePassword: () -> Unit = {},
  onHomeClicked: () -> Unit = {},
  onLoggedOut: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val version = remember { viewModel.version }
  val logoutFailedMessage = stringResource(R.string.logout_failed_message)
  var logoutErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }

  LaunchedEffect(uiState.settingsState) {
    val state = uiState.settingsState
    if (state is SettingsState.Failure) {
      logoutErrorMessage = state.errorMessage ?: logoutFailedMessage
    }
  }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { event ->
      when (event) {
        SettingsUiEvent.LoggedOut -> onLoggedOut()
      }
    }
  }

  if (uiState.preferencesLoaded)
    SettingsScreenContent(
      uiState = uiState,
      onSettingsSearchClicked = onSettingsSearchClicked,
      version = version,
      user = uiState.username,
      onPlayerClicked = onPlayerClicked,
      onWidgetClicked = onWidgetClicked,
      onHomeClicked = onHomeClicked,
      onPlaybackClicked = onPlaybackClicked,
      onNotificationClicked = onNotificationClicked,
      onPodcastClicked = onPodcastClicked,
      onListeningSessionClicked = onListeningSessionClicked,
      changePassword = changePassword,
      onEvent = { settingsEvent -> viewModel.onEvent(settingsEvent) },
      searchTargetId = searchTargetId,
      onTargetConsumed = onTargetConsumed,
      serverContent = serverContent,
    )

  MyAlertDialog(
    showDialog = logoutErrorMessage != null,
    title = stringResource(R.string.logout_failed),
    text = logoutErrorMessage.orEmpty(),
    confirmText = stringResource(R.string.ok),
    dismissText = null,
    onConfirm = { logoutErrorMessage = null },
    onDismiss = {},
  )
}

internal fun displaySettingsSearchDefinitions(
  isAdmin: Boolean = false
): List<SettingsSearchDefinition> {
  val settingsAndDisplay = listOf(R.string.settings, R.string.settings_appearance)
  return listOfNotNull(
    if (isAdmin)
      SettingsSearchDefinition(
        id = SettingsSearchSettingId.OPEN_SERVER,
        destination = SettingsSearchDestination.SETTINGS,
        titleResourceId = R.string.settings_open_server,
        pathResourceIds = listOf(R.string.settings, R.string.settings_personalization),
        keywords = "app default settings view",
      )
    else null,
    SettingsSearchDefinition(
      id = SettingsSearchSettingId.DARK_MODE,
      destination = SettingsSearchDestination.SETTINGS,
      titleResourceId = R.string.dark_mode,
      pathResourceIds = settingsAndDisplay,
      keywords = "appearance theme night",
      aliases = listOf("dark", "dark theme"),
    ),
    SettingsSearchDefinition(
      id = SettingsSearchSettingId.DYNAMIC_THEME,
      destination = SettingsSearchDestination.SETTINGS,
      titleResourceId = R.string.dynamic_theme,
      pathResourceIds = settingsAndDisplay,
      keywords = "appearance wallpaper color",
      aliases = listOf("dynamic colors", "wallpaper colors"),
    ),
  )
}

@Composable
fun SettingsScreenContent(
  uiState: SettingsUiState = SettingsUiState(),
  version: String = Defaults.VERSION,
  user: String = Defaults.USERNAME,
  onPlayerClicked: () -> Unit = {},
  onWidgetClicked: () -> Unit = {},
  onPlaybackClicked: () -> Unit = {},
  onNotificationClicked: () -> Unit = {},
  onPodcastClicked: () -> Unit = {},
  onListeningSessionClicked: () -> Unit = {},
  changePassword: () -> Unit = {},
  onHomeClicked: () -> Unit = {},
  onEvent: (SettingsEvent) -> Unit = {},
  onSettingsSearchClicked: () -> Unit = {},
  searchTargetId: String? = null,
  onTargetConsumed: () -> Unit = {},
  serverContent: @Composable () -> Unit = { ServerGroups() },
) {
  val appScroll = key(uiState.isAdmin) { rememberScrollState() }
  val serverScroll = rememberScrollState()
  var server by
    rememberSaveable(uiState.isAdmin) {
      mutableStateOf(uiState.isAdmin && uiState.openServerByDefault)
    }
  val showServer = uiState.isAdmin && server && searchTargetId == null
  LaunchedEffect(searchTargetId, uiState.isAdmin) {
    if (searchTargetId != null || !uiState.isAdmin) server = false
    if (!uiState.isAdmin && searchTargetId == SettingsSearchSettingId.OPEN_SERVER)
      onTargetConsumed()
  }
  val title = stringResource(R.string.settings)
  Box(Modifier.fillMaxSize().semantics { paneTitle = title }) {
    key(uiState.isAdmin) {
      Crossfade(showServer, animationSpec = tween(175), label = "Settings view") { isServer ->
        Column(
          Modifier.fillMaxSize()
            .verticalScroll(if (isServer) serverScroll else appScroll, reverseScrolling = true)
            .padding(
              start = 16.dp,
              end = 16.dp,
              top = 16.dp,
              bottom = if (isServer) 8.dp else 88.dp,
            ),
          verticalArrangement = Arrangement.Bottom,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            if (isServer) serverContent()
            else {
              Column {
                SettingsGroup(R.string.settings_account) {
                  SettingsRow(
                    user,
                    supporting =
                      stringResource(
                        if (uiState.isAdmin) R.string.settings_admin else R.string.settings_user
                      ),
                  )
                }
                Spacer(Modifier.height(8.dp))
                LogoutSection(onEvent, changePassword)
              }
              Text(
                stringResource(R.string.args_version, version),
                Modifier.align(Alignment.CenterHorizontally),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              SettingsGroup(R.string.settings_listening) {
                SettingsNavigationRow(R.string.notification, onNotificationClicked)
                if (uiState.canDelete) SettingsNavigationRow(R.string.podcast, onPodcastClicked)
                SettingsNavigationRow(
                  R.string.settings_sessions,
                  onListeningSessionClicked,
                  stringResource(R.string.settings_sessions_hint),
                )
                SettingsNavigationRow(R.string.player, onPlayerClicked)
                SettingsNavigationRow(R.string.playback, onPlaybackClicked)
              }
              SettingsGroup(R.string.settings_personalization) {
                if (uiState.isAdmin)
                  SearchSwitch(
                    SettingsSearchSettingId.OPEN_SERVER,
                    R.string.settings_open_server,
                    uiState.openServerByDefault,
                    searchTargetId,
                    onTargetConsumed,
                    supporting = stringResource(R.string.settings_open_server_hint),
                  ) {
                    onEvent(SettingsEvent.OpenServerByDefault(it))
                  }
                SettingsNavigationRow(R.string.home_screen, onHomeClicked)
                SettingsNavigationRow(R.string.widget, onWidgetClicked)
              }
              SettingsGroup(R.string.settings_appearance) {
                SearchSwitch(
                  SettingsSearchSettingId.DARK_MODE,
                  R.string.dark_mode,
                  uiState.isDarkMode,
                  searchTargetId,
                  onTargetConsumed,
                ) {
                  onEvent(SettingsEvent.SwitchDarkTheme(it))
                }
                val dynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                SearchSwitch(
                  SettingsSearchSettingId.DYNAMIC_THEME,
                  R.string.dynamic_theme,
                  uiState.isDynamicTheme,
                  searchTargetId,
                  onTargetConsumed,
                  enabled = dynamic,
                  supporting =
                    if (dynamic) null
                    else stringResource(R.string.dynamic_theme_requires_android_12),
                ) {
                  onEvent(SettingsEvent.SwitchDynamicTheme(it))
                }
              }
            }
          }
          if (uiState.isAdmin) {
            val serverLabel = stringResource(R.string.server)
            val appLabel = stringResource(R.string.settings_app)
            MySegmentedButton(
              modifier = Modifier.padding(top = 24.dp),
              options = listOf(false, true),
              selectedValue = isServer,
              optionLabel = { if (it) serverLabel else appLabel },
              onClick = {
                onTargetConsumed()
                server = it
              },
            )
          }
        }
      }
    }
    if (!showServer)
      Box(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
        VisibilityUp(visible = !appScroll.isScrollInProgress) {
          FloatingActionButton(onClick = onSettingsSearchClicked) {
            Icon(painterResource(R.drawable.search), stringResource(R.string.settings_search))
          }
        }
      }
  }
}

@Composable
private fun SearchSwitch(
  id: String,
  title: Int,
  checked: Boolean,
  target: String?,
  consumed: () -> Unit,
  supporting: String? = null,
  enabled: Boolean = true,
  onChange: (Boolean) -> Unit,
) {
  val label = stringResource(title)
  SettingsSearchTarget(id, label, target, grouped = true, onFinished = consumed) {
    SettingsSwitchRow(label, checked, supporting, enabled, onChange)
  }
}

@Composable
fun LogoutSection(
  onEvent: (SettingsEvent) -> Unit = {},
  changePassword: () -> Unit,
  initialShowLogoutDialog: Boolean = false,
  initialShowReLoginDialog: Boolean = false,
) {
  var showLogoutDialog by
    remember(initialShowLogoutDialog) { mutableStateOf(initialShowLogoutDialog) }
  var showReLoginDialog by
    remember(initialShowReLoginDialog) { mutableStateOf(initialShowReLoginDialog) }

  SettingsGroup {
    SettingsNavigationRow(R.string.change_password, changePassword)
    SettingsActionRow(R.string.re_login) { showReLoginDialog = true }
    SettingsActionRow(R.string.settings_logout, destructive = true) { showLogoutDialog = true }
  }

  MyAlertDialog(
    title = stringResource(R.string.logout),
    text = stringResource(R.string.dialog_logout_text),
    showDialog = showLogoutDialog,
    confirmText = stringResource(R.string.ok),
    dismissText = stringResource(R.string.cancel),
    onConfirm = {
      onEvent(SettingsEvent.LogoutButtonPressed)
      showLogoutDialog = false
    },
    onDismiss = { showLogoutDialog = false },
  )

  MyAlertDialog(
    title = stringResource(R.string.re_login),
    text = stringResource(R.string.dialog_re_login_text),
    showDialog = showReLoginDialog,
    confirmText = stringResource(R.string.ok),
    dismissText = stringResource(R.string.cancel),
    onConfirm = {
      onEvent(SettingsEvent.ReLoginButtonPressed)
      showReLoginDialog = false
    },
    onDismiss = { showReLoginDialog = false },
  )
}

@ShelfDroidPreview
@Composable
fun SettingsScreenContentPreview() {
  val uiState = SettingsUiState(canDelete = true)
  PreviewWrapper(dynamicColor = false) { SettingsScreenContent(uiState) }
}

@ShelfDroidPreview
@Composable
fun SettingsScreenContentDynamicPreview() {
  val isDynamicTheme = true
  val uiState = SettingsUiState(isDynamicTheme = isDynamicTheme)
  PreviewWrapper(dynamicColor = isDynamicTheme) { SettingsScreenContent(uiState) }
}

@ShelfDroidPreview
@Composable
private fun LogoutSectionLogoutDialogPreview() {
  PreviewWrapper(dynamicColor = false) {
    LogoutSection(changePassword = {}, initialShowLogoutDialog = true)
  }
}

@ShelfDroidPreview
@Composable
private fun LogoutSectionReLoginDialogPreview() {
  PreviewWrapper(dynamicColor = false) {
    LogoutSection(changePassword = {}, initialShowReLoginDialog = true)
  }
}
