package com.example.betflix.games.BlackJack.state;

import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.GameEngine;
import com.example.betflix.games.Common;

/**
 * Dealing initial cards state
 */
public class DealingState extends GameState {
    
    @Override
    public void onEnter(GameEngine engine) {
        engine.clearHands();
        engine.updateMessage("Dealing...");
        
        // FIX: Deduct bet from player's bankroll when dealing starts
        Common.SCORE -= engine.getCurrentBet();
        engine.updateScoreDisplay();
        
        // Deal initial 2 cards to player, 2 to dealer
        // Player: face up, face up
        // Dealer: face up, face down
        dealInitialCards(engine);
    }
    
    private void dealInitialCards(GameEngine engine) {
        // Deal to player
        Card playerCard1 = engine.dealCardToPlayer(true);
        engine.animateCardDeal(playerCard1, true, 0);
        
        // Deal to dealer
        Card dealerCard1 = engine.dealCardToDealer(true);
        engine.animateCardDeal(dealerCard1, false, 150);
        
        // Deal to player
        Card playerCard2 = engine.dealCardToPlayer(true);
        engine.animateCardDeal(playerCard2, true, 300);
        
        // Deal to dealer (face down)
        Card dealerCard2 = engine.dealCardToDealer(false);
        engine.animateCardDeal(dealerCard2, false, 450);
        
        // Check for blackjack after dealing (600ms delay for animations)
        engine.postDelayed(() -> checkInitialState(engine), 600);
    }
    
    private void checkInitialState(GameEngine engine) {
        boolean playerHasBlackjack = engine.getPlayerHand().isBlackjack();
        boolean dealerHasBlackjack = engine.getDealerHand().isBlackjack();
        
        // FIX: Check for dealer blackjack (standard blackjack rules)
        if (playerHasBlackjack && dealerHasBlackjack) {
            // Both have blackjack - Push (tie)
            engine.setState(new GameOverState(false, "Push - Both have Blackjack!", true));
        } else if (dealerHasBlackjack) {
            // Only dealer has blackjack - dealer wins immediately
            engine.setState(new GameOverState(false, "Dealer has Blackjack!"));
        } else if (playerHasBlackjack) {
            // Only player has blackjack - player wins
            engine.setState(new GameOverState(true, "Blackjack!"));
        } else {
            // No blackjack - continue to player's turn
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
