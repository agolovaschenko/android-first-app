package com.example.android_first_app.ui.list

import com.example.android_first_app.data.MovieDto

sealed interface MoviesUiState {
    data object Loading : MoviesUiState
    data class Success(val movies: List<MovieDto>) : MoviesUiState
    data class Error(val message: String) : MoviesUiState
}