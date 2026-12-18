package com.vfite.football.data.models

import kotlinx.datetime.Instant

data class NewsItem(
    val id: Long?,
    val title: String,
    val description: String,
    val link: String,
    val imageUrl: String,
    val pubDate: Instant?,
    val category: NewsCategory?
)
