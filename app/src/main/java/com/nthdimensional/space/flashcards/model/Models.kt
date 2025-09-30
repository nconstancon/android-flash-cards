package com.nthdimensional.space.flashcards.model

import java.util.UUID

data class FlashCard(
	val id: String = UUID.randomUUID().toString(),
	var front: String,
	var back: String
)

data class Deck(
	val id: String = UUID.randomUUID().toString(),
	var name: String,
	val cards: MutableList<FlashCard> = mutableListOf()
)


