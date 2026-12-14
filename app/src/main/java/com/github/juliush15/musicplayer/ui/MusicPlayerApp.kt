package com.github.juliush15.musicplayer.ui

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import android.Manifest
import android.graphics.drawable.Icon
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.core.util.TimeUtils.formatDuration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.github.juliush15.musicplayer.R
import com.github.juliush15.musicplayer.model.AlbumFile
import com.github.juliush15.musicplayer.model.ArtistFile
import com.github.juliush15.musicplayer.model.SongFile
import com.github.juliush15.musicplayer.ui.albums.AlbumDetailsScreen
import com.github.juliush15.musicplayer.ui.albums.AlbumDetailsViewModel
import com.github.juliush15.musicplayer.ui.albums.AlbumsListScreen
import com.github.juliush15.musicplayer.ui.albums.AlbumsViewModel
import com.github.juliush15.musicplayer.ui.artists.ArtistsViewModel
import com.github.juliush15.musicplayer.ui.player.PlayerUiState
import com.github.juliush15.musicplayer.ui.player.PlayerViewModel
import com.github.juliush15.musicplayer.ui.player.RepeatMode
import com.github.juliush15.musicplayer.ui.songs.SongsListScreen
import com.github.juliush15.musicplayer.ui.songs.SongsListViewModel
import com.github.juliush15.musicplayer.ui.theme.MusicPlayerTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.util.Locale
import java.util.concurrent.TimeUnit

@Serializable object MainMusicTabs
@Serializable data class AlbumDetails(val albumId: Long)
@Serializable object NowPlaying
//@Serializable data class PlayingQueue(val playlistId: Long)
//@Serializable data class ArtistDetails(val artistId: Long)

enum class TabDestinations(val title: String) {
    Songs(title = "Songs"),
    Albums(title = "Albums")
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicAppNavigation(
    playerViewModel: PlayerViewModel = viewModel(factory = AppViewModelProvider.Factory),
    modifier: Modifier = Modifier
) {

    val navController = rememberNavController()
    val startDestination = MainMusicTabs
    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()

    // 1. Observe the current backstack entry to decide when to show the back button
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isOnNowPlaying = navBackStackEntry?.destination?.hasRoute<NowPlaying>() == true
    val showMiniPlayer = playerState.hasActiveSong && !isOnNowPlaying

    // 1. Track bottom sheet visibility
    var showQueueSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // 2. Check if we can navigate up (i.e., we aren't at the root destination)
    val canNavigateBack = navController.previousBackStackEntry != null

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (canNavigateBack) {
                CenterAlignedTopAppBar(
                    title = { },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBackIosNew,
                                contentDescription = "Back"
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showMiniPlayer) {
                MiniPlayer(
                    song = playerState.currentSong!!,
                    isPlaying = playerState.isPlaying,
                    progress = if (playerState.durationMs > 0) {
                        playerState.currentPositionMs.toFloat() / playerState.durationMs
                    } else 0f,
                    onPlayPauseClick = playerViewModel::onPlayPauseClick,
                    onSkipNextClick = playerViewModel::onSkipNext,
                    onClick = { navController.navigate(NowPlaying) {
                        launchSingleTop = true
                    } }
                )
            }
        }
    ) { contentPadding ->

        val context = LocalContext.current
        val musicPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        var hasStoragePermission by remember {
            mutableStateOf(
                ContextCompat.checkSelfPermission(
                    context,
                    musicPermission
                ) == PackageManager.PERMISSION_GRANTED
            )
        }

        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            hasStoragePermission = isGranted
        }

        if (!hasStoragePermission) {
            PermissionDeniedScreen(onRequestPermission = { permissionLauncher.launch(musicPermission) })
        } else {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = modifier.padding(contentPadding)
            ) {

                // Main Tab Screen (Houses the top tabs and pager)
                composable<MainMusicTabs> {
                    val songsListViewModel: SongsListViewModel = viewModel(factory = AppViewModelProvider.Factory)
                    val albumsViewModel: AlbumsViewModel = viewModel(factory = AppViewModelProvider.Factory)

                    MainTabScreen(
                        songsListViewModel = songsListViewModel,
                        albumsViewModel = albumsViewModel,
                        onSongClick = playerViewModel::playPlaylist,
                        onAlbumClick = { album ->
                            navController.navigate(AlbumDetails(album.id))
                        },
                        hasStoragePermission = hasStoragePermission
                    )
                }

                // Full Screen Destination: Album Details
                composable<AlbumDetails> { backStackEntry ->
                    // 2. Instantiate the ViewModel HERE.
                    // It will now automatically find the 'albumId' in its SavedStateHandle.
                    val albumDetailsViewModel: AlbumDetailsViewModel = viewModel(
                        factory = AppViewModelProvider.Factory
                    )

                    AlbumDetailsScreen(
                        viewModel = albumDetailsViewModel,
                        onSongClick = playerViewModel::playPlaylist
                    )
                }

                composable<NowPlaying> {
                    NowPlayingScreen(
                        uiState = playerState,
                        onPlayPauseClick = playerViewModel::onPlayPauseClick,
                        onSkipNextClick = playerViewModel::onSkipNext,
                        onSkipPreviousClick = playerViewModel::onSkipPrevious,
                        onSeek = playerViewModel::onSeekTo,
                        onToggleShuffle = playerViewModel::onToggleShuffle,
                        onToggleRepeat = playerViewModel::onToggleRepeat,
                        onSelectQueueItem = playerViewModel::onSelectQueueItem
                    )
                }

                // Full Screen Destination: Artist Details
//                composable<ArtistDetails> { backStackEntry ->
//                    val args = backStackEntry.toRoute<ArtistDetails>()
//                    ArtistDetailsScreen(
//                        artistId = args.artistId,
//                        onBack = { navController.popBackStack() })
//                }
            }
        }
    }
}



@Composable
fun MainTabScreen(
    songsListViewModel: SongsListViewModel,
    albumsViewModel: AlbumsViewModel,
    onSongClick: (List<SongFile>, Int) -> Unit,
    onAlbumClick: (AlbumFile) -> Unit,
    hasStoragePermission: Boolean,
    modifier: Modifier = Modifier
) {
    val tabs = TabDestinations.entries
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    // 1. Hoist both states ABOVE HorizontalPager so they stay alive across swipes
    val songsListState = rememberLazyListState()
    val albumsGridState = rememberLazyGridState()

    Column(modifier = modifier.fillMaxSize()) {
        // Top Primary Tab Row UI component
        PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        coroutineScope.launch { pagerState.animateScrollToPage(index) }
                    },
                    text = { Text(tab.title) }
                )
            }
        }

        // Horizontal Pager that enables swiping between the 3 views
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { pageIndex ->
            when (tabs[pageIndex]) {
                TabDestinations.Songs -> SongsListScreen(
                    viewModel = songsListViewModel,
                    hasStoragePermission = hasStoragePermission,
                    onSongClick = onSongClick,
                    listState = songsListState
                    )
                TabDestinations.Albums -> AlbumsListScreen(
                    viewModel = albumsViewModel,
                    hasStoragePermission = hasStoragePermission,
                    onAlbumClick = onAlbumClick,
                    gridState = albumsGridState
                )
            }
        }
    }
}

@Composable
fun MiniPlayer(
    song: SongFile,
    isPlaying: Boolean,
    progress: Float,
    onPlayPauseClick: () -> Unit,
    onSkipNextClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding() // Keeps mini player above Android's bottom gesture bar
    ) {
        Column {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                // Album art, Title/Artist (weight(1f)), Play/Pause, Next buttons
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(song.albumArt)
                        .crossfade(true) // Smooth fade-in animation when loaded
                        .build(),
                    contentDescription = "Album Art",
                    contentScale = ContentScale.Crop, // Fills the bounds completely
                    modifier = Modifier
                        .size(80.dp)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    // 💡 Optional: Add a local placeholder image while loading or if it fails
                    placeholder = painterResource(R.drawable.ic_default_album_art),
                    error = painterResource(R.drawable.ic_default_album_art)
                )

                Column(
                    verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                            .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = song.title,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Text(
                        text = song.artist,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                }

                IconButton(
                    onClick = onPlayPauseClick,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(onClick = onSkipNextClick) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Skip Next",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun MiniPlayerPreview() {
    MusicPlayerTheme(darkTheme = true) {
        val mockSongFile = SongFile(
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

        MiniPlayer(
            song = mockSongFile,
            isPlaying = false,
            progress = .5F,
            onPlayPauseClick = {},
            onSkipNextClick = {},
            onClick = {}
        )
    }
}

@Composable
fun PlayingQueueContent(
    queue: List<SongFile>,
    currentSongId: Long?,
    isExpanded: Boolean,
    onSongClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val currentIndex = remember(queue, currentSongId) {
        queue.indexOfFirst { it.id == currentSongId }
    }

    // Jump to the current song when the sheet opens, and scroll smoothly if the track changes while open
    LaunchedEffect(isExpanded, currentIndex) {
        if (isExpanded && currentIndex >= 0) {
            listState.scrollToItem(currentIndex)
            // Or use animateScrollToItem(currentIndex) if you want an animation when skipping tracks
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Playing Queue (${queue.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp) // Caps sheet height cleanly while allowing scrolling
        ) {
            itemsIndexed(
                items = queue,
                key = { index, song -> "${song.id}_$index" }
            ) { index, song ->
                val isCurrentTrack = song.id == currentSongId
                val titleColor = if (isCurrentTrack) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.White
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSongClick(index) }
                        .padding(vertical = 8.dp)
                ) {
                    AsyncImage(
                        model = song.albumArt,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isCurrentTrack) FontWeight.Bold else FontWeight.Normal,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isCurrentTrack) {
                        Icon(
                            imageVector = Icons.Rounded.Equalizer,
                            contentDescription = "Currently playing",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    uiState: PlayerUiState,
    onPlayPauseClick: () -> Unit,
    onSkipNextClick: () -> Unit,
    onSkipPreviousClick: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onSelectQueueItem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val song = uiState.currentSong ?: return
    val sheetScaffoldState = rememberBottomSheetScaffoldState()

    // Local scrubbing state prevents the 250ms timer from fighting the user's finger
    var isDragging by remember { mutableStateOf(false) }
    var dragPositionMs by remember { mutableFloatStateOf(0f) }

    val sliderPositionMs = if (isDragging) {
        dragPositionMs
    } else {
        uiState.currentPositionMs.toFloat()
    }
    val totalDurationMs = uiState.durationMs.coerceAtLeast(1L).toFloat()

    val isQueueExpanded = sheetScaffoldState.bottomSheetState.targetValue == SheetValue.Expanded

    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass

    // True if width is >= 600dp (Medium, Expanded, etc.)
    // False if width is < 600dp (Compact)
    val isAtLeastMedium = windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
    )

    if (!isAtLeastMedium) {
        BottomSheetScaffold(
            scaffoldState = sheetScaffoldState,
            sheetPeekHeight = 68.dp, // Keeps the drag handle + "Playing Queue" header visible at the bottom
            sheetContainerColor = Color.Black,
            sheetContentColor = Color.White,
            containerColor = Color.Transparent,
            sheetContent = {
                // Your existing PlayingQueueContent composable
                PlayingQueueContent(
                    queue = uiState.queue,
                    currentSongId = song.id,
                    isExpanded = isQueueExpanded,
                    onSongClick = { index -> onSelectQueueItem(index) }
                )
            },
            modifier = modifier.fillMaxSize()
        ) { innerPadding ->
            // innerPadding reserves the exact 68.dp peek height so controls don't get covered
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center // Centers image vertically in that weighted space
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(song.albumArt)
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

                Spacer(modifier = Modifier.height(24.dp)) // Guaranteed minimum gap

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 4. Smooth Seek Bar Slider
                    Slider(
                        value = sliderPositionMs.coerceIn(0f, totalDurationMs),
                        onValueChange = { newValue ->
                            isDragging = true
                            dragPositionMs = newValue
                        },
                        onValueChangeFinished = {
                            onSeek(dragPositionMs.toLong())
                            isDragging = false
                        },
                        valueRange = 0f..totalDurationMs,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Elapsed & Total Time Labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDuration(sliderPositionMs.toLong()),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.LightGray
                        )
                        Text(
                            text = formatDuration(uiState.durationMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.LightGray
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 5. Transport Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onToggleShuffle) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (uiState.isShuffleEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Gray
                                },
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = onSkipPreviousClick,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        FilledIconButton(
                            onClick = onPlayPauseClick,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        IconButton(
                            onClick = onSkipNextClick,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        IconButton(onClick = onToggleRepeat) {
                            val (icon, tint) = when (uiState.repeatMode) {
                                RepeatMode.OFF -> Icons.Rounded.Repeat to Color.Gray
                                RepeatMode.ALL -> Icons.Rounded.Repeat to MaterialTheme.colorScheme.primary
                                RepeatMode.ONE -> Icons.Rounded.RepeatOne to MaterialTheme.colorScheme.primary
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = "Repeat",
                                tint = tint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                }
            }
        }
    }
    else {
        Row(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .navigationBarsPadding()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f),
                    contentAlignment = Alignment.Center // Centers image vertically in that weighted space
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(song.albumArt)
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

                Spacer(modifier = Modifier.height(24.dp)) // Guaranteed minimum gap

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                }
            }

            BottomSheetScaffold(
                scaffoldState = sheetScaffoldState,
                sheetPeekHeight = 68.dp, // Keeps the drag handle + "Playing Queue" header visible at the bottom
                sheetContainerColor = Color.Black,
                sheetContentColor = Color.White,
                containerColor = Color.Transparent,
                sheetContent = {
                    // Your existing PlayingQueueContent composable
                    PlayingQueueContent(
                        queue = uiState.queue,
                        currentSongId = song.id,
                        isExpanded = isQueueExpanded,
                        onSongClick = { index -> onSelectQueueItem(index) }
                    )
                },
                modifier = modifier.weight(1f)
            ) { innerPadding ->

                // innerPadding reserves the exact 68.dp peek height so controls don't get covered
                Column(
                    modifier = Modifier
                        .background(Color.Transparent)
                        .padding(innerPadding)
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // 4. Smooth Seek Bar Slider
                    Slider(
                        value = sliderPositionMs.coerceIn(0f, totalDurationMs),
                        onValueChange = { newValue ->
                            isDragging = true
                            dragPositionMs = newValue
                        },
                        onValueChangeFinished = {
                            onSeek(dragPositionMs.toLong())
                            isDragging = false
                        },
                        valueRange = 0f..totalDurationMs,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = Color.DarkGray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Elapsed & Total Time Labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDuration(sliderPositionMs.toLong()),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.LightGray
                        )
                        Text(
                            text = formatDuration(uiState.durationMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.LightGray
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 5. Transport Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onToggleShuffle) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (uiState.isShuffleEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Gray
                                },
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(
                            onClick = onSkipPreviousClick,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        FilledIconButton(
                            onClick = onPlayPauseClick,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        IconButton(
                            onClick = onSkipNextClick,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        IconButton(onClick = onToggleRepeat) {
                            val (icon, tint) = when (uiState.repeatMode) {
                                RepeatMode.OFF -> Icons.Rounded.Repeat to Color.Gray
                                RepeatMode.ALL -> Icons.Rounded.Repeat to MaterialTheme.colorScheme.primary
                                RepeatMode.ONE -> Icons.Rounded.RepeatOne to MaterialTheme.colorScheme.primary
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = "Repeat",
                                tint = tint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                }

            }

        }
    }
}


@PreviewScreenSizes
@Composable
fun NowPlayingScreenPreview() {
    val sampleSong = SongFile(
        id = 1L,
        title = "Passenger",
        artist = "Deftones",
        album = "White Pony",
        duration = 243_000L,
        contentUri = null,
        displayName = "",
        trackNumber = 9,
        albumArt = null // Triggers your MusicNote placeholder icon in Preview
    )

    val sampleUiState = PlayerUiState(
        currentSong = sampleSong,
        isPlaying = true,
        currentPositionMs = 85_000L, // 1:25 elapsed (puts the slider ~35% across)
        durationMs = 243_000L,       // 4:03 total
        isShuffleEnabled = true,
        repeatMode = RepeatMode.ALL
    )

    MusicPlayerTheme(darkTheme = true, dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            NowPlayingScreen(
                uiState = sampleUiState,
                onPlayPauseClick = {},
                onSkipNextClick = {},
                onSeek = {},
                onToggleRepeat = {},
                onToggleShuffle = {},
                onSkipPreviousClick = {},
                onSelectQueueItem = {}
            )
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(durationMs.coerceAtLeast(0L))
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}


@Composable
fun PermissionDeniedScreen(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 1. A clear visual anchor (Icon)
        Icon(
            painter = painterResource(R.drawable.outline_music_note_24), // Or an explicit "block/warning" icon
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Clear headline
        Text(
            text = "Storage Permission Required",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Simple text explaining the "Why"
        Text(
            text = "To display and play your local music files, this app needs access to your device's audio storage.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 4. The Action Button
        Button(onClick = onRequestPermission) {
            Text(text = "Grant Permission")
        }
    }
}