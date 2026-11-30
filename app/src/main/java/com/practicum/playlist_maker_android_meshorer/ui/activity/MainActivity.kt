package com.practicum.playlist_maker_android_meshorer.ui.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.navigation.compose.rememberNavController
import com.practicum.playlist_maker_android_meshorer.ui.PlaylistHost
import com.practicum.playlist_maker_android_meshorer.ui.playlist.PlaylistViewModel
import com.practicum.playlist_maker_android_meshorer.ui.search.SearchViewModel

class MainActivity : ComponentActivity() {

    private val playlistViewModel: PlaylistViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            PlaylistHost(
                navController = navController,
                playlistViewModel = playlistViewModel,
                searchViewModel = searchViewModel
            )
        }
    }
}