package com.example.betflix.games.BlackJack.animation;

import android.os.Handler;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Manages animation queue to prevent overlapping animations
 * Ensures smooth sequential card dealing and flipping
 * Shares Handler with GameEngine to reduce memory overhead
 */
public class AnimationController {
    private Queue<Runnable> animationQueue = new LinkedList<>();
    private boolean isAnimating = false;
    private Handler mainHandler;
    
    /**
     * Constructor that accepts shared Handler from GameEngine
     * @param sharedHandler Handler instance from GameEngine
     */
    public AnimationController(Handler sharedHandler) {
        this.mainHandler = sharedHandler;
    }
    
    /**
     * Add animation to queue and process if ready
     */
    public void enqueueAnimation(Runnable animation) {
        animationQueue.offer(animation);
        processNext();
    }
    
    /**
     * Process next animation in queue
     */
    private void processNext() {
        if (!isAnimating && !animationQueue.isEmpty()) {
            isAnimating = true;
            Runnable nextAnimation = animationQueue.poll();
            if (nextAnimation != null) {
                mainHandler.post(nextAnimation);
            }
        }
    }
    
    /**
     * Mark current animation as complete and process next
     */
    public void onAnimationComplete() {
        isAnimating = false;
        processNext();
    }
    
    /**
     * Cancel all pending animations
     * Does not clear Handler since it's shared with GameEngine
     */
    public void cancelAll() {
        animationQueue.clear();
        isAnimating = false;
        // Note: Handler cleanup is handled by GameEngine.cleanup()
    }
    
    /**
     * Check if animations are currently running
     */
    public boolean isAnimating() {
        return isAnimating;
    }
    
    /**
     * Get pending animation count
     */
    public int getPendingCount() {
        return animationQueue.size();
    }
}
