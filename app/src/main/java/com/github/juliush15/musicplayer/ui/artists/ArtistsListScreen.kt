package com.github.juliush15.musicplayer.ui.artists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.github.juliush15.musicplayer.R
import com.github.juliush15.musicplayer.model.ArtistFile

//@Composable
//fun ArtistListItem(
//    artistFile: ArtistFile,
//    onItemClick: (ArtistFile) -> Unit,
//    modifier: Modifier = Modifier
//) {
//    Card(
//        elevation = CardDefaults.cardElevation(),
//        modifier = modifier,
//        shape = RectangleShape,
//        onClick = { onItemClick(artistFile) }
//    ) {
//        Row(
//            horizontalArrangement = Arrangement.Start,
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(8.dp)
//        ) {
//            AsyncImage(
//                model = ImageRequest.Builder(LocalContext.current)
//                    .data()
//                    .crossfade(true) // Smooth fade-in animation when loaded
//                    .build(),
//                contentDescription = "Album Art",
//                contentScale = ContentScale.Crop, // Fills the bounds completely
//                modifier = Modifier
//                    .size(48.dp)
//                    .padding(4.dp),
//                // 💡 Optional: Add a local placeholder image while loading or if it fails
//                placeholder = painterResource(R.drawable.ic_default_album_art),
//                error = painterResource(R.drawable.ic_default_album_art)
//            )
//
//            Column(horizontalAlignment = Alignment.Start) {
//                Text(
//                    text = songFile.title,
//                    style = MaterialTheme.typography.bodyMedium,
//                    textAlign = TextAlign.Start,
//                    maxLines = 1,
//                    color = Color.Black
//                )
//                Text(
//                    text = songFile.artist,
//                    style = MaterialTheme.typography.bodySmall,
//                    textAlign = TextAlign.Start,
//                    maxLines = 1,
//                    color = Color.Gray
//                )
//            }
//        }
//    }
//}
