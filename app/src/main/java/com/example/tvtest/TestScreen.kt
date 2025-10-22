package com.example.tvtest

import androidx.compose.foundation.background

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.graphics.graphicsLayer
import androidx.tv.material3.Card
import androidx.tv.material3.Text

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.focusProperties

import kotlinx.coroutines.launch

import com.example.tvtest.domain.model.Movie
import com.example.tvtest.domain.model.MovieCategory
import com.example.tvtest.presentation.TestScreenState
import com.example.tvtest.presentation.TestViewModel

import com.example.tvtest.data.FakeMovieRepository

@Composable
fun TestScreen() {
    val factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            return TestViewModel(FakeMovieRepository()) as T
        }
    }
    val viewModel: TestViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMovieCategories()
    }

    when (val currentState = state) {
        is TestScreenState.Loading -> {
            // Можно показать индикатор загрузки
            Text(text = "Loading...")
        }

        is TestScreenState.Loaded -> {
            CategoryList(
                featuredMovies = currentState.featuredMovies,
                categories = currentState.categories
            )
        }

        is TestScreenState.Error -> {
            // Можно показать сообщение об ошибке
            Text(text = "Error: ${currentState.message}")
        }
    }
}

@Composable
fun CategoryList(featuredMovies: List<Movie>, categories: List<MovieCategory>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        //verticalArrangement = Arrangement.spacedBy(32.dp),
        //contentPadding = PaddingValues(bottom = 108.dp),
    ) {
//        item(contentType = "FeaturedMoviesCarousel") {
//            FeaturedMoviesCarousel(
//                movies = featuredMovies,
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(324.dp)
//            )
//        }

        items(categories) { category ->
            MovieCategoryRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillParentMaxHeight(), category = category
            )
        }
    }
}

@Composable
fun FeaturedMoviesCarousel(movies: List<Movie>, modifier: Modifier = Modifier) {
    LazyRow(modifier = modifier) {
        items(movies) { movie ->
            FeaturedMovieCard(movie = movie)
        }
    }
}

@Composable
fun FeaturedMovieCard(movie: Movie) {
    Card(
        onClick = { },
        modifier = Modifier
            .width(250.dp)
            .height(300.dp)
            .padding(end = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(Color.DarkGray)
            )
            Text(
                text = movie.title,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Composable
fun MovieCategoryRow(modifier: Modifier, category: MovieCategory) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    Column(
        modifier = modifier
            .focusGroup()
            .bringIntoViewRequester(bringIntoViewRequester)
            .padding(16.dp)
    ) {
        Text(text = category.title, modifier = Modifier.padding(bottom = 8.dp))
        LazyRow(
            modifier = Modifier.graphicsLayer {
                clip = false

            }.focusProperties {
                onEnter = {
                    coroutineScope.launch {
                        //Toast.makeText(context, "@@@@", Toast.LENGTH_SHORT).show()
                        bringIntoViewRequester.bringIntoView()
                    }
                }
            }
//                .onFocusChanged {
//                if (it.hasFocus) {
//                    coroutineScope.launch {
//                        Toast.makeText(context, "@@@@", Toast.LENGTH_SHORT).show()
//                        bringIntoViewRequester.bringIntoView()
//                    }
//                }
//            }
        ) {
            items(category.movies) { movie ->
                MovieCard(movie = movie)
            }
        }
    }
}

@Composable
fun MovieCard(movie: Movie) {

    //Fix {Полное решение для корректного скролла}
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()

    Card(
        onClick = { },
        modifier = Modifier.padding(end = 16.dp)
            .width(220.dp).aspectRatio(1 / 1.5f)
            .graphicsLayer { clip = false }

            .bringIntoViewRequester(bringIntoViewRequester)
            .padding(horizontal = 16.dp /*This padding fix scale size*/, vertical = 8.dp)
            .onFocusChanged { state ->
                if (state.isFocused) {
                    coroutineScope.launch {
                        bringIntoViewRequester.bringIntoView()
                    }
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.Gray) // Placeholder for the image
            )
            Text(
                text = movie.title,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}