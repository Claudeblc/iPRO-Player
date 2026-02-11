package com.ipro2.iptv.models

data class Movie(
    val id: String,
    val title: String,
    val poster: String,
    val year: String,
    val rating: String,
    val categoryId: String,
    val url: String
)
