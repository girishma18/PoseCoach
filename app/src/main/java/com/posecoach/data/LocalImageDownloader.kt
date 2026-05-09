package com.posecoach.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Downloads Pexels images to app-private local storage.
 *
 * Files are written to [Context.getFilesDir]/pose_images/<filename>.
 * If the file already exists it is served from cache without a network call.
 * Returns the absolute file path on success, null on failure.
 *
 * Uses the plain (Supabase-auth-free) OkHttpClient so no auth headers are
 * sent to the Pexels CDN.
 */
@Singleton
class LocalImageDownloader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient
) {
    private val imageDir: File
        get() = File(context.filesDir, "pose_images").also { it.mkdirs() }

    /**
     * Downloads [url] and stores it as [filename] in pose_images/.
     * Returns the absolute path of the saved file, or null on any error.
     */
    suspend fun download(url: String, filename: String): String? = withContext(Dispatchers.IO) {
        val file = File(imageDir, filename)
        if (file.exists() && file.length() > 0) return@withContext file.absolutePath

        return@withContext try {
            val request = Request.Builder().url(url).build()
            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                response.body?.byteStream()?.use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
                if (file.length() > 0) file.absolutePath else null
            } else {
                null
            }
        } catch (e: Exception) {
            file.delete()   // remove partial writes
            null
        }
    }

    /** Total bytes used by all downloaded pose images. */
    fun storageUsedBytes(): Long = imageDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    /** Delete all cached images. */
    suspend fun clearAll() = withContext(Dispatchers.IO) {
        imageDir.listFiles()?.forEach { it.delete() }
    }
}
