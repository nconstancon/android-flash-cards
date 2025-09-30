package com.nthdimensional.space.flashcards.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nthdimensional.space.flashcards.model.Deck

@Composable
fun DeckListScreen(
	decks: List<Deck>,
	onCreateDeck: (String) -> Unit,
	onRenameDeck: (String, String) -> Unit,
	onViewDeck: (String) -> Unit,
	onPlayDeck: (String) -> Unit,
	modifier: Modifier = Modifier
) {
	val showCreateDialog = remember { mutableStateOf(false) }
	val showRenameDialog = remember { mutableStateOf<String?>(null) }

	Column(
		modifier = modifier.fillMaxSize().padding(16.dp)
	) {
		OutlinedButton(onClick = { showCreateDialog.value = true }, modifier = Modifier.fillMaxWidth()) {
			Text("Create New Deck")
		}

		LazyColumn(
			modifier = Modifier.fillMaxSize().padding(top = 12.dp),
			contentPadding = PaddingValues(bottom = 48.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp)
		) {
			items(decks, key = { it.id }) { deck ->
				ElevatedCard(
					modifier = Modifier.fillMaxWidth(),
					elevation = CardDefaults.elevatedCardElevation(4.dp)
				) {
					Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
						Text(deck.name, style = MaterialTheme.typography.titleMedium)
						Text("${deck.cards.size} cards", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
						Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
							TextButton(onClick = { onViewDeck(deck.id) }) { Text("View") }
							TextButton(onClick = { showRenameDialog.value = deck.id }) { Text("Rename") }
							TextButton(onClick = { onPlayDeck(deck.id) }) { Text("Play") }
						}
					}
				}
			}
		}
	}

	if (showCreateDialog.value) {
		SimpleTextInputDialog(
			title = "New Deck",
			label = "Deck name",
			onDismiss = { showCreateDialog.value = false },
			onConfirm = { name ->
				if (name.isNotBlank()) onCreateDeck(name.trim())
				showCreateDialog.value = false
			}
		)
	}

	showRenameDialog.value?.let { deckId ->
		SimpleTextInputDialog(
			title = "Rename Deck",
			label = "New name",
			onDismiss = { showRenameDialog.value = null },
			onConfirm = { name ->
				if (name.isNotBlank()) onRenameDeck(deckId, name.trim())
				showRenameDialog.value = null
			}
		)
	}
}

@Composable
fun SimpleTextInputDialog(
	title: String,
	label: String,
	onDismiss: () -> Unit,
	onConfirm: (String) -> Unit
) {
	val textState = remember { mutableStateOf("") }
	androidx.compose.material3.AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(title) },
		text = {
			androidx.compose.material3.OutlinedTextField(
				value = textState.value,
				onValueChange = { textState.value = it },
				label = { Text(label) },
				modifier = Modifier.fillMaxWidth()
			)
		},
		confirmButton = {
			TextButton(onClick = { onConfirm(textState.value) }) { Text("OK") }
		},
		dismissButton = {
			TextButton(onClick = onDismiss) { Text("Cancel") }
		}
	)
}


