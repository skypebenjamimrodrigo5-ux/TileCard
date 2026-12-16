package com.example.ui.apps

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GalleryPhoto
import com.example.ui.theme.GalleryRoseEnd
import com.example.ui.theme.GalleryRoseStart
import com.example.ui.theme.LocalLauncherAccentFont
import com.example.ui.theme.LocalLauncherDisplayFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun GalleryCardApp(
    photos: List<GalleryPhoto>,
    linkedFolders: List<String>,
    onConnectPhotoFolder: (Uri) -> Unit,
    onDisconnectPhotoFolder: (String) -> Unit,
    onRefreshFolders: () -> Unit,
    onImportUris: (List<Uri>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val accentFont = LocalLauncherAccentFont.current
    val displayFont = LocalLauncherDisplayFont.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val pagerState = rememberPagerState(pageCount = { 2 })
    val tabs = listOf("todas", "favoritas")

    var viewerStartIndex by remember { mutableStateOf<Int?>(null) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            onConnectPhotoFolder(treeUri)
        }
    }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onImportUris(uris)
        }
    }

    fun launchPicker() {
        photoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(Unit) {
        onRefreshFolders()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GalleryRoseStart, GalleryRoseEnd, Color(0xFF23113A))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("gallery_app_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("gallery_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }
                    Text(
                        text = "galeria",
                        fontFamily = accentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (linkedFolders.isNotEmpty()) {
                        IconButton(onClick = onRefreshFolders) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Atualizar pastas", tint = Color.White)
                        }
                    }
                    IconButton(
                        onClick = { folderPicker.launch(null) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .testTag("gallery_connect_folder_btn")
                    ) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Conectar pasta do celular", tint = Color.White)
                    }
                    Button(
                        onClick = { launchPicker() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = GalleryRoseEnd
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("gallery_add_photos_btn")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Fotos", fontFamily = accentFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            if (linkedFolders.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    linkedFolders.take(2).forEach { folderUri ->
                        val label = Uri.decode(folderUri).substringAfterLast(':').substringAfterLast('/').ifBlank { "Pasta" }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.24f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Text(label, fontFamily = accentFont, fontSize = 11.sp, color = Color.White)
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Desconectar pasta",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onDisconnectPhotoFolder(folderUri) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.2f))
                            .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontFamily = accentFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) GalleryRoseEnd else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                pageSpacing = 14.dp,
                modifier = Modifier.weight(1f)
            ) { page ->
                val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val list = if (page == 0) photos else photos.filter { it.isFavorite }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 18.dp)
                        .graphicsLayer {
                            rotationY = offset * -20f
                            scaleY = 1f - (abs(offset) * 0.06f).coerceAtMost(0.1f)
                            cameraDistance = 16f * density.density
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(28.dp))
                        .padding(16.dp)
                ) {
                    if (list.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (page == 0) "Conecte suas fotos" else "Nenhuma foto favorita",
                                fontFamily = displayFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (page == 0) {
                                    "Escolha uma pasta (como DCIM ou Imagens) uma única vez para ver suas fotos automaticamente."
                                } else {
                                    "Toque no coração em qualquer foto para destacá-la aqui."
                                },
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                            if (page == 0) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { folderPicker.launch(null) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = GalleryRoseEnd
                                    )
                                ) {
                                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Conectar pasta do celular", fontFamily = accentFont, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { launchPicker() },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Escolher fotos avulsas", fontFamily = accentFont)
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(list, key = { _, p -> p.id }) { _, photo ->
                                GalleryPhotoThumbnailCard(
                                    photo = photo,
                                    onClick = {
                                        val globalIdx = photos.indexOfFirst { it.id == photo.id }.coerceAtLeast(0)
                                        viewerStartIndex = globalIdx
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    viewerStartIndex?.let { startIdx ->
        if (photos.isNotEmpty()) {
            FullPhotoPagerDialog(
                photos = photos,
                initialIndex = startIdx.coerceIn(0, photos.lastIndex),
                onToggleFavorite = onToggleFavorite,
                onDeletePhoto = { id ->
                    onDeletePhoto(id)
                    if (photos.size <= 1) viewerStartIndex = null
                },
                onDismiss = { viewerStartIndex = null }
            )
        }
    }
}

@Composable
fun rememberGalleryImageBitmap(photo: GalleryPhoto, targetMaxDim: Int = 520): ImageBitmap? {
    val context = LocalContext.current
    var bmp by remember(photo.id, photo.filePath, photo.contentUri, targetMaxDim) {
        mutableStateOf<ImageBitmap?>(null)
    }
    LaunchedEffect(photo.id, photo.filePath, photo.contentUri, targetMaxDim) {
        bmp = withContext(Dispatchers.IO) {
            runCatching {
                val decoded: Bitmap? = when {
                    photo.filePath != null -> decodeSampledFile(photo.filePath, targetMaxDim)
                    photo.contentUri != null -> decodeSampledUri(context, Uri.parse(photo.contentUri), targetMaxDim)
                    else -> null
                }
                decoded?.asImageBitmap()
            }.getOrNull()
        }
    }
    return bmp
}

private fun decodeSampledFile(path: String, maxDim: Int): Bitmap? {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, opts)
    opts.inSampleSize = computeInSampleSize(opts.outWidth, opts.outHeight, maxDim)
    opts.inJustDecodeBounds = false
    return BitmapFactory.decodeFile(path, opts)
}

private fun decodeSampledUri(context: android.content.Context, uri: Uri, maxDim: Int): Bitmap? {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opts)
    }
    opts.inSampleSize = computeInSampleSize(opts.outWidth, opts.outHeight, maxDim)
    opts.inJustDecodeBounds = false
    return context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opts)
    }
}

private fun computeInSampleSize(w: Int, h: Int, maxDim: Int): Int {
    if (w <= 0 || h <= 0) return 1
    var inSample = 1
    val longest = maxOf(w, h)
    while (longest / inSample > maxDim * 2) {
        inSample *= 2
    }
    return inSample
}

@Composable
private fun GalleryPhotoThumbnailCard(
    photo: GalleryPhoto,
    onClick: () -> Unit
) {
    val bmp = rememberGalleryImageBitmap(photo, targetMaxDim = 420)
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.25f))
            .clickable(onClick = onClick)
            .testTag("gallery_thumb_${photo.id}")
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = photo.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (photo.isFavorite) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = "Favorita",
                tint = Color(0xFFFF4D8D),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(16.dp)
            )
        }
    }
}

@Composable
private fun FullPhotoPagerDialog(
    photos: List<GalleryPhoto>,
    initialIndex: Int,
    onToggleFavorite: (String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { photos.size })
    val accentFont = LocalLauncherAccentFont.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF20B0C10))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val photo = photos[page]
                val bmp = rememberGalleryImageBitmap(photo, targetMaxDim = 1600)
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = photo.caption,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 64.dp)
                        )
                    }
                }
            }

            val current = photos[pagerState.currentPage.coerceIn(0, photos.lastIndex)]
            val dateFmt = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${photos.size} • ${dateFmt.format(Date(current.addedAtMillis))}",
                    fontFamily = accentFont,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fechar foto", tint = Color.White)
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC1E2028))
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onToggleFavorite(current.id) }) {
                    Icon(
                        imageVector = if (current.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favoritar",
                        tint = if (current.isFavorite) Color(0xFFFF4D8D) else Color.White
                    )
                }
                IconButton(onClick = { onDeletePhoto(current.id) }) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Remover foto",
                        tint = Color(0xFFF87171)
                    )
                }
            }
        }
    }
}
