package com.example.betflix.games.BlackJack.model;

import java.io.Serializable;

public class Card implements Serializable {
    private final Suit suit;
    private final Rank rank;
    private final int id;

    public Card(Suit suit, Rank rank, int id) {
        this.suit = suit;
        this.rank = rank;
        this.id = id;
    }

    public Suit getSuit() {
        return suit;
    }

    public Rank getRank() {
        return rank;
    }

    public int getId() {
        return id;
    }

    public int getValue() {
        return rank.getValue();
    }

    public boolean isAce() {
        return rank.isAce();
    }

    @Override
    public String toString() {
        return rank.getDisplayName() + " of " + suit.getDisplayName();
    }

    // Get resource name for card image (e.g., "hearts_ace", "diamonds_2")
    public String getResourceName() {
        String suitName = suit.name().toLowerCase();
        String rankName;
        
        // Number cards use digits (2, 3, 4...), face cards use names (ace, jack, queen, king)
        if (rank == Rank.ACE || rank == Rank.JACK || rank == Rank.QUEEN || rank == Rank.KING) {
            rankName = rank.name().toLowerCase();
        } else {
            rankName = rank.getDisplayName(); // Use display name for numbers (2, 3, 4...)
        }
        
        return suitName + "_" + rankName;
    }
}
