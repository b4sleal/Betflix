package com.example.betflix.games.BlackJack.state;

import android.util.Log;
import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.GameEngine;
import com.example.betflix.ui.wallet.WalletManager;

/**
 * Dealing initial cards state
 */
public class DealingState extends GameState {
    private static final String TAG = "BlackjackGame";
    
    @Override
    public void onEnter(GameEngine engine) {
        Log.d(TAG, "========================================");
        Log.d(TAG, "=== DEALING STATE - NEW ROUND ===");
        Log.d(TAG, "========================================");
        engine.clearHands();
        engine.updateMessage("Dealing...");
        
        // CRITICAL: Deduct bet from player's bankroll when dealing starts
        // This is the ONLY place the initial bet is deducted
        int bet = engine.getCurrentBet();
        Log.d(TAG, "=== NEW HAND ===");
        Log.d(TAG, "Placing wager: $" + bet + " | Balance: $" + Betflix.wallet().getBalance());
        Betflix.transaction().wager(bet, "Blackjack");
        Log.d(TAG, "Balance after wager: $" + Betflix.wallet().getBalance());

        // Deal initial 2 cards to player, 2 to dealer
        // Player: face up, face up
        // Dealer: face up, face down
        Log.d(TAG, "--- Initial Deal Starting ---");
        dealInitialCards(engine);
    }
    
    private void dealInitialCards(GameEngine engine) {
        // Deal to player
        Card playerCard1 = engine.dealCardToPlayer(true);
        Log.d(TAG, "Player Card 1: " + playerCard1.toString());
        engine.getListener().onCardDealt(playerCard1, true, true, 0);
        
        // Deal to dealer
        Card dealerCard1 = engine.dealCardToDealer(true);
        Log.d(TAG, "Dealer Card 1 (UP): " + dealerCard1.toString());
        engine.getListener().onCardDealt(dealerCard1, false, true, 150);
        
        // Deal to player
        Card playerCard2 = engine.dealCardToPlayer(true);
        Log.d(TAG, "Player Card 2: " + playerCard2.toString());
        engine.getListener().onCardDealt(playerCard2, true, true, 300);
        
        // Deal to dealer (face down - hole card)
        Card dealerCard2 = engine.dealCardToDealer(false);
        Log.d(TAG, "Dealer Card 2 (HOLE): " + dealerCard2.toString() + " (face down)");
        engine.getListener().onCardDealt(dealerCard2, false, false, 450);
        
        Log.d(TAG, "Player initial hand value: " + engine.getPlayerHand().calculateValue());
        Log.d(TAG, "Dealer showing: " + dealerCard1.getValue() + " (Ace: " + dealerCard1.isAce() + ")");
        
        // Update hand values display (dealer hole card hidden)
        engine.postDelayed(() -> engine.updateHandValues(true), 500);
        
        // Check for blackjack after dealing (600ms delay for animations)
        engine.postDelayed(() -> checkInitialState(engine), 600);
    }
    
    private void checkInitialState(GameEngine engine) {
        boolean playerHasBlackjack = engine.getPlayerHand().isBlackjack();
        boolean dealerHasBlackjack = engine.getDealerHand().isBlackjack();
        
        // Get dealer's up-card value for peek logic
        int dealerUpCardValue = engine.getDealerHand().getCards().get(0).getValue();
        boolean dealerUpCardIsAce = engine.getDealerHand().getCards().get(0).isAce();
        boolean shouldPeek = dealerUpCardIsAce || dealerUpCardValue == 10;
        
        Log.d(TAG, "--- Initial State Check ---");
        Log.d(TAG, "Player has Blackjack: " + playerHasBlackjack);
        Log.d(TAG, "Dealer has Blackjack: " + dealerHasBlackjack);
        Log.d(TAG, "Dealer up card is Ace: " + dealerUpCardIsAce);
        Log.d(TAG, "Dealer should peek (Ace or 10): " + shouldPeek);
        
        // INSURANCE: When dealer shows Ace, offer insurance before checking blackjack
        if (dealerUpCardIsAce && engine.canAffordInsurance()) {
            Log.d(TAG, ">>> INSURANCE TRIGGER: Dealer shows Ace, player can afford insurance");
            Log.d(TAG, "Transitioning to InsuranceState");
            // Transition to InsuranceState - it will handle blackjack resolution
            engine.setState(new InsuranceState(playerHasBlackjack, dealerHasBlackjack));
            return;
        } else if (dealerUpCardIsAce) {
            Log.d(TAG, "Dealer shows Ace but player cannot afford insurance (balance: $" + Betflix.wallet().getBalance() + ")");
        }
        
        // Standard blackjack rules: Dealer peeks for blackjack when showing Ace or 10
        if (shouldPeek && dealerHasBlackjack) {
            Log.d(TAG, ">>> DEALER BLACKJACK DETECTED via peek");
            // Dealer peeks and has blackjack - reveal hole card
            engine.flipDealerHoleCard();
            engine.postDelayed(() -> {
                if (playerHasBlackjack) {
                    Log.d(TAG, "Both have Blackjack - PUSH");
                    // Both have blackjack - Push (tie)
                    engine.setState(new GameOverState(false, "Push - Both have Blackjack!", true));
                } else {
                    Log.d(TAG, "Dealer wins with Blackjack");
                    // Only dealer has blackjack - dealer wins immediately
                    engine.setState(new GameOverState(false, "Dealer has Blackjack!"));
                }
            }, 500);
        } else if (playerHasBlackjack) {
            Log.d(TAG, ">>> PLAYER BLACKJACK! Dealer does not have BJ");
            // Player has blackjack, dealer doesn't - flip dealer's hole card to show
            engine.flipDealerHoleCard();
            engine.postDelayed(() -> {
                engine.setState(new GameOverState(true, "Blackjack!"));
            }, 500);
        } else {
            Log.d(TAG, "No immediate blackjacks - Transitioning to PlayerTurnState");
            // No blackjack - continue to player's turn
            // Note: If dealer peeked and didn't have blackjack, players now know dealer doesn't have 21
            engine.setState(new PlayerTurnState());
        }
    }
    
    @Override
    public void onExit(GameEngine engine) {
        // Nothing to clean up
    }
    
    @Override
    public String getStateName() {
        return "Dealing";
    }
}
