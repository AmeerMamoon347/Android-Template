package com.example.sample.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sample.R
import com.example.sample.data.model.PhotoItem

class SectionPhotoAdapter(private val items: List<PhotoItem>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val VIEW_TYPE_HEADER = 0
    private val VIEW_TYPE_PHOTO = 1

    inner class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dateHeader: TextView = view.findViewById(R.id.dateHeader)
    }

    inner class PhotoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imageView)
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is PhotoItem.Header -> VIEW_TYPE_HEADER
            is PhotoItem.PhotoData -> VIEW_TYPE_PHOTO
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_HEADER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_header, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_photo_grid, parent, false)
            PhotoViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is PhotoItem.Header -> (holder as HeaderViewHolder).dateHeader.text = item.date
            is PhotoItem.PhotoData -> {
                val photoHolder = holder as PhotoViewHolder
                Glide.with(photoHolder.itemView.context)
                    .load(item.imageUrl)
                    .into(photoHolder.imageView)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
