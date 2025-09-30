package com.nthdimensional.space.flashcards.data

import com.nthdimensional.space.flashcards.model.Deck
import com.nthdimensional.space.flashcards.model.FlashCard

class InMemoryRepository {
	private val decks: MutableList<Deck> = mutableListOf()

	fun getDecks(): List<Deck> = decks

	fun createDeck(name: String): Deck {
		val deck = Deck(name = name)
		decks.add(deck)
		return deck
	}

	fun renameDeck(deckId: String, newName: String) {
		decks.find { it.id == deckId }?.let { it.name = newName }
	}

	fun getDeck(deckId: String): Deck? = decks.find { it.id == deckId }

	fun addCard(deckId: String, front: String, back: String): FlashCard? {
		val deck = getDeck(deckId) ?: return null
		val card = FlashCard(front = front, back = back)
		deck.cards.add(card)
		return card
	}

	fun updateCard(deckId: String, cardId: String, front: String, back: String) {
		getDeck(deckId)?.cards?.find { it.id == cardId }?.apply {
			this.front = front
			this.back = back
		}
	}

	fun deleteCard(deckId: String, cardId: String) {
		getDeck(deckId)?.cards?.removeAll { it.id == cardId }
	}
}


