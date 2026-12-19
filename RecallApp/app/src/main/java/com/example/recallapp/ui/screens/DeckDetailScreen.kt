package com.example.recallapp.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.recallapp.data.Flashcard
import com.example.recallapp.data.SampleData
import com.example.recallapp.ui.components.EmptyState
import com.example.recallapp.ui.components.ErrorState
import com.example.recallapp.ui.components.SectionHeader
import com.example.recallapp.ui.components.StatPill
import com.example.recallapp.ui.theme.RecallAppTheme
import com.example.recallapp.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DeckDetailScreen(
    deckId: String,
    onBack: () -> Unit,
    onStudyClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DeckDetailViewModel = koinViewModel { parametersOf(deckId) }
) {
    val deck = SampleData.decks.firstOrNull { it.id == deckId }
    val limit = deck?.cardCount ?: 10
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(deckId) { viewModel.loadCards(limit) }

    DeckDetailContent(
        title = deck?.title ?: "Deck",
        uiState = uiState,
        onBack = onBack,
        onRetry = { viewModel.loadCards(limit) },
        onStudyClick = { onStudyClick(deckId) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckDetailContent(
    title: String,
    uiState: CardsUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onStudyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { padding ->
        when (uiState) {
            is CardsUiState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {
                    CircularProgressIndicator()
                }
            }
            is CardsUiState.Error -> {
                ErrorState(
                    message = uiState.message,
                    onRetry = onRetry,
                    modifier = Modifier.padding(padding)
                )
            }
            is CardsUiState.Success -> {
                val cards = uiState.cards
                if (cards.isEmpty()) {
                    EmptyState(
                        message = "No cards in this deck yet",
                        modifier = Modifier.padding(padding)
                    )
                } else {
                    Column(modifier = Modifier.padding(padding)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                            modifier = Modifier.padding(Spacing.md)
                        ) {
                            StatPill(label = "Cards", value = cards.size.toString())
                            StatPill(
                                label = "Authors",
                                value = cards.map { it.answer }.distinct().size.toString()
                            )
                        }
                        Button(
                            onClick = onStudyClick,
                            modifier = Modifier
                                .padding(horizontal = Spacing.md)
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Start studying")
                        }
                        SectionHeader(title = "All cards", subtitle = "Loaded from the internet")
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(cards, key = { it.id }) { card ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Spacing.sm)
                                ) {
                                    Text(
                                        text = card.question,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = card.answer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val previewCards = listOf(
    Flashcard("p-1", "p", "The only way to do great work is to love what you do.", "Steve Jobs"),
    Flashcard("p-2", "p", "Simplicity is the ultimate sophistication.", "Leonardo da Vinci")
)

@Preview(showBackground = true)
@Composable
private fun DeckDetailSuccessPreview() {
    RecallAppTheme {
        DeckDetailContent("Spanish Basics", CardsUiState.Success(previewCards), {}, {}, {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DeckDetailSuccessPreviewDark() {
    RecallAppTheme {
        DeckDetailContent("Spanish Basics", CardsUiState.Success(previewCards), {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun DeckDetailErrorPreview() {
    RecallAppTheme {
        DeckDetailContent("Spanish Basics", CardsUiState.Error("No internet connection."), {}, {}, {})
    }
}
