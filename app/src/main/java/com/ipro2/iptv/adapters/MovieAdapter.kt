package com.ipro2.iptv.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ipro2.iptv.R
import com.ipro2.iptv.models.Movie

class MovieAdapter(
    private val movies: List<Movie>,
    private val onMovieClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moviePoster: ImageView = itemView.findViewById(R.id.moviePoster)
        val movieTitle: TextView = itemView.findViewById(R.id.movieTitle)
        val movieYear: TextView = itemView.findViewById(R.id.movieYear)
        val movieRating: TextView = itemView.findViewById(R.id.movieRating)
        val focusOverlay: View = itemView.findViewById(R.id.focusOverlay)

        init {
            itemView.setOnClickListener {
                onMovieClick(movies[adapterPosition])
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        
        holder.movieTitle.text = movie.title
        holder.movieYear.text = movie.year
        holder.movieRating.text = movie.rating

        if (movie.poster.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(movie.poster)
                .placeholder(R.drawable.ic_movie)
                .into(holder.moviePoster)
        }
    }

    override fun getItemCount(): Int = movies.size
}
