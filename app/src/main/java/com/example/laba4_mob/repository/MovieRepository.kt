package com.example.laba4_mob.repository

import com.example.laba4_mob.data.AppDatabase
import com.example.laba4_mob.data.MovieEntity
import com.example.laba4_mob.model.MovieItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MovieRepository(private val database: AppDatabase) {

    fun getAllMovies(): Flow<List<MovieItem>> {
        return database.movieDao().getAllMovies().map { entities ->
            entities.map { it.toMovieItem() }
        }
    }

    suspend fun insertMovie(movieItem: MovieItem) {
        database.movieDao().insertMovie(MovieEntity.fromMovieItem(movieItem))
    }

    suspend fun updateMovie(movieItem: MovieItem) {
        database.movieDao().updateMovie(MovieEntity.fromMovieItem(movieItem))
    }

    suspend fun deleteMovie(movieItem: MovieItem) {
        database.movieDao().deleteMovie(MovieEntity.fromMovieItem(movieItem))
    }

    suspend fun getNextId(): Int {
        val maxId = database.movieDao().getMaxId()
        return (maxId ?: 0) + 1
    }
}