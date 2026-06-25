package com.example.android_first_app.ui.detail

import com.example.android_first_app.data.MovieDetailDto

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val movie: MovieDetailDto) : DetailUiState
    data class Error(val message: String) : DetailUiState
}
