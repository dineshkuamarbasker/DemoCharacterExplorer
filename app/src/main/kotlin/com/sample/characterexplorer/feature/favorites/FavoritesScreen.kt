package com.sample.characterexplorer.feature.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.ui.components.CharacterCard
import com.sample.characterexplorer.ui.components.EmptyContent
import com.sample.characterexplorer.ui.components.LoadingContent
import com.sample.characterexplorer.ui.components.PreviewData
import com.sample.characterexplorer.ui.theme.CharacterExplorerTheme

@Composable
fun FavoritesScreen(
    onCharacterClick: (characterId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FavoritesContent(
        uiState = uiState,
        onCharacterClick = { onCharacterClick(it.id) },
        onRemoveFavorite = { viewModel.onRemoveFavorite(it.id) },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesContent(
    uiState: FavoritesUiState,
    onCharacterClick: (Character) -> Unit,
    onRemoveFavorite: (Character) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.favorites_title)) }) },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            FavoritesUiState.Loading -> LoadingContent(contentModifier)
            FavoritesUiState.Empty -> EmptyContent(
                message = R.string.favorites_empty,
                icon = Icons.Filled.FavoriteBorder,
                modifier = contentModifier,
            )
            is FavoritesUiState.Success -> LazyColumn(
                modifier = contentModifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = uiState.favorites, key = { it.id }) { character ->
                    CharacterCard(
                        character = character,
                        onClick = { onCharacterClick(character) },
                        modifier = Modifier.animateItem(),
                        trailingContent = {
                            IconButton(onClick = { onRemoveFavorite(character) }) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = stringResource(R.string.remove_from_favorites),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesContentPreview() {
    CharacterExplorerTheme {
        FavoritesContent(
            uiState = FavoritesUiState.Success(PreviewData.characters),
            onCharacterClick = {},
            onRemoveFavorite = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesEmptyPreview() {
    CharacterExplorerTheme {
        FavoritesContent(uiState = FavoritesUiState.Empty, onCharacterClick = {}, onRemoveFavorite = {})
    }
}
