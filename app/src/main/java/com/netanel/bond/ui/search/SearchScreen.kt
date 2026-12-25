package com.netanel.bond.ui.search

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.netanel.bond.R
import com.netanel.bond.data.Book
import com.netanel.bond.data.BookRepository.Companion.MIN_QUERY_LENGTH
import com.netanel.bond.data.CoverSize
import com.netanel.bond.data.SearchError
import com.netanel.bond.data.coverUrl
import com.netanel.bond.ui.theme.BondTheme
import com.netanel.bond.ui.theme.GradientButton
import com.netanel.bond.ui.theme.GradientTopBar
import kotlinx.coroutines.Dispatchers

@Composable
fun SearchScreenRoot(
    viewModel: SearchViewModel,
    onBookClick: (Book) -> Unit,
    onFavouritesClick: () -> Unit,
) {
    // Immediate dispatch keeps the text field's cursor in step with fast typing.
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    SearchScreen(state, viewModel::onEvent, onBookClick, onFavouritesClick)
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    onEvent: (SearchUiEvent) -> Unit,
    onBookClick: (Book) -> Unit,
    onFavouritesClick: () -> Unit,
) {
    Scaffold(topBar = { SearchTopBar(onFavouritesClick) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            SearchField(state.query) { onEvent(SearchUiEvent.QueryChanged(it)) }
            SearchContentArea(state, onRetry = { onEvent(SearchUiEvent.Retry) }, onBookClick)
        }
    }
}

@Composable
private fun SearchTopBar(onFavouritesClick: () -> Unit) {
    GradientTopBar(
        title = stringResource(R.string.search_title),
        actions = {
            IconButton(onClick = onFavouritesClick) {
                Icon(
                    painterResource(R.drawable.ic_favorite),
                    contentDescription = stringResource(R.string.favourites_title),
                )
            }
        },
    )
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        label = { Text(stringResource(R.string.search_field_label)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = if (query.isEmpty()) {
            null
        } else {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.search_clear),
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

@Composable
private fun SearchContentArea(
    state: SearchUiState,
    onRetry: () -> Unit,
    onBookClick: (Book) -> Unit,
) {
    when (val content = state.content) {
        SearchContent.Idle -> {
            val length = state.query.trim().length
            // A longer query that is still idle is waiting out the typing pause, so neither hint applies.
            when {
                length == 0 -> Message(stringResource(R.string.search_hint))
                length < MIN_QUERY_LENGTH ->
                    Message(stringResource(R.string.search_too_short, MIN_QUERY_LENGTH))
            }
        }

        SearchContent.Loading -> Loading()

        is SearchContent.Results -> Results(content.books, onBookClick)

        is SearchContent.Empty -> Message(stringResource(R.string.search_empty, content.query))

        is SearchContent.Error -> Message(
            stringResource(
                when (content.error) {
                    SearchError.Network -> R.string.search_error_network
                    SearchError.Server -> R.string.search_error_server
                },
            ),
            onRetry = onRetry,
        )
    }
}

/** Scrollable, so large font sizes never cut off a message or the Retry button. */
@Composable
private fun Centered(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        content()
    }
}

/** The spinner is named and announced, so TalkBack users know a search is running. */
@Composable
private fun Loading() {
    val label = stringResource(R.string.loading)
    Centered {
        CircularProgressIndicator(
            Modifier.semantics {
                contentDescription = label
                liveRegion = LiveRegionMode.Polite
            },
        )
    }
}

@Composable
private fun Message(text: String, onRetry: (() -> Unit)? = null) {
    Centered {
        Text(
            text,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null) {
            GradientButton(stringResource(R.string.retry), onRetry)
        }
    }
}

@Composable
private fun Results(books: List<Book>, onBookClick: (Book) -> Unit) {
    // The list leaves composition while loading, so every new search starts at the top.
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) focusManager.clearFocus()
    }
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        items(books, key = { it.key }) { book ->
            BookRow(book) {
                focusManager.clearFocus()
                onBookClick(book)
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun BookRow(book: Book, onClick: () -> Unit) {
    val placeholder = painterResource(R.drawable.ic_book_placeholder)
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            AsyncImage(
                model = book.coverUrl(CoverSize.Medium),
                contentDescription = null,
                modifier = Modifier.size(width = 56.dp, height = 80.dp),
                placeholder = placeholder,
                error = placeholder,
                fallback = placeholder,
                contentScale = ContentScale.Fit,
            )
        },
        headlineContent = {
            Text(book.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Column {
                Text(book.authors.firstOrNull() ?: stringResource(R.string.unknown_author))
                book.year?.let { Text(it.toString()) }
            }
        },
    )
}

private class SearchStates : PreviewParameterProvider<SearchUiState> {
    override val values = sequenceOf(
        SearchUiState(),
        SearchUiState("du"),
        SearchUiState("dune", SearchContent.Loading),
        SearchUiState(
            "dune",
            SearchContent.Results(
                listOf(
                    Book("1", "Dune", listOf("Frank Herbert"), 1965, null),
                    Book("2", "A very long title that needs two whole lines and more", emptyList(), null, null),
                ),
            ),
        ),
        SearchUiState("zzqx", SearchContent.Empty("zzqx")),
        SearchUiState("dune", SearchContent.Error(SearchError.Network)),
        SearchUiState("dune", SearchContent.Error(SearchError.Server)),
    )
}

@Preview
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(fontScale = 2f)
@Composable
private fun SearchScreenPreview(@PreviewParameter(SearchStates::class) state: SearchUiState) {
    BondTheme { SearchScreen(state, onEvent = {}, onBookClick = {}, onFavouritesClick = {}) }
}
