package com.example.sample.data.model

sealed class PhotoItem {
    data class Header(val date: String) : PhotoItem()
    data class PhotoData(val imageUrl: String) : PhotoItem()
}
