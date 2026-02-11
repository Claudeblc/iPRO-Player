package com.ipro2.iptv

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity

class SettingsActivity : FragmentActivity() {

    private lateinit var btnClearCache: Button
    private lateinit var btnClearData: Button
    private lateinit var btnAbout: Button
    private lateinit var btnBack: Button
    private lateinit var tvVersion: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnClearCache = findViewById(R.id.btnClearCache)
        btnClearData = findViewById(R.id.btnClearData)
        btnAbout = findViewById(R.id.btnAbout)
        btnBack = findViewById(R.id.btnBack)
        tvVersion = findViewById(R.id.tvVersion)

        tvVersion.text = "Version ${BuildConfig.VERSION_NAME}"
    }

    private fun setupListeners() {
        btnClearCache.setOnClickListener {
            clearCache()
        }

        btnClearData.setOnClickListener {
            clearAllData()
        }

        btnAbout.setOnClickListener {
            showAbout()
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

        btnClearCache.onFocusChangeListener = focusListener
        btnClearData.onFocusChangeListener = focusListener
        btnAbout.onFocusChangeListener = focusListener
        btnBack.onFocusChangeListener = focusListener
    }

    private fun clearCache() {
        try {
            cacheDir.deleteRecursively()
            Toast.makeText(this, "Cache effacé", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearAllData() {
        try {
            getSharedPreferences("xtream_prefs", MODE_PRIVATE).edit().clear().apply()
            getSharedPreferences("m3u_prefs", MODE_PRIVATE).edit().clear().apply()
            cacheDir.deleteRecursively()
            Toast.makeText(this, "Toutes les données ont été effacées", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAbout() {
        Toast.makeText(this, "iPRO² Player v${BuildConfig.VERSION_NAME}\nDéveloppé par iPRO² Team", Toast.LENGTH_LONG).show()
    }
}
