package com.example.pokedexapp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns

class PokemonDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "pokedex.db"
        const val DATABASE_VERSION = 1
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE ${PokemonContract.PokemonEntry.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${PokemonContract.PokemonEntry.COLUMN_NAME} TEXT NOT NULL,
                ${PokemonContract.PokemonEntry.COLUMN_TYPE} TEXT NOT NULL,
                ${PokemonContract.PokemonEntry.COLUMN_DESCRIPTION} TEXT,
                ${PokemonContract.PokemonEntry.COLUMN_IMAGE_URL} TEXT,
                ${PokemonContract.PokemonEntry.COLUMN_IS_FAVORITE} INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${PokemonContract.PokemonEntry.TABLE_NAME}")
        onCreate(db)
    }
}
