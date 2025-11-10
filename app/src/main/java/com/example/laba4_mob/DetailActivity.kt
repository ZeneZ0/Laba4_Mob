package com.example.laba4_mob

import android.content.Intent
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
import com.example.laba4_mob.model.ContentType
import com.example.laba4_mob.model.MovieItem
import com.example.laba4_mob.model.WatchStatus
import com.example.laba4_mob.ui.theme.Laba4_MobTheme

class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val movie = intent.getSerializableExtra("MOVIE_ITEM") as? MovieItem

        setContent {
            Laba4_MobTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MovieDetailScreen(
                        movie = movie,
                        onBack = { finish() },
                        onSave = { updatedMovie ->
                            val resultIntent = Intent().apply {
                                putExtra("UPDATED_MOVIE", updatedMovie)
                            }
                            setResult(RESULT_OK, resultIntent)
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    movie: MovieItem?,
    onBack: () -> Unit,
    onSave: (MovieItem) -> Unit
) {
    var title by remember { mutableStateOf(movie?.title ?: "") }
    var rating by remember { mutableStateOf(movie?.rating ?: 0) }
    var review by remember { mutableStateOf(movie?.review ?: "") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Детали фильма", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    movie?.let {
                        val updatedMovie = it.copy(
                            title = title,
                            rating = rating,
                            review = review
                        )
                        onSave(updatedMovie)
                    }
                }
            ) {
                Text("✓")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Рейтинг: $rating/10", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = rating.toFloat(),
                onValueChange = { rating = it.toInt() },
                valueRange = 0f..10f,
                steps = 9,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Отзыв:", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = review,
                onValueChange = { review = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                placeholder = { Text("Напишите ваш отзыв...") },
                singleLine = false
            )
        }
    }
}