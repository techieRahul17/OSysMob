package com.osysmob.core.data.layout

/** One page of the home screen. Its cards are listed from top to bottom. */
data class HomePage(val id: Long, val cards: List<HomeCard>)

data class HomeCard(val id: Long, val type: CardType)

/** The kinds of cards. The names are saved in the database, so never rename or reuse one. */
enum class CardType { CLOCK }
