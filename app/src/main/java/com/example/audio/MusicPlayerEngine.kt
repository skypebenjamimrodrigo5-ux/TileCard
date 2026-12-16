package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaMetadata
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.provider.DocumentsContract
import com.example.service.LauncherNotificationListenerService
import com.example.service.NotificationStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val uri: Uri? = null,
    val synthPresetIndex: Int? = null
)

data class ExternalMediaInfo(
    val appPackage: String,
    val title: String,
    val artist: String,
    val isPlaying: Boolean
)

data class MusicPlayerState(
    val tracks: List<MusicTrack> = defaultBuiltInTracks,
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 180_000L,
    val externalMedia: ExternalMediaInfo? = null,
    val linkedFolderUris: List<String> = emptyList()
) {
    val currentTrack: MusicTrack?
        get() = tracks.getOrNull(currentIndex)
}

val defaultBuiltInTracks = listOf(
    MusicTrack("synth_lofi", "Brisa de Recife", "TileCard Lo-Fi", 180_000L, synthPresetIndex = 0),
    MusicTrack("synth_metro", "Pulso Metro", "TileCard Synth", 180_000L, synthPresetIndex = 1),
    MusicTrack("synth_focus", "Foco Profundo", "TileCard Ambiente", 180_000L, synthPresetIndex = 2)
)

class MusicPlayerEngine(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val prefs = context.getSharedPreferences("tilecard_music_library", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(MusicPlayerState())
    val state: StateFlow<MusicPlayerState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var synthJob: Job? = null
    private var tickerJob: Job? = null
    private var activeController: MediaController? = null

    init {
        loadSavedMusicLibrary()
        startTicker()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                val cur = _state.value
                val mp = mediaPlayer
                if (cur.isPlaying && cur.currentTrack?.uri != null && mp != null) {
                    runCatching {
                        if (mp.isPlaying) {
                            _state.value = cur.copy(
                                positionMs = mp.currentPosition.toLong(),
                                durationMs = mp.duration.toLong().coerceAtLeast(1L)
                            )
                        }
                    }
                } else if (cur.isPlaying && cur.currentTrack?.synthPresetIndex != null) {
                    val nextPos = (cur.positionMs + 500L) % cur.durationMs.coerceAtLeast(180_000L)
                    _state.value = cur.copy(positionMs = nextPos)
                }
                refreshExternalMediaSession()
                delay(500L)
            }
        }
    }

    fun loadSavedMusicLibrary() {
        scope.launch(Dispatchers.IO) {
            val savedTrees = prefs.getStringSet("music_tree_uris", emptySet())?.toList().orEmpty()
            val savedFileUris = prefs.getStringSet("music_file_uris", emptySet())?.toList().orEmpty()

            val discovered = mutableListOf<MusicTrack>()
            val seenIds = HashSet<String>()

            savedTrees.forEach { treeStr ->
                val treeUri = runCatching { Uri.parse(treeStr) }.getOrNull() ?: return@forEach
                val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
                    ?: return@forEach
                scanTreeAudio(
                    treeUri = treeUri,
                    documentId = rootDocId,
                    depth = 0,
                    maxDepth = 2,
                    maxItems = 180,
                    seenIds = seenIds,
                    out = discovered
                )
            }

            savedFileUris.forEachIndexed { idx, uriStr ->
                if (seenIds.add(uriStr)) {
                    val uri = runCatching { Uri.parse(uriStr) }.getOrNull() ?: return@forEachIndexed
                    discovered.add(extractTrackFromUri(uri, idx, fastOnly = false))
                }
            }

            val allTracks = discovered + defaultBuiltInTracks
            _state.value = _state.value.copy(
                tracks = allTracks,
                linkedFolderUris = savedTrees,
                currentIndex = _state.value.currentIndex.coerceIn(0, (allTracks.size - 1).coerceAtLeast(0))
            )
        }
    }

    fun connectMusicFolder(treeUri: Uri) {
        scope.launch(Dispatchers.IO) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val current = prefs.getStringSet("music_tree_uris", emptySet())?.toMutableSet() ?: mutableSetOf()
            current.add(treeUri.toString())
            prefs.edit().putStringSet("music_tree_uris", current).apply()
            loadSavedMusicLibrary()
        }
    }

    fun disconnectMusicFolder(treeUriStr: String) {
        scope.launch(Dispatchers.IO) {
            val current = prefs.getStringSet("music_tree_uris", emptySet())?.toMutableSet() ?: mutableSetOf()
            current.remove(treeUriStr)
            prefs.edit().putStringSet("music_tree_uris", current).apply()
            loadSavedMusicLibrary()
        }
    }

    private fun scanTreeAudio(
        treeUri: Uri,
        documentId: String,
        depth: Int,
        maxDepth: Int,
        maxItems: Int,
        seenIds: MutableSet<String>,
        out: MutableList<MusicTrack>
    ) {
        if (out.size >= maxItems) return
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)

                val subDirs = mutableListOf<String>()
                while (cursor.moveToNext() && out.size < maxItems) {
                    val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else "Música"
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else ""

                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        if (depth < maxDepth && !name.startsWith(".")) {
                            subDirs.add(docId)
                        }
                    } else if (mime.startsWith("audio/") || isLikelyAudioFilename(name)) {
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        val docIdKey = docUri.toString()
                        if (seenIds.add(docIdKey)) {
                            val cleanName = name.substringBeforeLast('.').ifBlank { "Faixa local" }
                            // Fast metadata extraction on first 24 tracks so big folders open instantly
                            val track = if (out.size < 24) {
                                extractTrackFromUri(docUri, out.size, fastOnly = false, fallbackTitle = cleanName)
                            } else {
                                MusicTrack(
                                    id = docIdKey,
                                    title = cleanName,
                                    artist = "Pasta conectada",
                                    durationMs = 180_000L,
                                    uri = docUri
                                )
                            }
                            out.add(track)
                        }
                    }
                }
                subDirs.forEach { subId ->
                    if (out.size < maxItems) {
                        scanTreeAudio(treeUri, subId, depth + 1, maxDepth, maxItems, seenIds, out)
                    }
                }
            }
        }
    }

    private fun isLikelyAudioFilename(name: String): Boolean {
        val lower = name.lowercase()
        return lower.endsWith(".mp3") || lower.endsWith(".m4a") || lower.endsWith(".aac") ||
            lower.endsWith(".ogg") || lower.endsWith(".wav") || lower.endsWith(".flac")
    }

    private fun extractTrackFromUri(
        uri: Uri,
        idx: Int,
        fastOnly: Boolean,
        fallbackTitle: String? = null
    ): MusicTrack {
        var title = fallbackTitle
            ?: uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
            ?: "Faixa ${idx + 1}"
        var artist = "Biblioteca Local"
        var duration = 180_000L
        if (!fastOnly) {
            val retriever = MediaMetadataRetriever()
            runCatching {
                retriever.setDataSource(context, uri)
                title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?.takeIf { it.isNotBlank() } ?: title
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                    ?.takeIf { it.isNotBlank() } ?: artist
                duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: duration
            }
            runCatching { retriever.release() }
        }
        return MusicTrack(
            id = uri.toString(),
            title = title,
            artist = artist,
            durationMs = duration,
            uri = uri
        )
    }

    fun refreshExternalMediaSession() {
        if (!NotificationStore.isNotificationAccessEnabled(context)) {
            if (_state.value.externalMedia != null) {
                _state.value = _state.value.copy(externalMedia = null)
            }
            activeController = null
            return
        }
        runCatching {
            val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val comp = ComponentName(context, LauncherNotificationListenerService::class.java)
            val controllers = msm.getActiveSessions(comp)
            val ctrl = controllers.firstOrNull { it.packageName != context.packageName }
            activeController = ctrl
            if (ctrl != null) {
                val meta = ctrl.metadata
                val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Mídia em reprodução"
                val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ctrl.packageName
                val playing = ctrl.playbackState?.state == PlaybackState.STATE_PLAYING
                _state.value = _state.value.copy(
                    externalMedia = ExternalMediaInfo(ctrl.packageName, title, artist, playing)
                )
            } else if (_state.value.externalMedia != null) {
                _state.value = _state.value.copy(externalMedia = null)
            }
        }
    }

    fun toggleExternalPlayPause() {
        val ctrl = activeController ?: return
        val playing = ctrl.playbackState?.state == PlaybackState.STATE_PLAYING
        if (playing) ctrl.transportControls.pause() else ctrl.transportControls.play()
        refreshExternalMediaSession()
    }

    fun externalNext() {
        activeController?.transportControls?.skipToNext()
        refreshExternalMediaSession()
    }

    fun externalPrevious() {
        activeController?.transportControls?.skipToPrevious()
        refreshExternalMediaSession()
    }

    fun addLocalUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        scope.launch(Dispatchers.IO) {
            val savedFileUris = prefs.getStringSet("music_file_uris", emptySet())?.toMutableSet() ?: mutableSetOf()
            val added = uris.mapIndexed { idx, uri ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                savedFileUris.add(uri.toString())
                extractTrackFromUri(uri, idx, fastOnly = false)
            }
            prefs.edit().putStringSet("music_file_uris", savedFileUris).apply()

            val currentList = _state.value.tracks
            val existingIds = currentList.map { it.id }.toSet()
            val newTracks = added.filterNot { existingIds.contains(it.id) }
            val merged = newTracks + currentList
            _state.value = _state.value.copy(tracks = merged)
            if (newTracks.isNotEmpty()) {
                playTrackAt(0)
            }
        }
    }

    fun playTrackAt(index: Int) {
        val tracks = _state.value.tracks
        val target = tracks.getOrNull(index) ?: return
        stopInternalPlayers()
        _state.value = _state.value.copy(
            currentIndex = index,
            isPlaying = true,
            positionMs = 0L,
            durationMs = target.durationMs.coerceAtLeast(1L)
        )

        if (target.uri != null) {
            runCatching {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setDataSource(context, target.uri)
                    setOnCompletionListener { next() }
                    prepare()
                    start()
                }
                mediaPlayer = mp
                _state.value = _state.value.copy(durationMs = mp.duration.toLong().coerceAtLeast(1L))
            }.onFailure {
                _state.value = _state.value.copy(isPlaying = false)
            }
        } else {
            startSynthLoop(target.synthPresetIndex ?: 0)
        }
    }

    fun togglePlayPause() {
        val cur = _state.value
        val track = cur.currentTrack ?: return
        if (cur.isPlaying) {
            if (track.uri != null) {
                runCatching { mediaPlayer?.pause() }
            } else {
                synthJob?.cancel()
            }
            _state.value = cur.copy(isPlaying = false)
        } else {
            if (track.uri != null) {
                val mp = mediaPlayer
                if (mp != null) {
                    runCatching { mp.start() }
                    _state.value = cur.copy(isPlaying = true)
                } else {
                    playTrackAt(cur.currentIndex)
                }
            } else {
                _state.value = cur.copy(isPlaying = true)
                startSynthLoop(track.synthPresetIndex ?: 0)
            }
        }
    }

    fun next() {
        val tracks = _state.value.tracks
        if (tracks.isEmpty()) return
        val nextIdx = (_state.value.currentIndex + 1) % tracks.size
        playTrackAt(nextIdx)
    }

    fun previous() {
        val tracks = _state.value.tracks
        if (tracks.isEmpty()) return
        val prevIdx = if (_state.value.currentIndex - 1 < 0) tracks.lastIndex else _state.value.currentIndex - 1
        playTrackAt(prevIdx)
    }

    fun seekTo(ms: Long) {
        val mp = mediaPlayer
        if (_state.value.currentTrack?.uri != null && mp != null) {
            runCatching { mp.seekTo(ms.toInt()) }
        }
        _state.value = _state.value.copy(positionMs = ms)
    }

    private fun startSynthLoop(preset: Int) {
        synthJob?.cancel()
        synthJob = scope.launch(Dispatchers.Default) {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            runCatching { track.play() }
            val chunk = ShortArray(1024)
            var sampleIndex = 0L

            val chordProgressions = when (preset) {
                0 -> listOf(
                    doubleArrayOf(220.0, 277.18, 329.63, 415.30),
                    doubleArrayOf(196.0, 246.94, 293.66, 369.99),
                    doubleArrayOf(174.61, 220.0, 261.63, 329.63),
                    doubleArrayOf(164.81, 207.65, 246.94, 329.63)
                )
                1 -> listOf(
                    doubleArrayOf(261.63, 329.63, 392.00, 523.25),
                    doubleArrayOf(246.94, 293.66, 392.00, 493.88),
                    doubleArrayOf(220.00, 261.63, 329.63, 440.00),
                    doubleArrayOf(196.00, 246.94, 349.23, 392.00)
                )
                else -> listOf(
                    doubleArrayOf(146.83, 220.00, 293.66, 349.23),
                    doubleArrayOf(130.81, 196.00, 261.63, 329.63)
                )
            }

            try {
                while (isActive) {
                    val barSamples = sampleRate * 2
                    for (i in chunk.indices) {
                        val t = sampleIndex.toDouble() / sampleRate
                        val chordIdx = ((sampleIndex / barSamples) % chordProgressions.size).toInt()
                        val notes = chordProgressions[chordIdx]
                        val envPhase = (sampleIndex % barSamples).toDouble() / barSamples
                        val envelope = sin(envPhase * PI).coerceIn(0.0, 1.0)

                        var sum = 0.0
                        if (preset == 1) {
                            val arpStep = ((sampleIndex / (sampleRate / 4)) % notes.size).toInt()
                            sum += 0.5 * sin(2.0 * PI * notes[arpStep] * t)
                            sum += 0.25 * sin(2.0 * PI * notes[0] * 0.5 * t)
                        } else {
                            notes.forEach { freq ->
                                sum += sin(2.0 * PI * freq * t) * 0.22
                            }
                        }
                        val sample = (sum * envelope * 4800.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        chunk[i] = sample.toShort()
                        sampleIndex++
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun stopInternalPlayers() {
        synthJob?.cancel()
        synthJob = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        tickerJob?.cancel()
        stopInternalPlayers()
    }
}
