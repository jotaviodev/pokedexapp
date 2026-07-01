package com.example.pokedexapp

import android.net.Uri
import android.provider.BaseColumns

object PokemonContract {

    const val AUTHORITY = "com.example.pokedexapp.provider"

    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/pokemons")

    const val CONTENT_TYPE_DIR = "vnd.android.cursor.dir/vnd.$AUTHORITY.pokemons"
    const val CONTENT_TYPE_ITEM = "vnd.android.cursor.item/vnd.$AUTHORITY.pokemons"

    object PokemonEntry : BaseColumns {
        const val TABLE_NAME = "pokemons"
        const val COLUMN_NAME = "name"
        const val COLUMN_TYPE = "type"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_IMAGE_URL = "image_url"
        const val COLUMN_IS_FAVORITE = "is_favorite"
    }
}
