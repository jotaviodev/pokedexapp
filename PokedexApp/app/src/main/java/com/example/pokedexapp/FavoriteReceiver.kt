package com.example.pokedexapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class FavoriteReceiver(private val onFavorited: (String) -> Unit) : BroadcastReceiver() {

    companion object {
        const val ACTION_POKEMON_FAVORITED = "com.example.pokedexapp.POKEMON_FAVORITED"
        const val EXTRA_NAME = "name"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_POKEMON_FAVORITED) {
            val name = intent.getStringExtra(EXTRA_NAME) ?: return
            onFavorited(name)
        }
    }
}
