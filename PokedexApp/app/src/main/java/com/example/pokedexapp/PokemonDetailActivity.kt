package com.example.pokedexapp

import android.content.ContentUris
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PokemonDetailActivity : AppCompatActivity() {

    private var currentPokemon: Pokemon? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pokemon_detail)

        // Recebendo o id via Intent + getIntExtra (par do putExtra da MainActivity)
        val pokemonId = intent.getIntExtra("pokemonId", -1)

        val textName: TextView = findViewById(R.id.textDetailName)
        val textType: TextView = findViewById(R.id.textDetailType)
        val textDescription: TextView = findViewById(R.id.textDetailDescription)
        val imageDetail: ImageView = findViewById(R.id.imageDetail)
        val buttonFavorite: Button = findViewById(R.id.buttonFavorite)
        val buttonDelete: Button = findViewById(R.id.buttonDelete)

        CoroutineScope(Dispatchers.Main).launch {
            val pokemon = withContext(Dispatchers.IO) {
                val uri = ContentUris.withAppendedId(PokemonContract.CONTENT_URI, pokemonId.toLong())
                contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) Pokemon.fromCursor(cursor) else null
                }
            }

            if (pokemon == null) {
                finish()
                return@launch
            }

            currentPokemon = pokemon
            textName.text = pokemon.name
            textType.text = pokemon.type
            textDescription.text = pokemon.description
            buttonFavorite.text = if (pokemon.isFavorite) "Remover dos favoritos" else "Favoritar"

            Glide.with(this@PokemonDetailActivity)
                .load(pokemon.imageUrl.ifBlank { null })
                .placeholder(R.drawable.ic_pokeball)
                .error(R.drawable.ic_pokeball)
                .circleCrop()
                .into(imageDetail)
        }

        buttonFavorite.setOnClickListener {
            val pokemon = currentPokemon ?: return@setOnClickListener
            val updated = pokemon.copy(isFavorite = !pokemon.isFavorite)

            CoroutineScope(Dispatchers.Main).launch {
                withContext(Dispatchers.IO) {
                    val uri = ContentUris.withAppendedId(PokemonContract.CONTENT_URI, updated.id.toLong())
                    contentResolver.update(uri, updated.toContentValues(), null, null)
                }
                currentPokemon = updated
                buttonFavorite.text = if (updated.isFavorite) "Remover dos favoritos" else "Favoritar"

                if (updated.isFavorite) {
                    // Disparando o broadcast quando o Pokémon é favoritado
                    val broadcastIntent = Intent(FavoriteReceiver.ACTION_POKEMON_FAVORITED)
                    broadcastIntent.putExtra(FavoriteReceiver.EXTRA_NAME, updated.name)
                    broadcastIntent.setPackage(packageName)
                    sendBroadcast(broadcastIntent)
                }
            }
        }

        buttonDelete.setOnClickListener {
            val pokemon = currentPokemon ?: return@setOnClickListener
            CoroutineScope(Dispatchers.Main).launch {
                withContext(Dispatchers.IO) {
                    val uri = ContentUris.withAppendedId(PokemonContract.CONTENT_URI, pokemon.id.toLong())
                    contentResolver.delete(uri, null, null)
                }
                finish()
            }
        }
    }
}
