package com.netanel.bond.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.netanel.bond.R
import com.netanel.bond.data.Book
import com.netanel.bond.data.CoverSize
import com.netanel.bond.data.coverUrl
import com.netanel.bond.ui.theme.BondTheme
import com.netanel.bond.ui.theme.GradientTopBar

@Composable
fun DetailScreenRoot(viewModel: DetailViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailScreen(state, viewModel::onEvent, onBack)
}

@Composable
fun DetailScreen(
    state: DetailUiState,
    onEvent: (DetailUiEvent) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            GradientTopBar(
                title = stringResource(R.string.detail_title),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
                actions = {
                    FavouriteToggle(state.isFavourite) { onEvent(DetailUiEvent.FavouriteChanged(it)) }
                },
            )
        },
    ) { padding ->
        BookDetails(state.book, Modifier.padding(padding))
    }
}

@Composable
private fun FavouriteToggle(isFavourite: Boolean?, onChange: (Boolean) -> Unit) {
    val checked = isFavourite == true
    IconToggleButton(checked = checked, onCheckedChange = onChange, enabled = isFavourite != null) {
        Icon(
            painterResource(if (checked) R.drawable.ic_favorite else R.drawable.ic_favorite_border),
            contentDescription = stringResource(
                if (checked) R.string.favourite_remove else R.string.favourite_add,
            ),
            // The default checked and disabled colours are invisible on the gradient.
            tint = colorResource(R.color.on_brand),
        )
    }
}

/** Scrollable, so long titles, many authors and large fonts are never cut off. */
@Composable
private fun BookDetails(book: Book, modifier: Modifier = Modifier) {
    val placeholder = painterResource(R.drawable.ic_book_placeholder)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The large cover is a separate download from the list thumbnail, so it can take a moment.
        SubcomposeAsyncImage(
            model = book.coverUrl(CoverSize.Large),
            contentDescription = null,
            modifier = Modifier.size(width = 200.dp, height = 300.dp),
            loading = {
                Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            },
            // Also covers a book without a cover id.
            error = { Image(placeholder, contentDescription = null) },
            contentScale = ContentScale.Fit,
        )
        Text(book.title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            book.authors.joinToString("\n").ifEmpty { stringResource(R.string.unknown_author) },
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        book.year?.let {
            Text(
                it.toString(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(fontScale = 2f)
@Composable
private fun DetailScreenPreview() {
    val book = Book("1", "Good Omens", listOf("Terry Pratchett", "Neil Gaiman"), 1990, null)
    BondTheme { DetailScreen(DetailUiState(book, isFavourite = true), onEvent = {}, onBack = {}) }
}

@Preview
@Composable
private fun DetailScreenMissingFieldsPreview() {
    val book = Book("2", "A book with nothing but a title", emptyList(), null, null)
    BondTheme { DetailScreen(DetailUiState(book), onEvent = {}, onBack = {}) }
}
