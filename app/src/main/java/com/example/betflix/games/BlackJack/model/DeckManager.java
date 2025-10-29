package com.example.betflix.games.BlackJack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

/**
 * Singleton class managing the deck of cards
 * Handles shuffling, dealing, and automatic reshuffling
 */
public class DeckManager {
    private static DeckManager instance;
    private Stack<Card> deck;
    private static final int RESHUFFLE_THRESHOLD = 15;
    private int cardIdCounter = 0;

    private DeckManager() {
        deck = new Stack<>();
        initializeDeck();
        shuffle();
    }

    public static synchronized DeckManager getInstance() {
        if (instance == null) {
            instance = new DeckManager();
        }
        return instance;
    }

    /**
     * Initialize a standard 52-card deck
     */
    private void initializeDeck() {
        deck.clear();
        List<Card> cards = new ArrayList<>();

        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank, cardIdCounter++));
            }
        }

        deck.addAll(cards);
    }

    /**
     * Shuffle deck using Fisher-Yates algorithm
     */
    public void shuffle() {
        List<Card> cardList = new ArrayList<>(deck);
        Collections.shuffle(cardList);
        deck.clear();
        deck.addAll(cardList);
    }

    /**
     * Deal a single card from the deck
     * Automatically reshuffles if threshold reached
     */
    public Card dealCard() {
        if (deck.size() < RESHUFFLE_THRESHOLD) {
            initializeDeck();
            shuffle();
        }
        
        if (deck.isEmpty()) {
            initializeDeck();
            shuffle();
        }

        return deck.pop();
    }

    /**
     * Get remaining card count
     */
    public int getRemainingCards() {
        return deck.size();
    }

    /**
     * Reset deck to initial state
     */
    public void reset() {
        initializeDeck();
        shuffle();
    }
}
