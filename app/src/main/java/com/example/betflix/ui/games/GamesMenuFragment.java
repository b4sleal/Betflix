package com.example.betflix.ui.games;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.betflix.R;

import java.util.Locale;

public class GamesMenuFragment extends Fragment {
    private long startTime;
    private static long totalTimeSpent = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_games_menu, container, false);

        ImageButton roulette = root.findViewById(R.id.roulette_button);
        roulette.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_to_roulette));

        ImageButton poker = root.findViewById(R.id.poker_button);
        poker.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_to_poker));

        ImageButton blackjack = root.findViewById(R.id.blackjack_button);
        blackjack.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_to_blackjack));

        ImageButton slots = root.findViewById(R.id.slots_button);
        slots.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_to_slots));



        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        startTime = System.currentTimeMillis();
    }

    @Override
    public void onPause() {
        super.onPause();
        totalTimeSpent += System.currentTimeMillis() - startTime;
    }

    public static String getFormattedGameTime() {
        long seconds = totalTimeSpent / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        seconds %= 60;
        minutes %= 60;

        String result = "";

        if (hours > 0) {
            result += hours + "h ";
        }
        if (minutes > 0) {
            result += minutes + "m ";
        }
        if (seconds > 0 || result.isEmpty()) { // show seconds if it's the only unit
            result += seconds + "s";
        }

        return result.trim();
    }
}