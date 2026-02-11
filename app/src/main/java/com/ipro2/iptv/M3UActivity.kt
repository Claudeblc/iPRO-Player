package com.ipro2.iptv

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class M3UActivity : FragmentActivity() {

    private lateinit var etM3uUrl: EditText
    private lateinit var btnLoad: Button
    private lateinit var btnBack: Button
    private lateinit var btnBrowse: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView

    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())
    private val PICK_FILE_REQUEST = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_m3u)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etM3uUrl = findViewById(R.id.etM3uUrl)
        btnLoad = findViewById(R.id.btnLoad)
        btnBack = findViewById(R.id.btnBack)
        btnBrowse = findViewById(R.id.btnBrowse)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
    }

    private fun setupListeners() {
        btnLoad.setOnClickListener {
            loadM3UPlaylist()
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnBrowse.setOnClickListener {
            browseFile()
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

        btnLoad.onFocusChangeListener = focusListener
        btnBack.onFocusChangeListener = focusListener
        btnBrowse.onFocusChangeListener = focusListener
    }

    private fun browseFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, PICK_FILE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                loadM3UFromUri(uri)
            }
        }
    }

    private fun loadM3UFromUri(uri: Uri) {
        showLoading(true)
        tvStatus.text = "Chargement du fichier..."

        coroutineScope.launch {
            try {
                val content = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                }

                if (content.isNotEmpty()) {
                    saveAndNavigate(content)
                } else {
                    tvStatus.text = "Fichier vide"
                    Toast.makeText(this@M3UActivity, "Fichier vide ou inaccessible", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                tvStatus.text = "Erreur: ${e.message}"
                Toast.makeText(this@M3UActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun loadM3UPlaylist() {
        val m3uUrl = etM3uUrl.text.toString().trim()

        if (m3uUrl.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer une URL M3U", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)
        tvStatus.text = "Chargement de la playlist..."

        coroutineScope.launch {
            try {
                val content = withContext(Dispatchers.IO) {
                    downloadM3U(m3uUrl)
                }

                if (content.isNotEmpty()) {
                    saveAndNavigate(content)
                } else {
                    tvStatus.text = "Playlist vide"
                    Toast.makeText(this@M3UActivity, "Playlist vide ou inaccessible", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                tvStatus.text = "Erreur: ${e.message}"
                Toast.makeText(this@M3UActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                showLoading(false)
            }
        }
    }

    private fun downloadM3U(urlString: String): String {
        return try {
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 15000
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    private fun saveAndNavigate(content: String) {
        val prefs = getSharedPreferences("m3u_prefs", MODE_PRIVATE)
        prefs.edit().putString("playlist_content", content).apply()

        tvStatus.text = "Playlist chargée!"
        
        val intent = Intent(this, M3UDashboardActivity::class.java)
        startActivity(intent)
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnLoad.isEnabled = !show
    }

    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
    }
}
