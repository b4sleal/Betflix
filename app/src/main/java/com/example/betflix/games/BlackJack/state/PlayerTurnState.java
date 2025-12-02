package com.example.betflix.games.BlackJack.state;

import com.example.betflix.Betflix;
import com.example.betflix.games.BlackJack.model.Card;
import com.example.betflix.games.BlackJack.model.GameEngine;

/**
 * Player's turn to make decisions
 */
public class PlayerTurnState extends GameState {
    
    @Override
    public void onEnter(GameEngine engine) {
        engine.enableActions(true);
        engine.updateMessage("Your turn - Hit or Stand?");
    }
    
    @Override
    public void onExit(GameEngine engine) {
        engine.enableActions(false);
    }
    
    @Override
    public void onPlayerHit(GameEngine engine) {
        Card card = engine.dealCardToPlayer(true);
        engine.getListener().onCardDealt(card, true, true, 0);
        
        // Update hand value display after card is dealt
        engine.postDelayed(() -> engine.updateHandValues(true), 300);
        
        // Check for bust after animation
        engine.postDelayed(() -> {
            if (engine.getPlayerHand().isBusted()) {
                // Flip dealer's hole card before showing loss
                engine.flipDealerHoleCard();
                engine.postDelayed(() -> {
                    engine.setState(new GameOverState(false, "Bust! You lose."));
                }, 500);
            } else if (engine.getPlayerHand().calculateValue() == 21) {
                // Auto-stand on 21
                engine.setState(new DealerTurnState());
            }
        }, 350);
    }
    
    @Override
    public void onPlayerStand(GameEngine engine) {
        engine.setState(new DealerTurnState());
    }
    
    @Override
    public void onPlayerDouble(GameEngine engine) {
        // Double the bet and deal one card, then stand
        if (engine.getPlayerHand().getCardCount() == 2 && 
            engine.canDouble()) {
            // CRITICAL FIX: Deduct the additional bet amount when doubling
            // Original bet was already deducted in DealingState
            // Now we deduct the matching amount to complete the double
            int originalBet = engine.getCurrentBet();
            engine.doubleBet(); // This doubles currentBet from X to 2X
            
            // Deduct the additional bet (the second half of the doubled bet)
//            engine.deductFromScore(originalBet);
            Betflix.transaction().raiseWager(originalBet, "Blackjack");

            Card card = engine.dealCardToPlayer(true);
            engine.getListener().onCardDealt(card, true, true, 0);
            
            // Update hand value display after card is dealt
            engine.postDelayed(() -> engine.updateHandValues(true), 300);
            
            engine.postDelayed(() -> {
                if (engine.getPlayerHand().isBusted()) {
                    // Flip dealer's hole card before showing loss
                    engine.flipDealerHoleCard();
                    engine.postDelayed(() -> {
                        engine.setState(new GameOverState(false, "Bust! You lose."));
                    }, 500);
                } else {
                    engine.setState(new DealerTurnState());
                }
            }, 350);
        }
    }
    
    @Override
    public String getStateName() {
        return "PlayerTurn";
    }
}
