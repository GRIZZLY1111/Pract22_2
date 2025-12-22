package com.example.basemovies

import androidx.room.*

@Dao
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertMovie(movie: MovieEntity)

    @Query("SELECT * FROM saved_movies")
    fun getAllMovies(): List<MovieEntity>

    @Delete
    fun deleteMovie(movie: MovieEntity)

    @Update
    fun updateMovie(movie: MovieEntity)
}