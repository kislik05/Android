package com.example.recallapp.ui.screens.quotes

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.recallapp.domain.model.Quote
import com.example.recallapp.ui.components.ErrorState
import com.example.recallapp.ui.theme.RecallAppTheme
import com.example.recallapp.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun QuotesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuotesViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    QuotesContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = { viewModel.retry() },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotesContent(
    uiState: QuotesUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quotes API") },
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
            is QuotesUiState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {
                    CircularProgressIndicator()
                }
            }
            is QuotesUiState.Error -> {
                ErrorState(
                    message = uiState.message,
                    onRetry = onRetry,
                    modifier = Modifier.padding(padding)
                )
            }
            is QuotesUiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                ) {
                    items(uiState.quotes, key = { it.id }) { quote ->
                        QuoteItem(quote = quote)
                    }
                }
            }
        }
    }
}

@Composable
fun QuoteItem(
    quote: Quote,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(Spacing.md)) {
            Text(
                text = "“${quote.quote}”",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "— ${quote.author}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private val previewQuotes = listOf(
    Quote(1, "The only way to do great work is to love what you do.", "Steve Jobs"),
    Quote(2, "Simplicity is the ultimate sophistication.", "Leonardo da Vinci")
)

@Preview(showBackground = true)
@Composable
private fun QuotesContentSuccessPreview() {
    RecallAppTheme {
        QuotesContent(
            uiState = QuotesUiState.Success(previewQuotes),
            onBack = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun QuotesContentSuccessPreviewDark() {
    RecallAppTheme {
        QuotesContent(
            uiState = QuotesUiState.Success(previewQuotes),
            onBack = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun QuotesContentErrorPreview() {
    RecallAppTheme {
        QuotesContent(
            uiState = QuotesUiState.Error("No internet connection."),
            onBack = {},
            onRetry = {}
        )
    }
}
