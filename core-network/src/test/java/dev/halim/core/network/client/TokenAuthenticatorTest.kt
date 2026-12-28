package dev.halim.core.network.client

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.skydoves.retrofit.adapters.result.ResultCallAdapterFactory
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import dagger.Lazy
import dev.halim.core.network.ApiService
import dev.halim.shelfdroid.core.AuthPromptReason
import dev.halim.shelfdroid.core.datastore.DataStoreManager
import dev.halim.shelfdroid.core.prefs.ServerPrefs
import dev.halim.shelfdroid.core.prefs.UserPrefs
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.SECONDS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class TokenAuthenticatorTest {
  @get:Rule val temporaryFolder = TemporaryFolder()

  @Test
  fun expiredToken_retriesWithNewAccessTokenAndPersistsBothTokens() = runBlocking {
    val accessTokens = ConcurrentLinkedQueue<String>()
    val refreshTokens = ConcurrentLinkedQueue<String>()
    withServer({ exchange ->
      when (exchange.requestURI.path) {
        "/auth/refresh" -> {
          refreshTokens += exchange.requestHeaders.getFirst("x-refresh-token")
          exchange.respond(200, refreshedUser)
        }
        "/api/libraries" -> {
          val token = exchange.requestHeaders.getFirst("Authorization")
          accessTokens += token
          exchange.respond(if (token == "Bearer new-access") 200 else 401)
        }
        else -> exchange.respond(404)
      }
    }) { fixture ->
      assertEquals(200, fixture.loadLibraries())

      assertEquals(listOf("Bearer expired-access", "Bearer new-access"), accessTokens.toList())
      assertEquals(listOf("old-refresh"), refreshTokens.toList())
      assertEquals(
        signedInUser.copy(accessToken = "new-access", refreshToken = "new-refresh"),
        fixture.dataStore.userPrefs.first(),
      )
      assertNull(fixture.dataStore.authPromptReason.first())
    }
  }

  @Test
  fun rejectedRefresh_clearsTokensAndPreservesSavedUserAndServerSettings() = runBlocking {
    val paths = ConcurrentLinkedQueue<String>()
    withServer({ exchange ->
      paths += exchange.requestURI.path
      exchange.respond(401)
    }) { fixture ->
      val cachedSettings = ServerPrefs(version = "2.30.0")
      fixture.dataStore.updateServerPrefs(cachedSettings)

      assertEquals(401, fixture.loadLibraries())

      assertEquals(listOf("/api/libraries", "/auth/refresh"), paths.toList())
      assertEquals(
        signedInUser.copy(accessToken = "", refreshToken = ""),
        fixture.dataStore.userPrefs.first(),
      )
      assertEquals(cachedSettings, fixture.dataStore.serverPrefs.first())
      assertEquals(AuthPromptReason.RefreshFailed, fixture.dataStore.authPromptReason.first())
    }
  }

  @Test
  fun simultaneousExpiredRequests_recoverUsingCurrentCredentials() = runBlocking {
    val bothRequestsArrived = CountDownLatch(2)
    val refreshTokens = ConcurrentLinkedQueue<String>()
    val tokenLock = Any()
    var validRefreshToken = "old-refresh"
    withServer({ exchange ->
      when (exchange.requestURI.path) {
        "/auth/refresh" -> {
          val presentedToken = exchange.requestHeaders.getFirst("x-refresh-token")
          refreshTokens += presentedToken
          synchronized(tokenLock) {
            if (presentedToken == validRefreshToken) {
              validRefreshToken = "new-refresh"
              exchange.respond(200, refreshedUser)
            } else {
              exchange.respond(401)
            }
          }
        }
        "/api/libraries" ->
          when (exchange.requestHeaders.getFirst("Authorization")) {
            "Bearer expired-access" -> {
              bothRequestsArrived.countDown()
              exchange.respond(if (bothRequestsArrived.await(5, SECONDS)) 401 else 504)
            }
            "Bearer new-access" -> exchange.respond(200)
            else -> exchange.respond(401)
          }
        else -> exchange.respond(404)
      }
    }) { fixture ->
      val first = async(Dispatchers.IO) { fixture.loadLibraries() }
      val second = async(Dispatchers.IO) { fixture.loadLibraries() }

      assertEquals(listOf(200, 200), listOf(first.await(), second.await()))
      assertEquals(1, refreshTokens.count { it == "old-refresh" })
      assertTrue(refreshTokens.all { it == "old-refresh" || it == "new-refresh" })
      assertEquals("new-access", fixture.dataStore.userPrefs.first().accessToken)
      assertNull(fixture.dataStore.authPromptReason.first())
    }
  }

  private suspend fun withServer(
    handler: (HttpExchange) -> Unit,
    test: suspend (Fixture) -> Unit,
  ) {
    val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    val serverExecutor = Executors.newFixedThreadPool(4)
    server.executor = serverExecutor
    server.createContext("/") { exchange -> exchange.use { handler(it) } }
    val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    val dataStore =
      DataStoreManager(
        PreferenceDataStoreFactory.create(scope = scope) {
          temporaryFolder.root.resolve("auth.preferences_pb")
        }
      )
    val clientBuilder = OkHttpClient.Builder().callTimeout(15, SECONDS)
    val host = "http://127.0.0.1:${server.address.port}/"
    val refreshClient = clientBuilder.build()
    val api =
      Retrofit.Builder()
        .baseUrl(host)
        .client(refreshClient)
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        .addCallAdapterFactory(ResultCallAdapterFactory.create())
        .build()
        .create(ApiService::class.java)
    val client = clientBuilder.authenticator(TokenAuthenticator(Lazy { api }, dataStore)).build()
    server.start()
    try {
      dataStore.updateUserPrefs(signedInUser)
      test(Fixture(host, client, dataStore))
    } finally {
      client.dispatcher.executorService.shutdownNow()
      refreshClient.dispatcher.executorService.shutdownNow()
      client.connectionPool.evictAll()
      refreshClient.connectionPool.evictAll()
      scope.cancel()
      server.stop(0)
      serverExecutor.shutdownNow()
    }
  }

  private class Fixture(
    val host: String,
    val client: OkHttpClient,
    val dataStore: DataStoreManager,
  ) {
    fun loadLibraries(): Int {
      val request =
        Request.Builder()
          .url("${host}api/libraries")
          .header("Authorization", "Bearer expired-access")
          .build()
      return client.newCall(request).execute().use { it.code }
    }
  }

  private fun HttpExchange.respond(code: Int, json: String = "{}") {
    requestBody.use { it.readAllBytes() }
    val bytes = json.toByteArray(Charsets.UTF_8)
    responseHeaders.set("Content-Type", "application/json")
    sendResponseHeaders(code, bytes.size.toLong())
    responseBody.use { it.write(bytes) }
  }

  private val signedInUser =
    UserPrefs(id = "listener", accessToken = "expired-access", refreshToken = "old-refresh")
  private val refreshedUser =
    """{"user":{"id":"listener","accessToken":"new-access","refreshToken":"new-refresh"}}"""
}
