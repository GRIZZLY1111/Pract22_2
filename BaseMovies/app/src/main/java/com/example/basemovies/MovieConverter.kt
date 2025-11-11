package com.example.basemovies

import androidx.room.TypeConverter

class MovieConverter {
    @TypeConverter
    fun fromStringArray(value: Array<String>): String {
        return value.joinToString(",")
    }

    @TypeConverter
    fun toStringArray(value: String): Array<String> {
        return value.split(",").toTypedArray()
    }
}