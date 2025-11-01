package com.example.betflix.ui.wallet;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

import com.example.betflix.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;

public class WalletMoneySource extends MaterialCardView {

    private TextView titleView, amountView;
    private ImageView iconView;
    private CircularProgressIndicator progressBar;
    private MaterialButton spendButton;

    public enum CardState {
        AVAILABLE, USED, SELECTED
    }

    public WalletMoneySource(Context context) {
        super(context);
        init(context);
    }

    public WalletMoneySource(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public WalletMoneySource(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.fragment_wallet_money_source, this, true);
        titleView = findViewById(R.id.cardTitle);
        amountView = findViewById(R.id.cardAmount);
        iconView = findViewById(R.id.cardIcon);
        progressBar = findViewById(R.id.progress_circular);
        spendButton = findViewById(R.id.spendButton);
    }

    // Setters
    public void setTitle(String title) {
        titleView.setText(title);
    }

    public void setAmount(String amount) {
        amountView.setText(amount);
    }

    public void setIcon(int resId) {
        iconView.setImageResource(resId);
    }

    public void setProgress(int progress) {
        progressBar.setProgress(progress);
    }

    public void setProgressColor(int color) {
        progressBar.setIndicatorColor(color);
    }

    public void setIconColor(int color) {
        iconView.setColorFilter(color);
    }

    public void setCardOutlineColor(int color) {
        setStrokeColor(color);
    }

    public void setCardState(CardState state) {
        switch (state) {
            case AVAILABLE:
                spendButton.setText("Spend");
                spendButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), R.color.green)));
                setStrokeColor(ContextCompat.getColor(getContext(), R.color.green));
                setProgressColor(ContextCompat.getColor(getContext(), R.color.green));
                setIconColor(ContextCompat.getColor(getContext(), R.color.green));
                break;

            case USED:
                spendButton.setText("Depleted");
                spendButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), R.color.red)));
                setStrokeColor(ContextCompat.getColor(getContext(), R.color.red));
                setProgressColor(ContextCompat.getColor(getContext(), R.color.red));
                setIconColor(ContextCompat.getColor(getContext(), R.color.red));
                break;

            case SELECTED:
                spendButton.setText("Active");
                spendButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), R.color.blue)));
                setStrokeColor(ContextCompat.getColor(getContext(), R.color.blue));
                setProgressColor(ContextCompat.getColor(getContext(), R.color.blue));
                setIconColor(ContextCompat.getColor(getContext(), R.color.blue));
                break;
        }
    }
}