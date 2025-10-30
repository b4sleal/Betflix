package com.example.betflix.games.BlackJack.utils;

import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.Rank;
import com.example.betflix.games.BlackJack.model.Suit;

/**
 * Utility class for generating Deck of Cards API URLs
 * API Documentation: https://deckofcardsapi.com/
 */
public class DeckOfCardsAPI {
    
    // Base URL for card images
    private static final String BASE_IMAGE_URL = "https://deckofcardsapi.com/static/img/";
    
    // Card back image
    private static final String CARD_BACK_URL = BASE_IMAGE_URL + "back.png";
    
    /**
     * Get the URL for a specific card's image
     * @param card The card to get the image URL for
     * @return URL string for the card image in PNG format
     */
    public static String getCardImageUrl(Card card) {
        if (card == null) {
            return CARD_BACK_URL;
        }
        
        String cardCode = getCardCode(card);
        return BASE_IMAGE_URL + cardCode + ".png";
    }
    
    /**
     * Get the URL for the card back image
     * @return URL string for the card back image
     */
    public static String getCardBackUrl() {
        return CARD_BACK_URL;
    }
    
    /**
     * Convert a Card object to the API's card code format
     * Format: [Value][Suit] where:
     * - Value: A, 2-9, 0 (for 10), J, Q, K
     * - Suit: S (Spades), D (Diamonds), C (Clubs), H (Hearts)
     * 
     * Examples: AS (Ace of Spades), 0H (10 of Hearts), KD (King of Diamonds)
     */
    private static String getCardCode(Card card) {
        String value = getRankCode(card.getRank());
        String suit = getSuitCode(card.getSuit());
        return value + suit;
    }
    
    /**
     * Get the single-character rank code for the API
     */
    private static String getRankCode(Rank rank) {
        switch (rank) {
            case ACE:
                return "A";
            case TWO:
                return "2";
            case THREE:
                return "3";
            case FOUR:
                return "4";
            case FIVE:
                return "5";
            case SIX:
                return "6";
            case SEVEN:
                return "7";
            case EIGHT:
                return "8";
            case NINE:
                return "9";
            case TEN:
                return "0"; // API uses "0" for 10
            case JACK:
                return "J";
            case QUEEN:
                return "Q";
            case KING:
                return "K";
            default:
                throw new IllegalArgumentException("Unknown rank: " + rank);
        }
    }
    
    /**
     * Get the single-character suit code for the API
     */
    private static String getSuitCode(Suit suit) {
        switch (suit) {
            case SPADES:
                return "S";
            case DIAMONDS:
                return "D";
            case CLUBS:
                return "C";
            case HEARTS:
                return "H";
            default:
                throw new IllegalArgumentException("Unknown suit: " + suit);
        }
    }
}
