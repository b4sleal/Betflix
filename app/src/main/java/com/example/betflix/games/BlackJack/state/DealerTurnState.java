package com.example.betflix.games.BlackJack.state;

import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.GameEngine;

/**
 * Dealer's automated turn
 * Dealer must hit on 16 or less, stand on 17 or more
 */
public class DealerTurnState extends GameState {
    
    @Override
    public void onEnter(GameEngine engine) {
        engine.updateMessage("Dealer's turn...");
        
        // Flip dealer's face-down card
        engine.flipDealerHoleCard();
        
        // Update hand values to show full dealer value
        engine.postDelayed(() -> engine.updateHandValues(false), 400);
        
        // Start dealer's automated play after flip animation
        engine.postDelayed(() -> playDealerHand(engine), 500);
    }
    
    private void playDealerHand(GameEngine engine) {
        int dealerValue = engine.getDealerHand().calculateValue();
        
        // Dealer hits on 16 or less
        if (dealerValue < 17) {
            Card card = engine.dealCardToDealer(true);
            engine.getListener().onCardDealt(card, false, true, 0);
            
            // Update hand value display
            engine.postDelayed(() -> engine.updateHandValues(false), 300);
            
            // Continue after animation
            engine.postDelayed(() -> playDealerHand(engine), 800);
        } else {
            // Dealer stands, determine winner
            engine.postDelayed(() -> determineWinner(engine), 500);
        }
    }
    
    private void determineWinner(GameEngine engine) {
        int playerValue = engine.getPlayerHand().calculateValue();
        int dealerValue = engine.getDealerHand().calculateValue();
        
        boolean playerWins;
        String message;
        boolean isPush = false;
        
        if (dealerValue > 21) {
            playerWins = true;
            message = "Dealer busts! You win!";
        } else if (playerValue > dealerValue) {
            playerWins = true;
            message = "You win!";
        } else if (playerValue < dealerValue) {
            playerWins = false;
            message = "Dealer wins.";
        } else {
            playerWins = false;
            message = "Push (Tie)";
            isPush = true;
        }
        
        engine.setState(new GameOverState(playerWins, message, isPush));
    }
    
    @Override
    public void onExit(GameEngine engine) {
        // Nothing to clean up
    }
    
    @Override
    public String getStateName() {
        return "DealerTurn";
    }
}
