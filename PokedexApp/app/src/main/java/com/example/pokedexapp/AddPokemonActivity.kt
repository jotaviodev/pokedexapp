package com.example.pokedexapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddPokemonActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_pokemon)

        val editName: EditText = findViewById(R.id.editName)
        val editType: EditText = findViewById(R.id.editType)
        val editImageUrl: EditText = findViewById(R.id.editImageUrl)
        val editDescription: EditText = findViewById(R.id.editDescription)
        val imagePreview: ImageView = findViewById(R.id.imagePreview)
        val buttonSave: Button = findViewById(R.id.buttonSave)

        editImageUrl.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val url = editImageUrl.text.toString().trim()
                if (url.isNotEmpty()) {
                    Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.ic_pokeball)
                        .error(R.drawable.ic_pokeball)
                        .circleCrop()
                        .into(imagePreview)
                }
            }
        }

        buttonSave.setOnClickListener {
            val name = editName.text.toString().trim()
            val type = editType.text.toString().trim()
            val imageUrl = editImageUrl.text.toString().trim()
            val description = editDescription.text.toString().trim()

            if (name.isEmpty() || type.isEmpty()) {
                Toast.makeText(this, "Preencha nome e tipo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val pokemon = Pokemon(name = name, type = type, description = description, imageUrl = imageUrl)

            CoroutineScope(Dispatchers.Main).launch {
                withContext(Dispatchers.IO) {
                    contentResolver.insert(PokemonContract.CONTENT_URI, pokemon.toContentValues())
                }
                Toast.makeText(this@AddPokemonActivity, "Pokémon salvo!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
