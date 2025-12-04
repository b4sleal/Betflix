package com.example.betflix.ui.games;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.core.models.Game;


public class GamesFragment extends Fragment implements GamesMenuFragment.OnGameSelectedListener {

    private boolean isTablet = false;

//    @Override
//    public void onCreate(@Nullable Bundle savedInstanceState) {
//      //  super.onCreate(savedInstanceState);
//    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
       // super.onCreateView(inflater, container, savedInstanceState);
        View root = inflater.inflate(R.layout.fragment_games, container, false);
        isTablet = root.findViewById(R.id.games_detail_container) != null;

        // If first time, put the menu into the left/container area (or the only container)
        //if (savedInstanceState == null) {
        String selectedGame = Betflix.games().getSelectedGameId();

        if (savedInstanceState == null) {
            addOrReplaceFragment(R.id.games_menu_container, new GamesMenuFragment(), false);

            if (isTablet) {
                if (selectedGame.isEmpty()) selectedGame = Game.Type.Slots.name();
                addOrReplaceFragment(R.id.games_detail_container, FragmentGamesInfo.newInstance(selectedGame), false);
            } else {
                // Phone: single container
                if (!selectedGame.isEmpty()){
                    onGameSelected(selectedGame);
                    Betflix.games().setSelectedGame("");
                }
            }
        }

        return root;
    }

    private void addOrReplaceFragment(int containerId, Fragment fragment, boolean addToBackStack) {
        FragmentManager fm = getChildFragmentManager();
        FragmentTransaction tx = fm.beginTransaction();

        Fragment existing = fm.findFragmentById(containerId);
        if (existing == null) {
            // Nothing there yet, just add
            tx.add(containerId, fragment);
        } else {
            // Replace existing fragment
            tx.replace(containerId, fragment);
        }

        if (addToBackStack) {
            tx.addToBackStack(null);
        }

        tx.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        tx.commit();
    }

    @Override
    public void onGameSelected(String gameId) {
        if (isTablet) {
            // replace detail pane (no back stack needed — pressing back should go back to the parent nav)
            addOrReplaceFragment(R.id.games_detail_container, FragmentGamesInfo.newInstance(gameId), false);
        } else {
            addOrReplaceFragment(R.id.games_menu_container, FragmentGamesInfo.newInstance(gameId), true);
        }
    }
}