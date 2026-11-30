package com.practicum.playlist_maker_android_meshorer.data.network

import com.practicum.playlist_maker_android_meshorer.domain.api.NetworkClient
import com.practicum.playlist_maker_android_meshorer.data.dto.TracksSearchResponse
import com.practicum.playlist_maker_android_meshorer.data.dto.TracksSearchRequest
import com.practicum.playlist_maker_android_meshorer.domain.api.TracksRepository
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    private val database: DataBaseMock
) : TracksRepository {

    override suspend fun searchTracks(expression: String): List<Track> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        if (response.resultCode != 200) {
            throw IOException("Ошибка запроса: ${response.resultCode}")
        }
        return (response as TracksSearchResponse).results.map {
            Track(
                id = it.trackId ?: 0L,
                trackName = it.trackName ?: "",
                artistName = it.artistName ?: "",
                trackTime = formatTrackTime(it.trackTimeMillis),
                image = it.artworkUrl100 ?: "",
                isFavorite = false,
                playlistId = 0
            )
        }
    }

    private fun formatTrackTime(millis: Long?): String {
        val totalSeconds = (millis ?: 0L) / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }

    override fun getTrackByNameAndArtist(track: Track): Flow<Track?> {
        return database.getTrackByNameAndArtist(track)
    }

    override suspend fun insertTrackToPlaylist(track: Track, playlistId: Long) {
        database.insertTrack(track.copy(playlistId = playlistId))
    }

    override suspend fun deleteTrackFromPlaylist(track: Track) {
        database.insertTrack(track.copy(playlistId = 0))
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        database.insertTrack(track.copy(isFavorite = isFavorite))
    }

    override fun deleteTracksByPlaylistId(playlistId: Long) {
        database.deleteTracksByPlaylistId(playlistId)
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return database.getFavoriteTracks()
    }
}