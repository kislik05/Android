
package com.example.recallapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.recallapp.data.Flashcard
import com.example.recallapp.domain.srs.SrsCalculator
import com.example.recallapp.domain.srs.SrsRating
import com.example.recallapp.ui.components.EmptyState
import com.example.recallapp.ui.components.StatPill
import com.example.recallapp.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    deckId: String,
    onBack: () -> Unit,
    dueOnly: Boolean = false,
    modifier: Modifier = Modifier,
    viewModel: StudyViewModel = koinViewModel { parametersOf(deckId) }
) {
    val cards by viewModel.cards.collectAsState()

    val eligibleCards = remember(cards, dueOnly) {
        if (!dueOnly) {
            cards
        } else {
            val now = Date()
            cards.filter { card ->
                card.nextReviewAt == null || !card.nextReviewAt.after(now)
            }
        }
    }

    var currentIndex by remember(deckId, dueOnly) { mutableIntStateOf(0) }
    var showAnswer by remember(deckId, dueOnly) { mutableStateOf(false) }
    var isReviewingMistakes by remember(deckId, dueOnly) { mutableStateOf(false) }
    var navigationDirection by remember(deckId, dueOnly) { mutableIntStateOf(1) }

    val mistakeIds = remember(deckId, dueOnly) { mutableStateListOf<String>() }
    val reviewedIds = remember(deckId, dueOnly) { mutableStateListOf<String>() }
    val masteredIds = remember(deckId, dueOnly) { mutableStateListOf<String>() }

    val sessionCards = if (isReviewingMistakes) {
        eligibleCards.filter { it.id in mistakeIds }
    } else {
        eligibleCards
    }

    val isSessionComplete = if (isReviewingMistakes) {
        currentIndex >= sessionCards.size
    } else {
        eligibleCards.isNotEmpty() && reviewedIds.size >= eligibleCards.size
    }

    val completionPercent = if (reviewedIds.isNotEmpty()) {
        (masteredIds.size.toFloat() / reviewedIds.size * 100).toInt()
    } else {
        0
    }

    val animatedCompletion by animateFloatAsState(
        targetValue = completionPercent / 100f,
        animationSpec = tween(900),
        label = "completionProgress"
    )

    val rateCard: (Flashcard, SrsRating) -> Unit = { card, rating ->
        viewModel.reviewCard(card, rating)

        if (card.id !in reviewedIds) {
            reviewedIds.add(card.id)
        }

        when (rating) {
            SrsRating.AGAIN, SrsRating.HARD -> {
                if (card.id !in mistakeIds) {
                    mistakeIds.add(card.id)
                }
                masteredIds.remove(card.id)
            }

            SrsRating.GOOD, SrsRating.EASY -> {
                mistakeIds.remove(card.id)
                if (card.id !in masteredIds) {
                    masteredIds.add(card.id)
                }
            }
        }

        navigationDirection = 1

        if (isReviewingMistakes) {
            when (rating) {
                SrsRating.AGAIN, SrsRating.HARD -> currentIndex++
                SrsRating.GOOD, SrsRating.EASY -> Unit
            }
        } else {
            val nextIndex = (currentIndex + 1 until eligibleCards.size)
                .firstOrNull { eligibleCards[it].id !in reviewedIds }
                ?: (0 until eligibleCards.size)
                    .firstOrNull { eligibleCards[it].id !in reviewedIds }

            if (nextIndex != null) {
                currentIndex = nextIndex
            }
        }

        showAnswer = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            isReviewingMistakes -> "Review mistakes"
                            dueOnly -> "Due cards"
                            else -> "Study session"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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

        when {
            cards.isEmpty() -> {
                EmptyState(
                    message = "No cards in this deck yet. Add cards first.",
                    modifier = Modifier.padding(padding)
                )
            }

            eligibleCards.isEmpty() -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .padding(Spacing.lg)
                ) {
                    Text(
                        text = "You're all caught up!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(Spacing.md))

                    Text(
                        text = "There are no new or due cards right now.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(Spacing.lg))

                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to deck")
                    }
                }
            }

            isSessionComplete -> {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(450)) + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = tween(450)
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxSize()
                            .padding(Spacing.lg)
                    ) {
                        Box(
                            modifier = Modifier.size(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { animatedCompletion },
                                modifier = Modifier.fillMaxSize(),
                                strokeWidth = 10.dp,
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$completionPercent%",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = "Remembered",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(Spacing.lg))

                        Text(
                            text = if (isReviewingMistakes) {
                                "Review complete!"
                            } else {
                                "Session complete!"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(Spacing.sm))

                        Text(
                            text = if (isReviewingMistakes) {
                                "You've finished reviewing your difficult cards."
                            } else {
                                "Great work! You've completed all cards in this session."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(Spacing.xl))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                            ) {
                                StatPill(
                                    label = "Reviewed",
                                    value = reviewedIds.size.toString(),
                                    modifier = Modifier.weight(1f)
                                )

                                StatPill(
                                    label = "Mistakes",
                                    value = mistakeIds.size.toString(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(Modifier.height(Spacing.xl))

                        if (mistakeIds.isNotEmpty()) {
                            Button(
                                onClick = {
                                    isReviewingMistakes = true
                                    currentIndex = 0
                                    showAnswer = false
                                    navigationDirection = 1
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                            ) {
                                Text("Review mistakes")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                isReviewingMistakes = false
                                currentIndex = 0
                                showAnswer = false
                                navigationDirection = 1
                                mistakeIds.clear()
                                reviewedIds.clear()
                                masteredIds.clear()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Spacing.sm)
                                .heightIn(min = 52.dp)
                        ) {
                            Text("Study this session again")
                        }

                        Spacer(Modifier.height(Spacing.sm))

                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            Text("Back to deck")
                        }
                    }
                }
            }

            else -> {
                val card = sessionCards[currentIndex]

                val progress = if (isReviewingMistakes) {
                    (currentIndex + 1).toFloat() / sessionCards.size
                } else {
                    reviewedIds.size.toFloat() / eligibleCards.size
                }

                val animatedProgress by animateFloatAsState(
                    targetValue = progress.coerceIn(0f, 1f),
                    animationSpec = tween(500),
                    label = "studyProgress"
                )

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isReviewingMistakes) {
                                "Mistake review"
                            } else {
                                "Your progress"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "%02d / %02d".format(
                                currentIndex + 1,
                                sessionCards.size
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(Spacing.sm))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }

                    Spacer(Modifier.height(Spacing.md))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        StatPill(
                            label = "Reviewed",
                            value = reviewedIds.size.toString()
                        )
                        StatPill(
                            label = "Mistakes",
                            value = mistakeIds.size.toString()
                        )
                    }

                    AnimatedContent(
                        targetState = card,
                        transitionSpec = {
                            val direction = navigationDirection

                            (
                                    slideInHorizontally(
                                        animationSpec = tween(280),
                                        initialOffsetX = { width -> direction * width / 4 }
                                    ) + fadeIn(tween(280))
                                    ).togetherWith(
                                    slideOutHorizontally(
                                        animationSpec = tween(220),
                                        targetOffsetX = { width -> -direction * width / 4 }
                                    ) + fadeOut(tween(220))
                                ) using SizeTransform(clip = false)
                        },
                        label = "cardTransition",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { animatedCard ->

                        val rotationY by animateFloatAsState(
                            targetValue = if (showAnswer) 180f else 0f,
                            animationSpec = tween(350),
                            label = "cardFlip"
                        )

                        val density = LocalDensity.current.density

                        Card(
                            onClick = { showAnswer = !showAnswer },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = Spacing.md)
                                .graphicsLayer {
                                    this.rotationY = rotationY
                                    cameraDistance = 12f * density

                                    if (rotationY > 90f) {
                                        scaleX = -1f
                                    }
                                },
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (showAnswer) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(Spacing.lg),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (rotationY <= 90f) "QUESTION" else "ANSWER",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(Spacing.lg))

                                Text(
                                    text = if (rotationY <= 90f) {
                                        animatedCard.question
                                    } else {
                                        animatedCard.answer
                                    },
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(Modifier.height(Spacing.lg))

                                Text(
                                    text = if (rotationY <= 90f) {
                                        "Tap to reveal the answer"
                                    } else {
                                        "Tap to see the question"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (currentIndex > 0) {
                                    navigationDirection = -1
                                    currentIndex--
                                    showAnswer = false
                                }
                            },
                            enabled = currentIndex > 0,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Previous")
                        }

                        OutlinedButton(
                            onClick = {
                                if (currentIndex < sessionCards.lastIndex) {
                                    navigationDirection = 1
                                    currentIndex++
                                    showAnswer = false
                                }
                            },
                            enabled = currentIndex < sessionCards.lastIndex,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Next")
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        this@Column.AnimatedVisibility(
                            visible = showAnswer,
                            enter = fadeIn() + slideInVertically { it / 3 },
                            exit = fadeOut() + slideOutVertically { it / 3 }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "How well did you remember?",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(Modifier.height(Spacing.sm))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    RatingButton(
                                        title = "Again",
                                        interval = intervalLabel(card, SrsRating.AGAIN),
                                        description = "Forgot",
                                        symbol = "↻",
                                        modifier = Modifier.weight(1f),
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                        onClick = { rateCard(card, SrsRating.AGAIN) }
                                    )

                                    RatingButton(
                                        title = "Hard",
                                        interval = intervalLabel(card, SrsRating.HARD),
                                        description = "Difficult",
                                        symbol = "−",
                                        modifier = Modifier.weight(1f),
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                        onClick = { rateCard(card, SrsRating.HARD) }
                                    )
                                }

                                Spacer(Modifier.height(Spacing.sm))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    RatingButton(
                                        title = "Good",
                                        interval = intervalLabel(card, SrsRating.GOOD),
                                        description = "Remembered",
                                        symbol = "✓",
                                        modifier = Modifier.weight(1f),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        onClick = { rateCard(card, SrsRating.GOOD) }
                                    )

                                    RatingButton(
                                        title = "Easy",
                                        interval = intervalLabel(card, SrsRating.EASY),
                                        description = "Very easy",
                                        symbol = "★",
                                        modifier = Modifier.weight(1f),
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        onClick = { rateCard(card, SrsRating.EASY) }
                                    )
                                }
                            }
                        }

                        if (!showAnswer) {
                            Text(
                                text = "Reveal the answer to rate this card",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingButton(
    title: String,
    interval: String,
    description: String,
    symbol: String,
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = symbol,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = " $title",
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = interval,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun intervalLabel(
    card: Flashcard,
    rating: SrsRating
): String {
    val days = SrsCalculator.calculateNextReview(card, rating).intervalDays

    return when (days) {
        1 -> "1 day"
        else -> "$days days"
    }
}
