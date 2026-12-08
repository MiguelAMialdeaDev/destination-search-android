package com.miguelmialdea.destinationsearch.feature.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.miguelmialdea.destinationsearch.R
import com.miguelmialdea.destinationsearch.ui.components.CenteredMessage
import com.miguelmialdea.destinationsearch.ui.components.ErrorContent
import com.miguelmialdea.destinationsearch.ui.components.LoadingContent
import com.miguelmialdea.destinationsearch.ui.theme.DestinationSearchTheme

@Composable
fun SearchScreen(
    query: String,
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onDestinationClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Scaffold(modifier = modifier) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text(stringResource(R.string.search_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            when (state) {
                SearchUiState.Idle -> CenteredMessage(R.string.search_hint)

                SearchUiState.Loading -> LoadingContent(stringResource(R.string.search_loading))

                is SearchUiState.Empty -> CenteredMessage(R.string.search_empty, state.query)

                is SearchUiState.Error -> ErrorContent(state.messageRes, onRetry)

                is SearchUiState.Success -> DestinationList(state.items, onDestinationClick)
            }
        }
    }
}

@Composable
private fun DestinationList(items: List<DestinationItemUi>, onDestinationClick: (Long) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(items, key = { it.id }) { item ->
            ListItem(
                onClick = { onDestinationClick(item.id) },
                supportingContent = item.subtitle?.let { subtitle -> { Text(subtitle) } }
            ) {
                Text(item.title)
            }
            HorizontalDivider()
        }
    }
}

@PreviewLightDark
@Composable
private fun SearchScreenSuccessPreview() {
    DestinationSearchTheme {
        SearchScreen(
            query = "madrid",
            state = SearchUiState.Success(
                listOf(
                    DestinationItemUi(1, "Madrid", "Comunidad Autónoma de Madrid, España"),
                    DestinationItemUi(2, "Madridejos", "Castilla-La Mancha, España")
                )
            ),
            onQueryChange = {},
            onRetry = {},
            onDestinationClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun SearchScreenEmptyPreview() {
    DestinationSearchTheme {
        SearchScreen(
            query = "zzzz",
            state = SearchUiState.Empty("zzzz"),
            onQueryChange = {},
            onRetry = {},
            onDestinationClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun SearchScreenErrorPreview() {
    DestinationSearchTheme {
        SearchScreen(
            query = "madrid",
            state = SearchUiState.Error(R.string.error_network),
            onQueryChange = {},
            onRetry = {},
            onDestinationClick = {}
        )
    }
}
