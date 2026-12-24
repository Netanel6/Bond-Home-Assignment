package com.netanel.bond.data

import com.netanel.bond.BuildConfig

enum class CoverSize(val code: String) {
    Medium("M"),
    Large("L"),
}

/**
 * `default=false` makes the server answer 404 for a missing cover. Without it the server returns
 * 200 with a blank image, and the UI could not tell that it should show a placeholder.
 */
fun Book.coverUrl(size: CoverSize): String? =
    coverId?.let { "${BuildConfig.COVERS_BASE_URL}b/id/$it-${size.code}.jpg?default=false" }
