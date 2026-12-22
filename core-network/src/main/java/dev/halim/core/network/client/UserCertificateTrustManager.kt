package dev.halim.core.network.client

import java.security.KeyStore
import java.security.cert.X509Certificate
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/**
 * Trusts the system CAs, and also the CAs the user installed on the device while
 * [trustUserCertificates] returns true. The setting is read per handshake, so a change applies to
 * the next new connection without rebuilding the client.
 */
class UserCertificateTrustManager(
  private val trustUserCertificates: () -> Boolean,
  // AndroidCAStore holds the system and the user-installed CAs.
  private val systemAndUserStore: () -> KeyStore = {
    KeyStore.getInstance("AndroidCAStore").apply { load(null) }
  },
) : X509TrustManager {

  private val systemManager: X509TrustManager = trustManagerFor(null)

  private val systemAndUserManager: X509TrustManager by
    lazy(LazyThreadSafetyMode.PUBLICATION) { trustManagerFor(systemAndUserStore()) }

  private val active: X509TrustManager
    get() = if (trustUserCertificates()) systemAndUserManager else systemManager

  override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) =
    active.checkClientTrusted(chain, authType)

  override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) =
    active.checkServerTrusted(chain, authType)

  override fun getAcceptedIssuers(): Array<X509Certificate> = active.acceptedIssuers

  private fun trustManagerFor(keyStore: KeyStore?): X509TrustManager {
    val factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
    factory.init(keyStore)
    return factory.trustManagers.filterIsInstance<X509TrustManager>().first()
  }
}
