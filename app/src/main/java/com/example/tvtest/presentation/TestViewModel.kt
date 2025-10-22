package com.example.tvtest.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tvtest.data.FakeMovieRepository
import com.example.tvtest.domain.MovieRepository
import com.example.tvtest.domain.model.MovieCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class TestScreenState {
    data object Loading : TestScreenState()
    data class Loaded(val featuredMovies: List<com.example.tvtest.domain.model.Movie>, val categories: List<MovieCategory>) : TestScreenState()
    data class Error(val message: String) : TestScreenState()
}

class TestViewModel(private val movieRepository: MovieRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<TestScreenState>(TestScreenState.Loading)
    val uiState: StateFlow<TestScreenState> = _uiState

    fun loadMovieCategories() {
        viewModelScope.launch {
            try {
                val categories = movieRepository.getMovieCategories()
                val featuredMovies = categories.firstOrNull()?.movies ?: emptyList()
                _uiState.value = TestScreenState.Loaded(featuredMovies, categories)
            } catch (e: Exception) {
                _uiState.value = TestScreenState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
