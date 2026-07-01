package com.example.pokedexapp

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.sqlite.SQLiteQueryBuilder
import android.net.Uri
import android.provider.BaseColumns

class PokemonProvider : ContentProvider() {

    private lateinit var dbHelper: PokemonDbHelper

    companion object {
        private const val POKEMONS = 1
        private const val POKEMON_ID = 2

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(PokemonContract.AUTHORITY, "pokemons", POKEMONS)
            addURI(PokemonContract.AUTHORITY, "pokemons/#", POKEMON_ID)
        }
    }

    override fun onCreate(): Boolean {
        dbHelper = PokemonDbHelper(context!!)
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val db = dbHelper.readableDatabase
        val queryBuilder = SQLiteQueryBuilder().apply {
            tables = PokemonContract.PokemonEntry.TABLE_NAME
        }

        val cursor: Cursor = when (uriMatcher.match(uri)) {
            POKEMONS -> queryBuilder.query(
                db, projection, selection, selectionArgs, null, null,
                sortOrder ?: "${PokemonContract.PokemonEntry.COLUMN_NAME} ASC"
            )
            POKEMON_ID -> {
                val id = ContentUris.parseId(uri)
                queryBuilder.appendWhere("${BaseColumns._ID} = $id")
                queryBuilder.query(db, projection, selection, selectionArgs, null, null, sortOrder)
            }
            else -> throw IllegalArgumentException("URI desconhecida: $uri")
        }
        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    override fun getType(uri: Uri): String {
        return when (uriMatcher.match(uri)) {
            POKEMONS -> PokemonContract.CONTENT_TYPE_DIR
            POKEMON_ID -> PokemonContract.CONTENT_TYPE_ITEM
            else -> throw IllegalArgumentException("URI desconhecida: $uri")
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (uriMatcher.match(uri) != POKEMONS) {
            throw IllegalArgumentException("Insert não suportado para: $uri")
        }
        val db = dbHelper.writableDatabase
        val id = db.insert(PokemonContract.PokemonEntry.TABLE_NAME, null, values)
        if (id <= 0) return null
        context?.contentResolver?.notifyChange(uri, null)
        return ContentUris.withAppendedId(PokemonContract.CONTENT_URI, id)
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        val db = dbHelper.writableDatabase
        val count = when (uriMatcher.match(uri)) {
            POKEMONS -> db.update(PokemonContract.PokemonEntry.TABLE_NAME, values, selection, selectionArgs)
            POKEMON_ID -> {
                val id = ContentUris.parseId(uri)
                db.update(
                    PokemonContract.PokemonEntry.TABLE_NAME, values,
                    "${BaseColumns._ID} = ?", arrayOf(id.toString())
                )
            }
            else -> throw IllegalArgumentException("URI desconhecida: $uri")
        }
        if (count > 0) context?.contentResolver?.notifyChange(uri, null)
        return count
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val db = dbHelper.writableDatabase
        val count = when (uriMatcher.match(uri)) {
            POKEMONS -> db.delete(PokemonContract.PokemonEntry.TABLE_NAME, selection, selectionArgs)
            POKEMON_ID -> {
                val id = ContentUris.parseId(uri)
                db.delete(
                    PokemonContract.PokemonEntry.TABLE_NAME,
                    "${BaseColumns._ID} = ?", arrayOf(id.toString())
                )
            }
            else -> throw IllegalArgumentException("URI desconhecida: $uri")
        }
        if (count > 0) context?.contentResolver?.notifyChange(uri, null)
        return count
    }
}
