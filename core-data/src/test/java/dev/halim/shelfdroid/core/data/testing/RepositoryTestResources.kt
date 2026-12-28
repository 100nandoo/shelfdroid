package dev.halim.shelfdroid.core.data.testing

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.skydoves.retrofit.adapters.result.ResultCallAdapterFactory
import dev.halim.core.network.ApiService
import dev.halim.shelfdroid.core.data.di.DatabaseModule
import dev.halim.shelfdroid.core.database.MyDatabase
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

internal inline fun <T> withTestDatabase(block: (MyDatabase) -> T): T =
  JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).use { driver ->
    MyDatabase.Schema.create(driver)
    block(DatabaseModule.provideSqlDelightAppDatabase(driver, DatabaseModule.provideMapAdapter()))
  }

internal inline fun <T> withTestApi(interceptor: Interceptor, block: (ApiService) -> T): T {
  val client = OkHttpClient.Builder().addInterceptor(interceptor).build()
  try {
    val api =
      Retrofit.Builder()
        .baseUrl("http://server.example/")
        .client(client)
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        .addCallAdapterFactory(ResultCallAdapterFactory.create())
        .build()
        .create(ApiService::class.java)
    return block(api)
  } finally {
    client.dispatcher.executorService.shutdownNow()
    client.connectionPool.evictAll()
  }
}

internal fun Request.jsonResponse(body: String, code: Int = 200): Response =
  Response.Builder()
    .request(this)
    .protocol(Protocol.HTTP_1_1)
    .code(code)
    .message("Test response")
    .body(body.toResponseBody("application/json".toMediaType()))
    .build()

internal fun Request.bodyText(): String =
  Buffer().also { requireNotNull(body).writeTo(it) }.readUtf8()
