package com.example.betflix.games.BlackJack.state;

import com.example.betflix.games.BlackJack.model.GameEngine;

/**
 * Initial state - waiting for player to place bet and deal
 */
public class BettingState extends GameState {
    
    @Override
    public void onEnter(GameEngine engine) {
        engine.enableBetting(true);
        engine.enableActions(false);
        engine.updateMessage("Place your bet and tap Deal");
    }
    
    @Override
    public void onExit(GameEngine engine) {
        engine.enableBetting(false);
    }
    
    @Override
    public void onDeal(GameEngine engine) {
        if (engine.getCurrentBet() > 0) {
            engine.setState(new DealingState());
        }
    }
    
    @Override
    public String getStateName() {
        return "Betting";
    }
}
