package com.example.betflix.ui.games;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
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
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class GamesMenuFragment extends Fragment {

    public interface OnGameSelectedListener {
        void onGameSelected(String gameId);
    }

    private OnGameSelectedListener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        Fragment parent = getParentFragment();
        if (parent instanceof OnGameSelectedListener) {
            listener = (OnGameSelectedListener) parent;
        } else {
            throw new RuntimeException("Parent fragment must implement OnGameSelectedListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_games_menu, container, false);

        MaterialCardView slots = root.findViewById(R.id.slots);
        MaterialCardView roulette = root.findViewById(R.id.roulette);
        MaterialCardView blackjack = root.findViewById(R.id.blackjack);

        // Each click simply notifies the listener with the game id string
        slots.setOnClickListener(v -> {
            if (listener != null) listener.onGameSelected(Game.Type.Slots.name());
        });

        roulette.setOnClickListener(v -> {
            Log.d("Roulette", "Roulette button clicked" + (listener != null));
            if (listener != null) listener.onGameSelected(Game.Type.Roulette.name());
        });

        blackjack.setOnClickListener(v -> {
            if (listener != null) listener.onGameSelected(Game.Type.Blackjack.name());
        });


        return root;
    }
}