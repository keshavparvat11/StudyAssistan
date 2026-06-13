package com.example.studyassistant.presentation.flashcards

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.studyassistant.domain.model.Flashcard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    onBack: () -> Unit,
    viewModel: FlashcardsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isStudyMode) {
        StudyModeScreen(uiState = uiState, viewModel = viewModel)
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flashcards", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    if (uiState.flashcards.isNotEmpty()) {
                        IconButton(onClick = viewModel::startStudyMode) {
                            Icon(Icons.Default.PlayArrow, "Study")
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Generate Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Generate Flashcards", fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)

                        OutlinedTextField(
                            value = uiState.topic,
                            onValueChange = viewModel::onTopicChange,
                            placeholder = { Text("Enter topic (e.g. Photosynthesis)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            enabled = !uiState.isGenerating
                        )

                        if (uiState.error != null) {
                            Text(uiState.error!!, color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = viewModel::generateFlashcards,
                            enabled = uiState.topic.isNotBlank() && !uiState.isGenerating,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (uiState.isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Generating...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Generate with AI")
                            }
                        }
                    }
                }
            }

            if (uiState.flashcards.isEmpty() && !uiState.isGenerating) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Style, null, modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                            Spacer(Modifier.height(8.dp))
                            Text("No flashcards yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Generate some above!", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(uiState.flashcards, key = { it.id }) { card ->
                    FlashcardItem(card = card, onDelete = { viewModel.deleteFlashcard(card) })
                }
            }
        }
    }
}

@Composable
private fun FlashcardItem(card: Flashcard, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp))
                        .background(if (card.isKnown) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    card.question, modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium
                )
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    null, tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp))
                }
            }
            if (expanded) {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    card.answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Topic: ${card.topic}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun StudyModeScreen(uiState: FlashcardsUiState, viewModel: FlashcardsViewModel) {
    val cards = uiState.studyCards
    if (cards.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No cards to study!")
        }
        return
    }

    val currentCard = cards.getOrNull(uiState.currentStudyIndex) ?: return
    val rotation by animateFloatAsState(
        targetValue = if (uiState.isFlipped) 180f else 0f,
        animationSpec = tween(400), label = "flip"
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = viewModel::exitStudyMode) {
                Icon(Icons.Default.Close, "Exit")
            }
            Text(
                "${uiState.currentStudyIndex + 1} / ${cards.size}",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.size(48.dp))
        }

        LinearProgressIndicator(
            progress = { (uiState.currentStudyIndex + 1f) / cards.size },
            modifier = Modifier.fillMaxWidth()
        )

        // Flip card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                .clickable { viewModel.flipCard() }
        ) {
            if (rotation <= 90f) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("QUESTION", style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(0.6f), letterSpacing = 2.sp)
                            Spacer(Modifier.height(16.dp))
                            Text(currentCard.question, color = Color.White, fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(16.dp))
                            Text("Tap to reveal answer", style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(0.6f))
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxSize().graphicsLayer { rotationY = 180f },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ANSWER", style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(0.6f), letterSpacing = 2.sp)
                            Spacer(Modifier.height(16.dp))
                            Text(currentCard.answer, color = Color.White, fontSize = 18.sp,
                                textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        if (uiState.isFlipped) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedButton(
                    onClick = { viewModel.markCard(false) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Close, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Still learning", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { viewModel.markCard(true) },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Got it!", fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            Spacer(Modifier.height(52.dp))
        }
    }
}
