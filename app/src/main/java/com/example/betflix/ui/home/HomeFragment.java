package com.example.betflix.ui.home;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentHomeBinding;
import com.example.betflix.ui.games.Game;
import com.example.betflix.ui.games.GamesMenuFragment;
import com.example.betflix.ui.notifications.InfoDialog;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class HomeFragment extends Fragment {

    public interface OnGameInfoListener {
        void onGameSelected(String gameId);
    }

    private HomeFragment.OnGameInfoListener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);

        if (context instanceof HomeFragment.OnGameInfoListener) {
            listener = (HomeFragment.OnGameInfoListener) context;
        } else {
            throw new RuntimeException("Activity must implement OnGameSelectedListener");
        }
    }

    private FragmentHomeBinding binding;
    private LinearLayout gamesContainer;
    private RecyclerView badgesContainer;
    private TextView balanceAmount, debtAmount, badgesAmount;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        balanceAmount = view.findViewById(R.id.balanceAmount);
        debtAmount = view.findViewById(R.id.debtAmount);
        badgesAmount = view.findViewById(R.id.badges_trophy_text);
        gamesContainer = view.findViewById(R.id.game_scroll);
        badgesContainer = view.findViewById(R.id.badges_scroll);

        int progress = Betflix.profile().getLevelProgress();
        Betflix.animator().animateProgress("progress_home_aware", binding.awarenessProgress, progress, 3000);

        binding.level.setText("Level " +  Betflix.profile().getLevel());
        binding.awarenessText.setText(String.format("%d%% complete", progress));

        binding.link1.setOnClickListener(v -> {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.link1_url))));
                Betflix.badges().badgeComplete("Fact-Checker");
                Betflix.profile().addXp(10, "link1");
        });

        binding.link2.setOnClickListener(v ->{
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.link2_url))));
                Betflix.badges().badgeComplete("Fact-Checker");
                Betflix.profile().addXp(10, "link2");
        });

        binding.link3.setOnClickListener(v ->{
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.link3_url))));
                Betflix.badges().badgeComplete("Fact-Checker");
                Betflix.profile().addXp(10, "link3");
        });

        binding.didYouKnowTitle.setOnClickListener(v -> {

        });

        binding.missionTitle.setOnClickListener(v -> {

        });

        binding.gamblingFact.setText(getFact());

        addBadges();
        addGames();
        updateBalance();
    }

    private String getFact() {
        String facts = getString(R.string.gambling_facts_list);
        List<String> factList = new ArrayList<>();

        for (String fact : facts.split(";")) {
            factList.add(fact.trim());
        }

        return factList.get(new Random().nextInt(factList.size()));
    }

    private void updateBalance() {
        Betflix.loader().onReady(() -> {
            Betflix.animator().balanceViewAnimate(balanceAmount,
                    Betflix.wallet().getBalance("Pocket"), "home_balance");
            Betflix.animator().balanceViewAnimate(debtAmount,
                    Betflix.wallet().getDebt(), "home_debt");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void addBadges() {
        List<Badge> badges = new ArrayList<>();
        for (int i = 0; i < 10; i ++) {
            badges.add(new Badge(getString(R.string.loading), "", "", "", R.drawable.refresh_ccw));
        }

        LinearLayoutManager layout = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        badgesContainer.setLayoutManager(layout);
        badgesContainer.setAdapter(new BadgeAdapter(getContext(), badges));

        Betflix.loader().onReady(() -> {
            long badgesTotal = Betflix.badges().getBadges().stream()
                    .filter(b -> b.completed)
                    .count();

            badgesContainer.setAdapter(new BadgeAdapter(getContext(), Betflix.badges().getBadges()));
            badgesAmount.setText(getString(R.string.total_badges,  badgesTotal,Betflix.badges().getBadges().size() ));
        });

    }

    private void addGames() {
        for (Game game : Betflix.games().getGames().values()) {
            View cardView = getLayoutInflater().inflate(R.layout.fragment_home_game, gamesContainer, false);

            ImageView icon = cardView.findViewById(R.id.game_icon);
            TextView title = cardView.findViewById(R.id.game_name);
            ImageView image = cardView.findViewById(R.id.background_img);

            icon.setImageResource(game.icon);
            title.setText(game.title);
            image.setBackgroundResource(game.iconBg);

            // Click listener
            cardView.setOnClickListener(v -> {
                Toast.makeText(requireContext(), game.title + getString(R.string.navigating_to_games), Toast.LENGTH_SHORT).show();
                listener.onGameSelected(game.type.name());
            });

            gamesContainer.addView(cardView);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Update balance every time user returns to home (e.g., after playing BlackJack)
        updateBalance();
    }

    public class GameItem {
        String title;
        int iconRes, imageRes;

        GameItem(String title, int iconRes, int imageRes) {
            this.title = title;
            this.iconRes = iconRes;
            this.imageRes = imageRes;
        }
    }
}