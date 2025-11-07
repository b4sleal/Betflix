package com.example.betflix.ui.wallet;

import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import static com.example.betflix.ui.wallet.WalletManager.formatAmount;

public class WalletAnimator {
    private static WalletManager manager;

    public WalletAnimator() {
        manager = WalletManager.getInstance();
    }

    public void animateOnce(String key, Runnable once, Runnable repeat) {
        if (!manager.hasData(key)) {
            once.run();
            manager.saveData(key, true);
        } else {
            repeat.run();
        }
    }
    public void numberViewAnimate(TextView view, float newValue, String key) {
        numberViewAnimate(view, newValue, key, "%s");
    }

    public void numberViewAnimate(TextView view, float newValue, String key, String format) {
        float oldValue = (float) manager.getData("numberViewAniamte_" + key, 0f);

        if (Float.compare(oldValue, newValue) != 0) {
            ValueAnimator animator = ValueAnimator.ofFloat(oldValue, newValue);
            animator.setDuration(1300);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(animation -> {
                float animatedValue = (float) animation.getAnimatedValue();
                view.setText(String.format(format, formatAmount(animatedValue)));
            });

            animator.start();
            manager.saveData("numberViewAniamte_" + key, newValue);
        } else {
            view.setText(String.format(format, formatAmount(newValue)));
        }
    }
}
