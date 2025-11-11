package com.example.basemovies

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.gson.Gson

data class UserCredentials(val username: String, val password: String)

class LoginFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val btnLogin = view.findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, R.string.error_empty_field, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Сохраняем как JSON в SharedPreferences
            val prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            val user = UserCredentials(username, password)
            val json = Gson().toJson(user)
            prefs.edit().putString("user_json", json).apply()

            // Переход к списку фильмов
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, MovieListFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}