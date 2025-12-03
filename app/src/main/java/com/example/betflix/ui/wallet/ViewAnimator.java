package com.example.betflix.ui.wallet;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.util.Log;
import android.view.animation.DecelerateInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.example.betflix.Betflix;
import com.example.betflix.Util;

import java.util.HashMap;
import java.util.Map;

public class ViewAnimator {
    public enum ViewFormat { NUMBER, BALANCE, TIME }
    public final Map<String, Object> states = new HashMap<>();
    Context context;

    public ViewAnimator(Context context) {
        this.context = context;
    }

    public void animateOnce(String key, Runnable once, Runnable repeat) {
        if (!states.containsKey(key)) {
            once.run();
            states.put(key, "true");
        } else {
            repeat.run();
        }
    }

    public void animateProgress(String key, ProgressBar progressBar, int progress, int duration) {
        int oldProgress = (int) states.getOrDefault(key, 0);
        progressBar.setProgress(oldProgress);
        progressBar.post(() -> progressBar.setProgress(oldProgress));

        if (oldProgress != progress) progressBar.post(() -> ObjectAnimator.ofInt(progressBar, "progress",
                        oldProgress, progress)
                .setDuration(duration)
                .start());

        states.put(key, progress);
    }

    public void removeAnimation(String key) {
        states.remove(key);
    }

    public void balanceViewAnimate(TextView view, long newValue, String key) {
        viewAnimate(view, newValue, key, ViewFormat.BALANCE);
    }

    public void numberViewAnimate(TextView view, long newValue, String key) {
        viewAnimate(view, newValue, key, ViewFormat.NUMBER);
    }

    public void timeViewAnimate(TextView view, long newValue, String key) {
        viewAnimate(view, newValue, key, ViewFormat.TIME);
    }

    public void viewAnimate(TextView view, long newValue, String key, ViewFormat format) {
        long oldValue = (long) states.getOrDefault("numberViewAnimate_" + key, 0L);
        Util.Runnable<Long> setText = (val) -> {
            switch (format) {
                case BALANCE:
                    view.setText(Util.formatAmount(val));
                    break;
                case TIME:
                    view.setText(Betflix.util().getTimeFrom(val));
                    break;
                case NUMBER:
                    view.setText(String.valueOf(val));
                    break;
            }
        };

        if (oldValue != newValue) {
            ValueAnimator animator = ValueAnimator.ofFloat(oldValue, newValue).setDuration(2000);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(animation -> {
                long animatedValue = ((Float) animation.getAnimatedValue()).longValue();
                setText.run(animatedValue);
            });

            animator.start();
            states.put("numberViewAnimate_" + key, newValue);
        } else {
            setText.run(newValue);
        }
    }
}
