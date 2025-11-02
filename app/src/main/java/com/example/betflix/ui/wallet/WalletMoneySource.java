package com.example.betflix.ui.wallet;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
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

    public enum CardState { AVAILABLE, USED, SELECTED }

    public WalletMoneySource(Context context) { super(context); init(context); }
    public WalletMoneySource(Context context, AttributeSet attrs) { super(context, attrs); init(context); }
    public WalletMoneySource(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(context); }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.fragment_wallet_money_source, this, true);
        titleView = findViewById(R.id.cardTitle);
        amountView = findViewById(R.id.cardAmount);
        iconView = findViewById(R.id.cardIcon);
        progressBar = findViewById(R.id.progress_circular);
        spendButton = findViewById(R.id.spendButton);
    }

    public WalletMoneySource setup(String title, String amount, int iconRes, int progress, CardState state) {
        setTitle(title);
        setAmount(amount);
        setIcon(iconRes);
        setProgress(progress);
        setCardState(state);

        return this;
    }

    public MaterialButton getSpendButton() { return spendButton; }
    public String getTitle() { return titleView.getText().toString(); }
    public void setTitle(String title) { titleView.setText(title); }
    public void setAmount(String amount) { amountView.setText(amount); }
    public void setIcon(int resId) { iconView.setImageResource(resId); }
    public void setProgress(int progress) {
        progressBar.post(() -> progressBar.setProgress(progress, true));
    }

    public void setCardState(CardState state) {
        switch (state) {
            case AVAILABLE: setVisuals(R.color.green, "Spend"); break;
            case USED: setVisuals(R.color.red, "Depleted"); break;
            case SELECTED: setVisuals(R.color.blue, "Active"); break;
        }
    }

    private void setVisuals(int colorRes, String buttonText) {
        int color = ContextCompat.getColor(getContext(), colorRes);
        spendButton.setText(buttonText);
        spendButton.setBackgroundTintList(ColorStateList.valueOf(color));
        progressBar.setIndicatorColor(color);
        iconView.setColorFilter(color);
        setStrokeColor(color);
    }
}