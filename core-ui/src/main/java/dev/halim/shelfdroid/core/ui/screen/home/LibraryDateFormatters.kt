package dev.halim.shelfdroid.core.ui.screen.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
internal fun rememberLibraryDateFormatters(
  locale: Locale = LocalConfiguration.current.locales[0]
): LibraryDateFormatters = remember(locale) { LibraryDateFormatters(locale) }

internal class LibraryDateFormatters(locale: Locale) {
  private val added = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
  private val progress =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale)

  fun formatAddedDate(addedAt: Long, zoneId: ZoneId = ZoneId.systemDefault()): String? =
    if (addedAt <= 0L) null else Instant.ofEpochMilli(addedAt).atZone(zoneId).format(added)

  fun formatAddedDateSecondaryText(
    addedAt: Long,
    addedDateLabel: String,
    unknownAddedDate: String,
    zoneId: ZoneId = ZoneId.systemDefault(),
  ): String =
    formatAddedDate(addedAt, zoneId)?.let { String.format(Locale.ROOT, addedDateLabel, it) }
      ?: unknownAddedDate

  fun formatProgressLastUpdated(
    lastUpdate: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
  ): String? =
    if (lastUpdate <= 0L) null else Instant.ofEpochMilli(lastUpdate).atZone(zoneId).format(progress)

  fun formatProgressLastUpdatedSecondaryText(
    lastUpdate: Long,
    noProgressYet: String,
    zoneId: ZoneId = ZoneId.systemDefault(),
  ): String = formatProgressLastUpdated(lastUpdate, zoneId) ?: noProgressYet
}
