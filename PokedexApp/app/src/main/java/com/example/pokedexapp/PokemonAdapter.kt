package com.example.pokedexapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PokemonAdapter(
    private var items: List<Pokemon>,
    private val onClick: (Pokemon) -> Unit
) : RecyclerView.Adapter<PokemonAdapter.PokemonViewHolder>() {

    class PokemonViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.textName)
        val type: TextView = view.findViewById(R.id.textType)
        val favoriteIcon: TextView = view.findViewById(R.id.textFavoriteIcon)
        val image: ImageView = view.findViewById(R.id.imagePokemon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pokemon, parent, false)
        return PokemonViewHolder(view)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        val pokemon = items[position]
        holder.name.text = pokemon.name
        holder.type.text = pokemon.type
        holder.favoriteIcon.text = if (pokemon.isFavorite) "★" else ""

        Glide.with(holder.image.context)
            .load(pokemon.imageUrl.ifBlank { null })
            .placeholder(R.drawable.ic_pokeball)
            .error(R.drawable.ic_pokeball)
            .circleCrop()
            .into(holder.image)

        holder.itemView.setOnClickListener { onClick(pokemon) }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Pokemon>) {
        items = newItems
        notifyDataSetChanged()
    }
}
