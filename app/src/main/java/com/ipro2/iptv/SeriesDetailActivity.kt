package com.ipro2.iptv

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SeriesDetailActivity : FragmentActivity() {

    private lateinit var seriesPoster: ImageView
    private lateinit var seriesTitle: TextView
    private lateinit var seriesInfo: TextView
    private lateinit var seriesPlot: TextView
    private lateinit var recyclerSeasons: RecyclerView
    private lateinit var recyclerEpisodes: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnBack: Button

    private var serverUrl: String = ""
    private var username: String = ""
    private var password: String = ""
    private var seriesId: String = ""

    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_series_detail)

        serverUrl = intent.getStringExtra("server_url") ?: ""
        username = intent.getStringExtra("username") ?: ""
        password = intent.getStringExtra("password") ?: ""
        seriesId = intent.getStringExtra("series_id") ?: ""

        initViews()
        loadSeriesInfo()
    }

    private fun initViews() {
        seriesPoster = findViewById(R.id.seriesPoster)
        seriesTitle = findViewById(R.id.seriesTitle)
        seriesInfo = findViewById(R.id.seriesInfo)
        seriesPlot = findViewById(R.id.seriesPlot)
        recyclerSeasons = findViewById(R.id.recyclerSeasons)
        recyclerEpisodes = findViewById(R.id.recyclerEpisodes)
        progressBar = findViewById(R.id.progressBar)
        btnBack = findViewById(R.id.btnBack)

        recyclerSeasons.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerEpisodes.layoutManager = LinearLayoutManager(this)

        btnBack.setOnClickListener { finish() }
    }

    private fun loadSeriesInfo() {
        showLoading(true)

        coroutineScope.launch {
            try {
                val seriesInfo = withContext(Dispatchers.IO) {
                    fetchSeriesInfo()
                }

                displaySeriesInfo(seriesInfo)
            } catch (e: Exception) {
                seriesTitle.text = "Erreur: ${e.message}"
            } finally {
                showLoading(false)
            }
        }
    }

    private fun fetchSeriesInfo(): JSONObject {
        val url = "$serverUrl/player_api.php?username=$username&password=$password&action=get_series_info&series_id=$seriesId"
        val response = makeRequest(url)
        return JSONObject(response)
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

    private fun displaySeriesInfo(info: JSONObject) {
        val infoObj = info.optJSONObject("info")
        
        seriesTitle.text = infoObj?.optString("name", "Série")
        seriesInfo.text = "${infoObj?.optString("genre", "")} | ${infoObj?.optString("releaseDate", "")}"
        seriesPlot.text = infoObj?.optString("plot", "")

        val cover = infoObj?.optString("cover", "")
        if (cover?.isNotEmpty() == true) {
            Glide.with(this)
                .load(cover)
                .into(seriesPoster)
        }

        // Parse episodes by season
        val episodesArray = info.optJSONArray("episodes")
        val seasonsMap = mutableMapOf<String, MutableList<Episode>>()

        if (episodesArray != null) {
            for (i in 0 until episodesArray.length()) {
                val epObj = episodesArray.getJSONObject(i)
                val season = epObj.optString("season", "1")
                
                val episode = Episode(
                    id = epObj.optString("id"),
                    title = epObj.optString("title"),
                    episodeNum = epObj.optString("episode_num"),
                    containerExtension = epObj.optString("container_extension", "mp4")
                )

                if (!seasonsMap.containsKey(season)) {
                    seasonsMap[season] = mutableListOf()
                }
                seasonsMap[season]?.add(episode)
            }
        }

        // Setup seasons adapter
        val seasons = seasonsMap.keys.sorted()
        setupSeasonsAdapter(seasons, seasonsMap)
    }

    private fun setupSeasonsAdapter(seasons: List<String>, seasonsMap: Map<String, List<Episode>>) {
        // Show first season by default
        if (seasons.isNotEmpty()) {
            showEpisodes(seasonsMap[seasons[0]] ?: emptyList())
        }
    }

    private fun showEpisodes(episodes: List<Episode>) {
        // Simple adapter for episodes
        recyclerEpisodes.adapter = object : RecyclerView.Adapter<EpisodeViewHolder>() {
            override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): EpisodeViewHolder {
                val view = layoutInflater.inflate(android.R.layout.simple_list_item_2, parent, false)
                return EpisodeViewHolder(view)
            }

            override fun onBindViewHolder(holder: EpisodeViewHolder, position: Int) {
                val episode = episodes[position]
                holder.title.text = "Ep. ${episode.episodeNum}: ${episode.title}"
                holder.subtitle.text = ""
                
                holder.itemView.setOnClickListener {
                    playEpisode(episode)
                }
            }

            override fun getItemCount() = episodes.size
        }
    }

    private fun playEpisode(episode: Episode) {
        val url = "$serverUrl/series/$username/$password/${episode.id}.${episode.containerExtension}"
        val intent = Intent(this, PlayerActivity::class.java).apply {
            putExtra("title", episode.title)
            putExtra("url", url)
            putExtra("type", "vod")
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

    data class Episode(
        val id: String,
        val title: String,
        val episodeNum: String,
        val containerExtension: String
    )

    class EpisodeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(android.R.id.text1)
        val subtitle: TextView = itemView.findViewById(android.R.id.text2)
    }
}
