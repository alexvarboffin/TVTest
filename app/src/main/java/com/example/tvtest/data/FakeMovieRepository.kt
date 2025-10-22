package com.example.tvtest.data

import com.example.tvtest.domain.MovieRepository
import com.example.tvtest.domain.model.Movie
import com.example.tvtest.domain.model.MovieCategory

class FakeMovieRepository : MovieRepository {
    override suspend fun getMovieCategories(): List<MovieCategory> {
        return listOf(
            MovieCategory(
                title = "Category 1",
                movies = (1..10).map {
                    Movie(
                        id = it,
                        title = "Movie $it",
                        imageUrl = ""
                    )
                }
            ),
            MovieCategory(
                title = "Category 2",
                movies = (6..10).map {
                    Movie(
                        id = it,
                        title = "Movie $it",
                        imageUrl = ""
                    )
                }
            ),
            MovieCategory(
                title = "Category 3",
                movies = (11..15).map {
                    Movie(
                        id = it,
                        title = "Movie $it",
                        imageUrl = ""
                    )
                }
            ),
            MovieCategory(
                title = "Category 4",
                movies = (16..20).map {
                    Movie(
                        id = it,
                        title = "Movie $it",
                        imageUrl = ""
                    )
                }
            ),
            MovieCategory(
                title = "Category 5",
                movies = (21..25).map {
                    Movie(
                        id = it,
                        title = "Movie $it",
                        imageUrl = ""
                    )
                }
            )
        )
    }
}
