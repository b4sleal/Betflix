package com.example.betflix.ui.games;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.databinding.FragmentGamesBinding;

public class GamesFragment extends Fragment {

    private FragmentGamesBinding binding;
    NavController childNavController;
    NavHostFragment navHostFragment;
    public static long startTime;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        GamesViewModel gamesViewModel =
                new ViewModelProvider(this).get(GamesViewModel.class);

        return inflater.inflate(R.layout.fragment_games, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        navHostFragment = (NavHostFragment) getChildFragmentManager().findFragmentById(R.id.games_nav_host_fragment);
        childNavController = navHostFragment.getNavController();

        preventBack();
    }

    // Helper function for back press functionality
    public void preventBack() {
        // Prevent double back navigation
        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        NavDestination dest = childNavController.getCurrentDestination();

                        if (dest != null && dest.getId() != R.id.games_menu_fragment) {
                            childNavController.popBackStack();
                        } else {
                            setEnabled(false);
                            requireActivity().getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                }
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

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