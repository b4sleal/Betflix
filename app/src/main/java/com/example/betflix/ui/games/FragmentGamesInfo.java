package com.example.betflix.ui.games;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.activities.StartGame;
import com.example.betflix.databinding.FragmentGamesInfoBinding;
import com.example.betflix.databinding.FragmentQuizListBinding;

import java.util.List;

public class FragmentGamesInfo extends Fragment {

    private static final String ARG_GAME_ID = "game_id";
    FragmentGamesInfoBinding binding;

    private String gameId;
    private GamesManager gamesManager;
    private Game game;


    public static FragmentGamesInfo newInstance(String gameId) {
        FragmentGamesInfo f = new FragmentGamesInfo();
        Bundle b = new Bundle();
        b.putString(ARG_GAME_ID, gameId);
        f.setArguments(b);
        return f;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentGamesInfoBinding.inflate(inflater, container, false);
        gamesManager = Betflix.games();

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        gameId = getArguments().getString(ARG_GAME_ID);
        game = gamesManager.getGames().get(gameId);

        // Populate content based on game selected
        populateGameInfo();

        // Start game action
        binding.startGame.setText("Play " + game.type + "   ➜");
        binding.startGame.setOnClickListener(v -> openGame());
    }


    private void populateGameInfo() {

        binding.resourceCard.setOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(game.link));
            startActivity(browserIntent);
        });

        binding.title.setText(game.title);
        binding.titleDescription.setText(game.game_summary);
        binding.gameDescription.setText(game.game_description);
        binding.icon.setImageResource(game.icon);

        switch (game.type) {
            case Slots:
                binding.header.setBackgroundColor(Color.parseColor("#f92f51"));
                binding.startGame.setBackgroundColor(Color.parseColor("#f92f51"));
                break;
            case Roulette:
                binding.header.setBackgroundColor(Color.parseColor("#178efc"));
                binding.startGame.setBackgroundColor(Color.parseColor("#178efc"));
                break;
            case Blackjack:
                binding.header.setBackgroundColor(Color.parseColor("#00c563"));
                binding.startGame.setBackgroundColor(Color.parseColor("#00c563"));
                break;
        }



        insertBulletList(binding.howToPlay, game.howToPlay, Color.parseColor("#00d3f3"));
        insertBulletList(binding.watchFor, game.watchFor, R.color.badge_yellow);
    }

    private void insertBulletList(LinearLayout container, List<String> lines, int bulletColor) {
        container.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(getContext());

        for (String line : lines) {

            View row = inflater.inflate(R.layout.fragment_games_info_row, container, false);

            TextView bullet = row.findViewById(R.id.bullet);
            TextView text = row.findViewById(R.id.bullet_text);

            bullet.setText("•");
            bullet.setTextColor(bulletColor);
            text.setText(line);

            container.addView(row);
        }
    }

    private void openGame() {
        Intent i = new Intent(getContext(), StartGame.class);
        i.putExtra(StartGame.EXTRA_GAME_ID, gameId);
        startActivity(i);
    }
}