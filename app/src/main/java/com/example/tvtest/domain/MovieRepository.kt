package com.example.tvtest.domain

import com.example.tvtest.domain.model.MovieCategory

interface MovieRepository {
    suspend fun getMovieCategories(): List<MovieCategory>
}
