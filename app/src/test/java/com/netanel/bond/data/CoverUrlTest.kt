package com.netanel.bond.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoverUrlTest {

    private val book = Book("/works/OL1W", "Dune", listOf("Frank Herbert"), 1965, coverId = 42)

    @Test
    fun `builds a url for the requested size`() {
        assertEquals("https://covers.openlibrary.org/b/id/42-M.jpg?default=false", book.coverUrl(CoverSize.Medium))
        assertEquals("https://covers.openlibrary.org/b/id/42-L.jpg?default=false", book.coverUrl(CoverSize.Large))
    }

    @Test
    fun `book without a cover has no url`() {
        assertNull(book.copy(coverId = null).coverUrl(CoverSize.Medium))
    }
}
