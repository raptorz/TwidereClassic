/*
 *                 Twidere - Twitter client for Android
 *
 *  Copyright (C) 2012-2015 Mariotaku Lee <mariotaku.lee@gmail.com>
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.mariotaku.twidere.task

import android.app.Activity
import android.content.Context
import android.content.ContentValues
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import org.mariotaku.twidere.R
import org.mariotaku.twidere.annotation.CacheFileType
import org.mariotaku.twidere.provider.CacheProvider
import java.io.File
import java.io.IOException

/**
 * Created by mariotaku on 15/12/28.
 */
class SaveMediaToGalleryTask(
        activity: Activity,
        private val fileInfo: FileInfo,
        destination: File
) : ProgressSaveFileTask(activity, destination, fileInfo) {

    override fun doInBackground(vararg args: Any): SaveFileResult? {
        val result = super.doInBackground(*args) ?: return null
        val savedFile = result.savedFile ?: return null
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return result

        return try {
            val context = context ?: return null
            if (publishToMediaStore(context, savedFile, result.mimeType)) result else null
        } catch (e: IOException) {
            Log.w("SaveMediaToGallery", "Unable to publish media", e)
            null
        } catch (e: SecurityException) {
            Log.w("SaveMediaToGallery", "Unable to publish media", e)
            null
        } finally {
            savedFile.delete()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun publishToMediaStore(context: Context, savedFile: File, mimeType: String): Boolean {
        val type = (fileInfo as? CacheProvider.CacheFileTypeSupport)?.cacheFileType
        val (collection, path) = when (type) {
            CacheFileType.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI to Environment.DIRECTORY_MOVIES
            CacheFileType.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI to Environment.DIRECTORY_PICTURES
            else -> MediaStore.Downloads.EXTERNAL_CONTENT_URI to Environment.DIRECTORY_DOWNLOADS
        }
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, savedFile.name)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "$path/Twidere")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(collection, values) ?: return false
        var published = false
        try {
            resolver.openOutputStream(uri)?.use { output ->
                savedFile.inputStream().use { it.copyTo(output) }
            } ?: return false
            published = resolver.update(uri, ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }, null, null) > 0
            return published
        } finally {
            if (!published) resolver.delete(uri, null, null)
        }
    }

    override fun onFileSaved(savedFile: File, mimeType: String?) {
        val context = context ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            MediaScannerConnection.scanFile(context, arrayOf(savedFile.path), arrayOf(mimeType), null)
        }
        Toast.makeText(context, R.string.message_toast_saved_to_gallery, Toast.LENGTH_SHORT).show()
    }

    override fun onFileSaveFailed() {
        val context = context ?: return
        Toast.makeText(context, R.string.message_toast_error_occurred, Toast.LENGTH_SHORT).show()
    }

}
