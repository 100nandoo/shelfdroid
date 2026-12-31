package dev.halim.shelfdroid.core.prefs

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@OptIn(ExperimentalSerializationApi::class)
@JsonIgnoreUnknownKeys
@Serializable
data class ListeningSessionPrefs(val itemsPerPage: Int = 10)

enum class ItemsPerPage(val label: Int) {
  I10(10),
  I25(25),
  I50(50),
  I100(100);

  companion object {
    fun fromLabel(label: Int): ItemsPerPage {
      return when (label) {
        10 -> I10
        25 -> I25
        50 -> I50
        100 -> I100
        else -> I10
      }
    }
  }
}
