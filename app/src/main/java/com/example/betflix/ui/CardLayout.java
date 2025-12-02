package com.example.betflix.ui;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.example.betflix.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import static androidx.core.content.ContextCompat.startActivity;

public class CardLayout extends LinearLayout {
    public TextView titleView, descView, subtextDescriptionView;
    public MaterialButton badgeView, button1View, button2View, subtextBadgeView;
    public ImageView iconView, iconxView, subtextIconView;
    public MaterialCardView badgeCircleView, cardView;
    public ConstraintLayout buttonsLayout, subtextLayout;
    public Space subtextSpacerView;
    public CardData data = new CardData(CardData.Type.INFO);

    public CardLayout(Context context) {
        super(context);
        init(context);
    }

    public CardLayout bind(CardData data) {
        this.data = data;

        setupStyle();
        applyData();

        return this;
    }

    public CardLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
        loadAttrs(context, attrs);
    }

    public CardLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
        loadAttrs(context, attrs);
    }

    private void loadAttrs(Context context, AttributeSet attrs) {
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.ItemCard);

        data.setType(CardData.Type.valueOf(a.getString(R.styleable.ItemCard_type)));
        data.setTitle(a.getString(R.styleable.ItemCard_title));
        data.setDescription(a.getString(R.styleable.ItemCard_description));
        data.setBadgeText(a.getString(R.styleable.ItemCard_badgeText));
        data.setButtonText(
                a.getString(R.styleable.ItemCard_button1Text),
                a.getString(R.styleable.ItemCard_button2Text)
        );
        data.setIconRes(a.getResourceId(R.styleable.ItemCard_icon, 0));
        data.setSubtext(
                a.getResourceId(R.styleable.ItemCard_subtextIcon, 0),
                a.getString(R.styleable.ItemCard_subtextBadge),
                a.getString(R.styleable.ItemCard_subtextText)
        );
        data.setLink(a.getString(R.styleable.ItemCard_link));

        bind(data);
        a.recycle();
    }

    public void init(Context context) {
        View root = LayoutInflater.from(context).inflate(R.layout.card_layout, this, true);

        cardView = root.findViewById(R.id.card);
        badgeCircleView = root.findViewById(R.id.badge_bg);
        iconView = root.findViewById(R.id.icon);
        titleView = root.findViewById(R.id.title);
        descView = root.findViewById(R.id.description);
        badgeView = root.findViewById(R.id.badge);
        iconxView = root.findViewById(R.id.iconx);
        buttonsLayout = root.findViewById(R.id.buttons);
        button1View = root.findViewById(R.id.button);
        button2View = root.findViewById(R.id.button2);
        subtextLayout = root.findViewById(R.id.subtext);
        subtextIconView = root.findViewById(R.id.subtext_icon);
        subtextBadgeView = root.findViewById(R.id.subtext_badge);
        subtextSpacerView = root.findViewById(R.id.subtext_spacer);
        subtextDescriptionView = root.findViewById(R.id.subtext_description);
    }

    public void applyData() {
        setTitle(data.title);
        setIcon(data.iconRes);
        setDescription(data.description);
        setBadge(data.badgeText);
        setButtons(data.button1Text, data.button2Text);
        setSubtext(data.subtextIconRes, data.subtextBadge, data.subtextText);
    }

    public void setTitle(String title) { if (!title.isEmpty()) titleView.setText(title); }

    public void setIcon(int iconRes) { if (iconRes != 0) iconView.setImageResource(data.iconRes);}
    public void setDescription(String description) {
        if (!description.isEmpty()) {
            descView.setText(description);
            descView.setVisibility(VISIBLE);
        }
    }

    public void setBadge(String badgeText) {
        if (!badgeText.isEmpty()) {
            badgeView.setVisibility(VISIBLE);
            badgeView.setText(badgeText);
        }
    }

    public void setButtons(String button1Text, String button2Text) {
        if (!button1Text.isEmpty()) {
            buttonsLayout.setVisibility(VISIBLE);
            button1View.setText(button1Text);
        }

        if (!button2Text.isEmpty()) {
            buttonsLayout.setVisibility(VISIBLE);
            button2View.setText(button2Text);
        }
    }

    public void setSubtext(int iconRes, String badgeText, String subtextText) {
        if (iconRes != 0) {
            subtextIconView.setImageResource(iconRes);
            subtextIconView.setVisibility(VISIBLE);
            subtextSpacerView.setVisibility(VISIBLE);
        }

        if (!badgeText.isEmpty()) {
            subtextBadgeView.setText(badgeText);
            subtextBadgeView.setVisibility(VISIBLE);
            subtextSpacerView.setVisibility(VISIBLE);
        }

        if (!subtextText.isEmpty()) {
            subtextDescriptionView.setText(subtextText);
            subtextLayout.setVisibility(VISIBLE);
        }
    }

    public void setupStyle() {
        switch (data.type) {
            case CRITICAL:
                cardView.setCardBackgroundColor(getResources().getColor(R.color.red2_bg));
                cardView.setStrokeColor(getResources().getColor(R.color.red2));
                iconView.setImageResource(R.drawable.triangle_alert);
                iconView.setColorFilter(getResources().getColor(R.color.red2));
                badgeView.setBackgroundColor(getResources().getColor(R.color.red2));
                break;

            case SUCCESS:
                cardView.setCardBackgroundColor(getResources().getColor(R.color.green_bg));
                cardView.setStrokeColor(getResources().getColor(R.color.green));
                iconView.setImageResource(R.drawable.circle_check);
                iconView.setColorFilter(getResources().getColor(R.color.green));
                badgeView.setBackgroundColor(getResources().getColor(R.color.green2));
                subtextBadgeView.setBackgroundTintList(getResources().getColorStateList(R.color.green2));
                break;

            case INFO:
                cardView.setCardBackgroundColor(getResources().getColor(R.color.purple_bg));
                cardView.setStrokeColor(getResources().getColor(R.color.purple));
                iconView.setImageResource(R.drawable.brain);
                iconView.setColorFilter(getResources().getColor(R.color.purple));
                badgeView.setBackgroundColor(getResources().getColor(R.color.purple));
                break;

            case STAT:
                cardView.setCardBackgroundColor(getResources().getColor(R.color.stat_blue_bg));
                cardView.setStrokeColor(getResources().getColor(R.color.stat_blue));
                iconView.setImageResource(R.drawable.percent);
                iconView.setColorFilter(getResources().getColor(R.color.stat_blue));
                badgeView.setBackgroundColor(getResources().getColor(R.color.stat_blue));
                break;
            case LEARN:
                iconxView.setVisibility(GONE);
            case LINK:
                cardView.setCardBackgroundColor(getResources().getColor(R.color.light_blue_bg));
                cardView.setStrokeColor(getResources().getColor(R.color.light_blue));
                iconView.setColorFilter(getResources().getColor(R.color.light_blue));
                iconxView.setImageResource(R.drawable.external_link);
                break;

            case GAME:
                iconxView.setImageResource(R.drawable.external_link);
                cardView.setCardBackgroundColor(getResources().getColor(R.color.game_color_bg));
                cardView.setStrokeColor(getResources().getColor(R.color.game_color));
                iconView.setColorFilter(getResources().getColor(R.color.game_color));
                break;
        }
    }

    public void reset() {
        // reset visibilities
        descView.setVisibility(GONE);
        badgeView.setVisibility(GONE);
        buttonsLayout.setVisibility(GONE);
        subtextLayout.setVisibility(GONE);
        subtextBadgeView.setVisibility(GONE);
        subtextIconView.setVisibility(GONE);
        subtextSpacerView.setVisibility(GONE);
        badgeCircleView.setVisibility(GONE);
        iconView.setPadding(getDp(3), getDp(3), getDp(3), getDp(3));
    }

    public int getDp(int dps) {
        final float scale = getContext().getResources().getDisplayMetrics().density;
        return (int) (dps * scale + 0.5f);
    }
}