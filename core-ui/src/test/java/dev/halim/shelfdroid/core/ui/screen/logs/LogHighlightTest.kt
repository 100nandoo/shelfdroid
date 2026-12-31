package dev.halim.shelfdroid.core.ui.screen.logs

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class LogHighlightTest {
  @Test
  fun highlightsTagsAndQuotesWithoutChangingText() {
    val message = """before [tag] "quoted" after"""
    val result = highlightLogMessage(message, Color.Red, Color.Blue)
    assertEquals(message, result.text)
    assertEquals(
      listOf("[tag]", "\"quoted\""),
      result.spanStyles.map { message.substring(it.start, it.end) },
    )
    assertEquals(listOf(Color.Red, Color.Blue), result.spanStyles.map { it.item.color })
  }

  @Test
  fun firstRegionWinsWhenQuotesAndTagsOverlap() {
    for ((text, color) in
      listOf("\"[x]\"" to Color.Blue, "[\"x\"]" to Color.Red, "[a \"b] c\"" to Color.Red)) {
      val result = highlightLogMessage(text, Color.Red, Color.Blue)
      assertEquals(text, result.text)
      assertEquals(color, result.spanStyles.single().item.color)
    }
  }
}
