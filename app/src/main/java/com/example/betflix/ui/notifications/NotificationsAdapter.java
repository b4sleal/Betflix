package com.example.betflix.ui.notifications;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.ui.CardData;

import java.util.ArrayList;
import java.util.List;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder> {
    private final List<Notification> notifications = new ArrayList<>();
    private final Context context;

    public NotificationsAdapter(Context context, List<Notification> notifications) {
        this.context = context;
        this.notifications.addAll(notifications);
        notifyItemRangeInserted(0, notifications.size());
    }

    void addTemp(@NonNull Notification data) {
        notifications.add(0, data);
        notifyItemInserted(0);

        // auto-remove after 8 seconds
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            int index = notifications.indexOf(data);
            if (index >= 0) {
                notifications.remove(index);
                notifyItemRemoved(index);
                Betflix.notifications().notify(data);
            }
        }, 20000);
    }

    void addPermanent(@NonNull Notification data) {
        notifications.add(0, data);
        notifyItemInserted(0);
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        NotificationCard card = new NotificationCard(context).bind(new Notification(CardData.Type.INFO));
        return new NotificationViewHolder(card);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationCard card = holder.card;
        Notification data = notifications.get(position);

        card.reset();
        card.bind(data);

        if (data.animate) {
            Animation slideIn = AnimationUtils.loadAnimation(context, R.anim.slide_in_right);
            card.startAnimation(slideIn);
            card.setVisibility(View.VISIBLE);
            data.animate = false;
        }

        card.iconxView.setOnClickListener(v -> {
            int index = holder.getBindingAdapterPosition();
            if (index == RecyclerView.NO_POSITION) return;

            notifications.remove(index);
            notifyItemRemoved(index);
            Betflix.notifications().deleteNotification(data);
            Betflix.notifications().notify(data);
        });
    }

    @Override
    public int getItemCount() { return notifications.size(); }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        NotificationCard card;

        public NotificationViewHolder(@NonNull View card) {
            super(card);
            this.card = (NotificationCard) card;
        }
    }
}