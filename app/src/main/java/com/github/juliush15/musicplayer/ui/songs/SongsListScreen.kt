package com.github.juliush15.musicplayer.ui.songs

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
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
import com.github.juliush15.musicplayer.model.SongFile
import com.github.juliush15.musicplayer.ui.albums.AlphabetScroller
import com.github.juliush15.musicplayer.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.launch


@Composable
fun SongsListScreen(
    viewModel: SongsListViewModel,
    hasStoragePermission: Boolean, // Pass this down from your activity/permission handler
    onSongClick: (List<SongFile>, Int) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    // Only fetch from MediaStore if the user has actually granted permission!
    LaunchedEffect(hasStoragePermission) {
        if (hasStoragePermission) {
            viewModel.getListOfSongs()
        }
    }

    val songsUiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = songsUiState) {
        is SongsUiState.Loading -> LoadingScreen(modifier = modifier.fillMaxSize())
        is SongsUiState.Error -> ErrorScreen(modifier = modifier.fillMaxSize())
        is SongsUiState.Success -> SongsList(songs = state.songs, onSongClick = onSongClick,
            listState = listState, modifier = modifier.fillMaxWidth(), contentPadding = contentPadding)
    }

}


@Composable
private fun SongListItem(
    songFile: SongFile,
    onItemClick: (SongFile) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        elevation = CardDefaults.cardElevation(),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent),
        modifier = modifier,
        shape = RectangleShape,
        onClick = { onItemClick(songFile)}
    ) {
        Row(
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(songFile.albumArt)
                    .crossfade(true) // Smooth fade-in animation when loaded
                    .build(),
                contentDescription = "Album Art",
                contentScale = ContentScale.Crop, // Fills the bounds completely
                modifier = Modifier
                    .size(48.dp)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp)),
                // 💡 Optional: Add a local placeholder image while loading or if it fails
                placeholder = painterResource(R.drawable.ic_default_album_art),
                error = painterResource(R.drawable.ic_default_album_art)
            )

            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = songFile.title,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.Start) {
                    Text(
                        text = songFile.artist + " | ",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = songFile.album,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

            }
        }
    }
}

@Composable
fun SongsList(
    songs: List<SongFile>,
    onSongClick: (List<SongFile>, Int) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val alphabet = remember { listOf('#') + ('A'..'Z').toList() }

    val letterToIndex = remember(songs) {
        buildMap<Char, Int> {
            songs.forEachIndexed { index, song ->
                val firstChar = song.title.trimStart().firstOrNull()?.uppercaseChar()
                val key = if (firstChar != null && firstChar in 'A'..'Z') firstChar else '#'
                putIfAbsent(key, index)
            }
        }
    }

    val coroutineScope = rememberCoroutineScope()
    var activeLetter by remember { mutableStateOf<Char?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(items = songs, key = { _, songFile -> songFile.id }) { index, songFile ->
                    SongListItem(
                        songFile = songFile,
                        onItemClick = { onSongClick(songs, index) }
                    )
                }
            }

            if (songs.isNotEmpty()) {
                AlphabetScroller(
                    alphabet = alphabet,
                    availableLetters = letterToIndex.keys,
                    activeLetter = activeLetter,
                    onLetterSelected = { letter ->
                        activeLetter = letter
                        letterToIndex[letter]?.let { targetIndex ->
                            coroutineScope.launch {
                                listState.scrollToItem(targetIndex)
                            }
                        }
                    },
                    onDragEnd = { activeLetter = null }
                )
            }
        }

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
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.loading),
            style = MaterialTheme.typography.displayMedium
        )
    }
}

@Composable
fun ErrorScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.loading_failed),
            style = MaterialTheme.typography.displayMedium
        )
    }
}


@Preview(showBackground = true)
@Composable
fun SongListItemPreview() {
    MusicPlayerTheme {
        val context = LocalContext.current

        // 💡 Constructs a valid Uri pointing to an image file in your res/drawable folder
        val localImageUri = Uri.parse(
            "android.resource://${context.packageName}/${R.drawable.ic_default_album_art}"
        )

        val mockSong = SongFile(
            title = "Korea",
            artist = "Deftones",
            albumArt = localImageUri,
            id = 1,
            album = "White Pony",
            displayName = "Korea",
            duration = 350,
            trackNumber = 8,
            contentUri = null
        )
        SongListItem(songFile = mockSong, onItemClick = {})
    }
}

@Preview
@Composable
fun SongsListPreview() {
    MusicPlayerTheme() {
        Surface() {

            val context = LocalContext.current

            // 💡 Constructs a valid Uri pointing to an image file in your res/drawable folder
            val localImageUri = Uri.parse(
                "android.resource://${context.packageName}/${R.drawable.ic_default_album_art}"
            )

            val mockSong1 = SongFile(
                title = "Korea",
                artist = "Deftones",
                albumArt = localImageUri,
                id = 1,
                album = "White Pony",
                displayName = "Korea",
                duration = 350,
                trackNumber = 8,
                contentUri = null
            )

            val mockSong2 = SongFile(
                title = "Passenger",
                artist = "Deftones",
                albumArt = localImageUri,
                id = 2,
                album = "White Pony",
                displayName = "Passenger",
                duration = 350,
                trackNumber = 9,
                contentUri = null
            )

            val mockSong3 = SongFile(
                title = "Kick Push",
                artist = "Lupe Fiasco",
                albumArt = localImageUri,
                id = 3,
                album = "Food & Liquor",
                displayName = "Kick Push",
                duration = 350,
                trackNumber = 8,
                contentUri = null
            )

            val songs: List<SongFile> = listOf(mockSong1, mockSong2, mockSong3)

            SongsList(songs = songs, onSongClick = { files, i -> }, listState = rememberLazyListState())
        }
    }
}