package com.example.basemovies

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MovieAdapter(
    private val movies: List<MovieEntity>,
    private val onItemLongClick: (MovieEntity) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleView: TextView = view.findViewById(R.id.inputTextView)
        val genreView: TextView = view.findViewById(R.id.dataTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
<<<<<<< HEAD
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.data_item, parent, false)
=======
        val view = LayoutInflater.from(parent.context).inflate(R.layout.data_item, parent, false)
>>>>>>> f83539282c8314e015dc3e0bcf638eda72005ec9
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.titleView.text = movie.title
        holder.genreView.text = movie.genre.joinToString(", ")
<<<<<<< HEAD

        holder.itemView.setOnLongClickListener {
            onItemLongClick(movie)
            true
        }
=======
        holder.itemView.setOnClickListener { onItemLongClick(movie) }
>>>>>>> f83539282c8314e015dc3e0bcf638eda72005ec9
    }

    override fun getItemCount() = movies.size
}