package com.example.betflix.games.BlackJack.utils;

import android.util.Log;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.Rank;
import com.example.betflix.games.BlackJack.model.Suit;

/**
 * Test utility to verify all 52 card URLs from Deck of Cards API
 * Use this to check that URL generation is working correctly
 */
public class CardAPITest {
    
    private static final String TAG = "CardAPITest";
    
    /**
     * Print all 52 card URLs to Logcat
     * Call this from your Activity/Fragment onCreate for testing
     */
    public static void printAllCardUrls() {
        Log.d(TAG, "=== Deck of Cards API URLs ===");
        Log.d(TAG, "Card Back: " + DeckOfCardsAPI.getCardBackUrl());
        Log.d(TAG, "");
        
        int cardId = 0;
        for (Suit suit : Suit.values()) {
            Log.d(TAG, "--- " + suit.getDisplayName() + " ---");
            for (Rank rank : Rank.values()) {
                Card card = new Card(suit, rank, cardId++);
                String url = DeckOfCardsAPI.getCardImageUrl(card);
                Log.d(TAG, card.toString() + ": " + url);
            }
            Log.d(TAG, "");
        }
        
        Log.d(TAG, "Total cards: " + cardId);
        Log.d(TAG, "=== End of URLs ===");
    }
    
    /**
     * Get a sample card for testing
     */
    public static Card getSampleCard() {
        return new Card(Suit.HEARTS, Rank.ACE, 0);
    }
    
    /**
     * Print example URLs for testing
     */
    public static void printExampleUrls() {
        Log.d(TAG, "=== Example Card URLs ===");
        
        // Test cases matching the API examples
        Card[] examples = {
            new Card(Suit.HEARTS, Rank.NINE, 0),      // 9H
            new Card(Suit.SPADES, Rank.ACE, 1),       // AS
            new Card(Suit.HEARTS, Rank.TEN, 2),       // 0H
            new Card(Suit.DIAMONDS, Rank.KING, 3),    // KD
            new Card(Suit.CLUBS, Rank.QUEEN, 4),      // QC
            new Card(Suit.DIAMONDS, Rank.FIVE, 5)     // 5D
        };
        
        for (Card card : examples) {
            String url = DeckOfCardsAPI.getCardImageUrl(card);
            Log.d(TAG, card.toString() + " -> " + url);
            // Expected format: https://deckofcardsapi.com/static/img/9H.png
        }
        
        Log.d(TAG, "=== End Examples ===");
    }
}
