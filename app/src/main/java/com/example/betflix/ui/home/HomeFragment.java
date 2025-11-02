package com.example.betflix.ui.home;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentHomeBinding;
import com.example.betflix.ui.wallet.WalletManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private LinearLayout gamesContainer;
    private LinearLayout badgesContainer;
    private TextView balanceAmount;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Initialize balance TextView
        balanceAmount = root.findViewById(R.id.balanceAmount);
        updateBalance();

        addGames(root, inflater);
        addBadges(root, inflater);

//        final TextView textView = binding.textNotifications;
//        homeViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Update balance every time user returns to home (e.g., after playing BlackJack)
        updateBalance();
    }
    
    /**
     * Update balance display from Common.SCORE
     */
    private void updateBalance() {
        if (balanceAmount != null) {
            balanceAmount.setText("$" + WalletManager.getInstance().getBalance() + ".00");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void addBadges(View root, LayoutInflater inflater) {
        badgesContainer = root.findViewById(R.id.badges);
        List<BadgeItem> badges = Arrays.asList(
                new BadgeItem("Getting Started", R.drawable.star, true),
                new BadgeItem("First Win",  R.drawable.win, false),
                new BadgeItem("First Loss",  R.drawable.loss, false),
                new BadgeItem("Many Loss",  R.drawable.loss, false),
                new BadgeItem("First Loan",  R.drawable.first_loan, false)
        );

        for (BadgeItem badge : badges) {
            View cardView = inflater.inflate(R.layout.fragment_home_badges, badgesContainer, false);

            ImageView icon = cardView.findViewById(R.id.badge_icon);
            TextView title = cardView.findViewById(R.id.badge_title);
            MaterialCardView card = cardView.findViewById(R.id.badge_card);

            if (badge.completed == false) {
                icon.setBackgroundColor(Color.parseColor("#364153"));
                card.setStrokeColor(Color.parseColor("#364153"));
                icon.setColorFilter(Color.parseColor("#6a727b"));
                title.setTextColor(Color.parseColor("#6a727b"));
            }

            icon.setImageResource(badge.iconRes);
            title.setText(badge.title);

            // Click listener
            cardView.setOnClickListener(v ->
                    Toast.makeText(requireContext(), badge.title + " clicked!", Toast.LENGTH_SHORT).show()
            );

            badgesContainer.addView(cardView);
        }
    }
    private void addGames(View root, LayoutInflater inflater) {
        gamesContainer = root.findViewById(R.id.game_scroll);
        List<GameItem> games = Arrays.asList(
                new GameItem("Slot Machine", R.drawable.slot_machine, R.drawable.slots_real),
                new GameItem("Roulette",  R.drawable.roulette_icon, R.drawable.roulette),
                new GameItem("Blackjack",  R.drawable.blackjack_cards, R.drawable.blackjack)
        );

        for (GameItem game : games) {
            View cardView = inflater.inflate(R.layout.fragment_home_game, gamesContainer, false);

            ImageView icon = cardView.findViewById(R.id.game_icon);
            TextView title = cardView.findViewById(R.id.game_name);
            ImageView image = cardView.findViewById(R.id.background_img);

            icon.setImageResource(game.iconRes);
            title.setText(game.title);
            image.setBackgroundResource(game.imageRes);

            // Click listener
            cardView.setOnClickListener(v ->
                    Toast.makeText(requireContext(), game.title + " clicked, heres an info popup!", Toast.LENGTH_SHORT).show()
            );

            gamesContainer.addView(cardView);
        }
    }


    static class GameItem {
        String title;
        int iconRes, imageRes;

        GameItem(String title, int iconRes, int imageRes) {
            this.title = title;
            this.iconRes = iconRes;
            this.imageRes = imageRes;
        }
    }

    static class BadgeItem {
        String title;
        int iconRes;

        boolean completed;

        BadgeItem(String title, int iconRes, boolean completed) {
            this.title = title;
            this.iconRes = iconRes;
            this.completed = completed;
        }
    }
}