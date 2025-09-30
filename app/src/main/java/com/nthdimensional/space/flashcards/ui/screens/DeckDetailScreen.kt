package com.nthdimensional.space.flashcards.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nthdimensional.space.flashcards.model.Deck

@Composable
fun DeckDetailScreen(
	deck: Deck,
	onAddCard: (front: String, back: String) -> Unit,
	onUpdateCard: (cardId: String, front: String, back: String) -> Unit,
	modifier: Modifier = Modifier
) {
	val showAddDialog = remember { mutableStateOf(false) }
	val editCardId = remember { mutableStateOf<String?>(null) }

	Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
		Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			OutlinedButton(onClick = { showAddDialog.value = true }) { Text("Add Card") }
			OutlinedButton(onClick = { editCardId.value = "__MASS__" }) { Text("Mass Add") }
		}

		LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
			items(deck.cards, key = { it.id }) { card ->
				ElevatedCard(modifier = Modifier.fillMaxWidth().clickable { editCardId.value = card.id }) {
					Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
						Text(card.front, style = MaterialTheme.typography.titleMedium)
						Text(card.back, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
					}
				}
			}
		}
	}

	if (showAddDialog.value) {
		AddOrEditCardDialog(
			title = "Add Card",
			initialFront = "",
			initialBack = "",
			onDismiss = { showAddDialog.value = false },
			onConfirm = { f, b ->
				if (f.isNotBlank() && b.isNotBlank()) onAddCard(f.trim(), b.trim())
				showAddDialog.value = false
			}
		)
	}

	editCardId.value?.let { id ->
		if (id == "__MASS__") {
			MassAddDialog(
				onDismiss = { editCardId.value = null },
				onConfirm = { list ->
					list.forEach { (f, b) -> onAddCard(f, b) }
					editCardId.value = null
				}
			)
		} else {
			val card = deck.cards.find { it.id == id } ?: return@let
			AddOrEditCardDialog(
				title = "Edit Card",
				initialFront = card.front,
				initialBack = card.back,
				onDismiss = { editCardId.value = null },
				onConfirm = { f, b ->
					if (f.isNotBlank() && b.isNotBlank()) onUpdateCard(card.id, f.trim(), b.trim())
					editCardId.value = null
				}
			)
		}
	}
}

@Composable
private fun AddOrEditCardDialog(
	title: String,
	initialFront: String,
	initialBack: String,
	onDismiss: () -> Unit,
	onConfirm: (String, String) -> Unit
) {
	val front = remember { mutableStateOf(initialFront) }
	val back = remember { mutableStateOf(initialBack) }
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text(title) },
		text = {
			Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
				OutlinedTextField(value = front.value, onValueChange = { front.value = it }, label = { Text("Front") }, modifier = Modifier.fillMaxWidth())
				OutlinedTextField(value = back.value, onValueChange = { back.value = it }, label = { Text("Back") }, modifier = Modifier.fillMaxWidth())
			}
		},
		confirmButton = { TextButton(onClick = { onConfirm(front.value, back.value) }) { Text("Save") } },
		dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
	)
}

@Composable
private fun MassAddDialog(
	onDismiss: () -> Unit,
	onConfirm: (List<Pair<String, String>>) -> Unit
) {
	val raw = remember { mutableStateOf("") }
	val error = remember { mutableStateOf<String?>(null) }
	AlertDialog(
		onDismissRequest = onDismiss,
		title = { Text("Mass Add Cards") },
		text = {
			Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
				Text("Paste comma-separated pairs, one per line: front, back")
				OutlinedTextField(
					value = raw.value,
					onValueChange = { raw.value = it; error.value = null },
					modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
					label = { Text("front, back per line") },
					minLines = 6
				)
				error.value?.let { Text(it, color = MaterialTheme.colorScheme.error) }
			}
		},
		confirmButton = {
			TextButton(onClick = {
				val lines = raw.value.split('\n')
				if (lines.any { it.isBlank() }) { error.value = "No blank lines allowed"; return@TextButton }
				val pairs = mutableListOf<Pair<String, String>>()
				for (line in lines) {
					val parts = line.split(',')
					if (parts.size < 2) { error.value = "Each line needs two phrases separated by a comma"; return@TextButton }
					val front = parts[0].trim()
					val back = parts.drop(1).joinToString(",").trim()
					if (front.isBlank() || back.isBlank()) { error.value = "Front and back must be non-empty"; return@TextButton }
					pairs.add(front to back)
				}
				onConfirm(pairs)
			}) { Text("Add") }
		},
		dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
	)
}


