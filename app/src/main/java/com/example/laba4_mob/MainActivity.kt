package com.example.laba4_mob

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.laba4_mob.data.AppDatabase
import com.example.laba4_mob.model.*
import com.example.laba4_mob.repository.MovieRepository
import com.example.laba4_mob.ui.theme.Laba4_MobTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var movieRepository: MovieRepository

    private val detailActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val updatedMovie = result.data?.getSerializableExtra("UPDATED_MOVIE") as? MovieItem
            updatedMovie?.let { movie ->
                lifecycleScope.launch {
                    movieRepository.updateMovie(movie)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Инициализируем базу данных и репозиторий
        val database = AppDatabase.getInstance(this)
        movieRepository = MovieRepository(database)

        setContent {
            Laba4_MobTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MovieApp(
                        movieRepository = movieRepository,
                        onNavigateToDetail = { movie ->
                            val intent = Intent(this, DetailActivity::class.java)
                            intent.putExtra("MOVIE_ITEM", movie)
                            detailActivityLauncher.launch(intent)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieApp(
    movieRepository: MovieRepository,
    onNavigateToDetail: (MovieItem) -> Unit
) {
    var movieTitle by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(ContentType.MOVIE) }
    var selectedStatus by remember { mutableStateOf(WatchStatus.WANT_TO_WATCH) }
    var showMenu by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val movies by movieRepository.getAllMovies().collectAsState(initial = emptyList())
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Мои фильмы и сериалы",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    // Навигационное меню
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Меню")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Статистика") },
                            onClick = {
                                showMenu = false
                                val intent = Intent(context, StatsActivity::class.java)
                                intent.putExtra("MOVIES_LIST", ArrayList(movies))
                                context.startActivity(intent)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Star, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("О приложении") },
                            onClick = {
                                showMenu = false
                                showAboutDialog = true
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Info, contentDescription = null)
                            }
                        )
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
            // Поле ввода для названия
            OutlinedTextField(
                value = movieTitle,
                onValueChange = { movieTitle = it },
                label = { Text("Введите название фильма или сериала") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // RadioButton для выбора типа контента
            Text("Тип контента:", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedType == ContentType.MOVIE,
                        onClick = { selectedType = ContentType.MOVIE }
                    )
                    Text("Фильм", modifier = Modifier.padding(start = 4.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedType == ContentType.SERIES,
                        onClick = { selectedType = ContentType.SERIES }
                    )
                    Text("Сериал", modifier = Modifier.padding(start = 4.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // RadioButton для статуса просмотра
            Text("Статус просмотра:", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedStatus == WatchStatus.WANT_TO_WATCH,
                        onClick = { selectedStatus = WatchStatus.WANT_TO_WATCH }
                    )
                    Text("Хочу посмотреть", modifier = Modifier.padding(start = 4.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedStatus == WatchStatus.WATCHED,
                        onClick = { selectedStatus = WatchStatus.WATCHED }
                    )
                    Text("Просмотрено", modifier = Modifier.padding(start = 4.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка добавления
            Button(
                onClick = {
                    if (movieTitle.isNotBlank()) {
                        coroutineScope.launch {
                            val nextId = movieRepository.getNextId()
                            val newMovie = MovieItem(
                                id = nextId,
                                title = movieTitle,
                                type = selectedType,
                                status = selectedStatus
                            )
                            movieRepository.insertMovie(newMovie)
                            movieTitle = ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = movieTitle.isNotBlank()
            ) {
                Text("Добавить в список")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Список фильмов/сериалов
            Text(
                "Мой список (${movies.size}):",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (movies.isEmpty()) {
                Text(
                    "Список пустой. Добавьте первый фильм или сериал!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = movies,
                        key = { it.id }
                    ) { movie ->
                        MovieItemCard(
                            movie = movie,
                            onRemove = {
                                coroutineScope.launch {
                                    movieRepository.deleteMovie(movie)
                                }
                            },
                            onStatusChange = { newStatus ->
                                coroutineScope.launch {
                                    val updatedMovie = movie.copy(status = newStatus)
                                    movieRepository.updateMovie(updatedMovie)
                                }
                            },
                            onEdit = { onNavigateToDetail(movie) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    // Диалог "О приложении"
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("О приложении") },
            text = {
                Text("Приложение для отслеживания фильмов и сериалов.\n\n" +
                        "Функции:\n" +
                        "• Добавление фильмов и сериалов\n" +
                        "• Выставление оценок и отзывов\n" +
                        "• Отслеживание статуса просмотра\n" +
                        "• Статистика и рекомендации")
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieItemCard(
    movie: MovieItem,
    onRemove: () -> Unit,
    onStatusChange: (WatchStatus) -> Unit,
    onEdit: () -> Unit
) {
    Card(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (movie.status) {
                WatchStatus.WANT_TO_WATCH -> MaterialTheme.colorScheme.secondaryContainer
                WatchStatus.WATCHED -> MaterialTheme.colorScheme.primaryContainer
            }
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        movie.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (movie.rating > 0) {
                        Text(
                            "★ ${movie.rating}/10",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Бейдж типа контента
                Text(
                    when (movie.type) {
                        ContentType.MOVIE -> "ФИЛЬМ"
                        ContentType.SERIES -> "СЕРИАЛ"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (movie.review.isNotBlank()) {
                Text(
                    movie.review,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    when (movie.status) {
                        WatchStatus.WANT_TO_WATCH -> "Хочу посмотреть"
                        WatchStatus.WATCHED -> "Просмотрено"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = when (movie.status) {
                        WatchStatus.WANT_TO_WATCH -> MaterialTheme.colorScheme.secondary
                        WatchStatus.WATCHED -> MaterialTheme.colorScheme.primary
                    }
                )

                // Кнопка удаления
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// Создаем простой Preview без сложной логики
@Preview(showBackground = true)
@Composable
fun MovieAppPreview() {
    Laba4_MobTheme {
        // Простой Preview с фиксированными данными
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                "Мои фильмы и сериалы",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            MovieItemCard(
                movie = MovieItem(1, "Интерстеллар", ContentType.MOVIE, WatchStatus.WATCHED, 9, "Отличный фильм"),
                onRemove = {},
                onStatusChange = {},
                onEdit = {}
            )

            Spacer(modifier = Modifier.height(8.dp))

            MovieItemCard(
                movie = MovieItem(2, "Игра престолов", ContentType.SERIES, WatchStatus.WANT_TO_WATCH),
                onRemove = {},
                onStatusChange = {},
                onEdit = {}
            )
        }
    }
}

// Отдельный Preview для MovieItemCard
@Preview(showBackground = true)
@Composable
fun MovieItemCardPreview() {
    Laba4_MobTheme {
        MovieItemCard(
            movie = MovieItem(1, "Интерстеллар", ContentType.MOVIE, WatchStatus.WATCHED, 9, "Отличный научно-фантастический фильм с Мэттью Макконахи"),
            onRemove = {},
            onStatusChange = {},
            onEdit = {}
        )
    }
}