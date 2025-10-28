package com.example.betflix.games.BlackJack.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Chip animation for betting interactions
 * Handles chip movement, stacking, and payout effects
 */
public class ChipAnimator {
    
    private static final int CHIP_MOVE_DURATION = 300;
    private static final int CHIP_PAYOUT_DURATION = 400;
    private static final int BUTTON_PRESS_DURATION = 100;
    private static final int STAGGER_DELAY = 50;
    
    private static final AccelerateDecelerateInterpolator SMOOTH = new AccelerateDecelerateInterpolator();
    private static final DecelerateInterpolator DECELERATE = new DecelerateInterpolator();
    private static final OvershootInterpolator BOUNCE = new OvershootInterpolator(1.5f);
    
    /**
     * Animate chip from button to betting circle
     */
    public static void animateChipToBet(View chip, float endX, float endY, Runnable onComplete) {
        float startX = chip.getX();
        float startY = chip.getY();        
        chip.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        chip.setAlpha(1f);
        
        ObjectAnimator moveX = ObjectAnimator.ofFloat(chip, "x", startX, endX);
        ObjectAnimator moveY = ObjectAnimator.ofFloat(chip, "y", startY, endY);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(chip, "scaleX", 1f, 0.8f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(chip, "scaleY", 1f, 0.8f, 1f);
        
        moveX.setInterpolator(SMOOTH);
        moveY.setInterpolator(BOUNCE);
        scaleX.setInterpolator(SMOOTH);
        scaleY.setInterpolator(SMOOTH);
        
        AnimatorSet chipSet = new AnimatorSet();
        chipSet.playTogether(moveX, moveY, scaleX, scaleY);
        chipSet.setDuration(CHIP_MOVE_DURATION);
        
        chipSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                chip.setLayerType(View.LAYER_TYPE_NONE, null);
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        
        chipSet.start();
    }    
    /**
     * Animate chip payout (dealer to player) with stagger effect
     */
    public static void animateChipPayout(View chip, float endX, float endY, 
                                         int stackIndex, Runnable onComplete) {
        float startX = chip.getX();
        float startY = chip.getY();
        
        chip.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        chip.setAlpha(0f);
        chip.setScaleX(0.5f);
        chip.setScaleY(0.5f);
        
        // Stagger delay based on stack position
        long delay = stackIndex * STAGGER_DELAY;
        
        ObjectAnimator moveX = ObjectAnimator.ofFloat(chip, "x", startX, endX);
        ObjectAnimator moveY = ObjectAnimator.ofFloat(chip, "y", startY, endY);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(chip, "scaleX", 0.5f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(chip, "scaleY", 0.5f, 1f);
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(chip, "alpha", 0f, 1f);
        
        moveX.setInterpolator(DECELERATE);
        moveY.setInterpolator(DECELERATE);
        scaleX.setInterpolator(BOUNCE);
        scaleY.setInterpolator(BOUNCE);
        fadeIn.setInterpolator(SMOOTH);
        
        AnimatorSet payoutSet = new AnimatorSet();
        payoutSet.playTogether(moveX, moveY, scaleX, scaleY, fadeIn);
        payoutSet.setDuration(CHIP_PAYOUT_DURATION);
        payoutSet.setStartDelay(delay);        
        payoutSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                chip.setLayerType(View.LAYER_TYPE_NONE, null);
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        
        payoutSet.start();
    }
    
    /**
     * Button press feedback animation
     */
    public static void animateButtonPress(View button, Runnable onComplete) {
        button.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .setDuration(BUTTON_PRESS_DURATION)
            .setInterpolator(SMOOTH)
            .withEndAction(() -> {
                button.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(BUTTON_PRESS_DURATION)
                    .setInterpolator(BOUNCE)
                    .withEndAction(onComplete)
                    .start();
            })
            .start();
    }
    
    /**
     * Ripple effect on chip selection
     */
    public static void animateChipSelection(View chip) {
        chip.animate()
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(150)
            .setInterpolator(SMOOTH)
            .withEndAction(() -> {
                chip.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(150)
                    .setInterpolator(SMOOTH)
                    .start();
            })
            .start();
    }
}
