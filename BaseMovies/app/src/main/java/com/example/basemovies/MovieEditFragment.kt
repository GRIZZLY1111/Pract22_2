package com.example.basemovies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class MovieEditFragment : Fragment() {

    private lateinit var movie: MovieEntity
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        movie = arguments?.getParcelable("movie")!!
        db = AppDatabase.getDatabase(requireContext())
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_movie_edit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvGenre = view.findViewById<TextView>(R.id.tvGenre)
        val etPlot = view.findViewById<EditText>(R.id.etPlot)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnBack = view.findViewById<Button>(R.id.btnBack)

        tvTitle.text = movie.title
        tvGenre.text = "Жанры: ${movie.genre.joinToString(", ")}"
        etPlot.setText(movie.plot)

        btnSave.setOnClickListener {
            val newPlot = etPlot.text.toString().trim()
            if (newPlot.isEmpty()) {
                Toast.makeText(context, "Сюжет не может быть пустым", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            movie.plot = newPlot

            Thread {
                db.movieDao().updateMovie(movie)
                requireActivity().runOnUiThread {
                    Toast.makeText(context, "Сюжет обновлён", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            }.start()
        }

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}