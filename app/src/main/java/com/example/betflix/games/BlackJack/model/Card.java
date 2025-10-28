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

    // Get resource name for card image (e.g., "hearts_ace", "diamonds_10")
    public String getResourceName() {
        return suit.name().toLowerCase() + "_" + 
               rank.getDisplayName().toLowerCase();
    }
}
