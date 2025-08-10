package com.example.sample.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sample.R
import com.example.sample.data.model.Photo

class PhotoAdapter(private val photos: List<Photo>) :
    RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {

    inner class PhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dateHeader: TextView = itemView.findViewById(R.id.dateHeader)
        val imageView: ImageView = itemView.findViewById(R.id.imageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_photo, parent, false)
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val currentPhoto = photos[position]

        // Show date header if first item or date is different from previous item
        if (position == 0 || currentPhoto.date != photos[position - 1].date) {
            holder.dateHeader.visibility = View.VISIBLE
            holder.dateHeader.text = currentPhoto.date
        } else {
            holder.dateHeader.visibility = View.GONE
        }

        // Load image (e.g., with Glide/Picasso)
        Glide.with(holder.itemView.context)
            .load(currentPhoto.imageUrl)
            .into(holder.imageView)
    }

    override fun getItemCount(): Int = photos.size
}
