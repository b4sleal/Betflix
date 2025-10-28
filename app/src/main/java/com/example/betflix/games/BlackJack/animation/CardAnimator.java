package com.example.betflix.games.BlackJack.animation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.Camera;
import android.graphics.Matrix;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import com.example.betflix.games.BlackJack.views.CardView;

/**
 * Advanced card animations with realistic physics and 3D effects
 * Features curved trajectories, 3D flips, and smooth transitions
 */
public class CardAnimator {
    
    // Animation durations
    private static final int DEAL_DURATION = 400;
    private static final int FLIP_DURATION = 500;
    private static final int WIN_PULSE_DURATION = 600;
    private static final int LOSE_FADE_DURATION = 400;    
    // Interpolators for realistic motion
    private static final PathInterpolator DEAL_CURVE = new PathInterpolator(0.42f, 0f, 0.58f, 1f);
    private static final OvershootInterpolator BOUNCE = new OvershootInterpolator(1.2f);
    private static final AccelerateDecelerateInterpolator SMOOTH = new AccelerateDecelerateInterpolator();
    
    /**
     * Listener for animation completion
     */
    public interface AnimationListener {
        void onAnimationComplete();
    }
    
    /**
     * Animate card dealing from deck position to target
     * Uses curved trajectory with rotation and bounce landing
     */
    public static void animateDeal(CardView card, float startX, float startY, 
                                   float endX, float endY, AnimationListener listener) {
        // Set starting position
        card.setX(startX);
        card.setY(startY);
        card.setAlpha(0f);
        card.setRotation(0f);
        card.setScaleX(1f);
        card.setScaleY(1f);
        
        // Enable hardware acceleration for smooth animation
        card.setLayerType(View.LAYER_TYPE_HARDWARE, null);        
        // Create curved path animation
        ObjectAnimator moveX = ObjectAnimator.ofFloat(card, "x", startX, endX);
        ObjectAnimator moveY = ObjectAnimator.ofFloat(card, "y", startY, endY);
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(card, "alpha", 0f, 1f);
        ObjectAnimator rotate = ObjectAnimator.ofFloat(card, "rotation", -5f, 0f);
        
        moveX.setInterpolator(DEAL_CURVE);
        moveY.setInterpolator(BOUNCE);
        fadeIn.setInterpolator(SMOOTH);
        rotate.setInterpolator(SMOOTH);
        
        AnimatorSet dealSet = new AnimatorSet();
        dealSet.playTogether(moveX, moveY, fadeIn, rotate);
        dealSet.setDuration(DEAL_DURATION);
        
        dealSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                card.setLayerType(View.LAYER_TYPE_NONE, null);
                if (listener != null) {
                    listener.onAnimationComplete();
                }
            }
        });
        
        dealSet.start();
    }    
    /**
     * 3D card flip animation using Camera for true perspective
     * Flips card around Y-axis with scale effect for depth
     */
    public static void animateFlip(CardView card, boolean showFace, AnimationListener listener) {
        card.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        
        ValueAnimator flipAnimator = ValueAnimator.ofFloat(0f, 180f);
        flipAnimator.setDuration(FLIP_DURATION);
        flipAnimator.setInterpolator(SMOOTH);
        
        final Camera camera = new Camera();
        final Matrix matrix = new Matrix();
        
        flipAnimator.addUpdateListener(animation -> {
            float degrees = (float) animation.getAnimatedValue();
            
            // Apply 3D rotation using Camera
            camera.save();
            camera.rotateY(degrees);
            camera.getMatrix(matrix);
            camera.restore();
            
            // Center the rotation pivot
            matrix.preTranslate(-card.getWidth() / 2f, -card.getHeight() / 2f);
            matrix.postTranslate(card.getWidth() / 2f, card.getHeight() / 2f);
            
            card.setAnimationMatrix(matrix);
            
            // Scale for perspective effect
            float scale = 1f - Math.abs(degrees - 90f) / 180f * 0.2f;
            card.setScaleX(scale);
            card.setScaleY(scale);            
            // Flip card face at 90 degrees (halfway through rotation)
            if (degrees >= 90f && card.isFaceUp() != showFace) {
                card.setFaceUp(showFace);
            }
        });
        
        flipAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                card.setLayerType(View.LAYER_TYPE_NONE, null);
                card.setAnimationMatrix(null);
                card.setScaleX(1f);
                card.setScaleY(1f);
                if (listener != null) {
                    listener.onAnimationComplete();
                }
            }
        });
        
        flipAnimator.start();
    }    
    /**
     * Win animation - cards pulse with scale and glow effect
     */
    public static void animateWin(CardView card, AnimationListener listener) {
        card.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(card, "scaleX", 1f, 1.15f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(card, "scaleY", 1f, 1.15f, 1f);
        ObjectAnimator elevation = ObjectAnimator.ofFloat(card, "elevation", 0f, 8f, 0f);
        
        scaleX.setInterpolator(SMOOTH);
        scaleY.setInterpolator(SMOOTH);
        elevation.setInterpolator(SMOOTH);
        
        AnimatorSet winSet = new AnimatorSet();
        winSet.playTogether(scaleX, scaleY, elevation);
        winSet.setDuration(WIN_PULSE_DURATION);
        
        winSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                card.setLayerType(View.LAYER_TYPE_NONE, null);
                if (listener != null) {
                    listener.onAnimationComplete();
                }
            }
        });
        
        winSet.start();
    }    
    /**
     * Loss animation - cards fade to gray and shrink
     */
    public static void animateLoss(CardView card, AnimationListener listener) {
        card.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(card, "scaleX", 1f, 0.9f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(card, "scaleY", 1f, 0.9f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(card, "alpha", 1f, 0.6f);
        
        scaleX.setInterpolator(SMOOTH);
        scaleY.setInterpolator(SMOOTH);
        alpha.setInterpolator(SMOOTH);
        
        AnimatorSet lossSet = new AnimatorSet();
        lossSet.playTogether(scaleX, scaleY, alpha);
        lossSet.setDuration(LOSE_FADE_DURATION);
        
        lossSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                card.setLayerType(View.LAYER_TYPE_NONE, null);
                if (listener != null) {
                    listener.onAnimationComplete();
                }
            }
        });
        
        lossSet.start();
    }
    
    /**
     * Cancel all animations on a card view
     */
    public static void cancelAnimations(CardView card) {
        card.animate().cancel();
        card.setLayerType(View.LAYER_TYPE_NONE, null);
        card.setAnimationMatrix(null);
        card.setScaleX(1f);
        card.setScaleY(1f);
        card.setAlpha(1f);
        card.setRotation(0f);
    }
}
