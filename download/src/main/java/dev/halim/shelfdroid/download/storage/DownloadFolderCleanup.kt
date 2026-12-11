package dev.halim.shelfdroid.download.storage

import android.content.Context
import android.media.MediaScannerConnection
import android.system.ErrnoException
import android.system.Os
import java.io.File

internal fun File.removeIfEmpty(context: Context) {
  try {
    // The trailing slash requires a directory. The filesystem checks that it is empty.
    Os.remove("$path/")
  } catch (_: ErrnoException) {
    // The folder may still contain files, already be gone, or be inaccessible.
    return
  }

  // Files can still display the folder until MediaStore reconciles its directory entry.
  MediaScannerConnection.scanFile(context, arrayOf(absolutePath), null, null)
}
