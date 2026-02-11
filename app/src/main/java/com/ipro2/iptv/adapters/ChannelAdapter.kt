package com.ipro2.iptv.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ipro2.iptv.R
import com.ipro2.iptv.models.Channel

class ChannelAdapter(
    private val channels: List<Channel>,
    private val onChannelClick: (Channel) -> Unit
) : RecyclerView.Adapter<ChannelAdapter.ChannelViewHolder>() {

    inner class ChannelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val channelLogo: ImageView = itemView.findViewById(R.id.channelLogo)
        val channelName: TextView = itemView.findViewById(R.id.channelName)
        val focusOverlay: View = itemView.findViewById(R.id.focusOverlay)

        init {
            itemView.setOnClickListener {
                onChannelClick(channels[adapterPosition])
            }

            itemView.setOnFocusChangeListener { _, hasFocus ->
                focusOverlay.visibility = if (hasFocus) View.VISIBLE else View.INVISIBLE
                if (hasFocus) {
                    itemView.animate()
                        .scaleX(1.05f)
                        .scaleY(1.05f)
                        .setDuration(150)
                        .start()
                } else {
                    itemView.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(150)
                        .start()
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_channel, parent, false)
        return ChannelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        val channel = channels[position]
        
        if (channel.icon.isNotEmpty()) {
            holder.channelName.visibility = View.GONE
            holder.channelLogo.visibility = View.VISIBLE
            Glide.with(holder.itemView.context)
                .load(channel.icon)
                .placeholder(R.drawable.ic_live)
                .into(holder.channelLogo)
        } else {
            holder.channelLogo.visibility = View.GONE
            holder.channelName.visibility = View.VISIBLE
            holder.channelName.text = channel.name
        }
    }

    override fun getItemCount(): Int = channels.size
}
