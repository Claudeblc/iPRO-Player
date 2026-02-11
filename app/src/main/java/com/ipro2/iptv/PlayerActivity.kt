package com.ipro2.iptv

import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.android.exoplayer2.util.Util
import java.text.SimpleDateFormat
import java.util.*

class PlayerActivity : FragmentActivity() {

    private lateinit var playerView: PlayerView
    private lateinit var progressBar: ProgressBar
    private lateinit var channelInfoOverlay: LinearLayout
    private lateinit var errorOverlay: LinearLayout
    private lateinit var channelLogo: ImageView
    private lateinit var channelName: TextView
    private lateinit var channelCategory: TextView
    private lateinit var currentTime: TextView
    private lateinit var errorText: TextView
    private lateinit var retryButton: Button

    private var player: ExoPlayer? = null
    private var streamUrl: String = ""
    private var streamTitle: String = ""
    private var streamType: String = ""
    private var streamLogo: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        streamUrl = intent.getStringExtra("url") ?: ""
        streamTitle = intent.getStringExtra("title") ?: ""
        streamType = intent.getStringExtra("type") ?: "live"
        streamLogo = intent.getStringExtra("logo") ?: intent.getStringExtra("poster") ?: ""

        initViews()
        setupPlayer()
        showChannelInfo()
    }

    private fun initViews() {
        playerView = findViewById(R.id.playerView)
        progressBar = findViewById(R.id.progressBar)
        channelInfoOverlay = findViewById(R.id.channelInfoOverlay)
        errorOverlay = findViewById(R.id.errorOverlay)
        channelLogo = findViewById(R.id.channelLogo)
        channelName = findViewById(R.id.channelName)
        channelCategory = findViewById(R.id.channelCategory)
        currentTime = findViewById(R.id.currentTime)
        errorText = findViewById(R.id.errorText)
        retryButton = findViewById(R.id.retryButton)

        retryButton.setOnClickListener {
            errorOverlay.visibility = View.GONE
            setupPlayer()
        }
    }

    private fun setupPlayer() {
        progressBar.visibility = View.VISIBLE

        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(Util.getUserAgent(this, "iPRO2-Player"))
            .setAllowCrossProtocolRedirects(true)

        val mediaItem = MediaItem.fromUri(Uri.parse(streamUrl))

        player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                setMediaItem(mediaItem)
                prepare()
                play()

                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        when (state) {
                            Player.STATE_READY -> {
                                progressBar.visibility = View.GONE
                            }
                            Player.STATE_BUFFERING -> {
                                progressBar.visibility = View.VISIBLE
                            }
                            Player.STATE_ENDED -> {
                                if (streamType == "live") {
                                    retryPlayback()
                                }
                            }
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        progressBar.visibility = View.GONE
                        showError("Erreur de lecture: ${error.message}")
                    }
                })
            }

        playerView.player = player
    }

    private fun retryPlayback() {
        player?.let {
            it.seekTo(0)
            it.prepare()
            it.play()
        }
    }

    private fun showChannelInfo() {
        channelName.text = streamTitle
        channelCategory.text = if (streamType == "live") "Direct" else "VOD"
        currentTime.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        if (streamLogo.isNotEmpty()) {
            Glide.with(this)
                .load(streamLogo)
                .placeholder(R.drawable.ic_live)
                .into(channelLogo)
        }

        channelInfoOverlay.visibility = View.VISIBLE
        channelInfoOverlay.postDelayed({
            channelInfoOverlay.visibility = View.GONE
        }, 5000)
    }

    private fun showError(message: String) {
        errorText.text = message
        errorOverlay.visibility = View.VISIBLE
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER -> {
                showChannelInfo()
                return true
            }
            KeyEvent.KEYCODE_BACK -> {
                finish()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        player?.pause()
    }

    override fun onResume() {
        super.onResume()
        player?.play()
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
}
