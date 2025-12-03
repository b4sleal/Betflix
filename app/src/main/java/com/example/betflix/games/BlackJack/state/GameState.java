package com.example.betflix.games.BlackJack.state;

import com.example.betflix.games.BlackJack.model.GameEngine;

/**
 * Abstract base class for game states
 * Implements State pattern for game flow management
 */
public abstract class GameState {
    
    /**
     * Called when entering this state
     */
    public abstract void onEnter(GameEngine engine);
    
    /**
     * Called when exiting this state
     */
    public abstract void onExit(GameEngine engine);
    
    /**
     * Handle player hit action
     */
    public void onPlayerHit(GameEngine engine) {
        // Default: do nothing (override in valid states)
    }
    
    /**
     * Handle player stand action
     */
    public void onPlayerStand(GameEngine engine) {
        // Default: do nothing (override in valid states)
    }
    
    /**
     * Handle player double down action
     */
    public void onPlayerDouble(GameEngine engine) {
        // Default: do nothing (override in valid states)
    }
    
    /**
     * Handle player surrender action (forfeit half bet)
     */
    public void onPlayerSurrender(GameEngine engine) {
        // Default: do nothing (override in valid states)
    }
    
    /**
     * Handle player split action (split pairs into two hands)
     */
    public void onPlayerSplit(GameEngine engine) {
        // Default: do nothing (override in valid states)
    }
    
    /**
     * Handle insurance accepted
     */
    public void onInsuranceAccepted(GameEngine engine) {
        // Default: do nothing (override in InsuranceState)
    }
    
    /**
     * Handle insurance declined
     */
    public void onInsuranceDeclined(GameEngine engine) {
        // Default: do nothing (override in InsuranceState)
    }
    
    /**
     * Handle deal action
     */
    public void onDeal(GameEngine engine) {
        // Default: do nothing (override in valid states)
    }
    
    /**
     * Get state name for debugging
     */
    public abstract String getStateName();
}
