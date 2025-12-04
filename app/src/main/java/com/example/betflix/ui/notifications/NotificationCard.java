package com.example.betflix.ui.notifications;

import android.content.Context;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.core.models.Notification;
import com.example.betflix.ui.common.CardData;
import com.example.betflix.ui.common.CardLayout;
import com.example.betflix.core.models.Badge;
import com.example.betflix.ui.common.InfoDialog;
import com.example.betflix.ui.home.BadgeCard;

public class NotificationCard extends CardLayout {
    Context context;

    public NotificationCard(Context context) { super(context); this.context = context; }

    public NotificationCard bind(Notification nt) {
        data = new CardData(nt.type);
        data.setTitle(nt.title);
        data.setDescription(nt.description);
        data.setBadgeText(nt.badgeText);
        data.setIconRes((nt.iconRes));

        setupStyle();
        applyData();

        return this;
    }

    @Override
    public void setupStyle() {
        super.setupStyle();

        setLayoutParams(new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        if (data.type == CardData.Type.BADGE_UNLOCKED) {
            cardView.setCardBackgroundColor(getResources().getColor(R.color.badge_yellow_bg));
            cardView.setStrokeColor(getResources().getColor(R.color.badge_yellow));
            iconView.setImageResource(R.drawable.star);
            iconView.setPadding(getDp(8), getDp(8), getDp(8), getDp(8));
            iconView.setColorFilter(getResources().getColor(R.color.white));
            badgeCircleView.setVisibility(VISIBLE);

            cardView.setOnClickListener(v -> {
                Badge badge = Betflix.badges().list.stream()
                        .filter(s -> data.title.contains(s.title) || data.description.contains(s.title))
                        .findFirst()
                        .orElse(null);

                // Null check to prevent crash when badge is not found
                if (badge == null) {
                    return;
                }



                BadgeCard popup = new BadgeCard(getContext()).bind(new Badge(badge).setType(Badge.Type.POPUP));

                InfoDialog dialog = new InfoDialog(getContext(), popup);
                dialog.show();

                popup.iconxView.setOnClickListener(v1 -> dialog.dismiss());
            });
        }
    }

    private int getDrawable(String name) {
        return context
                .getResources()
                .getIdentifier(name, "drawable", context.getPackageName());
    }

    private String getString(String name) {
        return context.getString(context
                .getResources()
                .getIdentifier(name, "string", context.getPackageName()));
    }

}