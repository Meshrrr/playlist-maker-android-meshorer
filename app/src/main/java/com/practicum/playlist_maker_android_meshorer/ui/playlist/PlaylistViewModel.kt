package com.practicum.playlist_maker_android_meshorer.ui.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practicum.playlist_maker_android_meshorer.creator.Creator
import com.practicum.playlist_maker_android_meshorer.data.network.Playlist
import com.practicum.playlist_maker_android_meshorer.data.network.Track
import com.practicum.playlist_maker_android_meshorer.domain.api.PlaylistsRepository
import com.practicum.playlist_maker_android_meshorer.domain.api.TracksRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

class PlaylistViewModel(): ViewModel() {

    private val playlistRepository: PlaylistsRepository = Creator.getPlaylistsRepository(viewModelScope)
    private val tracksRepository: TracksRepository = Creator.getTracksRepository(viewModelScope)

    val playlists: Flow<List<Playlist>> = flow {
        val collectedPlaylists = mutableListOf<Playlist>()
        playlistRepository.getAllPlaylists().collect { playlist ->
            collectedPlaylists.addAll(playlist)
            emit(collectedPlaylists.toList())
        }
    }

    val favoriteList: Flow<List<Track>> = tracksRepository.getFavoriteTracks()

    fun createNewPlaylist(name: String, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            playlistRepository.addNewPlaylist(name = name, description = description)
        }
    }

    suspend fun insertTrackToPlaylist(track: Track, playlistId: Long) {
        tracksRepository.insertTrackToPlaylist(track = track, playlistId = playlistId)
    }

    suspend fun toggleFavorite(track: Track, isFavorite: Boolean) {
        tracksRepository.updateTrackFavoriteStatus(track = track, isFavorite = isFavorite)
    }

    suspend fun deleteTrackFromPlaylist(track: Track) {
        tracksRepository.deleteTrackFromPlaylist(track = track)
    }

    suspend fun deletePlaylistById(id: Long) {
        tracksRepository.deleteTracksByPlaylistId(playlistId = id)
        playlistRepository.deletePlaylistById(id = id)
    }

    fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return playlistRepository.getPlaylist(playlistId = playlistId)
    }

    suspend fun isExist(track: Track): Track? {
        return tracksRepository.getTrackByNameAndArtist(track = track).firstOrNull()
    }
}