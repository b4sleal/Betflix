package com.example.betflix.ui.profile;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.Util;
import com.example.betflix.ui.dashboard.Transaction;
import com.example.betflix.ui.home.Badge;
import com.example.betflix.ui.quiz.Quiz;
import com.example.betflix.ui.wallet.MoneySource;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.*;

public class JourneyAdapter extends RecyclerView.Adapter<JourneyAdapter.JourneyViewHolder> {

    private final Context context;
    private final ArrayList<JourneyItem> items = new ArrayList<>();

    public JourneyAdapter(Context context) {
        this.context = context;
        buildJourney();
    }

    // === DATA MODEL ===
    static class JourneyItem {
        String title;
        String description;
        long timestamp;
        int icon;
        int color;

        JourneyItem(String title, String description, long timestamp, int icon, int color) {
            this.title = title;
            this.description = description;
            this.timestamp = timestamp;
            this.icon = icon;
            this.color = color;
        }
    }

    // === VIEW HOLDER ===
    static class JourneyViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, subtext;
        View divider;
        ImageView icon;
        MaterialCardView iconCard;

        public JourneyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            description = itemView.findViewById(R.id.description);
            subtext = itemView.findViewById(R.id.subtext);
            divider = itemView.findViewById(R.id.divider);
            icon = itemView.findViewById(R.id.icon);
            iconCard = itemView.findViewById(R.id.icon_card);
        }
    }

    @NonNull
    @Override
    public JourneyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_profile_journey, parent, false);
        return new JourneyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JourneyViewHolder holder, int position) {
        JourneyItem item = items.get(position);
        holder.title.setText(item.title);
        holder.description.setText(item.description);
        holder.subtext.setText(Betflix.util().getTimeFrom(System.currentTimeMillis() - item.timestamp) + context.getString(R.string.ago));
        holder.title.setTextColor(item.color);
        holder.iconCard.setCardBackgroundColor(item.color);
        holder.iconCard.setStrokeColor(item.color);
        holder.divider.setBackgroundColor(item.color);
        holder.icon.setImageResource(item.icon);

        // Hide divider for first element (bottom)
        if (position == 0) {
            holder.divider.setVisibility(View.GONE);
        } else {
            holder.divider.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void buildJourney() {
        items.clear();

        ArrayList<Transaction> history = new ArrayList<>(Betflix.transaction().getHistory());

        double biggestWin = 0;
        double biggestLoss = 0;
        double biggestWager = 0;

        Transaction biggestWinTx = null;
        Transaction biggestLossTx = null;
        Transaction biggestWagerTx = null;
        Transaction firstSoldTx = null;

        for (Transaction t : history) {
            // Track biggest win
            if (t.type == Transaction.Type.WIN && t.amount > biggestWin) {
                biggestWin = t.amount;
                biggestWinTx = t;
            }

            // Track biggest loss (remember losses are negative)
            if (t.type == Transaction.Type.LOSS && t.amount < biggestLoss) {
                biggestLoss = t.amount;
                biggestLossTx = t;
            }

            // Track biggest wager
            if (t.type == Transaction.Type.WAGER && t.amount > biggestWager) {
                biggestWager = t.amount;
                biggestWagerTx = t;
            }

            if (t.type == Transaction.Type.SOLD) {
                firstSoldTx = t;
            }
        }

        // Add the milestones if they exist
        if (biggestWinTx != null) {
            items.add(new JourneyItem(
                    context.getString(R.string.your_biggest_win),
                    context.getString(R.string.biggest_win, Util.formatAmount(biggestWinTx.amount), biggestWinTx.category),
                    biggestWinTx.timestamp,
                    R.drawable.win,
                    context.getColor(R.color.green)
            ));
        }

        if (biggestLossTx != null) {
            items.add(new JourneyItem(
                    context.getString(R.string.your_biggest_loss),
                    "Lost " + Util.formatAmount(biggestLossTx.amount) + " while playing " + biggestLossTx.category,
                    biggestLossTx.timestamp,
                    R.drawable.loss,
                    context.getColor(R.color.red2)
            ));
        }

        if (biggestWagerTx != null) {
            items.add(new JourneyItem(
                    context.getString(R.string.your_biggest_wager),
                    "Wagered " + Util.formatAmount(biggestWagerTx.amount) + " while playing " + biggestWagerTx.category,
                    biggestWagerTx.timestamp,
                    R.drawable.roulette_icon,
                    context.getColor(R.color.blue)
            ));
        }

        if (firstSoldTx != null) {
            items.add(new JourneyItem(
                    context.getString(R.string.your_first_sold_belonging),
                    context.getString(R.string.first_sold, firstSoldTx.category, firstSoldTx.amount),
                    firstSoldTx.timestamp,
                    getDrawable(Betflix.wallet().belongings.get(firstSoldTx.category).icon),
                    context.getColor(R.color.green)
            ));
        }

        List<Badge> badges = Betflix.badges().getBadges();
        for (Badge b : badges) {
            if (b.completed) {
                items.add(new JourneyItem(
                        context.getString(R.string.achievment_unlocked),
                        b.title,
                        b.timestamp,
                        b.icon,
                        context.getColor(R.color.badge_yellow)
                ));
            }
        }

        List<Quiz> quizzes = Betflix.quizzes().getQuizList();
        for (Quiz q : quizzes) {
            if (q.status == Quiz.Status.COMPLETED)
                items.add(new JourneyItem(
                        context.getString(R.string.quiz_complete),
                        "You completed " + q.title,
                        q.timestamp,
                        q.icon,
                        context.getColor(R.color.purple)
                ));
        }

        for (MoneySource s : Betflix.wallet().moneySources.values()) {
            if (s.careerTimestamp != 0) {
                items.add(new JourneyItem(
                        context.getString(R.string.your_first_time_broke),
                        context.getString(R.string.you_went_broke_on_s, s.title),
                        s.careerTimestamp,
                        getDrawable(s.icon),
                        context.getColor(R.color.red2)
                ));
            }
        }

        long level1 = Betflix.profile().levelUnlocked(1);
        long level3 = Betflix.profile().levelUnlocked(3);
        long level5 = Betflix.profile().levelUnlocked(5);
        long level10 = Betflix.profile().levelUnlocked(10);

        if (level1 != 0) {
            items.add(new JourneyItem(
                    "Level Up!",
                    "You reached level 1!",
                    level1,
                    R.drawable.level_up,
                    context.getColor(R.color.light_purple)
            ));
        }

        if (level3 != 0) {
            items.add(new JourneyItem(
                    "Level Up!",
                    "You reached level 3!",
                    level3,
                    R.drawable.level_up,
                    context.getColor(R.color.light_purple)
            ));
        }

        if (level5 != 0) {
            items.add(new JourneyItem(
                    "Level Up!",
                    "You reached level 5!",
                    level5,
                    R.drawable.level_up,
                    context.getColor(R.color.light_purple)
            ));
        }


        if (level10 != 0) {
            items.add(new JourneyItem(
                    "Level Up!",
                    "You reached level 10!",
                    level10,
                    R.drawable.level_up,
                    context.getColor(R.color.light_purple)
            ));
        }



        // --- SORT BY TIMESTAMP ASCENDING (oldest at bottom) ---
        items.sort(Comparator.comparingLong(o -> o.timestamp));
    }

    private int getDrawable(String name) {
        return context
                .getResources()
                .getIdentifier(name, "drawable", context.getPackageName());
    }
}