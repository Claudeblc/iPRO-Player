package com.ipro2.iptv.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ipro2.iptv.R
import com.ipro2.iptv.models.Series

class SeriesAdapter(
    private val series: List<Series>,
    private val onSeriesClick: (Series) -> Unit
) : RecyclerView.Adapter<SeriesAdapter.SeriesViewHolder>() {

    inner class SeriesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val seriesPoster: ImageView = itemView.findViewById(R.id.seriesPoster)
        val seriesTitle: TextView = itemView.findViewById(R.id.seriesTitle)
        val seriesInfo: TextView = itemView.findViewById(R.id.seriesInfo)
        val episodeCount: TextView = itemView.findViewById(R.id.episodeCount)
        val focusOverlay: View = itemView.findViewById(R.id.focusOverlay)

        init {
            itemView.setOnClickListener {
                onSeriesClick(series[adapterPosition])
            }

            itemView.setOnFocusChangeListener { _, hasFocus ->
                focusOverlay.visibility = if (hasFocus) View.VISIBLE else View.INVISIBLE
                if (hasFocus) {
                    itemView.animate()
                        .scaleX(1.05f)
                        .scaleY(1.05f)
                        .setDuration(150)
                        .start()
                } else {
                    itemView.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(150)
                        .start()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeriesViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_series, parent, false)
        return SeriesViewHolder(view)
    }

    override fun onBindViewHolder(holder: SeriesViewHolder, position: Int) {
        val item = series[position]
        
        holder.seriesTitle.text = item.title
        holder.seriesInfo.text = item.genre
        holder.episodeCount.text = "${item.episodeCount} ép."

        if (item.poster.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(item.poster)
                .placeholder(R.drawable.ic_series)
                .into(holder.seriesPoster)
        }
    }

    override fun getItemCount(): Int = series.size
}
