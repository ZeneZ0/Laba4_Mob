package com.example.laba4_mob

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.laba4_mob.model.MovieItem
import com.example.laba4_mob.model.WatchStatus
import com.example.laba4_mob.ui.theme.Laba4_MobTheme

class StatsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val movies = intent.getSerializableExtra("MOVIES_LIST") as? ArrayList<MovieItem> ?: arrayListOf()

        setContent {
            Laba4_MobTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StatsScreen(
                        movies = movies,
                        onBack = { finish() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    movies: List<MovieItem>,
    onBack: () -> Unit
) {
    val watchedMovies = movies.filter { it.status == WatchStatus.WATCHED }
    val averageRating = if (watchedMovies.isNotEmpty()) {
        watchedMovies.map { it.rating }.average()
    } else 0.0

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Статистика", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Статистика
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Общая статистика:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Всего в списке: ${movies.size}")
                    Text("Просмотрено: ${watchedMovies.size}")
                    Text("Хочу посмотреть: ${movies.size - watchedMovies.size}")
                    Text("Средний рейтинг: ${"%.1f".format(averageRating)}/10")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Рекомендации
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Рекомендации:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (watchedMovies.isEmpty()) {
                        Text("Добавьте просмотренные фильмы для получения рекомендаций")
                    } else {
                        val topRated = watchedMovies.filter { it.rating >= 8 }
                        if (topRated.isNotEmpty()) {
                            Text("Вам нравятся фильмы с высоким рейтингом!")
                        } else {
                            Text("Попробуйте фильмы с рейтингом выше 8")
                        }
                    }
                }
            }
        }
    }
}