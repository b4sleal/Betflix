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
import com.example.betflix.Betflix;
import com.example.betflix.R;

import java.util.Locale;

public class GamesMenuFragment extends Fragment {
    public static long startTime;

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
        Betflix.transaction().updateGamblingTime(System.currentTimeMillis() - startTime);
    }
}