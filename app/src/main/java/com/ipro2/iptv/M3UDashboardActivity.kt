package com.ipro2.iptv

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ipro2.iptv.adapters.ChannelAdapter
import com.ipro2.iptv.models.Channel

class M3UDashboardActivity : FragmentActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var btnBack: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var tvTitle: TextView

    private val channels = mutableListOf<Channel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        initViews()
        setupRecyclerView()
        loadM3UData()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        btnBack = findViewById(R.id.btnBack)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvTitle = findViewById(R.id.tvWelcome)

        tvTitle.text = "Playlist M3U"
        
        // Hide tabs for M3U
        findViewById<View>(R.id.tabLive).visibility = View.GONE
        findViewById<View>(R.id.tabVod).visibility = View.GONE
        findViewById<View>(R.id.tabSeries).visibility = View.GONE
        findViewById<View>(R.id.recyclerCategories).visibility = View.GONE

        btnBack.setOnClickListener { finish() }
        btnSearch.setOnClickListener { searchChannels() }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = GridLayoutManager(this, 4)
    }

    private fun loadM3UData() {
        showLoading(true)

        val prefs = getSharedPreferences("m3u_prefs", MODE_PRIVATE)
        val content = prefs.getString("playlist_content", "") ?: ""

        if (content.isEmpty()) {
            tvEmpty.text = "Aucune donnée"
            tvEmpty.visibility = View.VISIBLE
            showLoading(false)
            return
        }

        channels.clear()
        channels.addAll(parseM3U(content))

        showChannels(channels)
        showLoading(false)
    }

    private fun parseM3U(content: String): List<Channel> {
        val parsedChannels = mutableListOf<Channel>()
        val lines = content.lines()
        
        var currentName = ""
        var currentLogo = ""
        var currentGroup = ""

        for (line in lines) {
            val trimmed = line.trim()
            
            when {
                trimmed.startsWith("#EXTINF:") -> {
                    // Parse EXTINF line
                    val nameRegex = ",(.+)$".toRegex()
                    val nameMatch = nameRegex.find(trimmed)
                    currentName = nameMatch?.groupValues?.get(1) ?: "Unknown"
                    
                    // Extract logo
                    val logoRegex = "tvg-logo=\"([^\"]+)\"".toRegex()
                    val logoMatch = logoRegex.find(trimmed)
                    currentLogo = logoMatch?.groupValues?.get(1) ?: ""
                    
                    // Extract group
                    val groupRegex = "group-title=\"([^\"]+)\"".toRegex()
                    val groupMatch = groupRegex.find(trimmed)
                    currentGroup = groupMatch?.groupValues?.get(1) ?: ""
                }
                trimmed.startsWith("http") -> {
                    // This is the URL line
                    parsedChannels.add(Channel(
                        id = parsedChannels.size.toString(),
                        name = currentName,
                        icon = currentLogo,
                        categoryId = currentGroup,
                        url = trimmed
                    ))
                    // Reset
                    currentName = ""
                    currentLogo = ""
                    currentGroup = ""
                }
            }
        }

        return parsedChannels
    }

    private fun showChannels(channelList: List<Channel>) {
        val adapter = ChannelAdapter(channelList) { channel ->
            playChannel(channel)
        }
        recyclerView.adapter = adapter
        tvEmpty.visibility = if (channelList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun searchChannels() {
        val query = etSearch.text.toString().lowercase()
        if (query.isEmpty()) {
            showChannels(channels)
            return
        }

        val filtered = channels.filter { it.name.lowercase().contains(query) }
        showChannels(filtered)
    }

    private fun playChannel(channel: Channel) {
        val intent = Intent(this, PlayerActivity::class.java).apply {
            putExtra("title", channel.name)
            putExtra("url", channel.url)
            putExtra("type", "live")
            putExtra("logo", channel.icon)
        }
        startActivity(intent)
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }
}
