package dev.halim.shelfdroid.core.datastore

import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import dev.halim.shelfdroid.core.AudiobookshelfBaseUrl
import dev.halim.shelfdroid.core.AuthPromptReason
import dev.halim.shelfdroid.core.prefs.BookSort
import dev.halim.shelfdroid.core.prefs.CrudPrefs
import dev.halim.shelfdroid.core.prefs.DisplayPrefs
import dev.halim.shelfdroid.core.prefs.Filter
import dev.halim.shelfdroid.core.prefs.ListeningSessionPrefs
import dev.halim.shelfdroid.core.prefs.NotificationPrefs
import dev.halim.shelfdroid.core.prefs.PlaybackPrefs
import dev.halim.shelfdroid.core.prefs.PlayerPrefs
import dev.halim.shelfdroid.core.prefs.PodcastSort
import dev.halim.shelfdroid.core.prefs.ServerPrefs
import dev.halim.shelfdroid.core.prefs.SortOrder
import dev.halim.shelfdroid.core.prefs.UserPrefs
import java.nio.ByteBuffer
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

private object Keys {
  val BASE_URL = stringPreferencesKey("base_url")
  val DARK_MODE = booleanPreferencesKey("dark_mode")
  val DYNAMIC_THEME = booleanPreferencesKey("dynamic_theme")
  val DEVICE_ID = stringPreferencesKey("device_id")
  val USER_PREFS = stringPreferencesKey("user_prefs")
  val AUTH_PROMPT_REASON = stringPreferencesKey("auth_prompt_reason")
  val SERVER_PREFS = stringPreferencesKey("server_prefs")
  val TRUST_USER_CERTIFICATES = booleanPreferencesKey("trust_user_certificates")
  val DISPLAY_PREFS = stringPreferencesKey("display_prefs")
  val PLAYBACK_PREFS = stringPreferencesKey("playback_prefs")
  val NOTIFICATION_PREFS = stringPreferencesKey("notification_prefs")
  val PLAYER_PREFS = stringPreferencesKey("player_prefs")
  val CRUD_PREFS = stringPreferencesKey("crud_prefs")
  val LISTENING_SESSION_PREFS = stringPreferencesKey("listening_session_prefs")
  val PENDING_OPEN_ID_LOGIN = stringPreferencesKey("pending_open_id_login")
  val PENDING_OPEN_ID_CALLBACK = stringPreferencesKey("pending_open_id_callback")
  val OPEN_ID_LOGIN_FAILURE = stringPreferencesKey("open_id_login_failure")

  val TAGS = stringSetPreferencesKey("tags")
}

private fun <T> DataStore<Preferences>.preferenceFlow(
  key: Preferences.Key<T>,
  defaultValue: T,
): Flow<T> = data.map { preferences -> preferences[key] ?: defaultValue }

private suspend fun <T> DataStore<Preferences>.updatePreference(key: Preferences.Key<T>, value: T) {
  edit { preferences -> preferences[key] = value }
}

class DataStoreManager @Inject constructor(private val dataStore: DataStore<Preferences>) {
  companion object {
    var BASE_URL = AudiobookshelfBaseUrl.DEFAULT_VALUE
  }

  val baseUrl: Flow<String> =
    dataStore.preferenceFlow(Keys.BASE_URL, "").map { stored ->
      AudiobookshelfBaseUrl.parse(stored)?.value ?: ""
    }

  fun baseUrl(): String = runBlocking { baseUrl.firstOrNull() ?: "" }

  suspend fun updateBaseUrl(baseUrl: String) {
    val normalizedBaseUrl = AudiobookshelfBaseUrl.parse(baseUrl)?.value ?: baseUrl.trim()
    dataStore.updatePreference(Keys.BASE_URL, normalizedBaseUrl)
    BASE_URL = normalizedBaseUrl
  }

  suspend fun getDeviceId(): String {
    val currentDeviceId = dataStore.preferenceFlow(Keys.DEVICE_ID, "").first()
    return currentDeviceId.ifEmpty {
      val newDeviceId = generateDeviceId()
      dataStore.updatePreference(Keys.DEVICE_ID, newDeviceId)
      newDeviceId
    }
  }

  val trustUserCertificates: Flow<Boolean> =
    dataStore.preferenceFlow(Keys.TRUST_USER_CERTIFICATES, false)

  fun currentTrustUserCertificates(): Boolean = runBlocking { trustUserCertificates.first() }

  suspend fun updateTrustUserCertificates(trust: Boolean) =
    dataStore.updatePreference(Keys.TRUST_USER_CERTIFICATES, trust)

  val darkMode: Flow<Boolean> = dataStore.preferenceFlow(Keys.DARK_MODE, true)

  suspend fun updateDarkMode(darkMode: Boolean) =
    dataStore.updatePreference(Keys.DARK_MODE, darkMode)

  val dynamicTheme: Flow<Boolean> = dataStore.preferenceFlow(Keys.DYNAMIC_THEME, false)

  suspend fun updateDynamicTheme(dynamicTheme: Boolean) =
    dataStore.updatePreference(Keys.DYNAMIC_THEME, dynamicTheme)

  private fun generateDeviceId(): String {
    val uuid = UUID.randomUUID()
    val byteBuffer = ByteBuffer.wrap(ByteArray(16))
    byteBuffer.putLong(uuid.mostSignificantBits)
    byteBuffer.putLong(uuid.leastSignificantBits)
    return Base64.encodeToString(
      byteBuffer.array(),
      Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP,
    )
  }

  val userPrefs: Flow<UserPrefs> =
    dataStore.data.map { prefs ->
      prefs[Keys.USER_PREFS]?.let { json ->
        runCatching { Json.decodeFromString<UserPrefs>(json) }.getOrNull()
      } ?: UserPrefs()
    }

  val authPromptReason: Flow<AuthPromptReason?> =
    dataStore.data.map { prefs ->
      prefs[Keys.AUTH_PROMPT_REASON]?.let { stored ->
        AuthPromptReason.entries.firstOrNull { it.name == stored }
      }
    }

  fun accessToken(): String = runBlocking { userPrefs.firstOrNull()?.accessToken ?: "" }

  suspend fun updateUserPrefs(userPrefs: UserPrefs) {
    val json = Json.encodeToString(userPrefs)
    dataStore.edit { prefs -> prefs[Keys.USER_PREFS] = json }
  }

  suspend fun completeLogin(userPrefs: UserPrefs) {
    val json = Json.encodeToString(userPrefs)
    dataStore.edit { prefs ->
      prefs[Keys.USER_PREFS] = json
      prefs.remove(Keys.AUTH_PROMPT_REASON)
    }
  }

  suspend fun beginForcedReLogin(reason: AuthPromptReason) {
    val currentPrefs = userPrefs.first()
    val updatedPrefs = currentPrefs.copy(accessToken = "", refreshToken = "")
    val json = Json.encodeToString(updatedPrefs)
    dataStore.edit { prefs ->
      prefs[Keys.USER_PREFS] = json
      prefs[Keys.AUTH_PROMPT_REASON] = reason.name
    }
  }

  val serverPrefs: Flow<ServerPrefs> =
    dataStore.data.map { prefs ->
      prefs[Keys.SERVER_PREFS]?.let { json ->
        runCatching { Json.decodeFromString<ServerPrefs>(json) }.getOrNull()
      } ?: ServerPrefs()
    }

  suspend fun updateServerPrefs(serverPrefs: ServerPrefs) {
    val json = Json.encodeToString(serverPrefs)
    dataStore.edit { prefs -> prefs[Keys.SERVER_PREFS] = json }
  }

  val displayPrefs: Flow<DisplayPrefs> =
    dataStore.data.map { prefs ->
      prefs[Keys.DISPLAY_PREFS]?.let { json ->
        runCatching { Json.decodeFromString<DisplayPrefs>(json) }.getOrNull()
      } ?: DisplayPrefs()
    }

  suspend fun updateDisplayPrefs(displayPrefs: DisplayPrefs) {
    val json = Json.encodeToString(displayPrefs)
    dataStore.edit { prefs -> prefs[Keys.DISPLAY_PREFS] = json }
  }

  val playbackPrefs: Flow<PlaybackPrefs> =
    dataStore.data.map { prefs ->
      prefs[Keys.PLAYBACK_PREFS]?.let { json ->
        runCatching { Json.decodeFromString<PlaybackPrefs>(json) }.getOrNull()
      } ?: PlaybackPrefs()
    }

  suspend fun updatePlaybackPrefs(playbackPrefs: PlaybackPrefs) {
    val json = Json.encodeToString(playbackPrefs)
    dataStore.edit { prefs -> prefs[Keys.PLAYBACK_PREFS] = json }
  }

  val notificationPrefs: Flow<NotificationPrefs> =
    dataStore.data.map { prefs ->
      prefs[Keys.NOTIFICATION_PREFS]?.let { json ->
        runCatching { Json.decodeFromString<NotificationPrefs>(json) }.getOrNull()
      } ?: NotificationPrefs()
    }

  suspend fun updateNotificationPrefs(notificationPrefs: NotificationPrefs) {
    val json = Json.encodeToString(notificationPrefs)
    dataStore.edit { prefs -> prefs[Keys.NOTIFICATION_PREFS] = json }
  }

  val playerPrefs: Flow<PlayerPrefs> =
    dataStore.data.map { prefs -> playerPrefsFrom(prefs[Keys.PLAYER_PREFS]) }

  suspend fun updatePlayerPrefs(playerPrefs: PlayerPrefs) {
    updatePlayerPrefs { playerPrefs }
  }

  suspend fun updatePlayerPrefs(update: (PlayerPrefs) -> PlayerPrefs) {
    dataStore.edit { prefs ->
      prefs[Keys.PLAYER_PREFS] =
        Json.encodeToString(update(playerPrefsFrom(prefs[Keys.PLAYER_PREFS])))
    }
  }

  val crudPrefs: Flow<CrudPrefs> =
    dataStore.data.map { prefs ->
      prefs[Keys.CRUD_PREFS]?.let { json ->
        runCatching { Json.decodeFromString<CrudPrefs>(json) }.getOrNull()
      } ?: CrudPrefs()
    }

  suspend fun updateCrudPrefs(crudPrefs: CrudPrefs) {
    val json = Json.encodeToString(crudPrefs)
    dataStore.edit { prefs -> prefs[Keys.CRUD_PREFS] = json }
  }

  val listeningSessionPrefs: Flow<ListeningSessionPrefs> =
    dataStore.data.map { prefs ->
      prefs[Keys.LISTENING_SESSION_PREFS]?.let { json ->
        runCatching { Json.decodeFromString<ListeningSessionPrefs>(json) }.getOrNull()
      } ?: ListeningSessionPrefs()
    }

  suspend fun updateListeningSessionPrefs(prefs: ListeningSessionPrefs) {
    val json = Json.encodeToString(prefs)
    dataStore.edit { prefs -> prefs[Keys.LISTENING_SESSION_PREFS] = json }
  }

  val pendingOpenIdLogin: Flow<String?> =
    dataStore.data.map { prefs -> prefs[Keys.PENDING_OPEN_ID_LOGIN] }

  suspend fun updatePendingOpenIdLogin(serialized: String?) {
    updateNullableStringPreference(Keys.PENDING_OPEN_ID_LOGIN, serialized)
  }

  val pendingOpenIdCallback: Flow<String?> =
    dataStore.data.map { prefs -> prefs[Keys.PENDING_OPEN_ID_CALLBACK] }

  suspend fun updatePendingOpenIdCallback(serialized: String?) {
    updateNullableStringPreference(Keys.PENDING_OPEN_ID_CALLBACK, serialized)
  }

  val openIdLoginFailure: Flow<String?> =
    dataStore.data.map { prefs -> prefs[Keys.OPEN_ID_LOGIN_FAILURE] }

  suspend fun updateOpenIdLoginFailure(serialized: String?) {
    updateNullableStringPreference(Keys.OPEN_ID_LOGIN_FAILURE, serialized)
  }

  private suspend fun updateNullableStringPreference(key: Preferences.Key<String>, value: String?) {
    dataStore.edit { prefs ->
      if (value == null) {
        prefs.remove(key)
      } else {
        prefs[key] = value
      }
    }
  }

  private fun playerPrefsFrom(json: String?): PlayerPrefs {
    return json?.let { runCatching { Json.decodeFromString<PlayerPrefs>(it) }.getOrNull() }
      ?: PlayerPrefs()
  }

  suspend fun updateListView(listView: Boolean) {
    val current = displayPrefs.firstOrNull()?.copy(listView = listView)
    current?.let { updateDisplayPrefs(it) }
  }

  suspend fun updateFilter(filter: Filter) {
    val current = displayPrefs.firstOrNull()?.copy(filter = filter)
    current?.let { updateDisplayPrefs(it) }
  }

  suspend fun updateBookSort(bookSort: BookSort) {
    val current = displayPrefs.firstOrNull()?.selectBookSort(bookSort)
    current?.let { updateDisplayPrefs(it) }
  }

  suspend fun updatePodcastSort(podcastSort: PodcastSort) {
    val current = displayPrefs.firstOrNull()?.selectPodcastSort(podcastSort)
    current?.let { updateDisplayPrefs(it) }
  }

  suspend fun updateSortOrder(sortOrder: SortOrder) {
    val current = displayPrefs.firstOrNull()?.copy(sortOrder = sortOrder)
    current?.let { updateDisplayPrefs(it) }
  }

  suspend fun updatePodcastSortOrder(podcastSortOrder: SortOrder) {
    val current = displayPrefs.firstOrNull()?.copy(podcastSortOrder = podcastSortOrder)
    current?.let { updateDisplayPrefs(it) }
  }

  suspend fun updateAccessToken(newToken: String) {
    val currentPrefs = userPrefs.first()
    val updatedPrefs = currentPrefs.copy(accessToken = newToken)
    updateUserPrefs(updatedPrefs)
  }

  suspend fun updateRefreshToken(newToken: String) {
    val updated = userPrefs.first().copy(refreshToken = newToken)
    updateUserPrefs(updated)
  }

  suspend fun updateTokens(accessToken: String, refreshToken: String) {
    val updatedPrefs =
      userPrefs.first().copy(accessToken = accessToken, refreshToken = refreshToken)
    val json = Json.encodeToString(updatedPrefs)
    dataStore.edit { prefs ->
      prefs[Keys.USER_PREFS] = json
      prefs.remove(Keys.AUTH_PROMPT_REASON)
    }
  }

  val tags: Flow<Set<String>> = dataStore.preferenceFlow(Keys.TAGS, emptySet())

  suspend fun updateTags(tags: Set<String>) = dataStore.updatePreference(Keys.TAGS, tags)

  suspend fun clear() = dataStore.edit { preferences -> preferences.clear() }
}
