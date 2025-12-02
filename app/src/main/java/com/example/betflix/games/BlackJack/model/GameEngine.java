package com.example.betflix.games.BlackJack.model;

import android.os.Handler;
import android.os.Looper;
import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.state.*;

import java.util.List;

/**
 * Core game engine implementing blackjack rules and state management
 * Coordinates between model, view, and state classes
 */
public class GameEngine {
    private GameState currentState;
    private Hand playerHand;
    private Hand dealerHand;
    private DeckManager deckManager;
    private int currentBet = 0;
    private GameEngineListener listener;
    private Handler mainHandler;
    
    public interface GameEngineListener {
        void onStateChanged(GameState newState);
        void onCardDealt(Card card, boolean isPlayer, boolean faceUp, int delay);
        void onHandsCleared();
        void onMessageUpdated(String message);
        void onActionsEnabled(boolean enabled);
        void onBettingEnabled(boolean enabled);
        void onScoreUpdated(long newScore);
        void onDealerHoleCardFlipped();
        void onHandValueUpdated(int playerValue, int dealerValue, boolean dealerHoleCardHidden);
    }
    
    public GameEngine(GameEngineListener listener) {
        this.listener = listener;
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.deckManager = DeckManager.getInstance();
        this.playerHand = new Hand();
        this.dealerHand = new Hand();
        
        // Start in betting state
        setState(new BettingState());
    }
    
    // State management
    public void setState(GameState newState) {
        if (currentState != null) {
            currentState.onExit(this);
        }
        currentState = newState;
        currentState.onEnter(this);
        listener.onStateChanged(newState);
    }
    
    public GameState getCurrentState() {
        return currentState;
    }
    
    public GameEngineListener getListener() {
        return listener;
    }
    
    // Hand management
    public Hand getPlayerHand() {
        return playerHand;
    }
    
    public Hand getDealerHand() {
        return dealerHand;
    }
    
    /**
     * Get dealer's visible score (excludes face-down hole card)
     * @param holeCardFaceDown true if dealer's second card is still hidden
     * @return visible dealer score
     */
    public int getDealerVisibleValue(boolean holeCardFaceDown) {
        if (!holeCardFaceDown || dealerHand.getCardCount() < 2) {
            // All cards visible or no hole card exists
            return dealerHand.calculateValue();
        }
        
        // Calculate value excluding second card (hole card)
        List<Card> cards = dealerHand.getCards();
        int value = 0;
        int aceCount = 0;
        
        // Only count first card and any additional cards (skip index 1)
        for (int i = 0; i < cards.size(); i++) {
            if (i == 1) continue; // Skip hole card
            
            Card card = cards.get(i);
            if (card.isAce()) {
                aceCount++;
                value += 11;
            } else {
                value += card.getValue();
            }
        }
        
        // Adjust Aces from 11 to 1 if needed
        while (value > 21 && aceCount > 0) {
            value -= 10;
            aceCount--;
        }
        
        return value;
    }
    
    public void clearHands() {
        playerHand.clear();
        dealerHand.clear();
        listener.onHandsCleared();
    }
    
    // Card dealing
    public Card dealCardToPlayer(boolean faceUp) {
        Card card = deckManager.dealCard();
        playerHand.addCard(card);
        return card;
    }
    
    public Card dealCardToDealer(boolean faceUp) {
        Card card = deckManager.dealCard();
        dealerHand.addCard(card);
        return card;
    }
    
    public void flipDealerHoleCard() {
        listener.onDealerHoleCardFlipped();
    }
    
    // Betting
    public void setBet(int amount) {
        if (Betflix.wallet().getBalance() >= amount) {
            currentBet = amount;
        }
    }
    
    public int getCurrentBet() {
        return currentBet;
    }
    
    public void doubleBet() {
        if (Betflix.wallet().getBalance() >= currentBet) {
            currentBet *= 2;
        }
    }
    
    public boolean canDouble() {
        return Betflix.wallet().getBalance() >= currentBet;
    }
    
    /**
     * Deduct amount from player's bankroll with validation
     * @param amount Amount to deduct
     * @return true if deduction was successful
     */
    public boolean deductFromScore(int amount) {
        if (Betflix.wallet().getBalance() >= amount) {
            Betflix.transaction().lose(amount, "Blackjack");
            updateScoreDisplay();
            return true;
        }
        return false;
    }
    
    /**
     * Add amount to player's bankroll
     * @param amount Amount to add
     */
    public void addToScore(int amount) {
        Betflix.transaction().win(amount, "Blackjack");
        updateScoreDisplay();
    }
    
    /**
     * Get current player bankroll
     * @return Current score
     */
    public double getCurrentScore() {
        return Betflix.wallet().getBalance();
    }

    public void resetBet() {
        currentBet = 0;
    }
    
    // Player actions - delegate to current state
    public void playerHit() {
        currentState.onPlayerHit(this);
    }
    
    public void playerStand() {
        currentState.onPlayerStand(this);
    }
    
    public void playerDouble() {
        currentState.onPlayerDouble(this);
    }
    
    public void dealNewRound() {
        currentState.onDeal(this);
    }
    
    // UI updates
    public void updateMessage(String message) {
        listener.onMessageUpdated(message);
    }
    
    public void enableActions(boolean enabled) {
        listener.onActionsEnabled(enabled);
    }
    
    public void enableBetting(boolean enabled) {
        listener.onBettingEnabled(enabled);
    }
    
    public void updateScoreDisplay() {
        listener.onScoreUpdated(Betflix.wallet().getBalance());
    }
    
    public void updateHandValues(boolean dealerHoleCardHidden) {
        int playerValue = playerHand.calculateValue();
        int dealerValue = dealerHoleCardHidden ? getDealerVisibleValue(true) : dealerHand.calculateValue();
        listener.onHandValueUpdated(playerValue, dealerValue, dealerHoleCardHidden);
    }
    
    // Utility
    public Handler getMainHandler() {
        return mainHandler;
    }
    
    public void postDelayed(Runnable action, long delayMillis) {
        mainHandler.postDelayed(action, delayMillis);
    }
    
    public void cleanup() {
        mainHandler.removeCallbacksAndMessages(null);
    }
}
