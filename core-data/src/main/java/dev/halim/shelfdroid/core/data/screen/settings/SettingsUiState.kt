package dev.halim.shelfdroid.core.data.screen.settings

data class SettingsUiState(
  val settingsState: SettingsState = SettingsState.NotLoggedOut,
  val isDarkMode: Boolean = true,
  val isDynamicTheme: Boolean = false,
  val isAdmin: Boolean = false,
  val canDelete: Boolean = false,
  val openServerByDefault: Boolean = false,
  val preferencesLoaded: Boolean = false,
  val username: String = "",
)

sealed interface SettingsState {
  data object NotLoggedOut : SettingsState

  data object Loading : SettingsState

  data object Success : SettingsState

  data class Failure(val errorMessage: String?) : SettingsState
}
