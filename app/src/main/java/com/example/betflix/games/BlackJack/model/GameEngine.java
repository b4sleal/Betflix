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
    private Hand splitHand; // Second hand for split
    private DeckManager deckManager;
    private int currentBet = 0;
    private int insuranceBet = 0;
    private int splitBet = 0; // Bet on split hand
    private boolean playingSplitHand = false;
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
        void onInsuranceOffered(int insuranceAmount);
        void onSurrenderEnabled(boolean enabled);
        void onSplitEnabled(boolean enabled);
        void onSplitHandActive(boolean isSecondHand);
        void onPlayerSplit();  // Called when split is performed to update UI
    }
    
    public GameEngine(GameEngineListener listener) {
        this.listener = listener;
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.deckManager = DeckManager.getInstance();
        this.playerHand = new Hand();
        this.dealerHand = new Hand();
        this.splitHand = new Hand();
        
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
        splitHand.clear();
        playingSplitHand = false;
        splitBet = 0;
        listener.onHandsCleared();
    }
    
    // Split hand management
    public Hand getSplitHand() {
        return splitHand;
    }
    
    public boolean hasSplit() {
        return splitHand.getCardCount() > 0;
    }
    
    public boolean isPlayingSplitHand() {
        return playingSplitHand;
    }
    
    public void setPlayingSplitHand(boolean playing) {
        this.playingSplitHand = playing;
        listener.onSplitHandActive(playing);
    }
    
    public Hand getActivePlayerHand() {
        return playingSplitHand ? splitHand : playerHand;
    }
    
    public int getSplitBet() {
        return splitBet;
    }
    
    public void setSplitBet(int bet) {
        this.splitBet = bet;
    }
    
    public void doubleSplitBet() {
        if (Betflix.wallet().getBalance() >= splitBet) {
            splitBet *= 2;
        }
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
    
    // Insurance betting
    public void setInsuranceBet(int amount) {
        this.insuranceBet = amount;
    }
    
    public int getInsuranceBet() {
        return insuranceBet;
    }
    
    public boolean canAffordInsurance() {
        return Betflix.wallet().getBalance() >= (currentBet / 2);
    }
    
    // Surrender support
    private boolean canSurrender = false;
    
    public void setCanSurrender(boolean canSurrender) {
        this.canSurrender = canSurrender;
    }
    
    public boolean canSurrender() {
        return canSurrender && playerHand.getCardCount() == 2;
    }
    
    // Split support
    public boolean canSplit() {
        if (playerHand.getCardCount() != 2) return false;
        if (hasSplit()) return false; // Already split, no re-split
        if (Betflix.wallet().getBalance() < currentBet) return false; // Can't afford
        
        // Check if both cards have same rank value
        List<Card> cards = playerHand.getCards();
        return cards.get(0).getValue() == cards.get(1).getValue();
    }
    
    /**
     * Perform the split - move second card from player hand to split hand
     */
    public void performSplit() {
        if (playerHand.getCardCount() != 2) return;
        
        // Remove second card from player hand and add to split hand
        List<Card> cards = playerHand.getCards();
        Card secondCard = cards.remove(1);
        splitHand.addCard(secondCard);
    }
    
    /**
     * Get total bet for split hands
     */
    public int getTotalBet() {
        return currentBet + splitBet;
    }
    
    /**
     * Deal card to the active player hand (main or split)
     */
    public Card dealCardToActiveHand(boolean faceUp) {
        Card card = deckManager.dealCard();
        getActivePlayerHand().addCard(card);
        return card;
    }
    
    /**
     * Deal card specifically to split hand
     */
    public Card dealCardToSplitHand(boolean faceUp) {
        Card card = deckManager.dealCard();
        splitHand.addCard(card);
        return card;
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
    
    public void playerSurrender() {
        currentState.onPlayerSurrender(this);
    }
    
    public void insuranceAccepted() {
        currentState.onInsuranceAccepted(this);
    }
    
    public void insuranceDeclined() {
        currentState.onInsuranceDeclined(this);
    }
    
    public void playerSplit() {
        currentState.onPlayerSplit(this);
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
