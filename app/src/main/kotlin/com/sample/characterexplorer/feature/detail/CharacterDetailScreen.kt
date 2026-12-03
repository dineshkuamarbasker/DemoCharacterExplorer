package com.sample.characterexplorer.feature.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sample.characterexplorer.R
import com.sample.characterexplorer.domain.model.Character
import com.sample.characterexplorer.ui.common.labelRes
import com.sample.characterexplorer.ui.components.ErrorContent
import com.sample.characterexplorer.ui.components.LoadingContent
import com.sample.characterexplorer.ui.components.PreviewData
import com.sample.characterexplorer.ui.components.StatusIndicator
import com.sample.characterexplorer.ui.theme.CharacterExplorerTheme

@Composable
fun CharacterDetailScreen(
    characterId: Int,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharacterDetailViewModel =
        hiltViewModel<CharacterDetailViewModel, CharacterDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(characterId) },
        ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CharacterDetailContent(
        uiState = uiState,
        onNavigateUp = onNavigateUp,
        onToggleFavorite = viewModel::onToggleFavorite,
        onRetry = viewModel::onRetry,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailContent(
    uiState: CharacterDetailUiState,
    onNavigateUp: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    val title = (uiState as? CharacterDetailUiState.Success)?.character?.name
                        ?: stringResource(R.string.detail_title)
                    Text(text = title, maxLines = 1)
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_up),
                        )
                    }
                },
                actions = {
                    if (uiState is CharacterDetailUiState.Success) {
                        FavoriteButton(isFavorite = uiState.isFavorite, onClick = onToggleFavorite)
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (uiState) {
            CharacterDetailUiState.Loading -> LoadingContent(contentModifier)
            is CharacterDetailUiState.Error -> ErrorContent(uiState.message, onRetry, contentModifier)
            is CharacterDetailUiState.Success -> CharacterDetails(uiState.character, contentModifier)
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        if (isFavorite) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = stringResource(R.string.remove_from_favorites),
                tint = MaterialTheme.colorScheme.primary,
            )
        } else {
            Icon(
                imageVector = Icons.Filled.FavoriteBorder,
                contentDescription = stringResource(R.string.add_to_favorites),
            )
        }
    }
}

@Composable
private fun CharacterDetails(character: Character, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AsyncImage(
            model = character.imageUrl,
            contentDescription = character.name,
            placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
            error = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp)),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = character.name, style = MaterialTheme.typography.headlineMedium)
            StatusIndicator(status = character.status, species = character.species)
        }
        Column {
            DetailRow(label = R.string.detail_species, value = character.species)
            if (character.type.isNotBlank()) {
                DetailRow(label = R.string.detail_type, value = character.type)
            }
            DetailRow(label = R.string.detail_gender, value = stringResource(character.gender.labelRes))
            DetailRow(label = R.string.detail_origin, value = character.origin)
            DetailRow(label = R.string.detail_location, value = character.lastKnownLocation)
            DetailRow(label = R.string.detail_episodes, value = character.episodeCount.toString(), showDivider = false)
        }
    }
}

@Composable
private fun DetailRow(
    @StringRes label: Int,
    value: String,
    showDivider: Boolean = true,
) {
    ListItem(
        overlineContent = { Text(stringResource(label)) },
        headlineContent = { Text(value) },
    )
    if (showDivider) HorizontalDivider()
}

@Preview(showBackground = true)
@Composable
private fun CharacterDetailPreview() {
    CharacterExplorerTheme {
        CharacterDetailContent(
            uiState = CharacterDetailUiState.Success(PreviewData.characters.first(), isFavorite = true),
            onNavigateUp = {},
            onToggleFavorite = {},
            onRetry = {},
        )
    }
}
