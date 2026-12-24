package com.netanel.bond.data

data class Book(
    val key: String,
    val title: String,
    val authors: List<String>,
    val year: Int?,
    val coverId: Long?,
)
