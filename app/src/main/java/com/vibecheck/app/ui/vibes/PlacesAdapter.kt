package com.vibecheck.app.ui.vibes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vibecheck.app.data.model.Place
import com.vibecheck.app.databinding.ItemPlaceCardBinding

class PlacesAdapter(
    private val places: List<Place>,
    private val onClick: (Place) -> Unit
) : RecyclerView.Adapter<PlacesAdapter.PlaceViewHolder>() {

    inner class PlaceViewHolder(private val b: ItemPlaceCardBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(place: Place) {
            b.tvEmoji.text       = place.emoji
            b.tvName.text        = place.name
            b.tvArea.text        = place.area
            b.tvVibe.text        = place.currentVibe
            b.tvScore.text       = "${place.vibeScore} pts"
            b.tvUsers.text       = "👥 ${place.activeUsers}"
            b.progressScore.progress = minOf(place.vibeScore, 100)
            b.root.setOnClickListener { onClick(place) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        PlaceViewHolder(ItemPlaceCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: PlaceViewHolder, position: Int) =
        holder.bind(places[position])

    override fun getItemCount() = places.size
}
