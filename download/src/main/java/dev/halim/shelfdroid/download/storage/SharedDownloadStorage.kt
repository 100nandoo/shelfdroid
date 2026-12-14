package dev.halim.shelfdroid.download.storage

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.provider.MediaStore
import android.system.ErrnoException
import android.system.Os
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.net.URLConnection
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedDownloadStorage @Inject constructor(@ApplicationContext private val context: Context) {
  private val resolver = context.contentResolver

  @Throws(IOException::class)
  fun write(relativePath: String, filename: String, copyTo: (OutputStream) -> Unit): Uri {
    val values =
      ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
        put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
        put(MediaStore.MediaColumns.IS_PENDING, 1)
        URLConnection.guessContentTypeFromName(filename)?.let {
          put(MediaStore.MediaColumns.MIME_TYPE, it)
        }
      }

    val uri =
      resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        ?: throw IOException("Failed to create shared storage entry for $filename")

    try {
      resolver.openOutputStream(uri, "w")?.use(copyTo)
        ?: throw IOException("Failed to open shared storage output stream for $filename")

      resolver.update(
        uri,
        ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
        null,
        null,
      )
      return uri
    } catch (error: Exception) {
      resolver.delete(uri, null, null)
      throw error
    }
  }

  fun removeEmptyFolder(folder: File?) {
    if (folder == null) return

    try {
      // The trailing slash requires a directory. The filesystem checks that it is empty.
      Os.remove("${folder.path}/")
    } catch (_: ErrnoException) {
      // The folder may still contain files, already be gone, or be inaccessible.
      return
    }

    // Files can still display the folder until MediaStore reconciles its directory entry.
    MediaScannerConnection.scanFile(
      context,
      arrayOf(folder.absolutePath),
      null,
      null,
    )
  }
}
