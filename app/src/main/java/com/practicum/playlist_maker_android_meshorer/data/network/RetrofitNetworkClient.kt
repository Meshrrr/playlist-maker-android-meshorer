package com.practicum.playlist_maker_android_meshorer.data.network

import com.practicum.playlist_maker_android_meshorer.data.dto.BaseResponse
import com.practicum.playlist_maker_android_meshorer.data.dto.TracksSearchRequest
import com.practicum.playlist_maker_android_meshorer.data.dto.TracksSearchResponse
import com.practicum.playlist_maker_android_meshorer.domain.api.NetworkClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitNetworkClient : NetworkClient {

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val iTunesApi: ITunesApi = retrofit.create(ITunesApi::class.java)

    override fun doRequest(dto: Any): BaseResponse {
        if (dto !is TracksSearchRequest) {
            return BaseResponse().apply { resultCode = 400 }
        }

        val response = try {
            iTunesApi.search(dto.expression).execute()
        } catch (e: Exception) {
            return BaseResponse().apply { resultCode = 500 }
        }

        val body = response.body() ?: TracksSearchResponse()
        return body.apply { resultCode = response.code() }
    }

    private companion object {
        const val BASE_URL = "https://itunes.apple.com/"
    }
}
