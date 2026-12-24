package com.netanel.bond.ui.favourites

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import coil3.request.error
import coil3.request.fallback
import coil3.request.placeholder
import com.netanel.bond.R
import com.netanel.bond.data.Book
import com.netanel.bond.data.CoverSize
import com.netanel.bond.data.coverUrl
import com.netanel.bond.databinding.ItemBookBinding

class FavouritesAdapter(private val onBookClick: (Book) -> Unit) :
    ListAdapter<Book, FavouritesAdapter.BookViewHolder>(BookDiff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return BookViewHolder(ItemBookBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) = holder.bind(getItem(position))

    inner class BookViewHolder(private val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book) {
            binding.root.setOnClickListener { onBookClick(book) }
            // The same size as in the search results, so the cached image also works offline.
            binding.cover.load(book.coverUrl(CoverSize.Medium)) {
                placeholder(R.drawable.ic_book_placeholder)
                error(R.drawable.ic_book_placeholder)
                fallback(R.drawable.ic_book_placeholder)
            }
            binding.title.text = book.title
            binding.author.text = book.authors.firstOrNull()
                ?: binding.root.context.getString(R.string.unknown_author)
            // A recycled row may have been hidden by a book without a year.
            binding.year.isVisible = book.year != null
            binding.year.text = book.year?.toString()
        }
    }

    private object BookDiff : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(oldItem: Book, newItem: Book) = oldItem.key == newItem.key

        override fun areContentsTheSame(oldItem: Book, newItem: Book) = oldItem == newItem
    }
}
