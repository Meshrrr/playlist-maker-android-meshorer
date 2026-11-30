package com.practicum.playlist_maker_android_meshorer.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.practicum.playlist_maker_android_meshorer.ui.main.Main_screen
import com.practicum.playlist_maker_android_meshorer.ui.favorites.FavoritesScreen
import com.practicum.playlist_maker_android_meshorer.ui.playlist.NewPlaylistScreen
import com.practicum.playlist_maker_android_meshorer.ui.playlist.PlaylistScreen
import com.practicum.playlist_maker_android_meshorer.ui.playlist.PlaylistViewModel
import com.practicum.playlist_maker_android_meshorer.ui.playlist.PlaylistsScreen
import com.practicum.playlist_maker_android_meshorer.ui.playlist.TrackDetailsScreen
import com.practicum.playlist_maker_android_meshorer.ui.search.SearchScreen
import com.practicum.playlist_maker_android_meshorer.ui.search.SearchState
import com.practicum.playlist_maker_android_meshorer.ui.search.SearchViewModel
import com.practicum.playlist_maker_android_meshorer.ui.settings.SettingsScreen


enum class Screen(val route: String) {
    MAIN_MENU("main_menu"),
    SEARCH("search"),
    SETTINGS("settings"),

    PLAYLISTS("playlists"),

    PLAYLIST_DETAILS("playlist_details/{playlistId}"),

    FAVORITES("favourites"),

    TRACK_DETAILS("track_details/{trackIndex}"),

    NEW_PLAYLIST("new_playlist"),
}

@Composable
fun PlaylistHost(
    navController: NavHostController,
    playlistViewModel: PlaylistViewModel,
    searchViewModel: SearchViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.MAIN_MENU.route
        ) {
        composable(route = Screen.MAIN_MENU.route) {
            Main_screen(
                navigateToSearch = { navController.navigate(Screen.SEARCH.route) },
                navigateToSettings = { navController.navigate(Screen.SETTINGS.route) },
                navigateToPlaylists = { navController.navigate(Screen.PLAYLISTS.route)},
                navigateToFavorites = { navController.navigate(Screen.FAVORITES.route)},
            )
        }

        composable(route = Screen.SEARCH.route) {
            SearchScreen(
                navigateBack = { navController.navigate(Screen.MAIN_MENU.route) },
                viewModel = searchViewModel,
                onClick = { index ->
                    if (index == null) navController.popBackStack()
                    else navController.navigate("track_details/$index")
                },
                modifier = Modifier
            )
        }

        composable(route = Screen.SETTINGS.route) {
            SettingsScreen(
                navigateBack = { navController.navigate(Screen.MAIN_MENU.route) }
            )
        }

        composable(route = Screen.PLAYLISTS.route) {
            PlaylistsScreen(
                playlistsViewModel = playlistViewModel,
                navigateBack = { navController.popBackStack() },
                navigateToPlaylist = { playlistId ->
                    navController.navigate("playlist_details/$playlistId")
                },
                addNewPlayList = { navController.navigate(Screen.NEW_PLAYLIST.route) }
            )
        }

        composable(
            route = Screen.PLAYLIST_DETAILS.route,
            arguments = listOf(
                navArgument("playlistId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getLong("playlistId") ?: 0L
            PlaylistScreen(
                playlistViewModel = playlistViewModel,
                playlistId = playlistId,
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(route = Screen.FAVORITES.route) {
            FavoritesScreen(
                playlistViewModel = playlistViewModel,
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(route = Screen.NEW_PLAYLIST.route) {
            NewPlaylistScreen(
                playlistViewModel = playlistViewModel,
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TRACK_DETAILS.route,
            arguments = listOf(
                navArgument("trackIndex") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val trackIndex = backStackEntry.arguments?.getInt("trackIndex") ?: -1

            val foundTracks =
                (searchViewModel.searchscreenstate.value as? SearchState.Success)?.foundList
                    ?: emptyList()
            val track = foundTracks.getOrNull(trackIndex)
            if (track != null) {
                TrackDetailsScreen(
                    track = track,
                    playlistViewModel = playlistViewModel,
                    navigateBack = { navController.popBackStack() }
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Трек не найден")
                }
            }
        }
    }
}