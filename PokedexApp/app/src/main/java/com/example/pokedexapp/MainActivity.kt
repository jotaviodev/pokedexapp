package com.example.pokedexapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PokemonAdapter

    private val NOTIFICATION_CHANNEL_ID = "favorite_channel"

    private val favoriteReceiver = FavoriteReceiver { name ->
        showFavoriteNotification(name)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        createNotificationChannel()

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = PokemonAdapter(emptyList()) { pokemon ->
            val intent = Intent(this, PokemonDetailActivity::class.java)
            intent.putExtra("pokemonId", pokemon.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        val fab: FloatingActionButton = findViewById(R.id.fabAdd)
        fab.setOnClickListener {
            val intent = Intent(this, AddPokemonActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(
            favoriteReceiver,
            IntentFilter(FavoriteReceiver.ACTION_POKEMON_FAVORITED),
            android.content.Context.RECEIVER_NOT_EXPORTED
        )
        loadPokemons()
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(favoriteReceiver)
    }

    private fun loadPokemons() {
        CoroutineScope(Dispatchers.Main).launch {
            val list = withContext(Dispatchers.IO) {
                val pokemons = mutableListOf<Pokemon>()
                contentResolver.query(
                    PokemonContract.CONTENT_URI,
                    null, null, null, null
                )?.use { cursor ->
                    while (cursor.moveToNext()) {
                        pokemons.add(Pokemon.fromCursor(cursor))
                    }
                }
                pokemons
            }
            adapter.updateData(list)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Favoritos",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun showFavoriteNotification(name: String) {
        val builder = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.star_big_on)
            .setContentTitle("Favoritado!")
            .setContentText("$name foi adicionado aos favoritos")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        if (ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            androidx.core.app.NotificationManagerCompat.from(this).notify(1, builder.build())
        }
    }
}
