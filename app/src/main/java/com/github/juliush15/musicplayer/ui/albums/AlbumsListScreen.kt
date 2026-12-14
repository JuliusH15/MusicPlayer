package com.github.juliush15.musicplayer.ui.albums

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.github.juliush15.musicplayer.R
import com.github.juliush15.musicplayer.model.AlbumFile
import com.github.juliush15.musicplayer.model.SongFile
import com.github.juliush15.musicplayer.ui.songs.ErrorScreen
import com.github.juliush15.musicplayer.ui.songs.LoadingScreen
import com.github.juliush15.musicplayer.ui.songs.SongsList
import com.github.juliush15.musicplayer.ui.songs.SongsUiState
import com.github.juliush15.musicplayer.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.launch
import kotlin.Long

@Composable
fun AlbumsListScreen(
    viewModel: AlbumsViewModel,
    onAlbumClick: (AlbumFile) -> Unit,
    hasStoragePermission: Boolean,
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LaunchedEffect(hasStoragePermission) {
        viewModel.getListOfAlbums()
    }

    val albumsUiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = albumsUiState) {
        is AlbumsUiState.Loading -> LoadingScreen(modifier = modifier.fillMaxSize())
        is AlbumsUiState.Error -> ErrorScreen(modifier = modifier.fillMaxSize())
        is AlbumsUiState.Success -> AlbumsList(albums = state.albums, onAlbumClick = onAlbumClick,
            gridState = gridState, modifier = modifier.fillMaxWidth(), contentPadding = contentPadding)
    }
}

@Composable
private fun AlbumListItem(
    albumFile: AlbumFile,
    onItemClick: (AlbumFile) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        elevation = CardDefaults.cardElevation(),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent),
        modifier = modifier,
        shape = RectangleShape,
        onClick = { onItemClick(albumFile) }
    ) {
        Column() {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(albumFile.albumArt)
                    .crossfade(true) // Smooth fade-in animation when loaded
                    .build(),
                contentDescription = "Album Art",
                contentScale = ContentScale.Crop, // Fills the bounds completely
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp)),
                // 💡 Optional: Add a local placeholder image while loading or if it fails
                placeholder = painterResource(R.drawable.ic_default_album_art),
                error = painterResource(R.drawable.ic_default_album_art)
            )
            Text(
                text = albumFile.title,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Start,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.Start) {
                Text(
                    text = albumFile.artist + " | ",
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = albumFile.numberOfSongs.toString() + " songs",
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        }

    }
}

@Composable
fun AlbumsList(
    albums: List<AlbumFile>?,
    onAlbumClick: (AlbumFile) -> Unit,
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val alphabet = remember { listOf('#') + ('A'..'Z').toList() }

    // Map each starting character ('#' or 'A'..'Z') to the first album index in the sorted list
    val letterToIndex = remember(albums) {
        buildMap<Char, Int> {
            albums?.forEachIndexed { index, album ->
                val firstChar = album.title.trimStart().firstOrNull()?.uppercaseChar()
                val key = if (firstChar != null && firstChar in 'A'..'Z') firstChar else '#'
                putIfAbsent(key, index)
            }
        }
    }

    val coroutineScope = rememberCoroutineScope()
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                state = gridState,
                columns = GridCells.Adaptive(160.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = contentPadding,
            ) {
                if (albums != null) {
                    items(items = albums, key = { album -> album.id }) { album ->
                        AlbumListItem(
                            albumFile = album,
                            onItemClick = onAlbumClick
                        )
                    }
                }
            }

            if (!albums.isNullOrEmpty()) {
                AlphabetScroller(
                    alphabet = alphabet,
                    availableLetters = letterToIndex.keys,
                    activeLetter = activeLetter,
                    onLetterSelected = { letter ->
                        activeLetter = letter
                        letterToIndex[letter]?.let { targetIndex ->
                            coroutineScope.launch {
                                gridState.scrollToItem(targetIndex)
                            }
                        }
                    },
                    onDragEnd = { activeLetter = null }
                )
            }
        }

        // Floating letter indicator while dragging
        activeLetter?.let { letter ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                        shape = CircleShape
                    )
            ) {
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun AlphabetScroller(
    alphabet: List<Char>,
    availableLetters: Set<Char>,
    activeLetter: Char?,
    onLetterSelected: (Char) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    var barHeightPx by remember { mutableIntStateOf(0) }

    fun letterAtOffset(y: Float): Char? {
        if (barHeightPx <= 0 || alphabet.isEmpty()) return null
        val fraction = (y / barHeightPx).coerceIn(0f, 0.9999f)
        val index = (fraction * alphabet.size).toInt().coerceIn(0, alphabet.lastIndex)
        return alphabet[index]
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
        modifier = modifier
            .fillMaxHeight()
            .width(24.dp)
            .padding(vertical = 8.dp)
            .onSizeChanged { barHeightPx = it.height }
            .pointerInput(alphabet) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    letterAtOffset(down.position.y)?.let(onLetterSelected)

                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.pressed) {
                            change.consume()
                            letterAtOffset(change.position.y)?.let(onLetterSelected)
                        }
                    } while (change.pressed)

                    onDragEnd()
                }
            }
    ) {
        alphabet.forEach { letter ->
            val isAvailable = letter in availableLetters
            val isActive = letter == activeLetter
            Text(
                text = letter.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isAvailable -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AlbumListItemPreview() {
    MusicPlayerTheme(darkTheme = true) {
        Surface() {
            val context = LocalContext.current

            // 💡 Constructs a valid Uri pointing to an image file in your res/drawable folder
            val localImageUri = Uri.parse(
                "android.resource://${context.packageName}/${R.drawable.ic_default_album_art}"
            )

            val mockAlbum = AlbumFile(
                id = 1,
                albumId = 1,
                title = "White Pony",
                artist = "Deftones",
                numberOfSongs = 13,
                yearReleased = 2000,
                albumArt = localImageUri
            )

            AlbumListItem(
                albumFile = mockAlbum,
                onItemClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AlbumListPreview() {
    MusicPlayerTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            val context = LocalContext.current

            // 💡 Constructs a valid Uri pointing to an image file in your res/drawable folder
            val localImageUri = Uri.parse(
                "android.resource://${context.packageName}/${R.drawable.ic_default_album_art}"
            )

            val mockAlbum1 = AlbumFile(
                id = 1,
                albumId = 1,
                title = "White Pony",
                artist = "Deftones",
                numberOfSongs = 13,
                yearReleased = 2000,
                albumArt = localImageUri
            )

            val mockAlbum2 = AlbumFile(
                id = 2,
                albumId = 2,
                title = "Food & Liqour",
                artist = "Lupe Fiasco",
                numberOfSongs = 16,
                yearReleased = 2006,
                albumArt = localImageUri
            )

            val mockAlbum3 = AlbumFile(
                id = 3,
                albumId = 3,
                title = "Mood Muzik 2",
                artist = "Joe Budden",
                numberOfSongs = 20,
                yearReleased = 2006,
                albumArt = localImageUri
            )

            val mockAlbum4 = AlbumFile(
                id = 4,
                albumId = 4,
                title = "The Great Debater",
                artist = "Skyzoo",
                numberOfSongs = 20,
                yearReleased = 2011,
                albumArt = localImageUri
            )

            val albums: List<AlbumFile> = listOf(mockAlbum1, mockAlbum2, mockAlbum3, mockAlbum4)

            AlbumsList(
                albums = albums,
                onAlbumClick = {},
                gridState = rememberLazyGridState()
            )
        }
    }
}