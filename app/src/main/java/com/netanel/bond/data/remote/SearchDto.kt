package com.netanel.bond.data.remote

import com.netanel.bond.data.Book
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The API returns more fields than the app needs, and its schema may grow. */
val openLibraryJson = Json { ignoreUnknownKeys = true }

/** [docs] has no default, so an unexpected body fails to parse instead of looking like "no results". */
@Serializable
data class SearchResponseDto(val docs: List<BookDto>)

@Serializable
data class BookDto(
    val key: String? = null,
    val title: String? = null,
    @SerialName("author_name") val authors: List<String>? = null,
    @SerialName("first_publish_year") val year: Int? = null,
    @SerialName("cover_i") val coverId: Long? = null,
)

/** Returns null for a book that cannot be identified or shown. */
fun BookDto.toBook(): Book? {
    if (key.isNullOrBlank() || title.isNullOrBlank()) return null
    return Book(
        key = key,
        title = title,
        authors = authors.orEmpty(),
        year = year,
        coverId = coverId?.takeIf { it > 0 },
    )
}
