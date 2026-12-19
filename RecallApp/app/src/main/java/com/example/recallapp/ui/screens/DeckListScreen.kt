package com.example.recallapp.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.recallapp.R
import com.example.recallapp.data.SampleData
import com.example.recallapp.ui.components.DeckCard
import com.example.recallapp.ui.components.EmptyState
import com.example.recallapp.ui.components.ErrorState
import com.example.recallapp.ui.components.SectionHeader
import com.example.recallapp.ui.components.TagChip
import com.example.recallapp.ui.theme.RecallAppTheme
import com.example.recallapp.ui.theme.Spacing
import com.google.firebase.analytics.FirebaseAnalytics
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckListScreen(
    onDeckClick: (String) -> Unit,
    onWorkoutClick: () -> Unit = {},
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DeckListViewModel = koinViewModel()
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val uiState by viewModel.uiState.collectAsState()
    val analytics: FirebaseAnalytics = koinInject()

    LaunchedEffect(Unit) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, android.os.Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, "DeckListScreen")
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RecallIt") },
                actions = {
                    IconButton(onClick = onWorkoutClick) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Workout Timer")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.addDeck(
                        title = "Sample Deck ${System.currentTimeMillis() % 1000}",
                        category = if (selectedCategory == "All") "Languages" else selectedCategory,
                        cardCount = 10
                    )
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Deck")
            }
        },
        modifier = modifier
    ) { padding ->
        when (val state = uiState) {
            is DeckListUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is DeckListUiState.Error -> {
                ErrorState(
                    message = state.message,
                    onRetry = {},
                    modifier = Modifier.padding(padding)
                )
            }
            is DeckListUiState.Success -> {
                val decks = state.decks
                val filteredDecks = if (selectedCategory == "All") {
                    decks
                } else {
                    decks.filter { it.category == selectedCategory }
                }

                if (filteredDecks.isEmpty()) {
                    EmptyState(
                        message = "No decks in Firestore yet. Tap '+' to add one!",
                        modifier = Modifier.padding(padding)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                onClick = onWorkoutClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Spacing.md, vertical = Spacing.xs)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(Spacing.md)
                                ) {
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.size(Spacing.md))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "⏱️ Focus Alarm & Timer",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "Boost productivity with interval timers & alarms",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                    Button(
                                        onClick = onWorkoutClick,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Text("Launch")
                                    }
                                }
                            }
                        }
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                                contentPadding = PaddingValues(horizontal = Spacing.md),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(SampleData.categories) { category ->
                                    TagChip(
                                        text = category,
                                        selected = category == selectedCategory,
                                        onClick = { selectedCategory = category }
                                    )
                                }
                            }
                        }
                        item { SectionHeader(title = "Cloud Decks", subtitle = "${filteredDecks.size} decks") }
                        items(filteredDecks, key = { it.id.ifEmpty { it.title } }) { deck ->
                            DeckCard(
                                deck = com.example.recallapp.data.Deck(
                                    id = deck.id,
                                    title = deck.title,
                                    category = deck.category,
                                    cardCount = deck.cardCount
                                ),
                                onClick = { onDeckClick(deck.id) },
                                modifier = Modifier.padding(horizontal = Spacing.md)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeckListScreenPreview() {
    RecallAppTheme { DeckListScreen(onDeckClick = {}) }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DeckListScreenPreviewDark() {
    RecallAppTheme { DeckListScreen(onDeckClick = {}) }
}
