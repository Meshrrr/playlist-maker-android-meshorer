package com.practicum.playlist_maker_android_meshorer.ui.playlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.practicum.playlist_maker_android_meshorer.R
import com.practicum.playlist_maker_android_meshorer.data.network.Playlist
import com.practicum.playlist_maker_android_meshorer.data.network.Track

@Composable
fun PlaylistScreen(modifier: Modifier = Modifier,
                   playlistViewModel: PlaylistViewModel,
                   playlistId: Long,
                   navigateBack: () -> Unit = {}) {

    val playlistFlow = remember(playlistId) { playlistViewModel.getPlaylist(playlistId) }
    val playlist by playlistFlow.collectAsState(initial = null)

    Column(modifier = modifier
        .fillMaxSize()
        .background(Color.White)) {

        Row(modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
            verticalAlignment = Alignment.CenterVertically) {

            Button(onClick = { navigateBack() },
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(0.dp),
                content = {
                    Image(modifier = Modifier.size(24.dp),
                        contentDescription = "Назад",
                        painter = painterResource(id = R.drawable.arrow_back)
                    )},
            )

            Text(text = stringResource(R.string.playlist_details_title),
                modifier = Modifier.padding(start = 12.dp),
                fontSize = 22.sp,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.SansSerif)
        }

        val currentPlaylist = playlist
        if (currentPlaylist != null) {
            PlaylistHeader(playlist = currentPlaylist)

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(currentPlaylist.tracks.size) { index ->
                    PlaylistTrackItem(track = currentPlaylist.tracks[index])
                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center) {
                Text("Плейлист не найден", fontSize = 16.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
private fun PlaylistHeader(playlist: Playlist) {
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {

        Image(painter = painterResource(R.drawable.playlist_icon),
            modifier = Modifier.size(150.dp),
            contentDescription = playlist.name)

        Text(text = playlist.name,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 12.dp))

        if (playlist.description.isNotBlank()) {
            Text(text = playlist.description,
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp))
        }

        Text(text = "${playlist.tracks.size} треков",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun PlaylistTrackItem(track: Track) {
    Row(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {

        AsyncImage(
            model = track.image,
            contentDescription = "Обложка ${track.trackName}",
            modifier = Modifier.size(45.dp).clip(RoundedCornerShape(4.dp)),
            placeholder = painterResource(id = R.drawable.playlist_icon),
            error = painterResource(id = R.drawable.playlist_icon)
        )

        Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
            Text(track.trackName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Text(track.artistName,
                fontSize = 14.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }

        Text(text = track.trackTime, fontSize = 14.sp, color = Color.Gray)
    }
}