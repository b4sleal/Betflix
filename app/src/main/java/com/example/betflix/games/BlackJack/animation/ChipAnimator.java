package com.example.betflix.games.BlackJack.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Chip animation for betting interactions
 * Handles button press feedback and chip selection animations
 */
public class ChipAnimator {
    
    private static final int BUTTON_PRESS_DURATION = 100;
    
    private static final AccelerateDecelerateInterpolator SMOOTH = new AccelerateDecelerateInterpolator();
    private static final OvershootInterpolator BOUNCE = new OvershootInterpolator(1.5f);
    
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
