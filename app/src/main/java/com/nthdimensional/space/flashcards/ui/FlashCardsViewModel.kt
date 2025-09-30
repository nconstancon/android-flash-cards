package com.nthdimensional.space.flashcards.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.nthdimensional.space.flashcards.data.InMemoryRepository
import com.nthdimensional.space.flashcards.model.Deck
import com.nthdimensional.space.flashcards.model.FlashCard

class FlashCardsViewModel(
	private val repository: InMemoryRepository = InMemoryRepository()
) : ViewModel() {

	var decks by mutableStateOf(listOf<Deck>())
		private set

	fun refresh() {
		decks = repository.getDecks()
	}

	fun createDeck(name: String): Deck {
		val deck = repository.createDeck(name)
		refresh()
		return deck
	}

	fun renameDeck(deckId: String, newName: String) {
		repository.renameDeck(deckId, newName)
		refresh()
	}

	fun getDeck(deckId: String): Deck? = repository.getDeck(deckId)

	fun addCard(deckId: String, front: String, back: String): FlashCard? {
		val card = repository.addCard(deckId, front, back)
		refresh()
		return card
	}

	fun updateCard(deckId: String, cardId: String, front: String, back: String) {
		repository.updateCard(deckId, cardId, front, back)
		refresh()
	}

	fun deleteCard(deckId: String, cardId: String) {
		repository.deleteCard(deckId, cardId)
		refresh()
	}
}


