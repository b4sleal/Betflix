package com.example.betflix.ui.games;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.betflix.R;


public class GamesFragment extends Fragment implements GamesMenuFragment.OnGameSelectedListener {

    private boolean isTablet = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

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
            FragmentTransaction tx = getChildFragmentManager().beginTransaction();
            tx.replace(R.id.games_menu_container, new GamesMenuFragment());
            tx.commit();

            Log.d("GamesFragment", "onCreateView: isTablet: " + isTablet);

            if (isTablet) {
                // default right-side detail show "slots"
                FragmentTransaction tx2 = getChildFragmentManager().beginTransaction();
                tx2.replace(R.id.games_detail_container, FragmentGamesInfo.newInstance(Game.Type.Slots.name()));
                tx2.commit();
            }
       // }

        return root;
    }

    @Override
    public void onGameSelected(String gameId) {
        if (isTablet) {
            // replace detail pane (no back stack needed — pressing back should go back to the parent nav)
            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.games_detail_container, FragmentGamesInfo.newInstance(gameId))
                    .commit();
        } else {
            // single-pane: push GameInfoFragment on top of the menu inside this fragment's child fragment manager
            getChildFragmentManager()
                    .beginTransaction()
                    .replace(R.id.games_menu_container, FragmentGamesInfo.newInstance(gameId))
                    .addToBackStack(null)
                    .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                    .commit();
        }
    }
}