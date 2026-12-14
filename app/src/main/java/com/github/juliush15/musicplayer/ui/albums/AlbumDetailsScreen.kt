package com.github.juliush15.musicplayer.ui.albums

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.github.juliush15.musicplayer.R
import com.github.juliush15.musicplayer.model.SongFile
import com.github.juliush15.musicplayer.ui.songs.ErrorScreen
import com.github.juliush15.musicplayer.ui.songs.LoadingScreen
import com.github.juliush15.musicplayer.ui.theme.MusicPlayerTheme

@Composable
fun AlbumDetailsScreen(
    viewModel: AlbumDetailsViewModel,
    onSongClick: (List<SongFile>, Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val albumDetailsUiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = albumDetailsUiState) {
        is AlbumDetailsUiState.Loading -> LoadingScreen(modifier = modifier.fillMaxSize())
        is AlbumDetailsUiState.Error -> ErrorScreen(modifier = modifier.fillMaxSize())
        is AlbumDetailsUiState.Success -> AlbumDetails(songs = state.songs, onSongClick = onSongClick,
            modifier = modifier.fillMaxSize(), contentPadding = contentPadding)
    }
}

@Composable
fun AlbumDetails(
    songs: List<SongFile>,
    onSongClick: (List<SongFile>, Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass

    // True if width is >= 600dp (Medium, Expanded, etc.)
    // False if width is < 600dp (Compact)
    val isAtLeastMedium = windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
    )

    val isTallEnough = windowSizeClass.isHeightAtLeastBreakpoint(
        WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND // >= 900dp (typical portrait tablet)
    )

    if (!isAtLeastMedium || isTallEnough) {
        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.fillMaxSize()
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(songs.firstOrNull()?.albumArt)
                    .crossfade(true) // Smooth fade-in animation when loaded
                    .build(),
                contentDescription = "Album Art",
                contentScale = ContentScale.Crop, // Fills the bounds completely
                modifier = Modifier
                    .padding(4.dp)
                    .fillMaxWidth(.5f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp)),
                // 💡 Optional: Add a local placeholder image while loading or if it fails
                placeholder = painterResource(R.drawable.ic_default_album_art),
                error = painterResource(R.drawable.ic_default_album_art)
            )
            Text(
                text = songs[0].album,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = songs[0].artist,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${songs.size}" + " songs",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp)) // Guaranteed minimum gap
            AlbumSongsList(
                songs = songs,
                onSongClick = onSongClick,
                contentPadding = contentPadding,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
    else {
        Row(modifier = modifier.fillMaxSize()) {
            Column(modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f),
                    contentAlignment = Alignment.Center // Centers image vertically in that weighted space
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(songs.firstOrNull()?.albumArt)
                            .crossfade(true) // Smooth fade-in animation when loaded
                            .build(),
                        contentDescription = "Album Art",
                        contentScale = ContentScale.Crop, // Fills the bounds completely
                        modifier = Modifier
                            .padding(4.dp)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp)),
                        // 💡 Optional: Add a local placeholder image while loading or if it fails
                        placeholder = painterResource(R.drawable.ic_default_album_art),
                        error = painterResource(R.drawable.ic_default_album_art)
                    )
                }

                Text(
                    text = songs[0].album,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = songs[0].artist,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${songs.size}" + " songs",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AlbumSongsList(
                songs = songs,
                onSongClick = onSongClick,
                contentPadding = contentPadding,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}


@Composable
fun AlbumSongsList(
    songs: List<SongFile>,
    onSongClick: (List<SongFile>, Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(items = songs, key = { _, songFile -> songFile.id }) { index, songFile ->
            AlbumSongItem(
                songFile = songFile,
                onItemClick = { onSongClick(songs, index) }
            )
        }
    }

}

@Composable
fun AlbumSongItem(
    songFile: SongFile,
    onItemClick: (SongFile) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent // 👈 Let the Black Surface show through
        ),
        elevation = CardDefaults.cardElevation(),
        modifier = modifier,
        shape = RectangleShape,
        onClick = { onItemClick(songFile) }
    ) {
        Row(horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)) {
            Text(
                text = "${songFile.trackNumber}",
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Start,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(
                    text = songFile.title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = songFile.artist,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun AlbumDetailsPreview() {
    val mockSong1 = SongFile(
        title = "Give Up The Goods (Freestyle)",
        artist = "King Los",
        albumArt = null,
        id = 1,
        album = "4 Peace Nugget",
        displayName = "Give Up The Goods (Freestyle)",
        duration = 210000,
        trackNumber = 1,
        contentUri = null
    )

    val mockSong2 = SongFile(
        title = "Survival Of The Fittest (Freestyle)",
        artist = "King Los",
        albumArt = null,
        id = 2,
        album = "4 Peace Nugget",
        displayName = "Survival Of The Fittest (Freestyle)",
        duration = 210000,
        trackNumber = 2,
        contentUri = null
    )

    val mockSong3 = SongFile(
        title = "Hands Where My Eyes Can See",
        artist = "King Los",
        albumArt = null,
        id = 3,
        album = "4 Peace Nugget",
        displayName = "Hands Where My Eyes Can See",
        duration = 210000,
        trackNumber = 3,
        contentUri = null
    )

    val mockSong4 = SongFile(
        title = "Lemon Pepper Wings (Freestyle)",
        artist = "King Los",
        albumArt = null,
        id = 4,
        album = "4 Peace Nugget",
        displayName = "Lemon Pepper Wings (Freestyle)",
        duration = 210000,
        trackNumber = 4,
        contentUri = null
    )

    val songs: List<SongFile> = listOf(mockSong1, mockSong2, mockSong3, mockSong4)

    MusicPlayerTheme(darkTheme = true, dynamicColor = false) {

        Surface(modifier = Modifier.fillMaxSize()) {
            AlbumDetails(
                songs = songs,
                onSongClick = { _, i -> }
            )
        }
    }
}