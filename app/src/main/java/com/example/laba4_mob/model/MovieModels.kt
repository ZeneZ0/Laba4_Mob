package com.example.laba4_mob.model

import java.io.Serializable

// Модель данных для фильма/сериала
data class MovieItem(
    val id: Int,
    val title: String,
    val type: ContentType,
    val status: WatchStatus,
    var rating: Int = 0,
    var review: String = ""
) : Serializable

enum class ContentType : Serializable {
    MOVIE, SERIES
}

enum class WatchStatus : Serializable {
    WANT_TO_WATCH, WATCHED
}