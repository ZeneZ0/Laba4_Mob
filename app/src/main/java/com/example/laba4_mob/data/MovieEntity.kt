package com.example.laba4_mob.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.laba4_mob.model.ContentType
import com.example.laba4_mob.model.WatchStatus

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val type: ContentType,
    val status: WatchStatus,
    val rating: Int = 0,
    val review: String = ""
) {
    fun toMovieItem() = com.example.laba4_mob.model.MovieItem(
        id = id,
        title = title,
        type = type,
        status = status,
        rating = rating,
        review = review
    )

    companion object {
        fun fromMovieItem(movieItem: com.example.laba4_mob.model.MovieItem) = MovieEntity(
            id = movieItem.id,
            title = movieItem.title,
            type = movieItem.type,
            status = movieItem.status,
            rating = movieItem.rating,
            review = movieItem.review
        )
    }
}