package dev.halim.core.network.client

import java.io.ByteArrayInputStream
import java.security.KeyStore
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import org.junit.Assert.assertThrows
import org.junit.Test

class UserCertificateTrustManagerTest {

  // A self-signed certificate that no system CA store holds; its private key was discarded.
  private val userCertificate: X509Certificate =
    CertificateFactory.getInstance("X.509")
      .generateCertificate(
        ByteArrayInputStream(
          """
          -----BEGIN CERTIFICATE-----
          MIIBkjCCATegAwIBAgIUIbuAdDcMUB7FvlVulG4UjT4nlxMwCgYIKoZIzj0EAwIw
          HTEbMBkGA1UEAwwSU2hlbGZEcm9pZCB0ZXN0IENBMCAXDTI2MTIwNTA3MDkwNFoY
          DzIxMjYxMTExMDcwOTA0WjAdMRswGQYDVQQDDBJTaGVsZkRyb2lkIHRlc3QgQ0Ew
          WTATBgcqhkjOPQIBBggqhkjOPQMBBwNCAAQtVYBVjJCzcZ5tH0UqgNtFwhVR8rEL
          w1tpZylts1I8WC0a+CT/5Y8RamyH/ZJ9yOJDOSTvmve7u8UwvqcPJ2Ono1MwUTAd
          BgNVHQ4EFgQUb/B6/omLkp+84zDvGzm7KOmsu6YwHwYDVR0jBBgwFoAUb/B6/omL
          kp+84zDvGzm7KOmsu6YwDwYDVR0TAQH/BAUwAwEB/zAKBggqhkjOPQQDAgNJADBG
          AiEAl2cJSHbwGLWDzMbajZETb+ycB6FpCNbXJcfmQL6mimUCIQCeXZemRS+gBPvC
          mcCXH8IoC8d5Iuaui3vdy94Vb4y7BQ==
          -----END CERTIFICATE-----
          """
            .trimIndent()
            .toByteArray(),
        ),
      ) as X509Certificate

  private fun storeWithUserCertificate(): KeyStore =
    KeyStore.getInstance(KeyStore.getDefaultType()).apply {
      load(null, null)
      setCertificateEntry("user", userCertificate)
    }

  @Test
  fun checkServerTrusted_settingOff_rejectsUserCertificate() {
    val trustManager = UserCertificateTrustManager({ false }, ::storeWithUserCertificate)

    assertThrows(CertificateException::class.java) {
      trustManager.checkServerTrusted(arrayOf(userCertificate), "ECDSA")
    }
  }

  @Test
  fun checkServerTrusted_settingOn_acceptsUserCertificate() {
    val trustManager = UserCertificateTrustManager({ true }, ::storeWithUserCertificate)

    trustManager.checkServerTrusted(arrayOf(userCertificate), "ECDSA")
  }

  @Test
  fun checkServerTrusted_settingChanges_appliesToTheNextCheck() {
    var trust = true
    val trustManager = UserCertificateTrustManager({ trust }, ::storeWithUserCertificate)

    trustManager.checkServerTrusted(arrayOf(userCertificate), "ECDSA")
    trust = false

    assertThrows(CertificateException::class.java) {
      trustManager.checkServerTrusted(arrayOf(userCertificate), "ECDSA")
    }
  }

  @Test
  fun checkServerTrusted_settingOff_neverOpensTheUserStore() {
    val trustManager =
      UserCertificateTrustManager({ false }, { error("the user store must not be read") })

    assertThrows(CertificateException::class.java) {
      trustManager.checkServerTrusted(arrayOf(userCertificate), "ECDSA")
    }
  }
}
