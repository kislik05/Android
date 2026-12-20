
package com.example.recallapp.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold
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
                val masteredCount = cards.count { it.mastered }
                val dueTotal = newCount + dueCount

                LazyColumn(
                    contentPadding = PaddingValues(
                        horizontal = Spacing.md,
                        vertical = Spacing.md
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {
                    if (cards.isNotEmpty()) {
                        item {
                            DeckOverview(
                                total = cards.size,
                                mastered = masteredCount,
                                new = newCount,
                                due = dueCount,
                                upcoming = upcomingCount
                            )
                        }

                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                            ) {
                                Button(
                                    onClick = { onStudyClick(true) },
                                    enabled = dueTotal > 0,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                ) {

                                    Text(
                                        text = "Study due cards ($dueTotal)",
                                        modifier = Modifier.padding(start = 8.dp),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onStudyClick(false) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                ) {
                                    Text("Study all cards")
                                }
                            }
                        }
                    }

                    item {
                        FilledTonalButton(
                            onClick = { openAddDialog() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null
                            )
                            Text(
                                "Add new card",
                                modifier = Modifier.padding(start = 8.dp),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (cards.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 250.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                EmptyState(
                                    message = "No cards in this deck yet"
                                )
                            }
                        }
                    } else {
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(
                                    top = Spacing.sm,
                                    bottom = Spacing.xs
                                )
                            ) {
                                Text(
                                    text = "Your flashcards",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${cards.size} cards in this deck",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(
                            items = cards,
                            key = { it.id }
                        ) { card ->
                            var visible by remember { mutableStateOf(false) }

                            LaunchedEffect(card.id) {
                                visible = true
                            }

                            AnimatedVisibility(
                                visible = visible,
                                enter = fadeIn(tween(350)) +
                                        slideInVertically(
                                            animationSpec = tween(350),
                                            initialOffsetY = { it / 8 }
                                        )
                            ) {
                                FlashcardItem(
                                    card = card,
                                    onEdit = { openEditDialog(card) },
                                    onDelete = { deletingCard = card }
                                )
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
                Text(
                    if (editingCard == null) "Create flashcard"
                    else "Edit flashcard",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    Text(
                        text = "Add a question and its answer.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Question") },
                        placeholder = { Text("What do you want to learn?") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4
                    )

                    OutlinedTextField(
                        value = answer,
                        onValueChange = { answer = it },
                        label = { Text("Answer") },
                        placeholder = { Text("Write the answer here...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 5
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
            title = {
                Text(
                    "Delete flashcard?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Are you sure you want to delete this card? " +
                            "This action cannot be undone."
                )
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
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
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

@Composable
private fun DeckOverview(
    total: Int,
    mastered: Int,
    new: Int,
    due: Int,
    upcoming: Int
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
        ) {
            Column(
                modifier = Modifier.padding(Spacing.lg)
            ) {
                Text(
                    text = "TOTAL FLASHCARDS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = total.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = if (total == 1) " card" else " cards",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(
                            start = 6.dp,
                            bottom = 5.dp
                        )
                    )
                }

                Text(
                    text = "Keep learning, one card at a time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatTile(
                    label = "Mastered",
                    value = mastered,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "New",
                    value = new,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatTile(
                    label = "Due",
                    value = due,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Upcoming",
                    value = upcoming,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = modifier
            .heightIn(min = 88.dp)
            .animateContentSize()
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.md)
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FlashcardItem(
    card: Flashcard,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = Spacing.sm)
                ) {
                    Text(
                        text = "QUESTION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = card.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit card",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete card",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            Divider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(modifier = Modifier.height(Spacing.md))

            Text(
                text = "ANSWER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = card.answer,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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
