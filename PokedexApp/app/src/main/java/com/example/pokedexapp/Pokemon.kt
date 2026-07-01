package com.example.pokedexapp

import android.content.ContentValues
import android.database.Cursor
import android.provider.BaseColumns

data class Pokemon(
    val id: Int = 0,
    val name: String,
    val type: String,
    val description: String,
    val imageUrl: String = "",
    val isFavorite: Boolean = false
) {

    fun toContentValues(): ContentValues = ContentValues().apply {
        put(PokemonContract.PokemonEntry.COLUMN_NAME, name)
        put(PokemonContract.PokemonEntry.COLUMN_TYPE, type)
        put(PokemonContract.PokemonEntry.COLUMN_DESCRIPTION, description)
        put(PokemonContract.PokemonEntry.COLUMN_IMAGE_URL, imageUrl)
        put(PokemonContract.PokemonEntry.COLUMN_IS_FAVORITE, if (isFavorite) 1 else 0)
    }

    companion object {
        fun fromCursor(cursor: Cursor): Pokemon = Pokemon(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(BaseColumns._ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(PokemonContract.PokemonEntry.COLUMN_NAME)),
            type = cursor.getString(cursor.getColumnIndexOrThrow(PokemonContract.PokemonEntry.COLUMN_TYPE)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(PokemonContract.PokemonEntry.COLUMN_DESCRIPTION)) ?: "",
            imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(PokemonContract.PokemonEntry.COLUMN_IMAGE_URL)) ?: "",
            isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(PokemonContract.PokemonEntry.COLUMN_IS_FAVORITE)) == 1
        )
    }
}
