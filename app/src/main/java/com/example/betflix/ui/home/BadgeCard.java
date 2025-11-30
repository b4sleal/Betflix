package com.example.betflix.ui.home;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.Group;
import com.example.betflix.R;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.CardLayout;
import com.google.android.material.card.MaterialCardView;

public class BadgeCard extends LinearLayout {
    ImageView iconView;
    public ImageView iconxView;
    ImageView dateIconView;
    TextView titleView, descriptionView, dateTextView;
    CardLayout eduCardView;
    MaterialCardView badgesContainer, dateView, iconCardView;
    Group nonMiniGroup, nonLargeGroup;

    private Badge data;

    public BadgeCard(Context context) {
        super(context);

        init(context);
    }

    public BadgeCard(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
        loadAttrs(context, attrs);
    }

    public BadgeCard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
        loadAttrs(context, attrs);
    }

    private void loadAttrs(Context context, AttributeSet attrs) {
//        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.Badge);
//        Badge.Type type = Badge.Type.valueOf(a.getString(R.styleable.Badge_type));
//
//        bind(new Badge(
//                a.getString(R.styleable.Badge_title),
//                a.getString(R.styleable.Badge_description),
//                a.getString(R.styleable.Badge_eduText),
//                a.getString(R.styleable.Badge_link),
//                a.getResourceId(R.styleable.Badge_icon, 0)
//        ).setType(type));
    }

    public BadgeCard bind(Badge data){
        this.data = data;

        setupStyle();

        return this;
    }

    public Badge getData() { return data; }
    
    private void init(Context context) {
        View root = LayoutInflater.from(context).inflate(R.layout.fragment_home_badge_details, this, true);

        badgesContainer = root.findViewById(R.id.badges_container);
        iconView = root.findViewById(R.id.icon);
        iconxView = root.findViewById(R.id.iconx);
        iconCardView = root.findViewById(R.id.icon_card);
        titleView = root.findViewById(R.id.title);
        descriptionView = root.findViewById(R.id.description);
        dateView = root.findViewById(R.id.date_card);
        dateTextView = root.findViewById(R.id.date_text);
        dateIconView = root.findViewById(R.id.date_icon);
        eduCardView = root.findViewById(R.id.edu_card);
        nonMiniGroup = root.findViewById(R.id.mini);
        nonLargeGroup = root.findViewById(R.id.large);
    }

    public void setupStyle() {
        if (data.completed) {
            iconView.setBackgroundColor(getColor(R.color.badge_yellow));
            iconView.setColorFilter(getColor(R.color.white));
            iconCardView.setStrokeColor(getColor(R.color.badge_yellow));
            titleView.setTextColor(getColor(R.color.badge_yellow));

            dateTextView.setText("Completed on " + data.date);
            dateTextView.setTextColor(getColor(R.color.green2));
            dateView.setStrokeColor(getColor(R.color.green2));
            dateIconView.setImageResource(R.drawable.circle_check);
            dateIconView.setColorFilter(getColor(R.color.green2));
        }

        if (data.type == Badge.Type.MINI) {
            badgesContainer.setCardBackgroundColor(Color.TRANSPARENT);
            badgesContainer.setStrokeColor(Color.TRANSPARENT);
            nonMiniGroup.setVisibility(GONE);
            nonLargeGroup.setVisibility(GONE);
            badgesContainer.getLayoutParams().width = 250;
        } else if (data.type == Badge.Type.LARGE) {
            nonLargeGroup.setVisibility(GONE);
        }

        iconView.setImageResource(data.icon);
        titleView.setText(data.title);
        descriptionView.setText(data.description);
        eduCardView.descView.setText(data.eduText);
        eduCardView.iconxView.setVisibility(GONE);
    }

    public void reset() {
        iconView.setColorFilter(getColor(R.color.badge_text));
        iconView.setBackgroundColor(getColor(R.color.badge_fill));
        iconCardView.setStrokeColor(getColor(R.color.badge_fill));
        titleView.setTextColor(getColor(R.color.badge_text));
    }

    private int getColor(int colorRes) { return getContext().getColor(colorRes); }
}
