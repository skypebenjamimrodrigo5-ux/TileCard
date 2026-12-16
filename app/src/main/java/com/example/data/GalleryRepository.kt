package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

private val Context.galleryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tilecard_gallery_prefs"
)

data class GalleryPhoto(
    val id: String,
    val filePath: String,
    val caption: String,
    val addedAtMillis: Long,
    val isFavorite: Boolean
)

class GalleryRepository(private val context: Context) {

    private val itemsKey = stringPreferencesKey("gallery_items_raw")
    private val galleryDir: File by lazy {
        File(context.filesDir, "tilecard_gallery").apply { mkdirs() }
    }

    val photosFlow: Flow<List<GalleryPhoto>> = context.galleryDataStore.data.map { prefs ->
        parseItems(prefs[itemsKey].orEmpty())
            .filter { File(it.filePath).exists() }
            .sortedByDescending { it.addedAtMillis }
    }

    suspend fun importPhotos(uris: List<Uri>): Int = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext 0
        val current = parseItems(context.galleryDataStore.data.first()[itemsKey].orEmpty()).toMutableList()
        var imported = 0

        uris.forEach { uri ->
            runCatching {
                val id = UUID.randomUUID().toString().replace("-", "").take(12)
                val dest = File(galleryDir, "img_$id.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val decoded = BitmapFactory.decodeStream(input)
                    if (decoded != null) {
                        val scaled = downscaleIfNeeded(decoded, maxDim = 1600)
                        FileOutputStream(dest).use { out ->
                            scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
                        }
                        if (scaled !== decoded) decoded.recycle()
                        scaled.recycle()
                        current.add(
                            GalleryPhoto(
                                id = id,
                                filePath = dest.absolutePath,
                                caption = "Foto ${current.size + 1}",
                                addedAtMillis = System.currentTimeMillis(),
                                isFavorite = false
                            )
                        )
                        imported++
                    }
                }
            }
        }

        if (imported > 0) {
            saveItems(current)
        }
        imported
    }

    suspend fun toggleFavorite(photoId: String) {
        val current = parseItems(context.galleryDataStore.data.first()[itemsKey].orEmpty())
        val updated = current.map {
            if (it.id == photoId) it.copy(isFavorite = !it.isFavorite) else it
        }
        saveItems(updated)
    }

    suspend fun deletePhoto(photoId: String) {
        val current = parseItems(context.galleryDataStore.data.first()[itemsKey].orEmpty())
        val target = current.firstOrNull { it.id == photoId }
        if (target != null) {
            runCatching { File(target.filePath).delete() }
        }
        saveItems(current.filterNot { it.id == photoId })
    }

    private suspend fun saveItems(items: List<GalleryPhoto>) {
        val encoded = items.joinToString("\n") { p ->
            val safeCaption = p.caption.replace("|", " ").replace("\n", " ")
            "${p.id}|${p.filePath}|$safeCaption|${p.addedAtMillis}|${p.isFavorite}"
        }
        context.galleryDataStore.edit { it[itemsKey] = encoded }
    }

    private fun parseItems(raw: String): List<GalleryPhoto> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) return@mapNotNull null
            GalleryPhoto(
                id = parts[0],
                filePath = parts[1],
                caption = parts[2],
                addedAtMillis = parts[3].toLongOrNull() ?: 0L,
                isFavorite = parts[4].toBooleanStrictOrNull() ?: false
            )
        }
    }

    private fun downscaleIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}
