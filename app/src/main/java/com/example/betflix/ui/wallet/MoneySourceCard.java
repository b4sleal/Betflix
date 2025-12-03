package com.example.betflix.ui.wallet;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;


public class MoneySourceCard extends MaterialCardView {

    public TextView titleView;
    private TextView amountView;
    private ImageView iconView;
    public CircularProgressIndicator progressBar;
    MaterialButton spendButton;
    public boolean firstBind = true;

    public MoneySourceCard(Context context) { super(context); init(context); }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.fragment_wallet_money_source, this, true);
        titleView = findViewById(R.id.cardTitle);
        amountView = findViewById(R.id.cardAmount);
        iconView = findViewById(R.id.cardIcon);
        progressBar = findViewById(R.id.progress_circular);
        spendButton = findViewById(R.id.spendButton);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        setLayoutParams(params);
    }

    public MoneySourceCard bind(MoneySource moneySource) {
        titleView.setText(moneySource.title);
        Betflix.animator().balanceViewAnimate(amountView, moneySource.amount, moneySource.title);
        iconView.setImageResource(getDrawable(moneySource.icon));

        if (moneySource.amount <= 0) {
            setVisuals(R.color.red, getContext().getString(R.string.depleted));
        } else if (moneySource.active) {
            setVisuals(R.color.blue, getContext().getString(R.string.active));
        } else {
            setVisuals(R.color.green, getContext().getString(R.string.spend));
        }

        int newProgress = (int)((moneySource.amount / (float) moneySource.max) * 100);
        Betflix.animator().animateProgress("progress_" + moneySource.title, progressBar, newProgress, 1500);



//
//        Betflix.animator().animateOnce(
//                "progress_" + moneySource.title,
//                () -> ObjectAnimator.ofInt(progressBar, "progress", moneySource.oldProgress, newProgress)
//                                .setDuration(1000)
//                                .start(),
//                () -> progressBar.post(() -> progressBar.setProgress(newProgress))
//        );
//
//        moneySource.oldProgress = newProgress;

        return this;
    }

    private void setVisuals(int colorRes, String buttonText) {
        int color = ContextCompat.getColor(getContext(), colorRes);
        spendButton.setText(buttonText);
        spendButton.setBackgroundTintList(ColorStateList.valueOf(color));
        progressBar.setIndicatorColor(color);
        iconView.setColorFilter(color);
        setStrokeColor(color);
    }

    private int getDrawable(String name) {
        return getContext()
                .getResources()
                .getIdentifier(name, "drawable", getContext().getPackageName());
    }
}