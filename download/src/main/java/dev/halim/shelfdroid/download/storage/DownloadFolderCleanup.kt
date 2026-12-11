package dev.halim.shelfdroid.download.storage

import android.os.Environment
import android.system.ErrnoException
import android.system.Os
import java.io.File

internal fun removeEmptyDownloadFolder(relativePath: String, rootRelativePath: String) {
  if (!relativePath.startsWith(rootRelativePath)) return
  val pathWithinRoot = relativePath.removePrefix(rootRelativePath).removeSuffix("/")
  if (pathWithinRoot.split('/').any { it.isEmpty() || it == "." || it == ".." }) return

  val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
  val folder = File(downloads, relativePath.removePrefix("${Environment.DIRECTORY_DOWNLOADS}/"))
  try {
    // The trailing slash requires a directory. The filesystem checks that it is empty.
    Os.remove("${folder.path}/")
  } catch (_: ErrnoException) {
    // The folder may still contain files, already be gone, or be inaccessible.
  }
}
