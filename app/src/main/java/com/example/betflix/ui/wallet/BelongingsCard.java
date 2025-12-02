package com.example.betflix.ui.wallet;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.Util;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.CardLayout;
import com.google.android.material.button.MaterialButton;

public class BelongingsCard extends CardLayout {
    Context context;
    Belonging belonging;

    public BelongingsCard(Context context) { super(context); this.context = context;  }

    public BelongingsCard bind(Belonging belonging) {
        this.belonging = belonging;
        data = new CardData(CardData.Type.INFO);
        data.setTitle(belonging.title);
        data.setIconRes(getDrawable(belonging.icon));

        setupData();
        setupStyle();
        applyData();

        return this;
    }

    public void setupData() {
        if (belonging.sold) {
            data.setBadgeText("SOLD");
            data.setDescription(Util.formatAmount(-belonging.amount));
            Betflix.animator().animateOnce(
                    "cardalpha_" + data.title,
                    () -> animate().alpha(0.5f).setDuration(500).start(),
                    () -> setAlpha(0.5f));
        } else {
            data.setBadgeText(getContext().getString(R.string.sell));
            data.setDescription(Util.formatAmount(belonging.amount));
        }
    }

    @Override
    public void setupStyle() {
        super.setupStyle();

        cardView.setCardBackgroundColor(getResources().getColor(R.color.belonging_card_background));
        cardView.setStrokeColor(getResources().getColor(R.color.card_outline));
        cardView.setRadius(getDp(20));
        iconxView.setVisibility(GONE);

        if (belonging.sold) {
            iconView.setColorFilter(getResources().getColor(R.color.red2));
            badgeView.setBackgroundColor(getResources().getColor(R.color.red2));
        } else {
            iconView.setColorFilter(getResources().getColor(R.color.green2));
            badgeView.setBackgroundColor(getResources().getColor(R.color.green2));
        }
    }

    private int getDrawable(String name) {
        return getContext()
                .getResources()
                .getIdentifier(name, "drawable", getContext().getPackageName());
    }
}