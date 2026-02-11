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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ipro2.iptv.adapters.*
import com.ipro2.iptv.models.*
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class DashboardActivity : FragmentActivity() {

    private lateinit var tabLive: Button
    private lateinit var tabVod: Button
    private lateinit var tabSeries: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var recyclerCategories: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var tvWelcome: TextView

    private var serverUrl: String = ""
    private var username: String = ""
    private var password: String = ""
    private var currentTab = "live"

    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())

    private val liveChannels = mutableListOf<Channel>()
    private val vodMovies = mutableListOf<Movie>()
    private val seriesList = mutableListOf<Series>()
    private val categories = mutableListOf<Category>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        serverUrl = intent.getStringExtra("server_url") ?: ""
        username = intent.getStringExtra("username") ?: ""
        password = intent.getStringExtra("password") ?: ""

        initViews()
        setupTabs()
        setupRecyclerView()
        loadData()
    }

    private fun initViews() {
        tabLive = findViewById(R.id.tabLive)
        tabVod = findViewById(R.id.tabVod)
        tabSeries = findViewById(R.id.tabSeries)
        recyclerView = findViewById(R.id.recyclerView)
        recyclerCategories = findViewById(R.id.recyclerCategories)
        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvWelcome = findViewById(R.id.tvWelcome)

        tvWelcome.text = "Bienvenue, $username"
    }

    private fun setupTabs() {
        tabLive.setOnClickListener { switchTab("live") }
        tabVod.setOnClickListener { switchTab("vod") }
        tabSeries.setOnClickListener { switchTab("series") }
    }

    private fun switchTab(tab: String) {
        currentTab = tab
        
        // Update tab styles
        tabLive.setBackgroundResource(if (tab == "live") R.drawable.bg_tab_active else R.drawable.bg_tab_inactive)
        tabVod.setBackgroundResource(if (tab == "vod") R.drawable.bg_tab_active else R.drawable.bg_tab_inactive)
        tabSeries.setBackgroundResource(if (tab == "series") R.drawable.bg_tab_active else R.drawable.bg_tab_inactive)

        when (tab) {
            "live" -> showLiveChannels()
            "vod" -> showVodMovies()
            "series" -> showSeries()
        }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = GridLayoutManager(this, 4)
        recyclerCategories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
    }

    private fun loadData() {
        showLoading(true)

        coroutineScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    loadLiveChannels()
                    loadVodMovies()
                    loadSeries()
                    loadCategories()
                }
                switchTab("live")
            } catch (e: Exception) {
                tvEmpty.text = "Erreur: ${e.message}"
                tvEmpty.visibility = View.VISIBLE
            } finally {
                showLoading(false)
            }
        }
    }

    private fun loadLiveChannels() {
        val url = "$serverUrl/player_api.php?username=$username&password=$password&action=get_live_streams"
        val response = makeRequest(url)
        val jsonArray = JSONArray(response)

        liveChannels.clear()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            liveChannels.add(Channel(
                id = obj.optString("stream_id"),
                name = obj.optString("name"),
                icon = obj.optString("stream_icon"),
                categoryId = obj.optString("category_id"),
                url = "$serverUrl/live/$username/$password/${obj.optString("stream_id")}.ts"
            ))
        }
    }

    private fun loadVodMovies() {
        val url = "$serverUrl/player_api.php?username=$username&password=$password&action=get_vod_streams"
        val response = makeRequest(url)
        val jsonArray = JSONArray(response)

        vodMovies.clear()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            vodMovies.add(Movie(
                id = obj.optString("stream_id"),
                title = obj.optString("name"),
                poster = obj.optString("stream_icon"),
                year = obj.optString("year", "N/A"),
                rating = obj.optString("rating", "0"),
                categoryId = obj.optString("category_id"),
                url = "$serverUrl/movie/$username/$password/${obj.optString("stream_id")}.${obj.optString("container_extension", "mp4")}"
            ))
        }
    }

    private fun loadSeries() {
        val url = "$serverUrl/player_api.php?username=$username&password=$password&action=get_series"
        val response = makeRequest(url)
        val jsonArray = JSONArray(response)

        seriesList.clear()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            seriesList.add(Series(
                id = obj.optString("series_id"),
                title = obj.optString("name"),
                poster = obj.optString("cover"),
                genre = obj.optString("genre"),
                episodeCount = obj.optString("episode_count", "0"),
                categoryId = obj.optString("category_id")
            ))
        }
    }

    private fun loadCategories() {
        categories.clear()
        categories.add(Category("all", "Tout"))
        
        val url = "$serverUrl/player_api.php?username=$username&password=$password&action=get_live_categories"
        val response = makeRequest(url)
        val jsonArray = JSONArray(response)
        
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            categories.add(Category(
                id = obj.optString("category_id"),
                name = obj.optString("category_name")
            ))
        }
    }

    private fun makeRequest(urlString: String): String {
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection
        connection.apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Accept", "application/json")
        }
        return connection.inputStream.bufferedReader().use { it.readText() }
    }

    private fun showLiveChannels() {
        val adapter = ChannelAdapter(liveChannels) { channel ->
            playChannel(channel)
        }
        recyclerView.adapter = adapter
        tvEmpty.visibility = if (liveChannels.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showVodMovies() {
        val adapter = MovieAdapter(vodMovies) { movie ->
            playMovie(movie)
        }
        recyclerView.adapter = adapter
        tvEmpty.visibility = if (vodMovies.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showSeries() {
        val adapter = SeriesAdapter(seriesList) { series ->
            showSeriesDetail(series)
        }
        recyclerView.adapter = adapter
        tvEmpty.visibility = if (seriesList.isEmpty()) View.VISIBLE else View.GONE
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

    private fun playMovie(movie: Movie) {
        val intent = Intent(this, PlayerActivity::class.java).apply {
            putExtra("title", movie.title)
            putExtra("url", movie.url)
            putExtra("type", "vod")
            putExtra("poster", movie.poster)
        }
        startActivity(intent)
    }

    private fun showSeriesDetail(series: Series) {
        val intent = Intent(this, SeriesDetailActivity::class.java).apply {
            putExtra("series_id", series.id)
            putExtra("server_url", serverUrl)
            putExtra("username", username)
            putExtra("password", password)
        }
        startActivity(intent)
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
    }
}
