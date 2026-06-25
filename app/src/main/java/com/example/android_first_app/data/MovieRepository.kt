package com.example.android_first_app.data

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepository @Inject constructor(
    private val api: TmdbApi,
) {
    suspend fun getPopularMovies(): List<MovieDto> {
        return api.getPopularMovies().results
    }

    suspend fun getMovieDetails(id: Int): MovieDetailDto {
        return api.getMovieDetails(id)
    }
}