package com.example.recallapp.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.recallapp.data.Deck
import com.example.recallapp.ui.components.DeckCard
import com.example.recallapp.ui.components.EmptyState
import com.example.recallapp.ui.components.ErrorState
import com.example.recallapp.ui.components.SectionHeader
import com.example.recallapp.ui.components.TagChip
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

    var showDeckDialog by remember { mutableStateOf(false) }
    var editingDeck by remember { mutableStateOf<Deck?>(null) }
    var deletingDeck by remember { mutableStateOf<Deck?>(null) }

    var deckTitle by remember { mutableStateOf("") }
    var deckCategory by remember { mutableStateOf("") }

    val uiState by viewModel.uiState.collectAsState()
    val analytics: FirebaseAnalytics = koinInject()

    LaunchedEffect(Unit) {
        analytics.logEvent(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            android.os.Bundle().apply {
                putString(
                    FirebaseAnalytics.Param.SCREEN_NAME,
                    "DeckListScreen"
                )
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RecallIt") },
                actions = {
                    IconButton(onClick = onWorkoutClick) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Workout Timer"
                        )
                    }

                    IconButton(onClick = onSignOut) {
                        Icon(
                            Icons.Default.ExitToApp,
                            contentDescription = "Sign Out"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingDeck = null
                    deckTitle = ""
                    deckCategory = ""
                    showDeckDialog = true
                }
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Deck"
                )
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

                val categories = remember(decks) {
                    listOf("All") + decks
                        .map { it.category.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .sorted()
                }

                val filteredDecks = if (selectedCategory == "All") {
                    decks
                } else {
                    decks.filter { it.category == selectedCategory }
                }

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
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 4.dp
                            ),
                            onClick = onWorkoutClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = Spacing.md,
                                    vertical = Spacing.xs
                                )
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

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "⏱️ Focus Alarm & Timer",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )

                                    Text(
                                        text = "Boost productivity with interval timers & alarms",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                            alpha = 0.8f
                                        )
                                    )
                                }

                                Button(onClick = onWorkoutClick) {
                                    Text("Launch")
                                }
                            }
                        }
                    }

                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            contentPadding = PaddingValues(
                                horizontal = Spacing.md
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(categories) { category ->
                                TagChip(
                                    text = category,
                                    selected = category == selectedCategory,
                                    onClick = {
                                        selectedCategory = category
                                    }
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            title = "Cloud Decks",
                            subtitle = "${filteredDecks.size} decks"
                        )
                    }

                    if (filteredDecks.isEmpty()) {
                        item {
                            EmptyState(
                                message = if (selectedCategory == "All") {
                                    "No decks yet. Tap '+' to create your first deck!"
                                } else {
                                    "No decks in this category yet."
                                },
                                modifier = Modifier.padding(Spacing.md)
                            )
                        }
                    } else {
                        items(
                            items = filteredDecks,
                            key = { it.id.ifEmpty { it.title } }
                        ) { deck ->
                            DeckCard(
                                deck = deck,
                                onClick = {
                                    onDeckClick(deck.id)
                                },
                                onEdit = {
                                    editingDeck = deck
                                    deckTitle = deck.title
                                    deckCategory = deck.category
                                    showDeckDialog = true
                                },
                                onDelete = {
                                    deletingDeck = deck
                                },
                                modifier = Modifier.padding(
                                    horizontal = Spacing.md
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    // Create / Edit dialog
    if (showDeckDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeckDialog = false
                editingDeck = null
            },
            title = {
                Text(
                    if (editingDeck == null) {
                        "Create deck"
                    } else {
                        "Edit deck"
                    }
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    OutlinedTextField(
                        value = deckTitle,
                        onValueChange = { deckTitle = it },
                        label = { Text("Deck name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = deckCategory,
                        onValueChange = { deckCategory = it },
                        label = { Text("Category") },
                        placeholder = { Text("e.g. Languages, History, IT") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = deckTitle.isNotBlank() &&
                        deckCategory.isNotBlank(),
                    onClick = {
                        val currentDeck = editingDeck

                        if (currentDeck == null) {
                            viewModel.addDeck(
                                title = deckTitle,
                                category = deckCategory
                            )
                        } else {
                            viewModel.updateDeck(
                                deck = currentDeck,
                                title = deckTitle,
                                category = deckCategory
                            )
                        }

                        selectedCategory = "All"
                        showDeckDialog = false
                        editingDeck = null
                    }
                ) {
                    Text(if (editingDeck == null) "Create" else "Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeckDialog = false
                        editingDeck = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete confirmation
    deletingDeck?.let { deck ->
        AlertDialog(
            onDismissRequest = {
                deletingDeck = null
            },
            title = {
                Text("Delete deck?")
            },
            text = {
                Text(
                    "Are you sure you want to delete \"${deck.title}\"? " +
                        "All flashcards in this deck will also be deleted."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDeck(
                            deckId = deck.id,
                            category = deck.category
                        )
                        deletingDeck = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deletingDeck = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
