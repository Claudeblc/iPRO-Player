package com.ipro2.iptv

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class MainActivity : FragmentActivity() {

    private lateinit var btnXtream: Button
    private lateinit var btnM3U: Button
    private lateinit var btnSettings: Button
    private lateinit var logoImage: ImageView
    private lateinit var versionText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
        animateLogo()
    }

    private fun initViews() {
        btnXtream = findViewById(R.id.btnXtream)
        btnM3U = findViewById(R.id.btnM3U)
        btnSettings = findViewById(R.id.btnSettings)
        logoImage = findViewById(R.id.logoImage)
        versionText = findViewById(R.id.versionText)

        versionText.text = "v${BuildConfig.VERSION_NAME}"
    }

    private fun setupListeners() {
        btnXtream.setOnClickListener {
            val intent = Intent(this, XtreamActivity::class.java)
            startActivity(intent)
        }

        btnM3U.setOnClickListener {
            val intent = Intent(this, M3UActivity::class.java)
            startActivity(intent)
        }

        btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        // Focus change listeners for TV navigation
        val focusListener = View.OnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                view.animate()
                    .scaleX(1.05f)
                    .scaleY(1.05f)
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

        btnXtream.onFocusChangeListener = focusListener
        btnM3U.onFocusChangeListener = focusListener
        btnSettings.onFocusChangeListener = focusListener
    }

    private fun animateLogo() {
        logoImage.animate()
            .alpha(1f)
            .setDuration(1000)
            .withStartAction {
                logoImage.alpha = 0f
            }
            .start()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }
}
