package com.example.basemovies

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "saved_movies")
@TypeConverters(MovieConverter::class)
data class MovieEntity(
    @PrimaryKey val imdbID: String,
    val title: String,
    val year: String,
    val genre: Array<String>,
    var plot: String
) : Parcelable