package com.example.basemovies

<<<<<<< HEAD
import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import kotlinx.parcelize.Parcelize

@Parcelize
=======
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

>>>>>>> f83539282c8314e015dc3e0bcf638eda72005ec9
@Entity(tableName = "saved_movies")
@TypeConverters(MovieConverter::class)
data class MovieEntity(
    @PrimaryKey val imdbID: String,
    val title: String,
    val year: String,
    val genre: Array<String>,
<<<<<<< HEAD
    var plot: String
) : Parcelable
=======
    val plot: String
)
>>>>>>> f83539282c8314e015dc3e0bcf638eda72005ec9
