package com.example.basemovies

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "saved_movies")
@TypeConverters(MovieConverter::class)
data class MovieEntity(
    @PrimaryKey val imdbID: String,
    val title: String,
    val year: String,
    val genre: Array<String>,
    val plot: String
)