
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.recallapp.data.Flashcard
import com.example.recallapp.ui.components.EmptyState
import com.example.recallapp.ui.components.ErrorState
import com.example.recallapp.ui.components.SectionHeader
import com.example.recallapp.ui.components.StatPill
import com.example.recallapp.ui.theme.RecallAppTheme
import com.example.recallapp.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.Date

@Composable
fun DeckDetailScreen(
    deckId: String,
    onBack: () -> Unit,
    onStudyClick: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DeckDetailViewModel = koinViewModel { parametersOf(deckId) }
) {
    val uiState by viewModel.uiState.collectAsState()

    DeckDetailContent(
        title = (uiState as? CardsUiState.Success)?.title ?: "Deck",
        uiState = uiState,
        onBack = onBack,
        onRetry = {},
        onStudyClick = { dueOnly -> onStudyClick(deckId, dueOnly) },
        onAddCard = { question, answer ->
            viewModel.addCard(question, answer)
        },
        onUpdateCard = { card, question, answer ->
            viewModel.updateCard(card, question, answer)
        },
        onDeleteCard = { card ->
            viewModel.deleteCard(card)
        },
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
    onStudyClick: (Boolean) -> Unit,
    onAddCard: (String, String) -> Unit = { _, _ -> },
    onUpdateCard: (Flashcard, String, String) -> Unit = { _, _, _ -> },
    onDeleteCard: (Flashcard) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showCardDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<Flashcard?>(null) }
    var deletingCard by remember { mutableStateOf<Flashcard?>(null) }

    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }

    fun openAddDialog() {
        editingCard = null
        question = ""
        answer = ""
        showCardDialog = true
    }

    fun openEditDialog(card: Flashcard) {
        editingCard = card
        question = card.question
        answer = card.answer
        showCardDialog = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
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
                val now = remember { Date() }

                val newCount = cards.count { it.nextReviewAt == null }
                val dueCount = cards.count {
                    it.nextReviewAt != null && !it.nextReviewAt.after(now)
                }
                val upcomingCount = cards.count {
                    it.nextReviewAt != null && it.nextReviewAt.after(now)
                }
                val dueTotal = newCount + dueCount

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {
                    if (cards.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                            modifier = Modifier.padding(Spacing.md)
                        ) {
                            StatPill(
                                label = "Cards",
                                value = cards.size.toString()
                            )
                            StatPill(
                                label = "Mastered",
                                value = cards.count { it.mastered }.toString()
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.md)
                        ) {
                            Box(Modifier.weight(1f)) {
                                StatPill(
                                    label = "New",
                                    value = newCount.toString()
                                )
                            }
                            Box(Modifier.weight(1f)) {
                                StatPill(
                                    label = "Due",
                                    value = dueCount.toString()
                                )
                            }
                            Box(Modifier.weight(1f)) {
                                StatPill(
                                    label = "Upcoming",
                                    value = upcomingCount.toString()
                                )
                            }
                        }

                        Button(
                            onClick = { onStudyClick(true) },
                            enabled = dueTotal > 0,
                            modifier = Modifier
                                .padding(horizontal = Spacing.md)
                                .padding(top = Spacing.md)
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Study due cards ($dueTotal)")
                        }

                        OutlinedButton(
                            onClick = { onStudyClick(false) },
                            modifier = Modifier
                                .padding(horizontal = Spacing.md)
                                .padding(top = Spacing.sm)
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Study all cards")
                        }
                    }

                    Button(
                        onClick = { openAddDialog() },
                        modifier = Modifier
                            .padding(Spacing.md)
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null
                        )
                        Text(
                            text = "Add card",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    if (cards.isEmpty()) {
                        EmptyState(
                            message = "No cards in this deck yet",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        SectionHeader(
                            title = "All cards",
                            subtitle = "Your saved flashcards"
                        )

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                            contentPadding = PaddingValues(
                                horizontal = Spacing.md,
                                vertical = Spacing.sm
                            ),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(cards, key = { it.id }) { card ->
                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(Spacing.md)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = card.question,
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.weight(1f)
                                            )

                                            IconButton(
                                                onClick = { openEditDialog(card) }
                                            ) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Edit card"
                                                )
                                            }

                                            IconButton(
                                                onClick = { deletingCard = card }
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete card",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }

                                        Text(
                                            text = card.answer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 4.dp)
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

    if (showCardDialog) {
        AlertDialog(
            onDismissRequest = { showCardDialog = false },
            title = {
                Text(if (editingCard == null) "Add card" else "Edit card")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Question") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false
                    )

                    OutlinedTextField(
                        value = answer,
                        onValueChange = { answer = it },
                        label = { Text("Answer") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleanQuestion = question.trim()
                        val cleanAnswer = answer.trim()

                        if (cleanQuestion.isNotEmpty() && cleanAnswer.isNotEmpty()) {
                            val card = editingCard

                            if (card == null) {
                                onAddCard(cleanQuestion, cleanAnswer)
                            } else {
                                onUpdateCard(card, cleanQuestion, cleanAnswer)
                            }

                            showCardDialog = false
                        }
                    },
                    enabled = question.isNotBlank() && answer.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCardDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    deletingCard?.let { card ->
        AlertDialog(
            onDismissRequest = { deletingCard = null },
            title = { Text("Delete card?") },
            text = {
                Text("Are you sure you want to delete this card? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCard(card)
                        deletingCard = null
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
                    onClick = { deletingCard = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

private val previewCards = listOf(
    Flashcard(
        "p-1",
        "p",
        "The only way to do great work is to love what you do.",
        "Steve Jobs"
    ),
    Flashcard(
        "p-2",
        "p",
        "Simplicity is the ultimate sophistication.",
        "Leonardo da Vinci"
    )
)

@Preview(showBackground = true)
@Composable
private fun DeckDetailSuccessPreview() {
    RecallAppTheme {
        DeckDetailContent(
            "Spanish Basics",
            CardsUiState.Success(previewCards, "Spanish Basics"),
            {}, {}, {}
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun DeckDetailSuccessPreviewDark() {
    RecallAppTheme {
        DeckDetailContent(
            "Spanish Basics",
            CardsUiState.Success(previewCards, "Spanish Basics"),
            {}, {}, {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeckDetailErrorPreview() {
    RecallAppTheme {
        DeckDetailContent(
            "Spanish Basics",
            CardsUiState.Error("No internet connection."),
            {}, {}, {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeckDetailEmptyPreview() {
    RecallAppTheme {
        DeckDetailContent(
            "Empty Deck",
            CardsUiState.Success(emptyList(), "Empty Deck"),
            {}, {}, {}
        )
    }
}
