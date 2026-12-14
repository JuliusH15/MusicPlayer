package com.github.juliush15.musicplayer.data

import android.content.ContentResolver
import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import com.github.juliush15.musicplayer.model.SongFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.net.toUri
import com.github.juliush15.musicplayer.model.AlbumFile
import com.github.juliush15.musicplayer.model.ArtistFile
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow

class MusicRepository(
    private val contentResolver: ContentResolver,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    // Maps a merged album's primary ID to all MediaStore albumIds that belong to it
    private var mergedAlbumIds: Map<Long, List<Long>> = emptyMap()

    suspend fun getAllSongFiles(): List<SongFile> = withContext(ioDispatcher) {
        val songList = mutableListOf<SongFile>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.TRACK)
        // Only get files marked as music
        val selection = buildString {
            append("${MediaStore.Audio.Media.IS_MUSIC} != 0")
            append(" AND ${MediaStore.Audio.Media.IS_RINGTONE} = 0")
            append(" AND ${MediaStore.Audio.Media.IS_ALARM} = 0")
            append(" AND ${MediaStore.Audio.Media.IS_NOTIFICATION} = 0")
        }
//    val selectionArgs = values-of-placeholder-variables
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            // Cache column indices for efficiency
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val albumTitleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)

            while (cursor.moveToNext()) {
                // Use an ID column from the projection to get
                // a URI representing the media item itself.
                val id = cursor.getLong(idColumn)
                val displayName = cursor.getString(nameColumn)
                val title = cursor.getString(titleColumn)
                val artist = cursor.getString(artistColumn)
                val duration = cursor.getLong(durationColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val albumTitle = cursor.getString(albumTitleColumn)
                val rawTrack = cursor.getLong(trackColumn)

                val trackNumber = rawTrack % 1000

                // Build the content URI for the specific file
                val contentUri: Uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                // This is the standard base URI for album art in Android
                val sArtworkUri = "content://media/external/audio/albumart".toUri()

                // Append the ID to get the specific image URI
                val albumArtUri = ContentUris.withAppendedId(sArtworkUri, albumId)

                //Add to the list of songs
                songList.add(SongFile(
                    contentUri = contentUri,
                    id = id, displayName,
                    title = title,
                    artist = artist,
                    album = albumTitle,
                    duration = duration,
                    albumArt = albumArtUri,
                    trackNumber = trackNumber))
            }
        }?: run {
            // This block executes ONLY if the cursor was null (likely an error)
            Log.e("MusicPlayer", "Failed to retrieve cursor - check permissions!")
        }

        songList.sortWith(
            compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
        )

        return@withContext songList
    }

    suspend fun getAllAlbums(): List<AlbumFile> = withContext(ioDispatcher) {
        val albumList = mutableListOf<AlbumFile>()

        val projection = arrayOf(
            MediaStore.Audio.Albums._ID,
            MediaStore.Audio.Albums.ALBUM_ID,
            MediaStore.Audio.Albums.ALBUM,
            MediaStore.Audio.Albums.ARTIST,
            MediaStore.Audio.Albums.NUMBER_OF_SONGS,
            MediaStore.Audio.Albums.FIRST_YEAR
        )
        val sortOrder = "${MediaStore.Audio.Albums.ALBUM} ASC"

        contentResolver.query(
            MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            // Cache column indices for efficiency
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Albums._ID)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Albums.ALBUM_ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Albums.ALBUM)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Albums.ARTIST)
            val numberOfSongsColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Albums.NUMBER_OF_SONGS)
            val yearReleasedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Albums.FIRST_YEAR)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val title = cursor.getString(titleColumn)
                val artist = cursor.getString(artistColumn)
                val numberOfSongs = cursor.getLong(numberOfSongsColumn)
                val yearReleased = cursor.getLong(yearReleasedColumn)

                // This is the standard base URI for album art in Android
                val sArtworkUri = "content://media/external/audio/albumart".toUri()

                // Append the ID to get the specific image URI
                val albumArtUri = ContentUris.withAppendedId(sArtworkUri, albumId)

                albumList.add(AlbumFile(
                    id = id,
                    albumId = albumId,
                    title = title,
                    artist = artist,
                    numberOfSongs = numberOfSongs,
                    yearReleased = yearReleased,
                    albumArt = albumArtUri
                ))
            }
        }?: run {
            // This block executes ONLY if the cursor was null (likely an error)
            Log.e("MusicPlayer", "Failed to retrieve cursor - check permissions!")
        }

        val downloadAlbums = albumList.filter {
            it.title.equals("Download", ignoreCase = true) ||
                    it.title.equals("Downloads", ignoreCase = true)
        }
        if (downloadAlbums.size > 1) {
            albumList.removeAll(downloadAlbums)
            val primary = downloadAlbums.first()
            mergedAlbumIds = mapOf(primary.id to downloadAlbums.map { it.albumId }.distinct())

            val hasMultipleArtists = downloadAlbums
                .distinctBy { it.artist.trim().lowercase() }
                .size > 1

            albumList.add(
                primary.copy(
                    title = "Download",
                    artist = if (hasMultipleArtists) "Various Artists" else primary.artist,
                    numberOfSongs = downloadAlbums.sumOf { it.numberOfSongs }
                )
            )
        } else {
            mergedAlbumIds = emptyMap()
        }

        albumList.sortWith(
            compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
        )

        return@withContext albumList
    }

    suspend fun getAlbumSongs(albumId: Long): List<SongFile> = withContext(ioDispatcher) {
        val songList = mutableListOf<SongFile>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.TRACK)

        // In getAlbumSongs():
        val audioFilter = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.IS_RINGTONE} = 0" +
                " AND ${MediaStore.Audio.Media.IS_ALARM} = 0 AND ${MediaStore.Audio.Media.IS_NOTIFICATION} = 0"

        val targetAlbumIds = mergedAlbumIds[albumId]
        val (selection, selectionArgs) = if (targetAlbumIds != null && targetAlbumIds.size > 1) {
            val placeholders = targetAlbumIds.joinToString(",") { "?" }
            "$audioFilter AND ${MediaStore.Audio.Media.ALBUM_ID} IN ($placeholders)" to
                    targetAlbumIds.map { it.toString() }.toTypedArray()
        } else {
            "$audioFilter AND ${MediaStore.Audio.Media.ALBUM_ID} = ?" to arrayOf(albumId.toString())
        }

        val sortOrder = "${MediaStore.Audio.Media.TRACK} ASC"

        contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            // Cache column indices for efficiency
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val albumTitleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)

            while (cursor.moveToNext()) {
                // Use an ID column from the projection to get
                // a URI representing the media item itself.
                val id = cursor.getLong(idColumn)
                val displayName = cursor.getString(nameColumn)
                val title = cursor.getString(titleColumn)
                val artist = cursor.getString(artistColumn)
                val duration = cursor.getLong(durationColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val albumTitle = cursor.getString(albumTitleColumn)
                val rawTrack = cursor.getLong(trackColumn)

                val trackNumber = rawTrack % 1000

                // Build the content URI for the specific file
                val contentUri: Uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                // This is the standard base URI for album art in Android
                val sArtworkUri = "content://media/external/audio/albumart".toUri()

                // Append the ID to get the specific image URI
                val albumArtUri = ContentUris.withAppendedId(sArtworkUri, albumId)

                //Add to the list of songs
                songList.add(SongFile(
                    contentUri = contentUri,
                    id = id, displayName,
                    title = title,
                    artist = artist,
                    album = albumTitle,
                    duration = duration,
                    albumArt = albumArtUri,
                    trackNumber = trackNumber))
            }
        }?: run {
            // This block executes ONLY if the cursor was null (likely an error)
            Log.e("MusicPlayer", "Failed to retrieve cursor - check permissions!")
        }

        val isDownloadAlbum = mergedAlbumIds.containsKey(albumId) || songList.any {
            it.album.equals("Download", ignoreCase = true) ||
                    it.album.equals("Downloads", ignoreCase = true)
        }

        if (isDownloadAlbum) {
            songList.sortWith(
                compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
            )
        }

        return@withContext songList
    }
    suspend fun getAllArtists(): List<ArtistFile> = withContext(ioDispatcher) {
        val artistList = mutableListOf<ArtistFile>()

        val projection = arrayOf(
            MediaStore.Audio.Artists._ID,
            MediaStore.Audio.Artists.ARTIST,
            MediaStore.Audio.Artists.NUMBER_OF_ALBUMS,
            MediaStore.Audio.Artists.NUMBER_OF_TRACKS
        )

        val sortOrder = "${MediaStore.Audio.Artists.ARTIST} ASC"

        contentResolver.query(
            MediaStore.Audio.Artists.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            // Cache column indices for efficiency
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Artists._ID)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Artists.ARTIST)
            val numberOfAlbumsColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Artists.NUMBER_OF_ALBUMS)
            val numberOfTracks = cursor.getColumnIndexOrThrow(MediaStore.Audio.Artists.NUMBER_OF_TRACKS)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val artist = cursor.getString(artistColumn)
                val numberOfAlbums = cursor.getLong(numberOfAlbumsColumn)
                val numberOfTracks = cursor.getLong(numberOfTracks)

                //Add to list of artists
                artistList.add(
                    ArtistFile(
                        id = id,
                        artist = artist,
                        numberOfAlbums = numberOfAlbums,
                        numberOfTracks = numberOfTracks
                    )
                )
            }
        }?: run {
            // This block executes ONLY if the cursor was null (likely an error)
            Log.e("MusicPlayer", "Failed to retrieve cursor - check permissions!")
        }


        return@withContext artistList
    }

    suspend fun getArtistSongs(artistId: Long): List<SongFile> = withContext(ioDispatcher) {
        val songList = mutableListOf<SongFile>()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.TRACK)

        val selection = buildString {
            append("${MediaStore.Audio.Media.IS_MUSIC} != 0")
            append(" AND ${MediaStore.Audio.Media.IS_RINGTONE} = 0")
            append(" AND ${MediaStore.Audio.Media.IS_ALARM} = 0")
            append(" AND ${MediaStore.Audio.Media.IS_NOTIFICATION} = 0")
            append(" AND ${MediaStore.Audio.Media.ARTIST_ID} = ?")
        }
        val selectionArgs = arrayOf(artistId.toString())

        val sortOrder = "${MediaStore.Audio.Media.TRACK} ASC"

        contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            // Cache column indices for efficiency
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val albumTitleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)

            while (cursor.moveToNext()) {
                // Use an ID column from the projection to get
                // a URI representing the media item itself.
                val id = cursor.getLong(idColumn)
                val displayName = cursor.getString(nameColumn)
                val title = cursor.getString(titleColumn)
                val artist = cursor.getString(artistColumn)
                val duration = cursor.getLong(durationColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val albumTitle = cursor.getString(albumTitleColumn)
                val rawTrack = cursor.getLong(trackColumn)

                val trackNumber = rawTrack % 1000

                // Build the content URI for the specific file
                val contentUri: Uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                // This is the standard base URI for album art in Android
                val sArtworkUri = "content://media/external/audio/albumart".toUri()

                // Append the ID to get the specific image URI
                val albumArtUri = ContentUris.withAppendedId(sArtworkUri, albumId)

                //Add to the list of songs
                songList.add(SongFile(
                    contentUri = contentUri,
                    id = id, displayName,
                    title = title,
                    artist = artist,
                    album = albumTitle,
                    duration = duration,
                    albumArt = albumArtUri,
                    trackNumber = trackNumber))
            }
        }?: run {
            // This block executes ONLY if the cursor was null (likely an error)
            Log.e("MusicPlayer", "Failed to retrieve cursor - check permissions!")
        }

        return@withContext songList
    }
    
}