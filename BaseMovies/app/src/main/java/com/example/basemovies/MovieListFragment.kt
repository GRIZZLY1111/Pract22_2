package com.example.basemovies

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.snackbar.Snackbar
import org.json.JSONObject

class MovieListFragment : Fragment() {

    private lateinit var etMovieTitle: EditText
    private lateinit var btnSearch: Button
    private lateinit var rvMovies: RecyclerView
    private lateinit var coordinator: View
    private lateinit var db: AppDatabase

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_movie_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etMovieTitle = view.findViewById(R.id.etMovieTitle)
        btnSearch = view.findViewById(R.id.btnSearch)
        rvMovies = view.findViewById(R.id.rvMovies)
        coordinator = view
        db = AppDatabase.getDatabase(requireContext())

        loadMovies()

        btnSearch.setOnClickListener {
            val title = etMovieTitle.text.toString().trim()
            if (title.isEmpty()) {
                showError(getString(R.string.error_empty_title))
                return@setOnClickListener
            }
            searchMovie(title)
        }
    }

    private fun searchMovie(title: String) {
        val url = "http://www.omdbapi.com/?t=$title&apikey=c9f089cd&plot=full"
        Log.d("OMDb", "Запрос: $url")

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    val error = obj.optString("Error", null)
                    if (error != null) {
                        showError(getString(R.string.error_not_found, error))
                        return@StringRequest
                    }

                    val movie = MovieEntity(
                        imdbID = obj.getString("imdbID"),
                        title = obj.getString("Title"),
                        year = obj.getString("Year"),
                        genre = obj.getString("Genre").split(", ").toTypedArray(),
                        plot = obj.getString("Plot")
                    )

                    Thread {
                        db.movieDao().insertMovie(movie)
                        requireActivity().runOnUiThread {
                            Toast.makeText(context, getString(R.string.toast_saved, movie.title), Toast.LENGTH_SHORT).show()
                            loadMovies()
                        }
                    }.start()
                } catch (e: Exception) {
                    Log.e("OMDb", "Ошибка парсинга", e)
                    showError("Ошибка обработки данных")
                }
            },
            { error ->
                Log.e("OMDb", "Ошибка сети", error)
                showError(getString(R.string.error_network, error.message ?: "неизвестно"))
            }
        )

        Volley.newRequestQueue(requireContext()).add(request)
    }

    private fun loadMovies() {
        Thread {
            val movies = db.movieDao().getAllMovies()
            requireActivity().runOnUiThread {
                rvMovies.adapter = MovieAdapter(movies) { movie ->
                    AlertDialog.Builder(requireContext())
                        .setTitle(R.string.dialog_delete_title)
                        .setMessage(movie.title)
                        .setPositiveButton(R.string.yes) { _, _ ->
                            Thread {
                                db.movieDao().deleteMovie(movie)
                                requireActivity().runOnUiThread {
                                    loadMovies()
                                    Toast.makeText(context, R.string.toast_deleted, Toast.LENGTH_SHORT).show()
                                }
                            }.start()
                        }
                        .setNegativeButton(R.string.no, null)
                        .show()
                }
                rvMovies.layoutManager = LinearLayoutManager(context)
            }
        }.start()
    }

    private fun showError(message: String) {
        Snackbar.make(coordinator, message, Snackbar.LENGTH_LONG)
            .setTextColor(Color.RED)
            .show()
    }
}