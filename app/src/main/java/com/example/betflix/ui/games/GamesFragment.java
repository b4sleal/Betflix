package com.example.betflix.ui.games;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentGamesBinding;
import com.example.betflix.databinding.FragmentHomeBinding;

public class GamesFragment extends Fragment {

    private FragmentGamesBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        GamesViewModel gamesViewModel =
                new ViewModelProvider(this).get(GamesViewModel.class);

        binding = FragmentGamesBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        ImageButton roulette = root.findViewById(R.id.roulette_button);
        roulette.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_roulette)
        );

        ImageButton poker = root.findViewById(R.id.poker_button);
        poker.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_poker)
        );

        ImageButton blackjack = root.findViewById(R.id.blackjack_button);
        blackjack.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_black_jack)
        );


        ImageButton slots = root.findViewById(R.id.slots_button);
        slots.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.navigation_slots)
        );

//        final TextView textView = binding.textNotifications;
//        gamesViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}