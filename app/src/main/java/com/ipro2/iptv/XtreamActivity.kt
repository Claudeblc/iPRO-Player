package com.ipro2.iptv

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class XtreamActivity : FragmentActivity() {

    private lateinit var etServerUrl: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnConnect: Button
    private lateinit var btnBack: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView

    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_xtream)

        initViews()
        setupListeners()
        loadSavedCredentials()
    }

    private fun initViews() {
        etServerUrl = findViewById(R.id.etServerUrl)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnConnect = findViewById(R.id.btnConnect)
        btnBack = findViewById(R.id.btnBack)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
    }

    private fun setupListeners() {
        btnConnect.setOnClickListener {
            connectToXtream()
        }

        btnBack.setOnClickListener {
            finish()
        }

        // Focus animation
        val focusListener = View.OnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                view.animate()
                    .scaleX(1.02f)
                    .scaleY(1.02f)
                    .setDuration(150)
                    .start()
            } else {
                view.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(150)
                    .start()
            }
        }

        btnConnect.onFocusChangeListener = focusListener
        btnBack.onFocusChangeListener = focusListener
    }

    private fun loadSavedCredentials() {
        val prefs = getSharedPreferences("xtream_prefs", MODE_PRIVATE)
        etServerUrl.setText(prefs.getString("server_url", ""))
        etUsername.setText(prefs.getString("username", ""))
        etPassword.setText(prefs.getString("password", ""))
    }

    private fun saveCredentials(serverUrl: String, username: String, password: String) {
        val prefs = getSharedPreferences("xtream_prefs", MODE_PRIVATE)
        prefs.edit().apply {
            putString("server_url", serverUrl)
            putString("username", username)
            putString("password", password)
            apply()
        }
    }

    private fun connectToXtream() {
        val serverUrl = etServerUrl.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (serverUrl.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)
        tvStatus.text = "Connexion en cours..."

        coroutineScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    testXtreamConnection(serverUrl, username, password)
                }

                if (result) {
                    saveCredentials(serverUrl, username, password)
                    tvStatus.text = "Connecté avec succès!"
                    
                    // Navigate to Dashboard
                    val intent = Intent(this@XtreamActivity, DashboardActivity::class.java).apply {
                        putExtra("server_url", serverUrl)
                        putExtra("username", username)
                        putExtra("password", password)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    tvStatus.text = "Échec de connexion"
                    Toast.makeText(this@XtreamActivity, "Identifiants incorrects", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                tvStatus.text = "Erreur: ${e.message}"
                Toast.makeText(this@XtreamActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun testXtreamConnection(serverUrl: String, username: String, password: String): Boolean {
        return try {
            val baseUrl = serverUrl.trimEnd('/')
            val apiUrl = "$baseUrl/player_api.php?username=$username&password=$password"
            
            val url = URL(apiUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("Accept", "application/json")
            }

            val responseCode = connection.responseCode
            if (responseCode == 200) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(response)
                json.has("user_info") && json.getJSONObject("user_info").optString("status") == "Active"
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnConnect.isEnabled = !show
    }

    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
    }
}
