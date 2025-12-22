package com.example.basemovies

import android.app.AlertDialog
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
import org.json.JSONObject

class MovieListFragment : Fragment() {

    private lateinit var etMovieTitle: EditText
    private lateinit var btnSearch: Button
    private lateinit var rvMovies: RecyclerView
    private lateinit var db: AppDatabase

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_movie_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etMovieTitle = view.findViewById(R.id.etMovieTitle)
        btnSearch = view.findViewById(R.id.btnSearch)
        rvMovies = view.findViewById(R.id.rvMovies)
        db = AppDatabase.getDatabase(requireContext())

        loadMovies()

        btnSearch.setOnClickListener {
            val title = etMovieTitle.text.toString().trim()
            if (title.isEmpty()) {
                Toast.makeText(context, R.string.error_empty_title, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            searchMovie(title)
        }
    }

    private fun searchMovie(title: String) {
        // Добавляем lang=ru для русского языка!
        val url = "http://www.omdbapi.com/?t=$title&apikey=c9f089cd&plot=full&lang=ru"
        Log.d("OMDb", "Запрос: $url")

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    val error = obj.optString("Error", null)
                    if (error != null) {
                        Toast.makeText(context, getString(R.string.error_not_found, error), Toast.LENGTH_LONG).show()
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
                    Toast.makeText(context, "Ошибка обработки данных", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e("OMDb", "Ошибка сети", error)
                Toast.makeText(context, getString(R.string.error_network, error.message ?: "неизвестно"), Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(requireContext()).add(request)
    }

    private fun loadMovies() {
        Thread {
            val movies = db.movieDao().getAllMovies()
            requireActivity().runOnUiThread {
                rvMovies.adapter = MovieAdapter(movies) { movie ->
                    showActionDialog(movie)
                }
                rvMovies.layoutManager = LinearLayoutManager(context)
            }
        }.start()
    }

    private fun showActionDialog(movie: MovieEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle(movie.title)
            .setItems(arrayOf("Редактировать", "Удалить", "Отмена")) { _, which ->
                when (which) {
                    0 -> {
                        // Редактировать
                        val fragment = MovieEditFragment()
                        val args = Bundle().apply {
                            putParcelable("movie", movie)
                        }
                        fragment.arguments = args
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, fragment)
                            .addToBackStack(null)
                            .commit()
                    }
                    1 -> {
                        Thread {
                            db.movieDao().deleteMovie(movie)
                            requireActivity().runOnUiThread {
                                loadMovies()
                                Toast.makeText(context, R.string.toast_deleted, Toast.LENGTH_SHORT).show()
                            }
                        }.start()
                    }
                    2 -> {
                    }
                }
            }
            .show()
    }
}