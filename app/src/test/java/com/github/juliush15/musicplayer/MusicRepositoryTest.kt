package com.github.juliush15.musicplayer

import android.content.ContentResolver
import android.database.MatrixCursor
import android.provider.MediaStore
import com.github.juliush15.musicplayer.data.MusicRepository
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MusicRepositoryTest {
    // 1. Create the mock dependency
    private val contentResolver = mockk<ContentResolver>()

    // 2. Initialize repository with the mock
    private val repository = MusicRepository(contentResolver)

    @Test
    fun getAllAlbums_returnsListOfAlbumsFromCursor() = runTest {
        // --- GIVEN ---
        // Create a fake table with columns the repository expects
        val columns = arrayOf(
            MediaStore.Audio.Albums._ID,
            MediaStore.Audio.Albums.ALBUM_ID,
            MediaStore.Audio.Albums.ALBUM,
            MediaStore.Audio.Albums.ARTIST,
            MediaStore.Audio.Albums.NUMBER_OF_SONGS,
            MediaStore.Audio.Albums.FIRST_YEAR
        )
        val matrixCursor = MatrixCursor(columns).apply {
            // Add fake data rows
            addRow(arrayOf(1L, 1L, "White Pony", "Deftones", 13L, 2000L))
            addRow(arrayOf(2L, 2L, "Hell Hath No Fury", "Clipse", 12L, 2006L))
        }


        // Add this right after you create the matrixCursor
        assertEquals("Cursor should have 2 rows", 2, matrixCursor.count)


        // Tell the mock ContentResolver to return our fake cursor
        every {
            contentResolver.query(
                MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
                any(), any(), any(), any()
            )
        } returns matrixCursor

        // --- WHEN ---
        val result = repository.getAllAlbums()

        // --- THEN ---
        assertEquals(2, result.size)
        assertEquals("White Pony", result[0].title)
        assertEquals(1L, result[0].id)
        assertEquals("Deftones", result[0].artist)
        assertEquals(13L, result[0].numberOfSongs)
        assertEquals(2000L, result[0].yearReleased)
        assertEquals(1L, result[0].albumId)
    }

    @Test
    fun getAllSongs_returnsListOfSongsFromCursor() = runTest {
        // --- GIVEN ---
        // Create a fake table with columns the repository expects
        val columns = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.TRACK
        )
        val matrixCursor = MatrixCursor(columns).apply {
            // Add fake data rows
            addRow(arrayOf(1L, "P.O.V.mp3", "P.O.V.", "Clipse", 4000L, 1L, 3L))
            addRow(arrayOf(2L, "Mural.mp3", "Mural", "Lupe Fiasco", 9000L, 2L, 2L))
        }


        // Add this right after you create the matrixCursor
        assertEquals("Cursor should have 2 rows", 2, matrixCursor.count)


        // Tell the mock ContentResolver to return our fake cursor
        every {
            contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                any(), any(), any(), any()
            )
        } returns matrixCursor

        // --- WHEN ---
        val result = repository.getAllSongFiles()

        // --- THEN ---
        assertEquals(2, result.size)
        assertEquals("P.O.V.", result[0].title)
        assertEquals(1L, result[0].id)
        assertEquals("Clipse", result[0].artist)
        assertEquals("P.O.V.mp3", result[0].displayName)
        assertEquals(4000L, result[0].duration)
        assertEquals(3L, result[0].trackNumber)
    }

    @Test
    fun getAlbumSongs_returnsListOfAlbumSongsFromCursor() = runTest {
        // --- GIVEN ---
        // Create a fake table with columns the repository expects
        val columns = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.TRACK
        )
        val matrixCursor = MatrixCursor(columns).apply {
            // Add fake data rows
            addRow(arrayOf(1L, "Ace Trumpets.mp3", "Ace Trumpets", "Clipse", 4000L, 1L, 5L))
            addRow(arrayOf(2L, "So Be It.mp3", "So Be It", "Clipse", 3000L, 1L, 4L))
        }


        // Add this right after you create the matrixCursor
        assertEquals("Cursor should have 2 rows", 2, matrixCursor.count)


        // Tell the mock ContentResolver to return our fake cursor
        every {
            contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                any(), any(), any(), any()
            )
        } returns matrixCursor

        // --- WHEN ---
        val result = repository.getAlbumSongs(1L)

        // --- THEN ---
        assertEquals(2, result.size)
        assertEquals("Ace Trumpets", result[0].title)
        assertEquals(1L, result[0].id)
        assertEquals("Clipse", result[0].artist)
        assertEquals("Ace Trumpets.mp3", result[0].displayName)
        assertEquals(4000L, result[0].duration)
        assertEquals(5L, result[0].trackNumber)
    }

    @Test
    fun getAllArtists_returnsListOfArtistsFromCursor() = runTest {
        // --- GIVEN ---
        // Create a fake table with columns the repository expects
        val columns = arrayOf(
            MediaStore.Audio.Artists._ID,
            MediaStore.Audio.Artists.ARTIST,
            MediaStore.Audio.Artists.NUMBER_OF_ALBUMS,
            MediaStore.Audio.Artists.NUMBER_OF_TRACKS
        )
        val matrixCursor = MatrixCursor(columns).apply {
            // Add fake data rows
            addRow(arrayOf(1L, "Deftones", 10L, 200L))
            addRow(arrayOf(2L, "Lupe Fiasco", 14L, 400L))
        }


        // Add this right after you create the matrixCursor
        assertEquals("Cursor should have 2 rows", 2, matrixCursor.count)


        // Tell the mock ContentResolver to return our fake cursor
        every {
            contentResolver.query(
                MediaStore.Audio.Artists.EXTERNAL_CONTENT_URI,
                any(), any(), any(), any()
            )
        } returns matrixCursor

        // --- WHEN ---
        val result = repository.getAllArtists()

        // --- THEN ---
        assertEquals(2, result.size)
        assertEquals("Deftones", result[0].artist)
        assertEquals(10L, result[0].numberOfAlbums)
        assertEquals(200L, result[0].numberOfTracks)
    }

    @Test
    fun getArtistSongs_returnsListOfArtistSongsFromCursor() = runTest {
        // --- GIVEN ---
        // Create a fake table with columns the repository expects
        val columns = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.TRACK
        )
        val matrixCursor = MatrixCursor(columns).apply {
            // Add fake data rows
            addRow(arrayOf(1L, "Ace Trumpets.mp3", "Ace Trumpets", "Clipse", 4000L, 1L, 5L))
            addRow(arrayOf(2L, "So Be It.mp3", "So Be It", "Clipse", 3000L, 1L, 4L))
        }


        // Add this right after you create the matrixCursor
        assertEquals("Cursor should have 2 rows", 2, matrixCursor.count)


        // Tell the mock ContentResolver to return our fake cursor
        every {
            contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                any(), any(), any(), any()
            )
        } returns matrixCursor

        // --- WHEN ---
        val result = repository.getArtistSongs(1L)

        // --- THEN ---
        assertEquals(2, result.size)
        assertEquals("Ace Trumpets", result[0].title)
        assertEquals(1L, result[0].id)
        assertEquals("Clipse", result[0].artist)
        assertEquals("Ace Trumpets.mp3", result[0].displayName)
        assertEquals(4000L, result[0].duration)
        assertEquals(5L, result[0].trackNumber)
    }
}