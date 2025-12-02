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
    
    @Override
    public void onEnter(GameEngine engine) {
        engine.clearHands();
        engine.updateMessage("Dealing...");
        
        // CRITICAL: Deduct bet from player's bankroll when dealing starts
        // This is the ONLY place the initial bet is deducted
        int bet = engine.getCurrentBet();
        Log.d("BlackjackGame", "=== NEW HAND ===");
        Log.d("BlackjackGame", "Placing wager: $" + bet + " | Balance: $" + Betflix.wallet().getBalance());
        Betflix.transaction().wager(bet, "Blackjack");

        // Deal initial 2 cards to player, 2 to dealer
        // Player: face up, face up
        // Dealer: face up, face down
        dealInitialCards(engine);
    }
    
    private void dealInitialCards(GameEngine engine) {
        // Deal to player
        Card playerCard1 = engine.dealCardToPlayer(true);
        engine.getListener().onCardDealt(playerCard1, true, true, 0);
        
        // Deal to dealer
        Card dealerCard1 = engine.dealCardToDealer(true);
        engine.getListener().onCardDealt(dealerCard1, false, true, 150);
        
        // Deal to player
        Card playerCard2 = engine.dealCardToPlayer(true);
        engine.getListener().onCardDealt(playerCard2, true, true, 300);
        
        // Deal to dealer (face down - hole card)
        Card dealerCard2 = engine.dealCardToDealer(false);
        engine.getListener().onCardDealt(dealerCard2, false, false, 450);
        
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
        
        // Standard blackjack rules: Dealer peeks for blackjack when showing Ace or 10
        if (shouldPeek && dealerHasBlackjack) {
            // Dealer peeks and has blackjack - reveal hole card
            engine.flipDealerHoleCard();
            engine.postDelayed(() -> {
                if (playerHasBlackjack) {
                    // Both have blackjack - Push (tie)
                    engine.setState(new GameOverState(false, "Push - Both have Blackjack!", true));
                } else {
                    // Only dealer has blackjack - dealer wins immediately
                    engine.setState(new GameOverState(false, "Dealer has Blackjack!"));
                }
            }, 500);
        } else if (playerHasBlackjack) {
            // Player has blackjack, dealer doesn't - flip dealer's hole card to show
            engine.flipDealerHoleCard();
            engine.postDelayed(() -> {
                engine.setState(new GameOverState(true, "Blackjack!"));
            }, 500);
        } else {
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
