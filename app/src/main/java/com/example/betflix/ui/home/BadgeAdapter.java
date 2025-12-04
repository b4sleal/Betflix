package com.example.betflix.ui.home;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.core.models.Badge;
import com.example.betflix.ui.common.InfoDialog;

import java.util.List;

public class BadgeAdapter extends RecyclerView.Adapter<BadgeAdapter.BadgeViewHolder> {
        private final List<Badge> badges;
        private final Context context;

        public BadgeAdapter(Context context, List<Badge> badgelist) {
            this.context = context;
            this.badges = badgelist;
            notifyItemRangeInserted(0, badgelist.size());
        }

        @NonNull
        @Override
        public BadgeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            BadgeCard card = new BadgeCard(context).bind(new Badge("", "", "", "" ,0));
            return new BadgeViewHolder(card);
        }

        @Override
        public void onBindViewHolder(@NonNull BadgeViewHolder holder, int position) {
            BadgeCard card = holder.card;
            Badge data = badges.get(position);

            card.reset();
            card.bind(data);

            card.setOnClickListener(v -> {
                BadgeCard popup = new BadgeCard(holder.itemView.getContext())
                        .bind(new Badge(card.getData()).setType(Badge.Type.POPUP));

                InfoDialog dialog = new InfoDialog(holder.itemView.getContext(), popup);
                dialog.show();

                popup.iconxView.setOnClickListener(v1 -> dialog.dismiss());
            });
        }

        @Override
        public int getItemCount() { return badges.size(); }

        public static class BadgeViewHolder extends RecyclerView.ViewHolder {
            BadgeCard card;
            public BadgeViewHolder(@NonNull View itemView) {
                super(itemView);
                card = (BadgeCard) itemView;
            }
        }
    }