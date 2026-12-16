package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.DocumentsContract
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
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
    val filePath: String? = null,
    val contentUri: String? = null,
    val caption: String,
    val addedAtMillis: Long,
    val isFavorite: Boolean,
    val isFromFolder: Boolean = false
)

class GalleryRepository(private val context: Context) {

    private val itemsKey = stringPreferencesKey("gallery_items_raw")
    private val folderTreesKey = stringPreferencesKey("gallery_folder_trees")
    private val favIdsKey = stringPreferencesKey("gallery_fav_ids")
    private val hiddenIdsKey = stringPreferencesKey("gallery_hidden_ids")

    private val galleryDir: File by lazy {
        File(context.filesDir, "tilecard_gallery").apply { mkdirs() }
    }

    private val folderPhotosState = MutableStateFlow<List<GalleryPhoto>>(emptyList())

    val linkedFoldersFlow: Flow<List<String>> = context.galleryDataStore.data.map { prefs ->
        prefs[folderTreesKey]
            ?.lines()
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }

    val photosFlow: Flow<List<GalleryPhoto>> = combine(
        context.galleryDataStore.data,
        folderPhotosState
    ) { prefs, folderPhotos ->
        val favIds = prefs[favIdsKey]?.lines()?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
        val hiddenIds = prefs[hiddenIdsKey]?.lines()?.filter { it.isNotBlank() }?.toSet() ?: emptySet()

        val imported = parseItems(prefs[itemsKey].orEmpty())
            .filter { p -> p.filePath != null && File(p.filePath).exists() && !hiddenIds.contains(p.id) }
            .map { p -> p.copy(isFavorite = p.isFavorite || favIds.contains(p.id)) }

        val linked = folderPhotos
            .filterNot { hiddenIds.contains(it.id) }
            .map { p -> p.copy(isFavorite = favIds.contains(p.id)) }

        (linked + imported).sortedByDescending { it.addedAtMillis }
    }

    suspend fun connectPhotoFolder(treeUri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val uriStr = treeUri.toString()
        context.galleryDataStore.edit { prefs ->
            val current = prefs[folderTreesKey]?.lines()?.filter { it.isNotBlank() } ?: emptyList()
            if (!current.contains(uriStr)) {
                prefs[folderTreesKey] = (current + uriStr).joinToString("\n")
            }
        }
        refreshLinkedFolders()
    }

    suspend fun disconnectPhotoFolder(treeUriStr: String) = withContext(Dispatchers.IO) {
        context.galleryDataStore.edit { prefs ->
            val current = prefs[folderTreesKey]?.lines()?.filter { it.isNotBlank() && it != treeUriStr } ?: emptyList()
            prefs[folderTreesKey] = current.joinToString("\n")
        }
        refreshLinkedFolders()
    }

    suspend fun refreshLinkedFolders(): Int = withContext(Dispatchers.IO) {
        val trees = context.galleryDataStore.data.first()[folderTreesKey]
            ?.lines()
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        if (trees.isEmpty()) {
            folderPhotosState.value = emptyList()
            return@withContext 0
        }

        val collected = mutableListOf<GalleryPhoto>()
        val seenUris = HashSet<String>()

        trees.forEach { treeStr ->
            val treeUri = runCatching { Uri.parse(treeStr) }.getOrNull() ?: return@forEach
            val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
                ?: return@forEach
            scanTreeImages(
                treeUri = treeUri,
                documentId = rootDocId,
                depth = 0,
                maxDepth = 2,
                maxItems = 250,
                seenUris = seenUris,
                out = collected
            )
        }

        folderPhotosState.value = collected.sortedByDescending { it.addedAtMillis }
        collected.size
    }

    private fun scanTreeImages(
        treeUri: Uri,
        documentId: String,
        depth: Int,
        maxDepth: Int,
        maxItems: Int,
        seenUris: MutableSet<String>,
        out: MutableList<GalleryPhoto>
    ) {
        if (out.size >= maxItems) return
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )
        runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                val subDirs = mutableListOf<String>()
                while (cursor.moveToNext() && out.size < maxItems) {
                    val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else "Foto"
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else ""
                    val lastMod = if (modIdx >= 0) cursor.getLong(modIdx) else 0L

                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        if (depth < maxDepth && !name.startsWith(".")) {
                            subDirs.add(docId)
                        }
                    } else if (mime.startsWith("image/")) {
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        val docUriStr = docUri.toString()
                        if (seenUris.add(docUriStr)) {
                            out.add(
                                GalleryPhoto(
                                    id = "tree_${docUriStr.hashCode().toUInt()}",
                                    filePath = null,
                                    contentUri = docUriStr,
                                    caption = name.ifBlank { "Foto" },
                                    addedAtMillis = if (lastMod > 0L) lastMod else System.currentTimeMillis(),
                                    isFavorite = false,
                                    isFromFolder = true
                                )
                            )
                        }
                    }
                }
                subDirs.forEach { subId ->
                    if (out.size < maxItems) {
                        scanTreeImages(treeUri, subId, depth + 1, maxDepth, maxItems, seenUris, out)
                    }
                }
            }
        }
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
                                contentUri = null,
                                caption = "Foto ${current.size + 1}",
                                addedAtMillis = System.currentTimeMillis(),
                                isFavorite = false,
                                isFromFolder = false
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
        context.galleryDataStore.edit { prefs ->
            val currentFavs = prefs[favIdsKey]?.lines()?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            if (currentFavs.contains(photoId)) {
                currentFavs.remove(photoId)
            } else {
                currentFavs.add(photoId)
            }
            prefs[favIdsKey] = currentFavs.joinToString("\n")

            val items = parseItems(prefs[itemsKey].orEmpty())
            if (items.any { it.id == photoId }) {
                val updated = items.map {
                    if (it.id == photoId) it.copy(isFavorite = currentFavs.contains(photoId)) else it
                }
                prefs[itemsKey] = encodeItems(updated)
            }
        }
    }

    suspend fun deletePhoto(photoId: String) {
        context.galleryDataStore.edit { prefs ->
            val current = parseItems(prefs[itemsKey].orEmpty())
            val target = current.firstOrNull { it.id == photoId }
            if (target != null) {
                target.filePath?.let { path -> runCatching { File(path).delete() } }
                prefs[itemsKey] = encodeItems(current.filterNot { it.id == photoId })
            } else {
                // Hide folder photo from view without deleting user's real file on disk
                val hidden = prefs[hiddenIdsKey]?.lines()?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
                hidden.add(photoId)
                prefs[hiddenIdsKey] = hidden.joinToString("\n")
            }
        }
    }

    private suspend fun saveItems(items: List<GalleryPhoto>) {
        context.galleryDataStore.edit { it[itemsKey] = encodeItems(items) }
    }

    private fun encodeItems(items: List<GalleryPhoto>): String =
        items.joinToString("\n") { p ->
            val safeCaption = p.caption.replace("|", " ").replace("\n", " ")
            "${p.id}|${p.filePath.orEmpty()}|$safeCaption|${p.addedAtMillis}|${p.isFavorite}"
        }

    private fun parseItems(raw: String): List<GalleryPhoto> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) return@mapNotNull null
            GalleryPhoto(
                id = parts[0],
                filePath = parts[1].takeIf { it.isNotBlank() },
                contentUri = null,
                caption = parts[2],
                addedAtMillis = parts[3].toLongOrNull() ?: 0L,
                isFavorite = parts[4].toBooleanStrictOrNull() ?: false,
                isFromFolder = false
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
