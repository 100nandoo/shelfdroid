package dev.halim.shelfdroid.core.ui.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.halim.shelfdroid.core.navigation.ApiKeyChangedNavResult
import dev.halim.shelfdroid.core.navigation.AppriseNotificationRuleChangedNavResult
import dev.halim.shelfdroid.core.navigation.NavEditApiKeys
import dev.halim.shelfdroid.core.navigation.NavEditUser
import dev.halim.shelfdroid.core.ui.R
import dev.halim.shelfdroid.core.ui.components.MySnackbarHost
import dev.halim.shelfdroid.core.ui.components.showSuccessSnackbar
import dev.halim.shelfdroid.core.ui.player.PlayerController
import dev.halim.shelfdroid.core.ui.player.PlayerEvent
import dev.halim.shelfdroid.core.ui.player.PlayerHandler
import dev.halim.shelfdroid.core.ui.screen.addepisode.AddEpisodeScreen
import dev.halim.shelfdroid.core.ui.screen.addpodcast.AddPodcastScreen
import dev.halim.shelfdroid.core.ui.screen.apikeys.ApiKeysScreen
import dev.halim.shelfdroid.core.ui.screen.apikeys.createedit.CreateEditApiKeysScreen
import dev.halim.shelfdroid.core.ui.screen.apprisenotificationsettings.AppriseNotificationSettingsScreen
import dev.halim.shelfdroid.core.ui.screen.apprisenotificationsettings.notificationruleeditor.NotificationRuleEditorScreen
import dev.halim.shelfdroid.core.ui.screen.authenticationsettings.AuthenticationSettingsScreen
import dev.halim.shelfdroid.core.ui.screen.backups.BackupsScreen
import dev.halim.shelfdroid.core.ui.screen.book.BookScreen
import dev.halim.shelfdroid.core.ui.screen.editepisode.EditEpisodeScreen
import dev.halim.shelfdroid.core.ui.screen.edititem.EditItemScreen
import dev.halim.shelfdroid.core.ui.screen.emailmanagement.EmailManagementScreen
import dev.halim.shelfdroid.core.ui.screen.episode.EpisodeScreen
import dev.halim.shelfdroid.core.ui.screen.home.HomeScreen
import dev.halim.shelfdroid.core.ui.screen.listeningsession.ListeningSessionScreen
import dev.halim.shelfdroid.core.ui.screen.login.LoginScreen
import dev.halim.shelfdroid.core.ui.screen.logs.LogsScreen
import dev.halim.shelfdroid.core.ui.screen.metadata.MetadataUtilsScreen
import dev.halim.shelfdroid.core.ui.screen.metadata.custommetadata.CustomMetadataScreen
import dev.halim.shelfdroid.core.ui.screen.metadata.genre.GenreScreen
import dev.halim.shelfdroid.core.ui.screen.metadata.tag.TagScreen
import dev.halim.shelfdroid.core.ui.screen.opensession.OpenSessionScreen
import dev.halim.shelfdroid.core.ui.screen.podcast.PodcastScreen
import dev.halim.shelfdroid.core.ui.screen.rssfeeds.RssFeedsScreen
import dev.halim.shelfdroid.core.ui.screen.searchpodcast.SearchPodcastScreen
import dev.halim.shelfdroid.core.ui.screen.serversettings.ServerSettingsScreen
import dev.halim.shelfdroid.core.ui.screen.settings.ServerGroups
import dev.halim.shelfdroid.core.ui.screen.settings.SettingsScreen
import dev.halim.shelfdroid.core.ui.screen.settings.home.SettingsHomeScreen
import dev.halim.shelfdroid.core.ui.screen.settings.listeningsession.SettingsListeningSessionScreen
import dev.halim.shelfdroid.core.ui.screen.settings.notification.SettingsNotificationScreen
import dev.halim.shelfdroid.core.ui.screen.settings.player.SettingsPlayerScreen
import dev.halim.shelfdroid.core.ui.screen.settings.podcast.SettingsPodcastScreen
import dev.halim.shelfdroid.core.ui.screen.settings.search.SettingsSearchScreen
import dev.halim.shelfdroid.core.ui.screen.settings.widget.SettingsWidgetScreen
import dev.halim.shelfdroid.core.ui.screen.settingsplayback.SettingsPlaybackScreen
import dev.halim.shelfdroid.core.ui.screen.userinfo.UserInfoScreen
import dev.halim.shelfdroid.core.ui.screen.usersettings.UserSettingsScreen
import dev.halim.shelfdroid.core.ui.screen.usersettings.changepassword.ChangePasswordScreen
import dev.halim.shelfdroid.core.ui.screen.usersettings.edit.EditUserScreen
import dev.halim.shelfdroid.feature.library.admin.navigation.libraryAdministrationEntries
import dev.halim.shelfdroid.media.playback.PlayerStore
import dev.halim.shelfdroid.widget.player.requestPinPlayerWidget
import kotlinx.coroutines.launch

@Composable
fun MainNavigation(
  isLoggedIn: Boolean,
  loginKey: Login,
  playerStore: PlayerStore,
  playerController: PlayerController,
  navRequest: NavRequest,
  onMediaScreenResume: () -> Unit,
  onNavRequestComplete: () -> Unit = {},
) {
  SharedTransitionLayout {
    val backStack = rememberShelfNavBackStack(if (isLoggedIn) Home(false) else loginKey)
    val navigator = rememberShelfNavigator(backStack)

    LaunchedEffect(isLoggedIn, loginKey) {
      enforceAuthRestorePolicy(navigator, isLoggedIn, loginKey)
    }
    LaunchedEffect(navRequest, isLoggedIn) {
      handleNavRequest(
        navRequest = navRequest,
        isLoggedIn = isLoggedIn,
        navigator = navigator,
        onNavRequestComplete = onNavRequestComplete,
        playerController = playerController,
      )
    }

    Column {
      NavHostContainer(
        navigator = navigator,
        backStack = backStack,
        sharedTransitionScope = this@SharedTransitionLayout,
        playerStore = playerStore,
        playerController = playerController,
        onMediaScreenResume = onMediaScreenResume,
      )
      PlayerHandler(
        currentKey = navigator.current,
        sharedTransitionScope = this@SharedTransitionLayout,
        playerStore = playerStore,
        playerController = playerController,
      )
    }
  }
}

@Composable
private fun ColumnScope.NavHostContainer(
  navigator: ShelfNavigator,
  backStack: NavBackStack<ShelfNavKey>,
  sharedTransitionScope: SharedTransitionScope,
  playerStore: PlayerStore,
  playerController: PlayerController,
  onMediaScreenResume: () -> Unit,
) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val notificationRuleSavedMessage = stringResource(R.string.notification_rule_saved)
  val onLoggedOut = { playerController.onEvent(PlayerEvent.Logout) }
  val settingsTarget = rememberSaveable {
    mutableStateOf<String?>(null)
  }
  val entryProvider =
    entryProvider<ShelfNavKey> {
      entry<Login> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          LoginScreen(
            navKey = key,
            snackbarHostState = snackbarHostState,
            onLoginSuccess = { navigator.replaceStack(Home(fromLogin = true)) },
            onLoggedOut = onLoggedOut,
          )
        }
      }
      entry<Home> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          HomeScreen(
            navKey = key,
            settingsContent = {
              SettingsScreen(
                searchTargetId = settingsTarget.value,
                onTargetConsumed = { settingsTarget.value = null },
                serverContent = {
                  ServerGroups(
                    onListeningSessionClicked = { navigator.navigate(ListeningSession) },
                    onOpenSessionClicked = { navigator.navigate(OpenSession) },
                    onUsersClicked = { navigator.navigate(UsersSettings) },
                    onLibrariesClicked = { navigator.navigate(Libraries) },
                    onApiKeysClicked = { navigator.navigate(NavApiKeys) },
                    onServerSettingsClicked = { navigator.navigate(ServerSettings) },
                    onAuthenticationSettingsClicked = {
                      navigator.navigate(AuthenticationSettings)
                    },
                    onEmailManagementClicked = { navigator.navigate(EmailManagement) },
                    onAppriseNotificationSettingsClicked = {
                      navigator.navigate(AppriseNotificationSettings)
                    },
                    onRssFeedsClicked = { navigator.navigate(RssFeeds) },
                    onLogsClicked = { navigator.navigate(Logs) },
                    onBackupsClicked = { navigator.navigate(Backups) },
                    onMetadataUtilitiesClicked = { navigator.navigate(MetadataUtils) },
                  )
                },
                onSettingsSearchClicked = { navigator.navigate(SettingsSearch) },
                onHomeClicked = { navigator.navigate(SettingsHome) },
                onPlayerClicked = { navigator.navigate(SettingsPlayer) },
                onWidgetClicked = { navigator.navigate(SettingsWidget) },
                onPlaybackClicked = { navigator.navigate(SettingsPlayback) },
                onNotificationClicked = { navigator.navigate(SettingsNotification) },
                onPodcastClicked = { navigator.navigate(SettingsPodcast) },
                onListeningSessionClicked = { navigator.navigate(SettingsListeningSession) },
                changePassword = { navigator.navigate(ChangePassword) },
                onLoggedOut = onLoggedOut,
              )
            },
            onPodcastClicked = { navigator.navigate(Podcast(it)) },
            onBookClicked = { navigator.navigate(Book(it)) },
            onSearchClicked = { navigator.navigate(SearchPodcast(it)) },
            onEditItemClicked = { navigator.navigate(EditItem(it)) },
          )
        }
      }
      entry<Podcast> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          PodcastScreen(
            navKey = key,
            playerController = playerController,
            snackbarHostState = snackbarHostState,
            onResume = onMediaScreenResume,
            onEpisodeClicked = { itemId, episodeId ->
              navigator.navigate(Episode(itemId = itemId, episodeId = episodeId))
            },
            onEditEpisodeClicked = { itemId, episodeId ->
              navigator.navigate(EditEpisode(itemId = itemId, episodeId = episodeId))
            },
            onFetchEpisodeSuccess = { itemId -> navigator.navigate(AddEpisode(itemId)) },
          )
        }
      }
      entry<SearchPodcast> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          SearchPodcastScreen(
            navKey = key,
            onItemClicked = { payload -> navigator.navigate(AddPodcast(payload)) },
            onAddedClick = { id -> navigator.navigate(Podcast(id)) },
          )
        }
      }
      entry<AddPodcast> { key ->
        val message = stringResource(R.string.podcast_created_successfully)
        val resultBus = LocalResultEventBus.current

        Nav3ScreenWrapper(sharedTransitionScope) {
          AddPodcastScreen(
            navKey = key,
            onCreateSuccess = { result ->
              scope.launch { snackbarHostState.showSuccessSnackbar(message) }
              resultBus.sendResult(result = result)
              completeCreatePodcastNavigation(navigator, result)
            },
          )
        }
      }
      entry<AddEpisode> { key ->
        val message = stringResource(R.string.starting_to_download_episodes)

        Nav3ScreenWrapper(sharedTransitionScope) {
          AddEpisodeScreen(
            navKey = key,
            snackbarHostState = snackbarHostState,
            onDownloadEpisodeSuccess = {
              navigator.pop()
              scope.launch { snackbarHostState.showSuccessSnackbar(message) }
            },
          )
        }
      }
      entry<Book> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          BookScreen(
            navKey = key,
            playerStore = playerStore,
            playerController = playerController,
            snackbarHostState = snackbarHostState,
            onResume = onMediaScreenResume,
            onEditClicked = { navigator.navigate(EditItem(it)) },
          )
        }
      }
      entry<EditItem> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          EditItemScreen(
            navKey = key,
            snackbarHostState = snackbarHostState,
            navigateBack = { navigator.pop() },
          )
        }
      }
      entry<Episode> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          EpisodeScreen(
            navKey = key,
            playerStore = playerStore,
            playerController = playerController,
            snackbarHostState = snackbarHostState,
            onEditClicked = { navigator.navigate(it) },
          )
        }
      }
      entry<EditEpisode> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          EditEpisodeScreen(
            navKey = key,
            snackbarHostState = snackbarHostState,
            navigateBack = { navigator.pop() },
          )
        }
      }
      // Older saved stacks can still contain the former standalone screen.
      entry<Settings> { LaunchedEffect(Unit) { navigator.pop() } }
      entry<SettingsSearch> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          SettingsSearchScreen(
            onSettingSelected = { setting ->
              if (setting.destination == SettingsSearchDestination.SETTINGS) {
                settingsTarget.value = setting.id
                navigator.pop()
              } else
                navigator.navigate(
                  SettingsSearchTarget(
                    settingId = setting.id,
                    destination = setting.destination,
                  )
                )
            }
          )
        }
      }
      entry<SettingsSearchTarget> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          when (key.destination) {
            SettingsSearchDestination.SETTINGS ->
              LaunchedEffect(key) {
                settingsTarget.value = key.settingId
                navigator.pop()
              }
            SettingsSearchDestination.HOME -> SettingsHomeScreen(searchTargetId = key.settingId)
            SettingsSearchDestination.PLAYER -> SettingsPlayerScreen(searchTargetId = key.settingId)
            SettingsSearchDestination.PLAYBACK ->
              SettingsPlaybackScreen(searchTargetId = key.settingId)
            SettingsSearchDestination.NOTIFICATION ->
              SettingsNotificationScreen(searchTargetId = key.settingId)
            SettingsSearchDestination.PODCAST ->
              SettingsPodcastScreen(searchTargetId = key.settingId)
          }
        }
      }
      entry<SettingsHome> {
        Nav3ScreenWrapper(sharedTransitionScope) { SettingsHomeScreen() }
      }
      entry<SettingsPlayback> {
        Nav3ScreenWrapper(sharedTransitionScope) { SettingsPlaybackScreen() }
      }
      entry<SettingsPlayer> { Nav3ScreenWrapper(sharedTransitionScope) { SettingsPlayerScreen() } }
      entry<SettingsWidget> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          SettingsWidgetScreen(
            snackbarHostState = snackbarHostState,
            onRequestPin = { requestPinPlayerWidget(context, playerStore.uiState.value) },
          )
        }
      }
      entry<SettingsNotification> {
        Nav3ScreenWrapper(sharedTransitionScope) { SettingsNotificationScreen() }
      }
      entry<SettingsPodcast> {
        Nav3ScreenWrapper(sharedTransitionScope) { SettingsPodcastScreen() }
      }
      entry<SettingsListeningSession> {
        Nav3ScreenWrapper(sharedTransitionScope) { SettingsListeningSessionScreen() }
      }
      entry<ListeningSession> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          ListeningSessionScreen(snackbarHostState = snackbarHostState)
        }
      }
      entry<OpenSession> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          OpenSessionScreen(snackbarHostState = snackbarHostState)
        }
      }
      entry<UsersSettings> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          UserSettingsScreen(
            snackbarHostState = snackbarHostState,
            onUserClicked = { navigator.navigate(EditUser(it)) },
            onInfoClicked = { navigator.navigate(UserInfo(it)) },
            createUserClicked = { navigator.navigate(EditUser(NavEditUser.defaultUser())) },
          )
        }
      }
      libraryAdministrationEntries(
        sharedTransitionScope = sharedTransitionScope,
        navigate = navigator::navigate,
        pop = { navigator.pop() },
      )
      entry<EditUser> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) {
          EditUserScreen(
            navKey = key,
            snackbarHostState = snackbarHostState,
            navigateBack = { navigator.pop() },
            changePassword = { navigator.navigate(ChangePassword) },
          )
        }
      }
      entry<UserInfo> { key ->
        Nav3ScreenWrapper(sharedTransitionScope) { UserInfoScreen(navKey = key) }
      }
      entry<ChangePassword> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          ChangePasswordScreen(
            snackbarHostState = snackbarHostState,
            finish = { navigator.pop() },
          )
        }
      }
      entry<NavApiKeys> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          ApiKeysScreen(
            snackbarHostState = snackbarHostState,
            onEditClicked = { navigator.navigate(EditApiKeys(it)) },
            createApiKeyClicked = { navigator.navigate(EditApiKeys(NavEditApiKeys())) },
          )
        }
      }
      entry<EditApiKeys> { key ->
        val resultBus = LocalResultEventBus.current
        Nav3ScreenWrapper(sharedTransitionScope) {
          CreateEditApiKeysScreen(
            navKey = key,
            snackbarHostState = snackbarHostState,
            navigateBack = {
              resultBus.sendResult(result = ApiKeyChangedNavResult)
              completeApiKeyEditNavigation(navigator)
            },
          )
        }
      }
      entry<ServerSettings> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          ServerSettingsScreen(snackbarHostState = snackbarHostState)
        }
      }
      entry<AuthenticationSettings> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          AuthenticationSettingsScreen(
            snackbarHostState = snackbarHostState,
            onBackClicked = { navigator.pop() },
          )
        }
      }
      entry<EmailManagement> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          EmailManagementScreen(snackbarHostState = snackbarHostState)
        }
      }
      entry<AppriseNotificationSettings> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          AppriseNotificationSettingsScreen(
            snackbarHostState = snackbarHostState,
            onCreateRule = { navigator.navigate(EditAppriseNotificationRule(it)) },
            onEditRule = { navigator.navigate(EditAppriseNotificationRule(it)) },
          )
        }
      }
      entry<EditAppriseNotificationRule> { key ->
        val resultBus = LocalResultEventBus.current
        Nav3ScreenWrapper(sharedTransitionScope) {
          NotificationRuleEditorScreen(
            navKey = key,
            snackbarHostState = snackbarHostState,
            navigateBack = { navigator.pop() },
            onSaveSuccess = { notificationRules ->
              resultBus.sendResult(
                result =
                  AppriseNotificationRuleChangedNavResult(
                    notificationRules = notificationRules.map { it.toNavResult() }
                  )
              )
              navigator.pop()
              scope.launch { snackbarHostState.showSuccessSnackbar(notificationRuleSavedMessage) }
            },
          )
        }
      }
      entry<RssFeeds> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          RssFeedsScreen(snackbarHostState = snackbarHostState)
        }
      }
      entry<Logs> { Nav3ScreenWrapper(sharedTransitionScope) { LogsScreen() } }
      entry<Backups> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          BackupsScreen(snackbarHostState = snackbarHostState)
        }
      }
      entry<MetadataUtils> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          MetadataUtilsScreen(
            onTagsClicked = { navigator.navigate(Tag) },
            onGenresClicked = { navigator.navigate(Genre) },
            onCustomProvidersClicked = { navigator.navigate(CustomMetadata) },
          )
        }
      }
      entry<Tag> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          TagScreen(snackbarHostState = snackbarHostState)
        }
      }
      entry<Genre> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          GenreScreen(snackbarHostState = snackbarHostState)
        }
      }
      entry<CustomMetadata> {
        Nav3ScreenWrapper(sharedTransitionScope) {
          CustomMetadataScreen(snackbarHostState = snackbarHostState)
        }
      }
    }

  Box(Modifier.weight(1f)) {
    MySnackbarHost(snackbarHostState = snackbarHostState)
    NavDisplay(
      backStack = backStack,
      onBack = { navigator.pop() },
      entryProvider = entryProvider,
      entryDecorators =
        listOf(
          rememberSaveableStateHolderNavEntryDecorator(),
          rememberViewModelStoreNavEntryDecorator(),
          rememberResultEventBusNavEntryDecorator(),
        ),
      sharedTransitionScope = sharedTransitionScope,
      transitionSpec = {
        fadeIn() togetherWith fadeOut()
      },
      popTransitionSpec = {
        fadeIn() togetherWith fadeOut()
      },
      predictivePopTransitionSpec = {
        fadeIn() togetherWith fadeOut()
      },
    )
  }
}
