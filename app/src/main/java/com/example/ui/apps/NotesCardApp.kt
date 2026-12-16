package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.LauncherDatabase
import com.example.data.LocalNoteEntity
import com.example.data.OfflineNotesRepository
import com.example.model.resolveTileColors
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.LocalLauncherDisplayFont
import com.example.ui.theme.NotesAmberEnd
import com.example.ui.theme.NotesAmberStart
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

sealed interface NotesUiState {
    data object Loading : NotesUiState
    data class Success(val notes: List<LocalNoteEntity>) : NotesUiState
    data class Error(val message: String) : NotesUiState
}

class NotesViewModel(
    private val repository: OfflineNotesRepository
) : ViewModel() {

    val notesState: StateFlow<NotesUiState> = repository.observeNotes()
        .map<List<LocalNoteEntity>, NotesUiState> { NotesUiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(NotesUiState.Error(error.localizedMessage ?: "Erro ao carregar suas notas"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = NotesUiState.Loading
        )

    fun saveNote(
        existingId: Long?,
        title: String,
        body: String,
        paletteId: String,
        pinned: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val res = if (existingId == null || existingId <= 0L) {
                repository.addNote(title, body, paletteId, pinned)
            } else {
                repository.updateNote(existingId, title, body, paletteId, pinned)
            }
            onResult(res)
        }
    }

    fun deleteNote(noteId: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.deleteNote(noteId))
        }
    }
}

@Composable
fun NotesCardApp(onBack: () -> Unit) {
    BackHandler { onBack() }

    val notesVm: NotesViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dao = LauncherDatabase.getInstance(app).localNoteDao()
                NotesViewModel(OfflineNotesRepository(dao))
            }
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NotesAmberStart, NotesAmberEnd, Color(0xFF581C0C))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("notes_app_screen")
    ) {
        NotesOfflineContent(
            viewModel = notesVm,
            onBack = onBack
        )
    }
}

@Composable
private fun NotesOfflineContent(
    viewModel: NotesViewModel,
    onBack: () -> Unit
) {
    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val state by viewModel.notesState.collectAsStateWithLifecycle()
    var editingNote by remember { mutableStateOf<LocalNoteEntity?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var actionFeedback by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("notes_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
                Column {
                    Text(
                        text = "notas",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Salvas localmente neste aparelho",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            IconButton(
                onClick = { isCreatingNew = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
                    .testTag("notes_add_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Nova nota", tint = Color.White)
            }
        }

        if (actionFeedback != null) {
            Text(
                text = actionFeedback!!,
                fontFamily = accentFont,
                fontSize = 12.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp)
            )
        }

        when (val ui = state) {
            NotesUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
            is NotesUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ui.message,
                        fontFamily = accentFont,
                        color = Color.White
                    )
                }
            }
            is NotesUiState.Success -> {
                val notes = ui.notes
                if (notes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "Nenhuma nota ainda",
                                fontFamily = displayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Crie lembretes rápidos e anotações com acesso imediato offline.",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Button(
                                onClick = { isCreatingNew = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = NotesAmberEnd
                                ),
                                modifier = Modifier.testTag("notes_first_create_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Escrever primeira nota", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    val density = LocalDensity.current
                    val pagerState = rememberPagerState(pageCount = { notes.size.coerceAtMost(8) })
                    Text(
                        text = "cartões recentes",
                        fontFamily = accentFont,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp)
                    )
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 22.dp),
                        pageSpacing = 14.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) { idx ->
                        val note = notes[idx]
                        val offset = (pagerState.currentPage - idx) + pagerState.currentPageOffsetFraction
                        val (c1, c2) = resolveTileColors(note.paletteId)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    rotationY = offset * -18f
                                    scaleY = 1f - (abs(offset) * 0.06f).coerceAtMost(0.12f)
                                    cameraDistance = 14f * density.density
                                }
                                .clip(RoundedCornerShape(24.dp))
                                .background(Brush.linearGradient(listOf(c1, c2)))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                                .clickable { editingNote = note }
                                .padding(18.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = note.title.ifBlank { "Sem título" },
                                        fontFamily = displayFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (note.pinned) {
                                        Icon(
                                            imageVector = Icons.Rounded.PushPin,
                                            contentDescription = "Fixada",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = note.body.ifBlank { "Toque para editar" },
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatNoteDate(note.updatedAt),
                                    fontFamily = accentFont,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notes, key = { it.id }) { note ->
                            val (c1, c2) = resolveTileColors(note.paletteId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.Black.copy(alpha = 0.22f))
                                    .clickable { editingNote = note }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(c1, c2)))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.title.ifBlank { "Nota" },
                                        fontFamily = displayFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (note.body.isNotBlank()) {
                                        Text(
                                            text = note.body,
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.8f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (note.pinned) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = "Fixada",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isCreatingNew || editingNote != null) {
        NoteEditorDialog(
            initialNote = editingNote,
            onDismiss = {
                isCreatingNew = false
                editingNote = null
            },
            onSave = { title, body, paletteId, pinned ->
                viewModel.saveNote(editingNote?.id, title, body, paletteId, pinned) { res ->
                    res.onSuccess {
                        actionFeedback = null
                        isCreatingNew = false
                        editingNote = null
                    }.onFailure { err ->
                        actionFeedback = err.localizedMessage ?: "Não foi possível salvar a nota"
                    }
                }
            },
            onDelete = editingNote?.let { target ->
                {
                    viewModel.deleteNote(target.id) { res ->
                        res.onSuccess {
                            actionFeedback = null
                            editingNote = null
                        }.onFailure { err ->
                            actionFeedback = err.localizedMessage ?: "Erro ao excluir"
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    initialNote: LocalNoteEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, body: String, paletteId: String, pinned: Boolean) -> Unit,
    onDelete: (() -> Unit)?
) {
    val accentFont = LocalLauncherAccentFont.current
    var title by remember(initialNote) { mutableStateOf(initialNote?.title.orEmpty()) }
    var body by remember(initialNote) { mutableStateOf(initialNote?.body.orEmpty()) }
    var paletteId by remember(initialNote) { mutableStateOf(initialNote?.paletteId ?: "notes") }
    var pinned by remember(initialNote) { mutableStateOf(initialNote?.pinned ?: false) }
    var isSaving by remember { mutableStateOf(false) }

    val colorChoices = listOf("notes", "orange", "pink", "teal", "indigo", "blue", "crimson")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF191C24)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialNote == null) "nova nota" else "editar nota",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Row {
                        IconButton(onClick = { pinned = !pinned }) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Fixar nota",
                                tint = if (pinned) NotesAmberStart else Color.White.copy(alpha = 0.45f)
                            )
                        }
                        if (onDelete != null) {
                            IconButton(onClick = onDelete) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Excluir nota",
                                    tint = Color(0xFFF87171)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Fechar", tint = Color.White)
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Título") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NotesAmberStart,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        focusedLabelColor = NotesAmberStart,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input")
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { if (it.length <= 4000) body = it },
                    label = { Text("Escreva sua anotação...") },
                    minLines = 4,
                    maxLines = 8,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NotesAmberStart,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        focusedLabelColor = NotesAmberStart,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_body_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    colorChoices.forEach { pid ->
                        val (c1, c2) = resolveTileColors(pid)
                        val selected = paletteId == pid
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(c1, c2)))
                                .then(
                                    if (selected) Modifier.border(2.5.dp, Color.White, CircleShape)
                                    else Modifier
                                )
                                .clickable { paletteId = pid }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar", color = Color.White)
                    }
                    Button(
                        enabled = !isSaving && (title.isNotBlank() || body.isNotBlank()),
                        onClick = {
                            isSaving = true
                            onSave(title, body, paletteId, pinned)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NotesAmberStart,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("note_save_btn")
                    ) {
                        Text("Salvar", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun formatNoteDate(timestampMillis: Long): String {
    val fmt = SimpleDateFormat("dd/MM • HH:mm", Locale("pt", "BR"))
    return fmt.format(Date(timestampMillis))
}
