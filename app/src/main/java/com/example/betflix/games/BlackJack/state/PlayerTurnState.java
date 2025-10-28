package com.example.betflix.games.BlackJack.state;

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
        engine.animateCardDeal(card, true, 0);
        
        // Check for bust after animation
        engine.postDelayed(() -> {
            if (engine.getPlayerHand().isBusted()) {
                engine.setState(new GameOverState(false, "Bust! You lose."));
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
            engine.doubleBet();
            Card card = engine.dealCardToPlayer(true);
            engine.animateCardDeal(card, true, 0);
            
            engine.postDelayed(() -> {
                if (engine.getPlayerHand().isBusted()) {
                    engine.setState(new GameOverState(false, "Bust! You lose."));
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
