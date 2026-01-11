package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class VideoAdapter(
    private val videos: MutableList<VideoItem>,
    private val onItemClick: (VideoItem) -> Unit    // callback khi click
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgThumbnail: ImageView = itemView.findViewById(R.id.imgThumbnail)
        val imgAvatar: ImageView = itemView.findViewById(R.id.imgAvatar)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvChannelName: TextView = itemView.findViewById(R.id.tvChannelName)

        init {
            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onItemClick(videos[pos])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_video, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val video = videos[position]

        holder.tvTitle.text = video.title
        holder.tvChannelName.text = video.channel

        Glide.with(holder.itemView.context)
            .load(video.thumbnailUrl)
            .into(holder.imgThumbnail)

        Glide.with(holder.itemView.context)
            .load(video.avatarUrl)
            .circleCrop()
            .into(holder.imgAvatar)
    }

    override fun getItemCount(): Int = videos.size

    fun setData(newVideos: List<VideoItem>) {
        videos.clear()
        videos.addAll(newVideos)
        notifyDataSetChanged()
    }
}
