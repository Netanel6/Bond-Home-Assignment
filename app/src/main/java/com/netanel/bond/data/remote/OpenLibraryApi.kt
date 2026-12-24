package com.netanel.bond.data.remote

import com.netanel.bond.BuildConfig
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface OpenLibraryApi {

    /** The server rejects queries shorter than 3 characters with HTTP 422. */
    @Headers("User-Agent: ${BuildConfig.USER_AGENT}")
    @GET("search.json?fields=key,title,author_name,first_publish_year,cover_i&limit=50")
    suspend fun search(@Query("q") query: String): SearchResponseDto
}
