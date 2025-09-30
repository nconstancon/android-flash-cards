package com.nthdimensional.space.flashcards.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nthdimensional.space.flashcards.model.Deck
import com.nthdimensional.space.flashcards.model.FlashCard
import kotlin.random.Random

@Composable
fun PlayScreen(
	deck: Deck,
	onExit: () -> Unit,
	modifier: Modifier = Modifier
) {
	val remaining = remember { mutableStateOf(deck.cards.toMutableList()) }
	val current = remember { mutableStateOf<FlashCard?>(null) }
	val showBack = remember { mutableStateOf(false) }

	fun pickNext() {
		if (remaining.value.isEmpty()) { current.value = null; return }
		current.value = remaining.value.random(Random.Default)
		showBack.value = false
	}

	LaunchedEffect(Unit) { pickNext() }

	Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
		ElevatedCard(modifier = Modifier.fillMaxWidth().weight(1f).clickable { showBack.value = !showBack.value }) {
			Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
				Text(text = current.value?.let { if (showBack.value) it.back else it.front } ?: "All done!")
			}
		}
		Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
			OutlinedButton(onClick = onExit, modifier = Modifier.weight(1f)) { Text("Exit") }
			OutlinedButton(onClick = {
				current.value?.let { c -> remaining.value.removeAll { it.id == c.id } }
				pickNext()
			}, modifier = Modifier.weight(1f)) { Text("Accept") }
			OutlinedButton(onClick = { pickNext() }, modifier = Modifier.weight(1f)) { Text("Reject") }
		}
	}
}


