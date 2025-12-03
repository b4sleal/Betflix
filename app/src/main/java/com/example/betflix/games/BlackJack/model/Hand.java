package com.example.betflix.games.BlackJack.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Hand implements Serializable {
    private List<Card> cards;

    public Hand() {
        this.cards = new ArrayList<>();
    }

    public void addCard(Card card) {
        cards.add(card);
    }

    public List<Card> getCards() {
        return new ArrayList<>(cards);
    }

    public int getCardCount() {
        return cards.size();
    }

    public void clear() {
        cards.clear();
    }

    /**
     * Calculate hand value with optimal Ace handling
     * Aces count as 11 if possible, otherwise 1
     */
    public int calculateValue() {
        int value = 0;
        int aceCount = 0;

        // First pass: sum all cards, count Aces
        for (Card card : cards) {
            if (card.isAce()) {
                aceCount++;
                value += 11; // Initially count Ace as 11
            } else {
                value += card.getValue();
            }
        }

        // Adjust Aces from 11 to 1 if needed to avoid bust
        while (value > 21 && aceCount > 0) {
            value -= 10; // Convert one Ace from 11 to 1
            aceCount--;
        }

        return value;
    }

    public boolean isBusted() {
        return calculateValue() > 21;
    }

    /**
     * Check if hand is "soft" (contains an Ace counted as 11)
     * A soft hand can safely take another card without busting
     * @return true if hand has an Ace valued at 11
     */
    public boolean isSoft() {
        int value = 0;
        int aceCount = 0;

        for (Card card : cards) {
            if (card.isAce()) {
                aceCount++;
                value += 11;
            } else {
                value += card.getValue();
            }
        }

        // Reduce Aces from 11 to 1 until not busted
        while (value > 21 && aceCount > 0) {
            value -= 10;
            aceCount--;
        }

        // Hand is soft if we still have an Ace counted as 11 (aceCount > 0)
        return aceCount > 0 && value <= 21;
    }

    public boolean isBlackjack() {
        return cards.size() == 2 && calculateValue() == 21;
    }

    public int[] getCardIds() {
        int[] ids = new int[cards.size()];
        for (int i = 0; i < cards.size(); i++) {
            ids[i] = cards.get(i).getId();
        }
        return ids;
    }
}
