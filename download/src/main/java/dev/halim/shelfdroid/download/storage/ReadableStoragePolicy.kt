package dev.halim.shelfdroid.download.storage

import android.os.Environment
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadableStoragePolicy @Inject constructor() {

  fun bookRelativePath(bookTitle: String, author: String?): String {
    val titleSegment = sanitizePathSegment(bookTitle)
    val authorSegment = sanitizePathSegment(author.orEmpty())
    return "${booksRootRelativePath()}${titleSegment}_${authorSegment}/"
  }

  fun podcastRelativePath(podcastTitle: String): String {
    return "${podcastsRootRelativePath()}${sanitizePathSegment(podcastTitle)}/"
  }

  fun booksRootRelativePath(): String {
    return "${Environment.DIRECTORY_DOWNLOADS}/ShelfDroid/books/"
  }

  fun podcastsRootRelativePath(): String {
    return "${Environment.DIRECTORY_DOWNLOADS}/ShelfDroid/podcasts/"
  }

  internal fun bookDownloadFolder(relativePath: String): File? =
    downloadFolder(relativePath, booksRootRelativePath())

  internal fun podcastDownloadFolder(relativePath: String): File? =
    downloadFolder(relativePath, podcastsRootRelativePath())

  private fun downloadFolder(relativePath: String, rootRelativePath: String): File? {
    if (!relativePath.startsWith(rootRelativePath)) return null
    val pathWithinRoot = relativePath.removePrefix(rootRelativePath).removeSuffix("/")
    if (pathWithinRoot.split('/').any { it.isEmpty() || it == "." || it == ".." }) return null

    val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    return File(downloads, relativePath.removePrefix("${Environment.DIRECTORY_DOWNLOADS}/"))
  }

  fun sanitizePathSegment(value: String): String {
    val sanitized =
      value
        .trim()
        .replace(Regex("""[\\/:*?"<>|]"""), "_")
        .replace(Regex("""[\u0000-\u001f]"""), "")
        .replace(Regex("""\s+"""), " ")
        .trim()
        .trim('.')

    return sanitized.ifBlank { "untitled" }
  }
}
