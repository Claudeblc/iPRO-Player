package com.ipro2.iptv.models

data class Channel(
    val id: String,
    val name: String,
    val icon: String,
    val categoryId: String,
    val url: String
)
